/* =========================================================
   World of Zuul · 前端交互脚本
   纯原生 JavaScript，零外部依赖；未连接后端时自动使用演示数据
   ========================================================= */

/* ---------------- 房间布局（展示层数据，坐标固定） ---------------- */
const ROOM_LAYOUT = {
    outside: { x: 125, y: 112, w: 92, h: 50, label: '大学主入口' },
    theater: { x: 224, y: 36,  w: 92, h: 46, label: '阶梯教室' },
    pub:     { x: 24,  y: 36,  w: 92, h: 46, label: '校园酒吧' },
    lab:     { x: 125, y: 202, w: 92, h: 48, label: '计算机实验室' },
    office:  { x: 236, y: 206, w: 92, h: 46, label: '教务办公室' }
};

const LINKS = [
    ['outside', 'theater'], ['outside', 'lab'], ['outside', 'pub'], ['lab', 'office']
];

const DIR_NAMES = { north: '北', south: '南', east: '东', west: '西' };

/* ---------------- 演示数据（后端不可用时的兜底） ---------------- */
const MOCK = {
    player: {
        name: 'Student',
        weight: 0,
        maxWeight: 15,
        roomKey: 'outside',
        roomName: 'outside the main entrance of the university'
    },
    roomItems: [
        { name: 'map', desc: 'a folded campus map', weight: 1 },
        { name: 'stone', desc: 'a heavy decorative stone', weight: 8 }
    ],
    bag: [],
    exits: { east: 'theater', south: 'lab', west: 'pub' }
};

/* ---------------- 运行状态 ---------------- */
let state = JSON.parse(JSON.stringify(MOCK));
let selectedRoomItem = null;
let selectedBagItem = null;
let offline = false;

