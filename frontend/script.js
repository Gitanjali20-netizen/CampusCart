// ======================================================
// CAMPUSCART - COMPLETE FRONTEND SCRIPT
// ======================================================

const API_URL = "http://localhost:8080/api/products";
const ORDER_API = "http://localhost:8080/api/orders";

let products = [];

let currentCat =
    new URLSearchParams(window.location.search).get("cat") || "All";


// ======================================================
// CART FUNCTIONS
// ======================================================

function cart() {
    try {
        return JSON.parse(localStorage.getItem("campusCart") || "[]");
    } catch {
        return [];
    }
}

function saveCart(items) {
    localStorage.setItem("campusCart", JSON.stringify(items));
    updateCartCount();
}

function updateCartCount() {
    const count = cart().reduce(
        (total, item) => total + Number(item.qty || item.quantity || 0),
        0
    );

    document.querySelectorAll("#cartCount, .cart-count").forEach(element => {
        element.textContent = count;
    });
}


// ======================================================
// HELPER FUNCTIONS
// ======================================================

function money(value) {
    return "₹" + Number(value || 0).toLocaleString("en-IN");
}

function escapeHtml(value) {
    return String(value ?? "")
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#39;");
}

function productIcon(category) {
    const icons = {
        Books: "📚",
        Electronics: "💻",
        Stationery: "✏️",
        Hostel: "🛏️",
        Sports: "🏸",
        Fashion: "👕",
        Accessories: "🎧"
    };

    return icons[category] || "🛍️";
}

function getProductImage(product) {
    if (product.imageUrl && product.imageUrl.trim() !== "") {
        return product.imageUrl;
    }

    return `images/${product.id}.jpg`;
}


// ======================================================
// IMAGE ERROR HANDLING
// ======================================================

function handleProductImageError(image) {
    const category = image.dataset.category || "Other";

    const placeholder = document.createElement("div");

    placeholder.className = "product-placeholder";
    placeholder.textContent = productIcon(category);

    image.replaceWith(placeholder);
}


// ======================================================
// NORMALIZE DATABASE PRODUCTS
// ======================================================

function normalizeProduct(product) {
    const id = Number(
        product.id ??
        product.productId ??
        product.product_id
    );

    const category =
        product.category ??
        product.cat ??
        "Other";

    const seller =
        product.seller ??
        product.sellerName ??
        product.seller_name ??
        "Student";

    return {
        id: id,

        name:
            product.name ??
            product.productName ??
            product.product_name ??
            "Unnamed Product",

        price: Number(product.price || 0),

        category: category,

        condition: product.condition ?? "Good",

        seller: seller,

        sellerName: seller,

        sellerId:
            product.sellerId ??
            product.seller_id ??
            null,

        status: String(product.status ?? "AVAILABLE").toUpperCase(),

        imageUrl:
            product.imageUrl ??
            product.image_url ??
            "",

        description: product.description ?? ""
    };
}


// ======================================================
// LOAD PRODUCTS FROM JAVA API
// ======================================================

async function loadProductsFromDatabase() {
    const response = await fetch(API_URL);

    if (!response.ok) {
        throw new Error("Unable to load products from database.");
    }

    const data = await response.json();

    products = Array.isArray(data)
        ? data.map(normalizeProduct)
        : [];

    return products;
}


// ======================================================
// SEARCH FUNCTIONS
// ======================================================

function handleSearchKey(event) {
    if (event.key === "Enter") {
        searchProducts();
    }
}

function searchProducts() {
    const searchBox = document.getElementById("productSearch");

    if (!searchBox) return;

    const query = searchBox.value.trim();

    const params = new URLSearchParams();

    if (query) {
        params.set("q", query);
    }

    if (currentCat !== "All") {
        params.set("cat", currentCat);
    }

    const url = params.toString()
        ? "products.html?" + params.toString()
        : "products.html";

    window.history.replaceState({}, "", url);

    renderProducts();
}


// ======================================================
// CATEGORY FILTER
// ======================================================

function setCat(category, button) {
    currentCat = category;

    document.querySelectorAll(".filter").forEach(item => {
        item.classList.remove("active");
    });

    if (button) {
        button.classList.add("active");
    }

    const params = new URLSearchParams();

    const searchBox = document.getElementById("productSearch");
    const query = searchBox ? searchBox.value.trim() : "";

    if (query) {
        params.set("q", query);
    }

    if (category !== "All") {
        params.set("cat", category);
    }

    const url = params.toString()
        ? "products.html?" + params.toString()
        : "products.html";

    window.history.replaceState({}, "", url);

    renderProducts();
}


