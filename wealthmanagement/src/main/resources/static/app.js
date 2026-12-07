const currency = new Intl.NumberFormat("en-US", {
  style: "currency",
  currency: "USD",
  maximumFractionDigits: 0,
});
const shortDate = new Intl.DateTimeFormat("en-US", { month: "short", day: "numeric", year: "numeric" });
const rows = document.querySelector("#client-rows");
const dialog = document.querySelector("#client-dialog");
const form = document.querySelector("#client-form");
const formError = document.querySelector("#form-error");
let clients = [];
let statusFilter = "ALL";

function csrfHeaders() {
  const cookie = document.cookie.split("; ").find((item) => item.startsWith("XSRF-TOKEN="));
  if (!cookie) throw new Error("Security token is missing. Reload the page and try again.");
  return { "X-XSRF-TOKEN": decodeURIComponent(cookie.slice("XSRF-TOKEN=".length)) };
}

function redirectToLoginIfUnauthorized(response) {
  if (response.status !== 401) return false;
  window.location.assign("/login");
  return true;
}

document.querySelector("#today-label").textContent = new Intl.DateTimeFormat("en-US", {
  weekday: "short",
  month: "short",
  day: "numeric",
}).format(new Date());

function initials(name) {
  return name.split(/\s+/).slice(0, 2).map((part) => part[0]).join("").toUpperCase();
}

function pretty(value) {
  return value.charAt(0) + value.slice(1).toLowerCase();
}

function reviewDate(value) {
  if (!value) return "Not scheduled";
  return shortDate.format(new Date(`${value}T12:00:00`));
}

function renderClients() {
  const query = document.querySelector("#client-search").value.trim().toLowerCase();
  const filtered = clients.filter((client) => {
    const matchesText = `${client.name} ${client.email}`.toLowerCase().includes(query);
    return matchesText && (statusFilter === "ALL" || client.status === statusFilter);
  });
  rows.replaceChildren(...filtered.map((client) => {
    const row = document.createElement("tr");
    const riskClass = `risk-${client.riskProfile.toLowerCase()}`;
    const returnClass = Number(client.ytdReturn) < 0 ? "return-negative" : "return-positive";
    row.innerHTML = `
      <td><div class="client-cell"><span class="client-avatar">${initials(client.name)}</span><div><div class="client-name"></div><div class="client-email"></div></div></div></td>
      <td><span class="risk-pill ${riskClass}">${pretty(client.riskProfile)}</span></td>
      <td class="assets-cell">${currency.format(client.totalAssets)}</td>
      <td class="${returnClass}">${Number(client.ytdReturn).toFixed(2)}%</td>
      <td class="review-date">${reviewDate(client.nextReview)}</td>
      <td><button class="row-menu" type="button" aria-label="Remove client" title="Remove client">×</button></td>`;
    row.querySelector(".client-name").textContent = client.name;
    row.querySelector(".client-email").textContent = client.email;
    const removeButton = row.querySelector(".row-menu");
    removeButton.dataset.delete = client.id;
    removeButton.setAttribute("aria-label", `Remove ${client.name}`);
    removeButton.title = `Remove ${client.name}`;
    return row;
  }));
  document.querySelector("#empty-state").hidden = clients.length > 0;
  document.querySelector("#table-count").textContent = `Showing ${filtered.length} of ${clients.length} client${clients.length === 1 ? "" : "s"}`;
  document.querySelector("#clients-heading-count").textContent = clients.length;
  document.querySelector("#nav-client-count").textContent = clients.length;
}

function renderSummary(summary) {
  document.querySelector("#total-assets").textContent = currency.format(summary.totalAssets);
  document.querySelector("#total-clients").textContent = summary.totalClients;
  document.querySelector("#weighted-return").textContent = `${Number(summary.weightedYtdReturn).toFixed(2)}%`;
  document.querySelector("#reviews-due").textContent = summary.reviewsDue;
  document.querySelector("#allocation-client-count").textContent = summary.totalClients;
  const profiles = clients.reduce((counts, client) => {
    counts[client.riskProfile] = (counts[client.riskProfile] || 0) + 1;
    return counts;
  }, {});
  document.querySelector("#growth-count").textContent = profiles.GROWTH || 0;
  document.querySelector("#moderate-count").textContent = profiles.MODERATE || 0;
  document.querySelector("#conservative-count").textContent = profiles.CONSERVATIVE || 0;
  const total = clients.length || 1;
  const growth = (profiles.GROWTH || 0) / total * 100;
  const moderate = (profiles.MODERATE || 0) / total * 100;
  document.querySelector(".donut").style.background = `conic-gradient(#668b6c 0 ${growth}%, #c4c58e ${growth}% ${growth + moderate}%, #dce4d9 ${growth + moderate}% 100%)`;
}

