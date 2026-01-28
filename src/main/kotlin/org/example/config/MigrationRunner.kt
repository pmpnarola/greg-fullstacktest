package org.example.config

import org.flywaydb.core.Flyway
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import javax.sql.DataSource

@Component
class MigrationRunner(private val dataSource: DataSource) {
    private val logger = LoggerFactory.getLogger(javaClass)

    fun migrateIfNeeded(): Int {
        val result = Flyway.configure()
            .dataSource(dataSource)
            .load()
            .migrate()
        logger.info("Flyway migrations executed: {}", result.migrationsExecuted)
        return result.migrationsExecuted
    }
}
