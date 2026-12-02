/* Phần chạy của web. Bạn KHÔNG cần sửa file này — nội dung nằm trong noi-dung.js */
(function () {
  'use strict';

  const CD = window.CAI_DAT || {};
  const MUC = window.CAC_MUC || [];
  const BAI = (window.BAI_VIET || []).filter(b => b && b.id && b.tieuDe);
  const $main = document.getElementById('noi-dung');
  const root = document.documentElement;
  const DOI_TUONG = { moi: 'Người mới', cu: 'Người chơi lâu', 'tat-ca': 'Mọi người chơi' };

  /* ---------- Lưu tạm trên máy (an toàn khi bị chặn) ---------- */
  const luu = {
    doc(k, md) { try { const v = localStorage.getItem('sahht:' + k); return v == null ? md : JSON.parse(v); } catch (e) { return md; } },
    ghi(k, v) { try { localStorage.setItem('sahht:' + k, JSON.stringify(v)); } catch (e) {} }
  };

  /* ---------- Tiện ích ---------- */
  const esc = s => String(s == null ? '' : s).replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
  const urlAnToan = u => /^(https?:\/\/|\.?\/?[\w-]+\/|#)/i.test(u) || /^[\w.-]+\.(jpe?g|png|gif|webp|svg)$/i.test(u);
  // **đậm** và [chữ](link)
  function chu(s) {
    return esc(s)
      .replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
      .replace(/\[([^\]]+)\]\(([^)\s]+)\)/g, (m, t, u) => {
        const raw = u.replace(/&amp;/g, '&');
        if (!urlAnToan(raw)) return t;
        const ngoai = /^https?:/i.test(raw);
        return `<a href="${u}"${ngoai ? ' target="_blank" rel="noopener"' : ''}>${t}</a>`;
      });
  }
  const boDau = s => String(s || '').normalize('NFD').replace(/[̀-ͯ]/g, '').replace(/đ/g, 'd').replace(/Đ/g, 'D').toLowerCase();
  const timMuc = id => MUC.find(m => m.id === id);
  const ngay = d => { if (!d) return ''; const p = String(d).split('-'); return p.length === 3 ? `${p[2]}/${p[1]}/${p[0]}` : d; };
  function thongBao(t) {
    const el = document.createElement('div'); el.className = 'thong-bao'; el.textContent = t; el.setAttribute('role', 'status');
    document.body.appendChild(el); setTimeout(() => el.remove(), 2200);
  }
  function youtubeId(u) {
    const m = String(u || '').match(/(?:youtu\.be\/|v=|embed\/|shorts\/)([\w-]{11})/);
    return m ? m[1] : (/^[\w-]{11}$/.test(u || '') ? u : '');
  }
  const nhanDoiTuong = d => `<span class="nhan ${d === 'moi' ? 'moi' : d === 'cu' ? 'cu' : ''}">${DOI_TUONG[d] || DOI_TUONG['tat-ca']}</span>`;
  function theBai(b) {
    const m = timMuc(b.muc);
    return `<li><a href="#/bai/${encodeURIComponent(b.id)}"><b>${esc(b.tieuDe)}</b>
      <span>${esc(b.moTa || '')}</span><br>
      ${m ? `<span class="nhan">${m.bieuTuong} ${esc(m.ten)}</span>` : ''}${nhanDoiTuong(b.doiTuong)}${b.thoiGian ? `<span class="nhan">⏱ ${esc(b.thoiGian)}</span>` : ''}</a></li>`;
  }

  /* ---------- Cài đặt hiển thị ---------- */
  const CO = ['', 'lon', 'rat-lon'];
  function apDung() {
    const t = luu.doc('theme', ''); if (t) root.dataset.theme = t; else delete root.dataset.theme;
    const c = luu.doc('size', ''); if (c) root.dataset.size = c; else delete root.dataset.size;
  }
  document.getElementById('btn-chu').onclick = () => {
    const i = (CO.indexOf(luu.doc('size', '')) + 1) % CO.length; luu.ghi('size', CO[i]); apDung();
    thongBao(['Chữ thường', 'Chữ lớn', 'Chữ rất lớn'][i]);
  };
  document.getElementById('btn-giao-dien').onclick = () => {
    const toi = root.dataset.theme ? root.dataset.theme === 'dark' : matchMedia('(prefers-color-scheme: dark)').matches;
    luu.ghi('theme', toi ? 'light' : 'dark'); apDung();
  };
  apDung();

  /* ---------- Menu ---------- */
  document.getElementById('ten-web').textContent = CD.tenWeb || 'Cẩm Nang';
  const $menu = document.getElementById('menu');
  $menu.innerHTML = `<a href="#/">🏠 Trang chủ</a>` +
    MUC.map(m => `<a href="#/muc/${m.id}">${m.bieuTuong} ${esc(m.ten)}</a>`).join('') +
    `<a href="#/gop-y">💬 Góp ý</a>`;

  /* ---------- Các trang ---------- */
  function trangChu() {
    const moiNhat = [...BAI].sort((a, b) => String(b.capNhat || '').localeCompare(String(a.capNhat || ''))).slice(0, 5);
    return `
      <section class="hero">
        <h1>${esc(CD.tenWeb || 'Cẩm Nang')}</h1>
        <p>${esc(CD.khauHieu || '')}</p>
        <form class="tim" role="search" onsubmit="location.hash='#/tim?q='+encodeURIComponent(this.q.value);return false">
          <input name="q" type="search" placeholder="Tìm: build, sự kiện, vàng…" aria-label="Tìm kiếm">
          <button class="nut" type="submit">Tìm</button>
        </form>
      </section>
      <div class="chon-nhanh">
        <a href="#/doi-tuong/moi"><span>🌱</span>Tôi là người mới<small>Bắt đầu từ những bước cơ bản nhất</small></a>
        <a href="#/doi-tuong/cu"><span>🏆</span>Tôi đã chơi lâu<small>Build nâng cao, tối ưu tài nguyên</small></a>
      </div>
      <h2>Chuyên mục</h2>
      <div class="luoi">${MUC.map(m => `
        <a class="the" href="#/muc/${m.id}"><div class="bt" aria-hidden="true">${m.bieuTuong}</div>
          <h3>${esc(m.ten)}</h3><p>${esc(m.moTa || '')}</p>
          <p><small>${BAI.filter(b => b.muc === m.id).length} bài</small></p></a>`).join('')}
        <a class="the" href="#/gop-y"><div class="bt" aria-hidden="true">💬</div><h3>Góp ý</h3><p>Thấy sai, thiếu hay muốn thêm bài? Hãy cho chúng tôi biết.</p></a>
      </div>
      <h2>Mới cập nhật</h2>
      <ul class="ds-bai">${moiNhat.map(theBai).join('')}</ul>`;
  }

  function locHtml(dang) {
    return `<div class="loc" role="group" aria-label="Lọc theo người chơi">${[['', 'Tất cả'], ['moi', '🌱 Người mới'], ['cu', '🏆 Người chơi lâu']]
      .map(([v, t]) => `<button data-loc="${v}" class="${dang === v ? 'on' : ''}">${t}</button>`).join('')}</div>`;
  }
  const hopDoiTuong = (b, d) => !d || b.doiTuong === d || b.doiTuong === 'tat-ca' || !b.doiTuong;

  function trangMuc(id) {
    const m = timMuc(id); if (!m) return khongThay();
    const d = luu.doc('loc', '');
    const ds = BAI.filter(b => b.muc === id && hopDoiTuong(b, d));
    return `<p class="duong-dan"><a href="#/">Trang chủ</a> › ${esc(m.ten)}</p>
      <h1>${m.bieuTuong} ${esc(m.ten)}</h1><p>${esc(m.moTa || '')}</p>
      ${locHtml(d)}
      ${ds.length ? `<ul class="ds-bai">${ds.map(theBai).join('')}</ul>` : '<p class="muted">Chưa có bài nào phù hợp.</p>'}`;
  }

  function trangDoiTuong(d) {
    const ds = BAI.filter(b => hopDoiTuong(b, d));
    const ten = d === 'moi' ? '🌱 Dành cho người mới' : '🏆 Dành cho người chơi lâu';
    const loiDan = d === 'moi'
      ? 'Đọc theo thứ tự từ trên xuống. Mỗi bài có các bước đánh số, làm xong bước nào thì tích vào bước đó.'
      : 'Các bài chuyên sâu về build, tối ưu tài nguyên và sự kiện.';
    const thuTu = d === 'moi' ? ['nguoi-moi', 'tuong', 'tai-nguyen', 'build', 'su-kien'] : ['build', 'su-kien', 'tai-nguyen', 'tuong', 'nguoi-moi'];
    let html = `<p class="duong-dan"><a href="#/">Trang chủ</a> › ${ten}</p><h1>${ten}</h1><p>${loiDan}</p>`;
    thuTu.forEach(id => {
      const m = timMuc(id); const nhom = ds.filter(b => b.muc === id);
      if (m && nhom.length) html += `<h2>${m.bieuTuong} ${esc(m.ten)}</h2><ul class="ds-bai">${nhom.map(theBai).join('')}</ul>`;
    });
    return html;
  }

  function khoi(k, bId, i) {
    if (typeof k === 'string') return `<p>${chu(k)}</p>`;
    if (!k || typeof k !== 'object') return '';
    if (k.tieuDe) return `<h2>${chu(k.tieuDe)}</h2>`;
    if (Array.isArray(k.buoc)) {
      const xong = luu.doc('xong:' + bId, {});
      return `<ol class="buoc">${k.buoc.map((s, j) => {
        const o = typeof s === 'string' ? { chu: s } : (s || {});
        const key = i + '-' + j, da = !!xong[key];
        return `<li class="${da ? 'xong' : ''}"><label><input type="checkbox" data-buoc="${key}" ${da ? 'checked' : ''} aria-label="Đánh dấu đã làm bước ${j + 1}">
          <span class="noi">${chu(o.chu || '')}</span></label>
          ${o.anh ? `<img src="${esc(o.anh)}" alt="${esc(o.chu || 'Ảnh minh họa')}" loading="lazy">` : ''}</li>`;
      }).join('')}</ol>`;
    }
    if (k.meo) return `<div class="hop meo"><b>💡 Mẹo</b>${chu(k.meo)}</div>`;
    if (k.canhBao) return `<div class="hop canh-bao"><b>⚠️ Lưu ý</b>${chu(k.canhBao)}</div>`;
    if (Array.isArray(k.danhSach)) return `<ul>${k.danhSach.map(x => `<li>${chu(x)}</li>`).join('')}</ul>`;
    if (k.bang && Array.isArray(k.bang.hang)) {
      const cot = k.bang.cot || [];
      return `<div class="bang-cuon" tabindex="0"><table>
        ${cot.length ? `<thead><tr>${cot.map(c => `<th scope="col">${chu(c)}</th>`).join('')}</tr></thead>` : ''}
        <tbody>${k.bang.hang.map(h => `<tr>${(h || []).map(c => `<td>${chu(c)}</td>`).join('')}</tr>`).join('')}</tbody></table></div>`;
    }
    if (k.anh) return `<figure><img src="${esc(k.anh)}" alt="${esc(k.chuThich || 'Ảnh minh họa')}" loading="lazy">${k.chuThich ? `<figcaption>${chu(k.chuThich)}</figcaption>` : ''}</figure>`;
    if ('video' in k) {
      const id = youtubeId(k.video); if (!id) return '';
      return `<div class="video"><iframe src="https://www.youtube-nocookie.com/embed/${id}" title="Video hướng dẫn" loading="lazy" allowfullscreen></iframe></div>`;
    }
    if ('nguon' in k) {
      if (!k.nguon && !k.link) return '';
      const l = k.link && /^https?:/i.test(k.link) ? `<a href="${esc(k.link)}" target="_blank" rel="noopener">${esc(k.nguon || k.link)}</a>` : esc(k.nguon);
      return `<p class="nguon">📚 Nguồn: ${l}</p>`;
    }
    return '';
  }

  function trangBai(id) {
    const b = BAI.find(x => x.id === id); if (!b) return khongThay();
    const m = timMuc(b.muc);
    const cung = BAI.filter(x => x.muc === b.muc), vt = cung.indexOf(b);
    const truoc = cung[vt - 1], sau = cung[vt + 1];
    const tongBuoc = (b.noiDung || []).reduce((s, k) => s + (k && Array.isArray(k.buoc) ? k.buoc.length : 0), 0);
    document.title = `${b.tieuDe} – ${CD.tenWeb || ''}`;
    return `<article class="bai">
      <p class="duong-dan"><a href="#/">Trang chủ</a>${m ? ` › <a href="#/muc/${m.id}">${esc(m.ten)}</a>` : ''}</p>
      <h1>${esc(b.tieuDe)}</h1>
      <div class="thong-tin">${nhanDoiTuong(b.doiTuong)}${b.thoiGian ? `<span class="nhan">⏱ Đọc ${esc(b.thoiGian)}</span>` : ''}${b.capNhat ? `<span class="nhan">🗓 Cập nhật ${esc(ngay(b.capNhat))}</span>` : ''}
        ${tongBuoc ? `<p class="tien-do" id="tien-do"></p>` : ''}</div>
      ${b.mau ? '<p class="ghi-chu-mau">📝 Đây là bài mẫu. Hãy thay bằng nội dung thật trong file <b>noi-dung.js</b>.</p>' : ''}
      ${(b.noiDung || []).map((k, i) => khoi(k, b.id, i)).join('')}
      <div class="hanh-dong">
        <button class="nut phu" data-act="chia-se">🔗 Chia sẻ</button>
        <button class="nut phu" data-act="in">🖨 In / Lưu PDF</button>
        <a class="nut phu" href="#/gop-y?bai=${encodeURIComponent(b.id)}">✏️ Báo sai / góp ý bài này</a>
      </div>
      <nav class="chuyen" aria-label="Bài khác">
        ${truoc ? `<a href="#/bai/${encodeURIComponent(truoc.id)}"><small>← Bài trước</small>${esc(truoc.tieuDe)}</a>` : ''}
        ${sau ? `<a class="sau" href="#/bai/${encodeURIComponent(sau.id)}"><small>Bài tiếp →</small>${esc(sau.tieuDe)}</a>` : ''}
      </nav>
    </article>`;
  }

  function capNhatTienDo(bId) {
    const el = document.getElementById('tien-do'); if (!el) return;
    const tong = $main.querySelectorAll('[data-buoc]').length;
    const da = $main.querySelectorAll('[data-buoc]:checked').length;
    el.textContent = da ? `✅ Bạn đã làm ${da}/${tong} bước` : `Có ${tong} bước. Làm xong bước nào thì tích vào ô của bước đó.`;
  }

  function trangTim(q) {
    const k = boDau(q).trim();
    const ds = k ? BAI.map(b => {
      const tieuDe = boDau(b.tieuDe), mo = boDau(b.moTa), than = boDau(JSON.stringify(b.noiDung || ''));
      const tu = k.split(/\s+/);
      if (!tu.every(t => tieuDe.includes(t) || mo.includes(t) || than.includes(t))) return null;
      return { b, diem: tu.reduce((s, t) => s + (tieuDe.includes(t) ? 3 : 0) + (mo.includes(t) ? 2 : 0) + 1, 0) };
    }).filter(Boolean).sort((a, c) => c.diem - a.diem).map(x => x.b) : [];
    return `<h1>🔍 Tìm kiếm</h1>
      <form class="tim" role="search" onsubmit="location.hash='#/tim?q='+encodeURIComponent(this.q.value);return false">
        <input name="q" type="search" value="${esc(q)}" placeholder="Gõ có dấu hoặc không dấu đều được" aria-label="Tìm kiếm" autofocus>
        <button class="nut" type="submit">Tìm</button>
      </form>
      ${k ? `<p class="muted">${ds.length} kết quả cho “${esc(q)}”</p>${ds.length ? `<ul class="ds-bai">${ds.map(theBai).join('')}</ul>` : '<p>Không tìm thấy bài nào. Thử từ khác, hoặc <a href="#/gop-y">đề xuất bài mới</a>.</p>'}` : ''}`;
  }

  function trangGopY(baiId) {
    const g = CD.gopY || {};
    const b = BAI.find(x => x.id === baiId);
    const kenh = [
      g.googleForm && `<a class="nut" href="${esc(g.googleForm)}" target="_blank" rel="noopener">📝 Điền phiếu góp ý</a>`,
      g.facebook && `<a class="nut phu" href="${esc(g.facebook)}" target="_blank" rel="noopener">Facebook</a>`,
      g.zalo && `<a class="nut phu" href="${esc(g.zalo)}" target="_blank" rel="noopener">Zalo</a>`,
      g.discord && `<a class="nut phu" href="${esc(g.discord)}" target="_blank" rel="noopener">Discord</a>`
    ].filter(Boolean).join('');
    return `<p class="duong-dan"><a href="#/">Trang chủ</a> › Góp ý</p>
      <h1>💬 Góp ý</h1>
      <p>Bài nào khó hiểu, thông tin nào đã cũ, hay bạn muốn có thêm bài gì, hãy cho chúng tôi biết. Mọi góp ý đều được đọc.</p>
      ${kenh ? `<div class="kenh">${kenh}</div>` : ''}
      ${g.email ? `<form class="form" id="form-gop-y">
        <div><label for="gy-loai">Bạn muốn</label>
          <select id="gy-loai"><option>Báo thông tin sai / cũ</option><option>Đề xuất bài mới</option><option>Bài khó hiểu</option><option>Ý kiến khác</option></select></div>
        <div><label for="gy-bai">Về bài</label><input id="gy-bai" value="${b ? esc(b.tieuDe) : ''}" placeholder="(không bắt buộc)"></div>
        <div><label for="gy-nd">Nội dung</label><textarea id="gy-nd" rows="5" required placeholder="Viết thoải mái, không cần câu chữ hay"></textarea></div>
        <button class="nut" type="submit">Gửi qua email</button>
        <p class="muted">Bấm Gửi sẽ mở ứng dụng email trên máy của bạn, nội dung đã điền sẵn.</p>
      </form>` : ''}
      ${!kenh && !g.email ? '<p class="ghi-chu-mau">Chủ web chưa cài kênh góp ý. Mở file <b>noi-dung.js</b> và điền vào mục <b>gopY</b> (Google Form, email, Facebook, Zalo…).</p>' : ''}`;
  }

  const khongThay = () => `<h1>Không tìm thấy trang</h1><p><a class="nut" href="#/">Về trang chủ</a></p>`;

  /* ---------- Điều hướng ---------- */
  function chay() {
    const h = decodeURIComponent(location.hash.replace(/^#\/?/, ''));
    const [duong, qs] = h.split('?');
    const p = duong.split('/');
    const tham = new URLSearchParams(qs || '');
    document.title = CD.tenWeb || 'Cẩm Nang';
    let html, menuOn = '#/';
    if (!p[0]) html = trangChu();
    else if (p[0] === 'muc') { html = trangMuc(p[1]); menuOn = '#/muc/' + p[1]; }
    else if (p[0] === 'bai') { html = trangBai(p.slice(1).join('/')); const b = BAI.find(x => x.id === p.slice(1).join('/')); if (b) menuOn = '#/muc/' + b.muc; }
    else if (p[0] === 'doi-tuong') html = trangDoiTuong(p[1] === 'cu' ? 'cu' : 'moi');
    else if (p[0] === 'tim') html = trangTim(tham.get('q') || '');
    else if (p[0] === 'gop-y') { html = trangGopY(tham.get('bai')); menuOn = '#/gop-y'; }
    else html = khongThay();
    $main.innerHTML = html;
    $menu.querySelectorAll('a').forEach(a => {
      const on = a.getAttribute('href') === menuOn; a.classList.toggle('on', on);
      if (on) { a.setAttribute('aria-current', 'page'); a.scrollIntoView({ block: 'nearest', inline: 'center' }); } else a.removeAttribute('aria-current');
    });
    if (p[0] === 'bai') capNhatTienDo(p.slice(1).join('/'));
    window.scrollTo(0, 0);
    $main.focus({ preventScroll: true });
  }

  /* ---------- Sự kiện trong trang ---------- */
  $main.addEventListener('change', e => {
    const cb = e.target.closest('[data-buoc]'); if (!cb) return;
    const bId = decodeURIComponent(location.hash.replace(/^#\/bai\//, ''));
    const xong = luu.doc('xong:' + bId, {});
    if (cb.checked) xong[cb.dataset.buoc] = 1; else delete xong[cb.dataset.buoc];
    luu.ghi('xong:' + bId, xong);
    cb.closest('li').classList.toggle('xong', cb.checked);
    capNhatTienDo(bId);
  });
  $main.addEventListener('click', e => {
    const loc = e.target.closest('[data-loc]');
    if (loc) { luu.ghi('loc', loc.dataset.loc); chay(); return; }
    const act = e.target.closest('[data-act]'); if (!act) return;
    if (act.dataset.act === 'in') window.print();
    if (act.dataset.act === 'chia-se') {
      const d = { title: document.title, url: location.href };
      if (navigator.share) navigator.share(d).catch(() => {});
      else if (navigator.clipboard) navigator.clipboard.writeText(location.href).then(() => thongBao('Đã chép link, dán vào Zalo/Facebook để gửi'), () => prompt('Chép link này:', location.href));
      else prompt('Chép link này:', location.href);
    }
  });
  $main.addEventListener('submit', e => {
    if (e.target.id !== 'form-gop-y') return;
    e.preventDefault();
    const loai = document.getElementById('gy-loai').value, bai = document.getElementById('gy-bai').value, nd = document.getElementById('gy-nd').value;
    const body = `Loại: ${loai}\nBài: ${bai || '(không ghi)'}\n\n${nd}`;
    location.href = `mailto:${CD.gopY.email}?subject=${encodeURIComponent('[Góp ý cẩm nang] ' + loai)}&body=${encodeURIComponent(body)}`;
  });

  window.addEventListener('hashchange', chay);
  chay();

  /* ---------- Cho phép cài lên màn hình chính và xem khi không có mạng ---------- */
  if ('serviceWorker' in navigator && location.protocol === 'https:') {
    navigator.serviceWorker.register('sw.js').catch(() => {});
  }
})();
