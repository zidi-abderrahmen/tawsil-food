import { useEffect, useState } from 'react'
import { supabase } from '../lib/supabase'
import RestaurantOwnersContent from './RestaurantOwnersContent'
import RestaurantsContent from './RestaurantsContent'
import OrdersContent from './OrdersContent'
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

type AdminUser = {
  id: string
  nom: string
  prenom: string
  email: string
  telephone: string | null
  role: UserRole
  status: UserStatus
  createdAt: string | null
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

type UserListState =
  | { status: 'loading' }
  | { status: 'error' }
  | { status: 'success'; users: AdminUser[]; total: number }

type UserActionNotice = {
  status: 'success' | 'error'
  message: string
}

type AdminAreaProps = {
  displayName: string
  email: string
  currentUserId: string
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

const userStatusNames: Record<UserStatus, string> = {
  PENDING: 'En attente',
  ACTIVE: 'Actif',
  SUSPENDED: 'Suspendu',
}

const userPageSize = 20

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
  {
    path: '/admin/restaurant-owners',
    label: 'Restaurateurs',
    title: 'Comptes restaurateurs',
    description: 'Consultez les restaurateurs et créez leur compte avec le restaurant associé.',
  },
  {
    path: '/admin/delivery-accounts',
    label: 'Livreurs',
    title: 'Comptes livreurs',
    description: 'Consultez les livreurs par statut et gérez leur accès à la plateforme.',
  },
  {
    path: '/admin/orders',
    label: 'Commandes',
    title: 'Toutes les commandes',
    description: 'Consultez et filtrez les commandes de la plateforme.',
  },
] as const

const isRecord = (value: unknown): value is Record<string, unknown> =>
  typeof value === 'object' && value !== null && !Array.isArray(value)

const isCount = (value: unknown): value is number =>
  typeof value === 'number' && Number.isSafeInteger(value) && value >= 0

const isOrderStatus = (value: unknown): value is OrderStatus =>
  typeof value === 'string' && orderStatuses.some((status) => status === value)

const isUserRole = (value: unknown): value is UserRole =>
  typeof value === 'string' && userRoles.some((role) => role === value)

const isUserStatus = (value: unknown): value is UserStatus =>
  typeof value === 'string' && userStatuses.some((status) => status === value)

const isMoney = (value: unknown): value is string =>
  typeof value === 'string' && /^\d+(?:\.\d{1,3})?$/.test(value)

function parseAdminUser(value: unknown): AdminUser | null {
  if (!isRecord(value)) return null

  const createdAt = value.created_at
  if (
    typeof value.id !== 'string' ||
    typeof value.nom !== 'string' ||
    typeof value.prenom !== 'string' ||
    typeof value.email !== 'string' ||
    (value.telephone !== null && typeof value.telephone !== 'string') ||
    !isUserRole(value.role) ||
    !isUserStatus(value.status) ||
    (createdAt !== null &&
      (typeof createdAt !== 'string' || Number.isNaN(Date.parse(createdAt))))
  ) {
    return null
  }

  return {
    id: value.id,
    nom: value.nom,
    prenom: value.prenom,
    email: value.email,
    telephone: value.telephone,
    role: value.role,
    status: value.status,
    createdAt,
  }
}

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

function UsersContent({
  currentUserId,
  fixedRole = 'ALL',
}: {
  currentUserId: string
  fixedRole?: UserRole | 'ALL'
}) {
  const [roleFilter, setRoleFilter] = useState<UserRole | 'ALL'>(fixedRole)
  const [statusFilter, setStatusFilter] = useState<UserStatus | 'ALL'>('ALL')
  const [page, setPage] = useState(0)
  const [retry, setRetry] = useState(0)
  const [state, setState] = useState<UserListState>({ status: 'loading' })
  const [updatingUserId, setUpdatingUserId] = useState<string | null>(null)
  const [actionNotice, setActionNotice] = useState<UserActionNotice | null>(null)

  useEffect(() => {
    let active = true
    const loadUsers = async () => {
      setState({ status: 'loading' })
      if (!supabase) {
        setState({ status: 'error' })
        return
      }

      try {
        let query = supabase
          .from('users')
          .select('id, nom, prenom, email, telephone, role, status, created_at', {
            count: 'exact',
          })
          .order('created_at', { ascending: false, nullsFirst: false })
          .order('id', { ascending: true })
          .range(page * userPageSize, (page + 1) * userPageSize - 1)

        if (roleFilter !== 'ALL') query = query.eq('role', roleFilter)
        if (statusFilter !== 'ALL') query = query.eq('status', statusFilter)

        const { data, error, count } = await query
        if (!active) return
        if (error || !Array.isArray(data) || !isCount(count)) {
          setState({ status: 'error' })
          return
        }
        if (page > 0 && count <= page * userPageSize) {
          setPage(Math.max(0, Math.ceil(count / userPageSize) - 1))
          return
        }

        const users: AdminUser[] = []
        for (const row of data) {
          const user = parseAdminUser(row)
          if (!user) {
            setState({ status: 'error' })
            return
          }
          users.push(user)
        }
        setState({ status: 'success', users, total: count })
      } catch {
        if (active) setState({ status: 'error' })
      }
    }

    void loadUsers()
    return () => {
      active = false
    }
  }, [page, retry, roleFilter, statusFilter])

  const changeUserStatus = async (
    user: AdminUser,
    nextStatus: 'ACTIVE' | 'SUSPENDED',
  ) => {
    if (updatingUserId) return
    if (!supabase) {
      setActionNotice({
        status: 'error',
        message: 'Le service de gestion des comptes n’est pas disponible.',
      })
      return
    }

    setUpdatingUserId(user.id)
    setActionNotice(null)
    try {
      const { data, error } = await supabase.functions.invoke('set-user-status', {
        body: { userId: user.id, status: nextStatus },
      })
      if (error) {
        setActionNotice({
          status: 'error',
          message: 'Impossible de modifier le statut. La liste a été actualisée ; réessayez.',
        })
        return
      }

      const response: unknown = data
      if (
        !isRecord(response) ||
        response.userId !== user.id ||
        response.status !== nextStatus
      ) {
        setActionNotice({
          status: 'error',
          message: 'La réponse du serveur est invalide. Vérifiez le statut du compte puis réessayez.',
        })
        return
      }

      setActionNotice({
        status: 'success',
        message:
          nextStatus === 'ACTIVE'
            ? user.status === 'PENDING'
              ? 'Le compte a été approuvé.'
              : 'Le compte a été réactivé.'
            : user.status === 'PENDING' && user.role === 'DELIVERY'
              ? 'Le compte a été refusé et suspendu.'
              : 'Le compte a été suspendu.',
      })
    } catch {
      setActionNotice({
        status: 'error',
        message: 'Impossible de joindre le service de gestion des comptes. Réessayez.',
      })
    } finally {
      setUpdatingUserId(null)
      setRetry((current) => current + 1)
    }
  }

  const totalPages =
    state.status === 'success'
      ? Math.ceil(state.total / userPageSize)
      : 0
  const hasFilters = roleFilter !== 'ALL' || statusFilter !== 'ALL'

  return (
    <section className="admin-users" aria-labelledby="admin-users-title">
      <div className="admin-users-toolbar">
        {fixedRole === 'ALL' && (
          <div className="admin-user-filter">
            <label htmlFor="admin-user-role">Rôle</label>
            <select
              id="admin-user-role"
              value={roleFilter}
              onChange={(event) => {
                const value = event.target.value
                if (value === 'ALL' || isUserRole(value)) {
                  setRoleFilter(value)
                  setPage(0)
                }
              }}
            >
              <option value="ALL">Tous les rôles</option>
              {userRoles.map((role) => (
                <option value={role} key={role}>{userRoleLabels[role]}</option>
              ))}
            </select>
          </div>
        )}
        <div className="admin-user-filter">
          <label htmlFor="admin-user-status">Statut</label>
          <select
            id="admin-user-status"
            value={statusFilter}
            onChange={(event) => {
              const value = event.target.value
              if (value === 'ALL' || isUserStatus(value)) {
                setStatusFilter(value)
                setPage(0)
              }
            }}
          >
            <option value="ALL">Tous les statuts</option>
            {userStatuses.map((status) => (
              <option value={status} key={status}>{userStatusNames[status]}</option>
            ))}
          </select>
        </div>
      </div>

      {actionNotice && (
        <p
          className={`admin-users-notice is-${actionNotice.status}`}
          role={actionNotice.status === 'error' ? 'alert' : 'status'}
          aria-live="polite"
        >
          {actionNotice.message}
        </p>
      )}

      {state.status === 'loading' ? (
        <div className="admin-users-message" aria-live="polite">
          <span className="spinner" aria-hidden="true" />
          <p>Chargement des utilisateurs…</p>
        </div>
      ) : state.status === 'error' ? (
        <div className="admin-users-message">
          <p className="message message-error" role="alert">
            Impossible de charger les utilisateurs. Vérifiez la connexion puis réessayez.
          </p>
          <button
            type="button"
            className="button-secondary"
            onClick={() => setRetry((current) => current + 1)}
          >
            Réessayer
          </button>
        </div>
      ) : state.users.length === 0 ? (
        <div className="admin-users-message">
          <p>
            {hasFilters
              ? 'Aucun utilisateur ne correspond à ces filtres.'
              : 'Aucun utilisateur enregistré.'}
          </p>
        </div>
      ) : (
        <>
          <div className="admin-users-table-wrap">
            <table className="dashboard-table admin-users-table">
              <thead>
                <tr>
                  <th scope="col">Utilisateur</th>
                  <th scope="col">E-mail</th>
                  <th scope="col">Téléphone</th>
                  <th scope="col">Rôle</th>
                  <th scope="col">Statut</th>
                  <th scope="col">Créé le</th>
                  <th scope="col">Actions</th>
                </tr>
              </thead>
              <tbody>
                {state.users.map((user) => (
                  <tr key={user.id}>
                    <th scope="row">{[user.prenom, user.nom].filter(Boolean).join(' ')}</th>
                    <td>{user.email}</td>
                    <td>{user.telephone || '—'}</td>
                    <td>{userRoleLabels[user.role]}</td>
                    <td>
                      <span className={`user-status-badge is-${user.status.toLowerCase()}`}>
                        {userStatusNames[user.status]}
                      </span>
                    </td>
                    <td>
                      {user.createdAt
                        ? new Date(user.createdAt).toLocaleDateString('fr-TN')
                        : '—'}
                    </td>
                    <td>
                      <div className="admin-user-actions">
                        {user.id === currentUserId ? (
                          <span className="admin-self-label">Compte connecté</span>
                        ) : user.status === 'SUSPENDED' ? (
                          <button
                            type="button"
                            className="button-secondary user-action-reactivate"
                            disabled={updatingUserId !== null}
                            onClick={() => void changeUserStatus(user, 'ACTIVE')}
                          >
                            {updatingUserId === user.id ? 'En cours…' : 'Réactiver'}
                          </button>
                        ) : user.status === 'ACTIVE' ? (
                          <button
                            type="button"
                            className="button-secondary user-action-suspend"
                            disabled={updatingUserId !== null}
                            onClick={() => void changeUserStatus(user, 'SUSPENDED')}
                          >
                            {updatingUserId === user.id ? 'En cours…' : 'Suspendre'}
                          </button>
                        ) : (
                          <>
                            {user.role === 'DELIVERY' && (
                              <button
                                type="button"
                                className="button-secondary user-action-approve"
                                disabled={updatingUserId !== null}
                                onClick={() => void changeUserStatus(user, 'ACTIVE')}
                              >
                                {updatingUserId === user.id ? 'En cours…' : 'Valider'}
                              </button>
                            )}
                            <button
                              type="button"
                              className="button-secondary user-action-suspend"
                              disabled={updatingUserId !== null}
                              onClick={() => void changeUserStatus(user, 'SUSPENDED')}
                            >
                              {updatingUserId === user.id
                                ? 'En cours…'
                                : user.role === 'DELIVERY'
                                  ? 'Refuser'
                                  : 'Suspendre'}
                            </button>
                          </>
                        )}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <div className="admin-users-pagination">
            <span>
              {state.total === 0
                ? '0 utilisateur'
                : `${page * userPageSize + 1}–${Math.min(
                    (page + 1) * userPageSize,
                    state.total,
                  )} sur ${state.total} utilisateurs`}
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
    </section>
  )
}

function AdminArea({
  displayName,
  email,
  currentUserId,
  currentPath,
  signOutError,
  onNavigate,
  onSignOut,
}: AdminAreaProps) {
  const [dashboardState, setDashboardState] =
    useState<DashboardState>({ status: 'loading' })
  const [dashboardRetry, setDashboardRetry] = useState(0)
  const [mobileNavigationOpen, setMobileNavigationOpen] = useState(false)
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
    setMobileNavigationOpen(false)
    onNavigate(path)
  }

  return (
    <div className="admin-shell">
      <aside className="admin-sidebar">
        <div className="admin-sidebar-header">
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
          aria-label="Navigation Administration"
        >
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
          ) : activePage.path === '/admin/users' ? (
            <UsersContent currentUserId={currentUserId} />
          ) : activePage.path === '/admin/delivery-accounts' ? (
            <UsersContent currentUserId={currentUserId} fixedRole="DELIVERY" />
          ) : activePage.path === '/admin/restaurants' ? (
            <RestaurantsContent />
          ) : activePage.path === '/admin/restaurant-owners' ? (
            <RestaurantOwnersContent />
          ) : activePage.path === '/admin/orders' ? (
            <OrdersContent />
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
