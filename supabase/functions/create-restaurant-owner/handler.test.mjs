import assert from 'node:assert/strict'
import test from 'node:test'
import { createRestaurantOwnerHandler } from './handler.ts'

const requestBody = {
  firstName: 'Test',
  lastName: 'Owner',
  email: 'owner@example.test',
  password: 'a-secure-password',
  phone: null,
  restaurantName: 'Test Restaurant',
  restaurantDescription: null,
  restaurantAddress: 'Test address',
  latitude: 36.8,
  longitude: 10.18,
  commissionPercent: 10,
  deliveryFee: 3,
}

function createRequest() {
  return new Request('http://localhost/functions/v1/create-restaurant-owner', {
    method: 'POST',
    headers: {
      Authorization: 'Bearer test-token',
      'Content-Type': 'application/json',
    },
    body: JSON.stringify(requestBody),
  })
}

function createFakeServices() {
  const calls = []
  const services = {
    authorize: async () => {
      calls.push('authorize')
      return {
        kind: 'authenticated',
        userId: 'caller-id',
        role: 'ADMIN',
        status: 'ACTIVE',
      }
    },
    createAuthUser: async () => {
      calls.push('createAuthUser')
      return { kind: 'created', userId: 'owner-id' }
    },
    createProfile: async () => {
      calls.push('createProfile')
      return true
    },
    createRestaurant: async () => {
      calls.push('createRestaurant')
      return 'restaurant-id'
    },
    rollback: async () => {
      calls.push('rollback')
      return true
    },
  }

  return { calls, services }
}

test('rejects a non-ADMIN before attempting account creation', async () => {
  const { calls, services } = createFakeServices()
  services.authorize = async () => {
    calls.push('authorize')
    return {
      kind: 'authenticated',
      userId: 'client-id',
      role: 'CLIENT',
      status: 'ACTIVE',
    }
  }

  const response = await createRestaurantOwnerHandler(services)(createRequest())
  const body = await response.json()

  assert.equal(response.status, 403)
  assert.equal(body.error, 'An active ADMIN account is required')
  assert.deepEqual(calls, ['authorize'])
})

test('reports incomplete creation when restaurant creation and rollback both fail', async () => {
  const { calls, services } = createFakeServices()
  services.createRestaurant = async () => {
    calls.push('createRestaurant')
    return null
  }
  services.rollback = async () => {
    calls.push('rollback')
    return false
  }

  const response = await createRestaurantOwnerHandler(services)(createRequest())
  const body = await response.json()

  assert.equal(response.status, 500)
  assert.equal(
    body.error,
    'Account creation was incomplete; contact an administrator',
  )
  assert.deepEqual(calls, [
    'authorize',
    'createAuthUser',
    'createProfile',
    'createRestaurant',
    'rollback',
  ])
})

test('reports incomplete creation when profile creation and rollback both fail', async () => {
  const { calls, services } = createFakeServices()
  services.createProfile = async () => {
    calls.push('createProfile')
    return false
  }
  services.rollback = async () => {
    calls.push('rollback')
    return false
  }

  const response = await createRestaurantOwnerHandler(services)(createRequest())
  const body = await response.json()

  assert.equal(response.status, 500)
  assert.equal(
    body.error,
    'Account creation was incomplete; contact an administrator',
  )
  assert.deepEqual(calls, [
    'authorize',
    'createAuthUser',
    'createProfile',
    'rollback',
  ])
})

test('reports incomplete creation when rollback throws', async () => {
  const { calls, services } = createFakeServices()
  services.createProfile = async () => {
    calls.push('createProfile')
    return false
  }
  services.rollback = async () => {
    calls.push('rollback')
    throw new Error('internal rollback failure')
  }

  const response = await createRestaurantOwnerHandler(services)(createRequest())
  const body = await response.json()

  assert.equal(response.status, 500)
  assert.equal(
    body.error,
    'Account creation was incomplete; contact an administrator',
  )
  assert.deepEqual(calls, [
    'authorize',
    'createAuthUser',
    'createProfile',
    'rollback',
  ])
})
