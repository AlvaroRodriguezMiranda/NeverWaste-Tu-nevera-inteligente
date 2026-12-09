package com.example.fridgemanager.data

import com.example.fridgemanager.food.isValidProductBarcode
import com.example.fridgemanager.food.productImageUrl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.URL
import javax.net.ssl.HttpsURLConnection

internal data class CatalogProduct(
    val barcode: String,
    val name: String? = null,
    val categoryTags: List<String> = emptyList(),
    val imageUrl: String? = null
)

internal sealed interface ProductLookup {
    data class Found(val product: CatalogProduct) : ProductLookup
    data object NotFound : ProductLookup

    enum class Error : ProductLookup { NETWORK, TIMEOUT, SERVICE, INVALID_RESPONSE, RATE_LIMIT }
}

internal object OpenFoodFactsRepository {
    private const val ENDPOINT = "https://world.openfoodfacts.org/api/v3/product"
    private const val FIELDS = "code,product_name_es,product_name,categories_tags,image_front_small_url,image_front_url"
    private const val USER_AGENT = "NeverWaste/1.0 (Android; https://github.com/AlvaroRodriguezMiranda/NeverWaste-Tu-nevera-inteligente)"
    private const val REQUEST_LIMIT = 15
    private const val ONE_MINUTE_NANOS = 60_000_000_000L
    private val requestTimes = ArrayDeque<Long>()

    suspend fun findProduct(barcode: String): ProductLookup = withContext(Dispatchers.IO) {
        if (!isValidProductBarcode(barcode)) return@withContext ProductLookup.Error.INVALID_RESPONSE
        if (!reserveRequest()) return@withContext ProductLookup.Error.RATE_LIMIT

        try {
            requestProduct(barcode)
        } catch (_: SocketTimeoutException) {
            ProductLookup.Error.TIMEOUT
        } catch (_: IOException) {
            ProductLookup.Error.NETWORK
        }
    }

    private fun requestProduct(barcode: String): ProductLookup {
        val connection = URL("$ENDPOINT/$barcode?lc=es&fields=$FIELDS").openConnection() as HttpsURLConnection
        try {
            connection.connectTimeout = 7_000
            connection.readTimeout = 8_000
            connection.instanceFollowRedirects = false
            connection.setRequestProperty("User-Agent", USER_AGENT)
            connection.setRequestProperty("Accept", "application/json")
            val status = connection.responseCode
            val body = if (status == 200) connection.inputStream.bufferedReader(Charsets.UTF_8).use {
                it.readText()
            } else null
            return decodeProductResponse(barcode, status, body)
        } finally {
            connection.disconnect()
        }
    }

    @Synchronized
    private fun reserveRequest(): Boolean {
        val now = System.nanoTime()
        while (requestTimes.firstOrNull()?.let { now - it >= ONE_MINUTE_NANOS } == true) {
            requestTimes.removeFirst()
        }
        if (requestTimes.size >= REQUEST_LIMIT) return false
        requestTimes.addLast(now)
        return true
    }
}

internal fun decodeProductResponse(barcode: String, status: Int, body: String?): ProductLookup = when (status) {
    200 -> parseProduct(barcode, body)
    404 -> ProductLookup.NotFound
    429 -> ProductLookup.Error.RATE_LIMIT
    else -> ProductLookup.Error.SERVICE
}

private fun parseProduct(barcode: String, body: String?): ProductLookup {
    if (body == null) return ProductLookup.Error.INVALID_RESPONSE
    val response = try {
        JSONObject(body)
    } catch (_: JSONException) {
        return ProductLookup.Error.INVALID_RESPONSE
    }
    val status = response.textField("status")
    if (status !in listOf("success", "success_with_warnings", "success_with_errors")) {
        return ProductLookup.Error.INVALID_RESPONSE
    }
    val product = response.optJSONObject("product") ?: return ProductLookup.Error.INVALID_RESPONSE
    val returnedCode = product.textField("code")
    // El servidor puede devolver otra representación equivalente con ceros iniciales.
    if (returnedCode != null && returnedCode.padStart(14, '0') != barcode.padStart(14, '0')) {
        return ProductLookup.Error.INVALID_RESPONSE
    }

    val tags = product.optJSONArray("categories_tags")
    return ProductLookup.Found(
        CatalogProduct(
            barcode = barcode,
            name = product.textField("product_name_es") ?: product.textField("product_name"),
            categoryTags = tags?.let { array -> (0 until array.length()).mapNotNull { array.opt(it) as? String } }
                .orEmpty(),
            imageUrl = productImageUrl(product.textField("image_front_small_url"))
                ?: productImageUrl(product.textField("image_front_url"))
        )
    )
}

private fun JSONObject.textField(key: String): String? =
    (opt(key) as? String)?.trim()?.takeIf(String::isNotEmpty)
