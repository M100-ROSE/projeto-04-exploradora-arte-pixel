/* Exploradora de Arte Pixel - Frontend SPA
 * Contrato backend (Go+Gin, http://localhost:8080):
 * GET  /api/artes?autor=&busca=          -> []Arte
 * POST /api/artes                         -> Arte criada (201)
 * GET  /api/artes/:id                      -> Arte
 * POST /api/artes/:id/curtidas            -> {"curtidas": n}
 * GET  /api/artes/:id/curtidas            -> {"curtidas": n}
 * POST /api/artes/:id/comentarios        -> {"comentarios": [...]} body {autor, texto}
 * GET  /api/galeria/destaques             -> []Arte (primeiras 3)
 * POST /api/artes/:id/exportar?format=... -> JSON arte | image/png
 * GET  /api/health                        -> {"status":"ok"}
 */

const BASE = 'http://localhost:8080';
const API_ONLINE = BASE + '/api/health';

let apiOk = true; // false -> usa mock

/* ---------- mock (fallback) ---------- */
const MOCK_ARTES = [
  { id: '1', titulo: 'Cogumelo', autor: 'ana', largura: 8, altura: 8, paleta: ['#fff', '#000'], pixels: 'AAAA', tags: ['natureza'], curtidas: 0, comentarios: [] },
  { id: '2', titulo: 'Espada', autor: 'bruno', largura: 8, altura: 8, paleta: ['#abc', '#def'], pixels: 'BBBB', tags: ['arma'], curtidas: 0, comentarios: [] },
  { id: '3', titulo: 'Paisagem', autor: 'carla', largura: 8, altura: 8, paleta: ['#123', '#456'], pixels: 'CCCC', tags: ['cenario'], curtidas: 0, comentarios: [] },
];

function warnApi(acao) {
  apiOk = false;
  const banner = document.getElementById('apiWarn');
  if (banner) banner.classList.remove('hidden');
  console.warn('[frontend] API offline em ' + BASE + ' (' + acao + ') — usando fallback mock');
}

/* ---------- transporte ---------- */
async function getJson(path) {
  try {
    const r = await fetch(BASE + path, { headers: { Accept: 'application/json' } });
    if (!r.ok) throw new Error('HTTP ' + r.status);
    return await r.json();
  } catch (e) {
    warnApi('GET ' + path);
    return null;
  }
}

async function postJson(path, body) {
  try {
    const r = await fetch(BASE + path, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', Accept: 'application/json' },
      body: JSON.stringify(body || {})
    });
    if (!r.ok) throw new Error('HTTP ' + r.status);
    return await r.json();
  } catch (e) {
    warnApi('POST ' + path);
    return null;
  }
}

async function postBlob(path, body) {
  try {
    const r = await fetch(BASE + path, {
      method: 'POST',
      headers: { Accept: '*/*' },
      body: JSON.stringify(body || {})
    });
    if (!r.ok) throw new Error('HTTP ' + r.status);
    return await r.blob();
  } catch (e) {
    warnApi('POST ' + path);
    return null;
  }
}

/* ---------- serviços ---------- */
async function listarArtes(autor = '', busca = '') {
  const q = new URLSearchParams();
  if (autor) q.set('autor', autor);
  if (busca) q.set('busca', busca);
  const dados = await getJson('/api/artes?' + q.toString());
  if (dados === null) return MOCK_ARTES.filter(a => (!autor || a.autor.toLowerCase() === autor.toLowerCase()) && (!busca || a.titulo.toLowerCase().includes(busca.toLowerCase()) || a.tags.some(t => t.toLowerCase().includes(busca.toLowerCase()))));
  return dados;
}

async function buscarArte(id) {
  const d = await getJson('/api/artes/' + encodeURIComponent(id));
  if (d === null) {
    const m = MOCK_ARTES.find(a => a.id === id);
    return m ? { ...m } : null;
  }
  return d;
}

async function criarArte(arte) {
  const d = await postJson('/api/artes', arte);
  if (d === null) return { id: 'mock-' + Date.now(), ...arte };
  return d;
}

async function curtirArte(id) {
  const d = await postJson('/api/artes/' + encodeURIComponent(id) + '/curtidas', {});
  if (d === null) return { curtidas: (MOCK_ARTES.find(a => a.id === id)?.curtidas || 0) + 1 };
  return d;
}

async function comentarArte(id, autor, texto) {
  const d = await postJson('/api/artes/' + encodeURIComponent(id) + '/comentarios', { autor, texto });
  if (d === null) return { comentarios: ['mock: comentário offline'] };
  return d;
}

