const $ = id => document.getElementById(id);
const esc = x => String(x ?? '').replace(/[&<>"']/g, c => ({
    '&': '&amp;',
    '<': '&lt;',
    '>': '&gt;',
    '"': '&quot;',
    "'": '&#39;'
}[c]));
const day = (offset = 0) => {
    let d = new Date(Date.now() + offset * 86400000);
    return new Intl.DateTimeFormat('sv-SE', {timeZone: 'Europe/Moscow'}).format(d)
};
$('from').value = $('to').value = day();
$('expiry').value = day(7);

async function api(path, body) {
    let r = await fetch(path, body === undefined ? {} : {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify(body)
    });
    let t = await r.text();
    if (!r.ok) throw Error(t);
    return t ? JSON.parse(t) : null;
}

async function run(fn) {
    try {
        await fn();
        $('message').textContent = 'Операция выполнена';
    } catch (e) {
        $('message').textContent = e.message;
    }
}

async function act(path, body) {
    await run(async () => {
        await api(path, body);
        await refresh();
    });
}

function addLine(product = 'Картофель', quantity = 3, expiry = day(7)) {
    let div = document.createElement('div');
    div.innerHTML = `<input placeholder="Продукт" value="${esc(product)}"><input type="number" step="0.01" value="${quantity}"><input type="date" value="${expiry}"><button>Удалить</button>`;
    div.lastChild.onclick = () => div.remove();
    $('lines').append(div)
}

addLine();

function lines() {
    return [...$('lines').children].map(d => ({
        product: d.children[0].value,
        quantity: Number(d.children[1].value),
        expiry: d.children[2].value
    }))
}

function createSupply() {
    act('/api/purchasing', {supplier: $('supplier').value, lines: lines()})
}

function stock(action) {
    act('/api/stock/' + encodeURIComponent($('product').value), {
        action,
        quantity: Number($('qty').value),
        expiry: $('expiry').value || null
    })
}

function btn(label, fn, parent) {
    let b = document.createElement('button');
    b.textContent = label;
    b.onclick = fn;
    parent.append(b)
}

function card(parent, text) {
    let a = document.createElement('article');
    a.innerHTML = text;
    parent.append(a);
    return a
}

async function refresh() {
    await run(async () => {
        let p = await api('/api/purchasing');
        $('purchases').replaceChildren();
        for (let o of p.orders) {
            let d = p.deliveries.find(x => x.id === o.id);
            let a = card($('purchases'), `<b>${esc(o.supplier)}</b> ${esc(o.status)} / ${esc(d?.status)}<br><small>${o.id}</small><pre>${esc(JSON.stringify(o.lines))}</pre>`);
            let actions = o.status === 'DRAFT' ? ['edit', 'send'] : o.status === 'SENT' ? ['confirm', 'refuse'] : ({
                EXPECTED: ['dispatch'],
                DISPATCHED: ['arrive'],
                ARRIVED: ['pass', 'fail'],
                CHECKED: d?.passed ? ['accept'] : ['reject'],
                REJECTED: ['requestReturn'],
                RETURN_REQUESTED: ['confirmReturn'],
                ACCEPTED: ['accept']
            }[d?.status] || []);
            for (let action of actions) btn(action, () => act('/api/purchasing/' + o.id, {action, lines: lines()}), a)
        }
        let stocks = await api('/api/stock');
        $('stocks').replaceChildren();
        for (let s of stocks) {
            let a = card($('stocks'), `<b>${esc(s.stock.id)}</b> — пригодно ${s.available}, версия ${s.stock.version} ${s.critical ? '⚠ Дефицит' : ''}<pre>${esc(JSON.stringify(s.stock.batches))}</pre>Подсчёт: ${esc(JSON.stringify(s.stock.count))}`);
            btn('Выбрать', () => {
                $('product').value = s.stock.id
            }, a);
            if (s.critical) btn('Подготовить закупку', () => {
                $('lines').replaceChildren();
                addLine(s.stock.id, 5);
                window.scrollTo(0, 0)
            }, a)
        }
        let orders = await api('/api/orders');
        $('orders').replaceChildren();
        for (let o of orders) {
            let a = card($('orders'), `<b>${esc(o.status)}</b> <small>${o.id}</small>`);
            let send = (action, item, dish, quantity) => act('/api/orders/' + o.id, {action, item, dish, quantity});
            for (let i of o.items) {
                let row = card(a, `${esc(i.name)} × ${i.quantity} — ${i.price} ${i.ready ? '✓' : ''}`);
                if (o.status === 'DRAFT') {
                    btn('Изменить', () => {
                        let n = prompt('Количество', i.quantity);
                        if (n !== null) send('change', i.id, null, Number(n))
                    }, row);
                    btn('Удалить', () => send('remove', i.id), row)
                }
                if (o.status === 'COOKING' && !i.ready) btn('Готово', () => send('ready', i.id), row)
            }
            if (o.status === 'DRAFT') {
                let select = document.createElement('select');
                for (let name of ['Бургер', 'Картофель', 'Чай']) select.add(new Option(name));
                a.append(select);
                btn('Добавить', () => send('add', null, select.value, 1), a)
            }
            for (let action of ({
                DRAFT: ['place', 'cancel'],
                PLACED: ['start', 'cancel'],
                READY: ['complete']
            }[o.status] || [])) btn(action, () => send(action), a)
        }
        let events = await api('/api/stats/outbox');
        $('events').replaceChildren();
        for (let e of events) {
            let a = card($('events'), `${esc(e.id)} — ${e.processed_at ? 'доставлено' : 'ожидает'}; попыток ${e.attempts}<br>${esc(e.last_error)}`);
            btn('Повторить доставку', () => act('/api/stats/replay/' + e.id, {}), a)
        }
    })
}

async function stats() {
    await run(async () => {
        let s = await api('/api/stats?from=' + $('from').value + '&to=' + $('to').value);
        $('report').textContent = `Выдано: ${s.count}; сумма: ${s.totalAmount}`
    })
}

refresh();
