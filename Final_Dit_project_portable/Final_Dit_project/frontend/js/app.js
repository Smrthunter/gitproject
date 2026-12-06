const API = "http://localhost:8080/api";

const $ = id => document.getElementById(id);

let tanks = [];
let allNotifications = [];

function escapeHTML(value) {
    return String(value ?? "").replace(/[&<>"']/g, char => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#039;"
    })[char]);
}

function format(value, digits = 1) {
    const number = Number(value);
    return Number.isFinite(number) ? number.toFixed(digits) : "—";
}

function showMessage(message, error = false) {
    const box = $("message");
    if (!box) return;

    box.textContent = message;
    box.classList.toggle("error", error);
    box.classList.add("visible");

    setTimeout(() => box.classList.remove("visible"), 4000);
}

async function request(url, options = {}) {
    const response = await fetch(API + url, {
        ...options,
        headers: {
            "Content-Type": "application/json",
            ...(options.headers || {})
        }
    });

    if (!response.ok) {
        throw new Error(await response.text() || `HTTP ${response.status}`);
    }

    if (response.status === 204) return null;
    return response.json();
}

/* PAGE NAVIGATION */

function showPage(page) {
    document.querySelectorAll(".page").forEach(section => {
        section.classList.toggle("active", section.id === page);
    });

    document.querySelectorAll("[data-page]").forEach(button => {
        button.classList.toggle("active", button.dataset.page === page);
    });

    const titles = {
        overview: "Dashboard Overview",
        tanks: "My Water Tanks",
        readings: "Water Readings",
        predictions: "Predictive Water Management",
        notifications: "Notification Centre"
    };

    if ($("pageTitle")) {
        $("pageTitle").textContent = titles[page] || "WaterMonitor";
    }

    if (page === "overview") loadSimulationMonitor();
    if (page === "readings") loadHistory();
    if (page === "predictions") loadPrediction();
    if (page === "notifications") loadNotifications();
}

/* CONNECTION STATUS */

function setConnectionStatus(connected) {
    if ($("connectionStatus")) {
        $("connectionStatus").textContent =
            connected ? "Connected" : "Offline";
    }

    if ($("connectionDot")) {
        $("connectionDot").classList.toggle("offline", !connected);
    }

    if ($("apiStatus")) {
        $("apiStatus").textContent = connected ? "Online" : "Offline";
    }

    if ($("databaseStatus")) {
        $("databaseStatus").textContent =
            connected ? "Connected" : "Unavailable";
    }
}

/* TANK DATA */

async function loadTanks() {
    try {
        tanks = await request("/tanks");
        if (!Array.isArray(tanks)) tanks = [];

        setConnectionStatus(true);
        renderOverview();
        renderTanks();
        populateTankSelectors();

        await loadAllNotifications();
        await loadSimulationMonitor();

    } catch (error) {
        console.error(error);
        setConnectionStatus(false);
        showMessage("Cannot connect to the backend. Check that Spring Boot is running.", true);
    }
}


/* LIVE IOT SIMULATION MONITOR */

