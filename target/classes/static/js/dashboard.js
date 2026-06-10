const SERVERS = [1, 2, 3, 4];
const SERVER_COLORS = {
    1: '#4a9eff',
    2: '#34d399',
    3: '#fb923c',
    4: '#a78bfa'
};
const REFRESH_INTERVAL = 15000; // 15 seconds

let refreshTimer = null;

// ========== Initialize ==========
document.addEventListener('DOMContentLoaded', () => {
    renderSkeletons();
    refreshAll();
    refreshTimer = setInterval(refreshAll, REFRESH_INTERVAL);
});

// ========== Fetch & Render ==========
async function refreshAll() {
    const statusBadge = document.getElementById('globalStatus');
    statusBadge.textContent = 'Refreshing...';
    statusBadge.className = 'status-badge';

    let onlineCount = 0;

    const promises = SERVERS.map(async (id) => {
        try {
            const res = await fetch(`/api/dashboard/server/${id}`);
            if (!res.ok) throw new Error(`HTTP ${res.status}`);
            const data = await res.json();
            const isOnline = data.info && Object.keys(data.info).length > 0;
            if (isOnline) onlineCount++;
            renderServerCard(id, data, isOnline);
        } catch (err) {
            renderServerError(id, err.message);
        }
    });

    await Promise.all(promises);

    if (onlineCount === 4) {
        statusBadge.textContent = `All Online (${onlineCount}/4)`;
        statusBadge.className = 'status-badge online';
    } else if (onlineCount > 0) {
        statusBadge.textContent = `Partial (${onlineCount}/4)`;
        statusBadge.className = 'status-badge';
    } else {
        statusBadge.textContent = 'All Offline';
        statusBadge.className = 'status-badge error';
    }
}

// ========== Skeleton Loading ==========
function renderSkeletons() {
    const grid = document.getElementById('serverGrid');
    grid.innerHTML = SERVERS.map(id => `
        <div class="server-card" id="server-${id}">
            <div class="card-header">
                <span class="server-name">
                    <span class="server-dot loading"></span>
                    Servidor ${id}
                </span>
                <span class="server-id" style="background: ${SERVER_COLORS[id]}20; color: ${SERVER_COLORS[id]}">
                    Node ${id}
                </span>
            </div>
            <div class="card-body">
                <div class="card-loading">
                    <div class="spinner"></div>
                    <span style="color: var(--text-muted); font-size: 0.85rem;">Loading...</span>
                </div>
            </div>
        </div>
    `).join('');
}

// ========== Render Server Card ==========
function renderServerCard(id, data, isOnline) {
    const card = document.getElementById(`server-${id}`);
    if (!card) return;

    const info = data.info || {};
    const registered = data.registeredUsers || [];
    const active = data.activeUsers || [];
    const messages = data.messages || [];
    const documents = data.documents || [];

    const dotClass = isOnline ? 'online' : 'offline';
    const color = SERVER_COLORS[id];

    card.innerHTML = `
        <div class="card-header">
            <span class="server-name">
                <span class="server-dot ${dotClass}"></span>
                Servidor ${id}
            </span>
            <span class="server-id" style="background: ${color}20; color: ${color}">
                ${info.nodeId || 'N/A'}
            </span>
        </div>
        <div class="card-body">
            ${isOnline ? renderOnlineContent(id, info, registered, active, messages, documents) : renderOfflineContent()}
        </div>
    `;
}

function renderOnlineContent(id, info, registered, active, messages, documents) {
    return `
        <div class="info-grid">
            <div class="info-item">
                <div class="label">Host</div>
                <div class="value">${info.host || 'localhost'}</div>
            </div>
            <div class="info-item">
                <div class="label">Port</div>
                <div class="value">${info.port || '—'}</div>
            </div>
            <div class="info-item">
                <div class="label">Max Connections</div>
                <div class="value">${info.maxConnections || '—'}</div>
            </div>
            <div class="info-item">
                <div class="label">Cluster Port</div>
                <div class="value">${info.clusterPort || '—'}</div>
            </div>
        </div>

        <div class="stats-row">
            <div class="stat-pill users">
                <span class="stat-value">${registered.length}</span>
                <span class="stat-label">Registered</span>
            </div>
            <div class="stat-pill active">
                <span class="stat-value">${active.length}</span>
                <span class="stat-label">Active</span>
            </div>
            <div class="stat-pill messages">
                <span class="stat-value">${messages.length}</span>
                <span class="stat-label">Messages</span>
            </div>
            <div class="stat-pill documents">
                <span class="stat-value">${documents.length}</span>
                <span class="stat-label">Documents</span>
            </div>
        </div>

        ${renderDataSection(`users-${id}`, 'Registered Users', registered, renderUser)}
        ${renderDataSection(`active-${id}`, 'Active Users', active, renderUser)}
        ${renderDataSection(`msgs-${id}`, 'Messages', messages, renderMessage)}
        ${renderDataSection(`docs-${id}`, 'Documents', documents, renderDocument)}
    `;
}

