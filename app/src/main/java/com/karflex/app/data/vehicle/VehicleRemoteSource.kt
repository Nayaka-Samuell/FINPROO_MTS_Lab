package com.karflex.app.data.vehicle

import android.content.Context
import com.android.volley.toolbox.StringRequest
import com.karflex.app.core.network.VolleyProvider
import com.karflex.app.data.model.Vehicle
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/** Fetches the vehicle list from the JSON given in the case, using Volley (required by the case). */
class VehicleRemoteSource(
    private val context: Context,
) {
    /** Returns the valid vehicles, or null on any network error. Cancelling the coroutine cancels the request. */
    suspend fun fetch(): List<Vehicle>? =
        suspendCancellableCoroutine { continuation ->
            val request =
                StringRequest(
                    VEHICLES_URL,
                    { body -> continuation.resume(VehicleJsonParser.parse(body)) },
                    { continuation.resume(null) },
                )
            VolleyProvider.requestQueue(context).add(request)
            continuation.invokeOnCancellation { request.cancel() }
        }

    private companion object {
        const val VEHICLES_URL =
            "https://gist.githubusercontent.com/axelkrnwn/01c506ac60735f553af951e550634b59/raw/" +
                "08489b2ff76e1356a6df38d09948716628024195/karflex.json"
    }
}
