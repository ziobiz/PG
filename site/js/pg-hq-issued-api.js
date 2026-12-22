/**
 * 연동·배포 — 본사 발급 API
 */
(function (global) {
  'use strict';

  function t(s) {
    if (global.PG_UI_I18N && typeof global.PG_UI_I18N.t === 'function') return String(global.PG_UI_I18N.t(String(s)));
    return String(s == null ? '' : s);
  }
  function esc(s) {
    return String(s == null ? '' : s).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/"/g, '&quot;');
  }

  function copyText(text) {
    var v = String(text || '');
    if (!v) return Promise.reject(new Error(t('복사할 값이 없습니다.')));
    if (navigator.clipboard && navigator.clipboard.writeText) {
      return navigator.clipboard.writeText(v);
    }
    return new Promise(function (resolve, reject) {
      try {
        var ta = document.createElement('textarea');
        ta.value = v;
        document.body.appendChild(ta);
        ta.select();
        document.execCommand('copy');
        document.body.removeChild(ta);
        resolve();
      } catch (e) { reject(e); }
    });
  }

  function sourceLabel(src) {
    var s = String(src || '').toUpperCase();
    if (s === 'ISSUED') return t('화면 발급');
    if (s === 'ENV') return t('서버 설정 이관');
    return t('미발급');
  }

  function render(pane, data) {
    var ops = (data && data.opsExport) || {};
    var items = (data && data.items) || [];
    var issued = !!ops.tokenIssued;
    var endpoints = ops.endpoints || [];

    var listRows = items.map(function (it) {
      return '<tr>'
        + '<td>' + esc(it.apiNm || it.apiCd) + '</td>'
        + '<td>' + esc(it.consumerNm || '') + '</td>'
        + '<td class="text-center">' + (it.tokenIssued ? '<span class="badge text-bg-success">' + esc(t('발급됨')) + '</span>' : '<span class="badge text-bg-secondary">' + esc(t('미발급')) + '</span>') + '</td>'
        + '<td><code>' + esc(it.tokenMasked || '—') + '</code></td>'
        + '<td>' + esc(sourceLabel(it.tokenSource)) + '</td>'
        + '<td>' + esc(it.rotatedAt || it.issuedAt || '—') + '</td>'
        + '</tr>';
    }).join('');

    var epRows = endpoints.map(function (ep) {
      return '<tr><td>' + esc(ep.method || 'GET') + '</td><td><code>' + esc((ops.exportPrefix || '') + (ep.path || '')) + '</code></td><td data-pg-ui-t="' + esc(ep.desc || '') + '">' + esc(t(ep.desc || '')) + '</td></tr>';
    }).join('');

    pane.querySelector('#hqIssuedApiRoot').innerHTML =
      '<div class="card mb-3">'
      + '<div class="card-header" data-pg-ui-t="본사 발급 API">본사 발급 API</div>'
      + '<div class="card-body">'
      + '<p class="small text-muted mb-3" data-pg-ui-t="ICOPAY가 ON 등 외부 연동에 발급하는 읽기 API와 토큰을 관리합니다. 가맹 API 출시와는 별개입니다. ON에는 Base URL과 토큰만 넣습니다.">ICOPAY가 ON 등 외부 연동에 발급하는 읽기 API와 토큰을 관리합니다. 가맹 API 출시와는 별개입니다. ON에는 Base URL과 토큰만 넣습니다.</p>'
      + '<div class="table-responsive mb-0"><table class="table table-sm table-bordered align-middle mb-0" id="grid_hqIssuedApi">'
      + '<thead class="table-light"><tr>'
      + '<th data-pg-ui-t="API">API</th><th data-pg-ui-t="사용처">사용처</th><th class="text-center" data-pg-ui-t="상태">상태</th>'
      + '<th data-pg-ui-t="토큰">토큰</th><th data-pg-ui-t="발급 경로">발급 경로</th><th data-pg-ui-t="최근 변경">최근 변경</th>'
      + '</tr></thead><tbody>' + (listRows || '<tr><td colspan="6" class="text-muted" data-pg-ui-t="등록된 본사 발급 API가 없습니다.">등록된 본사 발급 API가 없습니다.</td></tr>') + '</tbody></table></div>'
      + '</div></div>'

      + '<div class="card mb-3">'
      + '<div class="card-header" data-pg-ui-t="OPS Export API">OPS Export API</div>'
      + '<div class="card-body">'
      + '<div class="row g-2 mb-3">'
      + '<div class="col-md-6"><label class="form-label small" data-pg-ui-t="현재 서버 Base URL">현재 서버 Base URL</label>'
      + '<div class="input-group input-group-sm"><input class="form-control" id="hqIssuedApiCurrentBase" readonly value="' + esc(ops.currentApiBase || '') + '">'
      + '<button type="button" class="btn btn-outline-secondary" id="hqIssuedApiCopyCurrentBase" data-pg-ui-t="복사">복사</button></div></div>'
      + '<div class="col-md-6"><label class="form-label small" data-pg-ui-t="인증">인증</label>'
      + '<input class="form-control form-control-sm" readonly value="' + esc(ops.authHeader || 'Authorization: Bearer <token>') + '"></div>'
      + '<div class="col-md-6"><label class="form-label small">DV Base URL</label>'
      + '<div class="input-group input-group-sm"><input class="form-control" id="hqIssuedApiDvBase" readonly value="' + esc(ops.dvApiBase || '') + '">'
      + '<button type="button" class="btn btn-outline-secondary" id="hqIssuedApiCopyDvBase" data-pg-ui-t="복사">복사</button></div></div>'
      + '<div class="col-md-6"><label class="form-label small">ICOPAY Base URL</label>'
      + '<div class="input-group input-group-sm"><input class="form-control" id="hqIssuedApiLiveBase" readonly value="' + esc(ops.liveApiBase || '') + '">'
      + '<button type="button" class="btn btn-outline-secondary" id="hqIssuedApiCopyLiveBase" data-pg-ui-t="복사">복사</button></div></div>'
      + '<div class="col-md-8"><label class="form-label small" data-pg-ui-t="토큰">토큰</label>'
      + '<div class="input-group input-group-sm"><input class="form-control" id="hqIssuedApiToken" readonly value="' + esc(ops.tokenMasked || '') + '" placeholder="' + esc(t('미발급')) + '">'
      + '<button type="button" class="btn btn-outline-secondary" id="hqIssuedApiRevealBtn" data-pg-ui-t="토큰 보기">토큰 보기</button>'
      + '<button type="button" class="btn btn-outline-secondary" id="hqIssuedApiCopyTokenBtn" data-pg-ui-t="복사">복사</button></div></div>'
      + '<div class="col-md-4 d-flex align-items-end gap-2">'
      + '<button type="button" class="btn btn-sm btn-primary" id="hqIssuedApiIssueBtn">' + esc(issued ? t('토큰 재발급') : t('토큰 발급')) + '</button>'
      + '<button type="button" class="btn btn-sm btn-outline-primary" id="hqIssuedApiHealthBtn" data-pg-ui-t="헬스 확인">헬스 확인</button>'
      + '</div></div>'
      + '<p class="small mb-2" id="hqIssuedApiHealthMsg"></p>'
      + '<p class="small text-muted" data-pg-ui-t="토큰을 재발급하면 이전 토큰은 즉시 무효입니다. ON 동기화 화면의 토큰도 함께 바꿔야 합니다.">토큰을 재발급하면 이전 토큰은 즉시 무효입니다. ON 동기화 화면의 토큰도 함께 바꿔야 합니다.</p>'
      + '<div class="table-responsive"><table class="table table-sm table-bordered align-middle mb-0" id="grid_hqIssuedApiEndpoints">'
      + '<thead class="table-light"><tr><th data-pg-ui-t="방식">방식</th><th data-pg-ui-t="경로">경로</th><th data-pg-ui-t="설명">설명</th></tr></thead>'
      + '<tbody>' + epRows + '</tbody></table></div>'
      + '</div></div>';

    if (global.PG_UI_I18N && typeof global.PG_UI_I18N.applyDom === 'function') {
      try { global.PG_UI_I18N.applyDom(pane); } catch (eUi) { /* ignore */ }
    }
    if (global.PG_TABLE_COL_RESIZE && typeof global.PG_TABLE_COL_RESIZE.refreshIn === 'function') {
      try { global.PG_TABLE_COL_RESIZE.refreshIn(pane); } catch (eRs) { /* ignore */ }
    }
  }

  function bind(pane) {
    if (!pane) return;
    var root = pane.querySelector('#hqIssuedApiRoot');
    if (!root) return;
    var revealed = '';

    function load() {
      if (!global.PG_API || !global.PG_API.hqIssuedApi) {
        root.innerHTML = '<p class="text-danger">' + esc(t('API를 불러오지 못했습니다.')) + '</p>';
        return;
      }
      global.PG_API.hqIssuedApi().then(function (d) {
        revealed = '';
        render(pane, d || {});
        wire();
      }).catch(function (e) {
        root.innerHTML = '<p class="text-danger">' + esc((e && e.message) ? e.message : t('조회에 실패했습니다.')) + '</p>';
      });
    }

    function wire() {
      function onCopy(btnId, inputId) {
        var btn = pane.querySelector(btnId);
        var inp = pane.querySelector(inputId);
        if (!btn || !inp) return;
        btn.onclick = function () {
          copyText(inp.value).then(function () { alert(t('복사했습니다.')); }).catch(function (e) { alert(e.message || t('복사에 실패했습니다.')); });
        };
      }
      onCopy('#hqIssuedApiCopyCurrentBase', '#hqIssuedApiCurrentBase');
      onCopy('#hqIssuedApiCopyDvBase', '#hqIssuedApiDvBase');
      onCopy('#hqIssuedApiCopyLiveBase', '#hqIssuedApiLiveBase');

      var revealBtn = pane.querySelector('#hqIssuedApiRevealBtn');
      if (revealBtn) {
        revealBtn.onclick = function () {
          global.PG_API.hqIssuedApiReveal({ apiCd: 'OPS_EXPORT' }).then(function (d) {
            revealed = (d && d.token) ? String(d.token) : '';
            var inp = pane.querySelector('#hqIssuedApiToken');
            if (inp) inp.value = revealed;
          }).catch(function (e) { alert((e && e.message) ? e.message : t('토큰을 불러오지 못했습니다.')); });
        };
      }
      var copyTok = pane.querySelector('#hqIssuedApiCopyTokenBtn');
      if (copyTok) {
        copyTok.onclick = function () {
          var go = revealed
            ? Promise.resolve(revealed)
            : global.PG_API.hqIssuedApiReveal({ apiCd: 'OPS_EXPORT' }).then(function (d) {
              revealed = (d && d.token) ? String(d.token) : '';
              var inp = pane.querySelector('#hqIssuedApiToken');
              if (inp) inp.value = revealed;
              return revealed;
            });
          go.then(function (tok) {
            return copyText(tok);
          }).then(function () { alert(t('복사했습니다.')); }).catch(function (e) {
            alert((e && e.message) ? e.message : t('복사에 실패했습니다.'));
          });
        };
      }
      var issueBtn = pane.querySelector('#hqIssuedApiIssueBtn');
      if (issueBtn) {
        issueBtn.onclick = function () {
          var issuedNow = issueBtn.textContent.indexOf(t('재발급')) >= 0 || /재발급|Rotate|再発行|重新签发|ออกใหม่/.test(issueBtn.textContent);
          var msg = issuedNow
            ? t('토큰을 재발급하면 이전 토큰은 즉시 무효입니다. ON 동기화 화면의 토큰도 함께 바꿔야 합니다. 계속하시겠습니까?')
            : t('OPS Export 토큰을 발급합니다. 계속하시겠습니까?');
          if (!confirm(msg)) return;
          global.PG_API.hqIssuedApiIssue({ apiCd: 'OPS_EXPORT' }).then(function (d) {
            revealed = (d && d.token) ? String(d.token) : '';
            alert((d && d.rotated) ? t('토큰을 재발급했습니다. ON에 새 토큰을 넣으세요.') : t('토큰을 발급했습니다. ON에 토큰을 넣으세요.'));
            load();
            setTimeout(function () {
              var inp = pane.querySelector('#hqIssuedApiToken');
              if (inp && revealed) inp.value = revealed;
            }, 400);
          }).catch(function (e) { alert((e && e.message) ? e.message : t('발급에 실패했습니다.')); });
        };
      }
      var healthBtn = pane.querySelector('#hqIssuedApiHealthBtn');
      if (healthBtn) {
        healthBtn.onclick = function () {
          var msgEl = pane.querySelector('#hqIssuedApiHealthMsg');
          global.PG_API.hqIssuedApiHealth().then(function (d) {
            var ok = d && d.ok;
            var txt = (d && d.message) ? t(d.message) : (ok ? t('Export API가 응답합니다.') : t('헬스 확인에 실패했습니다.'));
            if (msgEl) {
              msgEl.className = 'small mb-2 ' + (ok ? 'text-success' : 'text-danger');
              msgEl.textContent = txt + (d && d.pspCount != null ? ' (' + t('결제사') + ' ' + d.pspCount + ')' : '');
            }
          }).catch(function (e) {
            if (msgEl) {
              msgEl.className = 'small mb-2 text-danger';
              msgEl.textContent = (e && e.message) ? e.message : t('헬스 확인에 실패했습니다.');
            }
          });
        };
      }
    }

    load();
  }

  global.PG_HQ_ISSUED_API = { bind: bind };
})(typeof window !== 'undefined' ? window : this);
