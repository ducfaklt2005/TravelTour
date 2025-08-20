window.TravelTour = window.TravelTour || {};

(function (TT) {
  const TOKEN_KEY = 'traveltour_token';
  const REFRESH_KEY = 'traveltour_refresh';
  const USER_KEY = 'traveltour_user';

  const FALLBACK_IMAGES = [
    '/images/hero-halong.jpg',
    '/images/dest-hoian.jpg',
    '/images/dest-sapa.jpg',
    '/images/dest-phuquoc.jpg',
  ];

  TT.escapeHtml = function (val) {
    if (val === null || val === undefined) return '';
    return String(val)
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&#39;');
  };

  TT.getToken = function () {
    return localStorage.getItem(TOKEN_KEY);
  };

  TT.getUser = function () {
    const raw = localStorage.getItem(USER_KEY);
    if (!raw) return null;
    try {
      return JSON.parse(raw);
    } catch {
      return null;
    }
  };

  TT.isStaffOrAdmin = function () {
    const u = TT.getUser();
    return Boolean(u && (u.role === 'ADMIN' || u.role === 'EMPLOYEE'));
  };

  TT.saveAuth = function (auth) {
    localStorage.setItem(TOKEN_KEY, auth.token);
    if (auth.refreshToken) localStorage.setItem(REFRESH_KEY, auth.refreshToken);
    localStorage.setItem(USER_KEY, JSON.stringify(auth.user));
  };

  TT.clearAuth = function () {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(REFRESH_KEY);
    localStorage.removeItem(USER_KEY);
  };

  TT.request = async function (path, options = {}) {
    const token = TT.getToken();
    const headers = Object.assign({}, options.headers || {});
    if (options.body && !headers['Content-Type']) {
      headers['Content-Type'] = 'application/json';
    }
    if (token && !headers['Authorization']) {
      headers['Authorization'] = 'Bearer ' + token;
    }

    const res = await fetch(path, Object.assign({}, options, { headers }));
    const text = await res.text();
    let data = null;
    if (text) {
      try {
        data = JSON.parse(text);
      } catch {
        data = text;
      }
    }

    if (!res.ok) {
      let msg = 'Lỗi máy chủ (' + res.status + ')';
      if (data && typeof data === 'object') {
        if (data.message) msg = data.message;
        else if (data.error) msg = data.error;
        if (data.errors && typeof data.errors === 'object') {
          const first = Object.values(data.errors)[0];
          if (first) msg = first;
        }
      }
      const err = new Error(msg);
      err.status = res.status;
      throw err;
    }
    return data;
  };

  TT.api = {
    login: (body) => TT.request('/api/auth/login', { method: 'POST', body: JSON.stringify(body) }),
    register: (body) => TT.request('/api/auth/register', { method: 'POST', body: JSON.stringify(body) }),
    logout: () => TT.request('/api/auth/logout', { method: 'POST' }),

    getTours: () => TT.request('/api/tours'),
    getTourById: (id) => TT.request('/api/tours/' + id),
    createTour: (body) => TT.request('/api/tours', { method: 'POST', body: JSON.stringify(body) }),
    deleteTour: (id) => TT.request('/api/tours/' + id, { method: 'DELETE' }),

    getCategories: () => TT.request('/api/categories'),
    createCategory: (body) => TT.request('/api/categories', { method: 'POST', body: JSON.stringify(body) }),

    getDestinations: () => TT.request('/api/destinations'),
    createDestination: (body) => TT.request('/api/destinations', { method: 'POST', body: JSON.stringify(body) }),

    getLocations: () => TT.request('/api/locations'),
    createLocation: (body) => TT.request('/api/locations', { method: 'POST', body: JSON.stringify(body) }),

    getAllSlots: () => TT.request('/api/tour-slots'),
    getSlotsByTour: (tourId) => TT.request('/api/tour-slots/tour/' + tourId),
    getSlotSeats: (slotId) => TT.request('/api/tour-slots/' + slotId + '/seats'),
    createSlot: (body) => TT.request('/api/tour-slots', { method: 'POST', body: JSON.stringify(body) }),

    getActivePromotions: () => TT.request('/api/promotions/active'),
    getAllPromotions: () => TT.request('/api/promotions'),
    createPromotion: (body) => TT.request('/api/promotions', { method: 'POST', body: JSON.stringify(body) }),

    reserveSeats: (body) => TT.request('/api/bookings/reserve', { method: 'POST', body: JSON.stringify(body) }),
    updatePassengers: (bookingId, passengers) =>
      TT.request('/api/bookings/' + bookingId + '/passengers', {
        method: 'PUT',
        body: JSON.stringify({ passengers }),
      }),
    payBooking: (bookingId, method, note) =>
      TT.request('/api/bookings/' + bookingId + '/pay', {
        method: 'POST',
        body: JSON.stringify({ method, note }),
      }),
    cancelBooking: (bookingId) => TT.request('/api/bookings/' + bookingId + '/cancel', { method: 'POST' }),
    getBookingById: (id) => TT.request('/api/bookings/' + id),
    getMyBookings: () => TT.request('/api/bookings/my?page=0&size=20'),
    getAllBookings: () => TT.request('/api/bookings?page=0&size=30'),

    getProfile: () => TT.request('/api/users/profile'),
    updateProfile: (body) => TT.request('/api/users/profile', { method: 'PUT', body: JSON.stringify(body) }),
    getAllUsers: () => TT.request('/api/users'),
    toggleUserStatus: (id, enabled) =>
      TT.request('/api/users/' + id + '/status?enabled=' + enabled, { method: 'PATCH' }),

    getAuditLogs: () => TT.request('/api/audit-logs/recent?limit=15'),
  };

  TT.formatCurrency = function (amount) {
    if (amount === null || amount === undefined || Number.isNaN(Number(amount))) return 'Liên hệ';
    const num = Number(amount);
    if (num >= 10000) {
      return new Intl.NumberFormat('vi-VN', {
        style: 'currency',
        currency: 'VND',
        maximumFractionDigits: 0,
      }).format(num);
    }
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD',
      maximumFractionDigits: 0,
    }).format(num);
  };

  TT.formatDateVi = function (iso) {
    if (!iso) return 'Linh hoạt';
    const d = new Date(iso);
    if (Number.isNaN(d.getTime())) return String(iso);
    return new Intl.DateTimeFormat('vi-VN', {
      day: '2-digit',
      month: '2-digit',
      year: 'numeric',
    }).format(d);
  };

  TT.parseImages = function (raw, fallbackIdx = 0) {
    if (raw && String(raw).trim()) {
      const s = String(raw).trim();
      if (s.startsWith('[')) {
        try {
          const arr = JSON.parse(s);
          if (Array.isArray(arr)) {
            const valid = arr.filter((u) => typeof u === 'string' && u.trim());
            if (valid.length) return valid;
          }
        } catch {
          // ignore
        }
      }
      if (s.includes(',')) {
        const parts = s.split(',').map((x) => x.trim()).filter(Boolean);
        if (parts.length) return parts;
      }
      if (s.startsWith('http') || s.startsWith('/')) return [s];
    }
    return [FALLBACK_IMAGES[Math.abs(fallbackIdx) % FALLBACK_IMAGES.length]];
  };

  TT.getPrimaryImage = function (raw, fallbackIdx = 0) {
    return TT.parseImages(raw, fallbackIdx)[0];
  };

  TT.parseItinerary = function (raw) {
    if (!raw || !String(raw).trim()) return [];
    return String(raw)
      .trim()
      .split(/\n+/)
      .map((line) => line.trim())
      .filter(Boolean)
      .map((line, idx) => {
        const colon = line.indexOf(':');
        if (colon > 0 && colon < 24) {
          return { day: line.slice(0, colon).trim(), title: line.slice(colon + 1).trim() };
        }
        return { day: 'Ngày ' + (idx + 1), title: line };
      });
  };

  TT.parseAttractions = function (raw) {
    if (!raw) return [];
    return String(raw).split(/[,;\n]+/).map((s) => s.trim()).filter(Boolean);
  };

  TT.statusMeta = function (status) {
    switch (status) {
      case 'AVAILABLE':
        return { label: 'Còn chỗ', cls: 'tt-status-available' };
      case 'FULL':
        return { label: 'Hết chỗ', cls: 'tt-status-full' };
      case 'CANCELLED':
        return { label: 'Tạm hủy', cls: 'tt-status-cancelled' };
      default:
        return { label: status || 'Mở bán', cls: 'tt-status-neutral' };
    }
  };

  TT.renderQrSvg = function (code) {
    let hash = 2166136261;
    const str = String(code || 'TRAVELTOUR');
    for (let i = 0; i < str.length; i++) {
      hash ^= str.charCodeAt(i);
      hash = Math.imul(hash, 16777619);
    }
    let rects = '';
    for (let r = 0; r < 9; r++) {
      for (let c = 0; c < 9; c++) {
        const isCorner = (r < 3 && c < 3) || (r < 3 && c >= 6) || (r >= 6 && c < 3);
        let filled = false;
        if (isCorner) {
          const edge = r === 0 || r === 2 || r === 6 || r === 8 || c === 0 || c === 2 || c === 6 || c === 8;
          const center = (r === 1 && c === 1) || (r === 1 && c === 7) || (r === 7 && c === 1);
          filled = edge || center;
        } else {
          filled = (((hash >>> ((r * 9 + c) % 24)) ^ (r * 7 + c * 13)) & 1) === 1;
        }
        if (filled) {
          rects += `<rect x="${c * 10}" y="${r * 10}" width="9" height="9" rx="1.5" fill="#0B3B3C" />`;
        }
      }
    }
    return `<svg viewBox="0 0 90 90" width="96" height="96" class="rounded-3 border bg-white p-1 flex-shrink-0" role="img" aria-label="Mã QR ${TT.escapeHtml(str)}">${rects}</svg>`;
  };
})(window.TravelTour);
