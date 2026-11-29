package com.ia.tawsilfood.ui.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ia.tawsilfood.auth.OrderRepository
import com.ia.tawsilfood.auth.OrderSummary
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Filter applied to the archive (finished orders) only. */
enum class HistoryFilter(val label: String) {
    All("Tout"),
    Delivered("Livrées"),
    Cancelled("Annulées");

    fun matches(status: String): Boolean = when (this) {
        All -> true
        Delivered -> status == "DELIVERED"
        Cancelled -> status == "CANCELLED" || status == "REJECTED"
    }
}

/** Archive orders belonging to one calendar month, newest first. */
data class HistorySection(
    val label: String,
    val orders: List<OrderSummary>,
)

/** A restaurant the client orders from repeatedly (a reorder shortcut). */
data class FrequentRestaurant(
    val name: String,
    val orderCount: Int,
    val lastOrder: OrderSummary,
)

/**
 * Everything derived from the order list alone. Built once per load so that
 * typing in the search field or switching a filter never recomputes it.
 *
 * @property active orders still in progress (anything between CREATED and PICKED_UP).
 * @property past finished orders: delivered, refused, cancelled, or unknown statuses.
 * @property frequent restaurants of delivered orders, most ordered first.
 */
data class OrdersOverview(
    val active: List<OrderSummary>,
    val past: List<OrderSummary>,
    val deliveredCount: Int,
    val cancelledCount: Int,
    val totalSpent: Double,
    val favoriteRestaurant: String?,
    val frequent: List<FrequentRestaurant>,
) {
    fun count(filter: HistoryFilter): Int = when (filter) {
        HistoryFilter.All -> past.size
        HistoryFilter.Delivered -> deliveredCount
        HistoryFilter.Cancelled -> cancelledCount
    }

    companion object {
        fun of(orders: List<OrderSummary>): OrdersOverview {
            val (active, past) = orders.partition { it.isLive }
            val delivered = past.filter { it.status == "DELIVERED" }

            // `orders` arrive newest first, so the first order of each group is the
            // latest one and ties in the count keep the most recent restaurant first.
            val named = delivered.mapNotNull { order ->
                order.restaurantName
                    ?.trim()
                    ?.takeIf(String::isNotEmpty)
                    ?.let { name -> name to order }
            }
            val frequent = named
                .groupBy({ it.first.lowercase() }, { it })
                .values
                .map { group ->
                    FrequentRestaurant(
                        name = group.first().first,
                        orderCount = group.size,
                        lastOrder = group.first().second,
                    )
                }
                .sortedByDescending { it.orderCount }
                .take(MAX_FREQUENT)

            return OrdersOverview(
                active = active,
                past = past,
                deliveredCount = delivered.size,
                cancelledCount = past.count { HistoryFilter.Cancelled.matches(it.status) },
                totalSpent = delivered.sumOf { it.totalPrice },
                favoriteRestaurant = frequent.firstOrNull()
                    ?.takeIf { it.orderCount >= 2 }
                    ?.name,
                frequent = frequent,
            )
        }
    }
}

sealed interface OrdersUiState {
    data object Loading : OrdersUiState

    data class Content(
        val orders: List<OrderSummary>,
        val filter: HistoryFilter = HistoryFilter.All,
        val query: String = "",
        /** Derived once per load; [copy] keeps the same instance on filter/query changes. */
        val overview: OrdersOverview = OrdersOverview.of(orders),
    ) : OrdersUiState {

        /** The archive after applying [filter] and [query], grouped by month. */
        val historySections: List<HistorySection> by lazy(LazyThreadSafetyMode.NONE) {
            buildHistorySections(overview.past, filter, query)
        }

        fun withOrders(newOrders: List<OrderSummary>): Content =
            copy(orders = newOrders, overview = OrdersOverview.of(newOrders))
    }

    data class Failure(val message: String) : OrdersUiState
}

private const val MAX_FREQUENT = 6

private val monthFormatter = DateTimeFormatter.ofPattern("LLLL yyyy", Locale.FRENCH)

/** An order still moving through the lifecycle (delivered orders are history). */
internal val OrderSummary.isLive: Boolean
    get() = isRunningOrder(status) && status != "DELIVERED"

/** Epoch millis of the PostgREST `created_at`, or null if it cannot be parsed. */
internal fun orderEpochMillis(createdAt: String): Long? = try {
    OffsetDateTime.parse(createdAt).toInstant().toEpochMilli()
} catch (_: Exception) {
    null
}

/** "Novembre 2026" in the device timezone; "Autres" for unparseable dates. */
internal fun orderMonthLabel(createdAt: String): String = try {
    OffsetDateTime.parse(createdAt)
        .atZoneSameInstant(ZoneId.systemDefault())
        .format(monthFormatter)
        .replaceFirstChar { it.titlecase(Locale.FRENCH) }
} catch (_: Exception) {
    "Autres"
}

internal fun buildHistorySections(
    past: List<OrderSummary>,
    filter: HistoryFilter,
    query: String,
): List<HistorySection> {
    val term = query.trim()
    return past
        .filter { order ->
            filter.matches(order.status) &&
                    (term.isEmpty() ||
                            order.restaurantName?.contains(term, ignoreCase = true) == true)
        }
        .groupBy { orderMonthLabel(it.createdAt) }
        .map { (label, orders) -> HistorySection(label, orders) }
}

/**
 * Loads the signed-in client's order history, newest first, and exposes the
 * derived views the hub needs (live orders, reorder shortcuts, archive).
 *
 * The list is read-only and loaded through `OrderRepository.listMine()`, whose
 * RLS boundary keeps the history limited to the caller's orders.
 */
class OrdersViewModel(
    private val repository: OrderRepository = OrderRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow<OrdersUiState>(OrdersUiState.Loading)
    val uiState: StateFlow<OrdersUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadOrders()
    }

    /**
     * Reloads the history. Called whenever the screen resumes, and periodically
     * while an order is in progress. When content is already on screen the
     * refresh is silent: no spinner, and filters and scroll position survive.
     */
    fun loadOrders() {
        if (loadJob?.isActive == true) return
        loadJob = viewModelScope.launch {
            if (_uiState.value !is OrdersUiState.Content) {
                _uiState.value = OrdersUiState.Loading
            }
            _uiState.value = try {
                if (repository.isConfigured) {
                    val orders = repository.listMine()
                    when (val current = _uiState.value) {
                        is OrdersUiState.Content -> current.withOrders(orders)
                        else -> OrdersUiState.Content(orders)
                    }
                } else {
                    OrdersUiState.Failure("La configuration Supabase est manquante.")
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                // A failed silent refresh keeps showing the last known orders.
                (_uiState.value as? OrdersUiState.Content)
                    ?: OrdersUiState.Failure("Impossible de charger vos commandes. Réessayez.")
            }
        }
    }

    fun onFilterChange(filter: HistoryFilter) {
        val current = _uiState.value
        if (current is OrdersUiState.Content) {
            _uiState.value = current.copy(filter = filter)
        }
    }

    fun onQueryChange(query: String) {
        val current = _uiState.value
        if (current is OrdersUiState.Content) {
            _uiState.value = current.copy(query = query)
        }
    }

    fun onClearHistoryFilters() {
        val current = _uiState.value
        if (current is OrdersUiState.Content) {
            _uiState.value = current.copy(filter = HistoryFilter.All, query = "")
        }
    }
}