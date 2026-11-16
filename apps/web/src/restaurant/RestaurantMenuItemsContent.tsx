import { useEffect, useState, type ChangeEvent, type FormEvent } from 'react'
import { listCategories, type Category } from '../lib/categories'
import {
  createMenuItem,
  deleteMenuItem,
  DISH_ORDERED_MESSAGE,
  listMenuItems,
  setMenuItemAvailability,
  updateMenuItem,
  type MenuItem,
  type MenuItemInput,
} from '../lib/menuItems'
import {
  removeRestaurantImage,
  uploadRestaurantImage,
  validateImage,
} from '../lib/restaurantImages'
import './RestaurantMenuItemsContent.css'

type RestaurantMenuItemsContentProps = {
  restaurantId: string
}

type DataState = {
  categories: Category[]
  items: MenuItem[]
}

type FormState = {
  categoryId: string
  name: string
  description: string
  price: string
  imageUrl: string | null
  available: boolean
}

const emptyForm: FormState = {
  categoryId: '',
  name: '',
  description: '',
  price: '',
  imageUrl: null,
  available: true,
}

function toInput(form: FormState): MenuItemInput {
  return {
    category_id: form.categoryId,
    nom: form.name,
    description: form.description,
    prix: Number(form.price),
    image_url: form.imageUrl,
    is_available: form.available,
  }
}

