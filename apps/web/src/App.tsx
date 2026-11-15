import { useEffect, useState, type FormEvent } from 'react'
import type { Session } from '@supabase/supabase-js'
import AdminArea from './admin/AdminArea'
import RestaurantArea from './restaurant/RestaurantArea'
import { isSupabaseConfigured, supabase } from './lib/supabase'
import './App.css'

type UserRole = 'ADMIN' | 'RESTAURANT_OWNER' | 'CLIENT' | 'DELIVERY'
type UserStatus = 'PENDING' | 'ACTIVE' | 'SUSPENDED'

type UserProfile = {
  nom: string
  prenom: string
  role: UserRole
  status: UserStatus
}

type ProfileResult =
  | { userId: string; profile: UserProfile }
  | { userId: string; error: string }

const userRoles: readonly UserRole[] = [
  'ADMIN',
  'RESTAURANT_OWNER',
  'CLIENT',
  'DELIVERY',
]
const userStatuses: readonly UserStatus[] = ['PENDING', 'ACTIVE', 'SUSPENDED']

const isUserRole = (value: unknown): value is UserRole =>
  typeof value === 'string' && userRoles.some((role) => role === value)

const isUserStatus = (value: unknown): value is UserStatus =>
  typeof value === 'string' && userStatuses.some((status) => status === value)

const isUserProfile = (value: unknown): value is UserProfile => {
  if (typeof value !== 'object' || value === null) return false

  const profile = value as Record<string, unknown>
  return (
    typeof profile.nom === 'string' &&
    typeof profile.prenom === 'string' &&
    isUserRole(profile.role) &&
    isUserStatus(profile.status)
  )
}

const roleHome = (role: UserRole) => {
  if (role === 'ADMIN') return '/admin'
  if (role === 'RESTAURANT_OWNER') return '/restaurant'
  return null
}

const roleName = (role: UserRole) => {
  if (role === 'ADMIN') return 'Administration'
  if (role === 'RESTAURANT_OWNER') return 'Restaurant'
  if (role === 'CLIENT') return 'Client'
  return 'Livreur'
}

