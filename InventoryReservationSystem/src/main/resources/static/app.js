const state = { products: [], reservations: [], dashboard: null, view: "dashboard" };
const currency = new Intl.NumberFormat("en-US", { style: "currency", currency: "USD", maximumFractionDigits: 2 });
const quantity = new Intl.NumberFormat("en-US");
const iconByCategory = { Lighting: "☼", Furniture: "▤", Stationery: "✎", Home: "⌂", Electronics: "⌁" };
const $ = (selector, root = document) => root.querySelector(selector);
const escapeHtml = (value) => String(value ?? "").replace(/[&<>"']/g, (char) => ({
  "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
})[char]);

async function api(path, options = {}) {
  const response = await fetch(path, {
    ...options,
    headers: { "Content-Type": "application/json", ...(options.headers || {}) }
  });
  if (!response.ok) {
    const body = await response.json().catch(() => ({}));
    throw new Error(body.message || `Request failed (${response.status})`);
  }
  return response.status === 204 ? null : response.json();
}

function showToast(message, isError = false) {
  const toast = document.createElement("div");
  toast.className = `toast${isError ? " error" : ""}`;
  toast.textContent = message;
  $("#toast-region").append(toast);
  window.setTimeout(() => toast.remove(), 3600);
}

function badge(status) {
  const labels = { LOW: "Low stock", IN_STOCK: "In stock", RESERVED: "Fully reserved",
    ACTIVE: "Active", FULFILLED: "Fulfilled", RELEASED: "Released" };
  return `<span class="badge badge-${String(status).toLowerCase().replace("_", "-")}">${labels[status] || escapeHtml(status)}</span>`;
}

function productIdentity(product) {
  const icon = iconByCategory[product.category] || "◈";
  return `<div class="product-cell"><span class="product-thumb">${icon}</span><span><span class="product-name">${escapeHtml(product.name)}</span><span class="product-category">${escapeHtml(product.category)}</span></span></div>`;
}

function shortDate(value) {
  return new Intl.DateTimeFormat("en-US", { month: "short", day: "numeric", hour: "numeric", minute: "2-digit" })
    .format(new Date(value));
}

function renderDashboard() {
  const data = state.dashboard;
  if (!data) return;
  $("#stat-products").textContent = quantity.format(data.productCount);
  $("#stat-units").textContent = quantity.format(data.totalUnits);
  $("#stat-reserved").textContent = quantity.format(data.reservedUnits);
  $("#stat-reservations").textContent = `${quantity.format(data.activeReservations)} active reservations`;
  $("#stat-low-stock").textContent = quantity.format(data.lowStockCount);
  $("#nav-product-count").textContent = quantity.format(data.productCount);
  $("#attention-count").textContent = quantity.format(data.lowStockCount);

  const topProducts = [...state.products].sort((a, b) => {
    const priority = { LOW: 0, RESERVED: 1, IN_STOCK: 2 };
    return priority[a.stockStatus] - priority[b.stockStatus] || a.available - b.available;
  }).slice(0, 5);
  $("#overview-products").innerHTML = topProducts.length ? topProducts.map((product) => {
    const fill = Math.max(5, Math.min(100, Math.round(product.onHand / Math.max(product.reorderLevel * 2, 1) * 100)));
    return `<tr><td>${productIdentity(product)}</td><td class="sku-cell">${escapeHtml(product.sku)}</td><td><span class="stock-count">${quantity.format(product.available)}</span><span class="stock-bar"><span class="${product.stockStatus === "LOW" ? "low" : ""}" style="width:${fill}%"></span></span></td><td>${badge(product.stockStatus)}</td></tr>`;
  }).join("") : `<tr><td colspan="4" class="empty-state">Your product catalog is ready for its first item.</td></tr>`;

  $("#attention-list").innerHTML = data.lowStockProducts.length ? data.lowStockProducts.map((product) =>
    `<div class="attention-item"><span class="attention-icon">${iconByCategory[product.category] || "◈"}</span><span class="attention-copy"><strong>${escapeHtml(product.name)}</strong><small>${escapeHtml(product.sku)} · reorder at ${product.reorderLevel}</small></span><span class="attention-qty">${product.onHand}</span></div>`
  ).join("") : `<div class="empty-state">All clear — every item is above its reorder point.</div>`;

  $("#recent-reservations").innerHTML = data.recentReservations.length ? data.recentReservations.map((reservation) =>
    `<div class="activity-item"><span class="activity-avatar">${iconByCategory[state.products.find((p) => p.id === reservation.productId)?.category] || "▣"}</span><span class="activity-content"><span class="activity-title"><strong>${escapeHtml(reservation.reference)}</strong> reserved ${escapeHtml(reservation.productName)}</span><span class="activity-meta">${shortDate(reservation.createdAt)} · ${reservation.status === "ACTIVE" ? "Awaiting fulfillment" : reservation.status.toLowerCase()}</span></span><span class="activity-qty">−${reservation.quantity}</span></div>`
  ).join("") : `<div class="empty-state">No reservations yet. Create one when you’re ready.</div>`;
}

