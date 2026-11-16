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

    return (
      <section className="admin-placeholder" aria-label={activePage.title}>
        <span className="notice-indicator" aria-hidden="true" />
        <div>
          <h2>Zone prête</h2>
          <p>
            Les données et actions de cette section seront ajoutées dans les étapes
            suivantes.
          </p>
        </div>
      </section>
    )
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
    onNavigate(path)
  }

  return (
    <div className="admin-shell">
      <aside className="admin-sidebar">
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

        <nav className="admin-navigation" aria-label="Navigation Restaurant">
          <p className="admin-navigation-label">Espace Restaurant</p>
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