function App() {
  const [session, setSession] = useState<Session | null>(null)
  const [authReady, setAuthReady] = useState(!isSupabaseConfigured)
  const [profileResult, setProfileResult] = useState<ProfileResult | null>(null)
  const [currentPath, setCurrentPath] = useState(() => window.location.pathname)
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [signInError, setSignInError] = useState('')
  const [signInPending, setSignInPending] = useState(false)
  const [signOutError, setSignOutError] = useState('')

  useEffect(() => {
    const handlePopState = () => setCurrentPath(window.location.pathname)
    window.addEventListener('popstate', handlePopState)
    return () => window.removeEventListener('popstate', handlePopState)
  }, [])

  useEffect(() => {
    const client = supabase
    if (!client) return

    let active = true
    let authEventReceived = false
    const {
      data: { subscription },
    } = client.auth.onAuthStateChange((_event, nextSession) => {
      authEventReceived = true
      if (active) {
        setSession(nextSession)
        setAuthReady(true)
      }
    })

    void client.auth
      .getSession()
      .then(({ data, error }) => {
        if (!active || authEventReceived) return
        if (error) {
          setSignInError(`Impossible de vérifier la session : ${error.message}`)
        }
        setSession(data.session)
        setAuthReady(true)
      })
      .catch((error: unknown) => {
        if (!active || authEventReceived) return
        const detail = error instanceof Error ? error.message : String(error)
        setSignInError(`Impossible de vérifier la session : ${detail}`)
        setAuthReady(true)
      })

    return () => {
      active = false
      subscription.unsubscribe()
    }
  }, [])

  useEffect(() => {
    const client = supabase
    if (!client || !session) return

    let active = true

    const loadProfile = async () => {
      try {
        const { data, error } = await client
          .from('users')
          .select('nom, prenom, role, status')
          .eq('id', session.user.id)
          .maybeSingle()

        if (!active) return
        if (error) {
          setProfileResult({
            userId: session.user.id,
            error: `Impossible de charger votre profil : ${error.message}`,
          })
        } else if (!isUserProfile(data)) {
          setProfileResult({
            userId: session.user.id,
            error:
              "Aucun profil valide n'est associé à ce compte. Contactez un administrateur.",
          })
        } else {
          setProfileResult({ userId: session.user.id, profile: data })
        }
      } catch (error: unknown) {
        if (!active) return
        const detail = error instanceof Error ? error.message : String(error)
        setProfileResult({
          userId: session.user.id,
          error: `Impossible de charger votre profil : ${detail}`,
        })
      }
    }

    void loadProfile()
    return () => {
      active = false
    }
  }, [session])

  useEffect(() => {
    const profile =
      session &&
      profileResult?.userId === session.user.id &&
      'profile' in profileResult
        ? profileResult.profile
        : null
    if (!profile || profile.status !== 'ACTIVE') return

    const destination = roleHome(profile.role)
    if (!destination) return

    const enforceRoleRoute = () => {
      const allowedPaths =
        profile.role === 'ADMIN'
          ? [
              '/admin',
              '/admin/users',
              '/admin/restaurants',
              '/admin/restaurant-owners',
              '/admin/delivery-accounts',
              '/admin/orders',
            ]
          : [
              '/restaurant',
              '/restaurant/orders',
              '/restaurant/profile',
              '/restaurant/categories',
              '/restaurant/menu-items',
            ]

      const isInRoleArea =
        profile.role === 'ADMIN'
          ? currentPath === '/admin' || currentPath.startsWith('/admin/')
          : currentPath === '/restaurant' || currentPath.startsWith('/restaurant/')

      if (!isInRoleArea) {
        window.history.replaceState(null, '', destination)
        setCurrentPath(destination)
        return
      }

      if (
        !allowedPaths.some(
          (allowedPath) =>
            currentPath === allowedPath || currentPath.startsWith(`${allowedPath}/`),
        )
      ) {
        const homePath = profile.role === 'ADMIN' ? '/admin' : '/restaurant'
        window.history.replaceState(null, '', homePath)
        setCurrentPath(homePath)
      }
    }

    enforceRoleRoute()
  }, [currentPath, profileResult, session])

  const navigate = (path: string) => {
    if (window.location.pathname !== path) {
      window.history.pushState(null, '', path)
    }
    setCurrentPath(path)
  }

  const handleSignIn = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    if (!supabase) return

    setSignInPending(true)
    setSignInError('')
    try {
      const { error } = await supabase.auth.signInWithPassword({
        email: email.trim(),
        password,
      })
      if (error) setSignInError(`Connexion impossible : ${error.message}`)
    } catch (error: unknown) {
      const detail = error instanceof Error ? error.message : String(error)
      setSignInError(`Connexion impossible : ${detail}`)
    } finally {
      setSignInPending(false)
    }
  }

  const handleSignOut = async () => {
    if (!supabase) return

    setSignOutError('')
    try {
      const { error } = await supabase.auth.signOut()
      if (error) setSignOutError(`Déconnexion impossible : ${error.message}`)
    } catch (error: unknown) {
      const detail = error instanceof Error ? error.message : String(error)
      setSignOutError(`Déconnexion impossible : ${detail}`)
    }
  }

  if (!isSupabaseConfigured) {
    return (
      <main className="setup-screen">
        <div className="setup-card">
          <span className="brand-mark" aria-hidden="true">T</span>
          <p className="eyebrow">Configuration requise</p>
          <h1>Connectez le projet Supabase</h1>
          <p>
            Ajoutez <code>VITE_SUPABASE_URL</code> et{' '}
            <code>VITE_SUPABASE_ANON_KEY</code> dans <code>apps/web/.env.local</code>,
            puis redémarrez le serveur Web.
          </p>
          <p className="security-note">
            Utilisez uniquement la clé publique anon. N’ajoutez jamais la clé
            service_role à une application Web.
          </p>
        </div>
      </main>
    )
  }

  const currentProfileResult =
    session && profileResult?.userId === session.user.id ? profileResult : null
  const profile =
    currentProfileResult && 'profile' in currentProfileResult
      ? currentProfileResult.profile
      : null
  const profileError =
    currentProfileResult && 'error' in currentProfileResult
      ? currentProfileResult.error
      : ''
  const profileLoading = Boolean(session && !currentProfileResult)

  if (!authReady || profileLoading) {
    return (
      <main className="loading-screen" aria-live="polite">
        <span className="spinner" aria-hidden="true" />
        <p>Vérification de votre session…</p>
      </main>
    )
  }

  if (!session) {
    return (
      <main className="login-screen">
        <section className="login-card" aria-labelledby="login-title">
          <div className="login-brand">
            <span className="brand-mark" aria-hidden="true">T</span>
            <span>TawsilFood</span>
          </div>
          <p className="eyebrow">Espace professionnel</p>
          <h1 id="login-title">Connexion</h1>
          <p className="login-description">
            Connectez-vous avec votre compte Administration ou Restaurant.
          </p>

          <form className="login-form" onSubmit={handleSignIn}>
            <label htmlFor="email">Adresse e-mail</label>
            <input
              id="email"
              name="email"
              type="email"
              autoComplete="username"
              value={email}
              onChange={(event) => setEmail(event.target.value)}
              required
            />

            <label htmlFor="password">Mot de passe</label>
            <input
              id="password"
              name="password"
              type="password"
              autoComplete="current-password"
              value={password}
              onChange={(event) => setPassword(event.target.value)}
              required
            />

            {signInError && (
              <p className="message message-error" role="alert">{signInError}</p>
            )}

            <button type="submit" disabled={signInPending}>
              {signInPending ? 'Connexion…' : 'Se connecter'}
            </button>
          </form>
          <p className="login-footnote">
            Les comptes Client et Livreur utilisent leurs applications Android.
          </p>
        </section>
      </main>
    )
  }

  if (profileError) {
    return (
      <main className="message-screen">
        <section className="message-card">
          <div className="login-brand">
            <span className="brand-mark" aria-hidden="true">T</span>
            <span>TawsilFood</span>
          </div>
          <h1>Profil indisponible</h1>
          <p className="message message-error" role="alert">{profileError}</p>
          <button type="button" className="button-secondary" onClick={handleSignOut}>
            Se déconnecter
          </button>
        </section>
      </main>
    )
  }

  if (!profile) {
    return (
      <main className="loading-screen" aria-live="polite">
        <span className="spinner" aria-hidden="true" />
        <p>Chargement du profil…</p>
      </main>
    )
  }

  if (profile.status !== 'ACTIVE') {
    const statusMessage =
      profile.status === 'PENDING'
        ? 'Votre compte est en attente de validation.'
        : 'Votre compte est suspendu. Contactez un administrateur.'

    return (
      <main className="message-screen">
        <section className="message-card">
          <div className="login-brand">
            <span className="brand-mark" aria-hidden="true">T</span>
            <span>TawsilFood</span>
          </div>
          <p className="eyebrow">Compte {profile.status.toLowerCase()}</p>
          <h1>Accès indisponible</h1>
          <p>{statusMessage}</p>
          {signOutError && (
            <p className="message message-error" role="alert">{signOutError}</p>
          )}
          <button type="button" className="button-secondary" onClick={handleSignOut}>
            Se déconnecter
          </button>
        </section>
      </main>
    )
  }

  const destination = roleHome(profile.role)
  if (!destination) {
    return (
      <main className="message-screen">
        <section className="message-card">
          <div className="login-brand">
            <span className="brand-mark" aria-hidden="true">T</span>
            <span>TawsilFood</span>
          </div>
          <p className="eyebrow">Espace {roleName(profile.role)}</p>
          <h1>Utilisez l’application Android</h1>
          <p>
            Ce compte ne donne pas accès à l’application Web. Connectez-vous
            depuis l’application {roleName(profile.role)}.
          </p>
          {signOutError && (
            <p className="message message-error" role="alert">{signOutError}</p>
          )}
          <button type="button" className="button-secondary" onClick={handleSignOut}>
            Se déconnecter
          </button>
        </section>
      </main>
    )
  }

  if (profile.role === 'ADMIN') {
    const displayName = [profile.prenom, profile.nom].filter(Boolean).join(' ')
    return (
      <AdminArea
        displayName={displayName}
        email={session.user.email ?? ''}
        currentUserId={session.user.id}
        currentPath={currentPath}
        signOutError={signOutError}
        onNavigate={navigate}
        onSignOut={handleSignOut}
      />
    )
  }

  const displayName = [profile.prenom, profile.nom].filter(Boolean).join(' ')

  if (profile.role === 'RESTAURANT_OWNER') {
    return (
      <RestaurantArea
        displayName={displayName}
        email={session.user.email ?? ''}
        currentUserId={session.user.id}
        currentPath={currentPath}
        signOutError={signOutError}
        onNavigate={navigate}
        onSignOut={handleSignOut}
      />
    )
  }

  const areaName = roleName(profile.role)

  return (
    <div className="workspace">
      <header className="workspace-header">
        <a className="login-brand" href={destination}>
          <span className="brand-mark" aria-hidden="true">T</span>
          <span>TawsilFood</span>
        </a>
        <div className="account-controls">
          <div className="account-copy">
            <span>{displayName || session.user.email}</span>
            <span className="account-role">{areaName}</span>
          </div>
          <button type="button" className="button-secondary" onClick={handleSignOut}>
            Se déconnecter
          </button>
        </div>
      </header>
      <main className="workspace-main">
        <p className="eyebrow">Espace {areaName}</p>
        <h1>Espace Restaurant</h1>
        <p className="workspace-intro">
          Votre session est active et votre accès est vérifié par votre rôle.
        </p>
        {signOutError && (
          <p className="message message-error" role="alert">{signOutError}</p>
        )}
        <section className="workspace-notice">
          <span className="notice-indicator" aria-hidden="true" />
          <div>
            <h2>Connexion opérationnelle</h2>
            <p>
              Cette zone est prête pour les fonctionnalités {areaName.toLowerCase()}.
              Les données et actions métier seront ajoutées dans les étapes suivantes.
            </p>
          </div>
        </section>
      </main>
    </div>
  )
}

export default App
