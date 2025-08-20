window.TravelTour = window.TravelTour || {};
window.TravelTour.views = window.TravelTour.views || {};

(function (TT) {
  const esc = TT.escapeHtml;

  function renderTourCard(tour, idx, featured) {
    const img = TT.getPrimaryImage(tour.images, idx);
    const st = TT.statusMeta(tour.status);
    const destName = tour.destination?.destinationName || 'Việt Nam';
    const depCity = tour.departureLocation?.city ? ' · Khởi hành ' + tour.departureLocation.city : '';
    const catPill = tour.category?.categoryName
      ? `<span class="tt-pill tt-pill-dark">${esc(tour.category.categoryName)}</span>`
      : '';

    if (featured) {
      return `
        <div class="col-12 col-lg-8">
          <article class="tt-tour-card h-100">
            <div class="row g-0 h-100">
              <div class="col-lg-6 tt-tour-img-wrap tt-aspect-16-10 tt-aspect-lg-auto">
                <img src="${esc(img)}" alt="${esc(tour.tourName)}" class="tt-tour-img" loading="eager" />
                <div class="position-absolute top-0 start-0 p-3 d-flex flex-wrap gap-2">
                  <span class="tt-pill ${st.cls}">${esc(st.label)}</span>
                  ${catPill}
                </div>
              </div>
              <div class="col-lg-6 p-4 d-flex flex-column justify-content-between">
                <div>
                  <div class="d-flex align-items-center gap-1 small fw-medium text-ink-500">
                    <i data-lucide="map-pin" class="text-vermilion flex-shrink-0" style="width:15px;height:15px"></i>
                    <span class="text-truncate">${esc(destName + depCity)}</span>
                  </div>
                  <h3 class="mt-2 mb-0 fs-3 fw-bold lh-sm">
                    <a href="#/tours/${tour.id}" class="text-decoration-none text-reset">${esc(tour.tourName)}</a>
                  </h3>
                  <p class="mt-3 mb-0 small text-ink-700 line-clamp-3">
                    ${esc(tour.description || 'Hành trình thiết kế trọn gói với trải nghiệm văn hóa bản địa và hướng dẫn viên giàu kinh nghiệm.')}
                  </p>
                  <div class="row g-2 border-top border-bottom py-3 mt-4 small text-ink-700">
                    <div class="col-6 d-flex align-items-center gap-2 tabular-nums">
                      <i data-lucide="clock" class="text-pine-700" style="width:15px;height:15px"></i>
                      <span>${tour.duration} ngày</span>
                    </div>
                    <div class="col-6 d-flex align-items-center gap-2 tabular-nums">
                      <i data-lucide="users" class="text-pine-700" style="width:15px;height:15px"></i>
                      <span>Tối đa ${tour.maxParticipant} khách</span>
                    </div>
                    <div class="col-12 d-flex align-items-center gap-2 tabular-nums">
                      <i data-lucide="calendar" class="text-pine-700" style="width:15px;height:15px"></i>
                      <span>${TT.formatDateVi(tour.startDate)} — ${TT.formatDateVi(tour.endDate)}</span>
                    </div>
                  </div>
                </div>
                <div class="d-flex flex-wrap align-items-end justify-content-between gap-2 mt-4">
                  <div>
                    <span class="d-block text-ink-500" style="font-size:0.75rem">Giá trọn gói / khách</span>
                    <span class="font-display fs-4 fw-bold text-pine-900 tabular-nums">${TT.formatCurrency(tour.price)}</span>
                  </div>
                  <a href="#/tours/${tour.id}" class="btn btn-vermilion rounded-pill px-3 py-2 d-inline-flex align-items-center gap-1 small">
                    <span>Xem hành trình</span>
                    <i data-lucide="arrow-up-right" style="width:16px;height:16px"></i>
                  </a>
                </div>
              </div>
            </div>
          </article>
        </div>`;
    }

    return `
      <div class="col-12 col-md-6 col-lg-4">
        <article class="tt-tour-card h-100 d-flex flex-column">
          <div class="tt-tour-img-wrap tt-aspect-4-3">
            <img src="${esc(img)}" alt="${esc(tour.tourName)}" class="tt-tour-img" loading="eager" />
            <div class="position-absolute top-0 start-0 p-3 d-flex flex-wrap gap-1">
              <span class="tt-pill ${st.cls}">${esc(st.label)}</span>
              ${catPill}
            </div>
          </div>
          <div class="p-4 flex-grow-1 d-flex flex-column justify-content-between">
            <div>
              <div class="d-flex align-items-center gap-1 text-ink-500" style="font-size:0.78rem;font-weight:500">
                <i data-lucide="map-pin" class="text-vermilion flex-shrink-0" style="width:14px;height:14px"></i>
                <span class="text-truncate">${esc(destName)}</span>
              </div>
              <h3 class="mt-2 mb-0 fs-5 fw-bold lh-sm">
                <a href="#/tours/${tour.id}" class="text-decoration-none text-reset">${esc(tour.tourName)}</a>
              </h3>
              <p class="mt-2 mb-0 small text-ink-700 line-clamp-2">
                ${esc(tour.description || 'Trải nghiệm bản địa trọn gói cùng hướng dẫn viên chuyên trách.')}
              </p>
            </div>
            <div class="mt-4">
              <div class="d-flex justify-content-between border-top pt-3 text-ink-500 tabular-nums" style="font-size:0.76rem">
                <span class="d-inline-flex align-items-center gap-1">
                  <i data-lucide="clock" class="text-pine-700" style="width:13px;height:13px"></i>
                  ${tour.duration} ngày
                </span>
                <span class="d-inline-flex align-items-center gap-1">
                  <i data-lucide="users" class="text-pine-700" style="width:13px;height:13px"></i>
                  ${tour.maxParticipant} khách
                </span>
                <span class="d-inline-flex align-items-center gap-1">
                  <i data-lucide="calendar" class="text-pine-700" style="width:13px;height:13px"></i>
                  ${TT.formatDateVi(tour.startDate)}
                </span>
              </div>
              <div class="d-flex align-items-center justify-content-between gap-2 mt-3">
                <div>
                  <span class="d-block text-ink-500" style="font-size:0.7rem">Từ</span>
                  <span class="font-display fs-5 fw-bold text-pine-900 tabular-nums">${TT.formatCurrency(tour.price)}</span>
                </div>
                <a href="#/tours/${tour.id}" class="btn btn-outline-pine rounded-pill px-3 py-1.5 d-inline-flex align-items-center gap-1" style="font-size:0.78rem">
                  <span>Chi tiết</span>
                  <i data-lucide="arrow-up-right" style="width:14px;height:14px"></i>
                </a>
              </div>
            </div>
          </div>
        </article>
      </div>`;
  }

  /* =========================================================
     HOME PAGE (Persuade Mode — Bootstrap 5 Responsive Grid)
     ========================================================= */
  TT.views.renderHome = async function (container) {
    const state = {
      tours: [],
      categories: [],
      destinations: [],
      keyword: '',
      categoryId: 'ALL',
      destinationId: 'ALL',
      sortBy: 'default',
    };

    container.innerHTML = `
      <section class="tt-hero">
        <img src="/images/hero-halong.jpg" alt="Vịnh Hạ Long lúc hoàng hôn với du thuyền gỗ" class="tt-hero-bg" />
        <div class="tt-hero-scrim" aria-hidden="true"></div>
        <div class="container tt-hero-content">
          <div class="animate-hero-settle" style="max-width:42rem">
            <h1 class="tt-hero-title mb-0">Hành trình di sản, chạm đến từng nhịp thở Việt Nam</h1>
            <p class="mt-4 mb-0 fs-6 fs-md-5" style="color:var(--tt-pine-100);max-width:36rem;line-height:1.65">
              Khám phá các tuyến du lịch chọn lọc từ vịnh biển đá vôi đến ruộng bậc thang Tây Bắc, giữ chỗ minh bạch và đặt tour trực tiếp cùng đội ngũ bản địa.
            </p>
          </div>

          <form id="hero-search-form" class="tt-search-shell p-3 p-sm-4 mt-4 mt-md-5" role="search" aria-label="Tìm kiếm hành trình du lịch">
            <div class="row g-3 align-items-end">
              <div class="col-12 col-md-4">
                <label for="hero-keyword" class="form-label small fw-semibold text-ink-500 mb-1">Từ khóa hành trình</label>
                <div class="input-group">
                  <span class="input-group-text tt-input-soft border-end-0 bg-transparent pe-1" style="background:var(--tt-mineral-50)!important">
                    <i data-lucide="search" class="text-pine-700" style="width:16px;height:16px"></i>
                  </span>
                  <input id="hero-keyword" type="text" class="form-control tt-input-soft border-start-0 ps-1" placeholder="Vịnh Hạ Long, Hội An, Sa Pa..." />
                </div>
              </div>
              <div class="col-12 col-md-3">
                <label for="hero-destination" class="form-label small fw-semibold text-ink-500 mb-1">Điểm đến</label>
                <select id="hero-destination" class="form-select tt-input-soft">
                  <option value="ALL">Tất cả điểm đến</option>
                </select>
              </div>
              <div class="col-12 col-md-3">
                <label for="hero-category" class="form-label small fw-semibold text-ink-500 mb-1">Loại hình trải nghiệm</label>
                <select id="hero-category" class="form-select tt-input-soft">
                  <option value="ALL">Tất cả loại hình</option>
                </select>
              </div>
              <div class="col-12 col-md-2">
                <button type="submit" class="btn btn-vermilion w-100 py-2.5 rounded-3 d-inline-flex align-items-center justify-content-center gap-2">
                  <span>Tìm tour</span>
                  <i data-lucide="arrow-right" style="width:16px;height:16px"></i>
                </button>
              </div>
            </div>
          </form>
        </div>
      </section>

      <section id="tours-section" class="container py-5 my-md-4">
        <div class="d-flex flex-column flex-md-row justify-content-between align-items-md-end gap-3">
          <div>
            <h2 class="display-6 fw-bold mb-2">Các hành trình đang mở nhận chỗ</h2>
            <p class="text-ink-700 mb-0" style="max-width:42rem">
              Lịch khởi hành, mức giá trọn gói và số chỗ tối đa được tải trực tiếp từ hệ thống quản trị Travel Tour.
            </p>
          </div>
          <div class="d-flex align-items-center gap-2 bg-white border rounded-3 px-3 py-1">
            <i data-lucide="sliders-horizontal" class="text-pine-700 flex-shrink-0" style="width:16px;height:16px"></i>
            <label for="sort-tours" class="visually-hidden">Sắp xếp hành trình</label>
            <select id="sort-tours" class="form-select form-select-sm border-0 bg-transparent fw-medium shadow-none">
              <option value="default">Sắp xếp: Nổi bật</option>
              <option value="price-asc">Giá: Thấp đến cao</option>
              <option value="price-desc">Giá: Cao đến thấp</option>
              <option value="duration">Thời lượng ngắn trước</option>
            </select>
          </div>
        </div>

        <div id="category-chips" class="d-flex flex-wrap align-items-center gap-2 mt-4" role="group" aria-label="Lọc theo loại hình tour"></div>
        <p id="tours-status" role="status" aria-atomic="true" class="small text-ink-500 mt-3 mb-0 tabular-nums">Đang tải danh sách hành trình...</p>
        <div id="tours-grid" class="row g-4 mt-1"></div>
      </section>

      <section id="destinations-section" class="tt-dest-band py-5">
        <div class="container py-md-3">
          <div class="d-flex flex-column flex-md-row justify-content-between align-items-md-end gap-3">
            <div>
              <h2 class="display-6 fw-bold text-white mb-2">Điểm đến bản địa nổi bật</h2>
              <p class="text-pine-200 mb-0">Chọn một vùng đất để lọc nhanh toàn bộ lịch trình khởi hành liên quan.</p>
            </div>
            <button id="clear-dest-btn" type="button" class="btn btn-outline-light rounded-pill px-3 py-1.5 small d-none">
              Hiện tất cả điểm đến
            </button>
          </div>
          <div id="destinations-grid" class="row g-4 mt-3"></div>
        </div>
      </section>

      <section class="container py-5 my-md-4">
        <div class="row g-5 align-items-start">
          <div class="col-lg-5">
            <h2 class="display-6 fw-bold lh-sm">Vận hành chuẩn xác phía sau mỗi chuyến đi</h2>
            <p class="mt-3 text-ink-700">
              Từ khâu chọn điểm đến, giữ chỗ trực tuyến cho tới điều phối hướng dẫn viên, toàn bộ quy trình được kết nối đồng bộ để bạn an tâm tận hưởng trọn vẹn hành trình.
            </p>
            <div class="d-flex flex-wrap gap-4 gap-sm-5 border-top pt-4 mt-4">
              <div>
                <span id="stat-tours" class="font-display fs-2 fw-extrabold text-pine-900 tabular-nums">0</span>
                <span class="d-block small text-ink-500">Hành trình đang mở</span>
              </div>
              <div>
                <span id="stat-dests" class="font-display fs-2 fw-extrabold text-pine-900 tabular-nums">0</span>
                <span class="d-block small text-ink-500">Điểm đến chọn lọc</span>
              </div>
              <div>
                <span id="stat-cats" class="font-display fs-2 fw-extrabold text-pine-900 tabular-nums">0</span>
                <span class="d-block small text-ink-500">Chủ đề trải nghiệm</span>
              </div>
            </div>
          </div>
          <div class="col-lg-7">
            <div class="border-top border-bottom">
              <div class="d-flex gap-3 py-4 border-bottom">
                <i data-lucide="shield-check" class="text-vermilion flex-shrink-0 mt-1" style="width:20px;height:20px"></i>
                <div>
                  <h3 class="fs-5 fw-bold mb-1">Giữ chỗ thời gian thực, không trùng ghế</h3>
                  <p class="small text-ink-700 mb-0">Hệ thống khóa ghế tức thời trên Redis đảm bảo số chỗ hiển thị chính xác ngay thời điểm bạn đặt tour và hoàn tất thanh toán.</p>
                </div>
              </div>
              <div class="d-flex gap-3 py-4 border-bottom">
                <i data-lucide="sparkles" class="text-vermilion flex-shrink-0 mt-1" style="width:20px;height:20px"></i>
                <div>
                  <h3 class="fs-5 fw-bold mb-1">Lịch trình thiết kế theo nhịp trải nghiệm thật</h3>
                  <p class="small text-ink-700 mb-0">Mỗi tuyến hành trình công khai chi tiết từng ngày đi, sơ đồ chỗ trống, hướng dẫn viên phụ trách và mức giá trọn gói minh bạch.</p>
                </div>
              </div>
              <div class="d-flex gap-3 py-4">
                <i data-lucide="users" class="text-vermilion flex-shrink-0 mt-1" style="width:20px;height:20px"></i>
                <div>
                  <h3 class="fs-5 fw-bold mb-1">Chuyển đổi liền mạch giữa khách hàng và điều hành</h3>
                  <p class="small text-ink-700 mb-0">Khách hàng theo dõi đơn đặt chỗ, hóa đơn và vé điện tử QR; đội ngũ quản trị cập nhật tour, lịch khởi hành trực tiếp trên cùng hệ thống.</p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>
    `;

    if (window.lucide) window.lucide.createIcons();

    const destSelect = container.querySelector('#hero-destination');
    const catSelect = container.querySelector('#hero-category');
    const keywordInput = container.querySelector('#hero-keyword');
    const sortSelect = container.querySelector('#sort-tours');
    const clearDestBtn = container.querySelector('#clear-dest-btn');

    function renderDynamicLists() {
      const q = state.keyword.trim().toLowerCase();
      const filtered = state.tours
        .filter((t) => {
          if (state.categoryId !== 'ALL' && t.category?.id !== Number(state.categoryId)) return false;
          if (state.destinationId !== 'ALL' && t.destination?.id !== Number(state.destinationId)) return false;
          if (!q) return true;
          const hay = [
            t.tourName,
            t.description,
            t.destination?.destinationName,
            t.departureLocation?.city,
            t.category?.categoryName,
          ]
            .filter(Boolean)
            .join(' ')
            .toLowerCase();
          return hay.includes(q);
        })
        .sort((a, b) => {
          if (state.sortBy === 'price-asc') return (a.price || 0) - (b.price || 0);
          if (state.sortBy === 'price-desc') return (b.price || 0) - (a.price || 0);
          if (state.sortBy === 'duration') return (a.duration || 0) - (b.duration || 0);
          return 0;
        });

      const hasFilters = q.length > 0 || state.categoryId !== 'ALL' || state.destinationId !== 'ALL';
      clearDestBtn.classList.toggle('d-none', state.destinationId === 'ALL');

      // Render category chips
      const chipsWrap = container.querySelector('#category-chips');
      chipsWrap.innerHTML =
        `<button type="button" class="tt-chip ${state.categoryId === 'ALL' ? 'active' : ''}" data-cat="ALL">Tất cả (${state.tours.length})</button>` +
        state.categories
          .map(
            (c) =>
              `<button type="button" class="tt-chip ${String(state.categoryId) === String(c.id) ? 'active' : ''}" data-cat="${c.id}">${esc(c.categoryName)}</button>`
          )
          .join('') +
        (hasFilters
          ? `<button type="button" id="reset-filters-btn" class="tt-chip border-danger text-danger">Xóa bộ lọc</button>`
          : '');

      chipsWrap.querySelectorAll('[data-cat]').forEach((btn) => {
        btn.addEventListener('click', () => {
          state.categoryId = btn.dataset.cat;
          catSelect.value = state.categoryId;
          renderDynamicLists();
        });
      });
      const resetBtn = chipsWrap.querySelector('#reset-filters-btn');
      if (resetBtn) {
        resetBtn.addEventListener('click', () => {
          state.keyword = '';
          state.categoryId = 'ALL';
          state.destinationId = 'ALL';
          state.sortBy = 'default';
          keywordInput.value = '';
          catSelect.value = 'ALL';
          destSelect.value = 'ALL';
          sortSelect.value = 'default';
          renderDynamicLists();
        });
      }

      container.querySelector('#tours-status').textContent =
        `Hiển thị ${filtered.length} trên tổng số ${state.tours.length} hành trình`;

      const grid = container.querySelector('#tours-grid');
      if (filtered.length === 0) {
        grid.innerHTML = `
          <div class="col-12">
            <div class="tt-surface p-5 text-center">
              <h3 class="fs-5 fw-bold mb-2">Không tìm thấy hành trình khớp bộ lọc</h3>
              <p class="small text-ink-700 mb-3">Hãy thử đổi từ khóa, chọn điểm đến khác hoặc xem lại toàn bộ danh sách.</p>
              <button type="button" id="empty-reset-btn" class="btn btn-pine rounded-pill px-4">Xem toàn bộ hành trình</button>
            </div>
          </div>`;
        grid.querySelector('#empty-reset-btn')?.addEventListener('click', () => {
          state.keyword = '';
          state.categoryId = 'ALL';
          state.destinationId = 'ALL';
          keywordInput.value = '';
          catSelect.value = 'ALL';
          destSelect.value = 'ALL';
          renderDynamicLists();
        });
      } else {
        grid.innerHTML = filtered
          .map((t, i) => renderTourCard(t, i, i === 0 && filtered.length >= 2))
          .join('');
      }

      // Destinations showcase (show up to 6 destinations in balanced 3-col grid on desktop)
      const destGrid = container.querySelector('#destinations-grid');
      destGrid.innerHTML = state.destinations
        .slice(0, 6)
        .map((d, i) => {
          const photo = TT.getPrimaryImage(d.imageGallery || d.location?.imageURL, i);
          const highlights = TT.parseAttractions(d.attractions).slice(0, 2).join(' · ');
          const selected = String(state.destinationId) === String(d.id);
          return `
            <div class="col-12 col-sm-6 col-lg-4">
              <button type="button" class="tt-dest-card tt-aspect-4-5 ${selected ? 'selected' : ''}" data-dest="${d.id}">
                <img src="${esc(photo)}" alt="${esc(d.destinationName)}" loading="eager" />
                <div class="tt-dest-scrim" aria-hidden="true"></div>
                <div class="position-absolute bottom-0 start-0 end-0 p-4">
                  <div class="d-flex align-items-center gap-1 text-pine-200" style="font-size:0.75rem">
                    <i data-lucide="map-pin" style="width:13px;height:13px;color:var(--tt-vermilion-soft)"></i>
                    <span>${esc(d.location?.city || 'Việt Nam')}</span>
                  </div>
                  <h3 class="fs-5 fw-bold text-white mt-1 mb-0">${esc(d.destinationName)}</h3>
                  ${highlights ? `<p class="small text-pine-200 mt-1 mb-0 line-clamp-2" style="font-size:0.76rem">${esc(highlights)}</p>` : ''}
                </div>
              </button>
            </div>`;
        })
        .join('');

      destGrid.querySelectorAll('[data-dest]').forEach((btn) => {
        btn.addEventListener('click', () => {
          const id = btn.dataset.dest;
          state.destinationId = String(state.destinationId) === id ? 'ALL' : id;
          destSelect.value = state.destinationId;
          renderDynamicLists();
          container.querySelector('#tours-section')?.scrollIntoView({ behavior: 'smooth' });
        });
      });

      if (window.lucide) window.lucide.createIcons();
    }

    // Bind events with debounce on search input
    let debounceTimer = null;
    keywordInput.addEventListener('input', (e) => {
      clearTimeout(debounceTimer);
      debounceTimer = setTimeout(() => {
        state.keyword = e.target.value;
        renderDynamicLists();
      }, 150);
    });
    destSelect.addEventListener('change', (e) => {
      state.destinationId = e.target.value;
      renderDynamicLists();
    });
    catSelect.addEventListener('change', (e) => {
      state.categoryId = e.target.value;
      renderDynamicLists();
    });
    sortSelect.addEventListener('change', (e) => {
      state.sortBy = e.target.value;
      renderDynamicLists();
    });
    clearDestBtn.addEventListener('click', () => {
      state.destinationId = 'ALL';
      destSelect.value = 'ALL';
      renderDynamicLists();
    });
    container.querySelector('#hero-search-form').addEventListener('submit', (e) => {
      e.preventDefault();
      state.keyword = keywordInput.value;
      renderDynamicLists();
      container.querySelector('#tours-section')?.scrollIntoView({ behavior: 'smooth' });
    });

    try {
      const [tours, categories, destinations] = await Promise.all([
        TT.api.getTours(),
        TT.api.getCategories(),
        TT.api.getDestinations(),
      ]);
      state.tours = Array.isArray(tours) ? tours : [];
      state.categories = Array.isArray(categories) ? categories : [];
      state.destinations = Array.isArray(destinations) ? destinations : [];

      destSelect.innerHTML =
        '<option value="ALL">Tất cả điểm đến</option>' +
        state.destinations.map((d) => `<option value="${d.id}">${esc(d.destinationName)}</option>`).join('');
      catSelect.innerHTML =
        '<option value="ALL">Tất cả loại hình</option>' +
        state.categories.map((c) => `<option value="${c.id}">${esc(c.categoryName)}</option>`).join('');

      container.querySelector('#stat-tours').textContent = state.tours.length;
      container.querySelector('#stat-dests').textContent = state.destinations.length;
      container.querySelector('#stat-cats').textContent = state.categories.length;

      renderDynamicLists();
    } catch (err) {
      container.querySelector('#tours-status').textContent = 'Lỗi kết nối API: ' + err.message;
    }
  };

  /* =========================================================
     TOUR DETAIL PAGE (Slots + Live Seat Map + Promos + Reserve)
     ========================================================= */
  TT.views.renderTourDetail = async function (container, tourId) {
    container.innerHTML = `
      <div class="container py-5">
        <div class="placeholder-glow">
          <div class="placeholder col-3 mb-4 rounded" style="height:24px"></div>
          <div class="row g-4">
            <div class="col-lg-8"><div class="placeholder col-12 rounded-4" style="height:360px"></div></div>
            <div class="col-lg-4"><div class="placeholder col-12 rounded-4" style="height:360px"></div></div>
          </div>
        </div>
      </div>`;

    try {
      const [tour, slots, promotions] = await Promise.all([
        TT.api.getTourById(tourId),
        TT.api.getSlotsByTour(tourId).catch(() => []),
        TT.api.getActivePromotions().catch(() => []),
      ]);

      const photos = TT.parseImages(tour.images, tour.id);
      const st = TT.statusMeta(tour.status);
      const itinerary = TT.parseItinerary(tour.itinerary);
      const state = {
        activePhoto: 0,
        selectedSlotId:
          (slots.find((s) => s.status === 'AVAILABLE' && s.availableSeats > 0) || slots[0])?.id || null,
        seats: [],
        guests: 2,
        promoCode: '',
      };

      const render = () => {
        const activeSlot = slots.find((s) => s.id === state.selectedSlotId) || null;
        const maxSelectable = Math.max(1, activeSlot?.availableSeats || tour.maxParticipant || 10);
        if (state.guests > maxSelectable) state.guests = maxSelectable;
        const matchedPromo = promotions.find(
          (p) => p.code.toUpperCase() === state.promoCode.trim().toUpperCase()
        );
        const baseTotal = (tour.price || 0) * state.guests;
        const discount = matchedPromo ? Math.round((baseTotal * matchedPromo.discountPercent) / 100) : 0;
        const finalTotal = Math.max(0, baseTotal - discount);
        const user = TT.getUser();

        container.innerHTML = `
          <div class="container py-4 py-md-5">
            <a href="#/" class="d-inline-flex align-items-center gap-1 small fw-medium text-ink-700 text-decoration-none">
              <i data-lucide="arrow-left" style="width:16px;height:16px"></i>
              <span>Tất cả hành trình</span>
            </a>

            <div class="row g-4 g-lg-5 mt-2 align-items-start">
              <div class="col-lg-8">
                <div class="d-flex flex-wrap gap-2">
                  <span class="tt-pill ${st.cls}">${esc(st.label)}</span>
                  ${
                    tour.category?.categoryName
                      ? `<span class="tt-pill" style="background:var(--tt-pine-100);color:var(--tt-pine-900)">${esc(tour.category.categoryName)}</span>`
                      : ''
                  }
                </div>

                <h1 class="mt-3 fw-extrabold lh-sm">${esc(tour.tourName)}</h1>

                <div class="d-flex flex-wrap gap-3 small text-ink-700 mt-2">
                  <span class="d-inline-flex align-items-center gap-1">
                    <i data-lucide="map-pin" class="text-vermilion" style="width:15px;height:15px"></i>
                    ${esc(tour.destination?.destinationName || 'Việt Nam')}${tour.destination?.location?.city ? ', ' + esc(tour.destination.location.city) : ''}
                  </span>
                  ${
                    tour.departureLocation
                      ? `<span class="d-inline-flex align-items-center gap-1">
                          <i data-lucide="tag" class="text-pine-700" style="width:15px;height:15px"></i>
                          Khởi hành từ ${esc(tour.departureLocation.city || tour.departureLocation.locationName)}
                        </span>`
                      : ''
                  }
                </div>

                <!-- Photo Gallery -->
                <div class="tt-surface overflow-hidden mt-4">
                  <div class="tt-aspect-16-10 bg-dark">
                    <img src="${esc(photos[state.activePhoto] || photos[0])}" alt="${esc(tour.tourName)}" class="w-100 h-100 object-fit-cover" />
                  </div>
                  ${
                    photos.length > 1
                      ? `<div class="d-flex gap-2 p-3 overflow-auto bg-white">
                          ${photos
                            .map(
                              (u, idx) => `
                            <button type="button" data-photo="${idx}" class="p-0 border-2 rounded-3 overflow-hidden flex-shrink-0" style="width:92px;height:62px;border:2px solid ${idx === state.activePhoto ? 'var(--tt-vermilion)' : 'transparent'};opacity:${idx === state.activePhoto ? 1 : 0.7}">
                              <img src="${esc(u)}" alt="" class="w-100 h-100 object-fit-cover" />
                            </button>`
                            )
                            .join('')}
                        </div>`
                      : ''
                  }
                </div>

                <!-- Specs Strip -->
                <div class="tt-surface p-4 mt-4">
                  <div class="row g-3">
                    <div class="col-6 col-sm-3">
                      <span class="small text-ink-500 d-block">Thời lượng</span>
                      <span class="font-display fw-bold tabular-nums">${tour.duration} ngày ${Math.max(0, tour.duration - 1)} đêm</span>
                    </div>
                    <div class="col-6 col-sm-3">
                      <span class="small text-ink-500 d-block">Quy mô đoàn</span>
                      <span class="font-display fw-bold tabular-nums">Tối đa ${tour.maxParticipant} khách</span>
                    </div>
                    <div class="col-6 col-sm-3">
                      <span class="small text-ink-500 d-block">Đợt gần nhất</span>
                      <span class="font-display fw-bold tabular-nums">${TT.formatDateVi(activeSlot?.startDateTime || tour.startDate)}</span>
                    </div>
                    <div class="col-6 col-sm-3">
                      <span class="small text-ink-500 d-block">Hướng dẫn viên</span>
                      <span class="font-display fw-bold text-truncate d-block">${esc(activeSlot?.assignedGuideName || 'Đội ngũ Travel Tour')}</span>
                    </div>
                  </div>
                </div>

                <!-- Departure Slots & Live Seat Map -->
                <section class="tt-surface p-4 mt-4">
                  <h2 class="fs-5 fw-bold mb-3">Chọn lịch khởi hành & Sơ đồ chỗ trống</h2>
                  ${
                    slots.length === 0
                      ? '<p class="small text-ink-700 mb-0">Chưa có đợt khởi hành nào được mở cho tour này.</p>'
                      : `<div class="row g-3">
                          ${slots
                            .map((s) => {
                              const active = s.id === state.selectedSlotId;
                              const soldOut = s.availableSeats <= 0 || s.status !== 'AVAILABLE';
                              return `
                                <div class="col-sm-6">
                                  <button type="button" data-slot="${s.id}" ${soldOut ? 'disabled' : ''} class="tt-choice-tile w-100 ${active ? 'active' : ''}">
                                    <div class="d-flex justify-content-between align-items-center gap-2">
                                      <span class="font-display small fw-bold tabular-nums">${TT.formatDateVi(s.startDateTime)} — ${TT.formatDateVi(s.endDateTime)}</span>
                                      <span class="tt-pill ${soldOut ? 'tt-status-cancelled' : 'tt-status-available'} tabular-nums" style="font-size:0.7rem">
                                        ${soldOut ? 'Hết chỗ' : `Còn ${s.availableSeats}/${s.totalSeats}`}
                                      </span>
                                    </div>
                                    <div class="text-ink-500 mt-1" style="font-size:0.76rem">Đợt #${s.id} · HDV: ${esc(s.assignedGuideName)}</div>
                                  </button>
                                </div>`;
                            })
                            .join('')}
                        </div>
                        <div class="border-top mt-4 pt-3">
                          <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
                            <span class="small fw-semibold text-ink-700">Tình trạng ghế trực tiếp (Đợt #${state.selectedSlotId})</span>
                            <div class="d-flex gap-3 text-ink-500" style="font-size:0.72rem">
                              <span class="d-inline-flex align-items-center gap-1"><span class="tt-seat-available d-inline-block rounded-1" style="width:12px;height:12px;border:1px solid"></span>Trống</span>
                              <span class="d-inline-flex align-items-center gap-1"><span class="tt-seat-reserved d-inline-block rounded-1" style="width:12px;height:12px;border:1px solid"></span>Đang giữ</span>
                              <span class="d-inline-flex align-items-center gap-1"><span class="tt-seat-booked d-inline-block rounded-1" style="width:12px;height:12px;border:1px solid"></span>Đã đặt</span>
                            </div>
                          </div>
                          <div class="tt-seat-grid">
                            ${state.seats
                              .map((seat) => {
                                const cls =
                                  seat.status === 'AVAILABLE'
                                    ? 'tt-seat-available'
                                    : seat.status === 'RESERVED'
                                      ? 'tt-seat-reserved'
                                      : 'tt-seat-booked';
                                return `<div class="tt-seat-cell ${cls} tabular-nums" title="${esc(seat.seatCode)}">${seat.seatNumber}</div>`;
                              })
                              .join('')}
                          </div>
                        </div>`
                  }
                </section>

                <!-- Overview -->
                <section class="mt-5">
                  <h2 class="fs-4 fw-bold">Tổng quan hành trình</h2>
                  <p class="mt-3 text-ink-700" style="max-width:70ch;white-space:pre-line;line-height:1.7">
                    ${esc(tour.description || 'Hành trình được tổ chức trọn gói bởi Travel Tour với phương tiện đời mới, lưu trú chọn lọc và hướng dẫn viên bản địa.')}
                  </p>
                </section>

                <!-- Itinerary -->
                <section class="mt-5">
                  <h2 class="fs-4 fw-bold mb-3">Lịch trình dự kiến</h2>
                  ${
                    itinerary.length
                      ? `<div class="tt-surface overflow-hidden">
                          ${itinerary
                            .map(
                              (step, idx) => `
                            <div class="p-4 ${idx > 0 ? 'border-top' : ''} d-flex flex-column flex-sm-row gap-2 gap-sm-4">
                              <span class="font-display fw-bold text-vermilion flex-shrink-0 tabular-nums" style="width:84px">${esc(step.day)}</span>
                              <div class="small text-ink-900 fw-medium lh-base">${esc(step.title)}</div>
                            </div>`
                            )
                            .join('')}
                        </div>`
                      : '<p class="tt-surface p-4 small text-ink-700">Lịch trình chi tiết từng ngày sẽ được gửi qua email ngay sau khi giữ chỗ.</p>'
                  }
                </section>
              </div>

              <!-- Sticky Booking Sidebar (Flat hierarchy, zero nested cards) -->
              <aside class="col-lg-4">
                <div class="tt-surface p-4 position-sticky" style="top:5.5rem;box-shadow:0 10px 30px rgba(11,59,60,0.08)">
                  <div class="d-flex justify-content-between align-items-baseline border-bottom pb-3">
                    <div>
                      <span class="small text-ink-500 d-block">Giá trọn gói / khách</span>
                      <span class="font-display fs-3 fw-extrabold text-pine-900 tabular-nums">${TT.formatCurrency(tour.price)}</span>
                    </div>
                    <span class="small text-ink-500 tabular-nums">${tour.duration} ngày</span>
                  </div>

                  <form id="reserve-form" class="mt-3 d-flex flex-column gap-3">
                    ${
                      activeSlot
                        ? `<div class="d-flex justify-content-between align-items-center border-bottom pb-3 small">
                            <span class="text-ink-500">Đợt khởi hành</span>
                            <span class="fw-semibold tabular-nums">${TT.formatDateVi(activeSlot.startDateTime)} · Còn ${activeSlot.availableSeats} ghế</span>
                          </div>`
                        : ''
                    }

                    <div>
                      <label class="form-label small fw-semibold text-ink-700 mb-1">Số lượng hành khách</label>
                      <div class="d-flex align-items-center justify-content-between tt-input-soft px-2 py-1">
                        <button type="button" id="guest-minus" class="btn btn-sm btn-light border" ${state.guests <= 1 ? 'disabled' : ''} aria-label="Giảm số khách">
                          <i data-lucide="minus" style="width:15px;height:15px"></i>
                        </button>
                        <span class="font-display fw-bold tabular-nums">${state.guests} khách</span>
                        <button type="button" id="guest-plus" class="btn btn-sm btn-light border" ${state.guests >= maxSelectable ? 'disabled' : ''} aria-label="Tăng số khách">
                          <i data-lucide="plus" style="width:15px;height:15px"></i>
                        </button>
                      </div>
                    </div>

                    <div>
                      <label for="promo-code" class="form-label small fw-semibold text-ink-700 mb-1">Mã ưu đãi giảm giá</label>
                      <input id="promo-code" type="text" value="${esc(state.promoCode)}" class="form-control tt-input-soft" placeholder="Nhập mã hoặc chọn bên dưới" />
                      ${
                        promotions.length
                          ? `<div class="d-flex flex-wrap gap-1 mt-2">
                              ${promotions
                                .map(
                                  (p) => `
                                <button type="button" data-promo="${esc(p.code)}" class="tt-pill ${state.promoCode === p.code ? 'btn-vermilion' : 'tt-status-neutral'}" style="cursor:pointer;font-size:0.72rem">
                                  ${esc(p.code)} (-${p.discountPercent}%)
                                </button>`
                                )
                                .join('')}
                            </div>`
                          : ''
                      }
                    </div>

                    <div class="rounded-3 p-3 small" style="background:var(--tt-mineral-50)">
                      <div class="d-flex justify-content-between text-ink-700">
                        <span class="tabular-nums">${TT.formatCurrency(tour.price)} × ${state.guests} khách</span>
                        <span class="fw-semibold tabular-nums">${TT.formatCurrency(baseTotal)}</span>
                      </div>
                      ${
                        discount > 0
                          ? `<div class="d-flex justify-content-between mt-1" style="color:#115e38">
                              <span>Mã ${esc(matchedPromo.code)} (-${matchedPromo.discountPercent}%)</span>
                              <span class="fw-semibold tabular-nums">-${TT.formatCurrency(discount)}</span>
                            </div>`
                          : ''
                      }
                      <div class="d-flex justify-content-between border-top pt-2 mt-2 font-display fs-6 fw-bold text-pine-900">
                        <span>Tổng thanh toán</span>
                        <span class="tabular-nums">${TT.formatCurrency(finalTotal)}</span>
                      </div>
                    </div>

                    <div id="reserve-error" class="alert alert-danger py-2 px-3 small mb-0 d-none" role="alert"></div>

                    <button type="submit" id="reserve-submit" class="btn btn-vermilion w-100 py-2.5 rounded-3 d-inline-flex align-items-center justify-content-center gap-2" ${!activeSlot || activeSlot.availableSeats < state.guests ? 'disabled' : ''}>
                      <span>${user ? 'Giữ chỗ & Sang thanh toán' : 'Đăng nhập để đặt chỗ'}</span>
                      <i data-lucide="arrow-right" style="width:16px;height:16px"></i>
                    </button>
                  </form>
                </div>
              </aside>
            </div>
          </div>`;

        if (window.lucide) window.lucide.createIcons();

        container.querySelectorAll('[data-photo]').forEach((btn) => {
          btn.addEventListener('click', () => {
            state.activePhoto = Number(btn.dataset.photo);
            render();
          });
        });

        container.querySelectorAll('[data-slot]').forEach((btn) => {
          btn.addEventListener('click', async () => {
            state.selectedSlotId = Number(btn.dataset.slot);
            state.seats = await TT.api.getSlotSeats(state.selectedSlotId).catch(() => []);
            render();
          });
        });

        container.querySelector('#guest-minus')?.addEventListener('click', () => {
          if (state.guests > 1) {
            state.guests -= 1;
            render();
          }
        });
        container.querySelector('#guest-plus')?.addEventListener('click', () => {
          if (state.guests < maxSelectable) {
            state.guests += 1;
            render();
          }
        });

        const promoInput = container.querySelector('#promo-code');
        promoInput?.addEventListener('input', (e) => {
          state.promoCode = e.target.value.toUpperCase();
        });
        promoInput?.addEventListener('change', () => render());

        container.querySelectorAll('[data-promo]').forEach((btn) => {
          btn.addEventListener('click', () => {
            const code = btn.dataset.promo;
            state.promoCode = state.promoCode === code ? '' : code;
            render();
          });
        });

        container.querySelector('#reserve-form')?.addEventListener('submit', async (e) => {
          e.preventDefault();
          if (!TT.getUser()) {
            window.location.hash = '#/auth?redirect=' + encodeURIComponent('#/tours/' + tour.id);
            return;
          }
          if (!activeSlot) return;
          const submitBtn = container.querySelector('#reserve-submit');
          const errBox = container.querySelector('#reserve-error');
          errBox.classList.add('d-none');
          submitBtn.disabled = true;
          submitBtn.textContent = 'Đang giữ ghế trên Redis...';
          try {
            const res = await TT.api.reserveSeats({
              slotId: activeSlot.id,
              numberOfPeople: state.guests,
              promotionCode: state.promoCode.trim() ? state.promoCode.trim().toUpperCase() : undefined,
            });
            window.location.hash = '#/bookings/' + res.bookingId;
          } catch (err) {
            errBox.textContent = err.message;
            errBox.classList.remove('d-none');
            submitBtn.disabled = false;
            submitBtn.textContent = 'Giữ chỗ & Sang thanh toán';
          }
        });
      };

      if (state.selectedSlotId) {
        state.seats = await TT.api.getSlotSeats(state.selectedSlotId).catch(() => []);
      }
      render();
    } catch (err) {
      container.innerHTML = `
        <div class="container py-5 text-center">
          <h1 class="fs-2 fw-bold">Không tìm thấy hành trình</h1>
          <p class="text-ink-700 mt-2">${esc(err.message)}</p>
          <a href="#/" class="btn btn-pine rounded-pill px-4 mt-3">Quay lại danh sách tour</a>
        </div>`;
    }
  };
})(window.TravelTour);
