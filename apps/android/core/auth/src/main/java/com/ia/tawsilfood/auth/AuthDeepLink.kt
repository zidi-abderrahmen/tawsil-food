package com.ia.tawsilfood.auth

/**
 * Android deep link used by Supabase Auth to return to the application after
 * e-mail confirmation (implicit flow).
 *
 * Keep the scheme and host identical to the `intent-filter` declared in the
 * Client application manifest and to the redirect URL allowlisted in the
 * Supabase Auth URL configuration.
 */
const val TAWSILFOOD_AUTH_SCHEME = "tawsilfood"
const val TAWSILFOOD_AUTH_HOST = "auth"
const val TAWSILFOOD_AUTH_CONFIRM_PATH = "/confirm"
const val TAWSILFOOD_AUTH_REDIRECT_URL =
    "$TAWSILFOOD_AUTH_SCHEME://$TAWSILFOOD_AUTH_HOST$TAWSILFOOD_AUTH_CONFIRM_PATH"

/**
 * Reduces a phone number to its digits so client, database trigger and
 * uniqueness checks all compare the same value.
 */
fun normalizePhone(raw: String): String = raw.filter(Char::isDigit)
