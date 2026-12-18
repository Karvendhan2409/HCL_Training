const API = "/api";
const GET_CACHE_TTL_MS = 30_000;
const apiResponseCache = new Map();
const state = {
    token: localStorage.getItem("hopehub-token"),
    user: JSON.parse(localStorage.getItem("hopehub-user") || "null"),
    view: "dashboard",
    data: {},
    filters: {},
};

const navItems = {
    ADMIN: [
        ["dashboard", "▦", "Overview"],
        ["campaigns", "◎", "Campaigns"],
        ["donations", "◇", "Donations"],
        ["volunteers", "♙", "Volunteers"],
        ["events", "□", "Events"],
        ["users", "♟", "Users"],
        ["reports", "↧", "Reports"],
        ["notifications", "●", "Notifications"],
        ["profile", "◉", "My profile"],
    ],
    NGO_COORDINATOR: [
        ["dashboard", "▦", "Overview"],
        ["campaigns", "◎", "Campaigns"],
        ["volunteers", "♙", "Volunteers"],
        ["events", "□", "Events"],
        ["reports", "↧", "Reports"],
        ["notifications", "●", "Notifications"],
        ["profile", "◉", "My profile"],
    ],
    DONOR: [
        ["donations", "◇", "My donations"],
        ["campaigns", "◎", "Campaigns"],
        ["notifications", "●", "Notifications"],
        ["profile", "◉", "My profile"],
    ],
    VOLUNTEER: [
        ["volunteer-profile", "♙", "My profile"],
        ["events", "□", "Events"],
        ["notifications", "●", "Notifications"],
        ["profile", "◉", "My profile"],
    ],
};

const viewTitles = {
    dashboard: ["Workspace", "Operations overview"],
    campaigns: ["Community programs", "Campaigns"],
    donations: ["Giving activity", "Donations"],
    volunteers: ["People & capacity", "Volunteer applications"],
    "volunteer-profile": ["Volunteer workspace", "My volunteer profile"],
    events: ["Community calendar", "Events"],
    users: ["Access administration", "User management"],
    reports: ["Data & exports", "Reports"],
    notifications: ["Updates & reminders", "Notifications"],
    profile: ["Account settings", "My profile"],
};

const $ = (selector, root = document) => root.querySelector(selector);
const $$ = (selector, root = document) => [...root.querySelectorAll(selector)];

function escapeHtml(value) {
    return String(value ?? "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#039;");
}

function roleLabel(role) {
    return role === "NGO_COORDINATOR" ? "NGO Coordinator" : role?.toLowerCase().replace(/\b\w/g, letter => letter.toUpper());
}

function formatMoney(value) {
    return new Intl.NumberFormat("en-US", { style: "currency", currency: "USD" }).format(Number(value || 0));
}

function formatDate(value, includeTime = false) {
    if (!value) return "—";
    return new Intl.DateTimeFormat("en-US", {
        year: "numeric",
        month: "short",
        day: "numeric",
        ...(includeTime ? { hour: "numeric", minute: "2-digit" } : {}),
    }).format(new Date(value));
}

function statusBadge(value) {
    return `<span class="status-badge ${escapeHtml(value)}">${escapeHtml(value?.replaceAll("_", " "))}</span>`;
}

function initials(name) {
    return String(name || "?").split(/\s+/).slice(0, 2).map(part => part[0]).join("").toUpperCase();
}

async function api(path, options = {}) {
    const method = (options.method || "GET").toUpperCase();
    const cacheKey = `${method}:${path}`;
    if (method === "GET") {
        const cached = apiResponseCache.get(cacheKey);
        if (cached && cached.expiresAt > Date.now()) return cached.payload;
        apiResponseCache.delete(cacheKey);
    }

    const headers = { ...(options.headers || {}) };
    headers["Cache-Control"] = "no-cache, no-store";
    headers["Pragma"] = "no-cache";
    if (options.body && !(options.body instanceof FormData)) headers["Content-Type"] = "application/json";
    if (state.token) headers.Authorization = `Bearer ${state.token}`;

    const response = await fetch(`${API}${path}`, {
        ...options,
        headers,
        cache: "no-store",
    });
    if (response.status === 401) {
        clearSession();
        throw new Error("Your session expired. Please sign in again.");
    }

    const text = await response.text();
    let payload = null;
    if (text) {
        try { payload = JSON.parse(text); } catch { payload = text; }
    }
    if (!response.ok) {
        const message = payload?.message || payload?.error || "The request could not be completed.";
        throw new Error(message);
    }
    if (method === "GET") {
        apiResponseCache.set(cacheKey, {
            payload,
            expiresAt: Date.now() + GET_CACHE_TTL_MS,
        });
    } else {
        apiResponseCache.clear();
    }
    return payload;
}

function toast(message, isError = false) {
    const node = document.createElement("div");
    node.className = `toast${isError ? " error" : ""}`;
    node.textContent = message;
    $("#toast-container").append(node);
    setTimeout(() => node.remove(), 4200);
}

function setAuthMessage(message) {
    const element = $("#auth-message");
    element.textContent = message;
    element.classList.toggle("show", Boolean(message));
}