// ======================================================
// PRODUCT CARD
// ======================================================

function card(product) {
    const image = getProductImage(product);

    return `
        <article class="product-card">

            <a
                href="product-details.html?id=${product.id}"
                class="product-image-wrap"
            >
                <img
                    src="${escapeHtml(image)}"
                    alt="${escapeHtml(product.name)}"
                    class="product-image"
                    data-category="${escapeHtml(product.category)}"
                    onerror="handleProductImageError(this)"
                >
            </a>

            <div class="product-info">

                <span class="product-category">
                    ${escapeHtml(product.category)}
                </span>

                <h3>
                    <a href="product-details.html?id=${product.id}">
                        ${escapeHtml(product.name)}
                    </a>
                </h3>

                <p class="price">
                    ${money(product.price)}
                </p>

                <p class="seller">
                    Condition:
                    <b>${escapeHtml(product.condition)}</b>
                </p>

                <p class="seller">
                    Sold by:
                    <b>${escapeHtml(product.seller)}</b>
                </p>

                <div class="product-actions">

                    <a
                        class="view-btn"
                        href="product-details.html?id=${product.id}"
                    >
                        View Details
                    </a>

                    <button
                        class="add"
                        onclick="addToCart(${product.id})"
                    >
                        🛒 Add to Cart
                    </button>

                </div>

            </div>

        </article>
    `;
}


// ======================================================
// RENDER PRODUCTS PAGE
// ======================================================

async function renderProducts() {
    const grid = document.getElementById("productsGrid");
    const loading = document.getElementById("loading");

    if (!grid) return;

    if (loading) {
        loading.style.display = "flex";
    }

    grid.innerHTML = "";

    try {
        await loadProductsFromDatabase();

        const searchBox = document.getElementById("productSearch");

        const query = searchBox
            ? searchBox.value.trim().toLowerCase()
            : "";

        let result = [...products];

        result = result.filter(product =>
            product.status === "AVAILABLE"
        );

        if (currentCat !== "All") {
            result = result.filter(product =>
                product.category.toLowerCase() ===
                currentCat.toLowerCase()
            );
        }

        if (query) {
            result = result.filter(product =>
                product.name.toLowerCase().includes(query) ||
                product.category.toLowerCase().includes(query) ||
                product.seller.toLowerCase().includes(query)
            );
        }

        const sort = document.getElementById("sort")?.value;

        if (sort === "low") {
            result.sort((a, b) => a.price - b.price);
        }

        if (sort === "high") {
            result.sort((a, b) => b.price - a.price);
        }

        const title = document.getElementById("title");

        if (title) {
            if (query) {
                title.textContent =
                    `Search results for "${searchBox.value.trim()}"`;
            } else if (currentCat === "All") {
                title.textContent = "All Products";
            } else {
                title.textContent = currentCat + " Products";
            }
        }

        if (result.length === 0) {
            grid.innerHTML = `
                <div class="empty">
                    <div>🔎</div>
                    <h2>No products found</h2>
                    <p>Try another product, seller, or category.</p>
                </div>
            `;
        } else {
            grid.innerHTML = result.map(card).join("");
        }

    } catch (error) {
        console.error("CampusCart Error:", error);

        grid.innerHTML = `
            <div class="empty">
                <div>⚠️</div>
                <h2>Cannot load products</h2>
                <p>
                    Please make sure the CampusCart Java server
                    and MySQL database are running.
                </p>
            </div>
        `;

    } finally {
        if (loading) {
            loading.style.display = "none";
        }
    }
}


// ======================================================
// ADD TO CART
// ======================================================

function addToCart(productId) {
    const product = products.find(
        item => Number(item.id) === Number(productId)
    );

    if (!product || product.status !== "AVAILABLE") {
        alert("This product is not available.");
        return;
    }

    const items = cart();

    const existing = items.find(
        item => Number(item.id) === Number(productId)
    );

    if (existing) {
        existing.qty = Number(existing.qty || existing.quantity || 0) + 1;
    } else {
        items.push({
            id: Number(product.id),
            qty: 1
        });
    }

    saveCart(items);

    alert(product.name + " added to cart!");
}


// ======================================================
// BUY NOW
// ======================================================

function buyNow(productId) {
    const before = cart().length;

    addToCart(productId);

    if (cart().length >= before) {
        window.location.href = "cart.html";
    }
}


