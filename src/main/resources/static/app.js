(() => {
    const bindDeleteDialog = () => {
        const dialog = document.getElementById("delete-dialog");
        if (!dialog) {
            return;
        }

        const confirmButton = document.getElementById("confirm-delete");
        if (!confirmButton) {
            return;
        }

        confirmButton.onclick = (event) => {
            event.preventDefault();
            const productId = dialog.dataset.productId;
            if (!productId) {
                dialog.close();
                return;
            }
            if (window.htmx) {
                window.htmx.ajax("DELETE", `/products/${productId}`, {
                    target: "#product-table",
                    swap: "outerHTML"
                });
            }
            dialog.close();
        };
    };

    window.appOpenDeleteDialog = (button) => {
        const dialog = document.getElementById("delete-dialog");
        if (!dialog) {
            return;
        }
        dialog.dataset.productId = button.getAttribute("data-delete-id");
        dialog.showModal();
        bindDeleteDialog();
    };

    window.appCloseDeleteDialog = () => {
        const dialog = document.getElementById("delete-dialog");
        if (dialog) {
            dialog.close();
        }
    };

    document.addEventListener("htmx:afterSwap", (event) => {
        if (event.target && event.target.id === "products-panel") {
            bindDeleteDialog();
        }
        if (event.target && event.target.id === "product-table") {
            bindDeleteDialog();
        }
        if (event.target && event.target.id === "search-table") {
            bindDeleteDialog();
        }
    });

    document.addEventListener("DOMContentLoaded", () => {
        bindDeleteDialog();
    });
})();
