package org.example.product

import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ProductService(
    private val repository: ProductRepository,
    private val fammeClient: FammeClient
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    @Scheduled(initialDelayString = "PT0S", fixedDelayString = "\${app.sync.fixed-delay:PT6H}")
    @Transactional
    fun syncFromFamme() {
        if (!repository.isSchemaReady()) {
            logger.warn("Schema not ready yet; skipping product sync")
            return
        }
        val products = fammeClient.fetchProducts().take(50)
        if (products.isEmpty()) {
            logger.info("No products fetched from Famme")
            return
        }

        products.forEach { product ->
            val productId = repository.upsertProductFromSource(product)
            val variantIds = mutableListOf<Long>()
            product.variants.forEach { variant ->
                repository.upsertVariantFromSource(productId, variant)
                variant.id?.let { variantIds.add(it) }
            }
            repository.deleteVariantsNotIn(productId, variantIds)
        }

        logger.info("Synced {} products from Famme", products.size)
    }

    @Transactional
    fun createProduct(command: CreateProductCommand): Long {
        return repository.createProduct(command)
    }

    @Transactional
    fun updateProduct(id: Long, command: UpdateProductCommand) {
        repository.updateProduct(id, command)
    }

    @Transactional
    fun deleteProduct(id: Long) {
        repository.deleteProduct(id)
    }

    @Transactional
    fun toggleFeatured(id: Long) {
        repository.toggleFeatured(id)
    }
}