async function loadWorkspace() {
  document.querySelector("#error-state").hidden = true;
  try {
    const response = await fetch("/api/dashboard");
    if (redirectToLoginIfUnauthorized(response)) return;
    if (!response.ok) throw new Error(`Request failed (${response.status})`);
    const summary = await response.json();
    clients = summary.clients;
    renderSummary(summary);
    renderClients();
  } catch (error) {
    document.querySelector("#error-message").textContent = `${error.message}. Check that MongoDB is running and try again.`;
    document.querySelector("#error-state").hidden = false;
    document.querySelector("#empty-state").hidden = true;
  }
}

function openDialog() {
  form.reset();
  formError.hidden = true;
  document.querySelector("#dialog-title").textContent = "Add a client";
  document.querySelector("#save-client-button").textContent = "Save client";
  dialog.showModal();
}

for (const id of ["add-client-button", "empty-add-button", "focus-add-button"]) {
  document.querySelector(`#${id}`).addEventListener("click", openDialog);
}
document.querySelector("#close-dialog").addEventListener("click", () => dialog.close());
document.querySelector("#cancel-dialog").addEventListener("click", () => dialog.close());
document.querySelector("#retry-button").addEventListener("click", loadWorkspace);
document.querySelector("#logout-button").addEventListener("click", async () => {
  try {
    const response = await fetch("/logout", { method: "POST", headers: csrfHeaders() });
    if (!response.ok) throw new Error(`Could not sign out (${response.status})`);
    window.location.assign("/login");
  } catch (error) {
    window.alert(error.message);
  }
});
document.querySelector("#client-search").addEventListener("input", renderClients);
document.querySelector("#view-all-button").addEventListener("click", () => {
  statusFilter = "ALL";
  document.querySelector("#status-filter-button").innerHTML = 'All clients <span>⌄</span>';
  renderClients();
});
document.querySelector("#status-filter-button").addEventListener("click", () => {
  const statuses = ["ALL", "ACTIVE", "ONBOARDING", "REVIEW"];
  statusFilter = statuses[(statuses.indexOf(statusFilter) + 1) % statuses.length];
  const labels = { ALL: "All clients", ACTIVE: "Active", ONBOARDING: "Onboarding", REVIEW: "In review" };
  document.querySelector("#status-filter-button").innerHTML = `${labels[statusFilter]} <span>⌄</span>`;
  renderClients();
});

rows.addEventListener("click", async (event) => {
  const button = event.target.closest("[data-delete]");
  if (!button) return;
  const client = clients.find((item) => item.id === button.dataset.delete);
  if (!client || !window.confirm(`Remove ${client.name} from this workspace?`)) return;
  try {
    const response = await fetch(`/api/clients/${encodeURIComponent(client.id)}`, {
      method: "DELETE",
      headers: csrfHeaders(),
    });
    if (redirectToLoginIfUnauthorized(response)) return;
    if (!response.ok) throw new Error(`Could not remove client (${response.status})`);
    await loadWorkspace();
  } catch (error) {
    window.alert(error.message);
  }
});

form.addEventListener("submit", async (event) => {
  event.preventDefault();
  formError.hidden = true;
  const data = Object.fromEntries(new FormData(form));
  data.totalAssets = Number(data.totalAssets);
  data.ytdReturn = Number(data.ytdReturn);
  data.nextReview = data.nextReview || null;
  try {
    const response = await fetch("/api/clients", {
      method: "POST",
      headers: { "Content-Type": "application/json", ...csrfHeaders() },
      body: JSON.stringify(data),
    });
    if (redirectToLoginIfUnauthorized(response)) return;
    if (!response.ok) {
      const body = await response.json();
      throw new Error(body.error || `Could not save client (${response.status})`);
    }
    dialog.close();
    await loadWorkspace();
  } catch (error) {
    formError.textContent = error.message;
    formError.hidden = false;
  }
});

loadWorkspace();
