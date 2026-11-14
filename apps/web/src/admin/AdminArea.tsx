import { useEffect, useState } from 'react'
import { supabase } from '../lib/supabase'
import './AdminArea.css'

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
const userRoles = ['ADMIN', 'RESTAURANT_OWNER', 'CLIENT', 'DELIVERY'] as const
const userStatuses = ['PENDING', 'ACTIVE', 'SUSPENDED'] as const

type OrderStatus = (typeof orderStatuses)[number]
type UserRole = (typeof userRoles)[number]
type UserStatus = (typeof userStatuses)[number]

type RecentOrder = {
  id: string
  status: OrderStatus
  createdAt: string
  totalPrice: string
  restaurantName: string
  clientName: string
}

type DashboardData = {
  orderCounts: Record<OrderStatus, number>
  userCounts: Record<UserRole, Record<UserStatus, number>>
  activeRestaurants: number
  pendingDeliveryAccounts: number
  platformProfit: string
  recentOrders: RecentOrder[]
}

type DashboardState =
  | { status: 'loading' }
  | { status: 'error' }
  | { status: 'success'; data: DashboardData }

type AdminAreaProps = {
  displayName: string
  email: string
  currentPath: string
  signOutError: string
  onNavigate: (path: string) => void
  onSignOut: () => void
}

const orderStatusLabels: Record<OrderStatus, string> = {
  CREATED: 'Créée',
  ACCEPTED: 'Acceptée',
  AVAILABLE_FOR_DELIVERY: 'En attente d’un livreur',
  ASSIGNED: 'Livreur assigné',
  PICKED_UP: 'Récupérée',
  DELIVERED: 'Livrée',
  REJECTED: 'Refusée',
  CANCELLED: 'Annulée',
}

const userRoleLabels: Record<UserRole, string> = {
  ADMIN: 'Administration',
  RESTAURANT_OWNER: 'Restaurateurs',
  CLIENT: 'Clients',
  DELIVERY: 'Livreurs',
}

const userStatusLabels: Record<UserStatus, string> = {
  PENDING: 'En attente',
  ACTIVE: 'Actifs',
  SUSPENDED: 'Suspendus',
}

const adminPages = [
  {
    path: '/admin',
    label: 'Tableau de bord',
    title: 'Tableau de bord',
    description: 'Vue d’ensemble de la plateforme.',
  },
  {
    path: '/admin/users',
    label: 'Utilisateurs',
    title: 'Utilisateurs',
    description: 'Consultez et filtrez les comptes de la plateforme.',
  },
  {
    path: '/admin/restaurants',
    label: 'Restaurants',
    title: 'Restaurants',
    description: 'Consultez et gérez les restaurants de la plateforme.',
  },
] as const

const isRecord = (value: unknown): value is Record<string, unknown> =>
  typeof value === 'object' && value !== null && !Array.isArray(value)

const isCount = (value: unknown): value is number =>
  typeof value === 'number' && Number.isSafeInteger(value) && value >= 0

const isOrderStatus = (value: unknown): value is OrderStatus =>
  typeof value === 'string' && orderStatuses.some((status) => status === value)

const isMoney = (value: unknown): value is string =>
  typeof value === 'string' && /^\d+(?:\.\d{1,3})?$/.test(value)

function parseCounts<T extends string>(
  value: unknown,
  keys: readonly T[],
): Record<T, number> | null {
  if (!isRecord(value)) return null

  const counts = {} as Record<T, number>
  for (const key of keys) {
    if (!isCount(value[key])) return null
    counts[key] = value[key]
  }
  return counts
}