function saveSession(auth) {
    apiResponseCache.clear();
    state.token = auth.accessToken;
    state.user = auth.user;
    localStorage.setItem("hopehub-token", auth.accessToken);
    localStorage.setItem("hopehub-user", JSON.stringify(auth.user));
}

function clearSession() {
    apiResponseCache.clear();
    state.token = null;
    state.user = null;
    state.data = {};
    localStorage.removeItem("hopehub-token");
    localStorage.removeItem("hopehub-user");
    $("#app-shell").classList.add("hidden");
    $("#auth-screen").classList.remove("hidden");
}

function setAuthTab(tab) {
    $$(".auth-tab").forEach(button => button.classList.toggle("active", button.dataset.authTab === tab));
    $("#login-form").classList.toggle("hidden", tab !== "login");
    $("#register-form").classList.toggle("hidden", tab !== "register");
    setAuthMessage("");
}

async function authenticate(path, body) {
    setAuthMessage("");
    const submitter = document.activeElement;
    if (submitter) submitter.disabled = true;
    try {
        const auth = await api(path, { method: "POST", body: JSON.stringify(body) });
        saveSession(auth);
        await startApplication();
    } catch (error) {
        setAuthMessage(error.message);
    } finally {
        if (submitter) submitter.disabled = false;
    }
}

function renderNavigation() {
    const items = navItems[state.user.role] || [];
    $("#main-nav").innerHTML = items.map(([view, icon, label]) =>
        `<button class="nav-button ${state.view === view ? "active" : ""}" data-view="${view}">
            <span class="nav-icon">${icon}</span>${label}
        </button>`
    ).join("");
    $("#user-name").textContent = state.user.name;
    $("#user-role").textContent = roleLabel(state.user.role);
    $("#user-avatar").textContent = initials(state.user.name);
}

async function refreshUnreadCount() {
    if (!state.token) return;
    try {
        const count = await api("/notifications/unread-count");
        const button = [...document.querySelectorAll("[data-view='notifications']")][0];
        if (button) {
            button.innerHTML = `<span class="nav-icon">●</span>Notifications${count ? `<span class="nav-count">${count}</span>` : ""}`;
        }
    } catch {
        // The active session controls notification availability.
    }
}

function setView(view) {
    state.view = view;
    state.filters = {};
    renderNavigation();
    const [kicker, title] = viewTitles[view] || ["Workspace", "Overview"];
    $("#page-kicker").textContent = kicker;
    $("#page-title").textContent = title;
    $("#sidebar").classList.remove("open");
    $("#view-root").innerHTML = '<div class="loader"></div>';
    loadView(view);
    refreshUnreadCount();
}

async function startApplication() {
    $("#auth-screen").classList.add("hidden");
    $("#app-shell").classList.remove("hidden");
    const allowed = navItems[state.user.role] || [];
    state.view = allowed[0]?.[0] || "dashboard";
    setView(state.view);
}

async function loadView(view) {
    try {
        switch (view) {
            case "dashboard": await renderDashboard(); break;
            case "campaigns": await renderCampaigns(); break;
            case "donations": await renderDonations(); break;
            case "volunteers": await renderVolunteers(); break;
            case "volunteer-profile": await renderVolunteerProfile(); break;
            case "events": await renderEvents(); break;
            case "users": await renderUsers(); break;
            case "reports": renderReports(); break;
            case "notifications": await renderNotifications(); break;
            case "profile": await renderProfile(); break;
        }
    } catch (error) {
        $("#view-root").innerHTML = `<div class="empty-state"><strong>Unable to load this workspace</strong>${escapeHtml(error.message)}</div>`;
        toast(error.message, true);
    }
}

async function fetchPage(path, size = 100) {
    const separator = path.includes("?") ? "&" : "?";
    return api(`${path}${separator}size=${size}&sort=id,desc`);
}

