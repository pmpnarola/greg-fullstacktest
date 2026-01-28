package org.example.config

import org.example.product.ProductService
import org.springframework.boot.context.event.ApplicationReadyEvent
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component

@Component
class StartupSync(
    private val migrationRunner: MigrationRunner,
    private val productService: ProductService
) {
    @EventListener(ApplicationReadyEvent::class)
    fun runStartupSync() {
        migrationRunner.migrateIfNeeded()
        productService.syncFromFamme()
    }
}
