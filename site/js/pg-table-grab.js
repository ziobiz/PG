/**
 * 목록 표 가로바·Grab (OPS Grab과 동일 UX)
 * - 표가 화면 안에 들어가면 가로바를 숨긴다.
 * - 가로 스크롤이 필요하면 헬로 오른쪽에 Grab을 보이고, 드래그로 표를 민다.
 */
(function (global) {
  'use strict';

  var STORAGE_KEY = 'pg_table_grab_on';
  var OVERFLOW_PX = 6;
  var SCROLL_SEL = [
    '.table-responsive',
    '.table-scrollable',
    '.hq-pg-api-mng-scroll',
    '.integrated-report-wrap',
    '.commission-list-table-wrap',
    '.hq-default-comm-policy-scroll',
    '.hq-comm-tier-wrap',
    '.merchant-deploy-table-wrap',
    '.chatbot-prod-table-responsive',
    '.pg-binding-list-wrap',
    '.attach-table-wrap',
    '.pg-grab-scroll'
  ].join(',');

  var WIDE_URLS = {
    '/comp/compMngTree': 1,
    '/commission/commisionList': 1,
    '/calc/calcList': 1,
    '/settlement/distributionList': 1,
    '/calc/dailyFee': 1,
    '/calc/feeList': 1,
    '/settlement/feeList': 1,
    '/ops/costAudit': 1,
    '/ops/agencyTxnList': 1,
    '/ops/distributionTxnList': 1,
    '/ops/distributionSettlement': 1,
    '/hq/pgApiMng': 1,
    '/ops/integratedReport': 1,
    '/calc/chillPaySettlementList': 1,
    '/hq/defaultCommission': 1,
    '/hq/pgAgencyCostPolicy': 1,
    '/chatbot/productMng': 1,
    '/hq/apiMerchantDeployReg': 1,
    '/hq/merchantApiGenerate': 1,
    '/hq/merchantApiDeployDocs': 1,
    '/ops/costAudit': 1
  };

  var applying = false;
  var grabOn = false;
  var panBound = false;

  function t(ko) {
    if (global.PG_UI_I18N && typeof global.PG_UI_I18N.t === 'function') {
      return global.PG_UI_I18N.t(ko);
    }
    return ko;
  }

  function paneUrl(pane) {
    if (!pane) return '';
    return String(pane.getAttribute('formurl') || pane.getAttribute('data-url') || '').split('?')[0];
  }

  function isWideUrl(url) {
    return !!(url && WIDE_URLS[url]);
  }

  function loadGrabPref() {
    try {
      grabOn = global.localStorage.getItem(STORAGE_KEY) === '1';
    } catch (e) {
      grabOn = false;
    }
  }

  function saveGrabPref() {
    try {
      global.localStorage.setItem(STORAGE_KEY, grabOn ? '1' : '0');
    } catch (e) { /* ignore */ }
  }

  function activePane() {
    var cm = document.getElementById('contentsMain');
    if (!cm) return null;
    return cm.querySelector('.tab-pane.tabConDiv.show.active') || cm.querySelector('.tab-pane.show.active');
  }

  function collectScrollers(root) {
    var out = [];
    if (!root || !root.querySelectorAll) return out;
    root.querySelectorAll(SCROLL_SEL).forEach(function (el) {
      if (el && el.nodeType === 1) out.push(el);
    });
    return out;
  }

  function scrollerOverflows(el) {
    if (!el) return false;
    var sw = el.scrollWidth || 0;
    var cw = el.clientWidth || 0;
    if (sw > cw + OVERFLOW_PX) return true;
    var table = el.querySelector && el.querySelector('table');
    if (table) {
      var tw = table.scrollWidth || table.offsetWidth || 0;
      if (tw > cw + OVERFLOW_PX) return true;
    }
    return false;
  }

  function paneNeedsHScroll(pane) {
    if (!pane) return false;
    var url = paneUrl(pane);
    if (url === '/ops/taxReport') return false;
    var wraps = collectScrollers(pane);
    var i;
    for (i = 0; i < wraps.length; i++) {
      if (scrollerOverflows(wraps[i])) return true;
    }
    var inner = pane.closest ? pane.closest('.content-inner') : null;
    if (inner && (inner.scrollWidth || 0) > (inner.clientWidth || 0) + OVERFLOW_PX) {
      var tables = pane.querySelectorAll('table.table');
      for (i = 0; i < tables.length; i++) {
        if ((tables[i].scrollWidth || 0) > (inner.clientWidth || 0) + OVERFLOW_PX) return true;
      }
    }
    return false;
  }

  function buttonId(pane) {
    return 'viewSettingGrabBtn_' + (pane && pane.id ? pane.id : '');
  }

  function grabTitle(on) {
    return on
      ? t('Grab 활성 — 표를 드래그하면 좌우 스크롤')
      : t('Grab — 표 드래그 스크롤 켜기');
  }

  function syncGrabButton(btn, needed) {
    if (!btn) return;
    if (needed) {
      btn.classList.remove('d-none');
      btn.style.display = '';
    } else {
      btn.classList.add('d-none');
    }
    var on = !!(needed && grabOn);
    btn.classList.toggle('on-grab-active', on);
    btn.classList.toggle('btn-outline-secondary', !on);
    btn.setAttribute('aria-pressed', on ? 'true' : 'false');
    btn.title = grabTitle(on);
    var span = btn.querySelector('[data-pg-ui-t]');
    if (span) span.textContent = 'Grab';
    else if (!btn.textContent || btn.textContent.trim() === '') btn.textContent = 'Grab';
  }

  function ensureGrabButton(pane, needed) {
    if (!pane || !pane.querySelector) return null;
    var id = buttonId(pane);
    var btn = pane.querySelector('#' + id) || document.getElementById(id);
    if (!btn) {
      btn = document.createElement('button');
      btn.type = 'button';
      btn.id = id;
      btn.className = 'btn btn-sm btn-outline-secondary btn-view-setting-grab';
      btn.innerHTML = '<span data-pg-ui-t="Grab">Grab</span>';
      var hello = pane.querySelector('[id^="viewSettingHelloBtn_"]');
      if (hello && hello.parentNode) {
        if (hello.nextSibling) hello.parentNode.insertBefore(btn, hello.nextSibling);
        else hello.parentNode.appendChild(btn);
      } else {
        var bar = pane.querySelector('.screen-action-buttons') || pane.querySelector('.screen-summary-action-row');
        if (bar) bar.appendChild(btn);
        else return null;
      }
    }
    if (!btn._pgGrabBound) {
      btn._pgGrabBound = true;
      btn.addEventListener('click', function (ev) {
        ev.preventDefault();
        grabOn = !grabOn;
        saveGrabPref();
        refreshPane(pane);
      });
    }
    syncGrabButton(btn, needed);
    return btn;
  }

  function applyContentInner(pane, needed) {
    var inner = document.querySelector('.content-inner');
    if (!inner) return;
    inner.classList.toggle('pg-hscroll-fit-inner', !needed);
    inner.classList.toggle('pg-hscroll-need-inner', !!needed);
  }

  function applyPaneClasses(pane, needed) {
    if (!pane || !pane.classList) return;
    pane.classList.toggle('pg-hscroll-fit', !needed);
    pane.classList.toggle('pg-hscroll-need', !!needed);
    pane.classList.toggle('pg-grab-needed', !!needed);
    var wraps = collectScrollers(pane);
    wraps.forEach(function (w) {
      w.classList.toggle('pg-hscroll-fit-wrap', !needed);
      w.classList.toggle('pg-hscroll-need-wrap', !!needed);
      w.classList.toggle('pg-grab-scroll', !!needed);
    });
  }

  function syncBodyGrab(pane, needed) {
    var active = !!(needed && grabOn && pane && pane.classList && pane.classList.contains('active'));
    document.body.classList.toggle('pg-grab-on', active);
    document.body.classList.toggle('on-grab-on', active);
  }

  function measurePane(pane) {
    if (!pane) return false;
    applying = true;
    pane.classList.remove('pg-hscroll-fit');
    pane.classList.remove('pg-hscroll-need');
    pane.classList.add('pg-hscroll-measure');
    var needed = false;
    try {
      void pane.offsetWidth;
      needed = paneNeedsHScroll(pane);
    } finally {
      pane.classList.remove('pg-hscroll-measure');
      applying = false;
    }
    return needed;
  }

  function refreshPane(pane) {
    if (!pane || applying) return;
    var url = paneUrl(pane);
    if (!url || url === '/main') {
      applyPaneClasses(pane, false);
      ensureGrabButton(pane, false);
      if (pane.classList && pane.classList.contains('active')) {
        applyContentInner(pane, false);
        syncBodyGrab(pane, false);
      }
      return;
    }
    var needed = measurePane(pane);
    applyPaneClasses(pane, needed);
    ensureGrabButton(pane, needed);
    if (pane.classList && (pane.classList.contains('active') || pane.classList.contains('show'))) {
      applyContentInner(pane, needed);
      syncBodyGrab(pane, needed);
    }
  }

  function refreshActive() {
    refreshPane(activePane());
  }

  function isInteractive(el) {
    if (!el || !el.closest) return false;
    var tag = el.tagName;
    if (tag === 'INPUT' || tag === 'SELECT' || tag === 'TEXTAREA' || tag === 'BUTTON' || tag === 'A' || tag === 'LABEL') {
      return true;
    }
    if (el.closest('input, select, textarea, button, a, label, .pg-col-resize-handle, .pg-th-has-resize, .column-guide-checkboxes, .view-setting-panel')) {
      return true;
    }
    return false;
  }

  function findScrollParent(start) {
    var el = start;
    while (el && el !== document.body) {
      if (el instanceof HTMLElement && el.matches && el.matches(SCROLL_SEL)) {
        if ((el.scrollWidth || 0) > (el.clientWidth || 0) + OVERFLOW_PX || (el.scrollHeight || 0) > (el.clientHeight || 0) + OVERFLOW_PX) {
          return el;
        }
      }
      if (el instanceof HTMLElement) {
        var style = global.getComputedStyle(el);
        var ox = style.overflowX;
        if ((ox === 'auto' || ox === 'scroll') && el.scrollWidth > el.clientWidth + OVERFLOW_PX) {
          return el;
        }
      }
      el = el.parentElement;
    }
    return null;
  }

  function bindPan() {
    if (panBound) return;
    panBound = true;
    var scrolling = null;
    var startX = 0;
    var startY = 0;
    var originLeft = 0;
    var originTop = 0;
    var dragging = false;
    var pointerId = null;

    function onDown(e) {
      if (!document.body.classList.contains('pg-grab-on')) return;
      if (e.button !== 0) return;
      var target = e.target;
      if (isInteractive(target)) return;
      var box = findScrollParent(target);
      if (!box) return;
      scrolling = box;
      startX = e.clientX;
      startY = e.clientY;
      originLeft = box.scrollLeft;
      originTop = box.scrollTop;
      dragging = true;
      pointerId = e.pointerId;
      try { box.setPointerCapture(e.pointerId); } catch (eCap) { /* ignore */ }
      box.classList.add('pg-grabbing');
      box.classList.add('on-grabbing');
      e.preventDefault();
    }

    function onMove(e) {
      if (!dragging || !scrolling) return;
      if (pointerId != null && e.pointerId !== pointerId) return;
      scrolling.scrollLeft = originLeft - (e.clientX - startX);
      scrolling.scrollTop = originTop - (e.clientY - startY);
    }

    function onUp(e) {
      if (!dragging) return;
      if (pointerId != null && e.pointerId !== pointerId) return;
      dragging = false;
      if (scrolling) {
        scrolling.classList.remove('pg-grabbing');
        scrolling.classList.remove('on-grabbing');
        try {
          if (pointerId != null) scrolling.releasePointerCapture(pointerId);
        } catch (eRel) { /* ignore */ }
      }
      scrolling = null;
      pointerId = null;
    }

    document.addEventListener('pointerdown', onDown, true);
    document.addEventListener('pointermove', onMove, true);
    document.addEventListener('pointerup', onUp, true);
    document.addEventListener('pointercancel', onUp, true);
  }

  var refreshTimer = 0;
  function scheduleRefresh(pane) {
    if (refreshTimer) global.clearTimeout(refreshTimer);
    refreshTimer = global.setTimeout(function () {
      refreshTimer = 0;
      if (pane) refreshPane(pane);
      else refreshActive();
    }, 80);
  }

  function initObservers() {
    var cm = document.getElementById('contentsMain');
    if (cm && typeof MutationObserver !== 'undefined') {
      var mo = new MutationObserver(function () {
        if (applying) return;
        scheduleRefresh(activePane());
      });
      mo.observe(cm, { childList: true, subtree: true });
    }
    global.addEventListener('resize', function () { scheduleRefresh(activePane()); });
    document.addEventListener('shown.bs.tab', function () { scheduleRefresh(activePane()); });
  }

  loadGrabPref();
  bindPan();

  global.PG_TABLE_GRAB = {
    refresh: refreshPane,
    refreshActive: refreshActive,
    schedule: scheduleRefresh,
    isNeeded: function (pane) { return paneNeedsHScroll(pane || activePane()); },
    isEnabled: function () { return !!grabOn; }
  };

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', function () {
      initObservers();
      scheduleRefresh(activePane());
    });
  } else {
    initObservers();
    scheduleRefresh(activePane());
  }
})(typeof window !== 'undefined' ? window : this);