// ======================================================
// CART PAGE STYLES
// ======================================================

function addCartStyles() {
    if (document.getElementById("campus-cart-styles")) return;

    const style = document.createElement("style");
    style.id = "campus-cart-styles";

    style.textContent = `
        .cart-layout {
            display: grid;
            grid-template-columns: 1fr 320px;
            gap: 25px;
            margin: 25px 0 60px;
        }

        .cart-panel, .cart-summary {
            background: white;
            border: 1px solid #e8edf5;
            border-radius: 16px;
            padding: 22px;
        }

        .cart-panel h2, .cart-summary h2 {
            margin-bottom: 18px;
        }

        .cart-row {
            display: flex;
            align-items: center;
            gap: 18px;
            padding: 18px 0;
            border-bottom: 1px solid #edf0f5;
        }

        .cart-product-image {
            width: 95px;
            height: 95px;
            object-fit: contain;
            background: #f7f9fc;
            border-radius: 12px;
            padding: 8px;
            flex-shrink: 0;
        }

        .cart-product-placeholder {
            width: 95px;
            height: 95px;
            display: flex;
            align-items: center;
            justify-content: center;
            background: #f7f9fc;
            border-radius: 12px;
            font-size: 38px;
            flex-shrink: 0;
        }

        .cart-product-info {
            flex: 1;
            min-width: 0;
        }

        .cart-product-info h3 {
            font-size: 16px;
            margin-bottom: 7px;
        }

        .cart-product-info p {
            color: #778195;
            font-size: 13px;
            margin: 4px 0;
        }

        .cart-price {
            font-weight: 800;
            color: #172033;
            margin-top: 8px;
        }

        .cart-quantity {
            display: flex;
            align-items: center;
            gap: 12px;
            border: 1px solid #e2e7ef;
            border-radius: 8px;
            padding: 5px;
        }

        .cart-quantity button {
            width: 28px;
            height: 28px;
            border: 0;
            border-radius: 5px;
            cursor: pointer;
            background: #eef3fb;
            font-size: 17px;
        }

        .cart-remove {
            display: block;
            margin-top: 9px;
            border: 0;
            background: none;
            color: #d94848;
            cursor: pointer;
            font-size: 13px;
        }

        .cart-summary-row {
            display: flex;
            justify-content: space-between;
            margin: 15px 0;
            color: #667085;
        }

        .cart-summary-total {
            border-top: 1px solid #e8edf5;
            padding-top: 17px;
            color: #172033;
            font-weight: 800;
            font-size: 19px;
        }

        .cart-checkout-btn {
            width: 100%;
            border: 0;
            border-radius: 9px;
            background: #0b57d0;
            color: white;
            padding: 14px;
            margin-top: 15px;
            font-weight: 700;
            cursor: pointer;
        }

        .cart-checkout-btn:hover {
            background: #0845a8;
        }

        .cart-empty {
            text-align: center;
            padding: 55px 20px;
            background: white;
            border-radius: 15px;
        }

        .cart-empty-icon {
            font-size: 55px;
            margin-bottom: 12px;
        }

        .cart-empty a {
            display: inline-block;
            margin-top: 18px;
            padding: 12px 22px;
            background: #0b57d0;
            color: white;
            border-radius: 8px;
            text-decoration: none;
        }

        @media(max-width: 800px) {
            .cart-layout {
                grid-template-columns: 1fr;
            }

            .cart-row {
                flex-wrap: wrap;
            }
        }

        @media(max-width: 450px) {
            .cart-product-image,
            .cart-product-placeholder {
                width: 75px;
                height: 75px;
            }
        }
    `;

    document.head.appendChild(style);
}


// ======================================================
// RENDER CART PAGE
// ======================================================

