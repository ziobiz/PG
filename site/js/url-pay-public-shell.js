/**
 * ChillPay·JPAY 공통 URL 결제 프레젠테이션(언어·결제문구·표시통화 FX).
 * pay.html / jpay-pay.html 에서 PG_URL_PAY_SHELL 로 사용합니다.
 */
(function (g) {
  'use strict';

  var URL_PAY_DEFAULT_TAB_TITLE = {
    KOR: 'ICOPAY 간편결제',
    ENG: 'ICOPAY Easy Payment',
    JPN: 'ICOPAY かんたん決済',
    CHN: 'ICOPAY 便捷支付',
    THA: 'ICOPAY ชำระเงินง่าย'
  };

  function resolveUrlPayBrowserTabTitle(lang, cardCopy, tFn) {
    if (cardCopy && cardCopy.browserTabTitle && typeof cardCopy.browserTabTitle === 'object') {
      var custom = String(pickLangMap(cardCopy.browserTabTitle, lang) || '').trim();
      if (custom) return custom;
    }
    if (typeof tFn === 'function') {
      var fromT = String(tFn('title') || '').trim();
      if (fromT && fromT !== 'title') return fromT;
    }
    return URL_PAY_DEFAULT_TAB_TITLE[lang] || URL_PAY_DEFAULT_TAB_TITLE.ENG;
  }

  function applyUrlPayBrowserTabTitle(lang, cardCopy, tFn) {
    g.document.title = resolveUrlPayBrowserTabTitle(lang, cardCopy, tFn);
  }

  function pickLangMap(m, lang) {
    if (!m || typeof m !== 'object') return '';
    var L = lang || 'ENG';
    if (m[L]) {
      var hit = String(m[L]);
      var ko0 = m.KOR != null ? String(m.KOR) : (m.KO != null ? String(m.KO) : '');
      if (hit && ko0 && hit === ko0 && L !== 'KOR' && L !== 'KO') {
        var trSame = translateKnownCopy(ko0, L);
        if (trSame) return trSame;
      }
      if (hit) return hit;
    }
    var ko = m.KOR != null ? String(m.KOR) : (m.KO != null ? String(m.KO) : '');
    var tr = translateKnownCopy(ko, L);
    if (tr) return tr;
    if (m.ENG) return String(m.ENG);
    if (ko) return ko;
    var ks = Object.keys(m);
    return ks.length ? String(m[ks[0]]) : '';
  }

  function translateKnownCopy(ko, lang) {
    if (!ko) return '';
    try {
      if (g.PG_URL_PAY_COPY_I18N && typeof g.PG_URL_PAY_COPY_I18N.lookup === 'function') {
        return String(g.PG_URL_PAY_COPY_I18N.lookup(ko, lang) || '');
      }
    } catch (e0) {}
    return '';
  }

  function absPayAssetUrl(path) {
    if (!path) return '';
    var p = String(path).trim();
    if (!p) return '';
    if (/^https?:\/\//i.test(p)) return p;
    try {
      return new URL(p, g.location.origin).href;
    } catch (e) {
      return p.charAt(0) === '/' ? p : '/' + p;
    }
  }

  function fetchJsonWithRetry(url, attempts, delayMs) {
    var left = attempts != null ? attempts : 3;
    var delay = delayMs != null ? delayMs : 500;
    function run() {
      return fetch(url, { credentials: 'omit', cache: 'no-store' }).then(function (r) {
        return r.text().then(function (text) {
          if (!r.ok) throw new Error(text || ('HTTP ' + r.status));
          return text ? JSON.parse(text) : {};
        });
      }).catch(function (err) {
        left -= 1;
        if (left <= 0) throw err;
        return new Promise(function (resolve) {
          setTimeout(resolve, delay);
        }).then(run);
      });
    }
    return run();
  }

  /**
   * @param {object} opts
   * @param {string} opts.lang
   * @param {object} [opts.cardCopy] urlPayCardCopy from checkout-context
   * @param {function} opts.t i18n lookup
   * @param {function} [opts.onApply] called after DOM text updates
   */
  function applyCardCopyPresentation(opts) {
    opts = opts || {};
    var lang = opts.lang || 'ENG';
    var c = opts.cardCopy;
    g.__payUrlCardCopy = c || null;
    var sub = document.querySelector('#jpayBrandBlock .pay-brand-sub, #payBrandTextWrap .pay-brand-sub, .pay-brand-sub');
    if (sub && c && c.brandSub && !opts.skipBrandSub) {
      var bs = pickLangMap(c.brandSub, lang);
      if (bs) sub.textContent = bs;
    } else if (sub && opts.t && !opts.skipBrandSub) {
      var fb = opts.t('brandSub3ds') || opts.t('brandSub');
      if (fb) sub.textContent = fb;
    }
    applyUrlPayBrowserTabTitle(lang, c, opts.t);
    var favPath = (c && c.faviconUrl) ? String(c.faviconUrl).trim() : '';
    var head = g.document.head;
    if (head) {
      var link = g.document.querySelector('link[data-pay-favicon="1"]');
      if (!favPath) {
        if (link) link.remove();
      } else {
        var href = absPayAssetUrl(favPath);
        if (!href) return;
        if (!link) {
          link = g.document.createElement('link');
          link.setAttribute('data-pay-favicon', '1');
          link.setAttribute('rel', 'icon');
          link.setAttribute('type', 'image/png');
          head.appendChild(link);
        }
        link.setAttribute('href', href + (href.indexOf('?') >= 0 ? '&' : '?') + 'v=' + Date.now());
      }
    }
    var sec = g.document.getElementById('payCardSectionLabel');
    var note = g.document.getElementById('payCardNoteText');
    if (sec) {
      var t1 = c && c.cardSection ? pickLangMap(c.cardSection, lang) : '';
      sec.textContent = t1 || (opts.t ? opts.t('card') : 'Card');
    }
    if (note) {
      var tNote = c && c.cardNote ? pickLangMap(c.cardNote, lang) : '';
      if (tNote) {
        note.textContent = tNote;
        note.classList.remove('d-none');
      } else {
        note.textContent = '';
        note.classList.add('d-none');
      }
    }
    if (typeof opts.onApply === 'function') opts.onApply();
  }

  function applyAmountScaleNotice(opts) {
    opts = opts || {};
    var el = g.document.getElementById('payAmountScaleNotice');
    if (!el) return;
    function hide() {
      el.textContent = '';
      el.classList.add('d-none');
    }
    var c = opts.cardCopy;
    var mode = String(opts.scaleMode || 'SAME').toUpperCase();
    if (mode !== 'MULTIPLY_100' && mode !== 'DIVIDE_100') {
      hide();
      return;
    }
    if (!c || typeof c !== 'object') {
      hide();
      return;
    }
    var showFlag = c.amountScaleNoticeShow;
    if (showFlag === false || showFlag === 'N' || showFlag === 'n' || showFlag === 0) {
      hide();
      return;
    }
    var map = c.amountScaleNotice;
    var custom = map && typeof map === 'object' ? pickLangMap(map, opts.lang) : '';
    if (!custom) {
      hide();
      return;
    }
    el.textContent = custom;
    el.classList.remove('d-none');
  }

  /** 청구예상 금액과 같은 소수·반올림. 한도 비교도 이 금액을 쓴다. */
  function payFxEffectiveRoundSpec(setCur, roundSpec) {
    var spec = roundSpec || {};
    var customOn = spec.enabled === true || String(spec.enabled).toUpperCase() === 'Y' || String(spec.enabled).toUpperCase() === 'TRUE';
    var facDp = (setCur === 'JPY' || setCur === 'KRW') ? 0 : 2;
    var dp = parseInt(String(spec.decimalPlaces != null ? spec.decimalPlaces : ''), 10);
    if (isNaN(dp) || dp < 0) dp = facDp;
    if (dp > 8) dp = 8;
    var rm = String(spec.roundMode || 'HALF_UP').trim().toUpperCase();
    if (rm !== 'CEILING' && rm !== 'HALF_UP' && rm !== 'DOWN') rm = 'HALF_UP';
    return { enabled: true, decimalPlaces: dp, roundMode: rm, legacyDefault: !customOn };
  }

  function payFxRoundSettleAmount(n, roundSpec) {
    if (!isFinite(n)) return n;
    var spec = roundSpec || {};
    var dp = parseInt(String(spec.decimalPlaces != null ? spec.decimalPlaces : '2'), 10);
    if (isNaN(dp) || dp < 0) dp = 2;
    if (dp > 8) dp = 8;
    var rm = String(spec.roundMode || 'HALF_UP').trim().toUpperCase();
    var factor = Math.pow(10, dp);
    var scaled = n * factor;
    var rounded;
    if (rm === 'CEILING') {
      rounded = n >= 0 ? Math.ceil(scaled - 1e-12) : Math.floor(scaled + 1e-12);
    } else if (rm === 'DOWN') {
      rounded = n >= 0 ? Math.floor(scaled + 1e-12) : Math.ceil(scaled - 1e-12);
    } else {
      rounded = Math.round(scaled);
    }
    return rounded / factor;
  }

  /**
   * 표시통화(FX) UI — ChillPay display-fx-quote API 재사용.
   * @param {object} st mutable state: urlPayFxQuote, urlPayDisplayFxActive, ...
   */
  function initDisplayFx(st) {
    st = st || {};
    var ctx = st.checkoutCtx;
    var compId = st.compId;
    var apiUrl = st.apiUrl;
    var t = st.t || function (k) { return k; };
    if (!ctx || !compId || !apiUrl) return Promise.resolve();

    st.urlPayDisplayFxActive = ctx.urlPayDisplayFxActive === true;
    st.urlPayPricingMode = String(ctx.urlPayPricingMode || 'CHECKOUT_CURRENCY');
    st.urlPayFxUiBlind = ctx.urlPayFxUiBlind === true;
    st.urlPayDisplayFxRefreshSeconds = parseInt(ctx.urlPayDisplayFxRefreshSeconds, 10) || 600;

    function payFxResolvedDisplayCurrencyLocal() {
      return payFxResolvedDisplayCurrency(ctx);
    }

    function updatePayFxCurrencyHint() {
      if (!st.urlPayDisplayFxActive) return;
      applyPayAmountCurrencyHint(ctx);
    }

    function payFxFormatSettleAmount(n, intSet) {
      if (!isFinite(n)) return String(n);
      if (intSet) return String(Math.round(n));
      var r = Math.round(n * 100) / 100;
      return (Math.abs(r - Math.round(r)) < 1e-6) ? String(Math.round(r)) : r.toFixed(2);
    }

    function payFxFormatSettleAmountByPolicy(n, setCur, roundSpec) {
      var eff = payFxEffectiveRoundSpec(setCur, roundSpec);
      var applied = payFxRoundSettleAmount(n, eff);
      if (!isFinite(applied)) {
        return payFxFormatSettleAmount(n, setCur === 'JPY' || setCur === 'KRW');
      }
      if (eff.decimalPlaces === 0) return String(Math.trunc(applied));
      return applied.toFixed(eff.decimalPlaces);
    }

    function updateFxSettlementEstimateText() {
      var el = g.document.getElementById('payFxThbEstimateText');
      if (!el) return;
      var q = st.urlPayFxQuote;
      var spuRaw = q && (q.settlementPerUnit != null ? q.settlementPerUnit : q.thbPerUnit);
      if (!q || spuRaw == null) {
        /* 견적 실패 메시지(dataset)가 있으면 — 로 덮지 않음 */
        if (!el.getAttribute('data-fx-err')) {
          el.textContent = '—';
        }
        return;
      }
      el.removeAttribute('data-fx-err');
      var amtEl = g.document.getElementById('amount');
      var amt = amtEl ? parseFloat(String(amtEl.value).replace(/,/g, '')) : NaN;
      if (!(amt > 0)) {
        el.textContent = '—';
        return;
      }
      var tpu = parseFloat(String(spuRaw));
      var mgn = parseFloat(String(q.marginRate != null ? q.marginRate : '0'));
      if (isNaN(tpu) || isNaN(mgn)) {
        el.textContent = '—';
        return;
      }
      var setCur = q.settlementCurrency != null && String(q.settlementCurrency).trim() !== ''
        ? String(q.settlementCurrency).trim().toUpperCase() : 'THB';
      var gross = amt * tpu * (1 + mgn);
      var roundSpec = q.chargeAmountRound || null;
      el.textContent = payFxFormatSettleAmountByPolicy(gross, setCur, roundSpec) + ' ' + setCur;
    }

    function fetchFxQuote() {
      var cur = payFxResolvedDisplayCurrencyLocal();
      var q = 'compId=' + encodeURIComponent(compId) + '&displayCurrency=' + encodeURIComponent(cur);
      var opPg = st.operationalPgCd
        || (ctx && ctx.urlPayDisplayFxQuotePgCd)
        || (ctx && ctx.urlPayOperationalPgCd)
        || '';
      if (opPg) {
        q += '&operationalPgCd=' + encodeURIComponent(String(opPg).trim());
      }
      return fetchJsonWithRetry(apiUrl('/api/pay/url/display-fx-quote', q), 4, 700).then(function (res) {
        if (res.success !== true || !res.data) throw new Error(res.message || t('configErr'));
        st.urlPayFxQuote = res.data;
        g.__urlPayFxQuote = res.data;
        if (res.data.urlPayOperationalPgCd) {
          st.operationalPgCd = String(res.data.urlPayOperationalPgCd).trim();
        }
        updateFxSettlementEstimateText();
        if (typeof g.__pgPayLimitRefresh === 'function') {
          try { g.__pgPayLimitRefresh(); } catch (eLim) { /* ignore */ }
        }
        if (typeof st.onFxQuoteUpdated === 'function') {
          try { st.onFxQuoteUpdated(res.data); } catch (eQ) { /* ignore */ }
        }
        if (st.urlPayFxReloadTimer) {
          try { g.clearTimeout(st.urlPayFxReloadTimer); } catch (eT) { /* ignore */ }
        }
        var sec = parseInt(st.urlPayDisplayFxRefreshSeconds, 10);
        if (isNaN(sec) || sec < 1) sec = 600;
        /* 1:1(일반 PG) 견적은 만료 리로드 불필요 */
        if (res.data.oneToOneDisplaySettlement === true || !res.data.fxQuoteToken) {
          return;
        }
        st.urlPayFxReloadTimer = g.setTimeout(function () {
          try { g.location.reload(); } catch (eR) { /* ignore */ }
        }, sec * 1000);
      }).catch(function (err) {
        st.urlPayFxQuote = null;
        var fel = g.document.getElementById('payFxThbEstimateText');
        if (fel) {
          fel.setAttribute('data-fx-err', '1');
          fel.textContent = (err && err.message) ? String(err.message) : t('configErr');
        }
      });
    }

    /** 카드 브랜드 라우팅 후 견적 재조회(혼용 가맹). */
    function refreshFxQuoteForOperationalPg(pgCd) {
      st.operationalPgCd = pgCd != null ? String(pgCd).trim() : '';
      if (!st.urlPayDisplayFxActive) return Promise.resolve(null);
      return fetchFxQuote();
    }

    if (!st.urlPayDisplayFxActive) {
      var rowC0 = g.document.getElementById('payFxDisplayCurrencyRow');
      var rowQ0 = g.document.getElementById('payFxQuoteRow');
      if (rowC0) rowC0.classList.add('d-none');
      if (rowQ0) rowQ0.classList.add('d-none');
      return Promise.resolve();
    }

    var blind = st.urlPayFxUiBlind === true;
    var multi = ctx.urlPayDisplayFxDisplayCurrencyMulti === true;
    var rowC = g.document.getElementById('payFxDisplayCurrencyRow');
    var rowQ = g.document.getElementById('payFxQuoteRow');
    if (rowC) {
      if (blind && !multi) rowC.classList.add('d-none');
      else rowC.classList.remove('d-none');
    }
    if (rowQ) {
      if (blind) rowQ.classList.add('d-none');
      else rowQ.classList.remove('d-none');
    }
    var sc = g.document.getElementById('payDisplayCurrencySelect');
    var stFx = g.document.getElementById('payFxDisplayCurrencyStatic');
    if (sc) {
      var allowed = ctx.urlPayDisplayFxDisplayCurrencies;
      var codes = Array.isArray(allowed) && allowed.length
        ? allowed.map(function (c) { return String(c || '').trim().toUpperCase(); }).filter(Boolean)
        : ['THB', 'JPY', 'USD', 'KRW', 'SGD', 'HKD', 'CNY'];
      if (codes.length) {
        sc.innerHTML = codes.map(function (u) {
          return '<option value="' + u + '">' + u + '</option>';
        }).join('');
      }
      var defFx = ctx.urlPayDisplayFxDefaultDisplayCurrency != null
        ? String(ctx.urlPayDisplayFxDefaultDisplayCurrency).trim().toUpperCase() : '';
      var pick = codes.indexOf(defFx) >= 0 ? defFx : '';
      if (!pick) pick = codes.indexOf('JPY') >= 0 ? 'JPY' : (codes[0] || 'JPY');
      sc.value = pick;
      if (multi) {
        sc.classList.remove('d-none');
        if (stFx) stFx.classList.add('d-none');
      } else {
        sc.classList.add('d-none');
        if (stFx) {
          stFx.textContent = pick;
          stFx.classList.remove('d-none');
        }
      }
    }
    g.__pgPayFxDisplaySelectSynced = true;
    updatePayFxCurrencyHint();
    if (sc && !sc._payFxBound) {
      sc._payFxBound = true;
      sc.addEventListener('change', function () {
        updatePayFxCurrencyHint();
        fetchFxQuote();
      });
    }
    var amtEl = g.document.getElementById('amount');
    if (amtEl && !amtEl._payFxAmtBound) {
      amtEl._payFxAmtBound = true;
      amtEl.addEventListener('input', function () { updateFxSettlementEstimateText(); });
    }
    st.refreshFxQuoteForOperationalPg = refreshFxQuoteForOperationalPg;
    st.fetchFxQuote = fetchFxQuote;
    st.updateFxSettlementEstimateText = updateFxSettlementEstimateText;
    return fetchFxQuote();
  }

  function wireLanguageButtons(getLang, setLang) {
    g.document.querySelectorAll('.pay-lang button[data-lang]').forEach(function (btn) {
      btn.addEventListener('click', function () {
        if (g.__urlPayLangMenuDisabled) return;
        var code = btn.getAttribute('data-lang');
        if (!code) return;
        setLang(code);
        try { g.__pgPayCheckoutLangCode = getLang(); } catch (eLc) { /* ignore */ }
        if (typeof g.__pgPayLimitRefresh === 'function') {
          try { g.__pgPayLimitRefresh(); } catch (eLim) { /* ignore */ }
        }
        g.document.querySelectorAll('.pay-lang button[data-lang]').forEach(function (b) {
          b.classList.toggle('active', b.getAttribute('data-lang') === getLang());
        });
      });
    });
    g.document.querySelectorAll('.pay-lang button[data-lang]').forEach(function (b) {
      b.classList.toggle('active', b.getAttribute('data-lang') === getLang());
    });
  }

  function urlPayYnIsYes(v, defaultYes) {
    if (v == null || String(v).trim() === '') return defaultYes !== false;
    return String(v).trim().toUpperCase() !== 'N';
  }

  /** jpay-pay.html·pay.html 등 — 가맹점명(Merchant) 행 */
  function resolveMerchantNameDisplayRow() {
    var disp = g.document.getElementById('merchantNameDisplay');
    if (disp) {
      var byId = disp.closest('.pay-row-static');
      if (byId) return byId;
    }
    return g.document.querySelector('#payOrderSummaryTop .pay-row-static');
  }

    /** checkout-context — 입력방식(GENERAL|TYPE_AA|…|TYPE_CN) 및 표시 옵션 */
  function normalizeUrlPayInputMode(raw) {
    if (g.PG_URL_PAY_INPUT_MODE && g.PG_URL_PAY_INPUT_MODE.normalize) {
      return g.PG_URL_PAY_INPUT_MODE.normalize(raw);
    }
    return String(raw || 'GENERAL').trim().toUpperCase();
  }

  function getUrlPayInputModePreset(raw) {
    if (g.PG_URL_PAY_INPUT_MODE && g.PG_URL_PAY_INPUT_MODE.getPreset) {
      return g.PG_URL_PAY_INPUT_MODE.getPreset(raw);
    }
    return null;
  }

  function isUrlPayInputModeControlled(raw) {
    return getUrlPayInputModePreset(raw) != null;
  }

  function resolveUrlPayEffectiveCheckoutCtx(ctx) {
    return ctx || {};
  }

  function applyUrlPayInputMode(ctx, opts) {
    opts = opts || {};
    if (!ctx) return;
    var mode = normalizeUrlPayInputMode(ctx.urlPayInputMode);
    /* 가맹 저장값(로고·경고·상품명·가맹점명·다국어) — 입력방식 프리set으로 덮지 않음 */
    applyUrlPayPresentationOptions(ctx, opts);

    var brandRow = g.document.getElementById('payCardBrandRow');
    var brandSelect = g.document.getElementById('payCardBrandSelect');
    var hideBrand = (g.PG_URL_PAY_INPUT_MODE && g.PG_URL_PAY_INPUT_MODE.hidesCardBrandSelect)
      ? g.PG_URL_PAY_INPUT_MODE.hidesCardBrandSelect(mode)
      : (mode === 'TYPE_AN' || mode === 'TYPE_AG' || mode === 'TYPE_AF' || mode === 'TYPE_AE'
        || mode === 'TYPE_AA');
    if (brandSelect && (hideBrand || mode === 'GENERAL')) {
      brandSelect.value = 'AUTO';
    }
    /* TYPE_A/AG: 드롭다운만 숨김 — PAN 입력 시 PG_CARD_PAY_POLICY 자동 인식·포맷은 유지 */
    if (brandRow) {
      brandRow.style.display = hideBrand ? 'none' : '';
    }

    /*
     * 성명 required:
     * - urlPayBuyerNameUseYn=N 이면 required 제거. 숨긴 칸에 required가 남으면
     *   HTML5 검증이 submit 이벤트를 막아서 「결제하기」가 무반응이 된다.
     * - RE·URL 확인창(인라인 카드란 없음)은 페이지 applyBuyerVisibility(d-none)를
     *   존중하고 style.display 강제 표시하지 않는다.
     */
    var useBuyerName = urlPayYnIsYes(ctx.urlPayBuyerNameUseYn, true);
    var hasInlineCard = !!g.document.getElementById('payCardInputFieldsWrap');
    var nameRow = g.document.getElementById('nameRow');
    if (hasInlineCard) {
      if (nameRow) {
        nameRow.style.display = useBuyerName ? '' : 'none';
        nameRow.classList.toggle('d-none', !useBuyerName);
      }
    }
    ['payFirstname', 'payLastname'].forEach(function (id) {
      var el = g.document.getElementById(id);
      if (!el) return;
      if (useBuyerName) el.setAttribute('required', 'required');
      else el.removeAttribute('required');
    });
    /* RE·비인라인: 성명/연락처 노출은 페이지 또는 applyBuyerContactVisibility */
    if (opts.applyBuyerContact) {
      applyBuyerContactVisibility(ctx);
    }
    applyPhoneDialCodeVisibility(ctx);
  }

  /**
   * 이메일·국가(ISO2)·전화·성명 공통 노출 (페이지별 applyBuyerVisibility 보조).
   * RE 확인창(KSNET·OMSPAY 등)도 ctx.urlPayBuyer*UseYn 을 따름.
   */
  /**
   * RE 확인창 상단(lead)·하단(hint) — 본사/가맹 redirectCheckout* 실효값.
   * 인라인 카드창은 호출하지 않음(RE HTML만).
   */
  function applyRedirectCheckoutCopy(ctx, opts) {
    opts = opts || {};
    var lang = typeof opts.getLang === 'function' ? opts.getLang() : (opts.lang || 'KOR');
    var tFn = typeof opts.t === 'function' ? opts.t : function (k) { return k; };
    var leadEl = g.document.getElementById('omsLead')
      || g.document.getElementById('ksnetLead');
    var hintEl = g.document.getElementById('buyerHint')
      || g.document.getElementById('ksnetHostedNote');
    function applyOne(el, showKey, i18nKey, fallbackKey) {
      if (!el) return;
      var show = true;
      if (ctx && ctx[showKey] === false) show = false;
      if (ctx && String(ctx[showKey.replace('Show', 'Mode')] || '').toUpperCase() === 'DISABLED') show = false;
      el.classList.toggle('d-none', !show);
      if (!show) return;
      el.classList.add('text-center');
      var i18n = ctx && ctx[i18nKey];
      var text = pickLangMap(i18n, lang);
      if (!text) text = tFn(fallbackKey) || '';
      if (text) el.textContent = text;
    }
    applyOne(leadEl, 'redirectCheckoutLeadShow', 'redirectCheckoutLeadI18n', 'lead');
    applyOne(hintEl, 'redirectCheckoutHintShow', 'redirectCheckoutHintI18n',
      hintEl && hintEl.id === 'ksnetHostedNote' ? 'hostedNote' : 'hint');
  }

  /** 주문번호 행 — 가맹 urlPayOrderNoShowYn (기본 N). 백단 orderNo 필드는 유지. */
  function applyOrderNoVisibility(ctx) {
    var useOrder = urlPayYnIsYes(ctx && ctx.urlPayOrderNoShowYn, false);
    var orderRow = g.document.getElementById('orderRow');
    if (orderRow) {
      orderRow.classList.toggle('d-none', !useOrder);
    }
  }

  function applyBuyerContactVisibility(ctx) {
    if (!ctx) return;
    applyOrderNoVisibility(ctx);
    var useName = urlPayYnIsYes(ctx.urlPayBuyerNameUseYn, true);
    var useEmail = urlPayYnIsYes(ctx.urlPayBuyerEmailUseYn, true);
    var useCountry = urlPayYnIsYes(ctx.urlPayBuyerCountryUseYn, true);
    var usePhone = urlPayYnIsYes(ctx.urlPayBuyerPhoneUseYn, true);
    var hasInlineCard = !!g.document.getElementById('payCardInputFieldsWrap');
    var nameRow = g.document.getElementById('nameRow');
    /* 인라인 카드는 위 applyUrlPayInputMode에서 처리. RE·비인라인은 여기서 성명 숨김 */
    if (!hasInlineCard && nameRow) {
      nameRow.classList.toggle('d-none', !useName);
      nameRow.style.display = useName ? '' : 'none';
    }
    ['payFirstname', 'payLastname'].forEach(function (id) {
      var el = g.document.getElementById(id);
      if (!el) return;
      if (useName) el.setAttribute('required', 'required');
      else el.removeAttribute('required');
    });
    var emailEl = g.document.getElementById('payEmailAddress');
    if (emailEl) {
      var emailWrap = emailEl.closest('.col-12, .pay-row, .mb-2, .form-group') || emailEl.parentElement;
      if (emailWrap && emailWrap !== g.document.body) {
        emailWrap.classList.toggle('d-none', !useEmail);
      }
      if (useEmail) emailEl.setAttribute('required', 'required');
      else emailEl.removeAttribute('required');
    }
    var ccEl = g.document.getElementById('payContactCountryCode');
    if (ccEl) {
      var ccWrap = ccEl.closest('.col-12, .pay-row, .mb-2, .form-group') || ccEl.parentElement;
      if (ccWrap && ccWrap !== g.document.body) {
        ccWrap.classList.toggle('d-none', !useCountry);
      }
      if (useCountry) ccEl.setAttribute('required', 'required');
      else ccEl.removeAttribute('required');
    }
    var telEl = g.document.getElementById('payTelephone');
    if (telEl) {
      var telWrap = telEl.closest('.col-12, .pay-row, .mb-2, .form-group') || telEl.parentElement;
      if (telWrap && telWrap !== g.document.body) {
        telWrap.classList.toggle('d-none', !usePhone);
      }
      if (usePhone) {
        /* KSNET 등 optional phone은 페이지가 required를 안 줄 수 있음 — 기존 required만 유지 */
      } else {
        telEl.removeAttribute('required');
      }
    }
  }

  var PHONE_DIAL_OPTS = [
    { v: '+82', t: '+82 KR' }, { v: '+81', t: '+81 JP' }, { v: '+66', t: '+66 TH' },
    { v: '+1', t: '+1 US/CA' }, { v: '+86', t: '+86 CN' }, { v: '+852', t: '+852 HK' },
    { v: '+65', t: '+65 SG' }, { v: '+44', t: '+44 GB' }, { v: '+61', t: '+61 AU' },
    { v: '+49', t: '+49 DE' }, { v: '+33', t: '+33 FR' }, { v: '+84', t: '+84 VN' }
  ];

  /** 전화 국가번호(+82 등) 드롭다운 — phoneDialCodeYn / jpayPhoneDialCodeYn */
  function applyPhoneDialCodeVisibility(ctx) {
    if (!ctx) return;
    var usePhone = urlPayYnIsYes(ctx.urlPayBuyerPhoneUseYn, true);
    var dialYn = ctx.phoneDialCodeYn != null ? ctx.phoneDialCodeYn : ctx.jpayPhoneDialCodeYn;
    var useDial = usePhone && urlPayYnIsYes(dialYn, false);
    var tel = g.document.getElementById('payTelephone');
    if (!tel) return;
    var wrap = g.document.getElementById('payPhoneDialWrap');
    var sel = g.document.getElementById('payPhoneDialCode');
    if (!wrap || !sel) {
      var parent = tel.parentElement;
      if (!parent) return;
      if (!wrap) {
        wrap = g.document.createElement('div');
        wrap.id = 'payPhoneDialWrap';
        wrap.className = 'd-flex align-items-center gap-2 w-100';
        parent.insertBefore(wrap, tel);
        wrap.appendChild(tel);
        tel.classList.add('flex-grow-1');
      }
      if (!sel) {
        sel = g.document.createElement('select');
        sel.id = 'payPhoneDialCode';
        sel.className = 'form-select form-select-sm pay-input-round';
        sel.style.maxWidth = '7.5rem';
        sel.setAttribute('aria-label', 'Phone country code');
        PHONE_DIAL_OPTS.forEach(function (o) {
          var opt = g.document.createElement('option');
          opt.value = o.v;
          opt.textContent = o.t;
          sel.appendChild(opt);
        });
        wrap.insertBefore(sel, tel);
      }
    }
    wrap.classList.toggle('d-none', !usePhone);
    sel.classList.toggle('d-none', !useDial);
    sel.style.display = useDial ? '' : 'none';
    if (!useDial) {
      sel.value = PHONE_DIAL_OPTS[0].v;
      return;
    }
    if (!sel.value) {
      var defIso = String(ctx.defaultCountryIso2 || ctx.visitorCountryIso2 || '').toUpperCase();
      var map = { KR: '+82', JP: '+81', TH: '+66', US: '+1', CA: '+1', CN: '+86', HK: '+852', SG: '+65', GB: '+44', AU: '+61', DE: '+49', FR: '+33', VN: '+84' };
      sel.value = map[defIso] || '+82';
    }
  }

  function readPhoneWithDial() {
    var tel = g.document.getElementById('payTelephone');
    var local = tel ? String(tel.value || '').trim() : '';
    var sel = g.document.getElementById('payPhoneDialCode');
    var dialVisible = sel && sel.style.display !== 'none' && !sel.classList.contains('d-none');
    if (!dialVisible || !sel) return local;
    var dial = String(sel.value || '').trim();
    if (!dial || !local) return local;
    if (local.charAt(0) === '+') return local;
    return dial + local.replace(/^0+/, '');
  }

  /** checkout-context — 상품명·가맹점명·다국어 메뉴 표시 옵션(결제 전문과 별개, 화면 노출만). 상품명 입력란은 Y(활성)만. N·MERCHANT 는 숨김 */
  function applyUrlPayPresentationOptions(ctx, opts) {
    opts = opts || {};
    if (!ctx) return;
    var showCo = urlPayYnIsYes(ctx.urlPayCompanyNameShowYn, true);
    var showItem = urlPayYnIsYes(ctx.urlPayProductNameUseYn, true);
    var showLang = urlPayYnIsYes(ctx.urlPayLangMenuUseYn, true);
    var merchRow = resolveMerchantNameDisplayRow();
    if (merchRow) merchRow.style.display = showCo ? '' : 'none';
    var itemEl = g.document.getElementById('item');
    if (itemEl) {
      var itemWrap = itemEl.closest('.pay-row');
      if (itemWrap) {
        itemWrap.style.display = showItem ? '' : 'none';
        if (showItem) itemEl.setAttribute('required', 'required');
        else {
          itemEl.removeAttribute('required');
          if (!itemEl.readOnly) itemEl.value = '';
        }
      }
    }
    g.document.querySelectorAll('.pay-lang').forEach(function (el) {
      el.style.display = showLang ? '' : 'none';
    });
    g.__urlPayLangMenuDisabled = !showLang;
    if (!showLang && typeof opts.detectBrowserLang === 'function' && typeof opts.setLang === 'function') {
      var bl = opts.detectBrowserLang();
      var cur = typeof opts.getLang === 'function' ? opts.getLang() : '';
      if (bl && bl !== cur) opts.setLang(bl);
    }
    var langForCard = (typeof opts.getLang === 'function' ? opts.getLang() : null) || opts.lang || 'KOR';
    applyUrlPayCardInputMode(ctx, langForCard);
    bindPayLimitUi(ctx, opts);
    applyDynamicCheckoutForm(ctx, opts);
  }

  /** HQ 다이나믹 결제방식 — 모바일·태블릿 카드 폼만 (pay-dynamic-form.js) */
  function applyDynamicCheckoutForm(ctx, opts) {
    opts = opts || {};
    if (!g.PG_PAY_DYNAMIC || typeof g.PG_PAY_DYNAMIC.apply !== 'function') return;
    try {
      g.PG_PAY_DYNAMIC.apply({
        ctx: ctx || {},
        form: opts.form || null
      });
    } catch (eDyn) { /* ignore */ }
  }

  function payLimitMsg(code, lim, lang) {
    var lk = normalizeCheckoutLang(lang);
    var messages = {
      RANGE: {
        KOR: '1회 한도: ' + lim,
        ENG: 'Per-transaction limit: ' + lim,
        JPN: '1回の限度: ' + lim,
        CHN: '单笔限额: ' + lim,
        THA: 'วงเงินต่อครั้ง: ' + lim
      },
      BELOW: {
        KOR: '1회 최소 한도(' + lim + ')보다 작습니다.',
        ENG: 'Below the per-transaction minimum (' + lim + ').',
        JPN: '1回の下限(' + lim + ')を下回っています。',
        CHN: '低于单笔最低限额(' + lim + ')。',
        THA: 'ต่ำกว่าวงเงินขั้นต่ำต่อครั้ง (' + lim + ')'
      },
      ABOVE: {
        KOR: '1회 최대 한도(' + lim + ')를 초과했습니다.',
        ENG: 'Exceeds the per-transaction maximum (' + lim + ').',
        JPN: '1回の上限(' + lim + ')を超えています。',
        CHN: '超过单笔最高限额(' + lim + ')。',
        THA: 'เกินวงเงินสูงสุดต่อครั้ง (' + lim + ')'
      }
    };
    var pack = messages[code] || messages.RANGE;
    return pack[lk] || pack.KOR || pack.ENG;
  }

  function formatPayLimitPlain(v, ccy) {
    if (v == null || v === '' || !isFinite(Number(v))) return '';
    var n = Number(v);
    var s = (Math.abs(n - Math.round(n)) < 1e-9) ? String(Math.round(n)) : String(n);
    return ccy ? (s + ' ' + ccy) : s;
  }

  /** 결제창 1회 최소·최대 — WARN_ONLY / ALWAYS / DISABLED. checkout-context 의 payLimit* 사용. */
  function bindPayLimitUi(ctx, opts) {
    opts = opts || {};
    ctx = ctx || {};
    if (typeof opts.getLang === 'function') {
      g.__pgPayLimitGetLang = opts.getLang;
    }
    var amtEl = g.document.getElementById('amount');
    if (!amtEl) return;
    var wrap = amtEl.closest('.pay-row') || amtEl.parentElement;
    if (!wrap) return;
    var hintId = 'payLimitHint';
    var hint = g.document.getElementById(hintId);
    if (!hint) {
      hint = g.document.createElement('div');
      hint.id = hintId;
      hint.className = 'small mt-1 mb-0';
      hint.style.display = 'none';
      wrap.appendChild(hint);
    }
    var ccy = String(ctx.payLimitCurrency || '').trim().toUpperCase();
    var minN = parseFloat(String(ctx.payLimitTxMin != null ? ctx.payLimitTxMin : '').replace(/,/g, ''));
    var maxN = parseFloat(String(ctx.payLimitTxMax != null ? ctx.payLimitTxMax : '').replace(/,/g, ''));
    var hasMin = isFinite(minN) && minN > 0;
    var hasMax = isFinite(maxN) && maxN > 0;
    var mode = String(ctx.payLimitUiMode || '').toUpperCase();
    var disabled = ctx.payLimitUiDisabled === true || mode === 'DISABLED';
    var always = !disabled && (ctx.payLimitUiAlways === true || mode === 'ALWAYS');
    if (disabled || (!hasMin && !hasMax)) {
      hint.style.display = 'none';
      hint.textContent = '';
      amtEl.classList.remove('is-invalid');
      g.__pgPayLimitRefresh = function () { /* disabled or no limits */ };
      return;
    }
    function currentLang() {
      try {
        if (typeof g.__pgPayLimitGetLang === 'function') {
          var a = g.__pgPayLimitGetLang();
          if (a) return a;
        }
      } catch (eA) { /* ignore */ }
      try {
        if (typeof opts.getLang === 'function') {
          var b = opts.getLang();
          if (b) return b;
        }
      } catch (eB) { /* ignore */ }
      if (g.__pgPayCheckoutLangCode) return g.__pgPayCheckoutLangCode;
      return opts.lang || 'KOR';
    }
    function resolveCompareAmount() {
      var raw = parseFloat(String(amtEl.value || '').replace(/,/g, ''));
      if (!(raw > 0)) return NaN;
      var checkoutCur = String(ctx.checkoutCurrencyCode || ctx.defaultCurrency || '').trim().toUpperCase();
      if (ctx.urlPayDisplayFxActive === true && g.__urlPayFxQuote) {
        var q = g.__urlPayFxQuote;
        var spu = parseFloat(String(q.settlementPerUnit != null ? q.settlementPerUnit : q.thbPerUnit));
        var mgn = parseFloat(String(q.marginRate != null ? q.marginRate : '0'));
        if (isFinite(spu) && isFinite(mgn)) {
          var gross = raw * spu * (1 + mgn);
          var setCur = q.settlementCurrency != null && String(q.settlementCurrency).trim() !== ''
            ? String(q.settlementCurrency).trim().toUpperCase() : 'THB';
          var rounded = payFxRoundSettleAmount(gross, payFxEffectiveRoundSpec(setCur, q.chargeAmountRound || null));
          return isFinite(rounded) ? rounded : gross;
        }
      }
      if (!ccy || !checkoutCur || ccy === checkoutCur) return raw;
      return raw;
    }
    function refresh() {
      var lang = currentLang();
      var rangeParts = [];
      if (hasMin) rangeParts.push(formatPayLimitPlain(minN, ccy) + '~');
      if (hasMax) rangeParts.push(formatPayLimitPlain(maxN, ccy));
      else if (hasMin) rangeParts = [formatPayLimitPlain(minN, ccy) + '+'];
      var rangeText = payLimitMsg('RANGE', rangeParts.join(' ').replace('~ ', '~'), lang);
      var amt = resolveCompareAmount();
      var warn = '';
      if (isFinite(amt)) {
        if (hasMin && amt < minN) warn = payLimitMsg('BELOW', formatPayLimitPlain(minN, ccy), lang);
        else if (hasMax && amt > maxN) warn = payLimitMsg('ABOVE', formatPayLimitPlain(maxN, ccy), lang);
      }
      if (warn) {
        hint.textContent = warn;
        hint.style.display = '';
        hint.className = 'small mt-1 mb-0 text-danger';
        amtEl.classList.add('is-invalid');
      } else if (always) {
        hint.textContent = rangeText;
        hint.style.display = '';
        hint.className = 'small mt-1 mb-0 text-muted';
        amtEl.classList.remove('is-invalid');
      } else {
        hint.style.display = 'none';
        hint.textContent = '';
        amtEl.classList.remove('is-invalid');
      }
    }
    if (!amtEl._pgPayLimitBound) {
      amtEl._pgPayLimitBound = true;
      amtEl.addEventListener('input', function () {
        if (typeof g.__pgPayLimitRefresh === 'function') g.__pgPayLimitRefresh();
      });
      amtEl.addEventListener('change', function () {
        if (typeof g.__pgPayLimitRefresh === 'function') g.__pgPayLimitRefresh();
      });
    }
    g.__pgPayLimitCtx = ctx;
    g.__pgPayLimitRefresh = refresh;
    refresh();
  }

  function resolveUrlPayItemValue(ctx) {
    var itemEl = g.document.getElementById('item');
    var v = itemEl ? String(itemEl.value || '').trim() : '';
    if (v) return v;
    if (ctx && !urlPayYnIsYes(ctx.urlPayProductNameUseYn, true)) return 'Online Payment';
    return v;
  }

  /** DISPLAY_FX: 멀티 표시통화 셀렉트 또는 본사 고정 표시통화. */
  function payFxResolvedDisplayCurrency(checkoutCtx) {
    if (!checkoutCtx) return 'JPY';
    if (checkoutCtx.urlPayDisplayFxDisplayCurrencyMulti === true) {
      if (!g.__pgPayFxDisplaySelectSynced) {
        return checkoutCtx.urlPayDisplayFxDefaultDisplayCurrency != null
          ? String(checkoutCtx.urlPayDisplayFxDefaultDisplayCurrency).trim().toUpperCase() : 'JPY';
      }
      var sc = g.document.getElementById('payDisplayCurrencySelect');
      if (sc && !sc.classList.contains('d-none')) {
        return String(sc.value || checkoutCtx.urlPayDisplayFxDefaultDisplayCurrency || 'JPY').trim().toUpperCase();
      }
    }
    return checkoutCtx.urlPayDisplayFxDefaultDisplayCurrency != null
      ? String(checkoutCtx.urlPayDisplayFxDefaultDisplayCurrency).trim().toUpperCase() : 'JPY';
  }

  /**
   * 금액 입력란 옆 통화 힌트 (#payAmountCurrencyHint).
   * DP 활성 → 본사 표시통화 설정값(urlPayDisplayFxDefaultDisplayCurrency / 멀티 선택값) 그대로.
   * STANDARD → 체크아웃·정산 통화.
   * @returns {string} 적용된 통화 코드(없으면 '')
   */
  function applyPayAmountCurrencyHint(checkoutCtx, opts) {
    opts = opts || {};
    var hint = g.document.getElementById(opts.hintId || 'payAmountCurrencyHint');
    if (!hint) return '';
    var ctx = checkoutCtx || {};
    var text = '';
    if (ctx.urlPayDisplayFxActive === true) {
      text = payFxResolvedDisplayCurrency(ctx);
    } else {
      text = String(ctx.checkoutCurrencyCode || ctx.currency || ctx.defaultCurrency || opts.fallback || '')
        .trim().toUpperCase();
    }
    if (text) hint.textContent = '(' + text + ')';
    return text;
  }

  /**
   * 결제창 상단 로고 — DEFAULT(총판 이미지·없으면 숨김), HTML(ICOPAY 문구), ACTIVE(가맹 이미지), DISABLED(로고만 숨김).
   * @param {object} ctx checkout-context
   * @param {{ brandEl?: Element, brandBlockId?: string, logoWrapSelector?: string, imgId?: string, textWrapId?: string, t?: function }} [opts]
   */
  function resolveCheckoutHtmlTitle(ctx, brandTitle) {
    var custom = ctx && ctx.checkoutHeaderHtmlTitle ? String(ctx.checkoutHeaderHtmlTitle).trim() : '';
    return custom || brandTitle || 'ICOPAY';
  }

  function hideCheckoutHeaderLogoParts(brand, opts) {
    if (!brand) return;
    var img = opts.imgId ? g.document.getElementById(opts.imgId) : null;
    var textWrap = opts.textWrapId ? g.document.getElementById(opts.textWrapId) : null;
    var logoWrap = opts.logoWrapSelector ? brand.querySelector(opts.logoWrapSelector) : null;
    if (img) {
      img.removeAttribute('src');
      img.classList.add('d-none');
    }
    if (textWrap) {
      textWrap.classList.add('d-none');
      var textEl = textWrap.querySelector('.pay-brand-logo');
      if (textEl) textEl.textContent = '';
    }
    if (logoWrap && logoWrap !== textWrap) {
      logoWrap.innerHTML = '';
      logoWrap.classList.add('d-none');
    }
    var plainLogo = brand.querySelector('.pay-brand-logo');
    if (plainLogo && !logoWrap && !textWrap) {
      plainLogo.classList.add('d-none');
      plainLogo.textContent = '';
    } else if (plainLogo && textWrap && plainLogo.parentElement === brand) {
      plainLogo.classList.add('d-none');
      plainLogo.textContent = '';
    }
  }

  function applyCheckoutHeaderLogo(ctx, opts) {
    opts = opts || {};
    ctx = ctx || {};
    var mode = String(ctx.checkoutHeaderLogoMode || 'DEFAULT').trim().toUpperCase();
    var brand = opts.brandEl
      || (opts.brandBlockId ? g.document.getElementById(opts.brandBlockId) : null)
      || g.document.querySelector('.pay-brand');
    if (!brand) return;

    brand.style.display = '';

    if (mode === 'DISABLED') {
      hideCheckoutHeaderLogoParts(brand, opts);
      return;
    }

    var logoUrl = ctx.checkoutHeaderLogoUrl ? String(ctx.checkoutHeaderLogoUrl).trim() : '';
    var showImage = false;
    var showText = false;

    if (mode === 'HTML') {
      showText = true;
    } else if (mode === 'ACTIVE') {
      if (!logoUrl) {
        hideCheckoutHeaderLogoParts(brand, opts);
        return;
      }
      showImage = true;
    } else if (mode === 'DEFAULT') {
      if (!logoUrl) {
        hideCheckoutHeaderLogoParts(brand, opts);
        return;
      }
      showImage = true;
    } else {
      if (!logoUrl) {
        hideCheckoutHeaderLogoParts(brand, opts);
        return;
      }
      showImage = true;
    }

    var img = opts.imgId ? g.document.getElementById(opts.imgId) : null;
    var textWrap = opts.textWrapId ? g.document.getElementById(opts.textWrapId) : null;
    var logoWrap = opts.logoWrapSelector ? brand.querySelector(opts.logoWrapSelector) : null;
    var brandTitle = opts.t ? (opts.t('brandTitle') || 'ICOPAY') : 'ICOPAY';
    var displayTitle = resolveCheckoutHtmlTitle(ctx, brandTitle);

    if (img && textWrap) {
      if (showImage) {
        img.src = absPayAssetUrl(logoUrl);
        img.alt = ctx.merchantName || 'ICOPAY';
        img.classList.remove('d-none');
        textWrap.classList.add('d-none');
      } else if (showText) {
        img.removeAttribute('src');
        img.classList.add('d-none');
        textWrap.classList.remove('d-none');
        var textEl = textWrap.querySelector('.pay-brand-logo');
        if (textEl) textEl.textContent = displayTitle;
      }
      return;
    }

    if (logoWrap) {
      logoWrap.classList.remove('d-none');
      if (showImage) {
        logoWrap.innerHTML = '';
        var imgEl = g.document.createElement('img');
        imgEl.src = absPayAssetUrl(logoUrl);
        imgEl.alt = ctx.merchantName || 'ICOPAY';
        imgEl.className = 'pay-brand-logo-img';
        logoWrap.appendChild(imgEl);
      } else if (showText) {
        logoWrap.innerHTML = '';
        logoWrap.className = 'pay-brand-logo';
        logoWrap.textContent = displayTitle;
      }
    }
  }

  /** XSS-safe escape then auto-link http(s)/www URLs for checkout notice text. */
  function escapeHtmlText(s) {
    return String(s == null ? '' : s)
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&#39;');
  }

  function linkifySafeHtml(text) {
    var esc = escapeHtmlText(text);
    return esc.replace(/(https?:\/\/[^\s<&]+|www\.[^\s<&]+)/gi, function (raw) {
      var trail = '';
      var core = raw;
      while (/[.,);:!?>]$/.test(core)) {
        trail = core.slice(-1) + trail;
        core = core.slice(0, -1);
      }
      if (!core) return raw;
      var href = /^https?:\/\//i.test(core) ? core : ('https://' + core);
      return '<a href="' + href + '" target="_blank" rel="noopener noreferrer">' + core + '</a>' + trail;
    });
  }

  function setLinkedText(el, text) {
    if (!el) return;
    var t = text != null ? String(text) : '';
    if (!t) {
      el.textContent = '';
      return;
    }
    el.innerHTML = linkifySafeHtml(t);
  }

  /**
   * 결제창 로고 아래 경고/안내 문구 — 로고설정과 무관하게 단독 표시 가능.
   * URL 포함 시 자동 하이퍼링크(저장 문구 그대로, 재번역 없음).
   * @param {object} ctx checkout-context
   * @param {{ t?: function }} [opts]
   */
  function applyCheckoutHeaderSubtitle(ctx, opts) {
    opts = opts || {};
    ctx = ctx || {};
    var langEarly = opts.lang;
    if (langEarly == null && typeof opts.getLang === 'function') langEarly = opts.getLang();
    applyDynamicCheckoutForm(ctx, opts);
    var sub = g.document.querySelector('#jpayBrandBlock .pay-brand-sub, #payBrandTextWrap .pay-brand-sub, .pay-brand-sub');
    if (!sub) {
      applyUrlPayCardInputMode(ctx, langEarly || 'KOR');
      return;
    }
    var brand = g.document.getElementById('jpayBrandBlock') || g.document.querySelector('.pay-brand');
    var resolved;
    if (g.PG_CHECKOUT_HEADER_SUBTITLE && PG_CHECKOUT_HEADER_SUBTITLE.resolveCheckoutText) {
      resolved = PG_CHECKOUT_HEADER_SUBTITLE.resolveCheckoutText(ctx, opts.t, ['brandSub3ds', 'brandSub'], langEarly);
    } else {
      var mode = String(ctx.checkoutHeaderSubtitleMode || 'DEFAULT').trim().toUpperCase();
      if (mode === 'DISABLED') resolved = { show: false, text: '' };
      else if (mode === 'ACTIVE') {
        var i18n = ctx.checkoutHeaderSubtitleTextI18n;
        var custom = '';
        if (i18n && typeof i18n === 'object') {
          var lk = normalizeCheckoutLang(langEarly);
          custom = String(i18n[lk] || i18n.KOR || i18n.ENG || '').trim();
        }
        if (!custom) custom = ctx.checkoutHeaderSubtitleText ? String(ctx.checkoutHeaderSubtitleText).trim() : '';
        resolved = custom ? { show: true, text: custom } : { show: false, text: '' };
      } else {
        var def = opts.t ? (opts.t('brandSub3ds') || opts.t('brandSub') || '') : '';
        resolved = def ? { show: true, text: def } : { show: false, text: '' };
      }
    }
    if (!resolved.show) {
      sub.style.display = 'none';
      sub.textContent = '';
      if (brand && isCheckoutHeaderBrandEmpty(ctx, brand)) {
        brand.style.display = 'none';
      }
      applyUrlPayCardInputMode(ctx, langEarly || 'KOR');
      return;
    }
    if (brand) brand.style.display = '';
    sub.style.display = '';
    setLinkedText(sub, resolved.text);
    applyUrlPayCardInputMode(ctx, langEarly || 'KOR');
  }

  function normalizeCheckoutLang(lang) {
    if (!lang) return 'KOR';
    var u = String(lang).trim().toUpperCase();
    if (u.indexOf('KO') === 0) return 'KOR';
    if (u.indexOf('EN') === 0) return 'ENG';
    if (u.indexOf('JP') === 0 || u.indexOf('JA') === 0) return 'JPN';
    if (u.indexOf('CH') === 0 || u.indexOf('ZH') === 0) return 'CHN';
    if (u.indexOf('TH') === 0) return 'THA';
    return 'KOR';
  }

  function resolveCardInputDisabledText(ctx, lang) {
    ctx = ctx || {};
    var i18n = ctx.checkoutCardInputDisabledTextI18n;
    var langKey = normalizeCheckoutLang(lang);
    if (i18n && typeof i18n === 'object') {
      var hit = i18n[langKey] || i18n.KOR || i18n.ENG;
      if (hit != null && String(hit).trim()) return String(hit).trim();
    }
    var plain = ctx.checkoutCardInputDisabledText;
    return plain != null ? String(plain).trim() : '';
  }

  function resolveCardInputHideWrap(el) {
    if (!el) return null;
    if (el.id === 'nameRow' || el.id === 'payCardInputFieldsWrap' || el.id === 'payFxDisplayCurrencyRow' || el.id === 'payFxQuoteRow') {
      return el;
    }
    return el.closest('#nameRow') || el.closest('.pay-row') || el.closest('.row') || el;
  }

  function setCheckoutInputsDisabled(root, disabled) {
    if (!root) return;
    var list = root.matches && root.matches('input, select, textarea')
      ? [root]
      : Array.prototype.slice.call(root.querySelectorAll('input, select, textarea'));
    list.forEach(function (el) {
      if (disabled) {
        if (!el.hasAttribute('data-pg-card-req-was')) {
          el.setAttribute('data-pg-card-req-was', el.required ? '1' : '0');
        }
        el.required = false;
        el.disabled = true;
      } else {
        el.disabled = false;
        if (el.getAttribute('data-pg-card-req-was') === '1') el.required = true;
      }
    });
  }

  /**
   * 카드입력 ACTIVE=기존 입력 / DISABLED=인라인 카드란이 있을 때만
   * 금액·카드번호·유효·CVV·성·이름·결제버튼 숨김 + 저장된 다국어 안내.
   * OMSPAY 등 RE 확인창(payCardInputFieldsWrap 없음)은 카드입력 비활성이어도
   * 금액·DP 표시통화·성명(urlPayBuyerNameUseYn)·결제하기를 유지한다.
   * 표시 시 재번역하지 않음(checkoutCardInputDisabledTextI18n 사용).
   */
  function applyUrlPayCardInputMode(ctx, lang) {
    ctx = ctx || {};
    var mode = String(ctx.checkoutCardInputMode || 'ACTIVE').trim().toUpperCase();
    var disabled = mode === 'DISABLED';
    var wrap = g.document.getElementById('payCardInputFieldsWrap');
    var hasInlineCard = !!wrap;
    var msg = g.document.getElementById('payCardInputDisabledMsg');
    var submit = g.document.getElementById('submitBtn');
    /* 인라인 카드 UI가 없으면(RE·URL 확인→HPP) 카드입력 옵션으로 금액/성명/제출을 가리지 않음 */
    var hideCheckoutFields = disabled && hasInlineCard;
    var seen = [];
    function hideGroup(el) {
      var box = resolveCardInputHideWrap(el);
      if (!box || seen.indexOf(box) >= 0) return;
      seen.push(box);
      box.classList.toggle('d-none', hideCheckoutFields);
      if (hideCheckoutFields) box.setAttribute('data-pg-card-input-hidden', '1');
      else box.removeAttribute('data-pg-card-input-hidden');
      setCheckoutInputsDisabled(box, hideCheckoutFields);
    }
    if (hasInlineCard) {
      hideGroup(wrap);
      hideGroup(g.document.getElementById('amount'));
      hideGroup(g.document.getElementById('payFxDisplayCurrencyRow'));
      hideGroup(g.document.getElementById('payFxQuoteRow'));
      hideGroup(g.document.getElementById('nameRow'));
      hideGroup(g.document.getElementById('payFirstname'));
      hideGroup(g.document.getElementById('payLastname'));
      ['payCardSectionLabel', 'payCardNoteText', 'payCardCcdHintText'].forEach(function (id) {
        var el = g.document.getElementById(id);
        if (!el) return;
        var box = el.closest('.pay-label') || el;
        box.classList.toggle('d-none', hideCheckoutFields);
      });
      if (submit) {
        submit.classList.toggle('d-none', hideCheckoutFields);
        submit.disabled = hideCheckoutFields;
      }
    }
    if (msg) {
      if (disabled) {
        var text = resolveCardInputDisabledText(ctx, lang);
        setLinkedText(msg, text);
        msg.classList.toggle('d-none', !text);
        msg.style.display = text ? '' : 'none';
      } else {
        msg.classList.add('d-none');
        msg.textContent = '';
        msg.style.display = 'none';
      }
    }
    g.__urlPayCardInputDisabled = hideCheckoutFields;
  }

  function isCheckoutHeaderBrandEmpty(ctx, brand) {
    if (!brand) return true;
    var logoMode = String(ctx.checkoutHeaderLogoMode || 'DEFAULT').trim().toUpperCase();
    if (logoMode === 'DISABLED') {
      var subMode = String(ctx.checkoutHeaderSubtitleMode || 'DEFAULT').trim().toUpperCase();
      return subMode === 'DISABLED';
    }
    var visibleLogo = brand.querySelector('.pay-brand-logo:not(.d-none), .pay-brand-logo-img:not(.d-none), img.pay-brand-logo-img:not(.d-none)');
    if (visibleLogo) return false;
    var img = brand.querySelector('img.pay-brand-logo-img');
    if (img && !img.classList.contains('d-none') && img.getAttribute('src')) return false;
    return logoMode === 'DISABLED';
  }

  function bindHardLockEvents(el, attrFlag) {
    if (!el || el._pgHardLockBound) return;
    el._pgHardLockBound = true;
    var block = function (ev) {
      if (el.getAttribute(attrFlag) !== '1') return;
      if (ev && typeof ev.preventDefault === 'function') ev.preventDefault();
      if (ev && typeof ev.stopPropagation === 'function') ev.stopPropagation();
      return false;
    };
    ['keydown', 'keypress', 'keyup', 'beforeinput', 'input', 'paste', 'cut', 'drop', 'wheel', 'compositionstart'].forEach(function (evt) {
      el.addEventListener(evt, block, true);
    });
  }

  /**
   * merchant_api 세션 금액·주문번호·상품명 잠금.
   * type=number + readonly 만으로는 스피너/일부 브라우저에서 값이 바뀔 수 있어
   * text + readonly + 입력 차단 + 시각적 locked 클래스로 고정합니다.
   */
  function lockSessionField(idOrEl, value, opts) {
    opts = opts || {};
    var el = typeof idOrEl === 'string' ? g.document.getElementById(idOrEl) : idOrEl;
    if (!el) return false;
    var raw = value != null ? String(value).trim() : '';
    if (!raw && opts.requireValue !== false) return false;
    if (raw) el.value = raw;
    if (el.id === 'amount' || opts.asAmount === true) {
      try {
        if (String(el.type || '').toLowerCase() === 'number') {
          el.setAttribute('data-pg-lock-was-type', 'number');
          el.type = 'text';
        }
      } catch (eType) { /* ignore */ }
      el.setAttribute('inputmode', 'decimal');
      el.classList.add('pay-amount-locked');
      el.setAttribute('data-pg-amount-locked', '1');
      bindHardLockEvents(el, 'data-pg-amount-locked');
    }
    if (el.id === 'orderNo' || opts.asOrderNo === true) {
      el.classList.add('pay-order-locked');
      el.setAttribute('data-pg-order-locked', '1');
      bindHardLockEvents(el, 'data-pg-order-locked');
    }
    el.readOnly = true;
    el.setAttribute('readonly', 'readonly');
    el.setAttribute('aria-readonly', 'true');
    el.tabIndex = -1;
    return true;
  }

  /**
   * RE·URL 결제 Order no. 고정 — PC/모바일 공통. 값 있으면 채우고 항상 수정 불가.
   */
  function lockOrderNoField(idOrEl, value) {
    var el = typeof idOrEl === 'string' ? g.document.getElementById(idOrEl) : idOrEl;
    if (!el) return false;
    var raw = value != null ? String(value).trim() : String(el.value || '').trim();
    return lockSessionField(el, raw, { asOrderNo: true, requireValue: false });
  }

  /** 본사「API 결제 금액 고정」— 기본 Y(고정). sources에서 첫 유효값 사용. */
  function isApiPaymentAmountLockEnabled(sources) {
    var list = Array.isArray(sources) ? sources : [sources];
    for (var i = 0; i < list.length; i++) {
      var s = list[i];
      if (!s || typeof s !== 'object') continue;
      if (s.apiPaymentAmountLockYn == null || String(s.apiPaymentAmountLockYn).trim() === '') continue;
      return String(s.apiPaymentAmountLockYn).trim().toUpperCase() !== 'N';
    }
    return true;
  }

  function unlockSessionAmountField(idOrEl) {
    var el = typeof idOrEl === 'string' ? g.document.getElementById(idOrEl) : idOrEl;
    if (!el) return false;
    el.classList.remove('pay-amount-locked');
    el.removeAttribute('data-pg-amount-locked');
    el.readOnly = false;
    el.removeAttribute('readonly');
    el.removeAttribute('aria-readonly');
    if (el.tabIndex < 0) el.tabIndex = 0;
    try {
      if (el.getAttribute('data-pg-lock-was-type') === 'number') {
        el.type = 'number';
        el.removeAttribute('data-pg-lock-was-type');
      }
    } catch (eUnlock) { /* ignore */ }
    return true;
  }

  /**
   * merchant_api 금액 필드: 본사 정책에 따라 잠금 또는 수정 가능.
   * value가 있으면 채우고, 잠금(Y/기본)이면 lock, 미사용(N)이면 unlock.
   */
  function applyApiPaymentAmountField(idOrEl, value, sources) {
    var el = typeof idOrEl === 'string' ? g.document.getElementById(idOrEl) : idOrEl;
    if (!el) return false;
    var raw = value != null ? String(value).trim() : '';
    if (raw) el.value = raw;
    if (isApiPaymentAmountLockEnabled(sources)) {
      return lockSessionField(el, raw || el.value, { asAmount: true, requireValue: false });
    }
    return unlockSessionAmountField(el);
  }

  g.PG_URL_PAY_SHELL = {
    applyUrlPayBrowserTabTitle: applyUrlPayBrowserTabTitle,
    resolveUrlPayBrowserTabTitle: resolveUrlPayBrowserTabTitle,
    URL_PAY_DEFAULT_TAB_TITLE: URL_PAY_DEFAULT_TAB_TITLE,
    absPayAssetUrl: absPayAssetUrl,
    fetchJsonWithRetry: fetchJsonWithRetry,
    applyCardCopyPresentation: applyCardCopyPresentation,
    applyCheckoutHeaderLogo: applyCheckoutHeaderLogo,
    applyCheckoutHeaderSubtitle: applyCheckoutHeaderSubtitle,
    applyUrlPayCardInputMode: applyUrlPayCardInputMode,
    linkifySafeHtml: linkifySafeHtml,
    setLinkedText: setLinkedText,
    applyAmountScaleNotice: applyAmountScaleNotice,
    bindPayLimitUi: bindPayLimitUi,
    initDisplayFx: initDisplayFx,
    wireLanguageButtons: wireLanguageButtons,
    applyUrlPayPresentationOptions: applyUrlPayPresentationOptions,
    applyUrlPayInputMode: applyUrlPayInputMode,
    applyBuyerContactVisibility: applyBuyerContactVisibility,
    applyOrderNoVisibility: applyOrderNoVisibility,
    applyRedirectCheckoutCopy: applyRedirectCheckoutCopy,
    applyPhoneDialCodeVisibility: applyPhoneDialCodeVisibility,
    readPhoneWithDial: readPhoneWithDial,
    normalizeUrlPayInputMode: normalizeUrlPayInputMode,
    getUrlPayInputModePreset: getUrlPayInputModePreset,
    isUrlPayInputModeControlled: isUrlPayInputModeControlled,
    resolveUrlPayEffectiveCheckoutCtx: resolveUrlPayEffectiveCheckoutCtx,
    resolveUrlPayItemValue: resolveUrlPayItemValue,
    payFxResolvedDisplayCurrency: payFxResolvedDisplayCurrency,
    applyPayAmountCurrencyHint: applyPayAmountCurrencyHint,
    lockSessionField: lockSessionField,
    lockOrderNoField: lockOrderNoField,
    unlockSessionAmountField: unlockSessionAmountField,
    isApiPaymentAmountLockEnabled: isApiPaymentAmountLockEnabled,
    applyApiPaymentAmountField: applyApiPaymentAmountField
  };
})(window);
