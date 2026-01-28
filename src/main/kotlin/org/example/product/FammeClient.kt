package org.example.product

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient

@Component
class FammeClient(builder: RestClient.Builder) {
    private val logger = LoggerFactory.getLogger(javaClass)
    private val client = builder.baseUrl("https://famme.no").build()

    fun fetchProducts(): List<FammeProduct> {
        return try {
            client.get()
                .uri("/products.json")
                .retrieve()
                .body(FammeProductsResponse::class.java)
                ?.products
                ?: emptyList()
        } catch (ex: Exception) {
            logger.warn("Failed to fetch products from Famme", ex)
            emptyList()
        }
    }
}

@JsonIgnoreProperties(ignoreUnknown = true)
data class FammeProductsResponse(
    val products: List<FammeProduct> = emptyList()
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class FammeProduct(
    val id: Long? = null,
    val title: String? = null,
    val handle: String? = null,
    val vendor: String? = null,
    val variants: List<FammeVariant> = emptyList()
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class FammeVariant(
    val id: Long? = null,
    val title: String? = null,
    val sku: String? = null,
    val price: String? = null
)