function renderInventory() {
  const term = $("#inventory-search").value.trim().toLowerCase();
  const filter = $("#stock-filter").value;
  const filtered = state.products.filter((product) => {
    const searchText = `${product.name} ${product.sku} ${product.category} ${product.location}`.toLowerCase();
    return searchText.includes(term) && (filter === "all" || product.stockStatus === filter);
  });
  $("#inventory-count").textContent = `${filtered.length} ${filtered.length === 1 ? "item" : "items"}`;
  $("#inventory-products").innerHTML = filtered.map((product) => `
    <tr>
      <td>${productIdentity(product)}</td><td class="sku-cell">${escapeHtml(product.sku)}</td>
      <td>${escapeHtml(product.category)}</td><td>${escapeHtml(product.location)}</td>
      <td><span class="stock-count">${quantity.format(product.onHand)}</span></td>
      <td>${quantity.format(product.reserved)}</td><td><span class="stock-count">${quantity.format(product.available)}</span></td>
      <td>${currency.format(product.unitPrice)}</td>
      <td>${badge(product.stockStatus)}</td><td><button class="row-action" data-action="adjust-stock" data-product-id="${product.id}">Adjust</button></td>
    </tr>`).join("");
  $("#inventory-empty").classList.toggle("hidden", filtered.length > 0);
}

function renderReservations() {
  const term = $("#reservation-search").value.trim().toLowerCase();
  const filter = $("#reservation-filter").value;
  const filtered = state.reservations.filter((reservation) => {
    const searchText = `${reservation.reference} ${reservation.productName} ${reservation.sku}`.toLowerCase();
    return searchText.includes(term) && (filter === "all" || reservation.status === filter);
  });
  $("#reservation-count").textContent = `${filtered.length} ${filtered.length === 1 ? "reservation" : "reservations"}`;
  $("#reservation-rows").innerHTML = filtered.map((reservation) => `
    <tr>
      <td><span class="stock-count">${escapeHtml(reservation.reference)}</span></td>
      <td>${escapeHtml(reservation.productName)}</td><td class="sku-cell">${escapeHtml(reservation.sku)}</td>
      <td>${quantity.format(reservation.quantity)} units</td><td>${shortDate(reservation.createdAt)}</td>
      <td>${badge(reservation.status)}</td>
      <td>${reservation.status === "ACTIVE" ? `<button class="row-action" data-action="reservation-menu" data-reservation-id="${reservation.id}">Manage</button>` : ""}</td>
    </tr>`).join("");
  $("#reservation-empty").classList.toggle("hidden", filtered.length > 0);
}

async function refreshData() {
  const [dashboard, products, reservations] = await Promise.all([
    api("/api/dashboard"), api("/api/products"), api("/api/reservations")
  ]);
  state.dashboard = dashboard;
  state.products = products;
  state.reservations = reservations;
  renderDashboard();
  renderInventory();
  renderReservations();
}

function navigate(view) {
  state.view = view;
  document.querySelectorAll(".page-view").forEach((page) => page.classList.toggle("active", page.id === `${view}-view`));
  document.querySelectorAll(".nav-item").forEach((item) => item.classList.toggle("active", item.dataset.view === view));
  $("#breadcrumb-current").textContent = view === "dashboard" ? "Overview" : view[0].toUpperCase() + view.slice(1);
}

