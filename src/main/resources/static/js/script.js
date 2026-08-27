/**
 * 艾瑞智能商城 —— 客服聊天窗口前端逻辑
 *
 * 通信方式：fetch POST /ai/agent/chat
 * 请求格式：{ "message": "用户输入的问题" }
 * 响应格式：{ "response": "AI 回答" }
 */

// ========== DOM 元素获取 ==========
const chatContainer = document.getElementById('chat-container');
const chatBody = document.getElementById('chat-body');
const messageInput = document.getElementById('message-input');
const sendButton = document.getElementById('send-button');
const closeChatButton = document.getElementById('close-chat');
const customerServiceIcon = document.getElementById('customer-service-icon');

// ========== 页面加载 ==========
window.addEventListener('DOMContentLoaded', function () {
    // 显示初始欢迎消息
    addMessage('agent', '你好！我是艾瑞智能客服小艾，有什么可以帮助你的吗？');
});

// ========== 事件绑定 ==========

// 客服图标点击 —— 切换聊天窗口
customerServiceIcon.addEventListener('click', function () {
    chatContainer.classList.toggle('open');
    if (chatContainer.classList.contains('open')) {
        messageInput.focus();
    }
});

// 关闭按钮
closeChatButton.addEventListener('click', function () {
    chatContainer.classList.remove('open');
});

// 发送按钮
sendButton.addEventListener('click', sendMessage);

// 回车发送
messageInput.addEventListener('keypress', function (e) {
    if (e.key === 'Enter') {
        sendMessage();
    }
});

// ========== 核心函数 ==========

/**
 * 发送消息到后台 AI
 */
function sendMessage() {
    const message = messageInput.value.trim();
    if (!message) return;

    // 显示用户消息
    addMessage('user', message);
    messageInput.value = '';
    sendButton.disabled = true;
    sendButton.textContent = '...';

    // 调用后台 AI 接口
    fetch('/ai/agent/chat', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ message: message })
    })
        .then(response => response.json())
        .then(data => {
            // 兼容统一响应 R 结构（dataMap.response）与旧结构（response）
            const answer = (data.dataMap && data.dataMap.response) || data.response;
            addMessage('agent', answer || '抱歉，暂时无法回答您的问题。');
        })
        .catch(error => {
            console.error('AI 请求失败:', error);
            addMessage('agent', '抱歉，网络请求失败，请稍后再试。');
        })
        .finally(() => {
            sendButton.disabled = false;
            sendButton.textContent = '发送';
        });
}

/**
 * 向聊天区域中添加消息
 *
 * @param {string} sender  - 发送者：'user' 或 'agent'
 * @param {string} content - 消息内容（文本）
 */
function addMessage(sender, content) {
    const messageDiv = document.createElement('div');
    messageDiv.className = 'message ' + (sender === 'user' ? 'user-message' : 'agent-message');
    messageDiv.textContent = content;
    chatBody.appendChild(messageDiv);
    // 自动滚动到最新消息
    chatBody.scrollTop = chatBody.scrollHeight;
}