async function renderCartPage() {
    const container = document.getElementById("cartPage");

    if (!container) return;

    addCartStyles();

    container.innerHTML = `
        <div class="loading">Loading your cart...</div>
    `;

    try {
        await loadProductsFromDatabase();

        const items = cart();

        const cartProducts = items.map(item => {
            const product = products.find(
                p => Number(p.id) === Number(item.id ?? item.productId)
            );

            if (!product) return null;

            return {
                ...product,
                qty: Math.max(
                    1,
                    Number(item.qty ?? item.quantity ?? 1)
                )
            };
        }).filter(Boolean);

        if (cartProducts.length === 0) {
            container.innerHTML = `
                <div class="cart-empty">
                    <div class="cart-empty-icon">🛒</div>
                    <h2>Your cart is empty</h2>
                    <p>Add some products to your cart before checkout.</p>
                    <a href="products.html">Continue Shopping</a>
                </div>
            `;

            return;
        }

        const subtotal = cartProducts.reduce(
            (sum, item) => sum + item.price * item.qty,
            0
        );

        container.innerHTML = `
            <div class="cart-layout">

                <section class="cart-panel">

                    <h2>Cart Items (${cartProducts.length})</h2>

                    ${cartProducts.map(product => `
                        <div class="cart-row">

                            <img
                                class="cart-product-image"
                                src="${escapeHtml(getProductImage(product))}"
                                alt="${escapeHtml(product.name)}"
                                onerror="this.outerHTML='<div class=&quot;cart-product-placeholder&quot;>${productIcon(product.category)}</div>'"
                            >

                            <div class="cart-product-info">

                                <h3>${escapeHtml(product.name)}</h3>

                                <p>
                                    ${escapeHtml(product.category)}
                                    • ${escapeHtml(product.condition)}
                                </p>

                                <p>
                                    Sold by: ${escapeHtml(product.seller)}
                                </p>

                                <div class="cart-price">
                                    ${money(product.price)}
                                </div>

                                <button
                                    class="cart-remove"
                                    onclick="removeCartItem(${product.id})"
                                >
                                    Remove
                                </button>

                            </div>

                            <div class="cart-quantity">

                                <button
                                    onclick="changeCartQuantity(${product.id}, -1)"
                                >−</button>

                                <span>${product.qty}</span>

                                <button
                                    onclick="changeCartQuantity(${product.id}, 1)"
                                >+</button>

                            </div>

                        </div>
                    `).join("")}

                </section>

                <aside class="cart-summary">

                    <h2>Order Summary</h2>

                    <div class="cart-summary-row">
                        <span>Subtotal</span>
                        <b>${money(subtotal)}</b>
                    </div>

                    <div class="cart-summary-row">
                        <span>Campus Delivery</span>
                        <b>Free</b>
                    </div>

                    <div class="cart-summary-row">
                        <span>Platform Fee</span>
                        <b>₹0</b>
                    </div>

                    <div class="cart-summary-row cart-summary-total">
                        <span>Total</span>
                        <span>${money(subtotal)}</span>
                    </div>

                    <button
                        class="cart-checkout-btn"
                        onclick="checkout()"
                    >
                        Proceed to Checkout
                    </button>

                    <p style="text-align:center;margin-top:15px;">
                        <a href="products.html">← Continue Shopping</a>
                    </p>

                </aside>

            </div>
        `;

    } catch (error) {
        console.error("Cart Error:", error);

        container.innerHTML = `
            <div class="cart-empty">
                <h2>Unable to load your cart</h2>
                <p>Please make sure the Java server and database are running.</p>
                <button onclick="renderCartPage()">Try Again</button>
            </div>
        `;
    }
}


// ======================================================
// CHANGE CART QUANTITY
// ======================================================

function changeCartQuantity(productId, change) {
    const items = cart();

    const item = items.find(
        p => Number(p.id ?? p.productId) === Number(productId)
    );

    if (!item) return;

    const currentQty = Number(item.qty ?? item.quantity ?? 1);
    const newQty = currentQty + change;

    if (newQty <= 0) {
        removeCartItem(productId);
        return;
    }

    item.qty = newQty;
    delete item.quantity;

    saveCart(items);
    renderCartPage();
}


// ======================================================
// REMOVE CART ITEM
// ======================================================

function removeCartItem(productId) {
    const items = cart().filter(
        item => Number(item.id ?? item.productId) !== Number(productId)
    );

    saveCart(items);
    renderCartPage();
}


// Backward-compatible function names
function changeQuantity(productId, change) {
    changeCartQuantity(productId, change);
}

function removeItem(productId) {
    removeCartItem(productId);
}


// ======================================================
// CHECKOUT
// ======================================================

function checkout() {
    const items = cart();

    if (items.length === 0) {
        alert("Your cart is empty.");
        return;
    }

    const user = JSON.parse(
        localStorage.getItem("campusCartUser") || "null"
    );

    if (!user || !user.userId) {
        alert("Please login to continue with checkout.");
        window.location.href = "login.html";
        return;
    }

    window.location.href = "checkout.html";
}


// ======================================================
// PLACE COD ORDER
// ======================================================

