import { useEffect, useRef, useState } from 'react'
import { supabase } from '../lib/supabase'
import './OrdersContent.css'

const orderStatuses = [
  'CREATED',
  'ACCEPTED',
  'AVAILABLE_FOR_DELIVERY',
  'ASSIGNED',
  'PICKED_UP',
  'DELIVERED',
  'REJECTED',
  'CANCELLED',
] as const

type OrderStatus = (typeof orderStatuses)[number]

type Order = {
  id: string
  status: OrderStatus
  createdAt: string | null
  totalPrice: number
  subtotal: number
  deliveryFee: number
  platformProfit: number
  rejectionReason: string | null
  clientId: string
  restaurantId: string
  deliveryId: string | null
}

type OrderSummary = Order & {
  clientName: string
  restaurantName: string
  deliveryName: string | null
}

type OrderListState =
  | { status: 'loading' }
  | { status: 'error' }
  | { status: 'success'; orders: OrderSummary[]; total: number }

type RestaurantOption = {
  id: string
  name: string
}

const pageSize = 20

const orderStatusNames: Record<OrderStatus, string> = {
  CREATED: 'Créée',
  ACCEPTED: 'Acceptée',
  AVAILABLE_FOR_DELIVERY: 'En attente d’un livreur',
  ASSIGNED: 'Livreur assigné',
  PICKED_UP: 'Récupérée',
  DELIVERED: 'Livrée',
  REJECTED: 'Refusée',
  CANCELLED: 'Annulée',
}

const isRecord = (value: unknown): value is Record<string, unknown> =>
  typeof value === 'object' && value !== null && !Array.isArray(value)

const isCount = (value: unknown): value is number =>
  typeof value === 'number' && Number.isSafeInteger(value) && value >= 0

const isOrderStatus = (value: unknown): value is OrderStatus =>
  typeof value === 'string' && orderStatuses.some((status) => status === value)

function parseAmount(value: unknown): number | null {
  if (typeof value === 'number' && Number.isFinite(value)) return value
  if (typeof value === 'string' && value.trim() !== '') {
    const parsed = Number(value)
    if (Number.isFinite(parsed)) return parsed
  }
  return null
}

function parseOrder(value: unknown): Order | null {
  if (!isRecord(value)) return null

  const totalPrice = parseAmount(value.total_price)
  const subtotal = parseAmount(value.subtotal)
  const deliveryFee = parseAmount(value.delivery_fee)
  const platformProfit = parseAmount(value.platform_profit)
  const createdAt = value.created_at

  if (
    typeof value.id !== 'string' ||
    !isOrderStatus(value.status) ||
    (createdAt !== null &&
      (typeof createdAt !== 'string' || Number.isNaN(Date.parse(createdAt)))) ||
    totalPrice === null ||
    subtotal === null ||
    deliveryFee === null ||
    platformProfit === null ||
    typeof value.client_id !== 'string' ||
    typeof value.restaurant_id !== 'string' ||
    (value.delivery_id !== null && typeof value.delivery_id !== 'string') ||
    (value.rejection_reason !== null &&
      typeof value.rejection_reason !== 'string')
  ) {
    return null
  }

  return {
    id: value.id,
    status: value.status,
    createdAt,
    totalPrice,
    subtotal,
    deliveryFee,
    platformProfit,
    rejectionReason: value.rejection_reason,
    clientId: value.client_id,
    restaurantId: value.restaurant_id,
    deliveryId: value.delivery_id,
  }
}

function parseNames(value: unknown): Map<string, string> | null {
  if (!Array.isArray(value)) return null

  const names = new Map<string, string>()
  for (const row of value) {
    if (
      !isRecord(row) ||
      typeof row.id !== 'string' ||
      typeof row.nom !== 'string' ||
      typeof row.prenom !== 'string'
    ) {
      return null
    }

    names.set(row.id, [row.prenom, row.nom].filter(Boolean).join(' '))
  }
  return names
}

function parseRestaurantOptions(value: unknown): RestaurantOption[] | null {
  if (!Array.isArray(value)) return null

  const restaurants: RestaurantOption[] = []
  for (const row of value) {
    if (
      !isRecord(row) ||
      typeof row.id !== 'string' ||
      typeof row.nom !== 'string'
    ) {
      return null
    }
    restaurants.push({ id: row.id, name: row.nom })
  }
  return restaurants
}

function formatAmount(value: number) {
  return `${value.toLocaleString('fr-TN', {
    minimumFractionDigits: 3,
    maximumFractionDigits: 3,
  })} DT`
}

function formatDate(value: string | null) {
  if (!value) return '—'
  return new Date(value).toLocaleString('fr-TN', {
    dateStyle: 'short',
    timeStyle: 'short',
  })
}

