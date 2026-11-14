import { useEffect, useState, type FormEvent } from 'react'
import { supabase } from '../lib/supabase'
import './RestaurantOwnersContent.css'

type UserStatus = 'PENDING' | 'ACTIVE' | 'SUSPENDED'

type RestaurantOwner = {
  id: string
  firstName: string
  lastName: string
  email: string
  phone: string | null
  status: UserStatus
  createdAt: string | null
  restaurants: string[]
}

type OwnerListState =
  | { status: 'loading' }
  | { status: 'error' }
  | { status: 'success'; owners: RestaurantOwner[]; total: number }

type OwnerFormValues = {
  firstName: string
  lastName: string
  email: string
  password: string
  phone: string
  restaurantName: string
  restaurantDescription: string
  restaurantAddress: string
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

const emptyForm: OwnerFormValues = {
  firstName: '',
  lastName: '',
  email: '',
  password: '',
  phone: '',
  restaurantName: '',
  restaurantDescription: '',
  restaurantAddress: '',
  latitude: '',
  longitude: '',
  commissionPercent: '',
  deliveryFee: '',
}

const isRecord = (value: unknown): value is Record<string, unknown> =>
  typeof value === 'object' && value !== null && !Array.isArray(value)

const isCount = (value: unknown): value is number =>
  typeof value === 'number' && Number.isSafeInteger(value) && value >= 0

function parseOwner(value: unknown): Omit<RestaurantOwner, 'restaurants'> | null {
  if (!isRecord(value)) return null
  const createdAt = value.created_at

  if (
    typeof value.id !== 'string' ||
    typeof value.prenom !== 'string' ||
    typeof value.nom !== 'string' ||
    typeof value.email !== 'string' ||
    (value.telephone !== null && typeof value.telephone !== 'string') ||
    (createdAt !== null && typeof createdAt !== 'string') ||
    typeof value.status !== 'string' ||
    !userStatuses.some((status) => status === value.status)
  ) {
    return null
  }

  return {
    id: value.id,
    firstName: value.prenom,
    lastName: value.nom,
    email: value.email,
    phone: value.telephone,
    status: value.status as UserStatus,
    createdAt,
  }
}

function RestaurantOwnersContent() {
  const [page, setPage] = useState(0)
  const [retry, setRetry] = useState(0)
  const [state, setState] = useState<OwnerListState>({ status: 'loading' })
  const [formOpen, setFormOpen] = useState(false)
  const [form, setForm] = useState<OwnerFormValues>(emptyForm)
  const [formError, setFormError] = useState('')
  const [saving, setSaving] = useState(false)
  const [notice, setNotice] = useState<Notice | null>(null)

  useEffect(() => {
    let active = true
    const loadOwners = async () => {
      setState({ status: 'loading' })
      if (!supabase) {
        setState({ status: 'error' })
        return
      }

      try {
        const { data, error, count } = await supabase
          .from('users')
          .select('id, nom, prenom, email, telephone, status, created_at', {
            count: 'exact',
          })
          .eq('role', 'RESTAURANT_OWNER')
          .order('created_at', { ascending: false, nullsFirst: false })
          .order('id', { ascending: true })
          .range(page * pageSize, (page + 1) * pageSize - 1)

        if (!active) return
        if (error || !Array.isArray(data) || !isCount(count)) {
          setState({ status: 'error' })
          return
        }
        if (page > 0 && count <= page * pageSize) {
          setPage(Math.max(0, Math.ceil(count / pageSize) - 1))
          return
        }

        const parsedOwners = []
        for (const row of data) {
          const owner = parseOwner(row)
          if (!owner) {
            setState({ status: 'error' })
            return
          }
          parsedOwners.push(owner)
        }

        const ownerIds = parsedOwners.map((owner) => owner.id)
        const linkedRestaurants: { id: string; ownerId: string; name: string }[] = []
        if (ownerIds.length > 0) {
          const { data: restaurantData, error: restaurantError } = await supabase
            .from('restaurants')
            .select('id, owner_id, nom')
            .in('owner_id', ownerIds)
            .order('nom', { ascending: true })

          if (!active) return
          if (restaurantError || !Array.isArray(restaurantData)) {
            setState({ status: 'error' })
            return
          }

          for (const row of restaurantData) {
            if (
              !isRecord(row) ||
              typeof row.id !== 'string' ||
              typeof row.owner_id !== 'string' ||
              typeof row.nom !== 'string'
            ) {
              setState({ status: 'error' })
              return
            }
            linkedRestaurants.push({
              id: row.id,
              ownerId: row.owner_id,
              name: row.nom,
            })
          }
        }

        const restaurantNamesByOwner = new Map<string, string[]>()
        for (const restaurant of linkedRestaurants) {
          const names = restaurantNamesByOwner.get(restaurant.ownerId) ?? []
          names.push(restaurant.name)
          restaurantNamesByOwner.set(restaurant.ownerId, names)
        }

        setState({
          status: 'success',
          owners: parsedOwners.map((owner) => ({
            ...owner,
            restaurants: restaurantNamesByOwner.get(owner.id) ?? [],
          })),
          total: count,
        })
      } catch {
        if (active) setState({ status: 'error' })
      }
    }

    void loadOwners()
    return () => {
      active = false
    }
  }, [page, retry])

  const openForm = () => {
    setForm(emptyForm)
    setFormError('')
    setNotice(null)
    setFormOpen(true)
  }

  const closeForm = () => {
    setFormOpen(false)
    setForm(emptyForm)
    setFormError('')
  }

  const createOwner = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    setFormError('')
    if (saving) return
    if (!supabase) {
      setFormError('Le service de création des comptes n’est pas disponible.')
      return
    }

    const latitude = Number(form.latitude)
    const longitude = Number(form.longitude)
    const commissionPercent =
      form.commissionPercent.trim() === ''
        ? null
        : Number(form.commissionPercent)
    const deliveryFee =
      form.deliveryFee.trim() === '' ? null : Number(form.deliveryFee)

    if (
      !form.firstName.trim() ||
      !form.lastName.trim() ||
      !form.email.trim() ||
      form.password.length < 8 ||
      !form.restaurantName.trim() ||
      !form.restaurantAddress.trim() ||
      !Number.isFinite(latitude) ||
      latitude < -90 ||
      latitude > 90 ||
      !Number.isFinite(longitude) ||
      longitude < -180 ||
      longitude > 180
    ) {
      setFormError('Vérifiez les informations du restaurateur et du restaurant.')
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

    setSaving(true)
    setNotice(null)
    try {
      const { data, error } = await supabase.functions.invoke(
        'create-restaurant-owner',
        {
          body: {
            firstName: form.firstName.trim(),
            lastName: form.lastName.trim(),
            email: form.email.trim().toLowerCase(),
            password: form.password,
            phone: form.phone.trim() || null,
            restaurantName: form.restaurantName.trim(),
            restaurantDescription: form.restaurantDescription.trim() || null,
            restaurantAddress: form.restaurantAddress.trim(),
            latitude,
            longitude,
            commissionPercent,
            deliveryFee,
          },
        },
      )

      if (error) {
        const responseStatus =
          isRecord(error.context) && typeof error.context.status === 'number'
            ? error.context.status
            : null
        setFormError(
          responseStatus === 409
            ? 'Cette adresse e-mail est déjà utilisée.'
            : 'Impossible de créer le compte et le restaurant. Vérifiez les informations puis réessayez.',
        )
        return
      }

      const response: unknown = data
      if (
        !isRecord(response) ||
        typeof response.ownerId !== 'string' ||
        typeof response.restaurantId !== 'string'
      ) {
        setFormError('La réponse du serveur est invalide. Vérifiez les comptes avant de réessayer.')
        return
      }

      setFormOpen(false)
      setForm(emptyForm)
      setPage(0)
      setNotice({
        status: 'success',
        message: 'Le compte restaurateur et son restaurant ont été créés.',
      })
    } catch {
      setFormError('Impossible de joindre le service de création des comptes. Réessayez.')
    } finally {
      setSaving(false)
      setRetry((current) => current + 1)
    }
  }

  const totalPages =
    state.status === 'success' ? Math.ceil(state.total / pageSize) : 0

  return (
    <section className="restaurant-owners" aria-label="Gestion des restaurateurs">
      <div className="restaurant-owners-toolbar">
        <p>Chaque création ajoute un compte actif et son restaurant associé.</p>
        <button
          type="button"
          className="restaurant-owners-primary"
          onClick={openForm}
        >
          Ajouter un restaurateur
        </button>
      </div>

      {notice && (
        <p
          className={`restaurant-owners-notice is-${notice.status}`}
          role={notice.status === 'error' ? 'alert' : 'status'}
          aria-live="polite"
        >
          {notice.message}
        </p>
      )}

      {formOpen && (
        <section className="restaurant-owner-form-card" aria-labelledby="owner-form-title">
          <div>
            <h2 id="owner-form-title">Nouveau compte restaurateur</h2>
            <p>
              Le compte sera actif dès sa création. Le mot de passe initial
              doit être transmis au restaurateur par un canal sécurisé.
            </p>
          </div>

          <form
            className="restaurant-owner-form"
            onSubmit={(event) => void createOwner(event)}
          >
            <fieldset disabled={saving}>
              <legend>Informations du restaurateur</legend>
              <div className="restaurant-owner-form-grid">
                <label>
                  Prénom
                  <input
                    required
                    maxLength={100}
                    autoComplete="given-name"
                    value={form.firstName}
                    onChange={(event) =>
                      setForm((current) => ({
                        ...current,
                        firstName: event.target.value,
                      }))
                    }
                  />
                </label>
                <label>
                  Nom
                  <input
                    required
                    maxLength={100}
                    autoComplete="family-name"
                    value={form.lastName}
                    onChange={(event) =>
                      setForm((current) => ({
                        ...current,
                        lastName: event.target.value,
                      }))
                    }
                  />
                </label>
                <label>
                  E-mail
                  <input
                    required
                    type="email"
                    maxLength={254}
                    autoComplete="email"
                    value={form.email}
                    onChange={(event) =>
                      setForm((current) => ({
                        ...current,
                        email: event.target.value,
                      }))
                    }
                  />
                </label>
                <label>
                  Téléphone (facultatif)
                  <input
                    type="tel"
                    maxLength={30}
                    autoComplete="tel"
                    value={form.phone}
                    onChange={(event) =>
                      setForm((current) => ({
                        ...current,
                        phone: event.target.value,
                      }))
                    }
                  />
                </label>
                <label className="restaurant-owner-form-wide">
                  Mot de passe initial
                  <input
                    required
                    type="password"
                    minLength={8}
                    maxLength={128}
                    autoComplete="new-password"
                    value={form.password}
                    onChange={(event) =>
                      setForm((current) => ({
                        ...current,
                        password: event.target.value,
                      }))
                    }
                  />
                  <small>Au moins 8 caractères. Ne le réutilisez pas pour un autre compte.</small>
                </label>
              </div>
            </fieldset>

            <fieldset disabled={saving}>
              <legend>Restaurant associé</legend>
              <div className="restaurant-owner-form-grid">
                <label>
                  Nom du restaurant
                  <input
                    required
                    maxLength={120}
                    value={form.restaurantName}
                    onChange={(event) =>
                      setForm((current) => ({
                        ...current,
                        restaurantName: event.target.value,
                      }))
                    }
                  />
                </label>
                <label className="restaurant-owner-form-wide">
                  Adresse
                  <input
                    required
                    maxLength={300}
                    value={form.restaurantAddress}
                    onChange={(event) =>
                      setForm((current) => ({
                        ...current,
                        restaurantAddress: event.target.value,
                      }))
                    }
                  />
                </label>
                <label className="restaurant-owner-form-wide">
                  Description (facultative)
                  <textarea
                    rows={3}
                    maxLength={1000}
                    value={form.restaurantDescription}
                    onChange={(event) =>
                      setForm((current) => ({
                        ...current,
                        restaurantDescription: event.target.value,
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
                      setForm((current) => ({
                        ...current,
                        latitude: event.target.value,
                      }))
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
                      setForm((current) => ({
                        ...current,
                        longitude: event.target.value,
                      }))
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
            </fieldset>

            {formError && (
              <p className="message message-error" role="alert">{formError}</p>
            )}

            <div className="restaurant-owner-form-actions">
              <button
                type="submit"
                className="restaurant-owners-primary"
                disabled={saving}
              >
                {saving ? 'Création en cours…' : 'Créer le compte'}
              </button>
              <button
                type="button"
                className="button-secondary"
                disabled={saving}
                onClick={closeForm}
              >
                Annuler
              </button>
            </div>
          </form>
        </section>
      )}

      {state.status === 'loading' ? (
        <div className="restaurant-owners-message" aria-live="polite">
          <span className="spinner" aria-hidden="true" />
          <p>Chargement des restaurateurs…</p>
        </div>
      ) : state.status === 'error' ? (
        <div className="restaurant-owners-message">
          <p className="message message-error" role="alert">
            Impossible de charger les restaurateurs et leurs restaurants. Vérifiez la connexion puis réessayez.
          </p>
          <button
            type="button"
            className="button-secondary"
            onClick={() => setRetry((current) => current + 1)}
          >
            Réessayer
          </button>
        </div>
      ) : state.owners.length === 0 ? (
        <div className="restaurant-owners-message">
          <p>Aucun compte restaurateur enregistré.</p>
        </div>
      ) : (
        <>
          <div className="restaurant-owners-table-wrap">
            <table className="restaurant-owners-table">
              <thead>
                <tr>
                  <th scope="col">Restaurateur</th>
                  <th scope="col">E-mail</th>
                  <th scope="col">Téléphone</th>
                  <th scope="col">Restaurant(s)</th>
                  <th scope="col">Statut</th>
                  <th scope="col">Créé le</th>
                </tr>
              </thead>
              <tbody>
                {state.owners.map((owner) => (
                  <tr key={owner.id}>
                    <th scope="row">
                      {[owner.firstName, owner.lastName].filter(Boolean).join(' ')}
                    </th>
                    <td>{owner.email}</td>
                    <td>{owner.phone || '—'}</td>
                    <td>
                      {owner.restaurants.length > 0
                        ? owner.restaurants.join(', ')
                        : 'Aucun restaurant associé'}
                    </td>
                    <td>
                      <span className={`user-status-badge is-${owner.status.toLowerCase()}`}>
                        {userStatusNames[owner.status]}
                      </span>
                    </td>
                    <td>
                      {owner.createdAt
                        ? new Date(owner.createdAt).toLocaleDateString('fr-TN')
                        : '—'}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <div className="restaurant-owners-pagination">
            <span>
              {`${page * pageSize + 1}–${Math.min(
                (page + 1) * pageSize,
                state.total,
              )} sur ${state.total} restaurateurs`}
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

export default RestaurantOwnersContent