/* ---------------- 图标库（全部为手写内联 SVG） ---------------- */
const ICONS = {
    map: '<path d="M3 6l6-3 6 3 6-3v15l-6 3-6-3-6 3z" fill="#8ed0f5" stroke="#2B3A55" stroke-width="1.6" stroke-linejoin="round"/><path d="M9 3v15M15 6v15" stroke="#2B3A55" stroke-width="1.4"/>',
    stone: '<path d="M4 14l4-8 8-2 4 6-2 6-9 2z" fill="#b9c2ce" stroke="#2B3A55" stroke-width="1.8" stroke-linejoin="round"/>',
    cookie: '<circle cx="12" cy="12" r="8.4" fill="#e9b96a" stroke="#2B3A55" stroke-width="1.8"/><circle cx="9" cy="10" r="1.3" fill="#7a4a1e"/><circle cx="14" cy="13" r="1.1" fill="#7a4a1e"/><circle cx="11" cy="15.5" r="1" fill="#7a4a1e"/>',
    notebook: '<rect x="5" y="3" width="14" height="18" rx="2" fill="#fff" stroke="#2B3A55" stroke-width="1.8"/><path d="M8 8h8M8 12h8M8 16h5" stroke="#2F9CF4" stroke-width="1.6" stroke-linecap="round"/>',
    projector: '<rect x="3" y="9" width="18" height="9" rx="2.5" fill="#cfd8e6" stroke="#2B3A55" stroke-width="1.8"/><circle cx="16" cy="13.5" r="2.6" fill="#fff" stroke="#2B3A55" stroke-width="1.5"/>',
    coffee: '<path d="M4 8h12v6a5 5 0 01-5 5H9a5 5 0 01-5-5z" fill="#d9a066" stroke="#2B3A55" stroke-width="1.7" stroke-linejoin="round"/><path d="M16 10h2.5a2.5 2.5 0 010 5H16" fill="none" stroke="#2B3A55" stroke-width="1.7"/><path d="M8 5c0-1 1-1.4 1-2.4M11 5c0-1 1-1.4 1-2.4" stroke="#2B3A55" stroke-width="1.4" fill="none" stroke-linecap="round"/>',
    mug: '<path d="M5 7h11v10a3 3 0 01-3 3H8a3 3 0 01-3-3z" fill="#7fc9f2" stroke="#2B3A55" stroke-width="1.7" stroke-linejoin="round"/><path d="M16 9h2.5a2.5 2.5 0 010 5H16" fill="none" stroke="#2B3A55" stroke-width="1.7"/>',
    laptop: '<rect x="4" y="5" width="16" height="10" rx="1.6" fill="#cfd8e6" stroke="#2B3A55" stroke-width="1.7"/><path d="M2 18h20l-1.6-3H3.6z" fill="#9fb0c6" stroke="#2B3A55" stroke-width="1.7" stroke-linejoin="round"/>',
    usb: '<rect x="8" y="3" width="8" height="7" rx="1.4" fill="#dfe6ef" stroke="#2B3A55" stroke-width="1.7"/><rect x="10" y="10" width="4" height="8" fill="#cfd8e6" stroke="#2B3A55" stroke-width="1.6"/><rect x="9" y="18" width="6" height="3" rx="1" fill="#9fb0c6" stroke="#2B3A55" stroke-width="1.6"/>',
    key: '<circle cx="8" cy="12" r="4.2" fill="none" stroke="#2B3A55" stroke-width="2.2"/><path d="M12.2 12H21M18 12v3.4M15 12v2.4" stroke="#2B3A55" stroke-width="2.2" stroke-linecap="round"/>',
    textbook: '<path d="M4 4h7a3 3 0 013 3v13a2.4 2.4 0 00-2.4-2.4H4z" fill="#9be3c6" stroke="#2B3A55" stroke-width="1.7" stroke-linejoin="round"/><path d="M20 4h-7a3 3 0 00-3 3v13a2.4 2.4 0 012.4-2.4H20z" fill="#7fd9b3" stroke="#2B3A55" stroke-width="1.7" stroke-linejoin="round"/>',
    hand: '<path d="M8 12V6.5a1.6 1.6 0 013.2 0V11m0-1V5.4a1.6 1.6 0 013.2 0V11m0-.8V7.6a1.6 1.6 0 013.2 0V14a6 6 0 01-6 6h-1.4a5 5 0 01-3.8-1.8L5 15.6c-.9-1-.6-2.4.6-2.8.9-.3 1.8.2 2.4.9z" fill="#ffd9a8" stroke="#2B3A55" stroke-width="1.6" stroke-linejoin="round"/>',
    trash: '<path d="M5 7h14M9 7V4.8h6V7M6.5 7l1 13h9l1-13" fill="#ffd0d5" stroke="#2B3A55" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"/>',
    eye: '<path d="M2.5 12S6 5.8 12 5.8 21.5 12 21.5 12 18 18.2 12 18.2 2.5 12 2.5 12z" fill="#dbe7f7" stroke="#2B3A55" stroke-width="1.7" stroke-linejoin="round"/><circle cx="12" cy="12" r="3.2" fill="#2B3A55"/>',
    box: '<rect x="4" y="7" width="16" height="12" rx="2" fill="#e6ecf5" stroke="#2B3A55" stroke-width="1.7"/>'
};

/**
 * 生成指定名称的图标 SVG 片段.
 * @param {string} name 图标名称.
 * @returns {string} SVG 字符串.
 */
function iconSvg(name) {
    const body = ICONS[name] || ICONS.box;
    return '<svg viewBox="0 0 24 24">' + body + '</svg>';
}

/**
 * 根据物品名称推断应使用的图标.
 * @param {string} itemName 物品名称.
 * @returns {string} 图标名称.
 */
function iconOf(itemName) {
    const name = (itemName || '').toLowerCase();
    if (name.indexOf('cookie') >= 0) { return 'cookie'; }
    if (name.indexOf('map') >= 0) { return 'map'; }
    if (name.indexOf('stone') >= 0) { return 'stone'; }
    if (name.indexOf('notebook') >= 0) { return 'notebook'; }
    if (name.indexOf('projector') >= 0) { return 'projector'; }
    if (name.indexOf('coffee') >= 0) { return 'coffee'; }
    if (name.indexOf('mug') >= 0) { return 'mug'; }
    if (name.indexOf('laptop') >= 0) { return 'laptop'; }
    if (name.indexOf('usb') >= 0) { return 'usb'; }
    if (name.indexOf('key') >= 0) { return 'key'; }
    if (name.indexOf('textbook') >= 0) { return 'textbook'; }
    return 'box';
}

