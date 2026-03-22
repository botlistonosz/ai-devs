document.addEventListener('DOMContentLoaded', () => {
    const toolsList = document.getElementById('tools-list');
    const chatHistory = document.getElementById('chat-history');
    const chatForm = document.getElementById('chat-form');
    const userInput = document.getElementById('user-input');
    const resetBtn = document.getElementById('reset-btn');
    const sendBtn = document.getElementById('send-btn');
    const agentTitle = document.getElementById('agent-title');

    let isWaitingForLLM = false;

    // Load agent config (task name for title)
    fetch('/api/config')
        .then(res => res.json())
        .then(config => {
            if (config.taskName && config.taskName.trim() !== '') {
                const title = config.taskName;
                agentTitle.textContent = title + ' Agent';
                document.title = title + ' Agent';
            }
            // else keep default "AI Agent"
        })
        .catch(err => {
            console.warn('Failed to load config, using default title:', err);
        });

    // Load available tools
    fetch('/api/tools')
        .then(res => res.json())
        .then(tools => {
            toolsList.innerHTML = '';
            tools.forEach(tool => {
                const li = document.createElement('li');
                li.className = 'tool-item';
                li.textContent = tool;
                toolsList.appendChild(li);
            });
        })
        .catch(err => {
            console.error('Failed to load tools:', err);
            toolsList.innerHTML = '<li class="tool-item" style="color: var(--danger-color)">Error loading tools</li>';
        });

    // Handle Reset
    resetBtn.addEventListener('click', () => {
        fetch('/api/chat/reset', { method: 'POST' })
            .then(() => {
                chatHistory.innerHTML = `
                    <div class="message system-msg">
                        <div class="msg-content">Session reset. How can I help you?</div>
                    </div>
                `;
            });
    });

    // Handle Send Message
    chatForm.addEventListener('submit', (e) => {
        e.preventDefault();
        if (isWaitingForLLM) return;

        const text = userInput.value.trim();
        if (!text) return;

        appendMessage('user-msg', text);
        userInput.value = '';
        
        const taskSelect = document.getElementById('task-select');
        const selectedTask = taskSelect ? taskSelect.value : 's1e3';
        const endpoint = selectedTask === 's1e4' ? '/api/s1e4/chat' : '/api/chat';
        
        sendChatRequest(endpoint, { message: text });
    });

    function sendChatRequest(url, body) {
        setLoading(true);

        fetch(url, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(body)
        })
        .then(res => res.json())
        .then(data => {
            setLoading(false);
            handleLlmResponse(data);
        })
        .catch(err => {
            setLoading(false);
            console.error('API Error:', err);
            appendMessage('system-msg', 'Error communicating with the server: ' + err.message);
        });
    }

    function handleLlmResponse(response) {
        if (response.type === 'TEXT') {
            appendMessage('ai-msg', response.textContent);
        } else if (response.type === 'TOOL_CALL') {
            if (response.textContent) {
                appendMessage('ai-msg', response.textContent);
            }
            
            // Render Intercept Cards
            response.toolCalls.forEach(call => {
                renderToolCard(call);
            });
        }
    }

    function renderToolCard(toolCall) {
        const cardId = 'tool-card-' + toolCall.callId;
        const cardHTML = `
            <div id="${cardId}" class="tool-card">
                <div class="tool-card-header">
                    <span class="tool-badge">Execution Request</span>
                    <span class="tool-name">${toolCall.functionName}</span>
                </div>
                <div class="tool-args">${JSON.stringify(toolCall.arguments, null, 2)}</div>
                <div class="tool-actions">
                    <button class="btn-danger reject-btn">Reject</button>
                    <button class="btn-primary approve-btn">Approve & Execute</button>
                </div>
            </div>
        `;

        chatHistory.insertAdjacentHTML('beforeend', cardHTML);
        scrollToBottom();

        const cardElement = document.getElementById(cardId);
        const approveBtn = cardElement.querySelector('.approve-btn');
        const rejectBtn = cardElement.querySelector('.reject-btn');

        // Disable chat input while waiting for decision
        userInput.disabled = true;
        sendBtn.disabled = true;

        const payload = {
            callId: toolCall.callId,
            functionName: toolCall.functionName,
            arguments: toolCall.arguments
        };

        approveBtn.addEventListener('click', () => {
            cardElement.style.opacity = '0.5';
            approveBtn.textContent = 'Executing...';
            approveBtn.disabled = true;
            rejectBtn.disabled = true;
            
            userInput.disabled = false;
            sendBtn.disabled = false;
            
            sendChatRequest('/api/chat/tool/approve', payload);
        });

        rejectBtn.addEventListener('click', () => {
            cardElement.style.opacity = '0.5';
            rejectBtn.textContent = 'Rejected';
            approveBtn.disabled = true;
            rejectBtn.disabled = true;
            
            userInput.disabled = false;
            sendBtn.disabled = false;

            sendChatRequest('/api/chat/tool/reject', payload);
        });
    }

    function appendMessage(cssClass, text) {
        const msgDiv = document.createElement('div');
        msgDiv.className = `message ${cssClass}`;
        msgDiv.textContent = text;
        chatHistory.appendChild(msgDiv);
        scrollToBottom();
    }

    function setLoading(isLoading) {
        isWaitingForLLM = isLoading;
        if (isLoading) {
            const loadingDiv = document.createElement('div');
            loadingDiv.id = 'loading-indicator';
            loadingDiv.className = 'loading-indicator';
            loadingDiv.textContent = 'Agent is thinking...';
            chatHistory.appendChild(loadingDiv);
            scrollToBottom();
        } else {
            const loadingDiv = document.getElementById('loading-indicator');
            if (loadingDiv) loadingDiv.remove();
        }
    }

    function scrollToBottom() {
        chatHistory.scrollTop = chatHistory.scrollHeight;
    }
});