async function placeOrder(deliveryAddress) {
    const items = cart();

    const user = JSON.parse(
        localStorage.getItem("campusCartUser") || "null"
    );

    if (!user || !user.userId) {
        alert("Please login before placing your order.");
        window.location.href = "login.html";
        return;
    }

    if (!items.length) {
        alert("Your cart is empty.");
        window.location.href = "cart.html";
        return;
    }

    if (!deliveryAddress) {
        alert("Please select your delivery address.");
        return;
    }

    const orderData = {
        userId: Number(user.userId),
        deliveryAddress: deliveryAddress,
        paymentMethod: "COD",
        items: items.map(item => ({
            productId: Number(item.id ?? item.productId),
            quantity: Number(item.qty ?? item.quantity ?? 1)
        }))
    };

    try {
        const response = await fetch(ORDER_API, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(orderData)
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "Order could not be placed.");
        }

        localStorage.removeItem("campusCart");
        updateCartCount();

        alert(
            "🎉 Order placed successfully!\n\n" +
            "Payment: Cash on Delivery\n" +
            "Estimated delivery: 2–3 days"
        );

        window.location.href = "index.html";

    } catch (error) {
        console.error("Order Error:", error);
        alert(error.message || "Unable to place your order. Please try again.");
    }
}


// ======================================================
// PRODUCT DETAILS PAGE STYLES
// ======================================================

function addDetailStyles() {
    if (document.getElementById("campus-detail-styles")) {
        return;
    }

    const style = document.createElement("style");

    style.id = "campus-detail-styles";

    style.textContent = `
        .detail-layout {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 35px;
            margin: 30px 0;
        }

        .detail-image-box {
            min-height: 350px;
            background: #f7f7f7;
            border-radius: 14px;
            display: flex;
            align-items: center;
            justify-content: center;
            overflow: hidden;
        }

        .detail-image {
            width: 100%;
            height: 400px;
            object-fit: contain;
        }

        .detail-info {
            padding: 15px 5px;
        }

        .detail-info h1 {
            font-size: 30px;
            margin: 12px 0;
        }

        .detail-price {
            font-size: 28px;
            font-weight: bold;
            margin: 18px 0;
        }

        .detail-description {
            line-height: 1.7;
            margin: 20px 0;
        }

        .detail-meta {
            line-height: 2;
        }

        .detail-buttons {
            display: flex;
            gap: 12px;
            margin-top: 25px;
            flex-wrap: wrap;
        }

        .detail-buttons button {
            padding: 13px 22px;
            border: none;
            border-radius: 8px;
            cursor: pointer;
            font-weight: bold;
        }

        .detail-cart {
            background: #222;
            color: white;
        }

        .detail-buy {
            background: #f5a623;
            color: #222;
        }

        .reviews-section {
            margin: 40px 0;
            padding: 22px;
            background: #fafafa;
            border-radius: 12px;
        }

        .reviews-section h2 {
            margin-bottom: 15px;
        }

        .review-card {
            background: white;
            border: 1px solid #e8edf5;
            border-radius: 10px;
            padding: 15px;
            margin: 12px 0;
        }

        .review-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            gap: 12px;
            margin-bottom: 8px;
        }

        .review-stars {
            color: #f5a623;
            letter-spacing: 2px;
            white-space: nowrap;
        }

        .review-card p {
            color: #596579;
            line-height: 1.6;
            margin: 5px 0;
        }

        .product-placeholder {
            width: 100%;
            min-height: 200px;
            display: flex;
            justify-content: center;
            align-items: center;
            font-size: 65px;
            background: #f4f4f4;
        }

        @media(max-width: 700px) {
            .detail-layout {
                grid-template-columns: 1fr;
            }

            .detail-image {
                height: 280px;
            }

            .detail-info h1 {
                font-size: 23px;
            }

            .review-header {
                align-items: flex-start;
                flex-direction: column;
            }
        }
    `;

    document.head.appendChild(style);
}


// ======================================================
// LOAD PRODUCT REVIEWS
// ======================================================

