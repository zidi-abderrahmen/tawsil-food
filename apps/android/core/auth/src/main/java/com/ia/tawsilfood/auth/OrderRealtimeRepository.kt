package com.ia.tawsilfood.auth

import io.github.jan.supabase.postgrest.query.filter.FilterOperator
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.PostgresChangeFilter
import io.github.jan.supabase.realtime.RealtimeChannel
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.realtime
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Signals the connection lifecycle and each committed row change. */
sealed interface OrderRealtimeEvent {
    /** The channel is subscribed and live updates are flowing. */
    data object Connected : OrderRealtimeEvent

    /** A matching `public.orders` row was inserted, updated or deleted. */
    data object Changed : OrderRealtimeEvent

    /** Realtime is unavailable; callers should fall back to polling. */
    data class Failed(val message: String) : OrderRealtimeEvent
}

/**
 * Realtime subscriptions on `public.orders`.
 *
 * Authorization stays in the database: `postgres_changes` applies
 * `orders_select_authorized`, so a subscriber only receives rows it may read.
 * The explicit filters only narrow the stream (order id for a client detail,
 * `AVAILABLE_FOR_DELIVERY` for the delivery home).
 */
class OrderRealtimeRepository {

    val isConfigured: Boolean
        get() = supabaseClient != null

    /** Newly available orders for active delivery partners. */
    fun observeAvailableOrders(): Flow<OrderRealtimeEvent> =
        observe(
            channelId = "available-orders",
            table = "orders",
        ) {
            filter("status", FilterOperator.EQ, "AVAILABLE_FOR_DELIVERY")
        }

    /** Status and driver-position changes of one client order. */
    fun observeOrder(orderId: String): Flow<OrderRealtimeEvent> =
        observe(
            channelId = "order-$orderId",
            table = "orders",
        ) {
            filter("id", FilterOperator.EQ, orderId)
        }

    private fun observe(
        channelId: String,
        table: String,
        filter: PostgresChangeFilter.() -> Unit,
    ): Flow<OrderRealtimeEvent> = channelFlow {
        val client = supabaseClient
        if (client == null) {
            trySend(
                OrderRealtimeEvent.Failed(
                    "La configuration Supabase est manquante.",
                ),
            )
            return@channelFlow
        }

        val channel = client.channel(channelId)
        val changes = channel.postgresChangeFlow<PostgresAction>(schema = "public") {
            this.table = table
            filter()
        }

        var subscribed = false

        val changesJob = launch {
            changes.collect { trySend(OrderRealtimeEvent.Changed) }
        }
        val statusJob = launch {
            channel.status.collect { status ->
                when (status) {
                    RealtimeChannel.Status.SUBSCRIBED -> {
                        subscribed = true
                        trySend(OrderRealtimeEvent.Connected)
                    }
                    RealtimeChannel.Status.UNSUBSCRIBED -> if (subscribed) {
                        trySend(
                            OrderRealtimeEvent.Failed(
                                "La connexion temps réel a été interrompue.",
                            ),
                        )
                    }
                    else -> Unit
                }
            }
        }
        val timeoutJob = launch {
            delay(SUBSCRIPTION_TIMEOUT_MS)
            if (!subscribed) {
                trySend(
                    OrderRealtimeEvent.Failed(
                        "Le temps réel n’est pas disponible.",
                    ),
                )
            }
        }

        try {
            channel.subscribe()
            awaitCancellation()
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            trySend(
                OrderRealtimeEvent.Failed(
                    "Le temps réel n’est pas disponible.",
                ),
            )
        } finally {
            changesJob.cancel()
            statusJob.cancel()
            timeoutJob.cancel()
            withContext(NonCancellable) {
                runCatching { client.realtime.removeChannel(channel) }
            }
        }
    }

    private companion object {
        const val SUBSCRIPTION_TIMEOUT_MS = 8_000L
    }
}
