let cartCount = 0;


// ================= ADD TO CART =================

function addToCart(productName, price) {

    cartCount++;

    document.querySelector(".cart-count").textContent = cartCount;

    alert(
        productName +
        " has been added to your cart! 🛒"
    );
}


// ================= LOGIN =================

function openLogin() {

    document.getElementById("loginModal").style.display = "flex";
}


function closeLogin() {

    document.getElementById("loginModal").style.display = "none";
}


// ================= SCROLL =================

function scrollToProducts() {

    document
        .getElementById("products")
        .scrollIntoView({
            behavior: "smooth"
        });
}


function scrollToSell() {

    document
        .getElementById("sell")
        .scrollIntoView({
            behavior: "smooth"
        });
}


// ================= CATEGORY FILTER =================

function filterCategory(category) {

    const products =
        document.querySelectorAll(".product-card");

    products.forEach(product => {

        if (
            category === "Others" ||
            product.dataset.category === category
        ) {

            product.style.display = "block";

        } else {

            product.style.display = "none";
        }

    });

    document
        .getElementById("products")
        .scrollIntoView({
            behavior: "smooth"
        });
}


// ================= SEARCH =================

function searchProducts() {

    const search =
        document
            .getElementById("searchInput")
            .value
            .toLowerCase()
            .trim();

    const products =
        document.querySelectorAll(".product-card");

    if (search === "") {

        products.forEach(product => {
            product.style.display = "block";
        });

        return;
    }

    products.forEach(product => {

        const productText =
            product.innerText.toLowerCase();

        if (productText.includes(search)) {

            product.style.display = "block";

        } else {

            product.style.display = "none";
        }

    });

    document
        .getElementById("products")
        .scrollIntoView({
            behavior: "smooth"
        });
}


// ================= CLOSE MODAL =================

window.onclick = function(event) {

    const modal =
        document.getElementById("loginModal");

    if (event.target === modal) {

        modal.style.display = "none";
    }
};