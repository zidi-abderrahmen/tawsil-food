import { useEffect, useState, type MouseEvent } from 'react'
import '../admin/AdminArea.css'
import { supabase } from '../lib/supabase'
import RestaurantCategoriesContent from './RestaurantCategoriesContent'
import RestaurantMenuItemsContent from './RestaurantMenuItemsContent'
import RestaurantOrdersContent from './RestaurantOrdersContent'
import RestaurantProfileContent from './RestaurantProfileContent'

type RestaurantAreaProps = {
  displayName: string
  email: string
  currentUserId: string
  currentPath: string
  signOutError: string
  onNavigate: (path: string) => void
  onSignOut: () => void
}

type RestaurantNameState =
  | { status: 'loading' }
  | { status: 'success'; id: string; name: string }
  | { status: 'error'; message: string }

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

type RestaurantDashboardOrder = {
  id: string
  status: OrderStatus
  createdAt: string | null
  totalPrice: number
}

type RestaurantDashboardData = {
  orderCounts: Record<OrderStatus, number>
  revenue: number
  recentOrders: RestaurantDashboardOrder[]
}

type RestaurantDashboardState =
  | { status: 'loading' }
  | { status: 'error'; message: string }
  | { status: 'success'; data: RestaurantDashboardData }

const restaurantHomePage = {
  path: '/restaurant',
  label: 'Accueil',
  title: 'Espace Restaurant',
  description: 'Utilisez le menu pour accéder aux différentes sections de votre espace.',
} as const

const restaurantPages = [
  {
    path: '/restaurant/orders',
    label: 'Commandes',
    title: 'Commandes',
    description: 'Traitez les commandes reçues en temps réel.',
  },
  {
    path: '/restaurant/profile',
    label: 'Mon restaurant',
    title: 'Mon restaurant',
    description: 'Mettez à jour votre identité et votre adresse.',
  },
  {
    path: '/restaurant/categories',
    label: 'Catégories',
    title: 'Catégories',
    description: 'Organisez votre menu et les familles de plats.',
  },
  {
    path: '/restaurant/menu-items',
    label: 'Plats',
    title: 'Plats',
    description: 'Gérez les offres, disponibilités et visuels.',
  },
] as const

const orderStatusLabels: Record<OrderStatus, string> = {
  CREATED: 'Créées',
  ACCEPTED: 'Acceptées',
  AVAILABLE_FOR_DELIVERY: 'En attente d’un livreur',
  ASSIGNED: 'Livreur assigné',
  PICKED_UP: 'Récupérées',
  DELIVERED: 'Livrées',
  REJECTED: 'Refusées',
  CANCELLED: 'Annulées',
}

const isRecord = (value: unknown): value is Record<string, unknown> =>
  typeof value === 'object' && value !== null && !Array.isArray(value)

const isOrderStatus = (value: unknown): value is OrderStatus =>
  typeof value === 'string' && orderStatuses.some((status) => status === value)

const parseAmount = (value: unknown): number | null => {
  if (typeof value === 'number' && Number.isFinite(value)) return value
  if (typeof value === 'string' && value.trim() !== '') {
    const parsed = Number(value)
    if (Number.isFinite(parsed)) return parsed
  }
  return null
}

const formatAmount = (value: number) =>
  `${value.toLocaleString('fr-TN', {
    minimumFractionDigits: 3,
    maximumFractionDigits: 3,
  })} DT`