async function renderDashboard() {
    const [dashboard, campaigns, events] = await Promise.all([
        api("/dashboard"),
        fetchPage("/campaigns"),
        fetchPage("/events"),
    ]);
    state.data.campaigns = campaigns.content;
    state.data.events = events.content;
    const monthly = dashboard.monthlyDonations || [];
    const max = Math.max(...monthly.map(item => Number(item.totalAmount || 0)), 1);
    const months = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"];
    const chart = monthly.map(item => `
        <div class="chart-column" title="${formatMoney(item.totalAmount)}">
            <strong>${formatMoney(item.totalAmount).replace(".00", "")}</strong>
            <div class="chart-bar" style="height:${Math.max(4, Number(item.totalAmount || 0) / max * 100)}%"></div>
            <span>${months[item.month - 1]}</span>
        </div>
    `).join("");

    $("#view-root").innerHTML = `
        <div class="page-heading">
            <div><h2>Good ${new Date().getHours() < 12 ? "morning" : "day"}, ${escapeHtml(state.user.name.split(" ")[0])}</h2><p>Here is how your NGO is progressing.</p></div>
        </div>
        <section class="metrics-grid">
            ${metricCard("Confirmed donations", formatMoney(dashboard.confirmedDonationTotal), `${dashboard.confirmedDonationCount} records`, true)}
            ${metricCard("Average gift", formatMoney(dashboard.averageDonationAmount), "Confirmed donations")}
            ${metricCard("Approved volunteers", dashboard.approvedVolunteerCount, "Ready to serve")}
            ${metricCard("Upcoming events", dashboard.upcomingEventCount, `${dashboard.completedEventCount} completed`)}
        </section>
        <section class="dashboard-grid">
            <article class="panel">
                <div class="panel-header"><h3>Monthly donations</h3><span>Current year</span></div>
                <div class="panel-body"><div class="chart">${chart || '<div class="empty-state">No donation activity yet</div>'}</div></div>
            </article>
            <article class="panel">
                <div class="panel-header"><h3>Latest activity</h3><span>Current records</span></div>
                <div class="panel-body activity-list">
                    ${activityItem("◎", "Campaigns", `${campaigns.totalElements} campaigns in the system`)}
                    ${activityItem("□", "Events", `${events.totalElements} events scheduled or completed`)}
                    ${activityItem("♙", "Volunteer network", `${dashboard.approvedVolunteerCount} approved volunteers`)}
                </div>
            </article>
        </section>
    `;
}

function metricCard(label, value, note, topline = false) {
    return `<article class="metric-card ${topline ? "topline" : ""}">
        <span class="metric-label">${escapeHtml(label)}</span>
        <div class="metric-value">${escapeHtml(value)}</div>
        <span class="metric-note">${escapeHtml(note)}</span>
    </article>`;
}

function activityItem(icon, title, subtitle) {
    return `<div class="activity-item"><div class="activity-icon">${icon}</div><div><strong>${escapeHtml(title)}</strong><span>${escapeHtml(subtitle)}</span></div></div>`;
}

async function renderCampaigns() {
    const page = await fetchPage("/campaigns");
    state.data.campaigns = page.content;
    const filtered = filterRecords(page.content, ["title", "description", "status"], ["status"]);
    const canManage = ["ADMIN", "NGO_COORDINATOR"].includes(state.user.role);
    $("#view-root").innerHTML = `
        <div class="page-heading">
            <div><h2>Campaigns</h2><p>Track fundraising goals and program status.</p></div>
            ${canManage ? '<button class="primary-button" data-action="new-campaign">+ New campaign</button>' : ""}
        </div>
        ${filterBar(["DRAFT", "ACTIVE", "PAUSED", "COMPLETED", "CANCELLED"])}
        <div class="table-panel"><div class="table-scroll">${table([
            ["Campaign", "Target", "Dates", "Status", "Actions"],
            ...filtered.map(item => [
                `<span class="cell-title">${escapeHtml(item.title)}</span><span class="cell-subtitle">${escapeHtml(item.description || "No description")}</span>`,
                formatMoney(item.targetAmount),
                `${formatDate(item.startDate)} – ${formatDate(item.endDate)}`,
                statusBadge(item.status),
                canManage ? campaignActions(item) : "—",
            ])
        ], filtered.length)}</div></div>
    `;
}

function campaignActions(item) {
    const next = item.status === "DRAFT" ? ["ACTIVE", "CANCELLED"] :
        item.status === "ACTIVE" ? ["PAUSED", "COMPLETED", "CANCELLED"] :
        item.status === "PAUSED" ? ["ACTIVE", "CANCELLED"] : [];
    return `<div class="table-actions">
        ${!["COMPLETED", "CANCELLED"].includes(item.status) ? `<button data-action="edit-campaign" data-id="${item.id}">Edit</button>` : ""}
        ${next.map(status => `<button data-action="campaign-status" data-id="${item.id}" data-status="${status}">${statusLabel(status)}</button>`).join("")}
    </div>`;
}

function statusLabel(status) {
    return status === "ACTIVE" ? "Activate" : status === "PAUSED" ? "Pause" : status === "COMPLETED" ? "Complete" : "Cancel";
}