async function loadSimulationMonitor() {
    const container = $("simulationMonitor");
    const status = $("simulationStatus");

    if (!container) return;

    if (!tanks.length) {
        container.innerHTML = '<p class="empty-state">Register a tank to view simulation data.</p>';
        if (status) status.textContent = "Waiting";
        return;
    }

    try {
        const results = await Promise.all(
            tanks.map(async tank => {
                try {
                    const data = await request(`/readings/tank/${tank.id}`);
                    if (!Array.isArray(data)) return [];
                    return data
                        .filter(item => item.source === "IOT_SIMULATOR")
                        .map(item => ({ ...item, tankName: tank.tankName }));
                } catch (error) {
                    console.warn(`Could not load readings for tank ${tank.id}:`, error);
                    return [];
                }
            })
        );

        const readings = results.flat().sort(
            (a, b) => new Date(b.recordedAt) - new Date(a.recordedAt)
        );

        if (!readings.length) {
            container.innerHTML = '<p class="empty-state">No simulated readings found. Start the Python IoT simulator to receive new data.</p>';
            if (status) status.textContent = "Waiting for data";
            return;
        }

        const latest = readings[0];
        const ageSeconds = (Date.now() - new Date(latest.recordedAt).getTime()) / 1000;
        const active = Number.isFinite(ageSeconds) && ageSeconds <= 35;

        if (status) {
            status.textContent = active ? "Receiving data" : "Simulator idle";
            status.classList.toggle("simulation-active", active);
        }

        container.innerHTML = `
            <div class="simulation-metrics">
                <div class="simulation-metric">
                    <small>Latest water volume</small>
                    <strong>${format(latest.volumeLitres)} L</strong>
                </div>
                <div class="simulation-metric">
                    <small>Water level</small>
                    <strong>${format(latest.waterPercentage)}%</strong>
                </div>
                <div class="simulation-metric">
                    <small>Sensor height</small>
                    <strong>${format(latest.waterLevelCm)} cm</strong>
                </div>
            </div>
            <div class="simulation-meta">
                <span><strong>Tank:</strong> ${escapeHTML(latest.tankName)}</span>
                <span><strong>Last received:</strong> ${new Date(latest.recordedAt).toLocaleString()}</span>
                <span><strong>Source:</strong> Virtual IoT sensor</span>
            </div>
            <h3 class="simulation-subtitle">Recent Sensor Activity</h3>
            <div class="simulation-activity">
                ${readings.slice(0, 5).map(item => `
                    <div class="simulation-reading">
                        <span class="simulation-reading-dot"></span>
                        <div>
                            <strong>${escapeHTML(item.tankName)}</strong>
                            <small>${new Date(item.recordedAt).toLocaleTimeString()}</small>
                        </div>
                        <span>${format(item.waterLevelCm)} cm · ${format(item.volumeLitres)} L</span>
                    </div>
                `).join("")}
            </div>
        `;
    } catch (error) {
        console.error("Simulation monitor:", error);
        container.innerHTML = '<p class="empty-state">Unable to retrieve simulator readings. Check the backend connection.</p>';
        if (status) status.textContent = "Unavailable";
    }
}
function renderOverview() {
    const count = tanks.length;

    const totalWater = tanks.reduce(
        (sum, tank) => sum + Number(tank.currentVolumeLitres || 0), 0
    );

    const average = count
        ? tanks.reduce((sum, tank) =>
            sum + Number(tank.waterPercentage || 0), 0) / count
        : 0;

    if ($("tankCount")) $("tankCount").textContent = count;
    if ($("totalWater")) $("totalWater").textContent = format(totalWater) + " L";
    if ($("averageLevel")) $("averageLevel").textContent = format(average) + "%";

    const alerts = allNotifications.length;

    if ($("alertCount")) $("alertCount").textContent = alerts;
    if ($("navAlertCount")) $("navAlertCount").textContent = alerts;

    const overview = $("tankOverview");

    if (overview) {
        overview.innerHTML = tanks.length
            ? tanks.map(tank => `
                <div class="tank-overview-item">
                    <strong>${escapeHTML(tank.tankName)}</strong>
                    <span>${format(tank.waterPercentage)}% full</span>
                    <p>${format(tank.currentVolumeLitres)} L available</p>
                </div>
            `).join("")
            : '<p class="empty-state">No tanks registered yet.</p>';
    }

    const recent = $("recentNotifications");

    if (recent) {
        recent.innerHTML = allNotifications.length
            ? allNotifications.slice(0, 5).map(item => `
                <p>
                    <strong>${escapeHTML(item.notificationType)}</strong> —
                    ${escapeHTML(item.message)}
                </p>
            `).join("")
            : '<p class="empty-state">No notifications yet.</p>';
    }
}

function renderTanks() {
    const container = $("tankList");
    if (!container) return;

    if (!tanks.length) {
        container.innerHTML = '<p class="empty-state">No tanks registered yet.</p>';
        return;
    }

    container.innerHTML = `
        <div class="tank-grid">
            ${tanks.map(tank => {
                const percentage = Number(tank.waterPercentage || 0);
                const status = percentage <= 15 ? "critical" :
                    percentage <= 30 ? "warning" : "";

                return `
                    <article class="panel tank-card">
                        <h3>${escapeHTML(tank.tankName)}</h3>
                        <p>${escapeHTML(tank.shape)}</p>
                        <h2>${format(percentage)}%</h2>
                        <p>${format(tank.currentVolumeLitres)} L /
                           ${format(tank.capacityLitres)} L</p>
                        <span class="status ${status}">
                            ${percentage <= 15 ? "Critical" :
                              percentage <= 30 ? "Low Water" : "Normal"}
                        </span>
                        <div class="actions">
                            <button onclick="deleteTank(${Number(tank.id)})"
                                class="danger">Delete Tank</button>
                        </div>
                    </article>
                `;
            }).join("")}
        </div>
    `;
}