function parseDashboardData(value: unknown): DashboardData | null {
  if (!isRecord(value)) return null

  const orderCounts = parseCounts(value.order_counts, orderStatuses)
  const rawUserCounts = value.user_counts
  const activeRestaurants = value.active_restaurants
  const pendingDeliveryAccounts = value.pending_delivery_accounts
  const platformProfit = value.platform_profit
  const rawRecentOrders = value.recent_orders

  if (
    !orderCounts ||
    !isRecord(rawUserCounts) ||
    !isCount(activeRestaurants) ||
    !isCount(pendingDeliveryAccounts) ||
    !isMoney(platformProfit) ||
    !Array.isArray(rawRecentOrders)
  ) {
    return null
  }

  const userCounts = {} as Record<UserRole, Record<UserStatus, number>>
  for (const role of userRoles) {
    const roleCounts = parseCounts(rawUserCounts[role], userStatuses)
    if (!roleCounts) return null
    userCounts[role] = roleCounts
  }

  const recentOrders: RecentOrder[] = []
  for (const order of rawRecentOrders) {
    if (
      !isRecord(order) ||
      typeof order.id !== 'string' ||
      !isOrderStatus(order.status) ||
      typeof order.created_at !== 'string' ||
      Number.isNaN(Date.parse(order.created_at)) ||
      !isMoney(order.total_price) ||
      typeof order.restaurant_name !== 'string' ||
      typeof order.client_name !== 'string'
    ) {
      return null
    }

    recentOrders.push({
      id: order.id,
      status: order.status,
      createdAt: order.created_at,
      totalPrice: order.total_price,
      restaurantName: order.restaurant_name,
      clientName: order.client_name,
    })
  }

  return {
    orderCounts,
    userCounts,
    activeRestaurants,
    pendingDeliveryAccounts,
    platformProfit,
    recentOrders,
  }
}

function formatMoney(value: string) {
  const [whole, fraction = ''] = value.split('.')
  const formattedWhole = new Intl.NumberFormat('fr-TN', {
    maximumFractionDigits: 0,
  }).format(Number(whole))
  return `${formattedWhole},${fraction.padEnd(3, '0')} DT`
}

