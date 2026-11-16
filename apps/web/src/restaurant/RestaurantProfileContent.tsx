import { useEffect, useMemo, useState } from 'react'
import { supabase } from '../lib/supabase'
import {
  removeRestaurantImage,
  uploadRestaurantImage,
  validateImage,
} from '../lib/restaurantImages'
import './RestaurantProfileContent.css'

type RestaurantProfileContentProps = {
  currentUserId: string
}

type ProfileState =
  | { status: 'loading' }
  | { status: 'error'; message: string }
  | {
      status: 'success'
      restaurantId: string
      logoUrl: string | null
      coverUrl: string | null
    }

type FormState = {
  nom: string
  description: string
  adresse: string
  latitude: string
  longitude: string
}

const emptyForm: FormState = {
  nom: '',
  description: '',
  adresse: '',
  latitude: '',
  longitude: '',
}

const isRecord = (value: unknown): value is Record<string, unknown> =>
  typeof value === 'object' && value !== null && !Array.isArray(value)

const parseCoordinate = (value: unknown): number | null => {
  if (typeof value === 'number' && Number.isFinite(value)) return value
  if (typeof value === 'string' && value.trim() !== '') {
    const parsed = Number(value)
    if (Number.isFinite(parsed)) return parsed
  }
  return null
}

