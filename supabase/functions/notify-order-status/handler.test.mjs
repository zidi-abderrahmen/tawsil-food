import assert from 'node:assert/strict'
import test from 'node:test'
import {
  buildNotificationPlan,
  createOrderNotificationHandler,
  parseOrderNotificationPayload,
  secretMatches,
} from './handler.ts'

const SECRET = 'test-webhook-secret'

const orderRecord = {
  id: 'order-1',
  status: 'CREATED',
  client_id: 'client-1',
  delivery_id: null,
  restaurant_id: 'restaurant-1',
  rejection_reason: null,
  total_price: 12.5,
}

function updatePayload(status, overrides = {}) {
  return {
    type: 'UPDATE',
    record: { ...orderRecord, status, ...overrides },
    old_record: { status: 'CREATED' },
  }
}

function createRequest(body, { secret = SECRET, method = 'POST' } = {}) {
  return new Request('http://localhost/functions/v1/notify-order-status', {
    method,
    headers: {
      'Content-Type': 'application/json',
      ...(secret === null ? {} : { 'x-webhook-secret': secret }),
    },
    body: method === 'POST' ? JSON.stringify(body) : undefined,
  })
}

function createFakeServices() {
  const calls = { sent: [], cleared: [] }
  const services = {
    loadRestaurantName: async () => 'Chez Test',
    loadRecipientTokens: async (entry) => {
      if (entry.audience === 'client') {
        return [{ userId: entry.userId, token: 'client-token' }]
      }
      return [
        { userId: 'driver-1', token: 'driver-token-1' },
        { userId: 'driver-2', token: 'driver-token-2' },
      ]
    },
    send: async (token, message) => {
      calls.sent.push({ token, message })
      return 'sent'
    },
    clearToken: async (userId, token) => {
      calls.cleared.push({ userId, token })
    },
  }
  return { calls, services }
}

function createHandler(services, secret = SECRET) {
  return createOrderNotificationHandler({ secret, services })
}

test('rejects a request without the shared secret', async () => {
  const { services } = createFakeServices()
  const response = await createHandler(services)(createRequest(updatePayload('ACCEPTED'), { secret: null }))
  assert.equal(response.status, 401)
})

test('rejects a wrong shared secret', async () => {
  const { services } = createFakeServices()
  const response = await createHandler(services)(createRequest(updatePayload('ACCEPTED'), { secret: 'nope' }))
  assert.equal(response.status, 401)
})

test('rejects a non-POST method', async () => {
  const { services } = createFakeServices()
  const response = await createHandler(services)(createRequest({}, { method: 'GET' }))
  assert.equal(response.status, 405)
})

test('rejects a malformed payload', async () => {
  const { services } = createFakeServices()
  const response = await createHandler(services)(createRequest({ type: 'UPDATE', record: {} }))
  assert.equal(response.status, 400)
})

test('secretMatches compares equal strings only', () => {
  assert.equal(secretMatches('abc', 'abc'), true)
  assert.equal(secretMatches('abc', 'abd'), false)
  assert.equal(secretMatches('abc', 'ab'), false)
  assert.equal(secretMatches(null, 'abc'), false)
})

test('parses a valid update payload', () => {
  const payload = parseOrderNotificationPayload(updatePayload('ACCEPTED'))
  assert.equal(payload?.type, 'UPDATE')
  assert.equal(payload?.record.status, 'ACCEPTED')
  assert.equal(payload?.old_record?.status, 'CREATED')
})

test('maps an INSERT to a client creation notification', () => {
  const payload = parseOrderNotificationPayload({
    type: 'INSERT',
    record: orderRecord,
    old_record: null,
  })
  const plan = buildNotificationPlan(payload, 'Chez Test')
  assert.equal(plan.length, 1)
  assert.equal(plan[0].audience, 'client')
  assert.equal(plan[0].userId, 'client-1')
  assert.equal(plan[0].title, 'Commande créée')
  assert.match(plan[0].body, /Chez Test/)
  assert.deepEqual(plan[0].data, {
    type: 'order_status',
    order_id: 'order-1',
    status: 'CREATED',
  })
})

test('maps ACCEPTED to the client', () => {
  const plan = buildNotificationPlan(parseOrderNotificationPayload(updatePayload('ACCEPTED')), 'Chez Test')
  assert.equal(plan.length, 1)
  assert.equal(plan[0].audience, 'client')
  assert.equal(plan[0].title, 'Commande acceptée')
})

test('includes the rejection reason for REJECTED', () => {
  const plan = buildNotificationPlan(
    parseOrderNotificationPayload(updatePayload('REJECTED', { rejection_reason: 'Plus de stock' })),
    'Chez Test',
  )
  assert.equal(plan.length, 1)
  assert.equal(plan[0].title, 'Commande refusée')
  assert.match(plan[0].body, /Plus de stock/)
})

test('maps AVAILABLE_FOR_DELIVERY to the delivery audience', () => {
  const plan = buildNotificationPlan(
    parseOrderNotificationPayload(updatePayload('AVAILABLE_FOR_DELIVERY', { total_price: 12.5 })),
    'Chez Test',
  )
  assert.equal(plan.length, 1)
  assert.equal(plan[0].audience, 'delivery')
  assert.equal(plan[0].data.type, 'available_order')
  assert.match(plan[0].body, /12,500 DT/)
})

test('notifies nobody when an order is cancelled', () => {
  const plan = buildNotificationPlan(parseOrderNotificationPayload(updatePayload('CANCELLED')), 'Chez Test')
  assert.deepEqual(plan, [])
})

test('sends one message per recipient and reports the summary', async () => {
  const { calls, services } = createFakeServices()
  const response = await createHandler(services)(createRequest(updatePayload('AVAILABLE_FOR_DELIVERY')))
  const body = await response.json()

  assert.equal(response.status, 200)
  assert.deepEqual(body, { sent: 2, failed: 0, skipped: 0 })
  assert.deepEqual(calls.sent.map((call) => call.token), ['driver-token-1', 'driver-token-2'])
  assert.equal(calls.sent[0].message.data.order_id, 'order-1')
  assert.equal(calls.sent[0].message.data.status, 'AVAILABLE_FOR_DELIVERY')
})

test('counts a recipient with no token as skipped', async () => {
  const { services } = createFakeServices()
  services.loadRecipientTokens = async () => []
  const response = await createHandler(services)(createRequest(updatePayload('ACCEPTED')))
  const body = await response.json()
  assert.deepEqual(body, { sent: 0, failed: 0, skipped: 1 })
})

test('clears only the unregistered token that failed', async () => {
  const { calls, services } = createFakeServices()
  services.send = async (token) => (token === 'driver-token-1' ? 'unregistered' : 'sent')
  const response = await createHandler(services)(createRequest(updatePayload('AVAILABLE_FOR_DELIVERY')))
  const body = await response.json()

  assert.deepEqual(body, { sent: 1, failed: 1, skipped: 0 })
  assert.deepEqual(calls.cleared, [{ userId: 'driver-1', token: 'driver-token-1' }])
})

test('does not throw when the restaurant lookup fails', async () => {
  const { services } = createFakeServices()
  services.loadRestaurantName = async () => {
    throw new Error('database down')
  }
  const response = await createHandler(services)(createRequest(updatePayload('ACCEPTED')))
  const body = await response.json()
  assert.equal(response.status, 200)
  assert.equal(body.sent, 1)
})