function RestaurantMenuItemsContent({
  restaurantId,
}: RestaurantMenuItemsContentProps) {
  const [data, setData] = useState<DataState | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [notice, setNotice] = useState<string | null>(null)
  const [form, setForm] = useState<FormState>(emptyForm)
  const [editingId, setEditingId] = useState<string | null>(null)
  const [deletingId, setDeletingId] = useState<string | null>(null)
  const [busy, setBusy] = useState(false)

  const loadData = async () => {
    setError(null)
    try {
      const [categories, items] = await Promise.all([
        listCategories(restaurantId),
        listMenuItems(restaurantId),
      ])
      setData({ categories, items })
      setForm((current) => ({
        ...current,
        categoryId: current.categoryId || categories[0]?.id || '',
      }))
    } catch (loadError: unknown) {
      setError(loadError instanceof Error ? loadError.message : String(loadError))
    }
  }

  useEffect(() => {
    let active = true
    const loadInitialData = async () => {
      try {
        const [categories, items] = await Promise.all([
          listCategories(restaurantId),
          listMenuItems(restaurantId),
        ])
        if (active) {
          setData({ categories, items })
          setForm((current) => ({
            ...current,
            categoryId: current.categoryId || categories[0]?.id || '',
          }))
        }
      } catch (loadError: unknown) {
        if (active) {
          setError(loadError instanceof Error ? loadError.message : String(loadError))
        }
      }
    }
    void loadInitialData()
    return () => {
      active = false
    }
  }, [restaurantId])

  const resetForm = () => {
    setEditingId(null)
    setForm({
      ...emptyForm,
      categoryId: data?.categories[0]?.id ?? '',
    })
  }

  const handleImageChange = async (event: ChangeEvent<HTMLInputElement>) => {
    const file = event.target.files?.[0]
    event.target.value = ''
    if (!file) return

    const validationError = validateImage(file)
    if (validationError) {
      setNotice(validationError)
      return
    }

    setBusy(true)
    setNotice(null)
    try {
      const imageUrl = await uploadRestaurantImage(restaurantId, 'dish', file)
      setForm((current) => ({ ...current, imageUrl }))
      setNotice('Image du plat téléversée.')
    } catch (uploadError: unknown) {
      setNotice(uploadError instanceof Error ? uploadError.message : String(uploadError))
    } finally {
      setBusy(false)
    }
  }

  const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    setBusy(true)
    setNotice(null)
    try {
      const input = toInput(form)
      if (editingId) {
        const previous = data?.items.find((item) => item.id === editingId)
        await updateMenuItem(editingId, input)
        if (previous?.image_url && previous.image_url !== input.image_url) {
          await removeRestaurantImage(previous.image_url)
        }
        setNotice('Le plat a été modifié.')
      } else {
        await createMenuItem(input)
        setNotice('Le plat a été créé.')
      }
      resetForm()
      await loadData()
    } catch (saveError: unknown) {
      setNotice(saveError instanceof Error ? saveError.message : String(saveError))
    } finally {
      setBusy(false)
    }
  }

  const startEditing = (item: MenuItem) => {
    setEditingId(item.id)
    setForm({
      categoryId: item.category_id,
      name: item.nom,
      description: item.description ?? '',
      price: item.prix.toFixed(3),
      imageUrl: item.image_url,
      available: item.is_available,
    })
    setNotice(null)
  }

  const handleAvailability = async (item: MenuItem) => {
    setBusy(true)
    setNotice(null)
    try {
      await setMenuItemAvailability(item.id, !item.is_available)
      setNotice(
        !item.is_available
          ? 'Le plat est maintenant disponible.'
          : 'Le plat est maintenant indisponible.',
      )
      await loadData()
    } catch (availabilityError: unknown) {
      setNotice(
        availabilityError instanceof Error
          ? availabilityError.message
          : String(availabilityError),
      )
    } finally {
      setBusy(false)
    }
  }

  const handleDelete = async (item: MenuItem) => {
    if (deletingId !== item.id) {
      setDeletingId(item.id)
      return
    }

    setBusy(true)
    setNotice(null)
    try {
      await deleteMenuItem(item.id)
      if (item.image_url) await removeRestaurantImage(item.image_url)
      setDeletingId(null)
      setNotice('Le plat a été supprimé.')
      await loadData()
    } catch (deleteError: unknown) {
      setDeletingId(null)
      setNotice(
        deleteError instanceof Error && deleteError.message === DISH_ORDERED_MESSAGE
          ? deleteError.message
          : deleteError instanceof Error
            ? deleteError.message
            : String(deleteError),
      )
    } finally {
      setBusy(false)
    }
  }

  if (error) {
    return (
      <div className="admin-orders-message">
        <p className="message message-error" role="alert">{error}</p>
        <button type="button" className="button-secondary" onClick={() => void loadData()}>
          Réessayer
        </button>
      </div>
    )
  }

  if (!data) {
    return (
      <div className="admin-orders-message" aria-live="polite">
        <span className="spinner" aria-hidden="true" />
        <p>Chargement des plats…</p>
      </div>
    )
  }

  return (
    <section className="restaurant-menu-items" aria-label="Gestion des plats">
      {data.categories.length === 0 ? (
        <p className="message message-error" role="alert">
          Créez d’abord une catégorie avant d’ajouter un plat.
        </p>
      ) : (
        <form className="restaurant-menu-form" onSubmit={(event) => void handleSubmit(event)}>
          <div className="restaurant-menu-form-heading">
            <h2>{editingId ? 'Modifier le plat' : 'Nouveau plat'}</h2>
            {editingId && (
              <button type="button" className="button-secondary" onClick={resetForm} disabled={busy}>
                Annuler
              </button>
            )}
          </div>
          <div className="restaurant-menu-form-grid">
            <label>
              Nom du plat
              <input
                value={form.name}
                onChange={(event) => setForm((current) => ({ ...current, name: event.target.value }))}
                maxLength={120}
                required
                disabled={busy}
              />
            </label>
            <label>
              Catégorie
              <select
                value={form.categoryId}
                onChange={(event) => setForm((current) => ({ ...current, categoryId: event.target.value }))}
                required
                disabled={busy}
              >
                <option value="">Choisir une catégorie</option>
                {data.categories.map((category) => (
                  <option value={category.id} key={category.id}>{category.nom}</option>
                ))}
              </select>
            </label>
            <label>
              Prix (DT)
              <input
                type="number"
                min="0"
                step="0.001"
                value={form.price}
                onChange={(event) => setForm((current) => ({ ...current, price: event.target.value }))}
                required
                disabled={busy}
              />
            </label>
          </div>
          <label>
            Description
            <textarea
              value={form.description}
              onChange={(event) => setForm((current) => ({ ...current, description: event.target.value }))}
              rows={3}
              maxLength={500}
              disabled={busy}
            />
          </label>
          <div className="restaurant-menu-form-footer">
            <label className="restaurant-menu-file">
              Image JPEG/PNG (2 Mo max.)
              <input type="file" accept="image/jpeg,image/png" onChange={(event) => void handleImageChange(event)} disabled={busy} />
            </label>
            {form.imageUrl && <span className="restaurant-menu-image-ready">Image prête</span>}
            <label className="restaurant-menu-availability">
              <input
                type="checkbox"
                checked={form.available}
                onChange={(event) => setForm((current) => ({ ...current, available: event.target.checked }))}
                disabled={busy}
              />
              Disponible
            </label>
            <button type="submit" disabled={busy || !form.categoryId}>
              {editingId ? 'Enregistrer' : 'Ajouter le plat'}
            </button>
          </div>
        </form>
      )}

      {notice && <p className="message message-info" role="status">{notice}</p>}

      {data.items.length === 0 ? (
        <div className="admin-placeholder">
          <span className="notice-indicator" aria-hidden="true" />
          <div>
            <h2>Aucun plat</h2>
            <p>Ajoutez un plat pour commencer votre menu.</p>
          </div>
        </div>
      ) : (
        <div className="restaurant-menu-list">
          {data.items.map((item) => (
            <article className={`restaurant-menu-card${item.is_available ? '' : ' is-unavailable'}`} key={item.id}>
              {item.image_url ? (
                <img src={item.image_url} alt="" className="restaurant-menu-image" />
              ) : (
                <div className="restaurant-menu-image restaurant-menu-image-empty" aria-hidden="true">T</div>
              )}
              <div className="restaurant-menu-copy">
                <div className="restaurant-menu-card-heading">
                  <h2>{item.nom}</h2>
                  <strong>{item.prix.toFixed(3)} DT</strong>
                </div>
                <p>{item.categoryName} · {item.is_available ? 'Disponible' : 'Indisponible'}</p>
                {item.description && <span>{item.description}</span>}
              </div>
              <div className="restaurant-menu-actions">
                <button type="button" className="button-secondary" onClick={() => startEditing(item)} disabled={busy}>
                  Modifier
                </button>
                <button type="button" className="button-secondary" onClick={() => void handleAvailability(item)} disabled={busy}>
                  {item.is_available ? 'Rendre indisponible' : 'Rendre disponible'}
                </button>
                <button
                  type="button"
                  className={deletingId === item.id ? 'restaurant-menu-delete-confirm' : 'button-secondary'}
                  onClick={() => void handleDelete(item)}
                  disabled={busy}
                >
                  {deletingId === item.id ? 'Confirmer la suppression' : 'Supprimer'}
                </button>
                {deletingId === item.id && (
                  <button type="button" className="button-secondary" onClick={() => setDeletingId(null)} disabled={busy}>
                    Annuler
                  </button>
                )}
              </div>
            </article>
          ))}
        </div>
      )}
    </section>
  )
}

export default RestaurantMenuItemsContent