function RestaurantDashboard({
  restaurantId,
}: {
  restaurantId: string
}) {
  const [retry, setRetry] = useState(0)
  const [state, setState] = useState<RestaurantDashboardState>({
    status: 'loading',
  })

  useEffect(() => {
    let active = true

    const loadDashboard = async () => {
      setState({ status: 'loading' })
      if (!supabase) {
        setState({
          status: 'error',
          message: 'Le service du tableau de bord n’est pas disponible.',
        })
        return
      }

      try {
        const { data, error } = await supabase
          .from('orders')
          .select('id, status, created_at, total_price')
          .eq('restaurant_id', restaurantId)
          .order('created_at', { ascending: false, nullsFirst: false })
          .order('id', { ascending: true })

        if (!active) return
        if (error || !Array.isArray(data)) {
          setState({
            status: 'error',
            message: `Impossible de charger le tableau de bord : ${
              error?.message ?? 'réponse invalide'
            }`,
          })
          return
        }

        const orderCounts = Object.fromEntries(
          orderStatuses.map((status) => [status, 0]),
        ) as Record<OrderStatus, number>
        let revenue = 0
        const orders: RestaurantDashboardOrder[] = []

        for (const row of data) {
          if (
            !isRecord(row) ||
            typeof row.id !== 'string' ||
            !isOrderStatus(row.status)
          ) {
            setState({
              status: 'error',
              message: 'Le service a renvoyé une commande invalide.',
            })
            return
          }

          const totalPrice = parseAmount(row.total_price)
          const createdAt = row.created_at
          if (
            totalPrice === null ||
            (createdAt !== null &&
              (typeof createdAt !== 'string' ||
                Number.isNaN(Date.parse(createdAt))))
          ) {
            setState({
              status: 'error',
              message: 'Le service a renvoyé des données de commande invalides.',
            })
            return
          }

          orderCounts[row.status] += 1
          revenue += totalPrice
          orders.push({
            id: row.id,
            status: row.status,
            createdAt,
            totalPrice,
          })
        }

        setState({
          status: 'success',
          data: {
            orderCounts,
            revenue,
            recentOrders: orders.slice(0, 5),
          },
        })
      } catch (error: unknown) {
        if (!active) return
        const detail = error instanceof Error ? error.message : String(error)
        setState({
          status: 'error',
          message: `Impossible de charger le tableau de bord : ${detail}`,
        })
      }
    }

    void loadDashboard()
    return () => {
      active = false
    }
  }, [restaurantId, retry])

  useEffect(() => {
    if (!supabase) return

    const channel = supabase
      .channel(`restaurant-dashboard-${restaurantId}`)
      .on(
        'postgres_changes',
        {
          event: '*',
          schema: 'public',
          table: 'orders',
          filter: `restaurant_id=eq.${restaurantId}`,
        },
        () => setRetry((value) => value + 1),
      )
      .subscribe()

    return () => {
      void supabase?.removeChannel(channel)
    }
  }, [restaurantId])

  if (state.status === 'loading') {
    return (
      <section className="dashboard-message" aria-live="polite">
        <span className="spinner" aria-hidden="true" />
        <p>Chargement des données du tableau de bord…</p>
      </section>
    )
  }

  if (state.status === 'error') {
    return (
      <section className="dashboard-message" aria-live="polite">
        <p className="message message-error" role="alert">{state.message}</p>
        <button type="button" className="button-secondary" onClick={() => setRetry((value) => value + 1)}>
          Réessayer
        </button>
      </section>
    )
  }

  const { data } = state
  const totalOrders = Object.values(data.orderCounts).reduce(
    (total, count) => total + count,
    0,
  )
  const activeOrders =
    data.orderCounts.CREATED +
    data.orderCounts.ACCEPTED +
    data.orderCounts.AVAILABLE_FOR_DELIVERY +
    data.orderCounts.ASSIGNED +
    data.orderCounts.PICKED_UP

  return (
    <div className="admin-dashboard" aria-live="polite">
      <section className="dashboard-stat-grid" aria-label="Indicateurs du restaurant">
        <article className="dashboard-stat">
          <span>Total des commandes</span>
          <strong>{totalOrders.toLocaleString('fr-TN')}</strong>
        </article>
        <article className="dashboard-stat">
          <span>Commandes actives</span>
          <strong>{activeOrders.toLocaleString('fr-TN')}</strong>
        </article>
        <article className="dashboard-stat">
          <span>À traiter</span>
          <strong>{data.orderCounts.CREATED.toLocaleString('fr-TN')}</strong>
        </article>
        <article className="dashboard-stat">
          <span>Chiffre d’affaires</span>
          <strong>{formatAmount(data.revenue)}</strong>
        </article>
      </section>

      <section className="dashboard-panel" aria-labelledby="restaurant-order-counts-title">
        <h2 id="restaurant-order-counts-title">Commandes par statut</h2>
        <ul className="dashboard-status-list">
          {orderStatuses.map((status) => (
            <li key={status}>
              <span>{orderStatusLabels[status]}</span>
              <strong>{data.orderCounts[status].toLocaleString('fr-TN')}</strong>
            </li>
          ))}
        </ul>
      </section>

      <section className="dashboard-panel" aria-labelledby="restaurant-recent-orders-title">
        <h2 id="restaurant-recent-orders-title">Commandes récentes</h2>
        {data.recentOrders.length === 0 ? (
          <p className="dashboard-empty">Aucune commande pour le moment.</p>
        ) : (
          <div className="dashboard-table-wrap">
            <table className="dashboard-table">
              <thead>
                <tr>
                  <th scope="col">Commande</th>
                  <th scope="col">Statut</th>
                  <th scope="col">Date</th>
                  <th scope="col">Total</th>
                </tr>
              </thead>
              <tbody>
                {data.recentOrders.map((order) => (
                  <tr key={order.id}>
                    <th scope="row">{order.id.slice(0, 8)}</th>
                    <td>{orderStatusLabels[order.status]}</td>
                    <td>
                      {order.createdAt
                        ? new Date(order.createdAt).toLocaleString('fr-TN', {
                            dateStyle: 'short',
                            timeStyle: 'short',
                          })
                        : '—'}
                    </td>
                    <td>{formatAmount(order.totalPrice)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </div>
  )
}

function RestaurantArea({
  displayName,
  email,
  currentUserId,
  currentPath,
  signOutError,
  onNavigate,
  onSignOut,
}: RestaurantAreaProps) {
  const [restaurantName, setRestaurantName] = useState<RestaurantNameState>({
    status: 'loading',
  })
  const [mobileNavigationOpen, setMobileNavigationOpen] = useState(false)

  useEffect(() => {
    let active = true

    const loadRestaurantName = async () => {
      if (!supabase) {
        setRestaurantName({
          status: 'error',
          message: 'Le service des restaurants n’est pas disponible.',
        })
        return
      }

      try {
        const { data, error } = await supabase
          .from('restaurants')
          .select('id, nom')
          .eq('owner_id', currentUserId)
          .limit(2)

        if (!active) return

        if (error) {
          setRestaurantName({
            status: 'error',
            message: `Impossible de charger le nom du restaurant : ${error.message}`,
          })
        } else if (
          !Array.isArray(data) ||
          data.length !== 1 ||
          typeof data[0]?.id !== 'string' ||
          typeof data[0]?.nom !== 'string' ||
          !data[0].nom.trim()
        ) {
          setRestaurantName({
            status: 'error',
            message:
              data?.length > 1
                ? 'Plusieurs restaurants sont associés à ce compte. Contactez un administrateur.'
                : 'Aucun restaurant n’est associé à ce compte.',
          })
        } else {
          setRestaurantName({
            status: 'success',
            id: data[0].id,
            name: data[0].nom,
          })
        }
      } catch (error: unknown) {
        if (!active) return
        const detail = error instanceof Error ? error.message : String(error)
        setRestaurantName({
          status: 'error',
          message: `Impossible de charger le nom du restaurant : ${detail}`,
        })
      }
    }

    void loadRestaurantName()
    return () => {
      active = false
    }
  }, [currentUserId])

  const activePage =
    currentPath === restaurantHomePage.path
      ? restaurantHomePage
      : restaurantPages.find((page) => currentPath === page.path) ??
        restaurantHomePage

  const renderContent = () => {
    if (activePage.path === '/restaurant/orders') {
      if (restaurantName.status === 'success') {
        return <RestaurantOrdersContent restaurantId={restaurantName.id} />
      }

      if (restaurantName.status === 'loading') {
        return (
          <div className="admin-orders-message" aria-live="polite">
            <span className="spinner" aria-hidden="true" />
            <p>Chargement des commandes…</p>
          </div>
        )
      }

      return null
    }

    if (activePage.path === '/restaurant/profile') {
      return <RestaurantProfileContent currentUserId={currentUserId} />
    }

    if (activePage.path === '/restaurant/categories') {
      if (restaurantName.status === 'success') {
        return <RestaurantCategoriesContent restaurantId={restaurantName.id} />
      }

      if (restaurantName.status === 'loading') {
        return (
          <div className="admin-orders-message" aria-live="polite">
            <span className="spinner" aria-hidden="true" />
            <p>Chargement du restaurant…</p>
          </div>
        )
      }

      return null
    }

    if (activePage.path === '/restaurant/menu-items') {
      if (restaurantName.status === 'success') {
        return <RestaurantMenuItemsContent restaurantId={restaurantName.id} />
      }

      if (restaurantName.status === 'loading') {
        return (
          <div className="admin-orders-message" aria-live="polite">
            <span className="spinner" aria-hidden="true" />
            <p>Chargement du restaurant…</p>
          </div>
        )
      }

      return null
    }

    if (restaurantName.status === 'success') {
      return <RestaurantDashboard restaurantId={restaurantName.id} />
    }

    if (restaurantName.status === 'loading') {
      return (
        <div className="admin-orders-message" aria-live="polite">
          <span className="spinner" aria-hidden="true" />
          <p>Chargement du restaurant…</p>
        </div>
      )
    }

    return null
  }

  const navigateFromLink = (
    event: MouseEvent<HTMLAnchorElement>,
    path: string,
  ) => {
    if (
      event.button !== 0 ||
      event.metaKey ||
      event.ctrlKey ||
      event.shiftKey ||
      event.altKey
    ) {
      return
    }

    event.preventDefault()
    setMobileNavigationOpen(false)
    onNavigate(path)
  }

  return (
    <div className="admin-shell">
      <aside className="admin-sidebar">
        <div className="admin-sidebar-header">
          <a
            className="admin-brand"
            href="/restaurant"
            onClick={(event) => navigateFromLink(event, '/restaurant')}
          >
            <span className="brand-mark" aria-hidden="true">T</span>
            <span>
              <strong>TawsilFood</strong>
              <small>Restaurant</small>
            </span>
          </a>
          <button
            type="button"
            className="admin-menu-toggle"
            aria-expanded={mobileNavigationOpen}
            aria-controls="admin-navigation"
            aria-label={mobileNavigationOpen ? 'Fermer le menu' : 'Ouvrir le menu'}
            onClick={() => setMobileNavigationOpen((open) => !open)}
          >
            <span aria-hidden="true" />
            <span aria-hidden="true" />
            <span aria-hidden="true" />
          </button>
        </div>

        <nav
          id="admin-navigation"
          className={`admin-navigation${mobileNavigationOpen ? ' is-open' : ''}`}
          aria-label="Navigation Restaurant"
        >
          <p className="admin-navigation-label">Espace Restaurant</p>
          <a
            className={`admin-navigation-link${currentPath === restaurantHomePage.path ? ' is-active' : ''}`}
            href={restaurantHomePage.path}
            aria-current={currentPath === restaurantHomePage.path ? 'page' : undefined}
            onClick={(event) => navigateFromLink(event, restaurantHomePage.path)}
          >
            Tableau de bord
          </a>
          {restaurantPages.map((page) => (
            <a
              key={page.path}
              className={`admin-navigation-link${currentPath === page.path ? ' is-active' : ''}`}
              href={page.path}
              aria-current={currentPath === page.path ? 'page' : undefined}
              onClick={(event) => navigateFromLink(event, page.path)}
            >
              {page.label}
            </a>
          ))}
        </nav>

        <p className="admin-sidebar-note">
          Accès réservé aux comptes restaurateur actifs.
        </p>
      </aside>

      <div className="admin-main">
        <header className="admin-header">
          <div>
            <p className="admin-header-kicker">Restaurant</p>
            <p className="admin-header-title">
              {restaurantName.status === 'success'
                ? restaurantName.name
                : restaurantName.status === 'loading'
                  ? 'Chargement du restaurant…'
                  : 'Restaurant indisponible'}
            </p>
          </div>

          <div className="admin-account">
            <div className="admin-account-copy">
              <span>{displayName || email}</span>
              <small>Restaurateur</small>
            </div>
            <button type="button" className="button-secondary" onClick={onSignOut}>
              Se déconnecter
            </button>
          </div>
        </header>

        <main className="admin-content">
          <p className="eyebrow">Espace Restaurant</p>
          <h1>{activePage.title}</h1>
          <p className="admin-page-description">
            {activePage.description}
          </p>
          {signOutError && (
            <p className="message message-error" role="alert">{signOutError}</p>
          )}
          {restaurantName.status === 'error' && (
            <p className="message message-error" role="alert">
              {restaurantName.message}
            </p>
          )}
          {renderContent()}
        </main>
      </div>
    </div>
  )
}

export default RestaurantArea
