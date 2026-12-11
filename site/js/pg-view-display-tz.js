/**
 * 목록 화면 일시적 표시 시간대 — 전산설정과 무관, 현재 조회 결과의 거래일·시간 2줄 중 표준(2줄)만 변경.
 */
(function (w) {
  'use strict';

  var STORAGE_KEY = 'pg_view_display_tz';
  var COMPARE_KEY = 'pg_ic_compare_tz';
  var LINE1_KEY = 'pg_ic_line1_tz';

  var TXN_DATETIME_COL_KEYS = {
    trnDate: 1, trnTime: 1, payCompletedAt: 1, payDttm: 1, payAprv: 1,
    transactionDate: 1, paymentDate: 1, sendDt: 1, createdAt: 1, payDt: 1,
    withdrawDt: 1, cancDt: 1, holdDttm: 1, settlementCloseDate: 1,
    settlementExecDate: 1, approveDt: 1, cancelDt: 1, calcDt: 1,
    contractDate: 1, updatedAt: 1, reservationStart: 1, reservationEnd: 1
  };

  var TZ_OPTIONS = [
    { v: 'Asia/Bangkok', tag: 'TH' },
    { v: 'Asia/Seoul', tag: 'KR' },
    { v: 'Asia/Tokyo', tag: 'JP' },
    { v: 'Asia/Shanghai', tag: 'CH' },
    { v: 'Asia/Ho_Chi_Minh', tag: 'VT' },
    { v: 'Asia/Singapore', tag: 'SG' },
    { v: 'Asia/Manila', tag: 'PP' },
    { v: 'Asia/Jakarta', tag: 'IN' },
    { v: 'Asia/Dubai', tag: 'UA' },
    { v: 'UTC', tag: 'UTC' },
    { v: 'Europe/London', tag: 'EU' },
    { v: 'America/New_York', tag: 'NY' },
    { v: 'America/Los_Angeles', tag: 'LA' }
  ];

  var I18N = {
    defaultOpt: {
      KO: '본사설정', EN: 'HQ settings', JP: '本社設定', CH: '总部设置', TH: 'ส่วนตั้งค่า HQ'
    },
    displayTime: {
      KO: '표시시간', EN: 'Display time', JP: '表示時間', CH: '显示时间', TH: 'เวลาที่แสดง'
    },
    title: {
      KO: '현재 목록의 거래일·거래시간 표시만 일시 변경합니다. 본사 전산설정·DB는 바뀌지 않습니다.',
      EN: 'Temporarily changes transaction date/time display for this list only. HQ settings and DB are unchanged.',
      JP: 'この一覧の取引日・時刻表示のみ一時変更します。本社設定・DBは変わりません。',
      CH: '仅临时更改本列表的交易日期/时间显示。不改变总部设置或数据库。',
      TH: 'เปลี่ยนการแสดงวันที่/เวลาธุรกรรมของรายการนี้ชั่วคราวเท่านั้น ไม่แก้การตั้งค่าสำนักงานใหญ่หรือ DB'
    },
    compare: { KO: '비교정렬', EN: 'Compare', JP: '比較基準', CH: '比较基准', TH: 'เทียบเวลา' },
    line1: { KO: '1줄추가', EN: 'Line 1', JP: '1行目追加', CH: '第1行附加', TH: 'บรรทัด 1' },
    line2: { KO: '2줄추가', EN: 'Line 2', JP: '2行目追加', CH: '第2行附加', TH: 'บรรทัด 2' }
  };

  function uiT(ko, i18nKey) {
    if (w.PG_UI && typeof w.PG_UI.t === 'function') return w.PG_UI.t(ko);
    if (i18nKey) return t(i18nKey);
    return ko;
  }

  function getLoc() {
    if (w.PG_PAY_LIST_I18N && typeof w.PG_PAY_LIST_I18N.getLocale === 'function') {
      return w.PG_PAY_LIST_I18N.getLocale();
    }
    if (w.PG_UI_I18N && typeof w.PG_UI_I18N.getLocale === 'function') {
      return String(w.PG_UI_I18N.getLocale() || 'KO').toUpperCase();
    }
    try {
      var saved = localStorage.getItem('pg_pay_list_ui_locale');
      if (saved) return String(saved).toUpperCase();
    } catch (eLoc) { /* ignore */ }
    return 'KO';
  }

  function t(key) {
    var loc = getLoc();
    var row = I18N[key];
    if (!row) return key;
    return row[loc] || row.EN || row.KO || key;
  }

  function esc(s) {
    return String(s == null ? '' : s)
      .replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');
  }

  function screenHasTxnDatetimeColumns(cfg) {
    if (!cfg || cfg.hideListGrid) return false;
    if (cfg.viewDisplayTimezone === false) return false;
    if (cfg.viewDisplayTimezone === true) return true;
    if (cfg.payListVariant || cfg.tableColumnGuide) return true;
    if (cfg.isDailySummaryScreen) return true;
    var cols = cfg.columns;
    if (cols && cols.length) {
      for (var i = 0; i < cols.length; i++) {
        var k = cols[i] && cols[i].key;
        if (k && TXN_DATETIME_COL_KEYS[k]) return true;
      }
    }
    return false;
  }

  function readStoredTz() {
    try {
      return localStorage.getItem(STORAGE_KEY) || '';
    } catch (e) {
      return '';
    }
  }

  function writeStoredTz(v) {
    try {
      if (!v) localStorage.removeItem(STORAGE_KEY);
      else localStorage.setItem(STORAGE_KEY, v);
    } catch (e) { /* ignore */ }
  }

  function readKey(key) {
    try { return localStorage.getItem(key) || ''; } catch (e) { return ''; }
  }

  function writeKey(key, v) {
    try {
      if (!v) localStorage.removeItem(key);
      else localStorage.setItem(key, v);
    } catch (e) { /* ignore */ }
  }

  function tzOptionsHtml(stored) {
    var h = '<option value="">' + esc(uiT('본사설정', 'defaultOpt')) + '</option>';
    TZ_OPTIONS.forEach(function (o) {
      var sel = stored === o.v ? ' selected' : '';
      h += '<option value="' + esc(o.v) + '"' + sel + '>' + esc(o.tag) + '</option>';
    });
    return h;
  }

  function labeledSelect(cls, id, name, labelKey, stored, ariaKo) {
    return '<span class="small text-muted pg-ic-tz-label" data-pg-ic-tz-label="' + esc(labelKey) + '">' + esc(t(labelKey)) + '</span>' +
      '<select class="form-select form-select-sm ' + cls + '" id="' + esc(id) + '" name="' + esc(name) + '" style="width:auto;min-width:4.6rem;max-width:6.5rem" aria-label="' + esc(uiT(ariaKo, labelKey)) + '">' +
      tzOptionsHtml(stored) + '</select>';
  }

  function faceText(value) {
    if (!value) return t('displayTime');
    for (var i = 0; i < TZ_OPTIONS.length; i++) {
      if (TZ_OPTIONS[i].v === value) return TZ_OPTIONS[i].tag;
    }
    return t('displayTime');
  }

  function buildToolbarHtml(tabId) {
    var tid = tabId || '';
    var selId = 'pgViewDisplayTz_' + tid;
    var stored = readStoredTz();
    var h = '<div class="pg-view-display-tz-wrap d-inline-flex align-items-center gap-1 me-1" title="' + esc(t('title')) + '">';
    h += '<select class="pg-view-display-tz-select d-none" id="' + esc(selId) + '" name="viewDisplayTimezone" aria-hidden="true" tabindex="-1">';
    h += '<option value="" data-pg-ui-t="본사설정"' + (!stored ? ' selected' : '') + '>' + esc(uiT('본사설정', 'defaultOpt')) + '</option>';
    TZ_OPTIONS.forEach(function (o) {
      var sel = stored === o.v ? ' selected' : '';
      h += '<option value="' + esc(o.v) + '"' + sel + '>' + esc(o.tag) + '</option>';
    });
    h += '</select>';
    h += '<div class="pg-view-tz-dd">';
    h += '<button type="button" class="form-select form-select-sm pg-view-tz-dd-btn" aria-haspopup="listbox" aria-expanded="false" aria-label="' + esc(t('displayTime')) + '">' + esc(faceText(stored)) + '</button>';
    h += '<div class="pg-view-tz-dd-menu" hidden role="listbox">';
    h += '<div class="pg-view-tz-dd-head" data-pg-view-tz-label="displayTime">' + esc(t('displayTime')) + '</div>';
    h += '<button type="button" class="pg-view-tz-dd-item' + (!stored ? ' is-active' : '') + '" data-tz="" role="option">' + esc(uiT('본사설정', 'defaultOpt')) + '</button>';
    TZ_OPTIONS.forEach(function (o) {
      h += '<button type="button" class="pg-view-tz-dd-item' + (stored === o.v ? ' is-active' : '') + '" data-tz="' + esc(o.v) + '" role="option">' + esc(o.tag) + '</button>';
    });
    h += '</div></div></div>';
    return h;
  }

  function closeMenus(except) {
    document.querySelectorAll('.pg-view-tz-dd-menu').forEach(function (menu) {
      if (menu === except) return;
      menu.hidden = true;
      var btn = menu.parentNode && menu.parentNode.querySelector('.pg-view-tz-dd-btn');
      if (btn) btn.setAttribute('aria-expanded', 'false');
    });
  }

  function placeMenu(btn, menu) {
    var r = btn.getBoundingClientRect();
    menu.style.position = 'fixed';
    menu.style.minWidth = Math.max(r.width, 118) + 'px';
    menu.style.left = Math.max(8, Math.min(r.left, window.innerWidth - Math.max(r.width, 118) - 8)) + 'px';
    menu.style.top = (r.bottom + 2) + 'px';
    menu.style.right = 'auto';
  }

  function syncDropdown(wrap) {
    if (!wrap) return;
    var sel = wrap.querySelector('.pg-view-display-tz-select');
    var btn = wrap.querySelector('.pg-view-tz-dd-btn');
    if (!sel || !btn) return;
    btn.textContent = faceText(sel.value || '');
    btn.setAttribute('aria-label', t('displayTime'));
    wrap.querySelectorAll('.pg-view-tz-dd-item').forEach(function (item) {
      var v = item.getAttribute('data-tz') || '';
      item.classList.toggle('is-active', v === (sel.value || ''));
      if (!v) item.textContent = uiT('본사설정', 'defaultOpt');
    });
    var head = wrap.querySelector('[data-pg-view-tz-label="displayTime"]');
    if (head) head.textContent = t('displayTime');
  }

  function bindDropdown(pane) {
    var wrap = pane.querySelector('.pg-view-display-tz-wrap');
    if (!wrap || wrap._pgViewTzDdBound) return;
    var sel = wrap.querySelector('.pg-view-display-tz-select');
    var btn = wrap.querySelector('.pg-view-tz-dd-btn');
    var menu = wrap.querySelector('.pg-view-tz-dd-menu');
    if (!sel || !btn || !menu) return;
    wrap._pgViewTzDdBound = true;
    syncDropdown(wrap);
    btn.addEventListener('click', function (e) {
      e.preventDefault();
      e.stopPropagation();
      var open = menu.hidden;
      closeMenus(open ? menu : null);
      menu.hidden = !open;
      btn.setAttribute('aria-expanded', open ? 'true' : 'false');
      if (open) placeMenu(btn, menu);
    });
    menu.addEventListener('click', function (e) {
      var item = e.target && e.target.closest ? e.target.closest('.pg-view-tz-dd-item') : null;
      if (!item) return;
      e.preventDefault();
      e.stopPropagation();
      var next = item.getAttribute('data-tz') || '';
      menu.hidden = true;
      btn.setAttribute('aria-expanded', 'false');
      if (sel.value !== next) {
        sel.value = next;
        sel.dispatchEvent(new Event('change', { bubbles: true }));
      }
      syncDropdown(wrap);
    });
    if (!document._pgViewTzDdDocBound) {
      document._pgViewTzDdDocBound = true;
      document.addEventListener('click', function () { closeMenus(null); });
      window.addEventListener('resize', function () { closeMenus(null); });
      window.addEventListener('scroll', function () { closeMenus(null); }, true);
    }
  }

  function buildIntegratedCheckToolbarHtml(tabId) {
    var tid = tabId || '';
    var h = '<div class="pg-view-display-tz-wrap pg-ic-tz-wrap d-inline-flex align-items-center gap-1 me-1" title="' + esc(uiT('목록 표시 시간대 안내', 'title')) + '">';
    h += labeledSelect('pg-ic-compare-tz-select', 'pgIcCompareTz_' + tid, 'compareAlignTimezone', 'compare', readKey(COMPARE_KEY), '비교정렬');
    h += labeledSelect('pg-ic-line1-tz-select', 'pgIcLine1Tz_' + tid, 'line1ExtraTimezone', 'line1', readKey(LINE1_KEY), '1줄추가');
    h += labeledSelect('pg-view-display-tz-select', 'pgViewDisplayTz_' + tid, 'viewDisplayTimezone', 'line2', readStoredTz(), '2줄추가');
    h += '</div>';
    return h;
  }

  function collectIntegratedCheck(pane) {
    var out = { compareAlignTimezone: '', line1ExtraTimezone: '' };
    if (!pane) return out;
    var c = pane.querySelector('.pg-ic-compare-tz-select');
    var l = pane.querySelector('.pg-ic-line1-tz-select');
    if (c && c.value) out.compareAlignTimezone = String(c.value).trim();
    if (l && l.value) out.line1ExtraTimezone = String(l.value).trim();
    return out;
  }

  function collectParam(pane) {
    if (!pane) return '';
    var el = pane.querySelector('.pg-view-display-tz-select');
    return el && el.value ? String(el.value).trim() : '';
  }

  function bindPane(pane, tabId, onChange) {
    if (!pane) return;
    var sel = pane.querySelector('.pg-view-display-tz-select');
    if (!sel || sel._pgViewTzBound) return;
    sel._pgViewTzBound = true;
    var stored = readStoredTz();
    if (stored && !sel.value) sel.value = stored;
    bindDropdown(pane);
    sel.addEventListener('change', function () {
      var wrap = sel.closest ? sel.closest('.pg-view-display-tz-wrap') : null;
      syncDropdown(wrap);
      writeStoredTz(sel.value || '');
      if (typeof onChange === 'function') onChange();
    });
    bindExtra(pane, '.pg-ic-compare-tz-select', COMPARE_KEY, onChange);
    bindExtra(pane, '.pg-ic-line1-tz-select', LINE1_KEY, onChange);
  }

  function bindExtra(pane, selector, storageKey, onChange) {
    var el = pane.querySelector(selector);
    if (!el || el._pgViewTzBound) return;
    el._pgViewTzBound = true;
    var stored = readKey(storageKey);
    if (stored && !el.value) el.value = stored;
    el.addEventListener('change', function () {
      writeKey(storageKey, el.value || '');
      if (typeof onChange === 'function') onChange();
    });
  }

  function refreshI18n(pane) {
    if (!pane) return;
    var sel = pane.querySelector('.pg-view-display-tz-select');
    if (!sel) return;
    var cur = sel.value;
    var def = sel.querySelector('option[value=""]');
    if (def) def.textContent = uiT('본사설정', 'defaultOpt');
    sel.value = cur;
    sel.setAttribute('aria-label', t('displayTime'));
    pane.querySelectorAll('[data-pg-view-tz-label]').forEach(function (lab) {
      var key = lab.getAttribute('data-pg-view-tz-label');
      lab.textContent = key && key !== 'displayTime' ? t(key) : t('displayTime');
    });
    var wrap = pane.querySelector('.pg-view-display-tz-wrap');
    if (wrap) wrap.setAttribute('title', t('title'));
    syncDropdown(wrap);
    bindDropdown(pane);
    pane.querySelectorAll('[data-pg-ic-tz-label]').forEach(function (lab) {
      var key = lab.getAttribute('data-pg-ic-tz-label');
      if (key) lab.textContent = t(key);
    });
    pane.querySelectorAll('.pg-ic-compare-tz-select, .pg-ic-line1-tz-select').forEach(function (extra) {
      var curExtra = extra.value;
      var blank = extra.querySelector('option[value=""]');
      if (blank) blank.textContent = uiT('본사설정', 'defaultOpt');
      extra.value = curExtra;
    });
  }

  w.PG_VIEW_DISPLAY_TZ = {
    screenHasTxnDatetimeColumns: screenHasTxnDatetimeColumns,
    buildToolbarHtml: buildToolbarHtml,
    buildIntegratedCheckToolbarHtml: buildIntegratedCheckToolbarHtml,
    collectIntegratedCheck: collectIntegratedCheck,
    collectParam: collectParam,
    bindPane: bindPane,
    refreshI18n: refreshI18n,
    refreshAll: function () {
      var seen = [];
      document.querySelectorAll('.pg-view-display-tz-select').forEach(function (sel) {
        var pane = (sel.closest && (sel.closest('.tab-pane') || sel.closest('.pg-view-display-tz-wrap'))) || sel.parentNode;
        if (!pane || seen.indexOf(pane) !== -1) return;
        seen.push(pane);
        refreshI18n(pane);
      });
    },
    readStoredTz: readStoredTz
  };
})(window);