function OrdersContent() {
  const [statusFilter, setStatusFilter] = useState<OrderStatus | 'ALL'>('ALL')
  const [restaurantFilter, setRestaurantFilter] = useState('ALL')
  const [startDate, setStartDate] = useState('')
  const [endDate, setEndDate] = useState('')
  const [dateError, setDateError] = useState('')
  const [page, setPage] = useState(0)
  const [retry, setRetry] = useState(0)
  const [state, setState] = useState<OrderListState>({ status: 'loading' })
  const [restaurants, setRestaurants] = useState<RestaurantOption[]>([])
  const [restaurantOptionsState, setRestaurantOptionsState] = useState<
    'loading' | 'error' | 'success'
  >('loading')
  const [selectedOrder, setSelectedOrder] = useState<OrderSummary | null>(null)
  const detailDialogRef = useRef<HTMLDialogElement>(null)

  useEffect(() => {
    const dialog = detailDialogRef.current
    if (!dialog) return

    if (selectedOrder && !dialog.open) {
      dialog.showModal()
    } else if (!selectedOrder && dialog.open) {
      dialog.close()
    }
  }, [selectedOrder])

  useEffect(() => {
    let active = true
    const loadRestaurants = async () => {
      setRestaurantOptionsState('loading')
      if (!supabase) {
        setRestaurantOptionsState('error')
        return
      }

      try {
        const { data, error } = await supabase
          .from('restaurants')
          .select('id, nom')
          .order('nom', { ascending: true })
          .order('id', { ascending: true })

        if (!active) return
        const parsedRestaurants = parseRestaurantOptions(data)
        if (error || !parsedRestaurants) {
          setRestaurantOptionsState('error')
          return
        }

        setRestaurants(parsedRestaurants)
        setRestaurantOptionsState('success')
      } catch {
        if (active) setRestaurantOptionsState('error')
      }
    }

    void loadRestaurants()
    return () => {
      active = false
    }
  }, [retry])

  useEffect(() => {
    let active = true
    const loadOrders = async () => {
      setState({ status: 'loading' })
      setDateError('')
      if (!supabase) {
        setState({ status: 'error' })
        return
      }
      if (restaurantOptionsState === 'loading') return
      if (restaurantOptionsState === 'error') {
        setState({ status: 'error' })
        return
      }

      if (startDate && endDate && startDate > endDate) {
        setDateError('La date de début doit précéder ou égaler la date de fin.')
        setState({ status: 'success', orders: [], total: 0 })
        return
      }

      try {
        let query = supabase
          .from('orders')
          .select(
            'id, status, created_at, total_price, subtotal, delivery_fee, platform_profit, rejection_reason, client_id, restaurant_id, delivery_id',
            { count: 'exact' },
          )
          .order('created_at', { ascending: false, nullsFirst: false })
          .order('id', { ascending: true })
          .range(page * pageSize, (page + 1) * pageSize - 1)

        if (statusFilter !== 'ALL') query = query.eq('status', statusFilter)
        if (restaurantFilter !== 'ALL') {
          query = query.eq('restaurant_id', restaurantFilter)
        }
        if (startDate) {
          query = query.gte(
            'created_at',
            new Date(`${startDate}T00:00:00`).toISOString(),
          )
        }
        if (endDate) {
          const endExclusive = new Date(`${endDate}T00:00:00`)
          endExclusive.setDate(endExclusive.getDate() + 1)
          query = query.lt('created_at', endExclusive.toISOString())
        }

        const { data, error, count } = await query
        if (!active) return
        if (error || !Array.isArray(data) || !isCount(count)) {
          setState({ status: 'error' })
          return
        }
        if (page > 0 && count <= page * pageSize) {
          setPage(Math.max(0, Math.ceil(count / pageSize) - 1))
          return
        }

        const orders: Order[] = []
        for (const row of data) {
          const order = parseOrder(row)
          if (!order) {
            setState({ status: 'error' })
            return
          }
          orders.push(order)
        }

        const clientIds = [...new Set(orders.map((order) => order.clientId))]
        const deliveryIds = [
          ...new Set(
            orders
              .map((order) => order.deliveryId)
              .filter((id): id is string => id !== null),
          ),
        ]
        const emptyNames = { data: [], error: null }
        const [clientResult, deliveryResult] = await Promise.all([
          clientIds.length
            ? supabase.from('users').select('id, nom, prenom').in('id', clientIds)
            : Promise.resolve(emptyNames),
          deliveryIds.length
            ? supabase.from('users').select('id, nom, prenom').in('id', deliveryIds)
            : Promise.resolve(emptyNames),
        ])

        if (!active) return
        const clients = parseNames(clientResult.data)
        const deliveryPeople = parseNames(deliveryResult.data)
        if (
          clientResult.error ||
          deliveryResult.error ||
          !clients ||
          !deliveryPeople
        ) {
          setState({ status: 'error' })
          return
        }

        const restaurantNames = new Map(
          restaurants.map((restaurant) => [restaurant.id, restaurant.name]),
        )
        const summaries: OrderSummary[] = []
        for (const order of orders) {
          const clientName = clients.get(order.clientId)
          const restaurantName = restaurantNames.get(order.restaurantId)
          const deliveryName = order.deliveryId
            ? deliveryPeople.get(order.deliveryId) ?? null
            : null
          if (
            !clientName ||
            !restaurantName ||
            (order.deliveryId !== null && !deliveryName)
          ) {
            setState({ status: 'error' })
            return
          }
          summaries.push({
            ...order,
            clientName,
            restaurantName,
            deliveryName,
          })
        }

        setState({ status: 'success', orders: summaries, total: count })
      } catch {
        if (active) setState({ status: 'error' })
      }
    }

    void loadOrders()
    return () => {
      active = false
    }
  }, [
    endDate,
    page,
    restaurantFilter,
    restaurantOptionsState,
    retry,
    startDate,
    statusFilter,
    restaurants,
  ])

  const totalPages =
    state.status === 'success' ? Math.ceil(state.total / pageSize) : 0
  const hasFilters =
    statusFilter !== 'ALL' ||
    restaurantFilter !== 'ALL' ||
    startDate !== '' ||
    endDate !== ''

  const clearFilters = () => {
    setStatusFilter('ALL')
    setRestaurantFilter('ALL')
    setStartDate('')
    setEndDate('')
    setPage(0)
  }

  return (
    <section className="admin-orders" aria-label="Gestion des commandes">
      <div className="admin-orders-toolbar">
        <div className="admin-order-filter">
          <label htmlFor="admin-order-status">Statut</label>
          <select
            id="admin-order-status"
            value={statusFilter}
            onChange={(event) => {
              const value = event.target.value
              if (value === 'ALL' || isOrderStatus(value)) {
                setStatusFilter(value)
                setPage(0)
              }
            }}
          >
            <option value="ALL">Tous les statuts</option>
            {orderStatuses.map((status) => (
              <option value={status} key={status}>
                {orderStatusNames[status]}
              </option>
            ))}
          </select>
        </div>
        <div className="admin-order-filter">
          <label htmlFor="admin-order-restaurant">Restaurant</label>
          <select
            id="admin-order-restaurant"
            value={restaurantFilter}
            disabled={restaurantOptionsState !== 'success'}
            onChange={(event) => {
              setRestaurantFilter(event.target.value)
              setPage(0)
            }}
          >
            <option value="ALL">Tous les restaurants</option>
            {restaurants.map((restaurant) => (
              <option value={restaurant.id} key={restaurant.id}>
                {restaurant.name}
              </option>
            ))}
          </select>
        </div>
        <div className="admin-order-filter">
          <label htmlFor="admin-order-start-date">Du</label>
          <input
            id="admin-order-start-date"
            type="date"
            value={startDate}
            onChange={(event) => {
              setStartDate(event.target.value)
              setPage(0)
            }}
          />
        </div>
        <div className="admin-order-filter">
          <label htmlFor="admin-order-end-date">Au</label>
          <input
            id="admin-order-end-date"
            type="date"
            value={endDate}
            onChange={(event) => {
              setEndDate(event.target.value)
              setPage(0)
            }}
          />
        </div>
        {hasFilters && (
          <button
            type="button"
            className="button-secondary admin-order-clear"
            onClick={clearFilters}
          >
            Effacer les filtres
          </button>
        )}
      </div>

      {restaurantOptionsState === 'error' && (
        <p className="admin-orders-notice is-error" role="alert">
          Impossible de charger la liste des restaurants pour le filtre.
        </p>
      )}
      {dateError && (
        <p className="admin-orders-notice is-error" role="alert">
          {dateError}
        </p>
      )}

      {state.status === 'loading' ? (
        <div className="admin-orders-message" aria-live="polite">
          <span className="spinner" aria-hidden="true" />
          <p>Chargement des commandes…</p>
        </div>
      ) : state.status === 'error' ? (
        <div className="admin-orders-message">
          <p className="message message-error" role="alert">
            Impossible de charger les commandes. Vérifiez la connexion puis réessayez.
          </p>
          <button
            type="button"
            className="button-secondary"
            onClick={() => setRetry((current) => current + 1)}
          >
            Réessayer
          </button>
        </div>
      ) : state.orders.length === 0 ? (
        <div className="admin-orders-message">
          <p>
            {dateError
              ? 'Aucune commande affichée tant que la période est invalide.'
              : hasFilters
                ? 'Aucune commande ne correspond à ces filtres.'
                : 'Aucune commande enregistrée.'}
          </p>
        </div>
      ) : (
        <>
          <div className="admin-orders-table-wrap">
            <table className="admin-orders-table">
              <thead>
                <tr>
                  <th scope="col">Commande</th>
                  <th scope="col">Client</th>
                  <th scope="col">Restaurant</th>
                  <th scope="col">Livreur</th>
                  <th scope="col">Statut</th>
                  <th scope="col">Date</th>
                  <th scope="col">Total</th>
                  <th scope="col">Détail</th>
                </tr>
              </thead>
              <tbody>
                {state.orders.map((order) => (
                  <tr key={order.id}>
                    <th scope="row">{order.id.slice(0, 8)}</th>
                    <td>{order.clientName}</td>
                    <td>{order.restaurantName}</td>
                    <td>{order.deliveryName ?? 'Non assigné'}</td>
                    <td>
                      <span
                        className={`order-status-badge is-${order.status.toLowerCase()}`}
                      >
                        {orderStatusNames[order.status]}
                      </span>
                    </td>
                    <td>{formatDate(order.createdAt)}</td>
                    <td>{formatAmount(order.totalPrice)}</td>
                    <td>
                      <button
                        type="button"
                        className="button-secondary admin-order-detail-button"
                        onClick={() => setSelectedOrder(order)}
                      >
                        Détail
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <div className="admin-orders-pagination">
            <span>
              {state.total === 0
                ? '0 commande'
                : `${page * pageSize + 1}–${Math.min(
                    (page + 1) * pageSize,
                    state.total,
                  )} sur ${state.total} commandes`}
            </span>
            <div>
              <button
                type="button"
                className="button-secondary"
                disabled={page === 0}
                onClick={() => setPage((current) => Math.max(0, current - 1))}
              >
                Précédent
              </button>
              <button
                type="button"
                className="button-secondary"
                disabled={page + 1 >= totalPages}
                onClick={() => setPage((current) => current + 1)}
              >
                Suivant
              </button>
            </div>
          </div>
        </>
      )}

      <dialog
        ref={detailDialogRef}
        className="admin-order-detail-dialog"
        aria-labelledby="admin-order-detail-title"
        onClose={() => setSelectedOrder(null)}
      >
        {selectedOrder && (
          <>
            <header>
              <div>
                <p className="eyebrow">Détail de commande</p>
                <h2 id="admin-order-detail-title">{selectedOrder.id}</h2>
              </div>
              <button
                type="button"
                className="button-secondary"
                onClick={() => detailDialogRef.current?.close()}
              >
                Fermer
              </button>
            </header>
            <div className="admin-order-detail-content">
              <section aria-label="Informations générales">
                <h3>Informations générales</h3>
                <dl>
                  <div>
                    <dt>Statut</dt>
                    <dd>{orderStatusNames[selectedOrder.status]}</dd>
                  </div>
                  <div>
                    <dt>Date</dt>
                    <dd>{formatDate(selectedOrder.createdAt)}</dd>
                  </div>
                </dl>
              </section>
              <section aria-label="Participants">
                <h3>Participants</h3>
                <dl>
                  <div>
                    <dt>Client</dt>
                    <dd>{selectedOrder.clientName}</dd>
                  </div>
                  <div>
                    <dt>Restaurant</dt>
                    <dd>{selectedOrder.restaurantName}</dd>
                  </div>
                  <div>
                    <dt>Livreur</dt>
                    <dd>{selectedOrder.deliveryName ?? 'Non assigné'}</dd>
                  </div>
                </dl>
              </section>
              <section aria-label="Montants">
                <h3>Montants</h3>
                <dl>
                  <div>
                    <dt>Sous-total</dt>
                    <dd>{formatAmount(selectedOrder.subtotal)}</dd>
                  </div>
                  <div>
                    <dt>Frais de livraison</dt>
                    <dd>{formatAmount(selectedOrder.deliveryFee)}</dd>
                  </div>
                  <div>
                    <dt>Total client</dt>
                    <dd>{formatAmount(selectedOrder.totalPrice)}</dd>
                  </div>
                  <div>
                    <dt>Bénéfice plateforme</dt>
                    <dd>{formatAmount(selectedOrder.platformProfit)}</dd>
                  </div>
                </dl>
              </section>
              {selectedOrder.rejectionReason && (
                <section aria-label="Motif de refus">
                  <h3>Motif de refus</h3>
                  <p>{selectedOrder.rejectionReason}</p>
                </section>
              )}
            </div>
          </>
        )}
      </dialog>
    </section>
  )
}

export default OrdersContent