async function destaques() {
  const d = await getJson('/api/galeria/destaques');
  if (d === null) return MOCK_ARTES.slice(0, 3);
  return d;
}

async function exportarArte(id, format) {
  const d = await postJson('/api/artes/' + encodeURIComponent(id) + '/exportar?format=' + format, {});
  if (d === null) {
    if (format === 'png') return { ok: false };
    const m = MOCK_ARTES.find(a => a.id === id);
    return m || {};
  }
  return d;
}

async function exportarPng(id) {
  const blob = await postBlob('/api/artes/' + encodeURIComponent(id) + '/exportar?format=png', {});
  if (blob === null) return null;
  return URL.createObjectURL(blob);
}

/* ---------- UI ---------- */
const sections = ['lista', 'detalhe', 'criar', 'galeria', 'exportar'];

function mostrar(id) {
  sections.forEach(s => {
    const el = document.getElementById(s);
    if (el) el.classList.toggle('hidden', s !== id);
  });
}

function esc(t) { return String(t == null ? '' : t).replace(/[<>&"']/g, c => ({ '<': '&lt;', '>': '&gt;', '&': '&amp;', '"': '&quot;', "'": '&#39;' }[c])); }

function renderArteCard(a, comCurtir = true) {
  return `
    <div class="arte-card">
      <h3>${esc(a.titulo)}</h3>
      <p class="meta">por ${esc(a.autor)} · curtidas: ${a.curtidas ?? 0}</p>
      <p class="tags">${(a.tags || []).map(t => esc(t)).join(', ')}</p>
      <div class="acoes">
        <button class="btn-ver" data-id="${esc(a.id)}">Ver</button>
        ${comCurtir ? `<button class="btn-curtir" data-id="${esc(a.id)}">Curtir</button>` : ''}
      </div>
    </div>`;
}

function renderLista(artes) {
  const el = document.getElementById('lista');
  el.innerHTML = `
    <h2>Lista de Artes</h2>
    <form id="filtros">
      <input type="text" id="filtroAutor" placeholder="Autor">
      <input type="text" id="filtroBusca" placeholder="Buscar (título/tag)">
      <button type="submit">Filtrar</button>
    </form>
    <div id="grade">${artes.map(renderArteCard).join('')}</div>`;
  document.getElementById('filtros').addEventListener('submit', e => {
    e.preventDefault();
    const autor = document.getElementById('filtroAutor').value.trim();
    const busca = document.getElementById('filtroBusca').value.trim();
    listarArtes(autor, busca).then(rs => renderLista(rs));
  });
  el.querySelectorAll('.btn-ver').forEach(b => b.addEventListener('click', () => abrirDetalhe(b.dataset.id)));
  el.querySelectorAll('.btn-curtir').forEach(b => b.addEventListener('click', async () => {
    await curtirArte(b.dataset.id);
    const autor = document.getElementById('filtroAutor').value.trim();
    const busca = document.getElementById('filtroBusca').value.trim();
    listarArtes(autor, busca).then(rs => renderLista(rs));
  }));
}

async function abrirDetalhe(id) {
  const a = await buscarArte(id);
  mostrar('detalhe');
  const el = document.getElementById('detalhe');
  el.innerHTML = `
    <h2>${esc(a?.titulo)}</h2>
    <p class="meta">por ${esc(a?.autor)} · ${a?.largura ?? '-'}x${a?.altura ?? '-'} · curtidas: ${a?.curtidas ?? 0}</p>
    <p class="tags">${(a?.tags || []).map(esc).join(', ')}</p>
    <p><strong>Paleta:</strong> ${(a?.paleta || []).map(p => `<span class="cor" style="background:${esc(p)}" title="${esc(p)}"></span>`).join('')}</p>
    <p><strong>Pixels (codificação):</strong> <code>${esc(a?.pixels)}</code></p>
    <p><strong>Comentários:</strong></p>
    <ul class="comentarios">${(a?.comentarios || []).map(c => `<li>${esc(c)}</li>`).join('') || '<li><em>sem comentários</em></li>'}</ul>
    <form id="formComentario">
      <input type="text" id="comAutor" placeholder="Seu nome" required>
      <input type="text" id="comTexto" placeholder="Comentário" required>
      <button type="submit">Comentar</button>
    </form>
    <div class="acoes">
      <button class="btn-curtir2" data-id="${esc(a?.id)}">Curtir</button>
      <button class="btn-export" data-id="${esc(a?.id)}">Exportar</button>
    </div>`;
  el.querySelector('#formComentario').addEventListener('submit', async e => {
    e.preventDefault();
    await comentarArte(a.id, document.getElementById('comAutor').value, document.getElementById('comTexto').value);
    abrirDetalhe(a.id);
  });
  el.querySelector('.btn-curtir2').addEventListener('click', async () => {
    await curtirArte(a.id);
    abrirDetalhe(a.id);
  });
  el.querySelector('.btn-export').addEventListener('click', () => {
    mostrar('exportar');
    renderExportar(a.id);
  });
}

function renderCriar() {
  mostrar('criar');
  const el = document.getElementById('criar');
  el.innerHTML = `
    <h2>Criar Arte</h2>
    <form id="formCriar">
      <input type="text" id="cTitulo" placeholder="Título" required>
      <input type="text" id="cAutor" placeholder="Autor" required>
      <input type="number" id="cLargura" placeholder="Largura" min="1" required>
      <input type="number" id="cAltura" placeholder="Altura" min="1" required>
      <input type="text" id="cPaleta" placeholder="Paleta (ex: #fff,#000)" required>
      <input type="text" id="cTags" placeholder="Tags (ex: natureza,arma)">
      <textarea id="cPixels" placeholder="Pixels codificados (ex: AAAA)" required></textarea>
      <button type="submit">Criar</button>
    </form>`;
  el.querySelector('#formCriar').addEventListener('submit', async e => {
    e.preventDefault();
    const arte = {
      titulo: document.getElementById('cTitulo').value,
      autor: document.getElementById('cAutor').value,
      largura: parseInt(document.getElementById('cLargura').value, 10) || 8,
      altura: parseInt(document.getElementById('cAltura').value, 10) || 8,
      paleta: document.getElementById('cPaleta').value.split(',').map(s => s.trim()).filter(Boolean),
      pixels: document.getElementById('cPixels').value,
      tags: document.getElementById('cTags').value.split(',').map(s => s.trim()).filter(Boolean),
      curtidas: 0,
      comentarios: []
    };
    const criada = await criarArte(arte);
    alert('Arte criada: ' + criada.id);
    listarArtes().then(rs => { renderLista(rs); mostrar('lista'); });
  });
}

function renderGaleria() {
  mostrar('galeria');
  destaques().then(ds => {
    const el = document.getElementById('galeria');
    el.innerHTML = `<h2>Galeria de Destaques</h2><div id="grade">${ds.map(a => renderArteCard(a, true)).join('')}</div>`;
    el.querySelectorAll('.btn-ver').forEach(b => b.addEventListener('click', () => abrirDetalhe(b.dataset.id)));
    el.querySelectorAll('.btn-curtir').forEach(b => b.addEventListener('click', async () => {
      await curtirArte(b.dataset.id);
      renderGaleria();
    }));
  });
}

function renderExportar(id) {
  const el = document.getElementById('exportar');
  el.innerHTML = `
    <h2>Exportar Arte ${esc(id)}</h2>
    <button id="expJson">Exportar JSON</button>
    <button id="expPng">Exportar PNG</button>
    <pre id="expResultado"></pre>`;
  el.querySelector('#expJson').addEventListener('click', async () => {
    const d = await exportarArte(id, 'json');
    document.getElementById('expResultado').textContent = JSON.stringify(d, null, 2);
  });
  el.querySelector('#expPng').addEventListener('click', async () => {
    const url = await exportarPng(id);
    if (url) { const a = document.createElement('a'); a.href = url; a.download = 'arte-' + id + '.png'; a.click(); }
    else document.getElementById('expResultado').textContent = 'Export PNG indisponível (offline)';
  });
}

/* ---------- boot ---------- */
(async function boot() {
  // health check rápido (não quebra se offline)
  try {
    const r = await fetch(API_ONLINE);
    apiOk = r.ok;
  } catch { apiOk = false; warnApi('health'); }
  if (!apiOk) {
    const banner = document.getElementById('apiWarn');
    if (banner) banner.classList.remove('hidden');
  }
  listarArtes().then(rs => renderLista(rs));
})();

// navegação
document.querySelectorAll('nav a').forEach(a => {
  a.addEventListener('click', e => {
    e.preventDefault();
    const t = e.target.dataset.section;
    if (t === 'lista') listarArtes().then(rs => { renderLista(rs); mostrar('lista'); });
    if (t === 'detalhe') abrirDetalhe('1');
    if (t === 'criar') renderCriar();
    if (t === 'galeria') renderGaleria();
    if (t === 'exportar') renderExportar('1');
  });
});