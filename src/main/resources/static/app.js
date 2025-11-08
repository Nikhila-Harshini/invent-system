const api = {
  base: '/api/items',
  list: () => fetch('/api/items').then(r => r.json()),
  create: (d) => fetch('/api/items', {method: 'POST', headers:{'Content-Type':'application/json'}, body: JSON.stringify(d)}).then(r => r.json()),
  update: (id, d) => fetch(`/api/items/${id}`, {method: 'PUT', headers:{'Content-Type':'application/json'}, body: JSON.stringify(d)}).then(r => r.json()),
  delete: (id) => fetch(`/api/items/${id}`, {method: 'DELETE'}),
  audit: () => fetch('/api/items/audit').then(r => r.json())
};

function qs(sel) { return document.querySelector(sel); }

async function refreshItems(){
  const tbody = qs('#items-table tbody');
  tbody.innerHTML = '<tr><td colspan="7">Loading...</td></tr>';
  try{
    const items = await api.list();
    if(items.length === 0) tbody.innerHTML = '<tr><td colspan="7">No items</td></tr>';
    else {
      tbody.innerHTML = '';
      items.forEach(it => {
        const tr = document.createElement('tr');
        tr.innerHTML = `
          <td>${escapeHtml(it.name)}</td>
          <td>${escapeHtml(it.sku)}</td>
          <td>${escapeHtml(it.category || '')}</td>
          <td>${it.quantity}</td>
          <td>${it.price}</td>
          <td>${escapeHtml(it.location || '')}</td>
          <td>
            <button data-id="${it.id}" class="edit">Edit</button>
            <button data-id="${it.id}" class="del">Delete</button>
          </td>
        `;
        tbody.appendChild(tr);
      });
    }
  }catch(e){
    tbody.innerHTML = `<tr><td colspan="7">Error: ${e.message}</td></tr>`;
  }
}

function escapeHtml(s){ return String(s||'').replaceAll('&','&amp;').replaceAll('<','&lt;').replaceAll('>','&gt;'); }

function resetForm(){
  qs('#item-id').value='';
  qs('#name').value=''; qs('#sku').value=''; qs('#category').value='';
  qs('#quantity').value=0; qs('#supplier').value=''; qs('#price').value='0.00'; qs('#location').value='';
}

qs('#item-form').addEventListener('submit', async (ev) =>{
  ev.preventDefault();
  const id = qs('#item-id').value;
  const payload = {
    name: qs('#name').value,
    sku: qs('#sku').value,
    category: qs('#category').value,
    quantity: Number(qs('#quantity').value),
    supplier: qs('#supplier').value,
    price: parseFloat(qs('#price').value) || 0,
    location: qs('#location').value
  };
  try{
    if(id){
      await api.update(id, payload);
    } else {
      await api.create(payload);
    }
    resetForm();
    await refreshItems();
    await refreshAudit();
  }catch(err){
    alert('Error: ' + (err.message||err));
  }
});

qs('#reset-btn').addEventListener('click', () => resetForm());

qs('#items-table').addEventListener('click', async (ev) =>{
  const btn = ev.target.closest('button');
  if(!btn) return;
  const id = btn.dataset.id;
  if(btn.classList.contains('edit')){
    // fetch item and populate form
    const items = await api.list();
    const it = items.find(x => x.id === id);
    if(!it) return alert('Item not found');
    qs('#item-id').value = it.id;
    qs('#name').value = it.name || '';
    qs('#sku').value = it.sku || '';
    qs('#category').value = it.category || '';
    qs('#quantity').value = it.quantity || 0;
    qs('#supplier').value = it.supplier || '';
    qs('#price').value = it.price || 0;
    qs('#location').value = it.location || '';
  }
  if(btn.classList.contains('del')){
    if(confirm('Delete item?')){
      await api.delete(id);
      await refreshItems();
      await refreshAudit();
    }
  }
});

async function refreshAudit(){
  const el = qs('#audit-log');
  el.textContent = 'Loading...';
  try{
    const a = await api.audit();
    el.textContent = a.map(x => `${x.when} ${x.action} ${x.details}`).join('\n');
  }catch(e){ el.textContent = 'Error: ' + e.message; }
}

qs('#refresh-audit').addEventListener('click', refreshAudit);

// initial load
resetForm();
refreshItems();
refreshAudit();