function populateTankSelectors() {
    const selectors = [
        "readingTank",
        "historyTank",
        "predictionTank",
        "notificationTank"
    ];

    selectors.forEach(id => {
        const select = $(id);
        if (!select) return;

        const previous = select.value;

        const firstOption = id === "notificationTank"
            ? '<option value="">All Tanks</option>'
            : '<option value="">Select a tank</option>';

        select.innerHTML = firstOption + tanks.map(tank =>
            `<option value="${tank.id}">${escapeHTML(tank.tankName)}</option>`
        ).join("");

        if (previous && tanks.some(tank => String(tank.id) === previous)) {
            select.value = previous;
        }
    });
}

/* TANK REGISTRATION */

function updateTankShapeFields() {
    const shape = $("tankShape")?.value;
    if (!shape) return;

    const cylindrical = shape === "CYLINDRICAL";

    $("diameterField").hidden = !cylindrical;
    $("lengthField").hidden = cylindrical;
    $("widthField").hidden = cylindrical;

    $("tankDiameter").required = cylindrical;
    $("tankLength").required = !cylindrical;
    $("tankWidth").required = !cylindrical;
}

async function registerTank(event) {
    event.preventDefault();

    const shape = $("tankShape").value;

    const data = {
        tankName: $("tankName").value.trim(),
        shape,
        heightCm: Number($("tankHeight").value),
        currentLevelCm: Number($("tankLevel").value)
    };

    if (shape === "CYLINDRICAL") {
        data.diameterCm = Number($("tankDiameter").value);
    } else {
        data.lengthCm = Number($("tankLength").value);
        data.widthCm = Number($("tankWidth").value);
    }

    try {
        await request("/tanks", {
            method: "POST",
            body: JSON.stringify(data)
        });

        event.target.reset();
        updateTankShapeFields();

        showMessage("Tank registered successfully!");
        await loadTanks();

    } catch (error) {
        showMessage("Tank registration failed: " + error.message, true);
    }
}

async function deleteTank(id) {
    if (!confirm("Are you sure you want to delete this tank?")) return;

    try {
        await request(`/tanks/${id}`, { method: "DELETE" });
        showMessage("Tank deleted successfully.");
        await loadTanks();

    } catch (error) {
        showMessage("Could not delete tank: " + error.message, true);
    }
}

/* WATER READINGS */

async function recordReading(event) {
    event.preventDefault();

    const data = {
        tankId: Number($("readingTank").value),
        waterLevelCm: Number($("readingLevel").value),
        source: $("readingSource").value
    };

    try {
        await request("/readings", {
            method: "POST",
            body: JSON.stringify(data)
        });

        event.target.reset();

        showMessage("Water reading recorded successfully!");

        await loadTanks();
        await loadHistory();

    } catch (error) {
        showMessage("Reading failed: " + error.message, true);
    }
}

async function loadHistory() {
    const tankId = $("historyTank")?.value;
    const container = $("readingHistory");

    if (!container) return;

    if (!tankId) {
        container.innerHTML =
            '<p class="empty-state">Select a tank to view history.</p>';
        return;
    }

    try {
        const readings = await request(`/readings/tank/${tankId}`);

        if (!readings.length) {
            container.innerHTML =
                '<p class="empty-state">No readings found.</p>';
            return;
        }

        container.innerHTML = `
            <div class="table-wrap">
                <table>
                    <thead>
                        <tr>
                            <th>Date</th>
                            <th>Level</th>
                            <th>Volume</th>
                            <th>Percentage</th>
                            <th>Source</th>
                        </tr>
                    </thead>
                    <tbody>
                        ${readings.map(item => `
                            <tr>
                                <td>${new Date(item.recordedAt).toLocaleString()}</td>
                                <td>${format(item.waterLevelCm)} cm</td>
                                <td>${format(item.volumeLitres)} L</td>
                                <td>${format(item.waterPercentage)}%</td>
                                <td>${escapeHTML(item.source)}</td>
                            </tr>
                        `).join("")}
                    </tbody>
                </table>
            </div>
        `;

    } catch (error) {
        showMessage("Could not load reading history: " + error.message, true);
    }
}

/* CSV EXPORT */

function exportHistory() {
    const table = $("readingHistory")?.querySelector("table");

    if (!table) {
        showMessage("Load reading history before exporting.", true);
        return;
    }

    const csv = [...table.rows].map(row =>
        [...row.cells].map(cell =>
            `"${cell.textContent.replaceAll('"', '""')}"`
        ).join(",")
    ).join("\n");

    const blob = new Blob([csv], { type: "text/csv;charset=utf-8;" });
    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");

    link.href = url;
    link.download = "water-reading-history.csv";
    link.click();

    URL.revokeObjectURL(url);
}

/* PREDICTIONS */

