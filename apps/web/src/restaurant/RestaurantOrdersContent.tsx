import { useEffect, useRef, useState } from 'react'
import { supabase } from '../lib/supabase'
import '../admin/OrdersContent.css'
import './RestaurantOrdersContent.css'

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

type RestaurantOrder = {
  id: string
  status: OrderStatus
  createdAt: string | null
  totalPrice: number
}

type RestaurantOrderDetail = {
  id: string
  status: OrderStatus
  createdAt: string | null
  clientName: string
  items: {
    id: string
    name: string
    quantity: number
    unitPrice: number
  }[]
  subtotal: number
  deliveryFee: number
  totalPrice: number
  rejectionReason: string | null
}

type OrderListState =
  | { status: 'loading' }
  | { status: 'error'; message: string }
  | { status: 'success'; orders: RestaurantOrder[]; total: number }

type RealtimeState =
  | { status: 'connecting' }
  | { status: 'connected' }
  | { status: 'error'; message: string }

type OrderDetailState =
  | { status: 'closed' }
  | { status: 'loading' }
  | { status: 'error'; message: string }
  | { status: 'success'; order: RestaurantOrderDetail }

type RestaurantOrdersContentProps = {
  restaurantId: string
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

function parseOrder(value: unknown): RestaurantOrder | null {
  if (!isRecord(value)) return null

  const totalPrice = parseAmount(value.total_price)
  const createdAt = value.created_at
  if (
    typeof value.id !== 'string' ||
    !isOrderStatus(value.status) ||
    (createdAt !== null &&
      (typeof createdAt !== 'string' || Number.isNaN(Date.parse(createdAt)))) ||
    totalPrice === null
  ) {
    return null
  }

  return {
    id: value.id,
    status: value.status,
    createdAt,
    totalPrice,
  }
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

function RestaurantOrdersContent({
  restaurantId,
}: RestaurantOrdersContentProps) {
  const [statusFilter, setStatusFilter] = useState<OrderStatus | 'ALL'>('ALL')
  const [page, setPage] = useState(0)
  const [retry, setRetry] = useState(0)
  const [newOrderCount, setNewOrderCount] = useState(0)
  const [actionOrderId, setActionOrderId] = useState<string | null>(null)
  const [rejectionOrderId, setRejectionOrderId] = useState<string | null>(null)
  const [rejectionReason, setRejectionReason] = useState('')
  const [actionError, setActionError] = useState<string | null>(null)
  const [detailState, setDetailState] = useState<OrderDetailState>({
    status: 'closed',
  })
  const [state, setState] = useState<OrderListState>({ status: 'loading' })
  const detailDialogRef = useRef<HTMLDialogElement>(null)
  const [realtimeState, setRealtimeState] = useState<RealtimeState>(() =>
    supabase
      ? { status: 'connecting' }
      : {
          status: 'error',
          message: 'Le service temps réel n’est pas disponible.',
        },
  )

  useEffect(() => {
    let active = true

    const loadOrders = async () => {
      setState({ status: 'loading' })
      if (!supabase) {
        setState({
          status: 'error',
          message: 'Le service des commandes n’est pas disponible.',
        })
        return
      }

      try {
        let query = supabase
          .from('orders')
          .select('id, status, created_at, total_price', { count: 'exact' })
          .eq('restaurant_id', restaurantId)
          .order('created_at', { ascending: false, nullsFirst: false })
          .order('id', { ascending: true })
          .range(page * pageSize, (page + 1) * pageSize - 1)

        if (statusFilter !== 'ALL') {
          query = query.eq('status', statusFilter)
        }

        const { data, error, count } = await query
        if (!active) return

        if (error) {
          setState({
            status: 'error',
            message: `Impossible de charger les commandes : ${error.message}`,
          })
          return
        }

        if (!Array.isArray(data) || !isCount(count)) {
          setState({
            status: 'error',
            message: 'Le service a renvoyé une liste de commandes invalide.',
          })
          return
        }

        if (page > 0 && count <= page * pageSize) {
          setPage(Math.max(0, Math.ceil(count / pageSize) - 1))
          return
        }

        const orders: RestaurantOrder[] = []
        for (const row of data) {
          const order = parseOrder(row)
          if (!order) {
            setState({
              status: 'error',
              message: 'Le service a renvoyé une commande invalide.',
            })
            return
          }
          orders.push(order)
        }

        setState({ status: 'success', orders, total: count })
      } catch (error: unknown) {
        if (!active) return
        const detail = error instanceof Error ? error.message : String(error)
        setState({
          status: 'error',
          message: `Impossible de charger les commandes : ${detail}`,
        })
      }
    }

    void loadOrders()
    return () => {
      active = false
    }
  }, [page, restaurantId, retry, statusFilter])

  useEffect(() => {
    const dialog = detailDialogRef.current
    if (!dialog) return

    if (detailState.status === 'success' && !dialog.open) {
      dialog.showModal()
    } else if (detailState.status !== 'success' && dialog.open) {
      dialog.close()
    }
  }, [detailState])

  useEffect(() => {
    const client = supabase
    if (!client) return

    let active = true

    const channel = client
      .channel(`restaurant-orders-${restaurantId}`)
      .on(
        'postgres_changes',
        {
          event: 'INSERT',
          schema: 'public',
          table: 'orders',
          filter: `restaurant_id=eq.${restaurantId}`,
        },
        (payload) => {
          if (
            !active ||
            !isRecord(payload.new) ||
            payload.new.restaurant_id !== restaurantId
          ) {
            return
          }

          setNewOrderCount((current) => current + 1)
          setPage(0)
          setRetry((current) => current + 1)
        },
      )

    channel.subscribe((status, error) => {
      if (!active) return

      if (status === 'SUBSCRIBED') {
        setRealtimeState({ status: 'connected' })
      } else if (status === 'CHANNEL_ERROR' || status === 'TIMED_OUT') {
        setRealtimeState({
          status: 'error',
          message:
            error?.message ??
            'Impossible de recevoir les nouvelles commandes en temps réel.',
        })
      }
    })

    return () => {
      active = false
      void client.removeChannel(channel)
    }
  }, [restaurantId])

  const openOrderDetail = async (orderId: string) => {
    if (!supabase) {
      setDetailState({
        status: 'error',
        message: 'Le service des commandes n’est pas disponible.',
      })
      return
    }

    setDetailState({ status: 'loading' })
    const { data, error } = await supabase.rpc('restaurant_order_detail', {
      p_order_id: orderId,
    })

    if (error || !isRecord(data)) {
      setDetailState({
        status: 'error',
        message:
          error?.message ??
          'Impossible de charger le détail de cette commande.',
      })
      return
    }

    const subtotal = parseAmount(data.subtotal)
    const deliveryFee = parseAmount(data.delivery_fee)
    const totalPrice = parseAmount(data.total_price)
    if (
      typeof data.id !== 'string' ||
      !isOrderStatus(data.status) ||
      (data.created_at !== null &&
        (typeof data.created_at !== 'string' ||
          Number.isNaN(Date.parse(data.created_at)))) ||
      typeof data.client_name !== 'string' ||
      subtotal === null ||
      deliveryFee === null ||
      totalPrice === null ||
      (data.rejection_reason !== null &&
        typeof data.rejection_reason !== 'string') ||
      !Array.isArray(data.items)
    ) {
      setDetailState({
        status: 'error',
        message: 'Le service a renvoyé un détail de commande invalide.',
      })
      return
    }

    const items: RestaurantOrderDetail['items'] = []
    for (const item of data.items) {
      if (
        !isRecord(item) ||
        typeof item.id !== 'string' ||
        typeof item.name !== 'string' ||
        typeof item.quantity !== 'number' ||
        !Number.isInteger(item.quantity) ||
        item.quantity <= 0
      ) {
        setDetailState({
          status: 'error',
          message: 'Le service a renvoyé une ligne de commande invalide.',
        })
        return
      }

      const unitPrice = parseAmount(item.unit_price)
      if (unitPrice === null) {
        setDetailState({
          status: 'error',
          message: 'Le service a renvoyé un prix de ligne invalide.',
        })
        return
      }

      items.push({
        id: item.id,
        name: item.name,
        quantity: item.quantity,
        unitPrice,
      })
    }

    setDetailState({
      status: 'success',
      order: {
        id: data.id,
        status: data.status,
        createdAt: data.created_at,
        clientName: data.client_name,
        items,
        subtotal,
        deliveryFee,
        totalPrice,
        rejectionReason: data.rejection_reason,
      },
    })
  }

  const acceptOrder = async (orderId: string) => {
    if (!supabase) {
      setActionError('Le service des commandes n’est pas disponible.')
      return
    }

    setActionOrderId(orderId)
    setActionError(null)
    const { error } = await supabase.rpc('restaurant_accept_order', {
      p_order_id: orderId,
    })
    if (error) {
      setActionError(`Impossible d’accepter la commande : ${error.message}`)
      setActionOrderId(null)
      return
    }

    setActionOrderId(null)
    setDetailState({ status: 'closed' })
    setRetry((current) => current + 1)
  }

  const rejectOrder = async (orderId: string) => {
    const reason = rejectionReason.trim()
    if (!reason) {
      setActionError('Le motif de refus est obligatoire.')
      return
    }

    if (!supabase) {
      setActionError('Le service des commandes n’est pas disponible.')
      return
    }

    setActionOrderId(orderId)
    setActionError(null)
    const { error } = await supabase.rpc('restaurant_reject_order', {
      p_order_id: orderId,
      p_reason: reason,
    })
    if (error) {
      setActionError(`Impossible de refuser la commande : ${error.message}`)
      setActionOrderId(null)
      return
    }

    setActionOrderId(null)
    setRejectionOrderId(null)
    setRejectionReason('')
    setDetailState({ status: 'closed' })
    setRetry((current) => current + 1)
  }

  const totalPages =
    state.status === 'success' ? Math.ceil(state.total / pageSize) : 0

  return (
    <section className="admin-orders" aria-label="Commandes du restaurant">
      {newOrderCount > 0 && (
        <div
          className="restaurant-new-order-alert"
          role="status"
          aria-live="polite"
        >
          <span>
            {newOrderCount === 1
              ? 'Une nouvelle commande vient d’arriver.'
              : `${newOrderCount} nouvelles commandes viennent d’arriver.`}
          </span>
          <button
            type="button"
            className="button-secondary"
            onClick={() => {
              setStatusFilter('ALL')
              setPage(0)
              setNewOrderCount(0)
            }}
          >
            Afficher les nouvelles commandes
          </button>
        </div>
      )}

      {realtimeState.status === 'error' && (
        <p className="admin-orders-notice is-error" role="alert">
          {realtimeState.message}
        </p>
      )}

      {actionError && (
        <p className="admin-orders-notice is-error" role="alert">
          {actionError}
        </p>
      )}

      {detailState.status === 'error' && (
        <p className="admin-orders-notice is-error" role="alert">
          {detailState.message}
        </p>
      )}

      <div className="admin-orders-toolbar">
        <div className="admin-order-filter">
          <label htmlFor="restaurant-order-status">Statut</label>
          <select
            id="restaurant-order-status"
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
      </div>

      {state.status === 'loading' ? (
        <div className="admin-orders-message" aria-live="polite">
          <span className="spinner" aria-hidden="true" />
          <p>Chargement des commandes…</p>
        </div>
      ) : state.status === 'error' ? (
        <div className="admin-orders-message">
          <p className="message message-error" role="alert">
            {state.message}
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
            {statusFilter === 'ALL'
              ? 'Aucune commande enregistrée.'
              : 'Aucune commande ne correspond à ce statut.'}
          </p>
        </div>
      ) : (
        <>
          <div className="admin-orders-table-wrap">
            <table className="admin-orders-table">
              <thead>
                <tr>
                  <th scope="col">Commande</th>
                  <th scope="col">Statut</th>
                  <th scope="col">Date</th>
                  <th scope="col">Total</th>
                  <th scope="col">Actions</th>
                </tr>
              </thead>
              <tbody>
                {state.orders.map((order) => (
                  <tr key={order.id}>
                    <th scope="row" title={order.id}>
                      {order.id.slice(0, 8)}
                    </th>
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
                        className="button-secondary restaurant-order-detail-button"
                        onClick={() => void openOrderDetail(order.id)}
                      >
                        Détail
                      </button>
                      {order.status === 'CREATED' &&
                        !(
                          detailState.status === 'success' &&
                          detailState.order.id === order.id
                        ) &&
                        (rejectionOrderId === order.id ? (
                          <form
                            className="restaurant-rejection-form"
                            onSubmit={(event) => {
                              event.preventDefault()
                              void rejectOrder(order.id)
                            }}
                          >
                            <label htmlFor={`rejection-reason-${order.id}`}>
                              Motif du refus
                            </label>
                            <textarea
                              id={`rejection-reason-${order.id}`}
                              value={rejectionReason}
                              onChange={(event) =>
                                setRejectionReason(event.target.value)
                              }
                              required
                              rows={2}
                              disabled={actionOrderId === order.id}
                            />
                            <div>
                              <button
                                type="submit"
                                className="button-primary"
                                disabled={actionOrderId === order.id}
                              >
                                Refuser
                              </button>
                              <button
                                type="button"
                                className="button-secondary"
                                onClick={() => {
                                  setRejectionOrderId(null)
                                  setRejectionReason('')
                                  setActionError(null)
                                }}
                                disabled={actionOrderId === order.id}
                              >
                                Annuler
                              </button>
                            </div>
                          </form>
                        ) : (
                          <div className="restaurant-order-actions">
                            <button
                              type="button"
                              className="button-primary"
                              onClick={() => void acceptOrder(order.id)}
                              disabled={actionOrderId === order.id}
                            >
                              Accepter
                            </button>
                            <button
                              type="button"
                              className="button-secondary"
                              onClick={() => {
                                setRejectionOrderId(order.id)
                                setRejectionReason('')
                                setActionError(null)
                              }}
                              disabled={actionOrderId === order.id}
                            >
                              Refuser
                            </button>
                          </div>
                        ))}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <div className="admin-orders-pagination">
            <span>
              {`${page * pageSize + 1}–${Math.min(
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
        aria-labelledby="restaurant-order-detail-title"
        onClose={() => setDetailState({ status: 'closed' })}
      >
        {detailState.status === 'success' && (
          <>
            <header>
              <div>
                <p className="eyebrow">Détail de commande</p>
                <h2 id="restaurant-order-detail-title">
                  {detailState.order.id}
                </h2>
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
                    <dd>{orderStatusNames[detailState.order.status]}</dd>
                  </div>
                  <div>
                    <dt>Date</dt>
                    <dd>{formatDate(detailState.order.createdAt)}</dd>
                  </div>
                </dl>
              </section>
              <section aria-label="Client">
                <h3>Client</h3>
                <p>{detailState.order.clientName}</p>
              </section>
              <section aria-label="Lignes de commande">
                <h3>Plats et quantités</h3>
                {detailState.order.items.length === 0 ? (
                  <p>Aucune ligne de commande.</p>
                ) : (
                  <ul className="restaurant-order-items">
                    {detailState.order.items.map((item) => (
                      <li key={item.id}>
                        <span>
                          {item.quantity} × {item.name}
                        </span>
                        <strong>
                          {formatAmount(item.quantity * item.unitPrice)}
                        </strong>
                      </li>
                    ))}
                  </ul>
                )}
              </section>
              <section aria-label="Montants">
                <h3>Montants</h3>
                <dl>
                  <div>
                    <dt>Sous-total</dt>
                    <dd>{formatAmount(detailState.order.subtotal)}</dd>
                  </div>
                  <div>
                    <dt>Frais de livraison</dt>
                    <dd>{formatAmount(detailState.order.deliveryFee)}</dd>
                  </div>
                  <div>
                    <dt>Total</dt>
                    <dd>{formatAmount(detailState.order.totalPrice)}</dd>
                  </div>
                </dl>
              </section>
              {detailState.order.rejectionReason && (
                <section aria-label="Motif de refus">
                  <h3>Motif de refus</h3>
                  <p>{detailState.order.rejectionReason}</p>
                </section>
              )}
              {detailState.order.status === 'CREATED' && (
                <section aria-label="Actions de commande">
                  <h3>Actions</h3>
                  {rejectionOrderId === detailState.order.id ? (
                    <form
                      className="restaurant-rejection-form"
                      onSubmit={(event) => {
                        event.preventDefault()
                        void rejectOrder(detailState.order.id)
                      }}
                    >
                      <label htmlFor="restaurant-detail-rejection-reason">
                        Motif du refus
                      </label>
                      <textarea
                        id="restaurant-detail-rejection-reason"
                        value={rejectionReason}
                        onChange={(event) =>
                          setRejectionReason(event.target.value)
                        }
                        required
                        rows={3}
                        disabled={actionOrderId === detailState.order.id}
                      />
                      <div>
                        <button
                          type="submit"
                          className="button-primary"
                          disabled={actionOrderId === detailState.order.id}
                        >
                          Refuser
                        </button>
                        <button
                          type="button"
                          className="button-secondary"
                          onClick={() => {
                            setRejectionOrderId(null)
                            setRejectionReason('')
                          }}
                          disabled={actionOrderId === detailState.order.id}
                        >
                          Annuler
                        </button>
                      </div>
                    </form>
                  ) : (
                    <div className="restaurant-order-actions">
                      <button
                        type="button"
                        className="button-primary"
                        onClick={() => void acceptOrder(detailState.order.id)}
                        disabled={actionOrderId === detailState.order.id}
                      >
                        Accepter
                      </button>
                      <button
                        type="button"
                        className="button-secondary"
                        onClick={() => {
                          setRejectionOrderId(detailState.order.id)
                          setRejectionReason('')
                        }}
                        disabled={actionOrderId === detailState.order.id}
                      >
                        Refuser
                      </button>
                    </div>
                  )}
                </section>
              )}
            </div>
          </>
        )}
      </dialog>
    </section>
  )
}

export default RestaurantOrdersContent