/* ---------------- 渲染：顶部 HUD ---------------- */
function renderHeader() {
    const p = state.player;
    document.getElementById('playerName').textContent = p.name;
    const layout = ROOM_LAYOUT[p.roomKey];
    const place = (layout ? layout.label + ' · ' : '') + p.roomName;
    const locationEl = document.getElementById('location');
    locationEl.textContent = place;
    locationEl.title = p.roomName;

    const ratio = p.maxWeight > 0 ? Math.min(p.weight / p.maxWeight, 1) : 0;
    const circumference = 2 * Math.PI * 34;
    document.getElementById('ringFill').setAttribute('stroke-dashoffset',
        String(circumference * (1 - ratio)));
    document.getElementById('weightText').textContent = p.weight + '/' + p.maxWeight;
}

/* ---------------- 渲染：地图 ---------------- */
/**
 * 查询从当前房间走向目标房间所需的方向.
 * @param {string} roomKey 目标房间标识.
 * @returns {string|null} 方向名称，不可达时返回 null.
 */
function directionTo(roomKey) {
    const exits = state.exits || {};
    const dirs = Object.keys(exits);
    for (let i = 0; i < dirs.length; i++) {
        if (exits[dirs[i]] === roomKey) {
            return dirs[i];
        }
    }
    return null;
}

function renderMap() {
    const map = document.getElementById('map');
    const exits = state.exits || {};
    const current = state.player.roomKey;
    let svg = '';
    LINKS.forEach(function (pair) {
        const a = ROOM_LAYOUT[pair[0]];
        const b = ROOM_LAYOUT[pair[1]];
        const ax = a.x + a.w / 2, ay = a.y + a.h / 2;
        const bx = b.x + b.w / 2, by = b.y + b.h / 2;
        const active = (pair[0] === current && directionTo(pair[1]))
            || (pair[1] === current && directionTo(pair[0]));
        svg += '<line class="link' + (active ? ' hot' : '') + '" x1="' + ax + '" y1="' + ay
            + '" x2="' + bx + '" y2="' + by + '"/>';
    });

    Object.keys(ROOM_LAYOUT).forEach(function (key) {
        const room = ROOM_LAYOUT[key];
        const isCurrent = key === current;
        svg += '<g class="room-box' + (isCurrent ? ' current' : '') + '" data-room="' + key + '">';
        svg += '<rect class="room-shape" x="' + room.x + '" y="' + room.y + '" width="' + room.w
            + '" height="' + room.h + '" rx="10"/>';
        svg += '<text class="room-label" x="' + (room.x + room.w / 2) + '" y="' + (room.y + room.h / 2 + 4)
            + '" text-anchor="middle">' + room.label + '</text>';
        if (isCurrent) {
            svg += '<circle class="you" cx="' + (room.x + room.w / 2) + '" cy="' + (room.y - 7) + '" r="5"/>';
        }
        svg += '</g>';
    });
    map.innerHTML = svg;

    Array.prototype.forEach.call(map.querySelectorAll('.room-box'), function (node) {
        node.addEventListener('click', function () { goToRoom(node.getAttribute('data-room')); });
    });
}

/**
 * 点击地图房间时，计算需要前往的方向并发送移动命令.
 * @param {string} roomKey 目标房间标识.
 */
function goToRoom(roomKey) {
    if (roomKey === state.player.roomKey) { return; }
    const exits = state.exits || {};
    const dirs = Object.keys(exits);
    for (let i = 0; i < dirs.length; i++) {
        if (exits[dirs[i]] === roomKey) {
            send('go ' + dirs[i]);
            return;
        }
    }
    appendLog('You cannot go there directly.', 'err');
}