async function renderDonations() {
    const page = state.user.role === "ADMIN"
        ? await fetchPage("/donations")
        : await fetchPage("/donations/my");
    state.data.donations = page.content;
    const filtered = filterRecords(page.content, ["donorName", "campaignTitle", "status"], ["status"]);
    const isDonor = state.user.role === "DONOR";
    $("#view-root").innerHTML = `
        <div class="page-heading">
            <div><h2>${isDonor ? "My donations" : "Donation records"}</h2><p>${isDonor ? "View and manage your giving history." : "Review and process incoming donations."}</p></div>
            ${isDonor ? '<button class="primary-button" data-action="new-donation">+ Record donation</button>' : ""}
        </div>
        ${filterBar(["PENDING", "CONFIRMED", "REFUND_REQUESTED", "REFUNDED", "CANCELLED"])}
        <div class="table-panel"><div class="table-scroll">${table([
            ["Donor", "Campaign", "Amount", "Date", "Status", "Actions"],
            ...filtered.map(item => [
                `<span class="cell-title">${escapeHtml(item.donorName)}</span><span class="cell-subtitle">Donor #${item.donorId}</span>`,
                escapeHtml(item.campaignTitle || "General fund"),
                `<strong>${formatMoney(item.amount)}</strong>`,
                formatDate(item.donatedAt, true),
                statusBadge(item.status),
                donationActions(item),
            ])
        ], filtered.length)}</div></div>
    `;
}

function donationActions(item) {
    const actions = [];
    if (state.user.role === "ADMIN") {
        if (item.status === "PENDING") actions.push(["CONFIRMED", "Confirm"], ["CANCELLED", "Cancel"]);
        if (item.status === "CONFIRMED") actions.push(["REFUND_REQUESTED", "Refund request"]);
        if (item.status === "REFUND_REQUESTED") actions.push(["REFUNDED", "Refund"], ["CANCELLED", "Cancel"]);
    } else if (item.status === "PENDING") {
        actions.push(["EDIT", "Edit"], ["CANCEL", "Cancel"]);
    }
    return `<div class="table-actions">${actions.map(([status, label]) =>
        `<button data-action="${status === "EDIT" ? "edit-donation" : status === "CANCEL" ? "cancel-donation" : "donation-status"}" data-id="${item.id}" ${status !== "EDIT" && status !== "CANCEL" ? `data-status="${status}"` : ""}>${label}</button>`
    ).join("")}</div>`;
}

async function renderVolunteers() {
    const page = await fetchPage("/volunteers");
    state.data.volunteers = page.content;
    const filtered = filterRecords(page.content, ["name", "email", "skillsSummary", "availability", "approvalStatus"], ["status"]);
    $("#view-root").innerHTML = `
        <div class="page-heading">
            <div><h2>Volunteer applications</h2><p>Review skills, availability, and approvals.</p></div>
        </div>
        ${filterBar(["PENDING", "APPROVED", "REJECTED"])}
        <div class="table-panel"><div class="table-scroll">${table([
            ["Volunteer", "Skills", "Availability", "Status", "Actions"],
            ...filtered.map(item => [
                `<span class="cell-title">${escapeHtml(item.name)}</span><span class="cell-subtitle">${escapeHtml(item.email)}</span>`,
                `<span class="cell-title">${escapeHtml(item.skillsSummary || "Not provided")}</span><span class="cell-subtitle">${escapeHtml([...item.skills].join(", ") || "No skills listed")}</span>`,
                escapeHtml(item.availability || "Not provided"),
                statusBadge(item.approvalStatus),
                item.approvalStatus === "PENDING" ? `<div class="table-actions">
                    <button data-action="volunteer-status" data-id="${item.id}" data-status="APPROVED">Approve</button>
                    <button data-action="volunteer-status" data-id="${item.id}" data-status="REJECTED">Reject</button>
                </div>` : "—",
            ])
        ], filtered.length)}</div></div>
    `;
}

async function renderVolunteerProfile() {
    let profile = null;
    try { profile = await api("/volunteers/me"); } catch (error) {
        if (!error.message.includes("not found")) throw error;
    }
    state.data.profile = profile;
    const hasProfile = Boolean(profile);
    $("#view-root").innerHTML = `
        <div class="page-heading">
            <div><h2>${hasProfile ? "My volunteer profile" : "Create your volunteer profile"}</h2><p>${hasProfile ? "Keep your availability and skills up to date." : "Tell the coordinator how you can help."}</p></div>
            ${hasProfile ? statusBadge(profile.approvalStatus) : ""}
        </div>
        ${hasProfile ? `<section class="metrics-grid">
            ${metricCard("Application", profile.approvalStatus, profile.approvedAt ? `Reviewed ${formatDate(profile.approvedAt, true)}` : "Awaiting review", true)}
            ${metricCard("Skills", [...profile.skills].length, profile.skillsSummary || "No summary")}
            ${metricCard("Availability", profile.availability || "Not set", "Your current schedule")}
            ${metricCard("Interests", profile.interests || "Not set", "Areas you care about")}
        </section>` : ""}
        <div class="panel" style="margin-top:${hasProfile ? "18px" : "0"}">
            <div class="panel-header"><h3>${hasProfile ? "Profile details" : "Application details"}</h3><span>Saved securely</span></div>
            <div class="panel-body">
                <form id="profile-form" class="form-grid">
                    <label class="full">Skills summary<textarea name="skillsSummary">${escapeHtml(profile?.skillsSummary || "")}</textarea></label>
                    <label class="full">Interests<textarea name="interests">${escapeHtml(profile?.interests || "")}</textarea></label>
                    <label class="full">Availability<textarea name="availability">${escapeHtml(profile?.availability || "")}</textarea></label>
                    <label class="full">Skills (comma separated)<input name="skills" value="${escapeHtml([... (profile?.skills || [])].join(", "))}" required></label>
                    <div class="form-actions"><button class="primary-button" type="submit">${hasProfile ? "Save changes" : "Submit application"}</button></div>
                </form>
            </div>
        </div>
    `;
}

async function renderEvents() {
    const page = await fetchPage("/events");
    state.data.events = page.content;
    const filtered = filterRecords(page.content, ["title", "description", "location", "status"], ["status"]);
    const canManage = ["ADMIN", "NGO_COORDINATOR"].includes(state.user.role);
    const volunteerRegistrations = state.user.role === "VOLUNTEER"
        ? await fetchPage("/events/registrations/my")
        : null;
    const registeredIds = new Set((volunteerRegistrations?.content || []).map(item => item.eventId));
    $("#view-root").innerHTML = `
        <div class="page-heading">
            <div><h2>Events</h2><p>Coordinate community activities and participation.</p></div>
            ${canManage ? '<button class="primary-button" data-action="new-event">+ New event</button>' : ""}
        </div>
        ${filterBar(["DRAFT", "OPEN", "FULL", "COMPLETED", "CANCELLED"])}
        <div class="table-panel"><div class="table-scroll">${table([
            ["Event", "Location & date", "Capacity", "Status", "Actions"],
            ...filtered.map(item => [
                `<span class="cell-title">${escapeHtml(item.title)}</span><span class="cell-subtitle">${escapeHtml(item.description || "No description")}</span>`,
                `<span class="cell-title">${escapeHtml(item.location)}</span><span class="cell-subtitle">${formatDate(item.eventDate, true)}</span>`,
                item.capacity,
                statusBadge(item.status),
                eventActions(item, registeredIds.has(item.id)),
            ])
        ], filtered.length)}</div></div>
    `;
}

function eventActions(item, registered) {
    if (state.user.role === "VOLUNTEER") {
        return registered ? "Registered" : item.status === "OPEN"
            ? `<button data-action="register-event" data-id="${item.id}">Register</button>`
            : "—";
    }
    if (!["ADMIN", "NGO_COORDINATOR"].includes(state.user.role)) return "—";
    const next = item.status === "DRAFT" ? ["OPEN", "CANCELLED"] :
        item.status === "OPEN" ? ["COMPLETED", "CANCELLED"] :
        item.status === "FULL" ? ["COMPLETED", "CANCELLED"] : [];
    return `<div class="table-actions">
        ${!["COMPLETED", "CANCELLED"].includes(item.status) ? `<button data-action="edit-event" data-id="${item.id}">Edit</button>` : ""}
        <button data-action="event-registrations" data-id="${item.id}">Registrations</button>
        ${next.map(status => `<button data-action="event-status" data-id="${item.id}" data-status="${status}">${status === "OPEN" ? "Open" : status === "COMPLETED" ? "Complete" : "Cancel"}</button>`).join("")}
    </div>`;
}

function filterBar(statuses) {
    const currentStatus = state.filters.status || "";
    const currentSearch = state.filters.search || "";
    return `<div class="filter-bar">
        <label><span>Search</span><input type="search" data-filter="search" value="${escapeHtml(currentSearch)}" placeholder="Search records..."></label>
        <label><span>Status</span><select data-filter="status">
            <option value="">All statuses</option>
            ${statuses.map(status => `<option value="${status}" ${currentStatus === status ? "selected" : ""}>${escapeHtml(status.replaceAll("_", " "))}</option>`).join("")}
        </select></label>
    </div>`;
}

function filterRecords(records, fields, statusFields = []) {
    const query = (state.filters.search || "").trim().toLowerCase();
    const status = state.filters.status || "";
    return records.filter(record => {
        const matchesSearch = !query || fields.some(field => {
            const value = field.split(".").reduce((current, key) => current?.[key], record);
            return String(value || "").toLowerCase().includes(query);
        });
        const matchesStatus = !status || statusFields.some(field =>
            String(field.split(".").reduce((current, key) => current?.[key], record) || "").toUpperCase() === status
        );
        return matchesSearch && matchesStatus;
    });
}

async function renderUsers() {
    const page = await fetchPage("/users");
    const filtered = filterRecords(page.content, ["name", "email", "role"], ["role"]);
    state.data.users = page.content;
    $("#view-root").innerHTML = `
        <div class="page-heading">
            <div><h2>User management</h2><p>Manage account roles and access.</p></div>
        </div>
        ${filterBar(["ADMIN", "NGO_COORDINATOR", "DONOR", "VOLUNTEER"])}
        <div class="table-panel"><div class="table-scroll">${table([
            ["User", "Role", "Account", "Actions"],
            ...filtered.map(user => [
                `<span class="cell-title">${escapeHtml(user.name)}</span><span class="cell-subtitle">${escapeHtml(user.email)}</span>`,
                statusBadge(user.role),
                `User #${user.id}`,
                `<select class="inline-select" data-action="user-role" data-id="${user.id}">
                    ${["ADMIN", "NGO_COORDINATOR", "DONOR", "VOLUNTEER"].map(role =>
                        `<option value="${role}" ${user.role === role ? "selected" : ""}>${escapeHtml(roleLabel(role))}</option>`
                    ).join("")}
                </select>`
            ])
        ], filtered.length)}</div></div>
    `;
}

function renderReports() {
    const reports = [
        ["Donations", "Donation amounts, donors, campaigns, and statuses", "/reports/donations.csv", "◇"],
        ["Volunteers", "Applications, skills, availability, and approval status", "/reports/volunteers.csv", "♙"],
        ["Campaigns", "Targets, dates, owners, and status", "/reports/campaigns.csv", "◎"],
        ["Events", "Schedules, locations, capacity, and coordinators", "/reports/events.csv", "□"],
    ];
    $("#view-root").innerHTML = `
        <div class="page-heading">
            <div><h2>Reports</h2><p>Download current operational records as CSV files.</p></div>
        </div>
        <section class="report-grid">
            ${reports.map(([title, description, path, icon]) => `
                <article class="report-card">
                    <div class="report-icon">${icon}</div>
                    <div><h3>${escapeHtml(title)}</h3><p>${escapeHtml(description)}</p></div>
                    <button class="secondary-button" data-action="download-report" data-path="${path}">Download CSV</button>
                </article>
            `).join("")}
        </section>
    `;
}

async function renderNotifications() {
    const page = await api("/notifications?size=100");
    state.data.notifications = page.content;
    $("#view-root").innerHTML = `
        <div class="page-heading">
            <div><h2>Notifications</h2><p>Recent updates from your NGO workspace.</p></div>
            ${page.content.some(item => !item.readAt) ? '<button class="secondary-button" data-action="read-all">Mark all read</button>' : ""}
        </div>
        <div class="notification-list">
            ${page.content.length ? page.content.map(item => `
                <article class="notification-item ${item.readAt ? "" : "unread"}" data-action="${item.readAt ? "" : "read-notification"}" data-id="${item.id}">
                    <div class="notification-icon">${item.type === "DONATION" ? "◇" : item.type === "VOLUNTEER" ? "♙" : item.type === "EVENT" ? "□" : "●"}</div>
                    <div><strong>${escapeHtml(item.title)}</strong><p>${escapeHtml(item.message)}</p><span>${formatDate(item.createdAt, true)}</span></div>
                    ${item.readAt ? "" : '<span class="unread-dot" title="Unread"></span>'}
                </article>
            `).join("") : '<div class="empty-state"><strong>No notifications</strong>New updates will appear here.</div>'}
        </div>
    `;
}

async function renderProfile() {
    const profile = await api("/users/me");
    $("#view-root").innerHTML = `
        <div class="page-heading">
            <div><h2>My profile</h2><p>Manage the identity shown across your workspace.</p></div>
            ${statusBadge(profile.role)}
        </div>
        <div class="panel profile-panel">
            <div class="panel-header"><h3>Account details</h3><span>Profile information</span></div>
            <div class="panel-body">
                <form id="account-profile-form" class="form-grid">
                    <label class="full">Full name<input name="name" value="${escapeHtml(profile.name)}" maxlength="100" required></label>
                    <label class="full">Email address<input value="${escapeHtml(profile.email)}" disabled></label>
                    <div class="form-actions"><button class="primary-button" type="submit">Save profile</button></div>
                </form>
            </div>
        </div>
    `;
}

function table([header, ...rows], count) {
    if (!count) return '<div class="empty-state"><strong>No records found</strong>New records will appear here.</div>';
    return `<table><thead><tr>${header.map(value => `<th>${value}</th>`).join("")}</tr></thead><tbody>
        ${rows.map(row => `<tr>${row.map(value => `<td>${value}</td>`).join("")}</tr>`).join("")}
    </tbody></table>`;
}

function openModal(title, body) {
    $("#modal-title").textContent = title;
    $("#modal-body").innerHTML = body;
    $("#modal").classList.remove("hidden");
}

function closeModal() {
    $("#modal").classList.add("hidden");
    $("#modal-body").innerHTML = "";
}

function formActions(label) {
    return `<div class="form-actions"><button type="button" class="secondary-button" data-close-modal>Cancel</button><button type="submit" class="primary-button">${label}</button></div>`;
}

function openCampaignForm(item = null) {
    openModal(item ? "Edit campaign" : "Create campaign", `
        <form id="campaign-form" class="form-grid" data-id="${item?.id || ""}">
            <label class="full">Campaign title<input name="title" value="${escapeHtml(item?.title || "")}" maxlength="150" required></label>
            <label class="full">Description<textarea name="description" maxlength="2000">${escapeHtml(item?.description || "")}</textarea></label>
            <label>Target amount<input name="targetAmount" type="number" min="0.01" step="0.01" value="${item?.targetAmount || ""}" required></label>
            <label>Start date<input name="startDate" type="date" value="${item?.startDate || ""}" required></label>
            <label class="full">End date<input name="endDate" type="date" value="${item?.endDate || ""}" required></label>
            ${formActions(item ? "Save campaign" : "Create campaign")}
        </form>
    `);
}

function openEventForm(item = null) {
    const dateValue = item?.eventDate ? item.eventDate.slice(0, 16) : "";
    openModal(item ? "Edit event" : "Create event", `
        <form id="event-form" class="form-grid" data-id="${item?.id || ""}">
            <label class="full">Event title<input name="title" value="${escapeHtml(item?.title || "")}" maxlength="150" required></label>
            <label class="full">Description<textarea name="description" maxlength="2000">${escapeHtml(item?.description || "")}</textarea></label>
            <label class="full">Location<input name="location" value="${escapeHtml(item?.location || "")}" maxlength="255" required></label>
            <label>Event date & time<input name="eventDate" type="datetime-local" value="${dateValue}" required></label>
            <label>Capacity<input name="capacity" type="number" min="1" value="${item?.capacity || ""}" required></label>
            ${formActions(item ? "Save event" : "Create event")}
        </form>
    `);
}

async function openDonationForm(item = null) {
    const campaigns = await fetchPage("/campaigns?status=ACTIVE");
    openModal(item ? "Edit donation" : "Record donation", `
        <form id="donation-form" class="form-grid" data-id="${item?.id || ""}">
            <label class="full">Amount (USD)<input name="amount" type="number" min="0.01" step="0.01" value="${item?.amount || ""}" required></label>
            <label class="full">Campaign<select name="campaignId">
                <option value="">General fund</option>
                ${campaigns.content.map(campaign => `<option value="${campaign.id}" ${item?.campaignId === campaign.id ? "selected" : ""}>${escapeHtml(campaign.title)}</option>`).join("")}
            </select></label>
            ${formActions(item ? "Save donation" : "Record donation")}
        </form>
    `);
}

async function openEventRegistrations(eventId) {
    const page = await fetchPage(`/events/${eventId}/registrations`);
    openModal("Event registrations", page.content.length ? `<div class="table-scroll">${table([
        ["Volunteer", "Status", "Attendance", "Actions"],
        ...page.content.map(item => [
            `<span class="cell-title">${escapeHtml(item.volunteerName)}</span><span class="cell-subtitle">Registered ${formatDate(item.registeredAt, true)}</span>`,
            statusBadge(item.status),
            statusBadge(item.attendance),
            `<div class="table-actions">
                ${item.status === "PENDING" ? `<button data-action="registration-status" data-event="${eventId}" data-id="${item.id}" data-status="APPROVED">Approve</button><button data-action="registration-status" data-event="${eventId}" data-id="${item.id}" data-status="REJECTED">Reject</button>` : ""}
                ${item.status === "APPROVED" ? `<button data-action="attendance" data-event="${eventId}" data-id="${item.id}" data-status="PRESENT">Present</button><button data-action="attendance" data-event="${eventId}" data-id="${item.id}" data-status="ABSENT">Absent</button>` : ""}
            </div>`
        ])
    ], page.content.length)}</div>` : '<div class="empty-state"><strong>No registrations yet</strong>Volunteer registrations will appear here.</div>');
}

async function submitJsonForm(form, path, method, successMessage) {
    const data = Object.fromEntries(new FormData(form));
    if (data.amount) data.amount = Number(data.amount);
    if (data.targetAmount) data.targetAmount = Number(data.targetAmount);
    if (data.capacity) data.capacity = Number(data.capacity);
    if (data.campaignId) data.campaignId = Number(data.campaignId);
    else delete data.campaignId;
    await api(path, { method, body: JSON.stringify(data) });
    closeModal();
    toast(successMessage);
    await loadView(state.view);
}

async function updateStatus(path, status, message) {
    await api(path, { method: "PATCH", body: JSON.stringify({ status }) });
    toast(message);
    await loadView(state.view);
}

document.addEventListener("click", async event => {
    const target = event.target.closest("[data-action], [data-view], [data-close-modal], [data-auth-tab]");
    if (!target) return;

    if (target.dataset.authTab) setAuthTab(target.dataset.authTab);
    if (target.dataset.closeModal !== undefined) closeModal();
    if (target.dataset.view) setView(target.dataset.view);

    const action = target.dataset.action;
    if (!action) return;
    try {
        switch (action) {
            case "new-campaign": openCampaignForm(); break;
            case "edit-campaign": openCampaignForm(state.data.campaigns.find(item => item.id === Number(target.dataset.id))); break;
            case "campaign-status": await updateStatus(`/campaigns/${target.dataset.id}/status`, target.dataset.status, "Campaign status updated"); break;
            case "new-donation": await openDonationForm(); break;
            case "edit-donation": await openDonationForm(state.data.donations.find(item => item.id === Number(target.dataset.id))); break;
            case "donation-status": await updateStatus(`/donations/${target.dataset.id}/status`, target.dataset.status, "Donation status updated"); break;
            case "cancel-donation":
                if (!window.confirm("Cancel this donation?")) break;
                await api(`/donations/${target.dataset.id}`, { method: "DELETE" });
                toast("Donation cancelled");
                await loadView(state.view);
                break;
            case "volunteer-status": await updateStatus(`/volunteers/${target.dataset.id}/approval`, target.dataset.status, "Volunteer application updated"); break;
            case "new-event": openEventForm(); break;
            case "edit-event": openEventForm(state.data.events.find(item => item.id === Number(target.dataset.id))); break;
            case "event-status": await updateStatus(`/events/${target.dataset.id}/status`, target.dataset.status, "Event status updated"); break;
            case "register-event":
                await api(`/events/${target.dataset.id}/register`, { method: "POST" });
                toast("Event registration submitted");
                await loadView("events");
                break;
            case "event-registrations": await openEventRegistrations(target.dataset.id); break;
            case "registration-status": await updateStatus(`/events/${target.dataset.event}/registrations/${target.dataset.id}/status`, target.dataset.status, "Registration updated"); break;
            case "attendance": await updateStatus(`/events/${target.dataset.event}/registrations/${target.dataset.id}/attendance`, target.dataset.status, "Attendance recorded"); break;
            case "download-report":
                {
                    const response = await fetch(`/api${target.dataset.path}`, {
                        headers: { Authorization: `Bearer ${state.token}` },
                    });
                    if (!response.ok) throw new Error("The report could not be downloaded.");
                    const blob = await response.blob();
                    const url = URL.createObjectURL(blob);
                    const link = document.createElement("a");
                    link.href = url;
                    link.download = target.dataset.path.split("/").pop();
                    link.click();
                    URL.revokeObjectURL(url);
                }
                break;
            case "read-notification":
                await api(`/notifications/${target.dataset.id}/read`, { method: "PATCH" });
                await loadView("notifications");
                await refreshUnreadCount();
                break;
            case "read-all":
                await api("/notifications/read-all", { method: "PATCH" });
                toast("Notifications marked read");
                await loadView("notifications");
                await refreshUnreadCount();
                break;
        }
    } catch (error) {
        toast(error.message, true);
    }
});

document.addEventListener("input", event => {
    if (!event.target.dataset.filter) return;
    state.filters[event.target.dataset.filter] = event.target.value;
    loadView(state.view);
});

document.addEventListener("change", async event => {
    if (event.target.dataset.filter) {
        state.filters[event.target.dataset.filter] = event.target.value;
        loadView(state.view);
        return;
    }
    if (event.target.dataset.action === "user-role") {
        try {
            await api(`/users/${event.target.dataset.id}/role`, {
                method: "PATCH",
                body: JSON.stringify({ role: event.target.value }),
            });
            toast("User role updated");
            await loadView("users");
        } catch (error) {
            toast(error.message, true);
            await loadView("users");
        }
    }
});

document.addEventListener("submit", async event => {
    const form = event.target;
    if (!["campaign-form", "event-form", "donation-form", "profile-form"].includes(form.id)) return;
    event.preventDefault();
    try {
        if (form.id === "campaign-form") {
            const item = state.data.campaigns?.find(campaign => campaign.id === Number(form.dataset.id));
            const path = item ? `/campaigns/${item.id}` : "/campaigns";
            await submitJsonForm(form, path, item ? "PUT" : "POST", item ? "Campaign updated" : "Campaign created");
        } else if (form.id === "event-form") {
            const item = state.data.events?.find(eventItem => eventItem.id === Number(form.dataset.id));
            const path = item ? `/events/${item.id}` : "/events";
            await submitJsonForm(form, path, item ? "PUT" : "POST", item ? "Event updated" : "Event created");
        } else if (form.id === "donation-form") {
            const item = state.data.donations?.find(donation => donation.id === Number(form.dataset.id));
            const path = item ? `/donations/${item.id}` : "/donations";
            await submitJsonForm(form, path, item ? "PUT" : "POST", item ? "Donation updated" : "Donation recorded");
        } else if (form.id === "profile-form") {
            const data = Object.fromEntries(new FormData(form));
            data.skills = data.skills.split(",").map(skill => skill.trim()).filter(Boolean);
            await api("/volunteers/me", {
                method: state.data.profile ? "PUT" : "POST",
                body: JSON.stringify(data),
            });
            toast(state.data.profile ? "Profile updated" : "Volunteer application submitted");
            await loadView("volunteer-profile");
        } else if (form.id === "account-profile-form") {
            const data = Object.fromEntries(new FormData(form));
            const profile = await api("/users/me", {
                method: "PUT",
                body: JSON.stringify(data),
            });
            state.user.name = profile.name;
            localStorage.setItem("hopehub-user", JSON.stringify(state.user));
            renderNavigation();
            toast("Profile updated");
            await loadView("profile");
        }
    } catch (error) {
        toast(error.message, true);
    }
});

$("#login-form").addEventListener("submit", event => {
    event.preventDefault();
    authenticate("/auth/login", Object.fromEntries(new FormData(event.target)));
});

$("#register-form").addEventListener("submit", event => {
    event.preventDefault();
    authenticate("/auth/register", Object.fromEntries(new FormData(event.target)));
});

$("#demo-login").addEventListener("click", () => {
    authenticate("/auth/login", { email: "admin@ngo.local", password: "Password1" });
});

$("#logout-button").addEventListener("click", clearSession);
$("#refresh-button").addEventListener("click", () => {
    apiResponseCache.clear();
    loadView(state.view);
});
$("#menu-button").addEventListener("click", () => $("#sidebar").classList.toggle("open"));

if (state.token && state.user) {
    startApplication().catch(error => {
        clearSession();
        setAuthMessage(error.message);
    });
} else {
    setAuthTab("login");
}
