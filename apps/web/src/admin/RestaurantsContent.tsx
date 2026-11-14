import { useEffect, useState, type FormEvent } from 'react'
import { supabase } from '../lib/supabase'
import './RestaurantsContent.css'

type UserStatus = 'PENDING' | 'ACTIVE' | 'SUSPENDED'
type ActivityFilter = 'ALL' | 'ACTIVE' | 'INACTIVE'

type Restaurant = {
  id: string
  nom: string
  description: string | null
  adresse: string
  ownerId: string
  latitude: number
  longitude: number
  commissionRate: number | null
  deliveryFee: number | null
  isActive: boolean
}

type RestaurantOwner = {
  id: string
  nom: string
  prenom: string
  email: string
  status: UserStatus
}

type RestaurantListState =
  | { status: 'loading' }
  | { status: 'error' }
  | { status: 'success'; restaurants: Restaurant[]; total: number }

type RestaurantFormValues = {
  nom: string
  adresse: string
  description: string
  ownerId: string
  latitude: string
  longitude: string
  commissionPercent: string
  deliveryFee: string
}

type Notice = {
  status: 'success' | 'error'
  message: string
}

const pageSize = 20
const userStatuses: readonly UserStatus[] = ['PENDING', 'ACTIVE', 'SUSPENDED']
const userStatusNames: Record<UserStatus, string> = {
  PENDING: 'En attente',
  ACTIVE: 'Actif',
  SUSPENDED: 'Suspendu',
}

const emptyForm: RestaurantFormValues = {
  nom: '',
  adresse: '',
  description: '',
  ownerId: '',
  latitude: '',
  longitude: '',
  commissionPercent: '',
  deliveryFee: '',
}

const isRecord = (value: unknown): value is Record<string, unknown> =>
  typeof value === 'object' && value !== null && !Array.isArray(value)

const isCount = (value: unknown): value is number =>
  typeof value === 'number' && Number.isSafeInteger(value) && value >= 0

const isUserStatus = (value: unknown): value is UserStatus =>
  typeof value === 'string' && userStatuses.some((status) => status === value)

function parseNumeric(value: unknown): number | null | undefined {
  if (value === null) return null
  if (typeof value === 'number' && Number.isFinite(value)) return value
  if (typeof value === 'string' && value.trim() !== '') {
    const parsed = Number(value)
    if (Number.isFinite(parsed)) return parsed
  }
  return undefined
}

function parseRestaurant(value: unknown): Restaurant | null {
  if (!isRecord(value)) return null

  const latitude = parseNumeric(value.latitude)
  const longitude = parseNumeric(value.longitude)
  const commissionRate = parseNumeric(value.commission_rate)
  const deliveryFee = parseNumeric(value.delivery_fee)

  if (
    typeof value.id !== 'string' ||
    typeof value.nom !== 'string' ||
    typeof value.adresse !== 'string' ||
    typeof value.owner_id !== 'string' ||
    (value.description !== null && typeof value.description !== 'string') ||
    (value.is_active !== null && typeof value.is_active !== 'boolean') ||
    latitude === null ||
    latitude === undefined ||
    longitude === null ||
    longitude === undefined ||
    commissionRate === undefined ||
    deliveryFee === undefined
  ) {
    return null
  }

  return {
    id: value.id,
    nom: value.nom,
    description: value.description,
    adresse: value.adresse,
    ownerId: value.owner_id,
    latitude,
    longitude,
    commissionRate,
    deliveryFee,
    isActive: value.is_active === true,
  }
}

function parseRestaurantOwner(value: unknown): RestaurantOwner | null {
  if (
    !isRecord(value) ||
    typeof value.id !== 'string' ||
    typeof value.nom !== 'string' ||
    typeof value.prenom !== 'string' ||
    typeof value.email !== 'string' ||
    !isUserStatus(value.status)
  ) {
    return null
  }

  return {
    id: value.id,
    nom: value.nom,
    prenom: value.prenom,
    email: value.email,
    status: value.status,
  }
}

function formatAmount(value: number | null) {
  if (value === null) return '—'
  return `${value.toLocaleString('fr-TN', {
    minimumFractionDigits: 3,
    maximumFractionDigits: 3,
  })} DT`
}

function formatCommission(value: number | null) {
  if (value === null) return '—'
  return `${(value * 100).toLocaleString('fr-TN', {
    maximumFractionDigits: 1,
  })} %`
}