function DashboardContent({
  state,
  onRetry,
}: {
  state: DashboardState
  onRetry: () => void
}) {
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
        <p className="message message-error" role="alert">
          Impossible de charger le tableau de bord. Vérifiez la connexion puis réessayez.
        </p>
        <button type="button" className="button-secondary" onClick={onRetry}>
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

  return (
    <div className="admin-dashboard" aria-live="polite">
      <section className="dashboard-stat-grid" aria-label="Indicateurs principaux">
        <article className="dashboard-stat">
          <span>Total des commandes</span>
          <strong>{totalOrders.toLocaleString('fr-TN')}</strong>
        </article>
        <article className="dashboard-stat">
          <span>Restaurants actifs</span>
          <strong>{data.activeRestaurants.toLocaleString('fr-TN')}</strong>
        </article>
        <article className="dashboard-stat">
          <span>Livreurs en attente</span>
          <strong>{data.pendingDeliveryAccounts.toLocaleString('fr-TN')}</strong>
        </article>
        <article className="dashboard-stat">
          <span>Bénéfice plateforme</span>
          <strong>{formatMoney(data.platformProfit)}</strong>
        </article>
      </section>

      <section className="dashboard-panel" aria-labelledby="order-counts-title">
        <h2 id="order-counts-title">Commandes par statut</h2>
        <ul className="dashboard-status-list">
          {orderStatuses.map((status) => (
            <li key={status}>
              <span>{orderStatusLabels[status]}</span>
              <strong>{data.orderCounts[status].toLocaleString('fr-TN')}</strong>
            </li>
          ))}
        </ul>
      </section>

      <section className="dashboard-panel" aria-labelledby="user-counts-title">
        <h2 id="user-counts-title">Utilisateurs par rôle et statut</h2>
        <div className="dashboard-table-wrap">
          <table className="dashboard-table">
            <thead>
              <tr>
                <th scope="col">Rôle</th>
                {userStatuses.map((status) => (
                  <th scope="col" key={status}>{userStatusLabels[status]}</th>
                ))}
                <th scope="col">Total</th>
              </tr>
            </thead>
            <tbody>
              {userRoles.map((role) => {
                const counts = data.userCounts[role]
                const total = userStatuses.reduce(
                  (sum, status) => sum + counts[status],
                  0,
                )
                return (
                  <tr key={role}>
                    <th scope="row">{userRoleLabels[role]}</th>
                    {userStatuses.map((status) => (
                      <td key={status}>{counts[status].toLocaleString('fr-TN')}</td>
                    ))}
                    <td>{total.toLocaleString('fr-TN')}</td>
                  </tr>
                )
              })}
            </tbody>
          </table>
        </div>
      </section>

      <section className="dashboard-panel" aria-labelledby="recent-orders-title">
        <h2 id="recent-orders-title">Commandes récentes</h2>
        {data.recentOrders.length === 0 ? (
          <p className="dashboard-empty">Aucune commande pour le moment.</p>
        ) : (
          <div className="dashboard-table-wrap">
            <table className="dashboard-table">
              <thead>
                <tr>
                  <th scope="col">Commande</th>
                  <th scope="col">Client</th>
                  <th scope="col">Restaurant</th>
                  <th scope="col">Statut</th>
                  <th scope="col">Date</th>
                  <th scope="col">Total</th>
                </tr>
              </thead>
              <tbody>
                {data.recentOrders.map((order) => (
                  <tr key={order.id}>
                    <th scope="row">{order.id.slice(0, 8)}</th>
                    <td>{order.clientName}</td>
                    <td>{order.restaurantName}</td>
                    <td>{orderStatusLabels[order.status]}</td>
                    <td>
                      {new Date(order.createdAt).toLocaleString('fr-TN', {
                        dateStyle: 'short',
                        timeStyle: 'short',
                      })}
                    </td>
                    <td>{formatMoney(order.totalPrice)}</td>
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

function AdminArea({
  displayName,
  email,
  currentPath,
  signOutError,
  onNavigate,
  onSignOut,
}: AdminAreaProps) {
  const [dashboardState, setDashboardState] =
    useState<DashboardState>({ status: 'loading' })
  const [dashboardRetry, setDashboardRetry] = useState(0)
  const activePage =
    adminPages.find((page) => page.path === currentPath) ?? adminPages[0]

  useEffect(() => {
    if (currentPath !== '/admin') return

    let active = true
    const loadDashboard = async () => {
      setDashboardState({ status: 'loading' })
      if (!supabase) {
        setDashboardState({ status: 'error' })
        return
      }

      try {
        const { data, error } = await supabase.rpc('admin_dashboard_summary')
        if (!active) return
        if (error) {
          setDashboardState({ status: 'error' })
          return
        }

        const parsedData = parseDashboardData(data)
        setDashboardState(
          parsedData
            ? { status: 'success', data: parsedData }
            : { status: 'error' },
        )
      } catch {
        if (active) setDashboardState({ status: 'error' })
      }
    }

    void loadDashboard()
    return () => {
      active = false
    }
  }, [currentPath, dashboardRetry])

  const navigateFromLink = (
    event: React.MouseEvent<HTMLAnchorElement>,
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
    onNavigate(path)
  }

  return (
    <div className="admin-shell">
      <aside className="admin-sidebar">
        <a
          className="admin-brand"
          href="/admin"
          onClick={(event) => navigateFromLink(event, '/admin')}
        >
          <span className="brand-mark" aria-hidden="true">T</span>
          <span>
            <strong>TawsilFood</strong>
            <small>Administration</small>
          </span>
        </a>

        <nav className="admin-navigation" aria-label="Navigation Administration">
          <p className="admin-navigation-label">Espace Admin</p>
          {adminPages.map((page) => (
            <a
              key={page.path}
              className={`admin-navigation-link${activePage.path === page.path ? ' is-active' : ''}`}
              href={page.path}
              aria-current={activePage.path === page.path ? 'page' : undefined}
              onClick={(event) => navigateFromLink(event, page.path)}
            >
              {page.label}
            </a>
          ))}
        </nav>

        <p className="admin-sidebar-note">
          Accès réservé aux comptes ADMIN actifs.
        </p>
      </aside>

      <div className="admin-main">
        <header className="admin-header">
          <div>
            <p className="admin-header-kicker">Administration</p>
            <p className="admin-header-title">{activePage.label}</p>
          </div>
          <div className="admin-account">
            <div className="admin-account-copy">
              <span>{displayName || email}</span>
              <small>ADMIN</small>
            </div>
            <button
              type="button"
              className="button-secondary"
              onClick={onSignOut}
            >
              Se déconnecter
            </button>
          </div>
        </header>

        <main className="admin-content">
          <p className="eyebrow">Espace Administration</p>
          <h1>{activePage.title}</h1>
          <p className="admin-page-description">{activePage.description}</p>

          {signOutError && (
            <p className="message message-error" role="alert">{signOutError}</p>
          )}

          {activePage.path === '/admin' ? (
            <DashboardContent
              state={dashboardState}
              onRetry={() => setDashboardRetry((retry) => retry + 1)}
            />
          ) : (
            <section className="admin-placeholder" aria-live="polite">
              <span className="notice-indicator" aria-hidden="true" />
              <div>
                <h2>Zone prête</h2>
                <p>
                  Les données et actions de cette section seront ajoutées dans
                  les étapes suivantes.
                </p>
              </div>
            </section>
          )}
        </main>
      </div>
    </div>
  )
}

export default AdminArea
