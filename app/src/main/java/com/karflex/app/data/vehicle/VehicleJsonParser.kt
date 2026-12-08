package com.karflex.app.data.vehicle

import com.karflex.app.data.model.Vehicle
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.net.URI
import java.net.URISyntaxException

/**
 * Parses the third-party vehicle JSON (ARCHITECTURE "API contract") and validates every item (T-10).
 * Invalid items are skipped instead of failing the whole list. Malformed JSON gives an empty list.
 */
object VehicleJsonParser {
    fun parse(json: String): List<Vehicle> {
        val array =
            try {
                JSONArray(json)
            } catch (_: JSONException) {
                return emptyList()
            }
        return (0 until array.length())
            .mapNotNull { index -> array.optJSONObject(index)?.let(::parseItem) }
            .distinctBy { it.id }
    }

    private fun parseItem(item: JSONObject): Vehicle? {
        val id = wholeNumber(item, "id")?.takeIf { it > 0 } ?: return null
        val price = wholeNumber(item, "price_per_day")?.takeIf { it >= 0 } ?: return null
        return Vehicle(
            id = id,
            modelName = text(item, "model_name") ?: return null,
            type = text(item, "type") ?: return null,
            brand = text(item, "brand") ?: return null,
            pricePerDay = price,
            transmission = text(item, "transmission") ?: return null,
            image = httpsUrl(item, "image_url") ?: return null,
            description = text(item, "description") ?: return null,
        )
    }

    /** Only real JSON integers count. Strings like "5" or decimals like 5.5 are rejected. */
    private fun wholeNumber(
        item: JSONObject,
        key: String,
    ): Long? =
        when (val value = item.opt(key)) {
            is Int -> value.toLong()
            is Long -> value
            else -> null
        }

    private fun text(
        item: JSONObject,
        key: String,
    ): String? = (item.opt(key) as? String)?.trim()?.takeIf { it.isNotEmpty() }

    /** HTTPS only (cleartext is blocked app-wide), and it must have a host. */
    private fun httpsUrl(
        item: JSONObject,
        key: String,
    ): String? {
        val url = text(item, key) ?: return null
        val uri =
            try {
                URI(url)
            } catch (_: URISyntaxException) {
                return null
            }
        return url.takeIf { uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank() }
    }
}