function renderOfflineContent() {
    return `
        <div class="card-error">
            <svg width="40" height="40" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                <circle cx="12" cy="12" r="10"/>
                <line x1="15" y1="9" x2="9" y2="15"/>
                <line x1="9" y1="9" x2="15" y2="15"/>
            </svg>
            <p>Server is offline or unreachable</p>
        </div>
    `;
}

// ========== Data Sections ==========
function renderDataSection(sectionId, title, items, renderFn) {
    if (!items || items.length === 0) {
        return `
            <div class="data-section">
                <div class="data-section-header" onclick="toggleSection('${sectionId}')">
                    <h3>${title} (0)</h3>
                    <span class="toggle-icon" id="icon-${sectionId}">▼</span>
                </div>
                <div class="data-list" id="${sectionId}" style="display:none;">
                    <div class="empty-state">No data available</div>
                </div>
            </div>
        `;
    }

    const rows = items.map(renderFn).join('');
    return `
        <div class="data-section">
            <div class="data-section-header" onclick="toggleSection('${sectionId}')">
                <h3>${title} (${items.length})</h3>
                <span class="toggle-icon" id="icon-${sectionId}">▼</span>
            </div>
            <div class="data-list" id="${sectionId}" style="display:none;">
                ${rows}
            </div>
        </div>
    `;
}

function toggleSection(sectionId) {
    const section = document.getElementById(sectionId);
    const icon = document.getElementById(`icon-${sectionId}`);
    if (!section) return;

    const isHidden = section.style.display === 'none';
    section.style.display = isHidden ? 'block' : 'none';
    if (icon) icon.classList.toggle('open', isHidden);
}

// ========== Item Renderers ==========
function renderUser(user) {
    if (typeof user === 'string') {
        return `<div class="data-row"><span class="row-label">${escapeHtml(user)}</span></div>`;
    }
    const name = user.username || user.nombre || user.name || JSON.stringify(user);
    return `<div class="data-row"><span class="row-label">${escapeHtml(String(name))}</span></div>`;
}

function renderMessage(msg) {
    if (typeof msg === 'string') {
        return `<div class="data-row">${escapeHtml(msg)}</div>`;
    }
    const from = msg.from || msg.sender || msg.de || '';
    const content = msg.content || msg.mensaje || msg.message || '';
    return `<div class="data-row">
        <span class="row-label">${escapeHtml(String(from))}</span>: ${escapeHtml(String(content))}
    </div>`;
}

function renderDocument(doc) {
    if (typeof doc === 'string') {
        return `<div class="data-row">${escapeHtml(doc)}</div>`;
    }
    const name = doc.name || doc.nombre || doc.fileName || doc.id || JSON.stringify(doc);
    return `<div class="data-row"><span class="row-label">${escapeHtml(String(name))}</span></div>`;
}

// ========== Error ==========
function renderServerError(id, message) {
    const card = document.getElementById(`server-${id}`);
    if (!card) return;

    card.innerHTML = `
        <div class="card-header">
            <span class="server-name">
                <span class="server-dot offline"></span>
                Servidor ${id}
            </span>
            <span class="server-id" style="background: ${SERVER_COLORS[id]}20; color: ${SERVER_COLORS[id]}">
                Node ${id}
            </span>
        </div>
        <div class="card-body">
            <div class="card-error">
                <svg width="40" height="40" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                    <path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"/>
                    <line x1="12" y1="9" x2="12" y2="13"/>
                    <line x1="12" y1="17" x2="12.01" y2="17"/>
                </svg>
                <p>${escapeHtml(message)}</p>
            </div>
        </div>
    `;
}

// ========== Utils ==========
function escapeHtml(str) {
    const div = document.createElement('div');
    div.textContent = str;
    return div.innerHTML;
}