async function loadProductReviews(productId) {
    const container = document.getElementById("productReviews");

    if (!container) return;

    try {
        const response = await fetch(
            `${API_URL}/${productId}/reviews`
        );

        if (!response.ok) {
            throw new Error("Unable to load reviews");
        }

        const reviews = await response.json();

        if (!Array.isArray(reviews) || reviews.length === 0) {
            container.innerHTML = `
                <p>No reviews available for this product yet.</p>
            `;
            return;
        }

        container.innerHTML = reviews.map(review => {
            const rating = Math.max(
                0,
                Math.min(5, Number(review.rating) || 0)
            );

            return `
                <div class="review-card">

                    <div class="review-header">

                        <b>
                            ${escapeHtml(review.userName || "Student")}
                        </b>

                        <span class="review-stars">
                            ${"★".repeat(rating)}${"☆".repeat(5 - rating)}
                        </span>

                    </div>

                    <p>${escapeHtml(review.comment || "")}</p>

                </div>
            `;
        }).join("");

    } catch (error) {
        console.error("Review Error:", error);

        container.innerHTML = `
            <p>Unable to load reviews right now.</p>
        `;
    }
}


// ======================================================
// RENDER PRODUCT DETAILS
// ======================================================

async function renderDetail() {
    const detail = document.getElementById("detail");

    if (!detail) return;

    addDetailStyles();

    detail.innerHTML = `
        <div class="loading">
            Loading product details...
        </div>
    `;

    try {
        await loadProductsFromDatabase();

        const params = new URLSearchParams(window.location.search);
        const productId = Number(params.get("id"));

        const product = products.find(
            item => Number(item.id) === productId
        );

        if (!product) {
            detail.innerHTML = `
                <div class="empty">
                    <h2>Product not found</h2>
                    <a href="products.html">Back to Products</a>
                </div>
            `;
            return;
        }

        const image = getProductImage(product);
        const available = product.status === "AVAILABLE";

        detail.innerHTML = `
            <div class="detail-layout">

                <div class="detail-image-box">

                    <img
                        src="${escapeHtml(image)}"
                        alt="${escapeHtml(product.name)}"
                        class="detail-image"
                        data-category="${escapeHtml(product.category)}"
                        onerror="handleProductImageError(this)"
                    >

                </div>

                <div class="detail-info">

                    <span class="product-category">
                        ${escapeHtml(product.category)}
                    </span>

                    <h1>${escapeHtml(product.name)}</h1>

                    <div class="detail-price">
                        ${money(product.price)}
                    </div>

                    <div class="detail-meta">

                        <p><b>Category:</b> ${escapeHtml(product.category)}</p>
                        <p><b>Condition:</b> ${escapeHtml(product.condition)}</p>
                        <p><b>Seller:</b> ${escapeHtml(product.seller)}</p>
                        <p><b>Status:</b> ${available ? "Available" : "Sold"}</p>

                    </div>

                    <div class="detail-description">

                        <h3>Product Description</h3>

                        <p>
                            ${escapeHtml(
                                product.description ||
                                "No description provided by the seller."
                            )}
                        </p>

                    </div>

                    <div class="detail-buttons">

                        ${
                            available
                            ? `
                                <button
                                    class="detail-cart"
                                    onclick="addToCart(${product.id})"
                                >
                                    🛒 Add to Cart
                                </button>

                                <button
                                    class="detail-buy"
                                    onclick="buyNow(${product.id})"
                                >
                                    Buy Now
                                </button>
                            `
                            : `<button disabled>Product Sold</button>`
                        }

                    </div>

                </div>

            </div>

            <section class="reviews-section">

                <h2>Customer Reviews</h2>

                <div id="productReviews">
                    Loading reviews...
                </div>

            </section>
        `;

        await loadProductReviews(product.id);

    } catch (error) {
        console.error("Product Details Error:", error);

        detail.innerHTML = `
            <div class="empty">
                <h2>Unable to load product details</h2>
                <p>Please check whether the Java server is running.</p>
            </div>
        `;
    }
}


// ======================================================
// INITIALIZE PRODUCTS PAGE
// ======================================================

async function initProductsPage() {
    const params = new URLSearchParams(window.location.search);

    const category = params.get("cat");
    const query = params.get("q");

    if (category) {
        currentCat = category;
    }

    const searchBox = document.getElementById("productSearch");

    if (searchBox && query) {
        searchBox.value = query;
    }

    updateActiveCategory();

    await renderProducts();
}


// ======================================================
// UPDATE ACTIVE CATEGORY
// ======================================================

function updateActiveCategory() {
    document.querySelectorAll(".filter").forEach(button => {
        const category = button.textContent.trim();

        if (category.toLowerCase() === currentCat.toLowerCase()) {
            button.classList.add("active");
        } else {
            button.classList.remove("active");
        }
    });
}


// ======================================================
// INITIAL CART COUNT
// ======================================================

updateCartCount();