function RestaurantsContent() {
  const [activityFilter, setActivityFilter] = useState<ActivityFilter>('ALL')
  const [searchInput, setSearchInput] = useState('')
  const [searchTerm, setSearchTerm] = useState('')
  const [page, setPage] = useState(0)
  const [retry, setRetry] = useState(0)
  const [state, setState] = useState<RestaurantListState>({ status: 'loading' })
  const [owners, setOwners] = useState<RestaurantOwner[]>([])
  const [formOpen, setFormOpen] = useState(false)
  const [editingId, setEditingId] = useState<string | null>(null)
  const [form, setForm] = useState<RestaurantFormValues>(emptyForm)
  const [formError, setFormError] = useState('')
  const [saving, setSaving] = useState(false)
  const [busyRestaurantId, setBusyRestaurantId] = useState<string | null>(null)
  const [notice, setNotice] = useState<Notice | null>(null)

  useEffect(() => {
    let active = true
    const loadRestaurants = async () => {
      setState({ status: 'loading' })
      if (!supabase) {
        setState({ status: 'error' })
        return
      }

      try {
        let restaurantQuery = supabase
          .from('restaurants')
          .select(
            'id, nom, description, adresse, owner_id, latitude, longitude, commission_rate, delivery_fee, is_active',
            { count: 'exact' },
          )
          .order('nom', { ascending: true })
          .order('id', { ascending: true })
          .range(page * pageSize, (page + 1) * pageSize - 1)

        if (activityFilter === 'ACTIVE') {
          restaurantQuery = restaurantQuery.eq('is_active', true)
        } else if (activityFilter === 'INACTIVE') {
          restaurantQuery = restaurantQuery.or('is_active.eq.false,is_active.is.null')
        }
        if (searchTerm) {
          restaurantQuery = restaurantQuery.ilike('nom', `%${searchTerm}%`)
        }

        const ownerQuery = supabase
          .from('users')
          .select('id, nom, prenom, email, status')
          .eq('role', 'RESTAURANT_OWNER')
          .order('nom', { ascending: true })

        const [restaurantResult, ownerResult] = await Promise.all([
          restaurantQuery,
          ownerQuery,
        ])
        if (!active) return

        if (
          restaurantResult.error ||
          ownerResult.error ||
          !Array.isArray(restaurantResult.data) ||
          !Array.isArray(ownerResult.data) ||
          !isCount(restaurantResult.count)
        ) {
          setState({ status: 'error' })
          return
        }

        if (
          page > 0 &&
          restaurantResult.count <= page * pageSize
        ) {
          setPage(Math.max(0, Math.ceil(restaurantResult.count / pageSize) - 1))
          return
        }

        const restaurants: Restaurant[] = []
        for (const row of restaurantResult.data) {
          const restaurant = parseRestaurant(row)
          if (!restaurant) {
            setState({ status: 'error' })
            return
          }
          restaurants.push(restaurant)
        }

        const parsedOwners: RestaurantOwner[] = []
        for (const row of ownerResult.data) {
          const owner = parseRestaurantOwner(row)
          if (!owner) {
            setState({ status: 'error' })
            return
          }
          parsedOwners.push(owner)
        }

        setOwners(parsedOwners)
        setState({
          status: 'success',
          restaurants,
          total: restaurantResult.count,
        })
      } catch {
        if (active) setState({ status: 'error' })
      }
    }

    void loadRestaurants()
    return () => {
      active = false
    }
  }, [activityFilter, page, retry, searchTerm])

  const startCreate = () => {
    setEditingId(null)
    setForm(emptyForm)
    setFormError('')
    setNotice(null)
    setFormOpen(true)
  }

  const startEdit = (restaurant: Restaurant) => {
    setEditingId(restaurant.id)
    setForm({
      nom: restaurant.nom,
      adresse: restaurant.adresse,
      description: restaurant.description ?? '',
      ownerId: restaurant.ownerId,
      latitude: String(restaurant.latitude),
      longitude: String(restaurant.longitude),
      commissionPercent:
        restaurant.commissionRate === null
          ? ''
          : String(Number((restaurant.commissionRate * 100).toFixed(3))),
      deliveryFee:
        restaurant.deliveryFee === null
          ? ''
          : restaurant.deliveryFee.toFixed(3),
    })
    setFormError('')
    setNotice(null)
    setFormOpen(true)
  }

  const cancelForm = () => {
    setFormOpen(false)
    setEditingId(null)
    setForm(emptyForm)
    setFormError('')
  }

  const saveRestaurant = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    setFormError('')
    if (saving) return
    if (!supabase) {
      setFormError('Le service des restaurants n’est pas disponible.')
      return
    }

    const ownerExists = owners.some((owner) => owner.id === form.ownerId)
    const latitude = Number(form.latitude)
    const longitude = Number(form.longitude)
    const commissionPercent =
      form.commissionPercent.trim() === ''
        ? null
        : Number(form.commissionPercent)
    const deliveryFee =
      form.deliveryFee.trim() === '' ? null : Number(form.deliveryFee)

    if (!ownerExists) {
      setFormError('Sélectionnez un compte restaurateur existant.')
      return
    }
    if (
      !form.nom.trim() ||
      !form.adresse.trim() ||
      !Number.isFinite(latitude) ||
      latitude < -90 ||
      latitude > 90 ||
      !Number.isFinite(longitude) ||
      longitude < -180 ||
      longitude > 180
    ) {
      setFormError('Vérifiez le nom, l’adresse et les coordonnées du restaurant.')
      return
    }
    if (
      (commissionPercent !== null &&
        (!Number.isFinite(commissionPercent) ||
          commissionPercent < 0 ||
          commissionPercent > 100)) ||
      (deliveryFee !== null &&
        (!Number.isFinite(deliveryFee) ||
          deliveryFee < 0 ||
          deliveryFee > 9999999.999))
    ) {
      setFormError('La commission doit être entre 0 et 100 % et les frais ne peuvent pas être négatifs.')
      return
    }

    const values = {
      nom: form.nom.trim(),
      description: form.description.trim() || null,
      adresse: form.adresse.trim(),
      owner_id: form.ownerId,
      latitude,
      longitude,
      commission_rate:
        commissionPercent === null
          ? null
          : Number((commissionPercent / 100).toFixed(3)),
      delivery_fee: deliveryFee,
    }

    setSaving(true)
    setNotice(null)
    try {
      if (editingId) {
        const { data, error } = await supabase
          .from('restaurants')
          .update(values)
          .eq('id', editingId)
          .select('id')
          .maybeSingle()
        if (error || !data || data.id !== editingId) {
          setFormError('Impossible d’enregistrer les modifications du restaurant.')
          return
        }
        setNotice({ status: 'success', message: 'Restaurant modifié.' })
      } else {
        const { data, error } = await supabase
          .from('restaurants')
          .insert({ ...values, is_active: true })
          .select('id')
          .single()
        if (error || !data || typeof data.id !== 'string') {
          setFormError('Impossible de créer le restaurant.')
          return
        }
        setNotice({ status: 'success', message: 'Restaurant créé et activé.' })
      }

      setFormOpen(false)
      setEditingId(null)
      setForm(emptyForm)
    } catch {
      setFormError('Impossible de joindre le service des restaurants. Réessayez.')
    } finally {
      setSaving(false)
      setRetry((current) => current + 1)
    }
  }

  const toggleRestaurant = async (restaurant: Restaurant) => {
    if (busyRestaurantId) return
    if (!supabase) {
      setNotice({
        status: 'error',
        message: 'Le service des restaurants n’est pas disponible.',
      })
      return
    }

    const nextActive = !restaurant.isActive
    setBusyRestaurantId(restaurant.id)
    setNotice(null)
    try {
      const { data, error } = await supabase
        .from('restaurants')
        .update({ is_active: nextActive })
        .eq('id', restaurant.id)
        .select('id, is_active')
        .maybeSingle()

      if (error || !data || data.id !== restaurant.id || data.is_active !== nextActive) {
        setNotice({
          status: 'error',
          message: 'Impossible de modifier l’activation du restaurant.',
        })
        return
      }

      setNotice({
        status: 'success',
        message: nextActive ? 'Restaurant activé.' : 'Restaurant désactivé.',
      })
    } catch {
      setNotice({
        status: 'error',
        message: 'Impossible de joindre le service des restaurants. Réessayez.',
      })
    } finally {
      setBusyRestaurantId(null)
      setRetry((current) => current + 1)
    }
  }

  const totalPages =
    state.status === 'success' ? Math.ceil(state.total / pageSize) : 0
  const restaurants = state.status === 'success' ? state.restaurants : []
  const ownerById = new Map(owners.map((owner) => [owner.id, owner]))

  return (
    <section className="admin-restaurants" aria-label="Gestion des restaurants">
      <div className="restaurant-toolbar">
        <form
          className="restaurant-search"
          onSubmit={(event) => {
            event.preventDefault()
            setPage(0)
            setSearchTerm(searchInput.trim())
          }}
        >
          <label htmlFor="restaurant-search">Nom du restaurant</label>
          <div>
            <input
              id="restaurant-search"
              type="search"
              value={searchInput}
              onChange={(event) => setSearchInput(event.target.value)}
              placeholder="Rechercher…"
            />
            <button type="submit" className="button-secondary">Rechercher</button>
          </div>
        </form>

        <label className="restaurant-activity-filter" htmlFor="restaurant-activity">
          Activation
          <select
            id="restaurant-activity"
            value={activityFilter}
            onChange={(event) => {
              const value = event.target.value
              if (value === 'ALL' || value === 'ACTIVE' || value === 'INACTIVE') {
                setActivityFilter(value)
                setPage(0)
              }
            }}
          >
            <option value="ALL">Tous les restaurants</option>
            <option value="ACTIVE">Actifs</option>
            <option value="INACTIVE">Inactifs</option>
          </select>
        </label>

        <button
          type="button"
          className="restaurant-primary-button"
          disabled={owners.length === 0}
          onClick={startCreate}
        >
          Ajouter un restaurant
        </button>
      </div>

      {owners.length === 0 && state.status === 'success' && (
        <p className="restaurant-owner-hint" role="status">
          Un compte restaurateur existant est requis pour créer un restaurant. Le rattachement de nouveaux comptes est prévu au Jour 4.
        </p>
      )}

      {notice && (
        <p
          className={`restaurant-notice is-${notice.status}`}
          role={notice.status === 'error' ? 'alert' : 'status'}
          aria-live="polite"
        >
          {notice.message}
        </p>
      )}

      {formOpen && (
        <section className="restaurant-form-card" aria-labelledby="restaurant-form-title">
          <div className="restaurant-form-heading">
            <h2 id="restaurant-form-title">
              {editingId ? 'Modifier le restaurant' : 'Nouveau restaurant'}
            </h2>
            <p>
              Le restaurant sera rattaché à un compte restaurateur existant.
              La commission est saisie en pourcentage.
            </p>
          </div>
          <form className="restaurant-form" onSubmit={(event) => void saveRestaurant(event)}>
            <div className="restaurant-form-grid">
              <label>
                Nom
                <input
                  required
                  maxLength={120}
                  value={form.nom}
                  onChange={(event) =>
                    setForm((current) => ({ ...current, nom: event.target.value }))
                  }
                />
              </label>

              <label>
                Propriétaire
                <select
                  required
                  value={form.ownerId}
                  onChange={(event) =>
                    setForm((current) => ({ ...current, ownerId: event.target.value }))
                  }
                >
                  <option value="">Sélectionner un restaurateur</option>
                  {owners.map((owner) => (
                    <option value={owner.id} key={owner.id}>
                      {`${owner.prenom} ${owner.nom} — ${owner.email} (${userStatusNames[owner.status]})`}
                    </option>
                  ))}
                </select>
              </label>

              <label className="restaurant-form-wide">
                Adresse
                <input
                  required
                  maxLength={300}
                  value={form.adresse}
                  onChange={(event) =>
                    setForm((current) => ({ ...current, adresse: event.target.value }))
                  }
                />
              </label>

              <label className="restaurant-form-wide">
                Description
                <textarea
                  rows={3}
                  maxLength={1000}
                  value={form.description}
                  onChange={(event) =>
                    setForm((current) => ({
                      ...current,
                      description: event.target.value,
                    }))
                  }
                />
              </label>

              <label>
                Latitude
                <input
                  required
                  type="number"
                  min="-90"
                  max="90"
                  step="any"
                  value={form.latitude}
                  onChange={(event) =>
                    setForm((current) => ({ ...current, latitude: event.target.value }))
                  }
                />
              </label>

              <label>
                Longitude
                <input
                  required
                  type="number"
                  min="-180"
                  max="180"
                  step="any"
                  value={form.longitude}
                  onChange={(event) =>
                    setForm((current) => ({ ...current, longitude: event.target.value }))
                  }
                />
              </label>

              <label>
                Commission (%)
                <input
                  type="number"
                  min="0"
                  max="100"
                  step="0.1"
                  value={form.commissionPercent}
                  onChange={(event) =>
                    setForm((current) => ({
                      ...current,
                      commissionPercent: event.target.value,
                    }))
                  }
                />
              </label>

              <label>
                Frais de livraison (DT)
                <input
                  type="number"
                  min="0"
                  max="9999999.999"
                  step="0.001"
                  value={form.deliveryFee}
                  onChange={(event) =>
                    setForm((current) => ({
                      ...current,
                      deliveryFee: event.target.value,
                    }))
                  }
                />
              </label>
            </div>

            {formError && (
              <p className="message message-error" role="alert">{formError}</p>
            )}

            <div className="restaurant-form-actions">
              <button
                type="submit"
                className="restaurant-primary-button"
                disabled={saving || owners.length === 0}
              >
                {saving ? 'Enregistrement…' : 'Enregistrer'}
              </button>
              <button
                type="button"
                className="button-secondary"
                disabled={saving}
                onClick={cancelForm}
              >
                Annuler
              </button>
            </div>
          </form>
        </section>
      )}

      {state.status === 'loading' ? (
        <div className="restaurant-message" aria-live="polite">
          <span className="spinner" aria-hidden="true" />
          <p>Chargement des restaurants…</p>
        </div>
      ) : state.status === 'error' ? (
        <div className="restaurant-message">
          <p className="message message-error" role="alert">
            Impossible de charger les restaurants ou leurs propriétaires. Vérifiez la connexion puis réessayez.
          </p>
          <button
            type="button"
            className="button-secondary"
            onClick={() => setRetry((current) => current + 1)}
          >
            Réessayer
          </button>
        </div>
      ) : restaurants.length === 0 ? (
        <div className="restaurant-message">
          <p>
            {searchTerm || activityFilter !== 'ALL'
              ? 'Aucun restaurant ne correspond à ces filtres.'
              : 'Aucun restaurant enregistré.'}
          </p>
        </div>
      ) : (
        <>
          <div className="restaurant-table-wrap">
            <table className="restaurant-table">
              <thead>
                <tr>
                  <th scope="col">Restaurant</th>
                  <th scope="col">Propriétaire</th>
                  <th scope="col">Commission</th>
                  <th scope="col">Frais de livraison</th>
                  <th scope="col">Activation</th>
                  <th scope="col">Actions</th>
                </tr>
              </thead>
              <tbody>
                {restaurants.map((restaurant) => {
                  const owner = ownerById.get(restaurant.ownerId)
                  const ownerName = owner
                    ? [owner.prenom, owner.nom].filter(Boolean).join(' ')
                    : 'Profil indisponible'

                  return (
                    <tr key={restaurant.id}>
                      <th scope="row">
                        <span className="restaurant-name">{restaurant.nom}</span>
                        <small>{restaurant.adresse}</small>
                      </th>
                      <td>
                        {owner ? (
                          <>
                            <span>{ownerName}</span>
                            <small>{owner.email}</small>
                          </>
                        ) : (
                          ownerName
                        )}
                      </td>
                      <td>{formatCommission(restaurant.commissionRate)}</td>
                      <td>{formatAmount(restaurant.deliveryFee)}</td>
                      <td>
                        <span
                          className={`restaurant-status-badge ${
                            restaurant.isActive ? 'is-active' : 'is-inactive'
                          }`}
                        >
                          {restaurant.isActive ? 'Actif' : 'Inactif'}
                        </span>
                      </td>
                      <td>
                        <div className="restaurant-row-actions">
                          <button
                            type="button"
                            className="button-secondary"
                            disabled={busyRestaurantId !== null}
                            onClick={() => startEdit(restaurant)}
                          >
                            Modifier
                          </button>
                          <button
                            type="button"
                            className={`button-secondary ${
                              restaurant.isActive
                                ? 'restaurant-deactivate'
                                : 'restaurant-activate'
                            }`}
                            disabled={busyRestaurantId !== null}
                            onClick={() => void toggleRestaurant(restaurant)}
                          >
                            {busyRestaurantId === restaurant.id
                              ? 'En cours…'
                              : restaurant.isActive
                                ? 'Désactiver'
                                : 'Activer'}
                          </button>
                        </div>
                      </td>
                    </tr>
                  )
                })}
              </tbody>
            </table>
          </div>

          <div className="restaurant-pagination">
            <span>
              {state.total === 0
                ? '0 restaurant'
                : `${page * pageSize + 1}–${Math.min(
                    (page + 1) * pageSize,
                    state.total,
                  )} sur ${state.total} restaurants`}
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

export default RestaurantsContent
