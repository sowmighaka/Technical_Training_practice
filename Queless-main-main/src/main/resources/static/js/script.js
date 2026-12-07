/* ── QueueLess — script.js ─────────────────────────────────────────────────── */

/* ── Toast notifications ────────────────────────────────────────────────────── */
function ensureToastContainer() {
    let c = document.getElementById('toast-container');
    if (!c) { c = document.createElement('div'); c.id = 'toast-container'; document.body.appendChild(c); }
    return c;
}

function showToast(title, msg, type = 'info', duration = 6000) {
    const icons = { success: '✅', error: '❌', warning: '⚠️', info: 'ℹ️' };
    const container = ensureToastContainer();
    const t = document.createElement('div');
    t.className = 'toast toast-' + type;
    t.innerHTML = `
        <span class="toast-icon">${icons[type] || icons.info}</span>
        <div class="toast-body">
            <div class="toast-title">${title}</div>
            ${msg ? `<div class="toast-msg">${msg}</div>` : ''}
        </div>
        <button class="toast-close" onclick="this.closest('.toast').remove()">✕</button>`;
    container.appendChild(t);
    setTimeout(() => {
        t.style.animation = 'slideOut .3s ease-in forwards';
        setTimeout(() => t.remove(), 300);
    }, duration);
}

/* ── Animated counter ───────────────────────────────────────────────────────── */
function animateCount(el, newVal) {
    if (!el) return;
    el.classList.add('count-update');
    el.textContent = parseInt(newVal) || 0;
    setTimeout(() => el.classList.remove('count-update'), 300);
}

/* ── SSE subscription ───────────────────────────────────────────────────────── */
const _sseConnections = {};

function subscribeToQueue(queueId) {
    if (!queueId || !window.EventSource) return;
    if (_sseConnections[queueId]) return;

    const source = new EventSource('/api/sse/queue/' + queueId);
    _sseConnections[queueId] = source;

    source.addEventListener('queue-update', function (e) {
        try { handleQueueUpdate(JSON.parse(e.data)); } catch (_) {}
    });

    source.onerror = function () {
        source.close();
        delete _sseConnections[queueId];
        setTimeout(() => subscribeToQueue(queueId), 5000);
    };
}

function handleQueueUpdate(data) {
    // Update "Now Serving" token display
    const servingEl = document.getElementById('now-serving-' + data.queueId);
    if (servingEl && data.tokenDisplay) {
        servingEl.textContent = data.tokenDisplay;
        servingEl.classList.add('token-flash');
        setTimeout(() => servingEl.classList.remove('token-flash'), 1200);
    }

    // Update waiting count
    const waitingEl = document.getElementById('waiting-count-' + data.queueId);
    if (waitingEl) animateCount(waitingEl, data.waitingCount);

    // Update est. wait time
    const estEl = document.getElementById('est-wait-' + data.queueId);
    if (estEl && data.estWaitMinutes !== undefined) {
        estEl.textContent = data.estWaitMinutes + ' min';
    }

    // Refresh waiting list on staff counter page (div-based rows, not table)
    if (data.eventType === 'TOKEN_CALLED' || data.eventType === 'TOKEN_COMPLETED' || data.eventType === 'TOKEN_NO_SHOW') {
        const container = document.querySelector('#waiting-list-container[data-queue-id="' + data.queueId + '"]');
        if (container) refreshWaitingList(data.queueId);
    }

    // Queue state toasts
    if (data.eventType === 'QUEUE_PAUSED')  showToast('Queue Paused', 'The queue has been temporarily paused.', 'warning');
    if (data.eventType === 'QUEUE_CLOSED')  showToast('Queue Closed', 'The queue has been closed for today.', 'error');
    if (data.eventType === 'QUEUE_RESUMED') showToast('Queue Resumed', 'The queue is now open again!', 'success');

    // My turn alert — matches data-my-token attribute on the token display element
    if (data.eventType === 'TOKEN_CALLED') {
        document.querySelectorAll('[data-my-token]').forEach(el => {
            if (String(el.dataset.queueId) === String(data.queueId) && el.dataset.myToken === data.tokenDisplay) {
                showToast('🎉 Your Turn!', 'Token ' + data.tokenDisplay + ' — please proceed to the counter.', 'success', 12000);
                el.classList.add('token-flash');
            }
        });
    }
}

/* ── Refresh waiting list via fetch (staff counter page) ────────────────────── */
function refreshWaitingList(queueId) {
    fetch('/staff/counter?queueId=' + queueId, { headers: { 'X-Requested-With': 'XMLHttpRequest' } })
        .then(r => r.text())
        .then(html => {
            const parser = new DOMParser();
            const doc = parser.parseFromString(html, 'text/html');
            const newContainer = doc.querySelector('#waiting-list-container');
            const oldContainer = document.querySelector('#waiting-list-container');
            if (newContainer && oldContainer) {
                oldContainer.innerHTML = newContainer.innerHTML;
            }
        }).catch(() => {});
}

/* ── Mark all notifications read ───────────────────────────────────────────── */
function markAllRead(btn) {
    const csrf = document.querySelector('meta[name="_csrf"]');
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]');
    const headers = { 'Content-Type': 'application/json' };
    if (csrf && csrfHeader) headers[csrfHeader.content] = csrf.content;

    fetch('/api/notifications/mark-read', { method: 'POST', headers })
        .then(r => r.json())
        .then(() => {
            const section = btn.closest('section');
            if (section) section.remove();
            const badge = document.getElementById('notif-badge');
            if (badge) { badge.textContent = '0'; badge.style.display = 'none'; }
        }).catch(() => {});
}

/* ── Notification polling ───────────────────────────────────────────────────── */
function startNotificationPolling() {
    const badge = document.getElementById('notif-badge');
    if (!badge) return;
    function poll() {
        fetch('/api/notifications/count')
            .then(r => r.json())
            .then(d => {
                badge.textContent = d.count;
                badge.style.display = d.count > 0 ? 'inline-block' : 'none';
            }).catch(() => {});
    }
    poll();
    setInterval(poll, 30000);
}

/* ── Live clock ─────────────────────────────────────────────────────────────── */
function startLiveClock() {
    const el = document.getElementById('live-clock');
    if (!el) return;
    function tick() {
        const now = new Date();
        el.textContent = now.toLocaleTimeString('en-IN', { hour: '2-digit', minute: '2-digit', second: '2-digit' });
    }
    tick();
    setInterval(tick, 1000);
}

/* ── Auto-dismiss flash alerts ──────────────────────────────────────────────── */
function autoDismissAlerts() {
    document.querySelectorAll('.alert').forEach(el => {
        setTimeout(() => {
            el.style.transition = 'opacity .5s';
            el.style.opacity = '0';
            setTimeout(() => el.remove(), 500);
        }, 5000);
    });
}

/* ── Init ───────────────────────────────────────────────────────────────────── */
document.addEventListener('DOMContentLoaded', function () {
    document.querySelectorAll('[data-queue-id]').forEach(el => subscribeToQueue(el.dataset.queueId));
    startNotificationPolling();
    autoDismissAlerts();
    startLiveClock();
});
