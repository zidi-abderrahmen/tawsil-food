import { useEffect, useState, type FormEvent } from 'react'
import {
  CATEGORY_IN_USE_MESSAGE,
  createCategory,
  deleteCategory,
  listCategories,
  renameCategory,
  type Category,
} from '../lib/categories'
import './RestaurantCategoriesContent.css'

type RestaurantCategoriesContentProps = {
  restaurantId: string
}

type CategoryState =
  | { status: 'loading' }
  | { status: 'success'; categories: Category[] }
  | { status: 'error'; message: string }

function RestaurantCategoriesContent({
  restaurantId,
}: RestaurantCategoriesContentProps) {
  const [state, setState] = useState<CategoryState>({ status: 'loading' })
  const [newName, setNewName] = useState('')
  const [editingId, setEditingId] = useState<string | null>(null)
  const [editingName, setEditingName] = useState('')
  const [deletingId, setDeletingId] = useState<string | null>(null)
  const [busy, setBusy] = useState(false)
  const [notice, setNotice] = useState<string | null>(null)

  const loadCategories = async () => {
    setState({ status: 'loading' })
    try {
      setState({
        status: 'success',
        categories: await listCategories(restaurantId),
      })
    } catch (error: unknown) {
      setState({
        status: 'error',
        message: error instanceof Error ? error.message : String(error),
      })
    }
  }

  useEffect(() => {
    let active = true

    const loadInitialCategories = async () => {
      try {
        const categories = await listCategories(restaurantId)
        if (active) setState({ status: 'success', categories })
      } catch (error: unknown) {
        if (active) {
          setState({
            status: 'error',
            message: error instanceof Error ? error.message : String(error),
          })
        }
      }
    }

    void loadInitialCategories()
    return () => {
      active = false
    }
  }, [restaurantId])

  const handleCreate = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    setBusy(true)
    setNotice(null)
    try {
      await createCategory(restaurantId, newName)
      setNewName('')
      setNotice('La catégorie a été créée.')
      await loadCategories()
    } catch (error: unknown) {
      setNotice(error instanceof Error ? error.message : String(error))
    } finally {
      setBusy(false)
    }
  }

  const startEditing = (category: Category) => {
    setEditingId(category.id)
    setEditingName(category.nom)
    setNotice(null)
  }

  const handleRename = async (categoryId: string) => {
    setBusy(true)
    setNotice(null)
    try {
      await renameCategory(categoryId, editingName)
      setEditingId(null)
      setEditingName('')
      setNotice('La catégorie a été renommée.')
      await loadCategories()
    } catch (error: unknown) {
      setNotice(error instanceof Error ? error.message : String(error))
    } finally {
      setBusy(false)
    }
  }

  const handleDelete = async (category: Category) => {
    if (deletingId !== category.id) {
      setDeletingId(category.id)
      return
    }

    setBusy(true)
    setNotice(null)
    try {
      await deleteCategory(category.id)
      setDeletingId(null)
      setNotice('La catégorie a été supprimée.')
      await loadCategories()
    } catch (error: unknown) {
      setDeletingId(null)
      setNotice(
        error instanceof Error && error.message === CATEGORY_IN_USE_MESSAGE
          ? error.message
          : error instanceof Error
            ? error.message
            : String(error),
      )
    } finally {
      setBusy(false)
    }
  }

  return (
    <section className="restaurant-categories" aria-label="Gestion des catégories">
      <form className="restaurant-category-create" onSubmit={(event) => void handleCreate(event)}>
        <label htmlFor="new-category-name">Nouvelle catégorie</label>
        <div>
          <input
            id="new-category-name"
            value={newName}
            onChange={(event) => setNewName(event.target.value)}
            placeholder="Ex. Pizzas"
            maxLength={80}
            disabled={busy}
          />
          <button type="submit" disabled={busy || !newName.trim()}>
            Ajouter
          </button>
        </div>
      </form>

      {notice && (
        <p className="message message-info" role="status">{notice}</p>
      )}

      {state.status === 'loading' ? (
        <div className="admin-orders-message" aria-live="polite">
          <span className="spinner" aria-hidden="true" />
          <p>Chargement des catégories…</p>
        </div>
      ) : state.status === 'error' ? (
        <div className="admin-orders-message">
          <p className="message message-error" role="alert">{state.message}</p>
          <button type="button" className="button-secondary" onClick={() => void loadCategories()}>
            Réessayer
          </button>
        </div>
      ) : state.categories.length === 0 ? (
        <div className="admin-placeholder">
          <span className="notice-indicator" aria-hidden="true" />
          <div>
            <h2>Aucune catégorie</h2>
            <p>Créez une première catégorie pour organiser vos plats.</p>
          </div>
        </div>
      ) : (
        <div className="restaurant-category-list">
          {state.categories.map((category) => (
            <article className="restaurant-category-card" key={category.id}>
              {editingId === category.id ? (
                <input
                  aria-label={`Nom de ${category.nom}`}
                  value={editingName}
                  onChange={(event) => setEditingName(event.target.value)}
                  maxLength={80}
                  disabled={busy}
                />
              ) : (
                <div>
                  <h2>{category.nom}</h2>
                  <p>{category.dishCount} plat{category.dishCount === 1 ? '' : 's'}</p>
                </div>
              )}
              <div className="restaurant-category-actions">
                {editingId === category.id ? (
                  <>
                    <button
                      type="button"
                      onClick={() => void handleRename(category.id)}
                      disabled={busy || !editingName.trim()}
                    >
                      Enregistrer
                    </button>
                    <button
                      type="button"
                      className="button-secondary"
                      onClick={() => setEditingId(null)}
                      disabled={busy}
                    >
                      Annuler
                    </button>
                  </>
                ) : (
                  <button
                    type="button"
                    className="button-secondary"
                    onClick={() => startEditing(category)}
                    disabled={busy}
                  >
                    Modifier
                  </button>
                )}
                <button
                  type="button"
                  className={deletingId === category.id ? 'restaurant-category-delete-confirm' : 'button-secondary'}
                  onClick={() => void handleDelete(category)}
                  disabled={busy}
                >
                  {deletingId === category.id ? 'Confirmer la suppression' : 'Supprimer'}
                </button>
                {deletingId === category.id && (
                  <button
                    type="button"
                    className="button-secondary"
                    onClick={() => setDeletingId(null)}
                    disabled={busy}
                  >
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

export default RestaurantCategoriesContent
