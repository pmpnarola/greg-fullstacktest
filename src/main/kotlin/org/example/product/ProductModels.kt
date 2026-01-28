package org.example.product

import java.math.BigDecimal

data class ProductRow(
    val id: Long,
    val title: String,
    val handle: String,
    val vendor: String?,
    val variantCount: Int,
    val featured: Boolean
)

data class ProductEdit(
    val id: Long,
    val title: String,
    val handle: String,
    val vendor: String?,
    val featured: Boolean
)

data class CreateProductCommand(
    val title: String,
    val handle: String,
    val vendor: String?,
    val variantTitle: String?,
    val sku: String?,
    val price: BigDecimal?
)

data class UpdateProductCommand(
    val title: String,
    val handle: String,
    val vendor: String?,
    val featured: Boolean
)