function inputField(name, label, type, attributes = "", hint = "") {
  return `<div class="field"><label for="field-${name}">${label}</label><input id="field-${name}" name="${name}" type="${type}" ${attributes} required>${hint ? `<span class="field-hint">${hint}</span>` : ""}</div>`;
}

function selectField(name, label, options, hint = "") {
  return `<div class="field"><label for="field-${name}">${label}</label><select id="field-${name}" name="${name}" required>${options}</select>${hint ? `<span class="field-hint">${hint}</span>` : ""}</div>`;
}

function openDialog(kind, productId) {
  const dialog = $("#app-dialog");
  const fields = $("#dialog-fields");
  const error = $("#dialog-error");
  error.classList.add("hidden");
  error.textContent = "";
  $("#dialog-description").textContent = "";

  if (kind === "new-reservation") {
    const available = state.products.filter((product) => product.available > 0);
    $("#dialog-title").textContent = "New reservation";
    $("#dialog-description").textContent = "Reserve available stock for an order or customer.";
    $("#dialog-submit").textContent = "Create reservation";
    fields.innerHTML = `${selectField("productId", "Product", `<option value="">Choose a product</option>${available.map((product) => `<option value="${product.id}">${escapeHtml(product.name)} · ${product.available} available</option>`).join("")}`)}${inputField("reference", "Order or reference", "text", 'placeholder="e.g. ORD-7825" maxlength="120"')}${inputField("quantity", "Quantity to reserve", "number", 'min="1" step="1" placeholder="1"')}`;
    if (!available.length) {
      error.textContent = "There are no available units to reserve right now.";
      error.classList.remove("hidden");
      $("#dialog-submit").disabled = true;
    } else {
      $("#dialog-submit").disabled = false;
    }
    fields.dataset.kind = kind;
  } else if (kind === "new-product") {
    $("#dialog-title").textContent = "Add a product";
    $("#dialog-description").textContent = "Add an item to your catalog and set its starting stock.";
    $("#dialog-submit").textContent = "Add product";
    fields.innerHTML = `${inputField("sku", "SKU", "text", 'placeholder="e.g. LMP-2048" maxlength="40"')}${inputField("name", "Product name", "text", 'placeholder="e.g. Arc desk lamp" maxlength="120"')}${selectField("category", "Category", '<option value="">Choose a category</option><option>Lighting</option><option>Furniture</option><option>Stationery</option><option>Home</option><option>Electronics</option><option>Other</option>')}${inputField("location", "Storage location", "text", 'placeholder="e.g. Aisle 01 · Bin 04" maxlength="60"')}${inputField("onHand", "Starting stock", "number", 'min="0" step="1" value="0"')}${inputField("reorderLevel", "Reorder point", "number", 'min="0" step="1" value="10"')}${inputField("unitPrice", "Unit price (USD)", "number", 'min="0" step="0.01" value="0.00"')}`;
    $("#dialog-submit").disabled = false;
    fields.dataset.kind = kind;
  } else if (kind === "adjust-stock") {
    $("#dialog-title").textContent = "Adjust stock";
    $("#dialog-description").textContent = "Choose an item and enter the stock change.";
    $("#dialog-submit").textContent = "Save adjustment";
    fields.innerHTML = `${selectField("productId", "Product", `<option value="">Choose a product</option>${state.products.map((product) => `<option value="${product.id}" ${product.id === Number(productId) ? "selected" : ""}>${escapeHtml(product.name)} · ${product.onHand} on hand</option>`).join("")}`)}${inputField("amount", "Quantity change", "number", 'step="1" placeholder="e.g. 12 or -4"', "Use a positive number to receive stock or a negative number to remove it.")}`;
    $("#dialog-submit").disabled = false;
    fields.dataset.kind = "adjust-stock";
  }
  if (kind === "manage-reservation") {
    const reservation = state.reservations.find((item) => item.id === Number(productId));
    if (!reservation) return;
    $("#dialog-title").textContent = "Update reservation";
    $("#dialog-description").textContent = `${reservation.reference} · ${reservation.quantity} × ${reservation.productName}`;
    $("#dialog-submit").textContent = "Save update";
    fields.innerHTML = `${selectField("status", "Choose an action", '<option value="">Select an action</option><option value="FULFILLED">Fulfill — ship and deduct stock</option><option value="RELEASED">Release — return units to available stock</option>')}<input type="hidden" name="reservationId" value="${reservation.id}">`;
    $("#dialog-submit").disabled = false;
    fields.dataset.kind = kind;
  }
  dialog.showModal();
  const firstInput = $("#dialog-fields input:not([type=hidden]), #dialog-fields select");
  if (firstInput) firstInput.focus();
}

