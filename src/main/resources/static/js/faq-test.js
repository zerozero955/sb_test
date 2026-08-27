/**
 * 智能企业知识助手 · 测试控制台前端逻辑
 *
 * 后端接口（统一响应结构 R：{ code, msg, dataMap }，code=200 表示成功）：
 *   - GET  /getFaqByPage/{page}/{size}?categoryId=&keyword=   分页查询 FAQ
 *   - POST /add                  新增 FAQ（JSON Body）
 *   - POST /update               更新 FAQ（JSON Body，需带 id）
 *   - GET  /deleteFaq?faqId=xxx  删除 FAQ
 *   - GET  /syncToMilvus         全量同步 MySQL → Milvus
 *   - POST /ai/agent/chat         AI 对话（请求 {"message":"..."}，回答在 dataMap.response）
 */

// ========== DOM 元素获取 ==========
// 对话区
const chatBody = document.getElementById('chat-body');
const messageInput = document.getElementById('message-input');
const sendButton = document.getElementById('send-button');

// FAQ 管理区
const categoryFilter = document.getElementById('category-filter');
const keywordInput = document.getElementById('keyword-input');
const searchButton = document.getElementById('search-button');
const syncButton = document.getElementById('sync-button');

// 表单
const formTitle = document.getElementById('form-title');
const faqIdInput = document.getElementById('faq-id');
const faqQuestionInput = document.getElementById('faq-question');
const faqAnswerInput = document.getElementById('faq-answer');
const faqCategorySelect = document.getElementById('faq-category');
const faqStatusSelect = document.getElementById('faq-status');
const saveButton = document.getElementById('save-button');
const resetButton = document.getElementById('reset-button');

// 表格与分页
const faqTableBody = document.getElementById('faq-table-body');
const tableEmpty = document.getElementById('table-empty');
const pageInfo = document.getElementById('page-info');
const prevButton = document.getElementById('prev-button');
const nextButton = document.getElementById('next-button');

// ========== 分页状态 ==========
const PAGE_SIZE = 10;
let currentPage = 1;
let totalCount = 0;

// ========== 分类映射 ==========
const CATEGORY_MAP = { 1: '订单', 2: '支付', 3: '商品', 4: '账户', 5: '其他' };

// ========== 页面加载 ==========
window.addEventListener('DOMContentLoaded', function () {
    addMessage('agent', '你好！我是智能企业知识助手，可测试 FAQ 问答（RAG 检索增强）。输入问题试试吧。');
    loadFaqs(1);
});

// ========== 事件绑定 ==========
sendButton.addEventListener('click', sendMessage);
messageInput.addEventListener('keypress', function (e) {
    if (e.key === 'Enter') sendMessage();
});
searchButton.addEventListener('click', function () { loadFaqs(1); });
categoryFilter.addEventListener('change', function () { loadFaqs(1); });
syncButton.addEventListener('click', syncToMilvus);
saveButton.addEventListener('click', saveFaq);
resetButton.addEventListener('click', resetForm);
prevButton.addEventListener('click', function () {
    if (currentPage > 1) loadFaqs(currentPage - 1);
});
nextButton.addEventListener('click', function () {
    if (currentPage < totalPages()) loadFaqs(currentPage + 1);
});

// ========== AI 对话测试 ==========

/**
 * 发送消息到 /ai/agent/chat 并展示 AI 回答
 */
function sendMessage() {
    const message = messageInput.value.trim();
    if (!message) return;

    addMessage('user', message);
    messageInput.value = '';
    sendButton.disabled = true;
    sendButton.textContent = '思考中...';

    fetch('/ai/agent/chat', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ message: message })
    })
        .then(response => response.json())
        .then(data => {
            if (data.code !== 200) {
                // 业务错误（如敏感词拦截、参数错误），直接展示 msg
                addMessage('agent', '[业务错误 code=' + data.code + '] ' + (data.msg || '未知错误'));
                return;
            }
            // 兼容 dataMap.response（R 结构）与 data.response
            const answer = (data.dataMap && data.dataMap.response) || data.response;
            addMessage('agent', answer || '抱歉，暂时无法回答您的问题。');
        })
        .catch(error => {
            console.error('AI 请求失败:', error);
            addMessage('agent', '抱歉，网络请求失败，请检查后端服务是否启动。');
        })
        .finally(() => {
            sendButton.disabled = false;
            sendButton.textContent = '发送';
        });
}

