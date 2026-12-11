(function () {
  'use strict';
  if (window.__icopayBlockNoticeWrapped) return;
  window.__icopayBlockNoticeWrapped = true;

  function isSale(url) {
    var u = String(url || '');
    if (u.indexOf('/api/pay/') < 0 || u.indexOf('/block-notice') >= 0) return false;
    return /\/(sale|start|request|subscribe)(\?|$)/.test(u);
  }

  function noticeUrl(url) {
    try {
      var abs = new URL(String(url), window.location.href);
      return abs.origin + '/api/pay/url/block-notice';
    } catch (e) {
      return '/api/pay/url/block-notice';
    }
  }

  function checkoutLang(body) {
    var active = document.querySelector('.pay-lang button.active, [data-lang].active, .pg-pay-lang-chip--active');
    if (active) {
      var fromBtn = active.getAttribute('data-lang') || String(active.textContent || '').trim();
      if (fromBtn) return fromBtn;
    }
    if (body) {
      return body.checkoutLang || body.lang || body.langCode || body.language || 'KOR';
    }
    return 'KOR';
  }

  function pickMessage(data, lang) {
    var messages = data && data.messages ? data.messages : null;
    var code = String(lang || '').trim().toUpperCase();
    var key = 'KO';
    if (code === 'ENG' || code === 'EN' || code === 'ENGLISH') key = 'EN';
    else if (code === 'JPN' || code === 'JP' || code === 'JA') key = 'JP';
    else if (code === 'CHN' || code === 'CH' || code === 'ZH' || code === 'CN') key = 'CH';
    else if (code === 'THA' || code === 'TH') key = 'TH';
    if (messages && messages[key]) return String(messages[key]);
    return data && data.message ? String(data.message) : '';
  }

  function identityKey(body) {
    var name = body.customerNm || body.buyerName || body.payName || '';
    if (!String(name).trim()) {
      name = String(body.payFirstname || body.firstName || '') + ' ' + String(body.payLastname || body.lastName || '');
    }
    var email = body.payEmailAddress || body.buyerEmail || body.email || body.customerId || body.customerEmail || body.custEmail || '';
    return 'icopayBcNotice:' + String(name).trim().toLowerCase() + '|' + String(email).trim().toLowerCase();
  }

  function noticeResponse(msg, data) {
    return new Response(JSON.stringify({
      success: false,
      message: msg,
      messages: data && data.messages ? data.messages : null,
      errorCode: 'BLOCKED_CUSTOMER_NOTICE',
      noticeRequired: true
    }), { status: 200, headers: { 'Content-Type': 'application/json' } });
  }

  function gate(url, bodyText, proceed) {
    var body;
    try { body = JSON.parse(bodyText); } catch (e) { return proceed(bodyText); }
    if (!body || typeof body !== 'object') return proceed(bodyText);
    var lang = checkoutLang(body);
    body.checkoutLang = lang;
    var key = identityKey(body);
    var acked = false;
    try { acked = sessionStorage.getItem(key) === '1'; } catch (eA) { acked = false; }
    if (acked) {
      body.blockNoticeAck = 'Y';
      try { sessionStorage.removeItem(key); } catch (eR) { /* ignore */ }
      return proceed(JSON.stringify(body));
    }
    return fetch(noticeUrl(url), {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(body)
    }).then(function (r) { return r.json(); }).then(function (res) {
      var data = res && res.data ? res.data : res;
      if (data && data.noticeRequired) {
        var msg = pickMessage(data, lang);
        try { window.alert(msg); } catch (eAlert) { /* ignore */ }
        try { sessionStorage.setItem(key, '1'); } catch (eS) { /* ignore */ }
        return noticeResponse(msg, data);
      }
      return proceed(bodyText);
    }).catch(function () {
      return proceed(bodyText);
    });
  }

  if (window.fetch) {
    var rawFetch = window.fetch.bind(window);
    window.fetch = function (input, init) {
      var url = typeof input === 'string' ? input : (input && input.url) || '';
      if (!isSale(url) || !init || typeof init.body !== 'string') {
        return rawFetch(input, init);
      }
      return gate(url, init.body, function (nextBody) {
        var nextInit = {};
        Object.keys(init).forEach(function (k) { nextInit[k] = init[k]; });
        nextInit.body = nextBody;
        return rawFetch(input, nextInit);
      });
    };
  }
})();
