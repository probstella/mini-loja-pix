const $ = (id) => document.getElementById(id);
const money = (v) => Number(v).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
const STATUS = { PENDING: 'Aguardando pagamento', PAID: 'Pago', FAILED: 'Falhou' };

let selected = null;
let pollTimer = null;

function el(tag, text, className) {
  const node = document.createElement(tag);
  if (text !== undefined) node.textContent = text;
  if (className) node.className = className;
  return node;
}

async function api(path, options) {
  const res = await fetch(path, options);
  const data = await res.json().catch(() => ({}));
  if (!res.ok) {
    const fields = data.fields ? Object.values(data.fields).join('. ') : '';
    throw new Error(fields || data.message || 'Erro inesperado');
  }
  return data;
}

async function loadProducts() {
  const products = await api('/api/products');
  const box = $('products');
  box.replaceChildren();
  products.forEach((p) => {
    const card = el('div', undefined, 'card');
    const btn = el('button', 'Comprar');
    btn.addEventListener('click', () => selectProduct(p));
    card.append(el('h3', p.name), el('p', p.description), el('strong', money(p.price)), el('p'), btn);
    box.append(card);
  });
}

function selectProduct(p) {
  selected = p;
  $('selected-product').textContent = p.name + ' — ' + money(p.price);
  $('form-error').textContent = '';
  $('checkout').classList.remove('hidden');
  $('checkout').scrollIntoView({ behavior: 'smooth' });
}

async function submitOrder(event) {
  event.preventDefault();
  if (!selected) return;
  const button = $('submit-btn');
  button.disabled = true;
  $('form-error').textContent = '';
  try {
    const order = await api('/api/orders', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        productId: selected.id,
        quantity: Number($('quantity').value),
        customerName: $('name').value.trim(),
        customerEmail: $('email').value.trim(),
        customerCpf: $('cpf').value.replace(/\D/g, '')
      })
    });
    showPayment(order);
    loadOrders();
  } catch (e) {
    $('form-error').textContent = e.message;
  } finally {
    button.disabled = false;
  }
}

function updateStatus(order) {
  $('payment-status').textContent =
    'Pedido #' + order.id + ' — ' + STATUS[order.status] + ' (' + money(order.totalAmount) + ')';
}

function showPayment(order) {
  $('payment').classList.remove('hidden');
  updateStatus(order);
  if (order.pix) {
    $('qr-img').src = order.pix.qrCodeImg || '';
    $('qr-code').value = order.pix.qrCode || '';
  }
  $('payment').scrollIntoView({ behavior: 'smooth' });
  startPolling(order.id);
}

function startPolling(id) {
  clearInterval(pollTimer);
  pollTimer = setInterval(async () => {
    try {
      const order = await api('/api/orders/' + id);
      updateStatus(order);
      if (order.status !== 'PENDING') {
        clearInterval(pollTimer);
        loadOrders();
      }
    } catch (e) {
      /* tenta de novo no próximo ciclo */
    }
  }, 5000);
}

async function loadOrders() {
  const orders = await api('/api/orders');
  const body = $('orders');
  body.replaceChildren();
  orders.forEach((o) => {
    const row = el('tr');
    row.append(
      el('td', o.id),
      el('td', o.productName),
      el('td', o.quantity),
      el('td', money(o.totalAmount)),
      el('td', STATUS[o.status], 'status-' + o.status),
      el('td', new Date(o.createdAt).toLocaleString('pt-BR'))
    );
    body.append(row);
  });
}

$('order-form').addEventListener('submit', submitOrder);
$('copy-btn').addEventListener('click', async () => {
  try {
    await navigator.clipboard.writeText($('qr-code').value);
    $('copy-btn').textContent = 'Copiado!';
    setTimeout(() => { $('copy-btn').textContent = 'Copiar código Pix'; }, 2000);
  } catch (e) {
    $('qr-code').select();
  }
});

loadProducts().catch((e) => { $('products').textContent = e.message; });
loadOrders().catch(() => {});
