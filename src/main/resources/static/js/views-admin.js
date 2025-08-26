window.TravelTour = window.TravelTour || {};
window.TravelTour.views = window.TravelTour.views || {};

(function (TT) {
  const esc = TT.escapeHtml;

  TT.views.renderAdmin = async function (container) {
    const user = TT.getUser();
    if (!user) {
      window.location.hash = '#/auth?redirect=' + encodeURIComponent('#/admin');
      return;
    }
    if (!TT.isStaffOrAdmin()) {
      container.innerHTML = `
        <div class="container py-5 text-center">
          <h1 class="fs-3 fw-bold">Không đủ quyền truy cập</h1>
          <p class="small text-ink-700 mt-2">Khu vực này chỉ dành cho Quản trị viên (ADMIN) và Nhân viên điều hành (EMPLOYEE).</p>
          <a href="#/" class="btn btn-pine rounded-pill px-4 mt-3">Quay về trang chủ</a>
        </div>`;
      return;
    }

    const state = {
      tab: 'overview',
      tours: [],
      slots: [],
      bookings: [],
      promotions: [],
      categories: [],
      destinations: [],
      locations: [],
      users: [],
      auditLogs: [],
      feedback: null,
    };

    const loadAll = async () => {
      const [t, sl, bk, pr, c, d, l, u, a] = await Promise.all([
        TT.api.getTours().catch(() => []),
        TT.api.getAllSlots().catch(() => []),
        TT.api.getAllBookings().then((p) => p.content).catch(() => []),
        TT.api.getAllPromotions().catch(() => []),
        TT.api.getCategories().catch(() => []),
        TT.api.getDestinations().catch(() => []),
        TT.api.getLocations().catch(() => []),
        TT.api.getAllUsers().catch(() => []),
        TT.api.getAuditLogs().catch(() => []),
      ]);
      state.tours = t;
      state.slots = sl;
      state.bookings = bk;
      state.promotions = pr;
      state.categories = c;
      state.destinations = d;
      state.locations = l;
      state.users = u;
      state.auditLogs = a;
      render();
    };

    const render = () => {
      const paidRevenue = state.bookings
        .filter((b) => b.paymentStatus === 'PAID')
        .reduce((sum, b) => sum + (b.totalAmount || 0), 0);

      const tabs = [
        { id: 'overview', label: 'Tổng quan' },
        { id: 'bookings', label: `Đơn đặt chỗ (${state.bookings.length})` },
        { id: 'slots', label: `Lịch khởi hành (${state.slots.length})` },
        { id: 'tours', label: `Tour (${state.tours.length})` },
        { id: 'destinations', label: `Điểm đến (${state.destinations.length})` },
        { id: 'categories', label: `Danh mục (${state.categories.length})` },
        { id: 'users', label: `Người dùng (${state.users.length})` },
      ];

      let bodyHtml = '';

      if (state.tab === 'overview') {
        bodyHtml = `
          <div class="row g-3 mt-1">
            <div class="col-6 col-lg-3"><div class="tt-surface p-3"><span class="small text-ink-500">Doanh thu đã thu</span><div class="font-display fs-4 fw-extrabold text-pine-900 tabular-nums mt-1">${TT.formatCurrency(paidRevenue)}</div></div></div>
            <div class="col-6 col-lg-3"><div class="tt-surface p-3"><span class="small text-ink-500">Đơn đặt chỗ</span><div class="font-display fs-4 fw-extrabold text-pine-900 tabular-nums mt-1">${state.bookings.length}</div></div></div>
            <div class="col-6 col-lg-3"><div class="tt-surface p-3"><span class="small text-ink-500">Đợt khởi hành</span><div class="font-display fs-4 fw-extrabold text-pine-900 tabular-nums mt-1">${state.slots.length}</div></div></div>
            <div class="col-6 col-lg-3"><div class="tt-surface p-3"><span class="small text-ink-500">Tour / Tài khoản</span><div class="font-display fs-4 fw-extrabold text-pine-900 tabular-nums mt-1">${state.tours.length} / ${state.users.length}</div></div></div>
          </div>
          <div class="tt-surface overflow-hidden mt-4">
            <div class="px-4 py-3 border-bottom fw-bold">Nhật ký hệ thống gần đây (Audit Logs)</div>
            <div class="table-responsive">
              <table class="table table-sm table-hover align-middle mb-0 small">
                <thead class="table-light"><tr><th class="px-3">Thời gian</th><th>Hành động</th><th>Đối tượng</th><th>Người thực hiện</th></tr></thead>
                <tbody>
                  ${state.auditLogs.length ? state.auditLogs.map((l) => `<tr><td class="px-3 tabular-nums">${TT.formatDateVi(l.timestamp)}</td><td class="fw-semibold text-pine-900">${esc(l.action)}</td><td>${esc(l.entityType)}</td><td>${esc(l.userName || 'Hệ thống')}</td></tr>`).join('') : '<tr><td colspan="4" class="text-center py-4 text-ink-500">Chưa có bản ghi</td></tr>'}
                </tbody>
              </table>
            </div>
          </div>`;
      } else if (state.tab === 'bookings') {
        bodyHtml = `
          <div class="tt-surface overflow-hidden mt-3">
            <div class="table-responsive">
              <table class="table table-sm table-hover align-middle mb-0 small">
                <thead class="table-light"><tr><th class="px-3">Mã đơn</th><th>Khách hàng</th><th>Hành trình</th><th>Thanh toán</th><th>Tổng tiền</th><th class="text-end px-3">Chi tiết</th></tr></thead>
                <tbody>
                  ${state.bookings
                    .map(
                      (b) => `
                    <tr>
                      <td class="px-3 fw-bold tabular-nums">#${b.bookingId}</td>
                      <td><div class="fw-semibold">${esc(b.customer?.fullName || '')}</div><div class="text-ink-500" style="font-size:0.72rem">${esc(b.customer?.email || '')}</div></td>
                      <td><div>${esc(b.slot?.tour?.tourName || '')}</div><div class="text-ink-500 tabular-nums" style="font-size:0.72rem">${TT.formatDateVi(b.slot?.startDateTime)} · ${b.numberOfPeople} khách</div></td>
                      <td><span class="tt-pill ${b.paymentStatus === 'PAID' ? 'tt-status-available' : b.status === 'CANCELLED' ? 'tt-status-cancelled' : 'tt-status-full'}" style="font-size:0.7rem">${esc(b.paymentStatus)} ${b.payment ? '(' + esc(b.payment.method) + ')' : ''}</span></td>
                      <td class="fw-bold text-pine-900 tabular-nums">${TT.formatCurrency(b.totalAmount)}</td>
                      <td class="text-end px-3"><a href="#/bookings/${b.bookingId}" class="btn btn-outline-pine btn-sm py-0 px-2" style="font-size:0.75rem">Hóa đơn & Vé</a></td>
                    </tr>`
                    )
                    .join('')}
                </tbody>
              </table>
            </div>
          </div>`;
      } else if (state.tab === 'slots') {
        bodyHtml = `
          <div class="row g-4 mt-1">
            <div class="col-lg-8">
              <div class="tt-surface overflow-hidden">
                <div class="table-responsive">
                  <table class="table table-sm table-hover align-middle mb-0 small">
                    <thead class="table-light"><tr><th class="px-3">Đợt</th><th>Hành trình</th><th>Khởi hành</th><th>Ghế trống</th><th>HDV</th></tr></thead>
                    <tbody>
                      ${state.slots.map((s) => `<tr><td class="px-3 fw-bold tabular-nums">#${s.id}</td><td>${esc(s.tourName)}</td><td class="tabular-nums">${TT.formatDateVi(s.startDateTime)}</td><td class="fw-semibold text-success tabular-nums">${s.availableSeats}/${s.totalSeats}</td><td>${esc(s.assignedGuideName)}</td></tr>`).join('')}
                    </tbody>
                  </table>
                </div>
              </div>
            </div>
            <div class="col-lg-4 d-flex flex-column gap-3">
              <form id="admin-slot-form" class="tt-surface p-3 d-flex flex-column gap-2">
                <h3 class="fs-6 fw-bold mb-1">Mở đợt khởi hành mới</h3>
                <select name="tourId" class="form-select form-select-sm tt-input-soft" required>
                  ${state.tours.map((t) => `<option value="${t.id}">${esc(t.tourName)}</option>`).join('')}
                </select>
                <div class="row g-2">
                  <div class="col-6"><input type="datetime-local" name="startDateTime" value="2027-01-20T07:30" class="form-control form-control-sm tt-input-soft" required /></div>
                  <div class="col-6"><input type="datetime-local" name="endDateTime" value="2027-01-22T18:00" class="form-control form-control-sm tt-input-soft" required /></div>
                </div>
                <input type="number" name="totalSeats" value="16" min="1" max="50" class="form-control form-control-sm tt-input-soft" placeholder="Tổng số ghế" required />
                <button type="submit" class="btn btn-pine btn-sm">Tạo lịch & Đồng bộ ghế</button>
              </form>

              <form id="admin-promo-form" class="tt-surface p-3 d-flex flex-column gap-2">
                <h3 class="fs-6 fw-bold mb-1">Mã ưu đãi (${state.promotions.length})</h3>
                <div class="d-flex flex-wrap gap-1">${state.promotions.map((p) => `<span class="tt-pill" style="background:var(--tt-pine-100);color:var(--tt-pine-900);font-size:0.7rem">${esc(p.code)} (-${p.discountPercent}%)</span>`).join('')}</div>
                <input name="code" class="form-control form-control-sm tt-input-soft" placeholder="Mã mới (vd: TET2027)" required />
                <div class="row g-2">
                  <div class="col-6"><input type="number" name="discountPercent" value="10" min="1" max="80" class="form-control form-control-sm tt-input-soft" placeholder="% giảm" required /></div>
                  <div class="col-6"><input type="number" name="usageLimit" value="100" min="1" class="form-control form-control-sm tt-input-soft" placeholder="Số lượt" required /></div>
                </div>
                <button type="submit" class="btn btn-vermilion btn-sm">Tạo mã ưu đãi</button>
              </form>
            </div>
          </div>`;
      } else if (state.tab === 'tours') {
        bodyHtml = `
          <div class="row g-4 mt-1">
            <div class="col-lg-8">
              <div class="tt-surface overflow-hidden">
                <div class="table-responsive">
                  <table class="table table-sm table-hover align-middle mb-0 small">
                    <thead class="table-light"><tr><th class="px-3">Tên tour</th><th>Điểm đến</th><th>Giá</th><th class="text-end px-3">Thao tác</th></tr></thead>
                    <tbody>
                      ${state.tours
                        .map(
                          (t) => `
                        <tr>
                          <td class="px-3 fw-semibold">${esc(t.tourName)}</td>
                          <td>${esc(t.destination?.destinationName || '—')}</td>
                          <td class="fw-bold text-pine-900 tabular-nums">${TT.formatCurrency(t.price)}</td>
                          <td class="text-end px-3">
                            ${user.role === 'ADMIN' ? `<button type="button" data-del-tour="${t.id}" class="btn btn-link btn-sm text-danger p-0 text-decoration-none">Xóa</button>` : ''}
                          </td>
                        </tr>`
                        )
                        .join('')}
                    </tbody>
                  </table>
                </div>
              </div>
            </div>
            <div class="col-lg-4">
              <form id="admin-tour-form" class="tt-surface p-3 d-flex flex-column gap-2">
                <h3 class="fs-6 fw-bold mb-1">Thêm hành trình mới</h3>
                <input name="tourName" minlength="3" class="form-control form-control-sm tt-input-soft" placeholder="Tên tour" required />
                <div class="row g-2">
                  <div class="col-6"><select name="categoryId" class="form-select form-select-sm tt-input-soft" required>${state.categories.map((c) => `<option value="${c.id}">${esc(c.categoryName)}</option>`).join('')}</select></div>
                  <div class="col-6"><select name="destinationId" class="form-select form-select-sm tt-input-soft" required>${state.destinations.map((d) => `<option value="${d.id}">${esc(d.destinationName)}</option>`).join('')}</select></div>
                </div>
                <select name="departureLocationId" class="form-select form-select-sm tt-input-soft" required>${state.locations.map((l) => `<option value="${l.id}">${esc(l.locationName)} (${esc(l.city)})</option>`).join('')}</select>
                <div class="row g-2">
                  <div class="col-4"><input type="number" name="price" value="4500000" class="form-control form-control-sm tt-input-soft" placeholder="Giá" required /></div>
                  <div class="col-4"><input type="number" name="duration" value="3" class="form-control form-control-sm tt-input-soft" placeholder="Ngày" required /></div>
                  <div class="col-4"><input type="number" name="maxParticipant" value="18" class="form-control form-control-sm tt-input-soft" placeholder="Khách" required /></div>
                </div>
                <div class="row g-2">
                  <div class="col-6"><input type="date" name="startDate" value="2027-01-15" class="form-control form-control-sm tt-input-soft" required /></div>
                  <div class="col-6"><input type="date" name="endDate" value="2027-01-17" class="form-control form-control-sm tt-input-soft" required /></div>
                </div>
                <select name="images" class="form-select form-select-sm tt-input-soft">
                  <option value="/images/hero-halong.jpg">Ảnh Vịnh Hạ Long</option>
                  <option value="/images/dest-hoian.jpg">Ảnh Phố cổ Hội An</option>
                  <option value="/images/dest-sapa.jpg">Ảnh Sa Pa</option>
                  <option value="/images/dest-phuquoc.jpg">Ảnh Phú Quốc</option>
                  <option value="/images/dest-ninhbinh.jpg">Ảnh Tràng An — Ninh Bình</option>
                  <option value="/images/dest-dalat.jpg">Ảnh Cao Nguyên Đà Lạt</option>
                </select>
                <textarea name="description" rows="2" class="form-control form-control-sm tt-input-soft" placeholder="Mô tả ngắn"></textarea>
                <button type="submit" class="btn btn-vermilion btn-sm">Lưu hành trình mới</button>
              </form>
            </div>
          </div>`;
      } else if (state.tab === 'destinations') {
        bodyHtml = `
          <div class="row g-4 mt-1">
            <div class="col-lg-7">
              <div class="tt-surface p-3">
                <h3 class="fs-6 fw-bold mb-2">Điểm đến (${state.destinations.length})</h3>
                <div class="list-group list-group-flush small">
                  ${state.destinations.map((d) => `<div class="list-group-item px-0 d-flex justify-content-between"><div><strong>${esc(d.destinationName)}</strong><div class="text-ink-500">${esc(d.location?.city || '')}, ${esc(d.location?.country || '')}</div></div><span class="tt-pill tt-status-neutral tabular-nums">Điểm: ${d.popularityScore ?? 0}</span></div>`).join('')}
                </div>
              </div>
            </div>
            <div class="col-lg-5 d-flex flex-column gap-3">
              <form id="admin-loc-form" class="tt-surface p-3 d-flex flex-column gap-2">
                <h3 class="fs-6 fw-bold mb-1">Thêm địa điểm (Location)</h3>
                <input name="locationName" minlength="3" class="form-control form-control-sm tt-input-soft" placeholder="Tên địa điểm" required />
                <div class="row g-2">
                  <div class="col-6"><input name="city" class="form-control form-control-sm tt-input-soft" placeholder="Thành phố" required /></div>
                  <div class="col-6"><input name="country" value="Việt Nam" class="form-control form-control-sm tt-input-soft" required /></div>
                </div>
                <button type="submit" class="btn btn-pine btn-sm">Thêm địa điểm</button>
              </form>
              <form id="admin-dest-form" class="tt-surface p-3 d-flex flex-column gap-2">
                <h3 class="fs-6 fw-bold mb-1">Thêm điểm đến (Destination)</h3>
                <input name="destinationName" minlength="3" class="form-control form-control-sm tt-input-soft" placeholder="Tên điểm đến" required />
                <select name="locationId" class="form-select form-select-sm tt-input-soft" required>${state.locations.map((l) => `<option value="${l.id}">${esc(l.locationName)} (${esc(l.city)})</option>`).join('')}</select>
                <input name="attractions" class="form-control form-control-sm tt-input-soft" placeholder="Điểm nổi bật (phân cách dấu phẩy)" />
                <button type="submit" class="btn btn-vermilion btn-sm">Thêm điểm đến</button>
              </form>
            </div>
          </div>`;
      } else if (state.tab === 'categories') {
        bodyHtml = `
          <div class="row g-4 mt-1">
            <div class="col-lg-7">
              <div class="tt-surface p-3">
                <div class="list-group list-group-flush small">
                  ${state.categories.map((c) => `<div class="list-group-item px-0 d-flex justify-content-between align-items-center"><div><strong>${esc(c.categoryName)}</strong><div class="text-ink-500">${esc(c.description || '')}</div></div><span class="tt-pill tt-status-available">Đang bật</span></div>`).join('')}
                </div>
              </div>
            </div>
            <div class="col-lg-5">
              <form id="admin-cat-form" class="tt-surface p-3 d-flex flex-column gap-2">
                <h3 class="fs-6 fw-bold mb-1">Thêm danh mục tour</h3>
                <input name="categoryName" minlength="3" class="form-control form-control-sm tt-input-soft" placeholder="Tên danh mục" required />
                <textarea name="description" rows="2" class="form-control form-control-sm tt-input-soft" placeholder="Mô tả"></textarea>
                <button type="submit" class="btn btn-vermilion btn-sm">Tạo danh mục</button>
              </form>
            </div>
          </div>`;
      } else if (state.tab === 'users') {
        bodyHtml = `
          <div class="tt-surface overflow-hidden mt-3">
            <div class="table-responsive">
              <table class="table table-sm table-hover align-middle mb-0 small">
                <thead class="table-light"><tr><th class="px-3">Tài khoản</th><th>Họ tên</th><th>Email</th><th>Vai trò</th><th>Trạng thái</th><th class="text-end px-3">Thao tác</th></tr></thead>
                <tbody>
                  ${state.users
                    .map(
                      (u) => `
                    <tr>
                      <td class="px-3 fw-semibold">${esc(u.username)}</td>
                      <td>${esc(u.fullName || '')}</td>
                      <td>${esc(u.email || '')}</td>
                      <td><span class="tt-pill" style="background:var(--tt-pine-100);color:var(--tt-pine-900);font-size:0.7rem">${esc(u.role)}</span></td>
                      <td><span class="tt-pill ${u.enabled ? 'tt-status-available' : 'tt-status-cancelled'}" style="font-size:0.7rem">${u.enabled ? 'Hoạt động' : 'Đã khóa'}</span></td>
                      <td class="text-end px-3">
                        ${u.id !== user.id && user.role === 'ADMIN' ? `<button type="button" data-toggle-user="${u.id}" data-enabled="${!u.enabled}" class="btn btn-outline-secondary btn-sm py-0 px-2" style="font-size:0.72rem">${u.enabled ? 'Khóa' : 'Mở khóa'}</button>` : ''}
                      </td>
                    </tr>`
                    )
                    .join('')}
                </tbody>
              </table>
            </div>
          </div>`;
      }

      container.innerHTML = `
        <div class="container py-4">
          <div class="d-flex flex-column flex-sm-row justify-content-between align-items-sm-center gap-3 border-bottom pb-3">
            <div>
              <h1 class="fs-3 fw-extrabold mb-0">Bảng điều hành Travel Tour</h1>
              <p class="small text-ink-500 mb-0">Đồng bộ trực tiếp PostgreSQL & Redis · Phiên: ${esc(user.username)} (${esc(user.role)})</p>
            </div>
            <button type="button" id="admin-refresh" class="btn btn-light border btn-sm d-inline-flex align-items-center gap-1">
              <i data-lucide="refresh-cw" style="width:14px;height:14px"></i>
              <span>Làm mới</span>
            </button>
          </div>

          <div class="d-flex flex-wrap gap-2 mt-3" role="tablist">
            ${tabs.map((t) => `<button type="button" data-admin-tab="${t.id}" class="btn btn-sm rounded-3 ${state.tab === t.id ? 'btn-pine' : 'btn-light border text-ink-700'}">${esc(t.label)}</button>`).join('')}
          </div>

          ${state.feedback ? `<div class="alert ${state.feedback.type === 'ok' ? 'alert-success' : 'alert-danger'} mt-3 py-2 px-3 small">${esc(state.feedback.text)}</div>` : ''}

          ${bodyHtml}
        </div>`;

      if (window.lucide) window.lucide.createIcons();

      container.querySelector('#admin-refresh')?.addEventListener('click', loadAll);
      container.querySelectorAll('[data-admin-tab]').forEach((btn) => {
        btn.addEventListener('click', () => {
          state.tab = btn.dataset.adminTab;
          render();
        });
      });

      container.querySelectorAll('[data-del-tour]').forEach((btn) => {
        btn.addEventListener('click', async () => {
          if (!window.confirm('Xác nhận xóa tour này?')) return;
          try {
            await TT.api.deleteTour(Number(btn.dataset.delTour));
            state.feedback = { type: 'ok', text: 'Đã xóa hành trình.' };
            await loadAll();
          } catch (err) {
            state.feedback = { type: 'err', text: err.message };
            render();
          }
        });
      });

      container.querySelectorAll('[data-toggle-user]').forEach((btn) => {
        btn.addEventListener('click', async () => {
          try {
            await TT.api.toggleUserStatus(Number(btn.dataset.toggleUser), btn.dataset.enabled === 'true');
            state.feedback = { type: 'ok', text: 'Đã cập nhật trạng thái tài khoản.' };
            await loadAll();
          } catch (err) {
            state.feedback = { type: 'err', text: err.message };
            render();
          }
        });
      });

      container.querySelector('#admin-tour-form')?.addEventListener('submit', async (e) => {
        e.preventDefault();
        const fd = new FormData(e.target);
        try {
          await TT.api.createTour({
            tourName: fd.get('tourName'),
            categoryId: Number(fd.get('categoryId')),
            destinationId: Number(fd.get('destinationId')),
            departureLocationId: Number(fd.get('departureLocationId')),
            price: Number(fd.get('price')),
            duration: Number(fd.get('duration')),
            maxParticipant: Number(fd.get('maxParticipant')),
            startDate: fd.get('startDate'),
            endDate: fd.get('endDate'),
            status: 'AVAILABLE',
            images: fd.get('images'),
            description: fd.get('description'),
          });
          state.feedback = { type: 'ok', text: 'Đã thêm hành trình mới thành công.' };
          await loadAll();
        } catch (err) {
          state.feedback = { type: 'err', text: err.message };
          render();
        }
      });

      container.querySelector('#admin-slot-form')?.addEventListener('submit', async (e) => {
        e.preventDefault();
        const fd = new FormData(e.target);
        try {
          await TT.api.createSlot({
            tourId: Number(fd.get('tourId')),
            startDateTime: fd.get('startDateTime') + ':00',
            endDateTime: fd.get('endDateTime') + ':00',
            totalSeats: Number(fd.get('totalSeats')),
          });
          state.feedback = { type: 'ok', text: 'Đã mở đợt khởi hành và khởi tạo ghế trên Redis.' };
          await loadAll();
        } catch (err) {
          state.feedback = { type: 'err', text: err.message };
          render();
        }
      });

      container.querySelector('#admin-promo-form')?.addEventListener('submit', async (e) => {
        e.preventDefault();
        const fd = new FormData(e.target);
        try {
          await TT.api.createPromotion({
            code: String(fd.get('code')).toUpperCase(),
            discountPercent: Number(fd.get('discountPercent')),
            usageLimit: Number(fd.get('usageLimit')),
            validDays: 90,
          });
          state.feedback = { type: 'ok', text: 'Đã tạo mã ưu đãi mới.' };
          await loadAll();
        } catch (err) {
          state.feedback = { type: 'err', text: err.message };
          render();
        }
      });

      container.querySelector('#admin-cat-form')?.addEventListener('submit', async (e) => {
        e.preventDefault();
        const fd = new FormData(e.target);
        try {
          await TT.api.createCategory({
            categoryName: fd.get('categoryName'),
            description: fd.get('description'),
            isActive: true,
          });
          state.feedback = { type: 'ok', text: 'Đã tạo danh mục mới.' };
          await loadAll();
        } catch (err) {
          state.feedback = { type: 'err', text: err.message };
          render();
        }
      });

      container.querySelector('#admin-loc-form')?.addEventListener('submit', async (e) => {
        e.preventDefault();
        const fd = new FormData(e.target);
        try {
          await TT.api.createLocation({
            locationName: fd.get('locationName'),
            city: fd.get('city'),
            country: fd.get('country'),
          });
          state.feedback = { type: 'ok', text: 'Đã tạo địa điểm mới.' };
          await loadAll();
        } catch (err) {
          state.feedback = { type: 'err', text: err.message };
          render();
        }
      });

      container.querySelector('#admin-dest-form')?.addEventListener('submit', async (e) => {
        e.preventDefault();
        const fd = new FormData(e.target);
        try {
          await TT.api.createDestination({
            destinationName: fd.get('destinationName'),
            locationId: Number(fd.get('locationId')),
            imageGallery: '/images/dest-hoian.jpg',
            attractions: fd.get('attractions'),
            popularityScore: 95,
          });
          state.feedback = { type: 'ok', text: 'Đã tạo điểm đến mới.' };
          await loadAll();
        } catch (err) {
          state.feedback = { type: 'err', text: err.message };
          render();
        }
      });
    };

    await loadAll();
  };
})(window.TravelTour);
