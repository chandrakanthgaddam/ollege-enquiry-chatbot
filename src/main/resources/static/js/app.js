(() => {
    const SESSION_STORAGE_KEY = 'aits_chatbot_session_id';

    function getOrCreateSessionId() {
        let id = localStorage.getItem(SESSION_STORAGE_KEY);
        if (!id) {
            id = 'sess-' + Math.random().toString(36).substring(2, 10) + '-' + Date.now();
            localStorage.setItem(SESSION_STORAGE_KEY, id);
        }
        return id;
    }

    let sessionId = getOrCreateSessionId();

    const chatMessages = document.getElementById('chatMessages');
    const chatForm = document.getElementById('chatForm');
    const messageInput = document.getElementById('messageInput');
    const sendBtn = document.getElementById('sendBtn');
    const typingIndicator = document.getElementById('typingIndicator');
    const suggestionsBar = document.getElementById('suggestionsBar');
    const aiStatusBadge = document.getElementById('aiStatusBadge');
    const clearChatBtn = document.getElementById('clearChatBtn');

    const enquiryForm = document.getElementById('enquiryForm');
    const enquiryAlert = document.getElementById('enquiryAlert');
    const kbModal = document.getElementById('kbModal');
    const kbList = document.getElementById('kbList');
    const kbSearchInput = document.getElementById('kbSearchInput');
    const addFaqForm = document.getElementById('addFaqForm');

    async function loadStatus() {
        try {
            const res = await fetch('/api/status');
            if (!res.ok) return;
            const data = await res.json();

            document.getElementById('collegeNameTitle').textContent = data.collegeName;
            document.getElementById('helplineText').textContent = data.helpline;
            document.getElementById('emailText').textContent = data.email;

            if (data.geminiConfigured) {
                aiStatusBadge.innerHTML = `<span class="status-dot bg-success"></span> Gemini AI (${escapeHtml(data.geminiModel)})`;
            } else {
                aiStatusBadge.innerHTML = `<span class="status-dot bg-info"></span> MySQL Knowledge Base Mode`;
                aiStatusBadge.title = 'Set GEMINI_API_KEY environment variable to enable live Google Gemini AI responses';
            }
        } catch (err) {
            aiStatusBadge.innerHTML = `<span class="status-dot bg-danger"></span> Offline`;
        }
    }

    async function loadHistory() {
        try {
            const res = await fetch(`/api/chat/history/${encodeURIComponent(sessionId)}`);
            if (!res.ok) {
                renderWelcome();
                return;
            }
            const messages = await res.json();
            chatMessages.innerHTML = '';
            if (!messages || messages.length === 0) {
                renderWelcome();
            } else {
                messages.forEach(msg => {
                    appendMessage(msg.role === 'USER' ? 'user' : 'bot', msg.content, msg.source, msg.createdAt);
                });
            }
        } catch (err) {
            renderWelcome();
        }
    }

    function renderWelcome() {
        chatMessages.innerHTML = `
            <div class="text-center py-4 px-2">
                <div class="bot-avatar rounded-circle text-white d-inline-flex align-items-center justify-content-center mb-3 shadow-sm" style="width: 58px; height: 58px;">
                    <i class="bi bi-mortarboard-fill fs-4"></i>
                </div>
                <h5 class="fw-bold text-dark">Welcome to AITS Admissions Assistant</h5>
                <p class="text-muted mx-auto mb-4" style="max-width: 520px;">
                    Ask anything about undergraduate &amp; postgraduate courses, fee structure, eligibility, scholarships, campus hostels, or placements.
                </p>
                <div class="row g-2 justify-content-center mx-auto" style="max-width: 660px;">
                    <div class="col-sm-6">
                        <button type="button" class="btn btn-white border bg-white w-100 text-start p-3 rounded-3 shadow-sm starter-prompt" data-question="What are the B.Tech fees and scholarships available?">
                            <div class="fw-semibold text-primary small">Fees &amp; Scholarships</div>
                            <div class="text-muted small">Check annual tuition &amp; merit waivers</div>
                        </button>
                    </div>
                    <div class="col-sm-6">
                        <button type="button" class="btn btn-white border bg-white w-100 text-start p-3 rounded-3 shadow-sm starter-prompt" data-question="Tell me about campus placements and top recruiters.">
                            <div class="fw-semibold text-success small">Placements &amp; Packages</div>
                            <div class="text-muted small">View highest CTC &amp; recruiting companies</div>
                        </button>
                    </div>
                </div>
            </div>
        `;

        chatMessages.querySelectorAll('.starter-prompt').forEach(btn => {
            btn.addEventListener('click', () => sendQuestion(btn.dataset.question));
        });
    }

    function appendMessage(role, content, source = '', timestamp = null) {
        const welcomeNode = chatMessages.querySelector('.text-center');
        if (welcomeNode) {
            chatMessages.innerHTML = '';
        }

        const row = document.createElement('div');
        row.className = `msg-row ${role}`;

        const bubble = document.createElement('div');
        bubble.className = 'msg-bubble';

        const bodyHtml = role === 'bot' ? formatBotText(content) : escapeHtml(content);
        const timeStr = timestamp
            ? new Date(timestamp).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
            : new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });

        let sourceTag = '';
        if (role === 'bot' && source) {
            sourceTag = source === 'GEMINI_AI'
                ? '<span class="badge bg-primary-subtle text-primary me-2">Gemini AI</span>'
                : '<span class="badge bg-secondary-subtle text-secondary me-2">MySQL KB</span>';
        }

        bubble.innerHTML = `
            <div>${bodyHtml}</div>
            <div class="msg-meta d-flex align-items-center justify-content-between">
                <span>${sourceTag}${timeStr}</span>
            </div>
        `;

        row.appendChild(bubble);
        chatMessages.appendChild(row);
        chatMessages.scrollTop = chatMessages.scrollHeight;
    }

    function formatBotText(text) {
        let html = escapeHtml(text);
        html = html.replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>');
        html = html.replace(/^\s*[-*]\s+(.+)$/gm, '<li>$1</li>');
        html = html.replace(/(<li>.*<\/li>)/gs, '<ul class="mb-2 ps-3">$1</ul>');
        html = html.replace(/\n/g, '<br>');
        return html;
    }

    function escapeHtml(str) {
        const div = document.createElement('div');
        div.textContent = str ?? '';
        return div.innerHTML;
    }

    function renderSuggestions(suggestions) {
        suggestionsBar.innerHTML = '';
        if (!suggestions || suggestions.length === 0) return;

        suggestions.forEach(q => {
            const btn = document.createElement('button');
            btn.type = 'button';
            btn.className = 'suggestion-chip';
            btn.textContent = q;
            btn.addEventListener('click', () => sendQuestion(q));
            suggestionsBar.appendChild(btn);
        });
    }

    async function sendQuestion(text) {
        const trimmed = text.trim();
        if (!trimmed) return;

        appendMessage('user', trimmed);
        messageInput.value = '';
        suggestionsBar.innerHTML = '';
        typingIndicator.classList.remove('d-none');
        sendBtn.disabled = true;

        try {
            const res = await fetch('/api/chat', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ sessionId, message: trimmed })
            });

            if (!res.ok) {
                throw new Error('Request failed');
            }
            const data = await res.json();
            appendMessage('bot', data.reply, data.source, data.timestamp);
            renderSuggestions(data.suggestedQuestions);
        } catch (err) {
            appendMessage('bot', 'Sorry, I encountered a connection issue while reaching the server. Please try again.', 'SYSTEM');
        } finally {
            typingIndicator.classList.add('d-none');
            sendBtn.disabled = false;
            messageInput.focus();
        }
    }

    chatForm.addEventListener('submit', e => {
        e.preventDefault();
        sendQuestion(messageInput.value);
    });

    document.querySelectorAll('.topic-btn').forEach(btn => {
        btn.addEventListener('click', () => sendQuestion(btn.dataset.question));
    });

    clearChatBtn.addEventListener('click', async () => {
        await fetch(`/api/chat/history/${encodeURIComponent(sessionId)}`, { method: 'DELETE' });
        suggestionsBar.innerHTML = '';
        renderWelcome();
    });

    enquiryForm.addEventListener('submit', async e => {
        e.preventDefault();
        enquiryAlert.className = 'alert d-none';

        const payload = {
            studentName: document.getElementById('eqName').value,
            email: document.getElementById('eqEmail').value,
            phone: document.getElementById('eqPhone').value,
            courseInterest: document.getElementById('eqCourse').value,
            message: document.getElementById('eqMessage').value
        };

        try {
            const res = await fetch('/api/enquiries', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });

            if (!res.ok) {
                const errData = await res.json().catch(() => ({}));
                throw new Error(errData.error || 'Please check all fields and try again.');
            }

            const ticket = await res.json();
            enquiryAlert.className = 'alert alert-success';
            enquiryAlert.textContent = `Enquiry #${ticket.id} submitted successfully! Our admissions counselor will contact you shortly.`;
            enquiryForm.reset();
        } catch (err) {
            enquiryAlert.className = 'alert alert-danger';
            enquiryAlert.textContent = err.message;
        }
    });

    async function loadFaqs(query = '') {
        const url = query ? `/api/faqs?q=${encodeURIComponent(query)}` : '/api/faqs';
        const res = await fetch(url);
        const faqs = await res.json();

        kbList.innerHTML = '';
        if (faqs.length === 0) {
            kbList.innerHTML = '<div class="text-muted text-center py-3">No matching FAQs found.</div>';
            return;
        }

        faqs.forEach(faq => {
            const item = document.createElement('div');
            item.className = 'card border bg-light-subtle';
            item.innerHTML = `
                <div class="card-body py-2 px-3">
                    <div class="d-flex justify-content-between align-items-center mb-1">
                        <span class="badge bg-primary-subtle text-primary">${escapeHtml(faq.category)}</span>
                        <button type="button" class="btn btn-link btn-sm p-0 text-decoration-none ask-kb-btn">Ask in Chat</button>
                    </div>
                    <div class="fw-semibold small">${escapeHtml(faq.question)}</div>
                    <div class="text-muted small mt-1">${escapeHtml(faq.answer)}</div>
                </div>
            `;
            item.querySelector('.ask-kb-btn').addEventListener('click', () => {
                bootstrap.Modal.getInstance(kbModal).hide();
                sendQuestion(faq.question);
            });
            kbList.appendChild(item);
        });
    }

    kbModal.addEventListener('show.bs.modal', () => loadFaqs(kbSearchInput.value));
    kbSearchInput.addEventListener('input', e => loadFaqs(e.target.value));

    addFaqForm.addEventListener('submit', async e => {
        e.preventDefault();
        const payload = {
            category: document.getElementById('faqCategory').value,
            keywords: document.getElementById('faqKeywords').value,
            question: document.getElementById('faqQuestion').value,
            answer: document.getElementById('faqAnswer').value
        };

        const res = await fetch('/api/faqs', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        if (res.ok) {
            addFaqForm.reset();
            loadFaqs(kbSearchInput.value);
        }
    });

    loadStatus();
    loadHistory();
})();
