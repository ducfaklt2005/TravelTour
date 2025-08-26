window.TravelTour = window.TravelTour || {};

(function (TT) {
  const esc = TT.escapeHtml;
  let hasAnimatedLogoOnce = false;

  TT.renderChrome = function () {
    const user = TT.getUser();
    const isAdmin = TT.isStaffOrAdmin();
    const header = document.getElementById('app-navbar');
    const footer = document.getElementById('app-footer');

    const shouldAnimate = !hasAnimatedLogoOnce;
    hasAnimatedLogoOnce = true;

    header.innerHTML = `
      <nav class="navbar navbar-expand-md navbar-dark py-2" aria-label="Điều hướng chính">
        <div class="container">
          <a href="#/" id="brand-logo-link" class="navbar-brand d-flex align-items-center gap-2.5 m-0">
            <span class="tt-brand-logo-wrap">
              <img
                id="navbar-plane-logo"
                src="/images/logo-travel-tour.png"
                alt="Travel Tour"
                class="tt-brand-logo ${shouldAnimate ? 'animate-plane-arrive' : ''}"
              />
            </span>
            <span class="font-display fs-5 fw-extrabold text-white ms-1">Travel Tour</span>
          </a>

          <button class="navbar-toggler border-0" type="button" data-bs-toggle="collapse" data-bs-target="#ttNavMenu" aria-controls="ttNavMenu" aria-expanded="false" aria-label="Mở menu">
            <span class="navbar-toggler-icon"></span>
          </button>

          <div class="collapse navbar-collapse" id="ttNavMenu">
            <ul class="navbar-nav mx-auto gap-md-3 my-2 my-md-0 align-items-md-center">
              <li class="nav-item"><a class="nav-link tt-nav-link" href="#/">Khám phá</a></li>
              <li class="nav-item"><a class="nav-link tt-nav-link" href="#/" data-scroll="tours-section">Hành trình</a></li>
              <li class="nav-item"><a class="nav-link tt-nav-link" href="#/" data-scroll="destinations-section">Điểm đến</a></li>
              ${
                user
                  ? `<li class="nav-item"><a class="nav-link tt-nav-link d-inline-flex align-items-center gap-1" href="#/account"><i data-lucide="ticket" style="width:15px;height:15px"></i><span>Chuyến đi của tôi</span></a></li>`
                  : ''
              }
              ${
                isAdmin
                  ? `<li class="nav-item"><a class="nav-link tt-nav-link rounded-pill border border-light border-opacity-25 px-3 py-1 d-inline-flex align-items-center gap-1" href="#/admin"><i data-lucide="layout-dashboard" style="width:14px;height:14px"></i><span>Quản trị</span></a></li>`
                  : ''
              }
            </ul>

            <div class="d-flex align-items-center gap-2 pb-2 pb-md-0">
              ${
                user
                  ? `<a href="#/account" class="btn btn-sm rounded-pill border border-light border-opacity-25 text-white px-3 d-inline-flex align-items-center gap-1">
                      <i data-lucide="user" style="width:14px;height:14px"></i>
                      <span class="text-truncate" style="max-width:130px">${esc(user.fullName || user.username)}</span>
                    </a>
                    <button type="button" id="btn-logout" class="btn btn-sm text-pine-200 d-inline-flex align-items-center gap-1">
                      <i data-lucide="log-out" style="width:14px;height:14px"></i>
                      <span>Thoát</span>
                    </button>`
                  : `<a href="#/auth" class="btn btn-vermilion btn-sm rounded-pill px-4 py-2 d-inline-flex align-items-center gap-1">
                      <i data-lucide="log-in" style="width:15px;height:15px"></i>
                      <span>Đăng nhập</span>
                    </a>`
              }
            </div>
          </div>
        </div>
      </nav>`;

    // Replay airplane arrival flight smoothly on hover
    const brandLink = header.querySelector('#brand-logo-link');
    const planeLogo = header.querySelector('#navbar-plane-logo');
    brandLink?.addEventListener('mouseenter', () => {
      if (!planeLogo) return;
      planeLogo.classList.remove('animate-plane-arrive');
      void planeLogo.offsetWidth;
      planeLogo.classList.add('animate-plane-arrive');
    });

    header.querySelectorAll('[data-scroll]').forEach((link) => {
      link.addEventListener('click', (e) => {
        const targetId = link.dataset.scroll;
        if (!window.location.hash || window.location.hash === '#/') {
          e.preventDefault();
          document.getElementById(targetId)?.scrollIntoView({ behavior: 'smooth' });
        } else {
          setTimeout(() => {
            document.getElementById(targetId)?.scrollIntoView({ behavior: 'smooth' });
          }, 260);
        }
      });
    });

    header.querySelector('#btn-logout')?.addEventListener('click', async () => {
      try {
        await TT.api.logout();
      } catch {
        // ignore
      } finally {
        TT.clearAuth();
        TT.renderChrome();
        window.location.hash = '#/';
      }
    });

    footer.innerHTML = `
      <div class="container py-5">
        <div class="row g-4">
          <div class="col-md-5">
            <a href="#/" class="d-inline-flex align-items-center gap-2.5 text-white text-decoration-none">
              <span class="tt-brand-logo-wrap tt-brand-logo-lg">
                <img src="/images/logo-travel-tour.png" alt="Travel Tour" class="tt-brand-logo" />
              </span>
              <span class="font-display fs-5 fw-extrabold ms-1">Travel Tour</span>
            </a>
            <p class="small text-pine-200 mt-3 mb-0" style="max-width:26rem;line-height:1.65">
              Nền tảng khám phá và đặt tour du lịch Việt Nam kết nối trực tiếp hệ thống giữ chỗ thời gian thực, lịch trình chọn lọc và đội ngũ điều hành chuyên trách.
            </p>
          </div>
          <div class="col-6 col-md-3">
            <h3 class="fs-6 fw-semibold text-white mb-3">Điều hướng</h3>
            <ul class="list-unstyled d-flex flex-column gap-2 small">
              <li><a href="#/">Trang chủ & Khám phá</a></li>
              <li><a href="#/account">Chuyến đi của tôi</a></li>
              <li><a href="#/admin">Cổng vận hành quản trị</a></li>
            </ul>
          </div>
          <div class="col-6 col-md-4">
            <h3 class="fs-6 fw-semibold text-white mb-3">Liên hệ & Hệ thống</h3>
            <ul class="list-unstyled d-flex flex-column gap-2 small text-pine-200">
              <li>Quận Hoàn Kiếm, Hà Nội · Việt Nam</li>
              <li class="tabular-nums">1900 6868 · 08:00 – 21:00</li>
              <li>support@traveltour.vn</li>
              <li class="pt-1">
                <a href="/swagger-ui/index.html" target="_blank" rel="noreferrer" class="text-decoration-underline">API Swagger Documentation</a>
              </li>
            </ul>
          </div>
        </div>
        <div class="border-top border-light border-opacity-10 mt-4 pt-3 d-flex flex-column flex-sm-row justify-content-between gap-2 text-pine-200" style="font-size:0.78rem">
          <span>© ${new Date().getFullYear()} Travel Tour. Vận hành trên Spring Boot, Bootstrap 5 & PostgreSQL.</span>
          <span>Dữ liệu tour được đồng bộ trực tiếp từ API nội bộ.</span>
        </div>
      </div>`;

    if (window.lucide) window.lucide.createIcons();
  };

  function playPageTransition() {
    const bar = document.getElementById('route-progress');
    if (bar) {
      bar.classList.remove('is-running');
      void bar.offsetWidth;
      bar.classList.add('is-running');
    }
    const main = document.getElementById('app-main');
    if (main) {
      main.classList.remove('animate-page-enter');
      void main.offsetWidth;
      main.classList.add('animate-page-enter');
    }
  }

  async function router() {
    const rawHash = window.location.hash || '#/';
    const [routePath, queryString] = rawHash.replace(/^#/, '').split('?');
    const path = routePath || '/';
    const main = document.getElementById('app-main');

    // Close mobile navbar menu on navigation
    const navCollapse = document.getElementById('ttNavMenu');
    if (navCollapse && navCollapse.classList.contains('show') && window.bootstrap) {
      window.bootstrap.Collapse.getOrCreateInstance(navCollapse).hide();
    }

    window.scrollTo({ top: 0, behavior: 'auto' });
    playPageTransition();

    const tourMatch = path.match(/^\/tours\/(\d+)$/);
    const bookingMatch = path.match(/^\/bookings\/(\d+)$/);

    if (tourMatch) {
      await TT.views.renderTourDetail(main, Number(tourMatch[1]));
    } else if (bookingMatch) {
      await TT.views.renderBooking(main, Number(bookingMatch[1]));
    } else if (path === '/auth') {
      TT.views.renderAuth(main, queryString);
    } else if (path === '/account') {
      await TT.views.renderAccount(main);
    } else if (path === '/admin') {
      await TT.views.renderAdmin(main);
    } else {
      await TT.views.renderHome(main);
    }
  }

  window.addEventListener('DOMContentLoaded', () => {
    TT.renderChrome();
    router();
  });
  window.addEventListener('hashchange', router);
})(window.TravelTour);