/* ---------------- 渲染：物品 ---------------- */
function renderItems() {
    const roomBox = document.getElementById('roomItems');
    const roomItems = state.roomItems || [];
    const roomWeight = roomItems.reduce(function (sum, item) { return sum + item.weight; }, 0);
    document.getElementById('roomMeta').textContent = roomItems.length + ' 件 · ' + roomWeight + ' kg';

    if (roomItems.length === 0) {
        roomBox.innerHTML = '<li class="empty">这个房间里空空如也</li>';
    } else {
        roomBox.innerHTML = roomItems.map(function (item) {
            const cls = selectedRoomItem === item.name ? ' selected' : '';
            return '<li class="item-row' + cls + '" data-name="' + item.name + '">'
                + '<span class="item-ico">' + iconSvg(iconOf(item.name)) + '</span>'
                + '<span><span class="item-name">' + item.name + '</span><br>'
                + '<span class="item-desc">' + (item.desc || '') + '</span></span>'
                + '<span class="item-weight">' + item.weight + ' kg</span></li>';
        }).join('');
        bindSelection(roomBox, 'room');
    }

    const bagBox = document.getElementById('bag');
    const bag = state.bag || [];
    const bagWeight = bag.reduce(function (sum, item) { return sum + item.weight; }, 0);
    document.getElementById('bagMeta').textContent = bag.length + ' 件 · ' + bagWeight + ' kg';

    if (bag.length === 0) {
        bagBox.innerHTML = '<div class="empty">背包是空的</div>';
    } else {
        bagBox.innerHTML = bag.map(function (item) {
            const cls = selectedBagItem === item.name ? ' selected' : '';
            return '<div class="bag-item' + cls + '" data-name="' + item.name + '">'
                + '<span class="item-ico">' + iconSvg(iconOf(item.name)) + '</span>'
                + '<span class="item-name">' + item.name + '</span>'
                + '<span class="item-weight">' + item.weight + ' kg</span></div>';
        }).join('');
        bindSelection(bagBox, 'bag');
    }

    updateActions();
}

/**
 * 绑定物品选中事件.
 * @param {HTMLElement} box 列表容器.
 * @param {string} kind room 或 bag.
 */
function bindSelection(box, kind) {
    Array.prototype.forEach.call(box.querySelectorAll('[data-name]'), function (node) {
        node.addEventListener('click', function () {
            const name = node.getAttribute('data-name');
            if (kind === 'room') {
                selectedRoomItem = (selectedRoomItem === name) ? null : name;
                selectedBagItem = null;
            } else {
                selectedBagItem = (selectedBagItem === name) ? null : name;
                selectedRoomItem = null;
            }
            renderItems();
        });
    });
}

/**
 * 根据选中情况启用或禁用行动按钮.
 */
function updateActions() {
    document.getElementById('actTake').disabled = !selectedRoomItem;
    document.getElementById('actDrop').disabled = !selectedBagItem;
    document.getElementById('actLook').disabled = !(selectedRoomItem || selectedBagItem);

    const exits = state.exits || {};
    Array.prototype.forEach.call(document.querySelectorAll('.dir'), function (btn) {
        btn.disabled = !exits[btn.getAttribute('data-dir')];
    });
}

/* ---------------- 终端日志 ---------------- */
function appendLog(text, kind) {
    const box = document.getElementById('log');
    const line = document.createElement('div');
    line.className = kind || '';
    line.textContent = text === undefined ? '' : text;
    box.appendChild(line);
    box.scrollTop = box.scrollHeight;
}

/**
 * 判断一段游戏提示应当使用哪种颜色.
 * @param {string} text 提示文本.
 * @returns {string} 样式类名.
 */
function classify(text) {
    const lower = (text || '').toLowerCase();
    if (lower.indexOf('there is no') >= 0 || lower.indexOf('cannot') >= 0
        || lower.indexOf("don't know") >= 0 || lower.indexOf('not carrying') >= 0
        || lower.endsWith('what?')) {
        return 'err';
    }
    if (lower.indexOf('you pick up') >= 0 || lower.indexOf('you drop') >= 0
        || lower.indexOf('you eat') >= 0) {
        return 'ok';
    }
    if (lower.indexOf('welcome') >= 0 || lower.indexOf('you are lost') >= 0
        || lower.indexOf('type ') >= 0 || lower.indexOf('your command') >= 0) {
        return 'dim';
    }
    return '';
}

/* ---------------- 与后端通信 ---------------- */
function post(path, body) {
    return fetch(path, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body)
    }).then(function (response) { return response.json(); });
}

/**
 * 发送一条命令到后端并刷新界面.
 * @param {string} cmd 命令文本.
 */
function send(cmd) {
    const text = (cmd || '').trim();
    if (!text) { return; }
    appendLog('> ' + text, 'cmd');
    document.getElementById('cmd').value = '';

    if (offline) {
        mockCommand(text);
        return;
    }
    post('/api/command', { cmd: text }).then(function (data) {
        (data.log || []).forEach(function (line) { appendLog(line, classify(line)); });
        if (data.state) { applyState(data.state); }
        if (data.exit) { appendLog('感谢游玩，再见！', 'dim'); }
    }).catch(function () {
        offline = true;
        appendLog('无法连接后端，已切换到演示模式。', 'err');
        mockCommand(text);
    });
}