async function loadPrediction() {
    const tankId = $("predictionTank")?.value;
    const container = $("predictionResult");

    if (!tankId || !container) {
        showMessage("Select a tank first.", true);
        return;
    }

    try {
        const result = await request(`/predictions/tank/${tankId}`);

        container.innerHTML = `
            <div class="metrics">
                <article class="metric-card">
                    <span>Current Water</span>
                    <strong>${format(result.currentVolumeLitres)} L</strong>
                </article>
                <article class="metric-card">
                    <span>Daily Consumption</span>
                    <strong>${format(result.averageDailyConsumptionLitres)} L</strong>
                </article>
                <article class="metric-card">
                    <span>Days Remaining</span>
                    <strong>${format(result.daysRemaining)}</strong>
                </article>
                <article class="metric-card">
                    <span>Risk Level</span>
                    <strong>${escapeHTML(result.shortageRisk || "Unknown")}</strong>
                </article>
            </div>
            <div class="panel">
                <h3>Predicted Depletion Date</h3>
                <p>${escapeHTML(result.estimatedDepletionDate || "Not available")}</p>
            </div>
        `;

    } catch (error) {
        showMessage("Prediction failed: " + error.message, true);
    }
}

/* NOTIFICATIONS */

async function loadAllNotifications() {
    allNotifications = [];

    for (const tank of tanks) {
        try {
            const items = await request(`/notifications/tank/${tank.id}`);
            if (Array.isArray(items)) {
                allNotifications.push(...items);
            }
        } catch (error) {
            console.error("Notification loading error:", error);
        }
    }

    allNotifications.sort((a, b) =>
        new Date(b.createdAt) - new Date(a.createdAt)
    );

    const low = allNotifications.filter(item =>
        item.notificationType === "LOW"
    ).length;

    const critical = allNotifications.filter(item =>
        item.notificationType === "CRITICAL"
    ).length;

    if ($("totalNotifications")) {
        $("totalNotifications").textContent = allNotifications.length;
    }

    if ($("lowNotifications")) {
        $("lowNotifications").textContent = low;
    }

    if ($("criticalNotifications")) {
        $("criticalNotifications").textContent = critical;
    }

    renderOverview();
    renderNotifications();
}

async function loadNotifications() {
    const tankId = $("notificationTank")?.value;

    if (!tankId) {
        renderNotifications(allNotifications);
        return;
    }

    try {
        const items = await request(`/notifications/tank/${tankId}`);
        renderNotifications(items);
    } catch (error) {
        showMessage("Could not load notifications: " + error.message, true);
    }
}

function renderNotifications(items = allNotifications) {
    const container = $("notificationList");
    if (!container) return;

    if (!items.length) {
        container.innerHTML =
            '<p class="empty-state">No notifications found.</p>';
        return;
    }

    container.innerHTML = `
        <div class="table-wrap">
            <table>
                <thead>
                    <tr>
                        <th>Date</th>
                        <th>Type</th>
                        <th>Message</th>
                        <th>Status</th>
                    </tr>
                </thead>
                <tbody>
                    ${items.map(item => `
                        <tr>
                            <td>${new Date(item.createdAt).toLocaleString()}</td>
                            <td>${escapeHTML(item.notificationType)}</td>
                            <td>${escapeHTML(item.message)}</td>
                            <td>${escapeHTML(item.status)}</td>
                        </tr>
                    `).join("")}
                </tbody>
            </table>
        </div>
    `;
}

/* STARTUP */

document.addEventListener("DOMContentLoaded", () => {
    if ($("currentDate")) {
        $("currentDate").textContent =
            new Date().toLocaleDateString(undefined, {
                weekday: "short",
                year: "numeric",
                month: "short",
                day: "numeric"
            });
    }

    document.querySelectorAll("[data-page]").forEach(button => {
        button.addEventListener("click", () =>
            showPage(button.dataset.page)
        );
    });

    document.querySelectorAll("[data-goto]").forEach(button => {
        button.addEventListener("click", () =>
            showPage(button.dataset.goto)
        );
    });

    $("tankForm")?.addEventListener("submit", registerTank);
    $("readingForm")?.addEventListener("submit", recordReading);

    $("tankShape")?.addEventListener("change", updateTankShapeFields);
    $("historyTank")?.addEventListener("change", loadHistory);
    $("predictionTank")?.addEventListener("change", loadPrediction);
    $("notificationTank")?.addEventListener("change", loadNotifications);

    $("loadPrediction")?.addEventListener("click", loadPrediction);
    $("exportHistory")?.addEventListener("click", exportHistory);
    $("refreshBtn")?.addEventListener("click", loadTanks);

    updateTankShapeFields();
    showPage("overview");
    loadTanks();

    setInterval(loadTanks, 30000);
    setInterval(loadSimulationMonitor, 10000);
});