/**
 * 向对话区域追加一条消息
 *
 * @param {string} sender  - 'user' 或 'agent'
 * @param {string} content - 消息内容
 */
function addMessage(sender, content) {
    const div = document.createElement('div');
    div.className = 'message ' + (sender === 'user' ? 'user-message' : 'agent-message');
    div.textContent = content;
    chatBody.appendChild(div);
    chatBody.scrollTop = chatBody.scrollHeight;
}

// ========== FAQ 分页查询 ==========

/**
 * 加载指定页的 FAQ 列表
 *
 * @param {number} page 页码（从 1 开始）
 */
function loadFaqs(page) {
    const categoryId = categoryFilter.value;
    const keyword = keywordInput.value.trim();

    let url = '/getFaqByPage/' + page + '/' + PAGE_SIZE;
    const params = [];
    if (categoryId) params.push('categoryId=' + categoryId);
    if (keyword) params.push('keyword=' + encodeURIComponent(keyword));
    if (params.length) url += '?' + params.join('&');

    fetch(url)
        .then(response => response.json())
        .then(data => {
            if (data.code !== 200) {
                alert('查询失败：' + (data.msg || '未知错误'));
                return;
            }
            const list = (data.dataMap && data.dataMap.data) || [];
            totalCount = (data.dataMap && data.dataMap.total) || 0;
            currentPage = page;
            renderTable(list);
            renderPagination();
        })
        .catch(error => {
            console.error('FAQ 查询失败:', error);
            alert('FAQ 查询失败，请检查后端服务是否启动。');
        });
}

/**
 * 渲染 FAQ 数据表格
 *
 * @param {Array} list FAQ 列表
 */
function renderTable(list) {
    faqTableBody.innerHTML = '';
    tableEmpty.style.display = list.length ? 'none' : 'block';

    list.forEach(function (faq) {
        const tr = document.createElement('tr');

        // ID
        const tdId = document.createElement('td');
        tdId.textContent = faq.id;
        tr.appendChild(tdId);

        // 分类
        const tdCategory = document.createElement('td');
        tdCategory.textContent = CATEGORY_MAP[faq.categoryId] || faq.categoryId;
        tr.appendChild(tdCategory);

        // 问题
        const tdQuestion = document.createElement('td');
        tdQuestion.className = 'ellipsis';
        tdQuestion.textContent = faq.question;
        tr.appendChild(tdQuestion);

        // 答案
        const tdAnswer = document.createElement('td');
        tdAnswer.className = 'ellipsis';
        tdAnswer.textContent = faq.answer;
        tr.appendChild(tdAnswer);

        // 状态
        const tdStatus = document.createElement('td');
        const badge = document.createElement('span');
        badge.className = 'badge' + (faq.status === 1 ? '' : ' disabled');
        badge.textContent = faq.status === 1 ? '启用' : '禁用';
        tdStatus.appendChild(badge);
        tr.appendChild(tdStatus);

        // 命中次数
        const tdUseCount = document.createElement('td');
        tdUseCount.textContent = faq.useCount || 0;
        tr.appendChild(tdUseCount);

        // 操作
        const tdAction = document.createElement('td');
        const editBtn = document.createElement('button');
        editBtn.className = 'btn btn-default';
        editBtn.textContent = '编辑';
        editBtn.addEventListener('click', function () { fillForm(faq); });
        const delBtn = document.createElement('button');
        delBtn.className = 'btn btn-danger';
        delBtn.textContent = '删除';
        delBtn.style.marginLeft = '6px';
        delBtn.addEventListener('click', function () { deleteFaq(faq); });
        tdAction.appendChild(editBtn);
        tdAction.appendChild(delBtn);
        tr.appendChild(tdAction);

        faqTableBody.appendChild(tr);
    });
}

/** 计算总页数 */
function totalPages() {
    return Math.max(1, Math.ceil(totalCount / PAGE_SIZE));
}

/** 渲染分页信息 */
function renderPagination() {
    pageInfo.textContent = '第 ' + currentPage + ' / ' + totalPages() + ' 页（共 ' + totalCount + ' 条）';
    prevButton.disabled = currentPage <= 1;
    nextButton.disabled = currentPage >= totalPages();
}