/**
 * 应用后端返回的界面状态.
 * @param {Object} next 新状态.
 */
function applyState(next) {
    state = next;
    selectedRoomItem = null;
    selectedBagItem = null;
    renderHeader();
    renderMap();
    renderItems();
}

/**
 * 演示模式下的本地模拟，仅用于离线预览界面效果.
 * @param {string} cmd 命令文本.
 */
function mockCommand(cmd) {
    const parts = cmd.split(/\s+/);
    const verb = parts[0];
    if (verb === 'take') {
        const item = state.roomItems.filter(function (i) { return i.name === parts[1]; })[0];
        if (item) {
            state.roomItems = state.roomItems.filter(function (i) { return i.name !== parts[1]; });
            state.bag.push(item);
            state.player.weight += item.weight;
            appendLog('You pick up the ' + item.name + '.', 'ok');
        } else {
            appendLog("There is no item named '" + parts[1] + "' here.", 'err');
        }
    } else if (verb === 'drop') {
        const item = state.bag.filter(function (i) { return i.name === parts[1]; })[0];
        if (item) {
            state.bag = state.bag.filter(function (i) { return i.name !== parts[1]; });
            state.roomItems.push(item);
            state.player.weight -= item.weight;
            appendLog('You drop the ' + item.name + '.', 'ok');
        }
    } else if (verb === 'items') {
        appendLog('You are carrying: ' + (state.bag.length ? '' : 'nothing'), 'ok');
    } else if (verb === 'help') {
        appendLog('go  help  quit  look  take  drop  items  eat', 'dim');
    } else if (verb === 'go') {
        const dir = parts[1];
        const target = (state.exits || {})[dir];
        if (target) {
            state.player.roomKey = target;
            state.player.roomName = (ROOM_LAYOUT[target] || {}).label || target;
            appendLog('You are in the ' + state.player.roomName + '.', '');
        } else {
            appendLog('There is no door!', 'err');
        }
    } else {
        appendLog("I don't know what you mean...", 'err');
    }
    renderHeader();
    renderMap();
    renderItems();
}

/* ---------------- 事件绑定 ---------------- */
function bindEvents() {
    document.getElementById('cmd').addEventListener('keydown', function (event) {
        if (event.key === 'Enter') { send(document.getElementById('cmd').value); }
    });

    document.getElementById('actTake').addEventListener('click', function () {
        if (selectedRoomItem) { send('take ' + selectedRoomItem); }
    });
    document.getElementById('actDrop').addEventListener('click', function () {
        if (selectedBagItem) { send('drop ' + selectedBagItem); }
    });
    document.getElementById('actLook').addEventListener('click', function () {
        const name = selectedRoomItem || selectedBagItem;
        if (name) { send('look ' + name); }
    });
    document.getElementById('actEat').addEventListener('click', function () {
        send('eat cookie');
    });

    Array.prototype.forEach.call(document.querySelectorAll('.dir'), function (btn) {
        btn.addEventListener('click', function () { send('go ' + btn.getAttribute('data-dir')); });
    });
    Array.prototype.forEach.call(document.querySelectorAll('.quick-btn'), function (btn) {
        btn.addEventListener('click', function () { send(btn.getAttribute('data-cmd')); });
    });
    document.getElementById('btnHelp').addEventListener('click', function () { send('help'); });
    document.getElementById('btnNew').addEventListener('click', function () { location.reload(); });
    document.getElementById('btnExit').addEventListener('click', function () { send('quit'); });

    Array.prototype.forEach.call(document.querySelectorAll('.act-icon'), function (span) {
        span.innerHTML = iconSvg(span.getAttribute('data-icon'));
    });
}

/* ---------------- 启动 ---------------- */
bindEvents();
renderHeader();
renderMap();
renderItems();

fetch('/api/state')
    .then(function (response) { return response.json(); })
    .then(function (data) {
        (data.log || []).forEach(function (line) { appendLog(line, classify(line)); });
        if (data.state) { applyState(data.state); }
    })
    .catch(function () {
        offline = true;
        appendLog('演示模式：未连接到游戏服务，以下为界面效果预览。', 'dim');
        appendLog('Welcome to the World of Zuul!', 'dim');
    });
