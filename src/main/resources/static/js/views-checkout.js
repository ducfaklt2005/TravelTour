window.TravelTour = window.TravelTour || {};
window.TravelTour.views = window.TravelTour.views || {};

(function (TT) {
  const esc = TT.escapeHtml;

  const PAYMENT_METHODS = [
    { id: 'VNPAY', label: 'VNPay QR', desc: 'Quét mã qua 40+ ứng dụng ngân hàng & thẻ nội địa', icon: 'qr-code' },
    { id: 'MOMO', label: 'Ví điện tử MoMo', desc: 'Xác nhận tức thì, miễn phí giao dịch', icon: 'smartphone' },
    { id: 'BANK_TRANSFER', label: 'Chuyển khoản VietQR 24/7', desc: 'Chuyển khoản trực tiếp tài khoản doanh nghiệp Travel Tour', icon: 'building-2' },
    { id: 'CASH', label: 'Thanh toán tại văn phòng', desc: 'Giữ chỗ trước và thanh toán tại quầy Travel Tour', icon: 'wallet' },
  ];

  /* =========================================================
     AUTH PAGE (Login & Register + 1-click Demo Accounts)
     ========================================================= */
  TT.views.renderAuth = function (container, queryString) {
    const params = new URLSearchParams(queryString || '');
    const redirectTo = params.get('redirect') || '#/';
    let mode = 'login';

    const render = (errMsg) => {
      container.innerHTML = `
        <div class="container-fluid px-0 flex-grow-1 d-flex">
          <div class="row g-0 w-100">
            <div class="col-lg-6 d-none d-lg-block position-relative overflow-hidden" style="background:var(--tt-pine-950);min-height:calc(100vh - 70px)">
              <img src="/images/dest-hoian.jpg" alt="Phố cổ Hội An rực sáng đèn lồng" class="w-100 h-100 object-fit-cover" />
              <div class="tt-dest-scrim" aria-hidden="true"></div>
              <div class="position-absolute bottom-0 start-0 end-0 p-5 text-white">
                <h2 class="display-6 fw-bold lh-sm">Mỗi chuyến đi bắt đầu từ một lần chạm giữ chỗ minh bạch</h2>
                <p class="mt-3 text-pine-200" style="max-width:28rem">
                  Đăng nhập để đặt chỗ trực tuyến, nhận hóa đơn & vé điện tử QR hoặc chuyển sang cổng quản trị vận hành Travel Tour.
                </p>
              </div>
            </div>

            <div class="col-lg-6 d-flex align-items-center justify-content-center p-4 p-sm-5">
              <div class="w-100" style="max-width:440px">
                <h1 class="fw-extrabold fs-2 mb-1">${mode === 'login' ? 'Đăng nhập tài khoản' : 'Tạo tài khoản mới'}</h1>
                <p class="small text-ink-700 mb-4">
                  ${mode === 'login' ? 'Sử dụng tài khoản khách hàng hoặc quản trị viên Travel Tour.' : 'Đăng ký nhanh tài khoản khách hàng để giữ chỗ và quản lý chuyến đi.'}
                </p>

                <div class="btn-group w-100 p-1 rounded-3 border bg-white mb-4" role="group">
                  <button type="button" id="tab-login" class="btn rounded-2 btn-sm fw-semibold ${mode === 'login' ? 'btn-pine' : 'text-ink-700'}">Đăng nhập</button>
                  <button type="button" id="tab-register" class="btn rounded-2 btn-sm fw-semibold ${mode === 'register' ? 'btn-pine' : 'text-ink-700'}">Đăng ký</button>
                </div>

                ${errMsg ? `<div class="alert alert-danger py-2 px-3 small" role="alert">${esc(errMsg)}</div>` : ''}

                <form id="auth-form" class="d-flex flex-column gap-3">
                  <div>
                    <label for="auth-username" class="form-label small fw-semibold text-ink-700 mb-1">Tên đăng nhập</label>
                    <input id="auth-username" required minlength="3" class="form-control bg-white" placeholder="vd: khachhang hoặc admin" />
                  </div>
                  ${
                    mode === 'register'
                      ? `<div>
                          <label for="auth-fullname" class="form-label small fw-semibold text-ink-700 mb-1">Họ và tên</label>
                          <input id="auth-fullname" required class="form-control bg-white" placeholder="Nguyễn Văn An" />
                        </div>
                        <div class="row g-2">
                          <div class="col-sm-6">
                            <label for="auth-email" class="form-label small fw-semibold text-ink-700 mb-1">Email</label>
                            <input id="auth-email" type="email" required class="form-control bg-white" placeholder="ban@example.com" />
                          </div>
                          <div class="col-sm-6">
                            <label for="auth-phone" class="form-label small fw-semibold text-ink-700 mb-1">Số điện thoại</label>
                            <input id="auth-phone" type="tel" required class="form-control bg-white" placeholder="0912345678" />
                          </div>
                        </div>`
                      : ''
                  }
                  <div>
                    <label for="auth-password" class="form-label small fw-semibold text-ink-700 mb-1">Mật khẩu</label>
                    <input id="auth-password" type="password" required minlength="${mode === 'register' ? 8 : 1}" class="form-control bg-white" placeholder="••••••••" />
                    ${
                      mode === 'register'
                        ? '<div class="form-text">Tối thiểu 8 ký tự: gồm chữ hoa, thường, số và ký tự đặc biệt (vd: Travel123@).</div>'
                        : ''
                    }
                  </div>
                  <button type="submit" id="auth-submit" class="btn btn-vermilion w-100 py-2.5 rounded-3 mt-1">
                    ${mode === 'login' ? 'Đăng nhập' : 'Hoàn tất đăng ký'}
                  </button>
                </form>

                ${
                  mode === 'login'
                    ? `<div class="tt-surface p-3 mt-4">
                        <div class="small fw-semibold text-pine-900 mb-2">Tài khoản mẫu có sẵn dữ liệu thật</div>
                        <div class="d-flex justify-content-between align-items-center gap-2 border-top pt-2">
                          <span style="font-size:0.76rem" class="text-ink-700">Khách hàng (có hóa đơn & vé): <code>khachhang</code> / <code>Travel123@</code></span>
                          <button type="button" id="fill-customer" class="btn btn-vermilion btn-sm rounded-pill px-3 flex-shrink-0" style="font-size:0.72rem">Điền Khách</button>
                        </div>
                        <div class="d-flex justify-content-between align-items-center gap-2 border-top pt-2 mt-2">
                          <span style="font-size:0.76rem" class="text-ink-700">Quản trị viên: <code>admin</code> / <code>Admin123@</code></span>
                          <button type="button" id="fill-admin" class="btn btn-outline-pine btn-sm rounded-pill px-3 flex-shrink-0" style="font-size:0.72rem">Điền Admin</button>
                        </div>
                      </div>`
                    : ''
                }
              </div>
            </div>
          </div>
        </div>`;

      container.querySelector('#tab-login').addEventListener('click', () => {
        mode = 'login';
        render(null);
      });
      container.querySelector('#tab-register').addEventListener('click', () => {
        mode = 'register';
        render(null);
      });

      container.querySelector('#fill-customer')?.addEventListener('click', () => {
        container.querySelector('#auth-username').value = 'khachhang';
        container.querySelector('#auth-password').value = 'Travel123@';
      });
      container.querySelector('#fill-admin')?.addEventListener('click', () => {
        container.querySelector('#auth-username').value = 'admin';
        container.querySelector('#auth-password').value = 'Admin123@';
      });

      container.querySelector('#auth-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        const btn = container.querySelector('#auth-submit');
        btn.disabled = true;
        btn.textContent = 'Đang xử lý...';
        try {
          if (mode === 'login') {
            const auth = await TT.api.login({
              username: container.querySelector('#auth-username').value.trim(),
              password: container.querySelector('#auth-password').value,
            });
            TT.saveAuth(auth);
            TT.renderChrome();
            if (redirectTo === '#/' && (auth.user.role === 'ADMIN' || auth.user.role === 'EMPLOYEE')) {
              window.location.hash = '#/admin';
            } else {
              window.location.hash = redirectTo;
            }
          } else {
            const auth = await TT.api.register({
              username: container.querySelector('#auth-username').value.trim(),
              fullName: container.querySelector('#auth-fullname').value.trim(),
              email: container.querySelector('#auth-email').value.trim(),
              phoneNumber: container.querySelector('#auth-phone').value.trim(),
              password: container.querySelector('#auth-password').value,
            });
            TT.saveAuth(auth);
            TT.renderChrome();
            window.location.hash = redirectTo;
          }
        } catch (err) {
          render(err.message);
        }
      });
    };

    render(null);
  };

  /* =========================================================
     ACCOUNT PAGE (Profile + My Bookings)
     ========================================================= */
  TT.views.renderAccount = async function (container) {
    const user = TT.getUser();
    if (!user) {
      window.location.hash = '#/auth?redirect=' + encodeURIComponent('#/account');
      return;
    }

    container.innerHTML = `<div class="container py-5"><p class="small text-ink-500">Đang tải thông tin tài khoản & chuyến đi...</p></div>`;

    let profile = user;
    let bookings = [];
    try {
      const [prof, bkPage] = await Promise.all([
        TT.api.getProfile().catch(() => user),
        TT.api.getMyBookings().catch(() => ({ content: [] })),
      ]);
      profile = prof;
      bookings = bkPage?.content || [];
      localStorage.setItem('traveltour_user', JSON.stringify(profile));
    } catch {
      // keep fallback
    }

    container.innerHTML = `
      <div class="container py-4 py-md-5">
        <div class="d-flex flex-column flex-sm-row justify-content-between align-items-sm-end gap-3 border-bottom pb-4">
          <div>
            <h1 class="fw-extrabold fs-2 mb-1">Tài khoản & Chuyến đi</h1>
            <p class="small text-ink-700 mb-0">
              Xin chào <strong>${esc(profile.fullName || profile.username)}</strong> · Vai trò:
              <span class="tt-pill" style="background:var(--tt-pine-100);color:var(--tt-pine-900)">${esc(profile.role)}</span>
            </p>
          </div>
          ${
            TT.isStaffOrAdmin()
              ? `<a href="#/admin" class="btn btn-pine rounded-pill px-4 d-inline-flex align-items-center gap-2 small">
                  <i data-lucide="layout-dashboard" style="width:16px;height:16px"></i>
                  <span>Mở Bảng Quản trị</span>
                </a>`
              : ''
          }
        </div>

        <div class="row g-4 mt-2">
          <div class="col-lg-5">
            <section class="tt-surface p-4">
              <h2 class="fs-5 fw-bold mb-3 d-flex align-items-center gap-2">
                <i data-lucide="user" class="text-pine-700" style="width:18px;height:18px"></i>
                <span>Thông tin cá nhân</span>
              </h2>
              <form id="profile-form" class="d-flex flex-column gap-3">
                <div>
                  <label class="form-label small fw-semibold text-ink-500 mb-1">Tên đăng nhập</label>
                  <input class="form-control" value="${esc(profile.username)}" disabled />
                </div>
                <div>
                  <label for="prof-name" class="form-label small fw-semibold text-ink-700 mb-1">Họ và tên</label>
                  <input id="prof-name" class="form-control tt-input-soft" value="${esc(profile.fullName || '')}" />
                </div>
                <div>
                  <label for="prof-email" class="form-label small fw-semibold text-ink-700 mb-1">Email</label>
                  <input id="prof-email" type="email" class="form-control tt-input-soft" value="${esc(profile.email || '')}" />
                </div>
                <div>
                  <label for="prof-phone" class="form-label small fw-semibold text-ink-700 mb-1">Số điện thoại</label>
                  <input id="prof-phone" class="form-control tt-input-soft" value="${esc(profile.phoneNumber || '')}" />
                </div>
                <div id="prof-msg" class="small d-none"></div>
                <button type="submit" class="btn btn-pine rounded-3 px-4 align-self-start">Lưu thay đổi</button>
              </form>
            </section>
          </div>

          <div class="col-lg-7">
            <section class="tt-surface p-4">
              <h2 class="fs-5 fw-bold mb-3 d-flex align-items-center gap-2">
                <i data-lucide="ticket" class="text-vermilion" style="width:18px;height:18px"></i>
                <span>Đơn đặt chỗ của tôi (${bookings.length})</span>
              </h2>
              ${
                bookings.length === 0
                  ? `<div class="rounded-3 p-4 text-center" style="background:var(--tt-mineral-50)">
                      <p class="fw-bold mb-1">Bạn chưa có đơn đặt chỗ nào</p>
                      <p class="small text-ink-700 mb-3">Khám phá các tuyến hành trình đang mở nhận chỗ và nhận vé điện tử ngay.</p>
                      <a href="#/" class="btn btn-vermilion rounded-pill px-4 btn-sm">Khám phá hành trình</a>
                    </div>`
                  : `<div class="list-group list-group-flush">
                      ${bookings
                        .map((b) => {
                          const paid = b.paymentStatus === 'PAID' || b.status === 'CONFIRMED';
                          const cancelled = b.status === 'CANCELLED' || b.status === 'EXPIRED';
                          return `
                            <div class="list-group-item px-0 py-3 d-flex flex-column flex-sm-row justify-content-between align-items-sm-center gap-3">
                              <div>
                                <div class="d-flex flex-wrap align-items-center gap-2">
                                  <span class="small fw-bold text-ink-500 tabular-nums">#${b.bookingId}</span>
                                  <span class="tt-pill ${paid ? 'tt-status-available' : cancelled ? 'tt-status-cancelled' : 'tt-status-full'}" style="font-size:0.7rem">
                                    ${paid ? 'Đã thanh toán' : cancelled ? 'Đã hủy' : 'Chờ thanh toán'}
                                  </span>
                                  ${b.invoice ? `<span class="small text-pine-700 tabular-nums">${esc(b.invoice.invoiceNumber)}</span>` : ''}
                                </div>
                                <div class="font-display fw-bold mt-1">${esc(b.slot?.tour?.tourName || 'Đơn #' + b.bookingId)}</div>
                                <div class="text-ink-500 tabular-nums" style="font-size:0.78rem">
                                  Khởi hành: ${TT.formatDateVi(b.slot?.startDateTime)} · ${b.numberOfPeople} hành khách
                                </div>
                              </div>
                              <div class="d-flex align-items-center gap-3">
                                <span class="font-display fw-bold text-pine-900 tabular-nums">${TT.formatCurrency(b.totalAmount)}</span>
                                <a href="#/bookings/${b.bookingId}" class="btn btn-sm rounded-pill px-3 ${paid ? 'btn-outline-pine' : 'btn-vermilion'}">
                                  ${paid ? 'Hóa đơn & Vé' : cancelled ? 'Chi tiết' : 'Thanh toán'}
                                </a>
                              </div>
                            </div>`;
                        })
                        .join('')}
                    </div>`
              }
            </section>
          </div>
        </div>
      </div>`;

    if (window.lucide) window.lucide.createIcons();

    container.querySelector('#profile-form')?.addEventListener('submit', async (e) => {
      e.preventDefault();
      const msgEl = container.querySelector('#prof-msg');
      try {
        const updated = await TT.api.updateProfile({
          fullName: container.querySelector('#prof-name').value.trim(),
          email: container.querySelector('#prof-email').value.trim(),
          phoneNumber: container.querySelector('#prof-phone').value.trim(),
        });
        localStorage.setItem('traveltour_user', JSON.stringify(updated));
        TT.renderChrome();
        msgEl.className = 'small text-success fw-medium';
        msgEl.textContent = 'Đã cập nhật thông tin hồ sơ thành công.';
      } catch (err) {
        msgEl.className = 'small text-danger fw-medium';
        msgEl.textContent = err.message;
      }
    });
  };

  /* =========================================================
     BOOKING CHECKOUT, PAYMENT, INVOICE & E-TICKETS PAGE
     ========================================================= */
  TT.views.renderBooking = async function (container, bookingId) {
    if (!TT.getUser()) {
      window.location.hash = '#/auth?redirect=' + encodeURIComponent('#/bookings/' + bookingId);
      return;
    }

    const state = {
      booking: null,
      passengers: [],
      passengersSaved: false,
      method: 'VNPAY',
      note: '',
      banner: null,
    };

    const loadAndRender = async () => {
      try {
        const data = await TT.api.getBookingById(bookingId);
        state.booking = data;
        state.passengers = (data.passengers || []).map((p, idx) => ({
          detailId: p.detailId,
          participantName: p.participantName || (idx === 0 ? data.customer?.fullName || '' : ''),
          participantEmail: p.participantEmail || (idx === 0 ? data.customer?.email || '' : ''),
          participantPhone: p.participantPhone || (idx === 0 ? data.customer?.phone || '0912345678' : '0912345678'),
          age: p.age || 28,
          gender: p.gender || 'OTHER',
          specialRequest: p.specialRequest || '',
          seat: p.seat,
          ticket: p.ticket,
        }));
        state.passengersSaved = (data.passengers || []).every((p) => Boolean(p.participantName && p.participantName.trim()));
        render();
      } catch (err) {
        container.innerHTML = `
          <div class="container py-5 text-center">
            <h1 class="fs-3 fw-bold">Không tìm thấy đơn đặt chỗ</h1>
            <p class="small text-ink-700 mt-2">${esc(err.message)}</p>
            <a href="#/account" class="btn btn-pine rounded-pill px-4 mt-3">Về danh sách chuyến đi</a>
          </div>`;
      }
    };

    const render = () => {
      const b = state.booking;
      const isPaid = b.paymentStatus === 'PAID' || b.status === 'CONFIRMED';
      const isCancelled = b.status === 'CANCELLED' || b.status === 'EXPIRED';
      const subtotal = (b.totalAmount || 0) + (b.discountAmount || 0);

      container.innerHTML = `
        <div class="container py-4 py-md-5">
          <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 no-print">
            <a href="#/account" class="d-inline-flex align-items-center gap-1 small fw-medium text-ink-700 text-decoration-none">
              <i data-lucide="arrow-left" style="width:16px;height:16px"></i>
              <span>Chuyến đi của tôi</span>
            </a>
            ${
              isPaid
                ? `<button type="button" id="print-tickets-btn" class="btn btn-outline-pine btn-sm rounded-pill px-3 d-inline-flex align-items-center gap-1">
                    <i data-lucide="printer" style="width:15px;height:15px"></i>
                    <span>In hóa đơn & vé điện tử</span>
                  </button>`
                : ''
            }
          </div>

          <div class="d-flex flex-column flex-lg-row justify-content-between align-items-lg-end gap-3 border-bottom pb-4 mt-3">
            <div>
              <div class="d-flex flex-wrap align-items-center gap-2">
                <h1 class="fs-2 fw-extrabold mb-0 tabular-nums">Đơn đặt chỗ #${b.bookingId}</h1>
                <span class="tt-pill ${isPaid ? 'tt-status-available' : isCancelled ? 'tt-status-cancelled' : 'tt-status-full'}">
                  ${isPaid ? 'Đã thanh toán' : isCancelled ? 'Đã hủy' : 'Đang giữ chỗ (Chờ thanh toán)'}
                </span>
              </div>
              <p class="small text-ink-700 mt-1 mb-0">
                ${esc(b.slot?.tour?.tourName || '')} · Khởi hành <strong class="tabular-nums">${TT.formatDateVi(b.slot?.startDateTime)}</strong>
              </p>
            </div>

            <div class="d-flex flex-wrap gap-2 no-print">
              <span class="tt-pill ${state.passengersSaved || isPaid ? 'tt-status-available' : 'tt-status-neutral'}">1. Hành khách</span>
              <span class="tt-pill ${isPaid ? 'tt-status-available' : 'tt-status-neutral'}">2. Thanh toán</span>
              <span class="tt-pill ${isPaid ? 'tt-status-available' : 'tt-status-neutral'}">3. Hóa đơn & Vé</span>
            </div>
          </div>

          ${
            state.banner
              ? `<div class="alert ${state.banner.type === 'ok' ? 'alert-success' : 'alert-danger'} mt-4 py-2.5 px-3 small" role="status">${esc(state.banner.text)}</div>`
              : ''
          }

          <div class="row g-4 mt-2 align-items-start">
            <div class="col-lg-8 d-flex flex-column gap-4">
              ${
                isPaid
                  ? `
                    <!-- E-TICKETS -->
                    <section class="tt-surface overflow-hidden">
                      <div class="px-4 py-3 text-white d-flex justify-content-between align-items-center" style="background:var(--tt-pine-900)">
                        <h2 class="fs-5 fw-bold mb-0 d-flex align-items-center gap-2">
                          <i data-lucide="ticket" style="width:18px;height:18px;color:var(--tt-vermilion-soft)"></i>
                          <span>Vé điện tử hành khách (${state.passengers.length})</span>
                        </h2>
                        <span class="small text-pine-200 tabular-nums">Đợt #${b.slot?.slotId || ''}</span>
                      </div>
                      <div class="list-group list-group-flush">
                        ${state.passengers
                          .map(
                            (p, idx) => `
                          <div class="list-group-item p-4 d-flex flex-column flex-sm-row justify-content-between align-items-sm-center gap-3">
                            <div>
                              <div class="d-flex flex-wrap align-items-center gap-2">
                                <span class="tt-pill tabular-nums" style="background:var(--tt-pine-100);color:var(--tt-pine-900)">Ghế #${p.seat?.seatNumber || idx + 1}</span>
                                <span class="small fw-bold text-vermilion tabular-nums">${esc(p.ticket?.ticketNumber || 'TKT-' + b.bookingId + '-' + (idx + 1))}</span>
                                <span class="tt-pill tt-status-available" style="font-size:0.68rem">${esc(p.ticket?.status || 'ACTIVE')}</span>
                              </div>
                              <h3 class="fs-5 fw-bold mt-2 mb-1">${esc(p.participantName || b.customer?.fullName)}</h3>
                              <p class="small text-ink-700 mb-0">
                                ${esc(p.participantEmail || b.customer?.email || '')}${p.participantPhone ? ' · ' + esc(p.participantPhone) : ''}${p.age ? ' · ' + p.age + ' tuổi' : ''}
                              </p>
                              ${p.specialRequest ? `<p class="small text-ink-500 mt-1 mb-0">Yêu cầu: ${esc(p.specialRequest)}</p>` : ''}
                            </div>
                            ${TT.renderQrSvg(p.ticket?.qrCode || 'TRAVELTOUR-' + b.bookingId + '-' + p.detailId)}
                          </div>`
                          )
                          .join('')}
                      </div>
                    </section>

                    <!-- INVOICE -->
                    ${
                      b.invoice && b.payment
                        ? `<section class="tt-surface p-4">
                            <h2 class="fs-5 fw-bold border-bottom pb-3 mb-3 d-flex align-items-center gap-2">
                              <i data-lucide="receipt" class="text-pine-700" style="width:18px;height:18px"></i>
                              <span>Hóa đơn & Chứng từ thanh toán</span>
                            </h2>
                            <div class="row g-3 small">
                              <div class="col-sm-6">
                                <span class="text-ink-500 d-block">Số hóa đơn</span>
                                <strong class="font-display fs-6 tabular-nums">${esc(b.invoice.invoiceNumber)}</strong>
                              </div>
                              <div class="col-sm-6">
                                <span class="text-ink-500 d-block">Mã giao dịch</span>
                                <strong class="tabular-nums">${esc(b.payment.transactionRef)}</strong>
                              </div>
                              <div class="col-sm-6">
                                <span class="text-ink-500 d-block">Phương thức thanh toán</span>
                                <strong class="text-pine-900">${esc(b.payment.method)}</strong>
                              </div>
                              <div class="col-sm-6">
                                <span class="text-ink-500 d-block">Ngày xuất hóa đơn</span>
                                <strong class="tabular-nums">${TT.formatDateVi(b.invoice.issueDate)}</strong>
                              </div>
                            </div>
                          </section>`
                        : ''
                    }
                  `
                  : !isCancelled
                    ? `
                      <!-- PASSENGER ENTRY FORM -->
                      <section class="tt-surface p-4">
                        <div class="d-flex justify-content-between align-items-center border-bottom pb-3 mb-3">
                          <h2 class="fs-5 fw-bold mb-0">Thông tin hành khách (${state.passengers.length} ghế)</h2>
                          ${state.passengersSaved ? '<span class="tt-pill tt-status-available">Đã lưu</span>' : ''}
                        </div>
                        <form id="passengers-form" class="d-flex flex-column gap-4">
                          ${state.passengers
                            .map(
                              (p, idx) => `
                            <div class="${idx > 0 ? 'border-top pt-3' : ''}">
                              <div class="d-flex justify-content-between align-items-center mb-2">
                                <span class="font-display fw-bold text-pine-900">Hành khách ${idx + 1}</span>
                                <span class="tt-pill tt-status-neutral tabular-nums">Ghế #${p.seat?.seatNumber || idx + 1}</span>
                              </div>
                              <div class="row g-2">
                                <div class="col-sm-6">
                                  <label class="form-label small fw-semibold text-ink-700 mb-1">Họ và tên</label>
                                  <input data-pidx="${idx}" data-field="participantName" required class="form-control form-control-sm tt-input-soft" value="${esc(p.participantName)}" />
                                </div>
                                <div class="col-sm-6">
                                  <label class="form-label small fw-semibold text-ink-700 mb-1">Email nhận vé</label>
                                  <input type="email" data-pidx="${idx}" data-field="participantEmail" class="form-control form-control-sm tt-input-soft" value="${esc(p.participantEmail)}" />
                                </div>
                                <div class="col-sm-6">
                                  <label class="form-label small fw-semibold text-ink-700 mb-1">Số điện thoại (10–11 số)</label>
                                  <input pattern="^[0-9]{10,11}$" required data-pidx="${idx}" data-field="participantPhone" class="form-control form-control-sm tt-input-soft tabular-nums" value="${esc(p.participantPhone)}" />
                                </div>
                                <div class="col-6 col-sm-3">
                                  <label class="form-label small fw-semibold text-ink-700 mb-1">Tuổi</label>
                                  <input type="number" min="1" max="120" required data-pidx="${idx}" data-field="age" class="form-control form-control-sm tt-input-soft tabular-nums" value="${p.age}" />
                                </div>
                                <div class="col-6 col-sm-3">
                                  <label class="form-label small fw-semibold text-ink-700 mb-1">Giới tính</label>
                                  <select data-pidx="${idx}" data-field="gender" class="form-select form-select-sm tt-input-soft">
                                    <option value="MALE" ${p.gender === 'MALE' ? 'selected' : ''}>Nam</option>
                                    <option value="FEMALE" ${p.gender === 'FEMALE' ? 'selected' : ''}>Nữ</option>
                                    <option value="OTHER" ${p.gender === 'OTHER' ? 'selected' : ''}>Khác</option>
                                  </select>
                                </div>
                                <div class="col-12">
                                  <label class="form-label small fw-semibold text-ink-700 mb-1">Yêu cầu đặc biệt</label>
                                  <input data-pidx="${idx}" data-field="specialRequest" class="form-control form-control-sm tt-input-soft" value="${esc(p.specialRequest)}" placeholder="Không bắt buộc" />
                                </div>
                              </div>
                            </div>`
                            )
                            .join('')}
                          <div>
                            <button type="submit" id="save-passengers-btn" class="btn btn-pine rounded-3 px-4 btn-sm">Lưu thông tin hành khách</button>
                          </div>
                        </form>
                      </section>

                      <!-- PAYMENT SECTION -->
                      <section class="tt-surface p-4">
                        <h2 class="fs-5 fw-bold border-bottom pb-3 mb-3">Phương thức thanh toán</h2>
                        <div class="row g-3">
                          ${PAYMENT_METHODS.map(
                            (m) => `
                            <div class="col-sm-6">
                              <button type="button" data-pay-method="${m.id}" class="tt-choice-tile w-100 h-100 d-flex gap-3 align-items-start ${state.method === m.id ? 'active' : ''}">
                                <i data-lucide="${m.icon}" class="${state.method === m.id ? 'text-vermilion' : 'text-pine-700'} flex-shrink-0 mt-1" style="width:18px;height:18px"></i>
                                <div>
                                  <div class="font-display small fw-bold">${esc(m.label)}</div>
                                  <div class="text-ink-700 mt-1" style="font-size:0.75rem">${esc(m.desc)}</div>
                                </div>
                              </button>
                            </div>`
                          ).join('')}
                        </div>

                        <div class="d-flex flex-column flex-sm-row align-items-sm-center gap-3 rounded-3 p-3 mt-4" style="background:var(--tt-mineral-50)">
                          ${TT.renderQrSvg('PAY|' + state.method + '|BOOKING-' + b.bookingId + '|' + b.totalAmount)}
                          <div class="small text-ink-700">
                            <div class="font-display fw-bold text-pine-900">Thông tin giao dịch ${esc(state.method)}</div>
                            <div class="mt-1">Đơn vị thụ hưởng: <strong>CÔNG TY DU LỊCH TRAVEL TOUR</strong></div>
                            <div class="tabular-nums">Nội dung: <strong>TRAVELTOUR BOOKING ${b.bookingId}</strong></div>
                            <div class="tabular-nums">Số tiền: <strong class="text-vermilion">${TT.formatCurrency(b.totalAmount)}</strong></div>
                          </div>
                        </div>

                        <div class="mt-3">
                          <label for="pay-note" class="form-label small fw-semibold text-ink-700 mb-1">Ghi chú xuất hóa đơn</label>
                          <input id="pay-note" class="form-control tt-input-soft" value="${esc(state.note)}" placeholder="Không bắt buộc" />
                        </div>

                        <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 border-top pt-4 mt-4">
                          <button type="button" id="cancel-booking-btn" class="btn btn-outline-danger rounded-3 px-3 btn-sm">Hủy giữ chỗ</button>
                          <button type="button" id="confirm-pay-btn" class="btn btn-vermilion rounded-3 px-4 py-2 d-inline-flex align-items-center gap-2">
                            <i data-lucide="shield-check" style="width:16px;height:16px"></i>
                            <span>Xác nhận thanh toán ${TT.formatCurrency(b.totalAmount)}</span>
                          </button>
                        </div>
                      </section>
                    `
                    : ''
              }
            </div>

            <!-- Order Summary Sidebar -->
            <aside class="col-lg-4">
              <div class="tt-surface p-4 position-sticky" style="top:5.5rem">
                <h2 class="fs-5 fw-bold border-bottom pb-3 mb-3">Tóm tắt đơn hàng</h2>
                <div class="small">
                  <span class="text-ink-500 d-block">Hành trình</span>
                  <a href="#/tours/${b.slot?.tour?.tourId || 1}" class="font-display fw-bold text-decoration-none text-reset">${esc(b.slot?.tour?.tourName || '')}</a>
                </div>
                <div class="row g-2 border-top border-bottom py-3 my-3 small">
                  <div class="col-6">
                    <span class="text-ink-500 d-block">Khởi hành</span>
                    <strong class="tabular-nums">${TT.formatDateVi(b.slot?.startDateTime)}</strong>
                  </div>
                  <div class="col-6">
                    <span class="text-ink-500 d-block">Số khách</span>
                    <strong class="tabular-nums">${b.numberOfPeople} hành khách</strong>
                  </div>
                  ${
                    b.slot?.guide
                      ? `<div class="col-12 mt-2">
                          <span class="text-ink-500 d-block">Hướng dẫn viên</span>
                          <strong>${esc(b.slot.guide.fullName)} · ${esc(b.slot.guide.phone)}</strong>
                        </div>`
                      : ''
                  }
                </div>
                <div class="small d-flex flex-column gap-2">
                  <div class="d-flex justify-content-between text-ink-700">
                    <span>Giá tour gốc</span>
                    <span class="fw-semibold tabular-nums">${TT.formatCurrency(subtotal)}</span>
                  </div>
                  ${
                    (b.discountAmount || 0) > 0
                      ? `<div class="d-flex justify-content-between" style="color:#115e38">
                          <span>Ưu đãi giảm giá</span>
                          <span class="fw-semibold tabular-nums">-${TT.formatCurrency(b.discountAmount)}</span>
                        </div>`
                      : ''
                  }
                  <div class="d-flex justify-content-between border-top pt-2 mt-1 font-display fs-5 fw-extrabold text-pine-900">
                    <span>Tổng thanh toán</span>
                    <span class="tabular-nums">${TT.formatCurrency(b.totalAmount)}</span>
                  </div>
                </div>
              </div>
            </aside>
          </div>
        </div>`;

      if (window.lucide) window.lucide.createIcons();

      container.querySelector('#print-tickets-btn')?.addEventListener('click', () => window.print());

      container.querySelectorAll('[data-pidx]').forEach((el) => {
        el.addEventListener('input', () => {
          const i = Number(el.dataset.pidx);
          const f = el.dataset.field;
          state.passengers[i][f] = f === 'age' ? Number(el.value) : el.value;
        });
      });

      container.querySelector('#passengers-form')?.addEventListener('submit', async (e) => {
        e.preventDefault();
        const btn = container.querySelector('#save-passengers-btn');
        btn.disabled = true;
        try {
          await TT.api.updatePassengers(
            b.bookingId,
            state.passengers.map((p) => ({
              detailId: p.detailId,
              participantName: p.participantName,
              participantEmail: p.participantEmail,
              participantPhone: p.participantPhone,
              age: Number(p.age) || 28,
              gender: p.gender || 'OTHER',
              specialRequest: p.specialRequest || '',
            }))
          );
          state.banner = { type: 'ok', text: 'Đã lưu danh sách hành khách. Bạn có thể bấm Xác nhận thanh toán ngay.' };
          await loadAndRender();
        } catch (err) {
          state.banner = { type: 'err', text: err.message };
          render();
        }
      });

      container.querySelectorAll('[data-pay-method]').forEach((btn) => {
        btn.addEventListener('click', () => {
          state.method = btn.dataset.payMethod;
          render();
        });
      });

      container.querySelector('#pay-note')?.addEventListener('input', (e) => {
        state.note = e.target.value;
      });

      container.querySelector('#confirm-pay-btn')?.addEventListener('click', async () => {
        const btn = container.querySelector('#confirm-pay-btn');
        btn.disabled = true;
        btn.textContent = 'Đang xác nhận thanh toán...';
        try {
          if (!state.passengersSaved && state.passengers.every((p) => p.participantName.trim())) {
            await TT.api.updatePassengers(
              b.bookingId,
              state.passengers.map((p) => ({
                detailId: p.detailId,
                participantName: p.participantName,
                participantEmail: p.participantEmail,
                participantPhone: p.participantPhone,
                age: Number(p.age) || 28,
                gender: p.gender || 'OTHER',
                specialRequest: p.specialRequest || '',
              }))
            );
          }
          await TT.api.payBooking(b.bookingId, state.method, state.note);
          state.banner = { type: 'ok', text: 'Thanh toán thành công! Hóa đơn và vé điện tử đã được phát hành.' };
          await loadAndRender();
        } catch (err) {
          state.banner = { type: 'err', text: err.message };
          render();
        }
      });

      container.querySelector('#cancel-booking-btn')?.addEventListener('click', async () => {
        if (!window.confirm('Xác nhận hủy đơn đặt chỗ và hoàn trả ghế về hệ thống?')) return;
        try {
          const res = await TT.api.cancelBooking(b.bookingId);
          state.banner = { type: 'ok', text: res.message };
          await loadAndRender();
        } catch (err) {
          state.banner = { type: 'err', text: err.message };
          render();
        }
      });
    };

    await loadAndRender();
  };
})(window.TravelTour);