// ========== 新增 / 编辑 FAQ ==========

/**
 * 将表格行数据回填到表单（编辑模式）
 *
 * @param {Object} faq FAQ 对象
 */
function fillForm(faq) {
    faqIdInput.value = faq.id || '';
    faqQuestionInput.value = faq.question || '';
    faqAnswerInput.value = faq.answer || '';
    faqCategorySelect.value = String(faq.categoryId || 1);
    faqStatusSelect.value = String(faq.status === 0 ? 0 : 1);
    formTitle.textContent = '编辑 FAQ（ID: ' + faq.id + '）';
    resetButton.style.display = 'inline-block';
    saveButton.textContent = '更新';
    faqQuestionInput.focus();
}

/** 重置表单为新增模式 */
function resetForm() {
    faqIdInput.value = '';
    faqQuestionInput.value = '';
    faqAnswerInput.value = '';
    faqCategorySelect.value = '3';
    faqStatusSelect.value = '1';
    formTitle.textContent = '新增 FAQ';
    resetButton.style.display = 'none';
    saveButton.textContent = '保存';
}

/**
 * 保存 FAQ（无 id 走新增 /add，有 id 走更新 /update）
 */
function saveFaq() {
    const question = faqQuestionInput.value.trim();
    const answer = faqAnswerInput.value.trim();
    if (!question) { alert('问题内容不能为空'); return; }
    if (!answer) { alert('标准答案不能为空'); return; }

    const faq = {
        categoryId: parseInt(faqCategorySelect.value, 10),
        question: question,
        answer: answer,
        status: parseInt(faqStatusSelect.value, 10)
    };
    const id = faqIdInput.value.trim();
    const isUpdate = !!id;
    if (isUpdate) faq.id = id;

    saveButton.disabled = true;

    fetch(isUpdate ? '/update' : '/add', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(faq)
    })
        .then(response => response.json())
        .then(data => {
            if (data.code !== 200) {
                alert((isUpdate ? '更新' : '新增') + '失败：' + (data.msg || '未知错误'));
                return;
            }
            alert((isUpdate ? '更新' : '新增') + '成功！');
            resetForm();
            loadFaqs(currentPage);
        })
        .catch(error => {
            console.error('保存 FAQ 失败:', error);
            alert('保存失败，请检查后端服务是否启动。');
        })
        .finally(() => {
            saveButton.disabled = false;
        });
}

// ========== 删除 FAQ ==========

/**
 * 删除指定 FAQ（二次确认）
 *
 * @param {Object} faq FAQ 对象
 */
function deleteFaq(faq) {
    if (!confirm('确定删除该 FAQ 吗？\n问题：' + faq.question)) return;

    fetch('/deleteFaq?faqId=' + encodeURIComponent(faq.id))
        .then(response => response.json())
        .then(data => {
            if (data.code !== 200) {
                alert('删除失败：' + (data.msg || '未知错误'));
                return;
            }
            alert('删除成功！');
            // 若当前页被删空则回退一页
            if (faqTableBody.children.length === 1 && currentPage > 1) {
                loadFaqs(currentPage - 1);
            } else {
                loadFaqs(currentPage);
            }
        })
        .catch(error => {
            console.error('删除 FAQ 失败:', error);
            alert('删除失败，请检查后端服务是否启动。');
        });
}

// ========== 全量同步 ==========

/**
 * 触发 MySQL → Milvus 全量同步
 */
function syncToMilvus() {
    syncButton.disabled = true;
    syncButton.textContent = '同步中...';

    fetch('/syncToMilvus')
        .then(response => response.json())
        .then(data => {
            if (data.code !== 200) {
                alert('同步失败：' + (data.msg || '未知错误'));
                return;
            }
            alert('全量同步完成！MySQL 中全部 FAQ 已同步到 Milvus。');
        })
        .catch(error => {
            console.error('同步失败:', error);
            alert('同步失败，请检查 Milvus 服务与后端连接。');
        })
        .finally(() => {
            syncButton.disabled = false;
            syncButton.textContent = '全量同步 MySQL → Milvus';
        });
}
