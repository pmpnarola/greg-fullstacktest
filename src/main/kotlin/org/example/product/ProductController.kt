package org.example.product

import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.validation.BindingResult
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.servlet.mvc.support.RedirectAttributes

@Controller
class ProductController(
    private val repository: ProductRepository,
    private val service: ProductService
) {

    @GetMapping("/")
    fun index(model: Model): String {
        model.addAttribute("form", ProductForm())
        return "index"
    }

    @GetMapping("/products/table")
    fun productsTable(model: Model): String {
        model.addAttribute("products", repository.listProducts())
        model.addAttribute("form", ProductForm())
        return "fragments/products-panel :: panel"
    }

    @PostMapping("/products")
    fun createProduct(
        @Valid @ModelAttribute("form") form: ProductForm,
        bindingResult: BindingResult,
        model: Model
    ): String {
        if (bindingResult.hasErrors()) {
            model.addAttribute("products", repository.listProducts())
            return "fragments/products-panel :: panel"
        }

        val command = CreateProductCommand(
            title = form.title.trim(),
            handle = form.handle.trim(),
            vendor = form.vendor?.trim(),
            variantTitle = form.variantTitle?.trim(),
            sku = form.sku?.trim(),
            price = form.price?.toBigDecimalOrNull()
        )
        service.createProduct(command)

        model.addAttribute("products", repository.listProducts())
        model.addAttribute("form", ProductForm())
        return "fragments/products-panel :: panel"
    }

    @DeleteMapping("/products/{id}")
    fun deleteProduct(@PathVariable id: Long, model: Model): String {
        service.deleteProduct(id)
        model.addAttribute("products", repository.listProducts())
        return "fragments/product-table :: table"
    }

    @PostMapping("/products/{id}/feature")
    fun toggleFeatured(@PathVariable id: Long, model: Model): String {
        service.toggleFeatured(id)
        model.addAttribute("products", repository.listProducts())
        return "fragments/product-table :: table"
    }

    @GetMapping("/products/{id}/edit")
    fun editProduct(@PathVariable id: Long, model: Model): String {
        val product = repository.getProduct(id) ?: return "redirect:/"
        model.addAttribute(
            "product",
            ProductUpdateForm(
                id = product.id,
                title = product.title,
                handle = product.handle,
                vendor = product.vendor,
                featured = product.featured
            )
        )
        return "edit"
    }

    @PostMapping("/products/{id}")
    fun updateProduct(
        @PathVariable id: Long,
        @Valid @ModelAttribute("product") form: ProductUpdateForm,
        bindingResult: BindingResult,
        redirectAttributes: RedirectAttributes
    ): String {
        if (bindingResult.hasErrors()) {
            form.id = id
            return "edit"
        }

        service.updateProduct(
            id,
            UpdateProductCommand(
                title = form.title.trim(),
                handle = form.handle.trim(),
                vendor = form.vendor?.trim(),
                featured = form.featured
            )
        )

        redirectAttributes.addFlashAttribute("updated", true)
        return "redirect:/products/$id/edit"
    }

    @GetMapping("/products/search")
    fun searchPage(model: Model): String {
        model.addAttribute("query", "")
        model.addAttribute("products", repository.listProducts())
        return "search"
    }

    @GetMapping("/products/search/table")
    fun searchTable(@RequestParam("q", required = false) query: String?, model: Model): String {
        model.addAttribute("products", repository.listProducts(search = query))
        return "fragments/product-table :: table"
    }
}

data class ProductForm(
    @field:NotBlank
    @field:Size(max = 140)
    var title: String = "",
    @field:NotBlank
    @field:Size(max = 140)
    var handle: String = "",
    @field:Size(max = 140)
    var vendor: String? = null,
    @field:Size(max = 140)
    var variantTitle: String? = null,
    @field:Size(max = 140)
    var sku: String? = null,
    var price: String? = null
)

data class ProductUpdateForm(
    var id: Long = 0,
    @field:NotBlank
    @field:Size(max = 140)
    var title: String = "",
    @field:NotBlank
    @field:Size(max = 140)
    var handle: String = "",
    @field:Size(max = 140)
    var vendor: String? = null,
    var featured: Boolean = false
)