function RestaurantProfileContent({
  currentUserId,
}: RestaurantProfileContentProps) {
  const [form, setForm] = useState<FormState>(emptyForm)
  const [logoFile, setLogoFile] = useState<File | null>(null)
  const [coverFile, setCoverFile] = useState<File | null>(null)
  const [profile, setProfile] = useState<ProfileState>({ status: 'loading' })
  const [saving, setSaving] = useState(false)
  const [message, setMessage] = useState<string | null>(null)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    let active = true

    const loadProfile = async () => {
      if (!supabase) {
        setProfile({
          status: 'error',
          message: 'Le service des restaurants n’est pas disponible.',
        })
        return
      }

      const { data, error: loadError } = await supabase
        .from('restaurants')
        .select('id, nom, description, adresse, logo_url, cover_url, latitude, longitude')
        .eq('owner_id', currentUserId)
        .limit(2)
      const restaurants = Array.isArray(data) ? data : []

      if (!active) return

      if (
        loadError ||
        restaurants.length !== 1 ||
        !isRecord(restaurants[0]) ||
        typeof restaurants[0].id !== 'string' ||
        typeof restaurants[0].nom !== 'string' ||
        typeof restaurants[0].adresse !== 'string' ||
        parseCoordinate(restaurants[0].latitude) === null ||
        parseCoordinate(restaurants[0].longitude) === null ||
        (restaurants[0].description !== null &&
          typeof restaurants[0].description !== 'string') ||
        (restaurants[0].logo_url !== null &&
          typeof restaurants[0].logo_url !== 'string') ||
        (restaurants[0].cover_url !== null &&
          typeof restaurants[0].cover_url !== 'string')
      ) {
        setProfile({
          status: 'error',
          message:
            loadError?.message ??
            (restaurants.length > 1
              ? 'Plusieurs restaurants sont associés à ce compte.'
              : 'Aucun restaurant valide n’est associé à ce compte.'),
        })
        return
      }

      const restaurant = restaurants[0]
      setForm({
        nom: restaurant.nom,
        description: restaurant.description ?? '',
        adresse: restaurant.adresse,
        latitude: String(restaurant.latitude),
        longitude: String(restaurant.longitude),
      })
      setProfile({
        status: 'success',
        restaurantId: restaurant.id,
        logoUrl: restaurant.logo_url,
        coverUrl: restaurant.cover_url,
      })
    }

    void loadProfile()
    return () => {
      active = false
    }
  }, [currentUserId])

  const mapUrl = useMemo(() => {
    const latitude = parseCoordinate(form.latitude)
    const longitude = parseCoordinate(form.longitude)
    if (
      latitude === null ||
      longitude === null ||
      latitude < -90 ||
      latitude > 90 ||
      longitude < -180 ||
      longitude > 180
    ) {
      return null
    }

    const delta = 0.02
    const bbox = [
      longitude - delta,
      latitude - delta,
      longitude + delta,
      latitude + delta,
    ]
      .map((coordinate) => coordinate.toFixed(6))
      .join('%2C')
    return `https://www.openstreetmap.org/export/embed.html?bbox=${bbox}&layer=mapnik&marker=${latitude}%2C${longitude}`
  }, [form.latitude, form.longitude])

  const selectImage = (
    file: File | undefined,
    setter: (file: File | null) => void,
  ) => {
    if (!file) return
    const validationError = validateImage(file)
    if (validationError) {
      setError(validationError)
      return
    }
    setError(null)
    setter(file)
  }

  const saveProfile = async (event: React.FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    setMessage(null)
    setError(null)

    if (profile.status !== 'success' || !supabase) {
      setError('Le service des restaurants n’est pas disponible.')
      return
    }

    const latitude = parseCoordinate(form.latitude)
    const longitude = parseCoordinate(form.longitude)
    if (
      !form.nom.trim() ||
      !form.adresse.trim() ||
      latitude === null ||
      latitude < -90 ||
      latitude > 90 ||
      longitude === null ||
      longitude < -180 ||
      longitude > 180
    ) {
      setError('Vérifiez le nom, l’adresse et les coordonnées.')
      return
    }

    setSaving(true)
    try {
      let logoUrl = profile.logoUrl
      let coverUrl = profile.coverUrl

      if (logoFile) {
        logoUrl = await uploadRestaurantImage(
          profile.restaurantId,
          'logo',
          logoFile,
        )
      }
      if (coverFile) {
        coverUrl = await uploadRestaurantImage(
          profile.restaurantId,
          'cover',
          coverFile,
        )
      }

      const { error: updateError } = await supabase
        .from('restaurants')
        .update({
          nom: form.nom.trim(),
          description: form.description.trim() || null,
          adresse: form.adresse.trim(),
          latitude,
          longitude,
          logo_url: logoUrl,
          cover_url: coverUrl,
        })
        .eq('id', profile.restaurantId)
        .eq('owner_id', currentUserId)

      if (updateError) throw updateError

      if (logoFile && profile.logoUrl && profile.logoUrl !== logoUrl) {
        await removeRestaurantImage(profile.logoUrl)
      }
      if (coverFile && profile.coverUrl && profile.coverUrl !== coverUrl) {
        await removeRestaurantImage(profile.coverUrl)
      }

      setProfile({ ...profile, logoUrl, coverUrl })
      setLogoFile(null)
      setCoverFile(null)
      setMessage('Les informations du restaurant ont été enregistrées.')
    } catch (saveError: unknown) {
      const detail = saveError instanceof Error ? saveError.message : String(saveError)
      setError(`Impossible d’enregistrer le restaurant : ${detail}`)
    } finally {
      setSaving(false)
    }
  }

  if (profile.status === 'loading') {
    return (
      <div className="restaurant-profile-message" aria-live="polite">
        <span className="spinner" aria-hidden="true" />
        <p>Chargement du restaurant…</p>
      </div>
    )
  }

  if (profile.status === 'error') {
    return (
      <p className="message message-error" role="alert">
        {profile.message}
      </p>
    )
  }

  return (
    <section className="restaurant-profile" aria-label="Profil du restaurant">
      {message && <p className="restaurant-profile-success" role="status">{message}</p>}
      {error && <p className="message message-error" role="alert">{error}</p>}
      <form className="restaurant-profile-form" onSubmit={(event) => void saveProfile(event)}>
        <div className="restaurant-profile-fields">
          <label>
            Nom du restaurant
            <input
              value={form.nom}
              onChange={(event) => setForm({ ...form, nom: event.target.value })}
              required
              maxLength={150}
            />
          </label>
          <label>
            Adresse
            <input
              value={form.adresse}
              onChange={(event) => setForm({ ...form, adresse: event.target.value })}
              required
              maxLength={500}
            />
          </label>
          <label className="restaurant-profile-wide">
            Description
            <textarea
              value={form.description}
              onChange={(event) =>
                setForm({ ...form, description: event.target.value })
              }
              rows={4}
              maxLength={1000}
            />
          </label>
        </div>

        <section className="restaurant-profile-media" aria-label="Images du restaurant">
          <h2>Images</h2>
          <div className="restaurant-profile-media-grid">
            <label>
              Logo
              <input
                type="file"
                accept="image/jpeg,image/png"
                onChange={(event) => selectImage(event.target.files?.[0], setLogoFile)}
              />
              {profile.logoUrl && (
                <img src={profile.logoUrl} alt="Logo actuel du restaurant" />
              )}
            </label>
            <label>
              Couverture
              <input
                type="file"
                accept="image/jpeg,image/png"
                onChange={(event) => selectImage(event.target.files?.[0], setCoverFile)}
              />
              {profile.coverUrl && (
                <img src={profile.coverUrl} alt="Couverture actuelle du restaurant" />
              )}
            </label>
          </div>
          <p>Formats acceptés : JPEG ou PNG, 2 Mo maximum.</p>
        </section>

        <section className="restaurant-profile-location" aria-label="Localisation">
          <h2>Localisation</h2>
          <div className="restaurant-profile-coordinates">
            <label>
              Latitude
              <input
                type="number"
                min="-90"
                max="90"
                step="any"
                value={form.latitude}
                onChange={(event) =>
                  setForm({ ...form, latitude: event.target.value })
                }
                required
              />
            </label>
            <label>
              Longitude
              <input
                type="number"
                min="-180"
                max="180"
                step="any"
                value={form.longitude}
                onChange={(event) =>
                  setForm({ ...form, longitude: event.target.value })
                }
                required
              />
            </label>
          </div>
          {mapUrl ? (
            <iframe
              title="Carte de localisation du restaurant"
              src={mapUrl}
              loading="lazy"
            />
          ) : (
            <p className="restaurant-profile-map-message">
              Saisissez des coordonnées valides pour afficher la carte.
            </p>
          )}
        </section>

        <button type="submit" className="restaurant-profile-save" disabled={saving}>
          {saving ? 'Enregistrement…' : 'Enregistrer les modifications'}
        </button>
      </form>
    </section>
  )
}

export default RestaurantProfileContent
