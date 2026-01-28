package org.example.product

import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

@Repository
class ProductRepository(private val jdbcClient: JdbcClient) {
    fun isSchemaReady(): Boolean {
        return try {
            jdbcClient.sql("select to_regclass('public.products')")
                .query(String::class.java)
                .optional()
                .map { it != null }
                .orElse(false)
        } catch (_: Exception) {
            false
        }
    }

    fun listProducts(search: String? = null, limit: Int = 50): List<ProductRow> {
        val sql = StringBuilder(
            """
            select
                p.id,
                p.title,
                p.handle,
                p.vendor,
                p.featured,
                count(v.id) as variant_count
            from products p
            left join product_variants v on v.product_id = p.id
            """.trimIndent()
        )

        val params = mutableMapOf<String, Any>("limit" to limit)
        if (!search.isNullOrBlank()) {
            sql.append(
                """
                
                where
                    lower(p.title) like lower(:query)
                    or lower(p.handle) like lower(:query)
                    or lower(coalesce(p.vendor, '')) like lower(:query)
                """.trimIndent()
            )
            params["query"] = "%${search.trim()}%"
        }

        sql.append(
            """
            
            group by p.id
            order by p.updated_at desc, p.id desc
            limit :limit
            """.trimIndent()
        )

        val spec = jdbcClient.sql(sql.toString())
        params.forEach { (key, value) -> spec.param(key, value) }

        return spec.query { rs, _ ->
            ProductRow(
                id = rs.getLong("id"),
                title = rs.getString("title"),
                handle = rs.getString("handle"),
                vendor = rs.getString("vendor"),
                variantCount = rs.getInt("variant_count"),
                featured = rs.getBoolean("featured")
            )
        }.list()
    }

    fun getProduct(id: Long): ProductEdit? {
        return jdbcClient.sql(
            """
            select id, title, handle, vendor, featured
            from products
            where id = :id
            """.trimIndent()
        )
            .param("id", id)
            .query { rs, _ ->
                ProductEdit(
                    id = rs.getLong("id"),
                    title = rs.getString("title"),
                    handle = rs.getString("handle"),
                    vendor = rs.getString("vendor"),
                    featured = rs.getBoolean("featured")
                )
            }
            .optional()
            .orElse(null)
    }

    fun createProduct(command: CreateProductCommand): Long {
        val productId = jdbcClient.sql(
            """
            insert into products (title, handle, vendor, featured)
            values (:title, :handle, :vendor, false)
            returning id
            """.trimIndent()
        )
            .param("title", command.title.trim())
            .param("handle", command.handle.trim())
            .param("vendor", command.vendor?.trim())
            .query(Long::class.java)
            .single()

        if (!command.variantTitle.isNullOrBlank() || command.price != null || !command.sku.isNullOrBlank()) {
            jdbcClient.sql(
                """
                insert into product_variants (product_id, title, sku, price)
                values (:productId, :title, :sku, :price)
                """.trimIndent()
            )
                .param("productId", productId)
                .param("title", command.variantTitle?.ifBlank { "Default" } ?: "Default")
                .param("sku", command.sku?.trim())
                .param("price", command.price)
                .update()
        }

        return productId
    }

    fun updateProduct(id: Long, command: UpdateProductCommand) {
        jdbcClient.sql(
            """
            update products
            set title = :title,
                handle = :handle,
                vendor = :vendor,
                featured = :featured,
                updated_at = now()
            where id = :id
            """.trimIndent()
        )
            .param("id", id)
            .param("title", command.title.trim())
            .param("handle", command.handle.trim())
            .param("vendor", command.vendor?.trim())
            .param("featured", command.featured)
            .update()
    }

    fun deleteProduct(id: Long) {
        jdbcClient.sql("delete from products where id = :id")
            .param("id", id)
            .update()
    }

    fun toggleFeatured(id: Long) {
        jdbcClient.sql(
            """
            update products
            set featured = not featured,
                updated_at = now()
            where id = :id
            """.trimIndent()
        )
            .param("id", id)
            .update()
    }

    fun upsertProductFromSource(product: FammeProduct): Long {
        val productId = jdbcClient.sql(
            """
            insert into products (source_id, title, handle, vendor, featured)
            values (:sourceId, :title, :handle, :vendor, false)
            on conflict (source_id)
            do update set
                title = excluded.title,
                handle = excluded.handle,
                vendor = excluded.vendor,
                updated_at = now()
            returning id
            """.trimIndent()
        )
            .param("sourceId", product.id)
            .param("title", product.title ?: "Untitled")
            .param("handle", product.handle ?: "")
            .param("vendor", product.vendor)
            .query(Long::class.java)
            .single()

        return productId
    }

    fun upsertVariantFromSource(productId: Long, variant: FammeVariant) {
        jdbcClient.sql(
            """
            insert into product_variants (product_id, source_id, title, sku, price)
            values (:productId, :sourceId, :title, :sku, :price)
            on conflict (source_id)
            do update set
                product_id = excluded.product_id,
                title = excluded.title,
                sku = excluded.sku,
                price = excluded.price,
                updated_at = now()
            """.trimIndent()
        )
            .param("productId", productId)
            .param("sourceId", variant.id)
            .param("title", variant.title ?: "Default")
            .param("sku", variant.sku)
            .param("price", variant.price?.toBigDecimalOrNull())
            .update()
    }

    fun deleteVariantsNotIn(productId: Long, sourceIds: List<Long>) {
        if (sourceIds.isEmpty()) {
            jdbcClient.sql("delete from product_variants where product_id = :productId")
                .param("productId", productId)
                .update()
            return
        }

        jdbcClient.sql(
            """
            delete from product_variants
            where product_id = :productId
              and source_id is not null
              and source_id not in (:sourceIds)
            """.trimIndent()
        )
            .param("productId", productId)
            .param("sourceIds", sourceIds)
            .update()
    }

}