async function submitDialog(event) {
  event.preventDefault();
  const form = event.currentTarget;
  if (!form.reportValidity()) return;
  const fields = $("#dialog-fields");
  const kind = fields.dataset.kind;
  const values = Object.fromEntries(new FormData(form).entries());
  const button = $("#dialog-submit");
  const error = $("#dialog-error");
  button.disabled = true;
  error.classList.add("hidden");
  try {
    if (kind === "new-reservation") {
      await api("/api/reservations", { method: "POST", body: JSON.stringify({
        productId: Number(values.productId), reference: values.reference.trim(), quantity: Number(values.quantity)
      }) });
      showToast(`Reservation ${values.reference.trim()} created.`);
    } else if (kind === "new-product") {
      await api("/api/products", { method: "POST", body: JSON.stringify({
        sku: values.sku.trim(), name: values.name.trim(), category: values.category,
        location: values.location.trim(), onHand: Number(values.onHand),
        reorderLevel: Number(values.reorderLevel), unitPrice: Number(values.unitPrice)
      }) });
      showToast(`${values.name.trim()} added to inventory.`);
    } else if (kind === "manage-reservation") {
      await api(`/api/reservations/${values.reservationId}`, {
        method: "PATCH", body: JSON.stringify({ status: values.status })
      });
      showToast(values.status === "FULFILLED"
        ? "Reservation fulfilled and stock deducted."
        : "Reservation released back to available stock.");
    } else {
      await api(`/api/products/${values.productId}/stock-adjustments`, {
        method: "POST", body: JSON.stringify({ amount: Number(values.amount) })
      });
      showToast("Stock adjustment saved.");
    }
    $("#app-dialog").close();
    await refreshData();
  } catch (requestError) {
    error.textContent = requestError.message;
    error.classList.remove("hidden");
    button.disabled = false;
  }
}

document.addEventListener("click", async (event) => {
  const nav = event.target.closest("[data-view]");
  if (nav) { navigate(nav.dataset.view); return; }
  const link = event.target.closest("[data-navigate]");
  if (link) { navigate(link.dataset.navigate); return; }
  const action = event.target.closest("[data-action]");
  if (!action) return;
  if (action.dataset.action === "reservation-menu") {
    openDialog("manage-reservation", action.dataset.reservationId);
  } else {
    const productId = action.dataset.productId || state.products[0]?.id;
    if (action.dataset.action === "adjust-stock" && !productId) {
      showToast("Add a product before adjusting stock.", true);
      return;
    }
    openDialog(action.dataset.action, productId);
  }
});

$("#inventory-search").addEventListener("input", renderInventory);
$("#stock-filter").addEventListener("change", renderInventory);
$("#reservation-search").addEventListener("input", renderReservations);
$("#reservation-filter").addEventListener("change", renderReservations);
$("#dialog-form").addEventListener("submit", submitDialog);
$("#dialog-close").addEventListener("click", () => $("#app-dialog").close());
$("#dialog-cancel").addEventListener("click", () => $("#app-dialog").close());
$("#help-button").addEventListener("click", () => showToast("Tip: create a reservation to set stock aside without reducing your on-hand count."));
$("#today-label").textContent = new Intl.DateTimeFormat("en-US", { weekday: "short", month: "short", day: "numeric" }).format(new Date());

refreshData().catch((error) => {
  showToast(`Could not load inventory: ${error.message}`, true);
});
