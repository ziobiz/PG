/**
 * ICOPAY 라이브 버전 · 릴리스 노트 (본사정책 > 플랫폼 > 업데이트 내용).
 * 큰 변화: 메이저(2.0, 3.0) · 소소한 변경: 마이너(2.1, 2.2…).
 * 결제대행사(PG) 신규 추가·연동 시: 반드시 마이너 +0.1 (예: 2.2 → 2.3).
 */
(function (global) {
  'use strict';

  var CURRENT_LIVE = '9.30';

  /**
   * howTo: { KO|EN|JP|CH|TH: Array<{ title:string, steps:string[] }> }
   * @type {Array<{version:string,kind:string,date:string,items:object,howTo?:object}>}
   */
  var RELEASES = [
    {
      version: '9.30', kind: 'minor', date: '2026-12-30',
      items: {
        KO: ['크립토 온체인 입금: Alchemy·Helius 무료티어 웹훅 푸시로 확정을 앞당깁니다(30초 폴링 병행)', '본사정책 → 크립토설정 → 온체인 입금 감시 API에 웹훅 URL·Signing Key·webhook_id JSON 등록'],
        EN: ['Crypto on-chain deposit: Alchemy and Helius free-tier webhooks for faster confirm (30s poll remains)', 'Register webhook URL, signing key, and webhook_id JSON under HQ crypto on-chain watch API'],
        JP: ['暗号資産オンチェーン入金: Alchemy・Helius無料枠ウェブフックで確定を短縮(30秒ポーリング併用)', '本社ポリシー→暗号設定→オンチェーン入金監視APIにウェブフックURL・Signing Key等を登録'],
        CH: ['加密货币链上入金：Alchemy·Helius 免费档 Webhook 加速确认（保留30秒轮询）', '总部政策→加密设置→链上入金监视 API 登记 Webhook URL·Signing Key·webhook_id JSON'],
        TH: ['คริปโตฝากบนเชน: Alchemy·Helius เว็บฮุคฟรีเร่งยืนยัน (ยังโพล 30วิ)', 'ลงทะเบียน URL เว็บฮุค·Signing Key·webhook_id JSON ที่ API เฝ้าเชนคริปโต']
      },
      howTo: {
        KO: [{ title: 'Alchemy', steps: ['Webhooks → Get started → Address Activity', '웹훅 URL = 본사 화면 Alchemy URL 복사', 'BNB_MAINNET 등 사용 네트워크별 웹훅 생성', 'Signing Key·Auth Token·wh_… id를 본사에 저장', '수탁 주소는 6시간마다 Notify API로 자동 동기화(또는 대시보드 수동 추가)'] }],
        EN: [{ title: 'Alchemy', steps: ['Webhooks → Address Activity', 'Paste HQ Alchemy URL', 'One webhook per network you use', 'Save Signing Key, Auth Token, webhook_id JSON in HQ', 'Custody addresses sync via Notify API every 6h'] }],
        JP: [{ title: 'Alchemy', steps: ['Webhooks→Address Activity', '本社画面のAlchemy URLを登録', '利用ネットワークごとにウェブフック作成', 'Signing Key・Auth Token・webhook_idを保存'] }],
        CH: [{ title: 'Alchemy', steps: ['Webhooks→Address Activity', '复制总部画面 Alchemy URL', '按使用的网络各建一个 Webhook', '保存 Signing Key·Auth Token·webhook_id'] }],
        TH: [{ title: 'Alchemy', steps: ['Webhooks→Address Activity', 'วาง URL จาก HQ', 'สร้างเว็บฮุคต่อเครือข่าย', 'บันทึก Signing Key·Token·webhook_id'] }]
      }
    },
    {
      version: '9.29', kind: 'minor', date: '2026-12-30',
      items: {
        KO: ['크립토(URL·가맹 API) 입금 확정 시 카드와 동일하게 구매자 이메일로 거래명세서(결제성공)를 발송합니다', '결제창에서 선택한 언어(KOR·ENG·JPN·CHN·THA)로 메일 본문·크립토 결제 완료 화면이 표시됩니다'],
        EN: ['Crypto (URL and merchant API) sends the same customer receipt email on confirmed deposit as card payments', 'Mail body and the crypto completion screen follow the checkout language (5 locales)'],
        JP: ['暗号資産(URL・加盟店API)の入金確定時にカードと同様、購入者メールへ取引明細(決済成功)を送信', '決済画面の言語(5か国語)でメール本文と完了画面を表示'],
        CH: ['加密货币(URL·商户 API)入金确认后与卡支付相同向买家邮箱发送交易明细(支付成功)', '邮件正文与完成页跟随结账语言(五种)'],
        TH: ['คริปโต (URL และ merchant API) เมื่อยืนยันฝากจะส่งใบเสร็จทางอีเมลแบบเดียวกับบัตร', 'เนื้อหาเมลและหน้าเสร็จตามภาษาที่เลือกใน checkout (5 ภาษา)']
      },
      howTo: {
        KO: [{ title: '확인', steps: ['가맹·본사 정책에서 거래명세서 메일 사용(활성)인지 확인', '크립토 결제 완료 후 구매자 이메일·통보관리·메일관리 발송 이력 확인', '결제창 언어를 바꾼 뒤 완료 화면·메일 제목이 해당 언어인지 확인'] }],
        EN: [{ title: 'Verify', steps: ['Ensure receipt email is enabled for the merchant/HQ policy', 'After crypto confirm, check buyer inbox and Mail management log', 'Switch checkout language and confirm completion UI and mail subject'] }],
        JP: [{ title: '確認', steps: ['加盟店・本社で取引明細メールが有効か確認', '暗号決済確定後に購入者メールとメール管理履歴を確認', '決済画面言語切替後に完了画面・メール件名を確認'] }],
        CH: [{ title: '确认', steps: ['确认商户/总部已启用交易明细邮件', '加密支付确认后查看买家邮箱与邮件管理记录', '切换结账语言后确认完成页与邮件主题'] }],
        TH: [{ title: 'ตรวจสอบ', steps: ['ตรวจว่าเปิดใช้เมลใบเสร็จที่ร้าน/สำนักงานใหญ่', 'หลังยืนยันคริปโต ดูอีเมลผู้ซื้อและประวัติเมล', 'สลับภาษา checkout แล้วตรวจหน้าเสร็จและหัวข้อเมล'] }]
      }
    },
    {
      version: '9.28', kind: 'minor', date: '2026-12-30',
      items: {
        KO: ['크립토 온체인 입금 감시에 TON(TonAPI)·NEAR(NearBlocks) 자동 확인을 추가했습니다', '본사정책 → 결제·URL → 크립토설정 → 온체인 입금 감시 API에서 키 등록·연결 테스트가 가능합니다'],
        EN: ['Added TON (TonAPI) and NEAR (NearBlocks) auto on-chain deposit watch for crypto', 'Register keys and run connection tests under HQ policy → Payments & URL → Crypto → On-chain deposit watch API'],
        JP: ['暗号資産のオンチェーン入金監視に TON(TonAPI)・NEAR(NearBlocks) の自動確認を追加', '本社ポリシー → 決済・URL → 暗号設定 → オンチェーン入金監視APIでキー登録・接続テスト'],
        CH: ['加密货币链上入金监视新增 TON（TonAPI）与 NEAR（NearBlocks）自动确认', '总部政策 → 支付·URL → 加密设置 → 链上入金监视 API 可登记密钥并测试连接'],
        TH: ['เพิ่มการเฝ้าฝากออนเชน TON (TonAPI) และ NEAR (NearBlocks) สำหรับคริปโต', 'ลงทะเบียนคีย์และทดสอบการเชื่อมต่อที่ นโยบายสำนักงานใหญ่ → ชำระเงิน·URL → คริปโต → API เฝ้าฝากออนเชน']
      },
      howTo: {
        KO: [{ title: '키 등록', steps: ['본사정책 → 결제·URL → 크립토설정 → 온체인 입금 감시 API', 'TonAPI Key·NearBlocks API Key 입력 후 Google OTP로 저장', '각 연결 테스트 버튼으로 OK 확인', '네트워크별 자동 감시 표에서 TON·NEAR 제공자를 확인합니다'] }],
        EN: [{ title: 'Keys', steps: ['HQ policy → Payments & URL → Crypto → On-chain deposit watch API', 'Enter TonAPI and NearBlocks keys, save with Google OTP', 'Use each Test connection button', 'Confirm TON·NEAR providers in the auto-watch table'] }],
        JP: [{ title: 'キー', steps: ['本社ポリシー → 決済・URL → 暗号設定 → オンチェーン入金監視API', 'TonAPI・NearBlocksキーを入力しGoogle OTPで保存', '各接続テストでOK確認', 'ネットワーク別自動監視表でTON・NEARを確認'] }],
        CH: [{ title: '密钥', steps: ['总部政策 → 支付·URL → 加密设置 → 链上入金监视 API', '输入 TonAPI 与 NearBlocks 密钥并用 Google OTP 保存', '点击各连接测试', '在按网络自动监视表中确认 TON·NEAR'] }],
        TH: [{ title: 'คีย์', steps: ['นโยบายสำนักงานใหญ่ → ชำระเงิน·URL → คริปโต → API เฝ้าฝากออนเชน', 'ใส่ TonAPI และ NearBlocks แล้วบันทึกด้วย Google OTP', 'กดทดสอบการเชื่อมต่อแต่ละรายการ', 'ตรวจผู้ให้บริการ TON·NEAR ในตารางเฝ้าอัตโนมัติ'] }]
      }
    },
    {
      version: '9.27', kind: 'minor', date: '2026-12-28',
      items: {
        KO: ['본사 발급 API(OPS Export)에 가맹별 정산주기·영업일 프로필, 기간별 비영업일, 영업일 프로필 목록 조회를 추가했습니다'],
        EN: ['Added merchant settlement cycle and business-day profile, non-business dates by period, and business-day profile list to the HQ issued API (OPS Export)'],
        JP: ['本社発行API(OPS Export)に加盟店別の精算周期・営業日プロファイル、期間別の非営業日、営業日プロファイル一覧の照会を追加しました'],
        CH: ['在总部签发 API(OPS Export)中新增商户结算周期与营业日配置、按期间查询非营业日及营业日配置列表'],
        TH: ['เพิ่มการดึงรอบชำระบัญชีและโปรไฟล์วันทำการของร้านค้า วันหยุดตามช่วงเวลา และรายการโปรไฟล์วันทำการใน API ที่สำนักงานใหญ่ออก (OPS Export)']
      },
      howTo: {
        KO: [{ title: '확인', steps: ['연동·배포 → 본사 발급 API에서 토큰을 확인합니다', 'GET /api/ops/export/v1/merchant-settlement-meta를 호출합니다', '본사정책 → 정산·영업일 → 영업일의 프로필 이름과 비교합니다'] }],
        EN: [{ title: 'Check', steps: ['Check the token in Integration & deploy → HQ issued API', 'Call GET /api/ops/export/v1/merchant-settlement-meta', 'Compare with profile names in HQ policy → Settlement & business days → Business days'] }],
        JP: [{ title: '確認', steps: ['連携・配布 → 本社発行APIでトークンを確認', 'GET /api/ops/export/v1/merchant-settlement-meta を呼び出す', '本社ポリシー → 精算・営業日 → 営業日のプロファイル名と比較'] }],
        CH: [{ title: '确认', steps: ['在 对接·部署 → 总部签发 API 查看令牌', '调用 GET /api/ops/export/v1/merchant-settlement-meta', '与 总部政策 → 结算·营业日 → 营业日 的配置名称比对'] }],
        TH: [{ title: 'ตรวจ', steps: ['ตรวจโทเคนที่ เชื่อมต่อ·ปรับใช้ → API ที่สำนักงานใหญ่ออก', 'เรียก GET /api/ops/export/v1/merchant-settlement-meta', 'เทียบกับชื่อโปรไฟล์ใน นโยบายสำนักงานใหญ่ → ชำระบัญชี·วันทำการ → วันทำการ'] }]
      }
    },
    {
      version: '9.26', kind: 'minor', date: '2026-12-24',
      items: {
        KO: ['결제내역 후속조치 열을 메뉴 버튼이 한 줄로 보이도록 기존 너비 방식으로 되돌렸습니다'],
        EN: ['Restored the payment-list follow-up column so action buttons stay on one line and the width follows the menu'],
        JP: ['決済内訳の後続措置列を、メニューボタンが1行で並ぶ従来の幅に戻しました'],
        CH: ['已将支付明细的后续处理列恢复为按钮单行显示，宽度随菜单内容变化'],
        TH: ['คืนคอลัมน์ดำเนินการต่อในรายการชำระเงิน ให้ปุ่มเรียงแถวเดียวและความกว้างตามเมนู']
      },
      howTo: {
        KO: [{ title: '확인', steps: ['결제관리 → 결제내역을 엽니다', '후속조치 버튼이 한 줄로 보이는지 확인합니다', '후속조치 메뉴가 늘면 열 너비도 함께 늘어납니다'] }],
        EN: [{ title: 'Check', steps: ['Open Payments → Payment list', 'Confirm follow-up buttons stay on one line', 'If more follow-up actions appear, the column grows with them'] }],
        JP: [{ title: '確認', steps: ['決済管理 → 決済内訳を開く', '後続措置ボタンが1行で見えることを確認', '後続措置メニューが増えると列幅も広がる'] }],
        CH: [{ title: '确认', steps: ['打开 支付管理 → 支付明细', '确认后续处理按钮保持单行', '后续处理菜单增加时列宽随之加宽'] }],
        TH: [{ title: 'ตรวจ', steps: ['เปิด จัดการชำระเงิน → รายการชำระเงิน', 'ยืนยันว่าปุ่มดำเนินการต่อเรียงแถวเดียว', 'ถ้าเมนูดำเนินการต่อเพิ่มขึ้น ความกว้างคอลัมน์จะขยายตาม'] }]
      }
    },
    {
      version: '9.25', kind: 'minor', date: '2026-12-22',
      items: {
        KO: ['규정된 표는 가로바를 숨기고, 넓은 표 화면에는 헬로 오른쪽 Grab으로 표를 끌어 스크롤합니다'],
        EN: ['Fitted tables hide the horizontal bar; wide tables get Grab to the right of Hello for drag-scroll'],
        JP: ['規定幅の表は横バーを隠し、広い表ではHello右のGrabでドラッグスクロールします'],
        CH: ['已规范的表格隐藏横向滚动条；较宽表格在提示右侧提供 Grab 拖动滚动'],
        TH: ['ตารางที่พอดีจะซ่อนแถบเลื่อนแนวนอน ตารางกว้างมี Grab ทางขวาของ Hello ให้ลากเลื่อน']
      },
      howTo: {
        KO: [{ title: '확인', steps: ['결제관리 → 통합내역에서 표 아래 가로바가 없는지 봅니다', '검수관리의 넓은 표에서 헬로 오른쪽 Grab을 켭니다', 'Grab이 켜진 뒤 표를 드래그하면 좌우로 이동합니다'] }],
        EN: [{ title: 'Check', steps: ['Open Payments → Integrated list and confirm no table horizontal bar', 'Open Audit → Agency fees and turn on Grab to the right of Hello', 'With Grab on, drag the table to scroll sideways'] }],
        JP: [{ title: '確認', steps: ['決済管理 → 統合内訳で表下の横バーがないことを確認', '検収管理 → 代行手数料でHello右のGrabをオン', 'Grabオン後、表をドラッグして左右移動'] }],
        CH: [{ title: '确认', steps: ['打开 支付管理 → 综合明细，确认表格下方无横向滚动条', '打开 审核管理 → 代理手续费，打开提示右侧的 Grab', '开启 Grab 后拖动表格左右滚动'] }],
        TH: [{ title: 'ตรวจ', steps: ['เปิด จัดการชำระเงิน → รายการรวม แล้วยืนยันว่าไม่มีแถบเลื่อนใต้ตาราง', 'เปิด จัดการตรวจ → ค่าธรรมเนียมตัวแทน แล้วเปิด Grab ทางขวาของ Hello', 'เมื่อเปิด Grab แล้วลากตารางเพื่อเลื่อนซ้ายขวา'] }]
      }
    },
    {
      version: '9.24', kind: 'minor', date: '2026-12-22',
      items: {
        KO: ['연동·배포에 본사 발급 API 화면을 추가했습니다', 'OPS Export 토큰을 본사에서 발급·재발급하고 Base URL·헬스·엔드포인트를 확인합니다'],
        EN: ['Added HQ issued API under Integration & deploy', 'Issue or rotate the OPS Export token and check Base URL, health, and endpoints'],
        JP: ['連携・配布に本社発行API画面を追加', 'OPS Exportトークンの発行・再発行とBase URL・ヘルス・エンドポイント確認'],
        CH: ['在对接·部署增加总部签发 API 页面', '可签发/重签 OPS Export 令牌，并查看 Base URL、健康检查与接口'],
        TH: ['เพิ่มหน้า API ที่สำนักงานใหญ่ออกในเชื่อมต่อ·ปรับใช้', 'ออก/ออกใหม่โทเคน OPS Export และตรวจ Base URL สุขภาพ และปลายทาง']
      },
      howTo: {
        KO: [{ title: '확인', steps: ['연동·배포 → 본사 발급 API를 엽니다', '토큰이 서버 설정에서 이관되어 있으면 마스킹되어 보입니다', '헬스 확인을 누르면 Export API 응답이 표시됩니다', '재발급은 ON 동기화 토큰도 함께 바꿔야 합니다'] }],
        EN: [{ title: 'Check', steps: ['Open Integration & deploy → HQ issued API', 'If the server token was imported, it appears masked', 'Health check shows the Export API response', 'After rotate, also update the ON sync token'] }],
        JP: [{ title: '確認', steps: ['連携・配布 → 本社発行APIを開く', 'サーバ設定から移行済みならマスク表示', 'ヘルス確認でExport API応答を表示', '再発行後はON同期トークンも更新'] }],
        CH: [{ title: '确认', steps: ['打开 对接·部署 → 总部签发 API', '若已从服务器配置导入，令牌以掩码显示', '健康检查显示 Export API 响应', '重签后请同时更新 ON 同步令牌'] }],
        TH: [{ title: 'ตรวจ', steps: ['เปิด เชื่อมต่อ·ปรับใช้ → API ที่สำนักงานใหญ่ออก', 'ถ้าโทเคนถูกนำเข้าจากเซิร์ฟเวอร์ จะแสดงแบบปิดบัง', 'ตรวจสุขภาพจะแสดงการตอบของ Export API', 'หลังออกใหม่ ให้อัปเดตโทเคนซิงก์ของ ON ด้วย'] }]
      }
    },
    {
      version: '9.23', kind: 'minor', date: '2026-12-21',
      items: {
        KO: ['Omise /checkout/{가맹코드} 직진입 시 브라우저 URL에 m=이 없어도 path에서 가맹코드를 읽어 public key를 불러오도록 고쳤습니다'],
        EN: ['Omise bare /checkout/{compId} now reads compId from the path so the public key loads without m='],
        JP: ['Omiseの /checkout/{加盟コード} 直アクセスでURLにm=がなくてもpathから加盟コードを読みpublic keyを取得'],
        CH: ['Omise 直接打开 /checkout/{商户码} 时，即使 URL 无 m= 也会从路径读取商户码并加载 public key'],
        TH: ['Omise เปิด /checkout/{รหัสร้าน} ตรงๆ แม้ไม่มี m= ก็อ่านรหัสจาก path เพื่อโหลด public key']
      },
      howTo: {
        KO: [{ title: '확인', steps: ['https://api-dev.icopay.co.kr/checkout/6000000028 을 강력 새로고침(Ctrl+F5)합니다', '금액 20 이상 입력 후 결제하기 — 키 없음 메시지가 나오면 안 됩니다'] }],
        EN: [{ title: 'Check', steps: ['Hard-refresh https://api-dev.icopay.co.kr/checkout/6000000028 (Ctrl+F5)', 'Pay with amount ≥ 20 — the missing-key message should not appear'] }],
        JP: [{ title: '確認', steps: ['https://api-dev.icopay.co.kr/checkout/6000000028 を強制更新(Ctrl+F5)', '金額20以上で支払う — キーなし表示が出ないこと'] }],
        CH: [{ title: '确认', steps: ['强制刷新 https://api-dev.icopay.co.kr/checkout/6000000028 (Ctrl+F5)', '金额≥20 付款 — 不应再出现缺少密钥提示'] }],
        TH: [{ title: 'ตรวจ', steps: ['รีเฟรชแบบแข็ง https://api-dev.icopay.co.kr/checkout/6000000028 (Ctrl+F5)', 'ชำระด้วยจำนวน ≥ 20 — ไม่ควรขึ้นข้อความไม่มีคีย์'] }]
      }
    },
    {
      version: '9.22', kind: 'minor', date: '2026-12-21',
      items: {
        KO: ['Omise URL 결제창에 금액·상품 입력을 넣어 /checkout 직진입도 결제할 수 있게 했습니다', '금액 미입력·키 없음 시 이유를 표시하고, 주문번호가 없으면 자동 생성합니다 (최소 THB 20)'],
        EN: ['Omise URL checkout now accepts amount/item so bare /checkout links can pay', 'Shows why pay failed (missing amount/key) and auto-creates orderNo (min THB 20)'],
        JP: ['Omise URL決済に金額・商品入力を追加し /checkout 直アクセスでも決済可能', '金額未入力・キーなしを表示、注文番号は自動生成（最低THB 20）'],
        CH: ['Omise URL 支付页增加金额/商品输入，直接打开 /checkout 也可付款', '金额未填或密钥缺失会提示，订单号自动生成（最低 THB 20）'],
        TH: ['หน้า Omise URL ใส่จำนวน/สินค้า ได้ เปิด /checkout ตรงๆ ก็ชำระได้', 'แจ้งถ้าไม่มีจำนวน/คีย์ และสร้าง orderNo ให้อัตโนมัติ (ขั้นต่ำ THB 20)']
      },
      howTo: {
        KO: [{ title: '테스트', steps: ['https://api-dev.icopay.co.kr/checkout/6000000028 을 엽니다', '금액 20 이상·테스트 카드 4242… 입력 후 결제하기', '3DS가 나오면 안내에 따라 완료합니다'] }],
        EN: [{ title: 'Test', steps: ['Open https://api-dev.icopay.co.kr/checkout/6000000028', 'Enter amount ≥ 20 and test card 4242… then Pay', 'Complete 3DS if prompted'] }],
        JP: [{ title: 'テスト', steps: ['https://api-dev.icopay.co.kr/checkout/6000000028 を開く', '金額20以上・テストカード4242…で支払う', '3DSが出たら案内に従う'] }],
        CH: [{ title: '测试', steps: ['打开 https://api-dev.icopay.co.kr/checkout/6000000028', '金额≥20、测试卡 4242… 后付款', '如有 3DS 按提示完成'] }],
        TH: [{ title: 'ทดสอบ', steps: ['เปิด https://api-dev.icopay.co.kr/checkout/6000000028', 'ใส่จำนวน ≥ 20 และบัตร 4242… แล้วชำระ', 'ถ้ามี 3DS ให้ทำตาม'] }]
      }
    },
    {
      version: '9.21', kind: 'minor', date: '2026-12-21',
      items: {
        KO: ['결제대행사 등록 삭제: 설정에 연결된 원가는 삭제가 막힐 때 알림창으로 이유를 보여 줍니다', '연결 있는 행의 삭제는 흐리게 표시하고, 클릭 시 연결 해제 안내를 합니다'],
        EN: ['Cost-policy delete now alerts when blocked by linked agency settings', 'Linked rows show a dimmed Delete and explain how to unlink'],
        JP: ['原価削除が設定接続で拒否されるとき理由を通知', '接続あり行の削除は薄く表示し解除案内'],
        CH: ['成本删除因设置关联被拒时弹出原因说明', '有关联的行删除按钮变淡，并提示先解除关联'],
        TH: ['เมื่อลบต้นทุนไม่ได้เพราะผูกตั้งค่า จะแจ้งเหตุผล', 'แถวที่ผูกอยู่ปุ่มลบจาง และบอกวิธียกเลิกการผูก']
      },
      howTo: {
        KO: [{ title: '삭제', steps: ['연결설정수가 1 이상이면 먼저 연동·배포 → 결제대행사 설정에서 근원원가 연결을 끊습니다', '연결설정수 0인 행(예: OS-TH)만 바로 삭제됩니다'] }],
        EN: [{ title: 'Delete', steps: ['If linked count ≥ 1, unlink cost in Integration → Payment acquirer settings first', 'Only rows with linked count 0 (e.g. OS-TH) delete immediately'] }],
        JP: [{ title: '削除', steps: ['接続数が1以上なら連携・配布 → 決済代行設定で原価接続を解除', '接続0の行(例: OS-TH)だけすぐ削除できます'] }],
        CH: [{ title: '删除', steps: ['关联数≥1 时先在对接·部署 → 收单机构设置中解除成本关联', '仅关联数为 0 的行（如 OS-TH）可直接删除'] }],
        TH: [{ title: 'ลบ', steps: ['ถ้าจำนวนการผูก ≥ 1 ให้ยกเลิกใน เชื่อมต่อ → ตั้งค่าตัวแทนก่อน', 'แถวที่ผูก 0 (เช่น OS-TH) ลบได้ทันที'] }]
      }
    },
    {
      version: '9.20', kind: 'minor', date: '2026-12-21',
      items: {
        KO: ['결제대행사 등록에서 동일 결제코드 저장 시 「저장되었습니다」가 아니라 수정 알림을 띄웁니다', '결제코드 입력란·목록의 기존 행을 표시해 어디를 고칠지 보이게 했습니다'],
        EN: ['Duplicate payment-code save now alerts to modify — never shows Saved', 'Highlights the payment-code field and the existing list row'],
        JP: ['同じ決済コード保存時は「保存しました」ではなく修正通知', '決済コード欄と一覧の既存行を表示'],
        CH: ['相同支付代码保存时改为修改提示，不再显示已保存', '高亮支付代码输入框与列表中的已有行'],
        TH: ['รหัสชำระซ้ำจะแจ้งให้แก้ ไม่ขึ้นว่าบันทึกแล้ว', 'ไฮไลต์ช่องรหัสและแถวที่มีอยู่']
      },
      howTo: {
        KO: [{ title: '확인', steps: ['연동·배포 → 결제대행사 등록에서 이미 있는 결제코드로 저장하면 알림과 빨간 표시가 납니다', '결제코드를 다른 값으로 바꾼 뒤 다시 저장합니다'] }],
        EN: [{ title: 'Check', steps: ['Integration & deploy → Payment agency register: saving a used code shows alert + red marks', 'Change the payment code and save again'] }],
        JP: [{ title: '確認', steps: ['連携・配布 → 決済代行登録で既存コード保存時に通知と赤表示', '決済コードを変えて再保存'] }],
        CH: [{ title: '确认', steps: ['对接·部署 → 收单机构登记：已用代码保存会出现提示与红色标记', '改支付代码后再保存'] }],
        TH: [{ title: 'ตรวจสอบ', steps: ['เชื่อมต่อ·ดีพลอย → ลงทะเบียนตัวแทน: รหัสซ้ำจะมีแจ้งเตือนและไฮไลต์แดง', 'เปลี่ยนรหัสแล้วบันทึกใหม่'] }]
      }
    },
    {
      version: '9.19', kind: 'minor', date: '2026-12-21',
      items: {
        KO: ['결제대행사 등록에 OMISE THB 근원원가를 반영하고 설정(OMISE)과 연결했습니다', 'OM-TH는 OMSPAY 전용 — Omise는 결제코드 OMISE를 사용합니다', '중복 결제코드 저장 시 기존 대행사명을 안내하도록 고쳤습니다'],
        EN: ['Seeded OMISE THB cost policy and linked agency OMISE', 'OM-TH remains OMSPAY; use payment code OMISE for Omise', 'Duplicate payment-code save now shows the existing agency name'],
        JP: ['決済代行登録にOMISE THB原価を反映し設定(OMISE)と接続', 'OM-THはOMSPAY専用。Omiseは決済コードOMISE', '重複決済コード保存時に既存代行名を表示'],
        CH: ['已登记 OMISE THB 成本政策并关联设置 OMISE', 'OM-TH 仍属 OMSPAY；Omise 请用支付代码 OMISE', '重复支付代码保存时提示已有代行名称'],
        TH: ['ลงทะเบียนต้นทุน OMISE THB และเชื่อมกับตั้งค่า OMISE', 'OM-TH เป็นของ OMSPAY — Omise ใช้รหัส OMISE', 'เมื่อรหัสซ้ำจะแสดงชื่อเอเจนซีที่มีอยู่']
      },
      howTo: {
        KO: [{ title: '확인', steps: ['연동·배포 → 결제대행사 등록에서 OMISE / OMISE THB 행을 확인합니다', '결제대행사 설정 OMISE 행의 근원원가가 OMISE로 연결됐는지 확인합니다', '신규 시 OM-TH는 쓰지 말고 OMISE를 입력합니다'] }],
        EN: [{ title: 'Check', steps: ['Integration & deploy → Payment agency register: find OMISE / OMISE THB', 'Agency settings OMISE row should link to cost OMISE', 'For new rows use OMISE, not OM-TH'] }],
        JP: [{ title: '確認', steps: ['連携・配布 → 決済代行登録でOMISE / OMISE THBを確認', '決済代行設定OMISE行の原価がOMISEに接続されているか', '新規はOM-THではなくOMISE'] }],
        CH: [{ title: '确认', steps: ['对接·部署 → 收单机构登记中查看 OMISE / OMISE THB', '设置中 OMISE 行应已关联成本 OMISE', '新建请用 OMISE，勿用 OM-TH'] }],
        TH: [{ title: 'ตรวจสอบ', steps: ['เชื่อมต่อ·ดีพลอย → ลงทะเบียนตัวแทน ดู OMISE / OMISE THB', 'ตั้งค่า OMISE ควรผูกต้นทุน OMISE', 'รายการใหม่ใช้ OMISE ไม่ใช่ OM-TH'] }]
      }
    },
    {
      version: '9.18', kind: 'minor', date: '2026-12-21',
      items: {
        KO: ['Omise(Opn) THB 신용카드 인라인 연동(샌드박스)을 추가했습니다', 'ICOPAY 결제창에서 Omise.js 토큰화 후 서버 Charge·3DS 1회', '가맹·구매자에는 ICOPAY만 노출하며 Omise에는 집계 MID·불투명 주문번호만 전달합니다'],
        EN: ['Added Omise (Opn) THB card inline (sandbox)', 'Omise.js tokenization on the ICOPAY page, then server Charge with one 3DS redirect', 'Merchants/buyers see ICOPAY only; Omise receives aggregate MID and opaque order refs'],
        JP: ['Omise(Opn) THBクレジットカードのインライン連携(サンドボックス)を追加', 'ICOPAY画面でOmise.jsトークン化後、サーバーCharge・3DS1回', '加盟・購入者にはICOPAYのみ。Omiseへは集約MIDと不透明注文番号のみ'],
        CH: ['新增 Omise(Opn) THB 信用卡内联（沙箱）', '在 ICOPAY 页用 Omise.js 取 token 后服务端 Charge，3DS 一次跳转', '商户/买家只见 ICOPAY；向 Omise 仅传汇总 MID 与不透明订单号'],
        TH: ['เพิ่ม Omise(Opn) ชำระบัตร THB แบบอินไลน์ (แซนด์บ็อกซ์)', 'โทเคนด้วย Omise.js บนหน้า ICOPAY แล้ว Charge ที่เซิร์ฟเวอร์ + 3DS หนึ่งครั้ง', 'ร้าน/ผู้ซื้อเห็นแค่ ICOPAY ส่งไป Omise เฉพาะ MID รวมและเลขอ้างอิงทึบ']
      },
      howTo: {
        KO: [{ title: '샌드박스 설정', steps: ['연동·배포 → 결제대행사 설정에서 OMISE 행에 Dashboard 테스트키(pkey_test_ / skey_test_)를 등록합니다', '가맹 URL 결제(운영) 바인딩을 OMISE로 지정합니다', 'Webhook은 NOTI /noti/omise → ICOPAY ingress OMISE 경로입니다'] }],
        EN: [{ title: 'Sandbox setup', steps: ['Integration & deploy → Payment acquirer settings: set OMISE test keys (pkey_test_ / skey_test_)', 'Bind merchant URL pay operational PG to OMISE', 'Webhook: NOTI /noti/omise → ICOPAY ingress OMISE'] }],
        JP: [{ title: 'サンドボックス設定', steps: ['連携・配布 → 決済代行設定でOMISEにテストキー(pkey_test_/skey_test_)を登録', '加盟URL決済(運用)バインドをOMISEに', 'WebhookはNOTI /noti/omise → ICOPAY ingress OMISE'] }],
        CH: [{ title: '沙箱设置', steps: ['对接·部署 → 收单机构设置中为 OMISE 填入测试密钥 (pkey_test_ / skey_test_)', '将商户 URL 支付运营绑定设为 OMISE', 'Webhook：NOTI /noti/omise → ICOPAY ingress OMISE'] }],
        TH: [{ title: 'ตั้งค่าแซนด์บ็อกซ์', steps: ['เชื่อมต่อ·ดีพลอย → ตั้งค่าตัวแทนรับชำระ ใส่คีย์ทดสอบ OMISE (pkey_test_ / skey_test_)', 'ผูก URL pay ของร้านเป็น OMISE', 'Webhook: NOTI /noti/omise → ICOPAY ingress OMISE'] }]
      }
    },
    {
      version: '9.17', kind: 'minor', date: '2026-12-21',
      items: {
        KO: ['카드 결제를 가맹 연동 방식에 따라 분기합니다 — 인라인은 기존 카드 입력, 리다이렉트는 대행사 호스티드 결제 페이지', '가맹 API 인라인·리다이렉트 prepare와 업체관리 채널 설정에 맞춰 적용됩니다', '카카오·네이버 등 간편결제는 기존처럼 리다이렉트입니다'],
        EN: ['Card checkout now follows the merchant channel — inline keeps our card form; redirect uses the acquirer hosted page', 'Applies to merchant API inline/redirect prepare and company channel settings', 'Kakao/Naver wallets stay redirect as before'],
        JP: ['カード決済を加盟連携方式で分岐 — インラインは従来のカード入力、リダイレクトは代行ホスト決済ページ', '加盟APIインライン・リダイレクトprepareと業者管理チャネル設定に従います', 'カカオ・ネイバー等のウォレットは従来どおりリダイレクトです'],
        CH: ['卡支付按商户对接方式分流 — 内联保留本站填卡，重定向走收单托管页', '适用于商户 API 内联/重定向 prepare 与商户管理渠道设置', 'Kakao/Naver 等钱包仍为重定向'],
        TH: ['แยกชำระบัตรตามช่องทางร้าน — อินไลน์กรอกบัตรที่เรา รีไดเรกต์ไปหน้าโฮสต์ของตัวแทน', 'ใช้กับ API inline/redirect prepare และการตั้งค่าช่องทางในจัดการร้าน', 'วอลเล็ต Kakao/Naver ยังเป็น redirect เหมือนเดิม']
      },
      howTo: {
        KO: [{ title: '설정', steps: ['업체관리 → 가맹 상세 → 가맹 API 연동 채널에서 인라인·리다이렉트 prepare 허용을 선택합니다', '리다이렉트만 쓰면 카드는 호스티드 페이지로, 인라인만 쓰면 기존 카드 입력창으로 갑니다', '둘 다 켜져 있으면 본사 결제로직설정의 URL 결제 기본방식(INLINE/REDIRECT)을 따릅니다'] }],
        EN: [{ title: 'Settings', steps: ['Company management → merchant → Merchant API integration channels: allow inline and/or redirect prepare', 'Redirect-only uses the hosted card page; inline-only keeps our card form', 'If both are on, HQ Payment orchestration URL default flow (INLINE/REDIRECT) applies'] }],
        JP: [{ title: '設定', steps: ['業者管理 → 加盟詳細 → 加盟API連携チャネルでインライン・リダイレクトprepare許可を選びます', 'リダイレクトのみならホストカード、インラインのみなら従来のカード入力です', '両方ONなら本社決済ロジック設定のURL決済既定方式に従います'] }],
        CH: [{ title: '设置', steps: ['商户管理 → 商户详情 → 商户 API 对接渠道中选择内联/重定向 prepare', '仅重定向则走托管卡页；仅内联则保留本站填卡', '两者都开时跟随总部支付逻辑的 URL 默认方式'] }],
        TH: [{ title: 'การตั้งค่า', steps: ['จัดการร้าน → รายละเอียดร้าน → ช่อง Merchant API เลือกอนุญาต inline/redirect prepare', 'redirect อย่างเดียวใช้หน้าโฮสต์ / inline อย่างเดียวใช้ฟอร์มบัตรเดิม', 'เปิดทั้งคู่จะตามค่าเริ่มต้น URL ของ HQ Payment orchestration'] }]
      }
    },
    {
      version: '9.16', kind: 'minor', date: '2026-12-21',
      items: {
        KO: ['카드 결제를 대행사 공식 payin 확정 방식으로 맞춰 3DS 후 checkout.tazapay.com/3ds-callback 에 멈추던 문제를 고쳤습니다', '인증이 끝나면 우리 결제창으로 돌아와 승인 여부를 확인합니다', '이전 Incomplete 건은 새 결제로 다시 시도해 주세요'],
        EN: ['Card pay now follows the official payin confirm flow so checkout.tazapay.com/3ds-callback no longer hangs after 3DS', 'After authentication you return to our payment page to confirm approval', 'Retry Incomplete payments as a new checkout'],
        JP: ['カード決済を代行公式のpayin確定方式に合わせ、3DS後にcheckout.tazapay.com/3ds-callbackで止まる問題を修正しました', '認証後は決済画面へ戻り承認可否を確認します', 'Incompleteのままの取引は新規決済でやり直してください'],
        CH: ['卡支付改为官方 payin 确认流程，修复 3DS 后停在 checkout.tazapay.com/3ds-callback 的问题', '认证结束后回到支付页确认是否批准', '已为 Incomplete 的交易请重新发起支付'],
        TH: ['ปรับการชำระบัตรให้ตาม flow payin ยืนยันทางการ แก้ค้างที่ checkout.tazapay.com/3ds-callback หลัง 3DS', 'หลังยืนยันจะกลับหน้าชำระเพื่อตรวจอนุมัติ', 'รายการ Incomplete ให้เริ่มชำระใหม่']
      }
    },
    {
      version: '9.15', kind: 'minor', date: '2026-12-21',
      items: {
        KO: ['카드 3DS를 화면 안 iframe이 아니라 전체 페이지로 진행해 인증이 끝까지 완료되도록 했습니다', '인증 후 결제창으로 돌아오면 승인 여부를 다시 확인합니다', '이전에 Incomplete로 남은 건은 새 결제로 다시 시도해 주세요'],
        EN: ['Card 3DS now runs as a full-page flow instead of an in-page iframe so authentication can finish', 'After return to the payment page, approval status is checked again', 'Retry Incomplete payments as a new checkout'],
        JP: ['カード3DSを画面内iframeではなく全ページ遷移で進め、認証が完了するようにしました', '認証後に決済画面へ戻ると承認可否を再確認します', 'Incompleteのままの取引は新規決済でやり直してください'],
        CH: ['银行卡 3DS 改为整页跳转（不再用页内 iframe），以便认证完成', '回到支付页后会再次确认是否批准', '已为 Incomplete 的交易请重新发起支付'],
        TH: ['ทำ 3DS แบบเต็มหน้า ไม่ใช้ iframe ในหน้า เพื่อให้ยืนยันจบได้', 'เมื่อกลับมาหน้าชำระจะตรวจสถานะอนุมัติอีกครั้ง', 'รายการ Incomplete ให้เริ่มชำระใหม่']
      }
    },
    {
      version: '9.14', kind: 'minor', date: '2026-12-21',
      items: {
        KO: ['카드 3DS 인증 후 대행사에 Incomplete·전산에 요청만 남던 문제를 고쳤습니다', '은행 인증 복귀는 대행사 콜백을 거치도록 해 승인 결과가 반영됩니다', '이미 Incomplete로 남은 건은 새 결제로 다시 시도해 주세요'],
        EN: ['Fixed card 3DS ending as Incomplete at the acquirer while ICOPAY stayed pending', 'Bank authentication now returns through the acquirer callback so approval can complete', 'Retry Incomplete payments as a new checkout'],
        JP: ['カード3DS後に代行でIncomplete・当社で依頼のまま残る問題を修正しました', '銀行認証の復帰を代行コールバック経由にし承認結果が反映されます', 'Incompleteのままの取引は新規決済でやり直してください'],
        CH: ['已修复 3DS 后在收单侧为 Incomplete、本系统一直为“请求”的问题', '银行认证回跳经收单回调，以便写入批准结果', '已为 Incomplete 的交易请重新发起支付'],
        TH: ['แก้ปัญหาหลัง 3DS แล้วค้าง Incomplete ที่ตัวแทนและสถานะ “ขอ” ในระบบ', 'การกลับจากยืนยันธนาคารผ่าน callback ของตัวแทนเพื่อให้อนุมัติสะท้อน', 'รายการ Incomplete ให้เริ่มชำระใหม่']
      }
    },
    {
      version: '9.13', kind: 'minor', date: '2026-12-21',
      items: {
        KO: ['카드 추가인증(3DS) 후 로딩만 이어지던 문제를 고쳤습니다', '라이브 결제 복귀 주소를 운영 환경에 맞게 맞추고, 인증 후 결제 상태를 다시 확인합니다', '인증이 끝나지 않은 건은 성공으로 표시하지 않습니다'],
        EN: ['Fixed the issue where card authentication kept loading after 3DS', 'Live return URLs now match the production environment, and payment status is checked again after authentication', 'Incomplete authentication is no longer shown as successful'],
        JP: ['カード追加認証(3DS)後に読み込みだけが続く問題を修正しました', '本番の復帰URLを運用環境に合わせ、認証後に決済状態を再確認します', '認証が終わっていない取引は成功と表示しません'],
        CH: ['已修复银行卡额外验证(3DS)后一直停留在加载的问题', '正式环境回跳地址已按运营环境校正，验证后会再次确认支付状态', '未完成验证的交易不再显示为成功'],
        TH: ['แก้ปัญหาหน้าจอหมุนค้างหลังยืนยันบัตร 3DS', 'ปรับ URL กลับของไลฟ์ให้ตรงสภาพแวดล้อมจริง และตรวจสถานะชำระเงินอีกครั้งหลังยืนยัน', 'รายการที่ยืนยันไม่จบจะไม่แสดงเป็นสำเร็จ']
      }
    },
    {
      version: '9.12', kind: 'minor', date: '2026-12-12',
      items: {
        KO: ['결제가 아직 완료되지 않은 건은 성공으로 저장하지 않습니다', '미완료·추가인증 대기 상태는 대기로 두고, 잘못 성공으로 남은 건은 대기로 되돌립니다', '승인 시각은 태국 표준시로 저장합니다'],
        EN: ['A payment that is not completed is no longer saved as successful', 'Incomplete or additional-action states stay pending, and a false success is returned to pending', 'Approval time is stored in Thailand standard time'],
        JP: ['まだ完了していない決済は成功として保存しません', '未完了や追加認証待ちは待機のままにし、誤って成功になった件は待機へ戻します', '承認時刻はタイ標準時で保存します'],
        CH: ['尚未完成的支付不再保存为成功', '未完成或等待额外验证的状态保持待处理，误标为成功的记录会恢复为待处理', '批准时间按泰国标准时间保存'],
        TH: ['รายการที่ยังชำระไม่เสร็จจะไม่ถูกบันทึกเป็นสำเร็จ', 'สถานะยังไม่เสร็จหรือรอการยืนยันเพิ่มจะคงเป็นรอดำเนินการ และรายการที่ถูกทำเป็นสำเร็จโดยผิดจะกลับเป็นรอดำเนินการ', 'เวลาอนุมัติบันทึกเป็นเวลามาตรฐานไทย']
      }
    },
    {
      version: '9.11', kind: 'minor', date: '2026-12-12',
      items: {
        KO: ['총판의 기본 결제한도는 여러 기준 화폐를 유지한 채 총판 기본값으로 둡니다', '한도 기준통화는 총판 기본값으로 고르며, 체크된 통화 중 맨 앞 통화로 고정하지 않습니다', '가맹점의 한도 기준통화 기본은 총판설정 따름이고, 직접선택하면 가맹이 고른 통화가 우선합니다', '결제 시 한도는 적용된 기준통화로 환산해 비교하며, 통화를 바꿔도 기존 한도 금액은 자동 환산하지 않습니다'],
        EN: ['Distributor payment limits stay as the distributor default while multiple base currencies remain', 'The limit base currency is the distributor default and is no longer fixed to the first checked currency', 'A merchant limit currency follows the distributor by default, and a currency chosen by the merchant takes priority', 'Payment limits are compared after conversion into the applied base currency, and changing the currency does not convert existing limit amounts'],
        JP: ['総販の基本決済限度は複数の基準通貨を維持したまま総販の既定値とします', '限度の基準通貨は総販の既定値として選び、チェックした通貨の先頭には固定しません', '加盟店の限度基準通貨の既定は総販設定に従い、直接選択した場合は加盟店が選んだ通貨が優先されます', '決済時の限度は適用された基準通貨へ換算して比較し、通貨を変えても既存の限度額は自動換算しません'],
        CH: ['总代理默认支付限额在保留多种基准货币的同时作为总代理默认值', '限额基准货币作为总代理默认值选择，不再固定为已勾选货币中的第一种', '商户限额基准货币默认跟随总代理设置，直接选择时以商户所选货币为准', '支付时按已应用的基准货币换算后比较限额，更改货币时不会自动换算现有限额金额'],
        TH: ['วงเงินชำระเริ่มต้นของตัวแทนหลักคงเป็นค่าเริ่มต้นของตัวแทนหลัก โดยยังใช้สกุลเงินหลักได้หลายสกุล', 'สกุลเงินฐานของวงเงินเลือกเป็นค่าเริ่มต้นของตัวแทนหลัก และไม่ตรึงเป็นสกุลแรกที่เลือก', 'สกุลเงินฐานของวงเงินร้านค้ามีค่าเริ่มต้นตามตัวแทนหลัก และสกุลที่ร้านค้าเลือกเองจะมีผลก่อน', 'เมื่อชำระเงินจะเทียบวงเงินหลังแปลงเป็นสกุลเงินฐานที่ใช้ และการเปลี่ยนสกุลเงินจะไม่แปลงจำนวนวงเงินเดิมโดยอัตโนมัติ']
      },
      howTo: {
        KO: [{ title: '설정 위치', steps: ['업체관리 → 업체관리에서 총판 상세의 기본 결제한도 설정에서 한도 기준통화를 고릅니다', '가맹점 상세의 기본 결제한도 설정에서 총판설정 따름 또는 직접선택을 고르고 저장합니다'] }],
        EN: [{ title: 'Where to set', steps: ['Under Company management → Company management, choose the limit base currency in the distributor default payment limit settings', 'In the merchant default payment limit settings, choose follow distributor or direct selection and save'] }],
        JP: [{ title: '設定場所', steps: ['事業者管理 → 事業者管理で総販詳細の基本決済限度設定から限度の基準通貨を選びます', '加盟店詳細の基本決済限度設定で総販設定に従うか直接選択を選び、保存します'] }],
        CH: [{ title: '设置位置', steps: ['在商户管理 → 商户管理中，于总代理详情的默认支付限额设置选择限额基准货币', '在商户详情的默认支付限额设置中选择跟随总代理或直接选择并保存'] }],
        TH: [{ title: 'ตำแหน่งที่ตั้งค่า', steps: ['ที่จัดการร้านค้า → จัดการร้านค้า เลือกสกุลเงินฐานของวงเงินในการตั้งค่าวงเงินชำระเริ่มต้นของตัวแทนหลัก', 'ในการตั้งค่าวงเงินชำระเริ่มต้นของร้านค้า เลือกตามตัวแทนหลักหรือเลือกเองแล้วบันทึก'] }]
      }
    },
    {
      version: '9.10', kind: 'minor', date: '2026-12-12',
      items: {
        KO: ['본사는 기준 화폐를 최대 6가지까지 지정할 수 있습니다', '총판은 상위 본사가 지정한 기준 화폐 중에서 최대 6개까지 선택할 수 있습니다', '가맹점은 상위 조직의 기준 화폐 중 1가지를 선택합니다'],
        EN: ['A head office can set up to 6 base currencies', 'A distributor can select up to 6 currencies from those set by the parent head office', 'A merchant selects one base currency from the parent organization'],
        JP: ['本社は基準通貨を最大6つまで指定できます', '総販は上位本社が指定した基準通貨から最大6つまで選択できます', '加盟店は上位組織の基準通貨から1つを選択します'],
        CH: ['总部最多可指定 6 种基准货币', '总经销可从上级总部指定的基准货币中最多选择 6 种', '商户从上级组织的基准货币中选择一种'],
        TH: ['สำนักงานใหญ่กำหนดสกุลเงินหลักได้สูงสุด 6 สกุล', 'ตัวแทนหลักเลือกสกุลเงินได้สูงสุด 6 สกุลจากที่สำนักงานใหญ่ต้นสังกัดกำหนด', 'ร้านค้าเลือกสกุลเงินหลักหนึ่งสกุลจากองค์กรต้นสังกัด']
      },
      howTo: {
        KO: [{ title: '확인 위치', steps: ['업체관리 → 업체등록에서 본사 기준 화폐 1부터 6까지 지정합니다', '업체관리 → 업체관리에서 본사 기준 화폐와 총판 기준 화폐를 확인하고 저장합니다'] }],
        EN: [{ title: 'Where to check', steps: ['Under Company management → Register company, set head office base currencies 1 through 6', 'Under Company management → Company management, review and save head office and distributor base currencies'] }],
        JP: [{ title: '確認場所', steps: ['事業者管理 → 事業者登録で本社の基準通貨1から6まで指定します', '事業者管理 → 事業者管理で本社と総販の基準通貨を確認して保存します'] }],
        CH: [{ title: '查看位置', steps: ['在商户管理 → 商户登记中指定总部基准货币 1 至 6', '在商户管理 → 商户管理中确认并保存总部和总经销基准货币'] }],
        TH: [{ title: 'ตำแหน่งที่ตรวจสอบ', steps: ['ที่จัดการร้านค้า → ลงทะเบียนร้านค้า กำหนดสกุลเงินหลักของสำนักงานใหญ่ 1 ถึง 6', 'ที่จัดการร้านค้า → จัดการร้านค้า ตรวจสอบและบันทึกสกุลเงินหลักของสำนักงานใหญ่และตัวแทนหลัก'] }]
      }
    },
    {
      version: '9.09', kind: 'minor', date: '2026-12-12',
      items: {
        KO: ['매입사거래개요를 어제의 운영 KPI 바로 아래로 옮겼습니다', '날짜마다 성공과 기타 건수를 나누어 보여 주고, 오른쪽에는 총합계의 성공과 기타를 표시합니다', '맨 위 행은 합계이며, 오늘은 오늘과 월-일로 표시합니다'],
        EN: ['The acquirer transaction overview now sits directly below yesterday’s operating KPI', 'Each date shows success and other counts, and the right side shows success and other for the grand total', 'The first row is the total, and today is shown as today plus month and day'],
        JP: ['買収会社取引概要を昨日の運用KPIの直下へ移しました', '日付ごとに成功とその他の件数を分けて表示し、右側に総合計の成功とその他を表示します', '先頭行は合計で、今日は今日と月日で表示します'],
        CH: ['收单交易概要已移到昨日运营 KPI 正下方', '每个日期分别显示成功和其他笔数，右侧显示总计的成功和其他', '第一行是合计，今天显示为今天加月日'],
        TH: ['ย้ายภาพรวมรายการผู้รับชำระไปไว้ใต้ KPI การดำเนินงานของเมื่อวาน', 'แต่ละวันแสดงจำนวนสำเร็จและอื่น ๆ แยกกัน และด้านขวาแสดงจำนวนสำเร็จและอื่น ๆ ของยอดรวม', 'แถวแรกคือยอดรวม และวันนี้แสดงเป็นวันนี้พร้อมเดือนและวัน']
      }
    },
    {
      version: '9.08', kind: 'minor', date: '2026-12-12',
      items: {
        KO: ['매입사거래개요는 오늘을 맨 앞에 두고 최근 7일 거래건수를 보여 줍니다', '날짜별 맨 위에는 총합이 있고, 거래가 있는 매입사만 거래가 많은 순서로 표시합니다', '표에는 칸 구분선이 있고, 카드 아래 가로 스크롤은 표시하지 않습니다'],
        EN: ['The acquirer transaction overview shows the latest 7 days, with today first', 'Each date starts with a total, and only acquirers with transactions appear, ordered by the highest count', 'The table has cell borders, and the card does not show a horizontal scrollbar'],
        JP: ['買収会社取引概要は今日を先頭に、直近7日の取引件数を表示します', '日付ごとの先頭に合計があり、取引がある買収会社だけを件数の多い順に表示します', '表にはマスの区切り線があり、カード下の横スクロールは表示しません'],
        CH: ['收单交易概要以今天为第一列，显示最近 7 天的交易笔数', '每个日期上方显示总计，仅显示有交易的收单方，并按笔数从多到少排列', '表格有单元格分隔线，卡片下方不显示横向滚动条'],
        TH: ['ภาพรวมรายการผู้รับชำระแสดงจำนวนรายการ 7 วันล่าสุด โดยเริ่มที่วันนี้', 'แต่ละวันมียอดรวมไว้ด้านบน และแสดงเฉพาะผู้รับชำระที่มีรายการ เรียงจากจำนวนมากไปน้อย', 'ตารางมีเส้นแบ่งช่อง และไม่แสดงแถบเลื่อนแนวนอนใต้การ์ด']
      }
    },
    {
      version: '9.07', kind: 'minor', date: '2026-12-11',
      items: {
        KO: ['차단 대기 고객의 마지막 결제 안내를 짧게 바꾸고, 결제창에서 선택한 언어로 표시합니다', '차단관리 설정에서 마지막 결제 안내 사용 여부를 고를 수 있습니다. 기본은 미사용입니다', '가맹점의 리스트 및 차단 사전필터트리거에서 차단알림 설정을 본사설정 따름, 미사용, 사용으로 고를 수 있습니다', '결제내역은 처음 열 때 당일만 조회하고, 한 번에 300건을 표시합니다', '메인 화면에 계약대행사별 최근 3일 거래건수를 보여 주는 매입사거래개요를 추가했습니다', '메인 거래 집계는 결제내역과 같은 운영일 경계로 맞췄습니다'],
        EN: ['The final-payment notice for a waiting customer is shorter and follows the language selected on the payment window', 'Block management settings can turn the final-payment notice on or off. The default is unused', 'Each merchant can set the block notice to follow headquarters, unused, or used on the list and block presale-filter trigger', 'Payment history opens on today only and shows 300 rows at a time', 'The home screen adds an acquirer transaction overview with the last 3 days of counts by contract acquirer', 'Home transaction totals now use the same operational day boundary as payment history'],
        JP: ['ブロック待機顧客の最終決済案内を短くし、決済画面で選んだ言語で表示します', 'ブロック管理設定で最終決済案内の使用有無を選べます。初期値は未使用です', '加盟店のリストおよびブロック事前フィルタトリガーで、ブロック通知を本社設定に従う・未使用・使用から選べます', '決済履歴は初回表示で当日のみを照会し、一度に300件を表示します', 'メイン画面に契約代行会社別の直近3日の取引件数を示す買収会社取引概要を追加しました', 'メインの取引集計は決済履歴と同じ運用日の境界に合わせました'],
        CH: ['拦截待登记客户的最终支付提示已缩短，并按支付窗口所选语言显示', '拦截管理设置可选择是否启用最终支付提示，默认为未使用', '商户的名单及拦截预过滤触发可将拦截提示设为遵循总部设置、未使用或使用', '支付明细首次打开时只查询当天，并一次显示 300 条', '主页新增按合同收单方汇总最近 3 天交易笔数的收单交易概要', '主页交易汇总改为与支付明细相同的运营日边界'],
        TH: ['ข้อความการชำระครั้งสุดท้ายของลูกค้าที่รอการบล็อกสั้นลง และแสดงตามภาษาที่เลือกในหน้าชำระเงิน', 'ตั้งค่าจัดการการบล็อกเลือกได้ว่าจะใช้ข้อความการชำระครั้งสุดท้ายหรือไม่ ค่าเริ่มต้นคือไม่ใช้', 'ทริกเกอร์ตัวกรองล่วงหน้ารายการและการบล็อกของร้านตั้งการแจ้งบล็อกเป็นตามสำนักงานใหญ่ ไม่ใช้ หรือใช้ได้', 'ประวัติการชำระเงินเปิดครั้งแรกจะค้นเฉพาะวันนี้ และแสดงครั้งละ 300 รายการ', 'หน้าหลักเพิ่มภาพรวมรายการผู้รับชำระที่สรุปจำนวนรายการ 3 วันล่าสุดตามผู้รับชำระตามสัญญา', 'ยอดรายการหน้าหลักใช้ขอบเขตวันทำการเดียวกับประวัติการชำระเงิน']
      },
      howTo: {
        KO: [{ title: '차단알림', steps: ['본사정책 → 수수료·리스크 → 리스크의 차단관리 설정에서 차단알림 설정을 사용 또는 미사용으로 저장합니다', '업체관리 → 업체관리의 리스트 및 차단 사전필터트리거에서 차단알림 설정을 고른 뒤 저장합니다'] }],
        EN: [{ title: 'Block notice', steps: ['Open HQ policy → Fees and risk → Risk, then save the block notice setting on Block management settings', 'Open Company management → Company management, choose the block notice setting on the list and block presale-filter trigger, then save'] }],
        JP: [{ title: 'ブロック通知', steps: ['本社ポリシー → 手数料・リスク → リスクのブロック管理設定でブロック通知設定を使用または未使用として保存します', '業者管理 → 業者管理のリストおよびブロック事前フィルタトリガーでブロック通知設定を選び、保存します'] }],
        CH: [{ title: '拦截提示', steps: ['打开总部政策 → 手续费·风险 → 风险，在拦截管理设置中将拦截提示保存为使用或未使用', '打开企业管理 → 企业管理，在名单及拦截预过滤触发中选择拦截提示设置后保存'] }],
        TH: [{ title: 'การแจ้งบล็อก', steps: ['เปิดนโยบายสำนักงานใหญ่ → ค่าธรรมเนียมและความเสี่ยง → ความเสี่ยง แล้วบันทึกการแจ้งบล็อกในการตั้งค่าจัดการการบล็อกเป็นใช้หรือไม่ใช้', 'เปิดจัดการบริษัท → จัดการบริษัท เลือกการแจ้งบล็อกในทริกเกอร์ตัวกรองล่วงหน้ารายการและการบล็อก แล้วบันทึก'] }]
      }
    },
    {
      version: '9.06', kind: 'minor', date: '2026-12-11',
      items: {
        KO: ['리스크설정 카드 하단에 리스크설정 저장을 추가했습니다', '차단관리는 바로 등록하지 않고 차단 대기자에 먼저 올리며, 관리자 등록 또는 보류 후 재발생 시 등록합니다', '차단 대기 고객이 결제하면 최종 결제 안내를 먼저 보여 주고, 다시 결제를 누르면 기존 결제가 진행됩니다'],
        EN: ['A Save risk settings button is added at the bottom of the risk settings card', 'Block management now places matching customers on the waiting list first. Registration happens when an administrator registers them, or automatically if the same customer occurs again after hold', 'A waiting customer sees a final-payment notice first, and the existing payment continues when Pay is pressed again'],
        JP: ['リスク設定カードの下部にリスク設定の保存を追加しました', 'ブロック管理はすぐに登録せず、先にブロック待機者へ入れます。管理者の登録、または保留後の再発生で登録します', 'ブロック待機の顧客が決済すると最終決済の案内を先に表示し、再度決済を押すと既存の決済が進みます'],
        CH: ['在风险设置卡片底部增加了保存风险设置', '拦截管理不再立即登记，而是先进入拦截待登记。管理员登记，或暂缓后同一客户再次出现时登记', '拦截待登记客户支付时先显示最终支付提示，再次点击支付后继续原有支付'],
        TH: ['เพิ่มปุ่มบันทึกการตั้งค่าความเสี่ยงไว้ด้านล่างการ์ดตั้งค่าความเสี่ยง', 'จัดการการบล็อกจะไม่ลงทะเบียนทันที แต่ใส่รายชื่อรอก่อน การลงทะเบียนเกิดเมื่อผู้ดูแลลงทะเบียน หรือเมื่อลูกค้าคนเดิมอีกครั้งหลังพักไว้', 'ลูกค้าที่รอการบล็อกจะเห็นข้อความการชำระเงินครั้งสุดท้ายก่อน และเมื่อกดชำระเงินอีกครั้ง การชำระเงินเดิมจะดำเนินต่อ']
      },
      howTo: {
        KO: [{ title: '차단 대기자', steps: ['운영관리 → 차단관리에서 위쪽 차단 대기자를 확인합니다', '등록을 누르면 아래 목록으로 이동하고, 보류를 누르면 대기 목록에 남습니다'] }],
        EN: [{ title: 'Block waiting list', steps: ['Open Operations → Block management and review the waiting list above', 'Register moves the customer to the list below. Hold keeps the customer on the waiting list'] }],
        JP: [{ title: 'ブロック待機者', steps: ['運用管理 → ブロック管理で上のブロック待機者を確認します', '登録を押すと下の一覧へ移り、保留を押すと待機一覧に残ります'] }],
        CH: [{ title: '拦截待登记', steps: ['打开运营管理 → 拦截管理并查看上方的拦截待登记', '点击登记会移到下方列表，点击暂缓会留在等待列表'] }],
        TH: [{ title: 'รายชื่อรอการบล็อก', steps: ['เปิดการปฏิบัติการ → จัดการการบล็อก แล้วดูรายชื่อรอด้านบน', 'กดลงทะเบียนเพื่อย้ายไปรายการด้านล่าง และกดพักไว้เพื่อคงอยู่ในรายการรอ'] }]
      }
    },
    {
      version: '9.05', kind: 'minor', date: '2026-12-11',
      items: {
        KO: ['운영관리 카드관리 아래 메뉴 이름을 차단관리로 바꿨습니다'],
        EN: ['The menu under Card management in Operations is now named Block management'],
        JP: ['運用管理のカード管理の下のメニュー名をブロック管理に変更しました'],
        CH: ['运营管理卡片管理下方的菜单名称改为拦截管理'],
        TH: ['เปลี่ยนชื่อเมนูใต้การจัดการบัตรในการปฏิบัติการเป็นจัดการการบล็อก']
      },
      howTo: {
        KO: [{ title: '차단관리', steps: ['운영관리 → 차단관리에서 등록 목록을 확인합니다'] }],
        EN: [{ title: 'Block management', steps: ['Open Operations → Block management and review the registered list'] }],
        JP: [{ title: 'ブロック管理', steps: ['運用管理 → ブロック管理で登録一覧を確認します'] }],
        CH: [{ title: '拦截管理', steps: ['打开运营管理 → 拦截管理并查看登记列表'] }],
        TH: [{ title: 'จัดการการบล็อก', steps: ['เปิดการปฏิบัติการ → จัดการการบล็อก แล้วตรวจรายการที่ลงทะเบียน'] }]
      }
    },
    {
      version: '9.04', kind: 'minor', date: '2026-12-11',
      items: {
        KO: ['KSNET 실패 사유를 결제창 진행과 거래조회 결과로 나누어 표시합니다', '운영관리 카드관리 아래에 차단고객을 추가하고, 이름과 이메일이 같으며 카드번호가 없는 반복 실패 고객을 등록합니다', '본사정책 수수료·리스크 리스크에 차단 고객 설정 카드를 추가했습니다'],
        EN: ['KSNET failure reasons now show the payment-window step and the transaction inquiry result', 'Blocked customers is added under Card management, and repeated failures with the same name and email and no card number are registered', 'A Blocked customer settings card is added to HQ policy Fees and risk, Risk'],
        JP: ['KSNETの失敗理由を決済画面の進行と取引照会結果に分けて表示します', '運用管理のカード管理の下にブロック顧客を追加し、氏名とメールが同じでカード番号がない繰り返し失敗の顧客を登録します', '本社ポリシーの手数料・リスクの画面にブロック顧客設定カードを追加しました'],
        CH: ['KSNET 失败原因按支付窗口进度和交易查询结果分别显示', '在运营管理的卡片管理下方增加拦截客户，并登记姓名和邮箱相同且没有卡号的重复失败客户', '在总部政策手续费与风险的风险页增加拦截客户设置卡片'],
        TH: ['เหตุผลความล้มเหลวของ KSNET แสดงตามขั้นตอนหน้าต่างชำระเงินและผลตรวจสอบรายการ', 'เพิ่มลูกค้าที่ถูกบล็อกไว้ใต้การจัดการบัตร และลงทะเบียนลูกค้าที่ชื่อและอีเมลเดียวกันและไม่มีหมายเลขบัตรเมื่อล้มเหลวซ้ำ', 'เพิ่มการ์ดตั้งค่าลูกค้าที่ถูกบล็อกในนโยบายสำนักงานใหญ่ ค่าธรรมเนียมและความเสี่ยง หน้าความเสี่ยง']
      },
      howTo: {
        KO: [{ title: '차단고객', steps: ['운영관리 → 차단고객에서 등록 목록을 확인합니다', '본사정책 → 수수료·리스크 → 리스크에서 차단 고객 설정을 저장합니다'] }],
        EN: [{ title: 'Blocked customers', steps: ['Open Operations → Blocked customers and review the registered list', 'Save Blocked customer settings in HQ policy → Fees & risk → Risk'] }],
        JP: [{ title: 'ブロック顧客', steps: ['運用管理 → ブロック顧客で登録一覧を確認します', '本社ポリシー → 手数料・リスク → リスクでブロック顧客設定を保存します'] }],
        CH: [{ title: '拦截客户', steps: ['打开运营管理 → 拦截客户并查看登记列表', '在总部政策 → 手续费与风险 → 风险中保存拦截客户设置'] }],
        TH: [{ title: 'ลูกค้าที่ถูกบล็อก', steps: ['เปิดการปฏิบัติการ → ลูกค้าที่ถูกบล็อก แล้วตรวจรายการที่ลงทะเบียน', 'บันทึกการตั้งค่าลูกค้าที่ถูกบล็อกที่นโยบายสำนักงานใหญ่ → ค่าธรรมเนียมและความเสี่ยง → ความเสี่ยง'] }]
      }
    },
    {
      version: '9.03', kind: 'minor', date: '2026-12-11',
      items: {
        KO: ['결제내역의 엑셀다운로드와 모두다운로드는 검색 조건만 서버로 보내 파일을 만듭니다', '한달치처럼 건수가 많은 다운로드는 브라우저가 전체 행을 다시 만들지 않고, 화면 버튼 계산도 생략해 가볍게 받습니다'],
        EN: ['Excel download and Download all on payment history send only the search conditions, and the server builds the file', 'Large downloads such as one month no longer rebuild every row in the browser, and skip on-screen action checks so the file arrives lightly'],
        JP: ['決済履歴のExcel取得とすべて取得は検索条件だけをサーバーへ送り、ファイルを作ります', '1か月分のように件数が多い取得では、ブラウザが全行を作り直さず、画面ボタンの計算も省略して軽く受け取ります'],
        CH: ['支付记录的 Excel 下载和全部下载只把搜索条件发给服务器并生成文件', '一个月等大量下载时，浏览器不再重建全部行，并省略画面按钮计算，下载更轻'],
        TH: ['ดาวน์โหลด Excel และดาวน์โหลดทั้งหมดของประวัติการชำระเงินส่งเฉพาะเงื่อนไขค้นหาไปยังเซิร์ฟเวอร์เพื่อสร้างไฟล์', 'การดาวน์โหลดจำนวนมาก เช่น หนึ่งเดือน จะไม่สร้างทุกแถวใหม่ในเบราว์เซอร์ และข้ามการคำนวณปุ่มบนหน้าจอ จึงดาวน์โหลดได้เบาลง']
      },
      howTo: {
        KO: [{ title: '결제내역 엑셀', steps: ['결제관리 → 결제내역에서 기간을 정하고 [검색]을 누릅니다', '현재 페이지는 [엑셀다운로드], 검색 조건 전체는 [모두다운로드]로 받습니다'] }],
        EN: [{ title: 'Payment history Excel', steps: ['Open Payment management → Payment history, set the period, and click [Search]', 'Use [Excel download] for the current page, and [Download all] for every row of the search'] }],
        JP: [{ title: '決済履歴のExcel', steps: ['決済管理 → 決済履歴で期間を指定し、[検索]を押します', '現在のページは[Excel取得]、検索条件の全体は[すべて取得]で受け取ります'] }],
        CH: [{ title: '支付记录 Excel', steps: ['打开支付管理 → 支付记录，设定期间后点击[搜索]', '当前页用[Excel下载]，搜索条件的全部记录用[全部下载]'] }],
        TH: [{ title: 'Excel ประวัติการชำระเงิน', steps: ['เปิดการจัดการชำระเงิน → ประวัติการชำระเงิน กำหนดช่วงเวลา แล้วกด [ค้นหา]', 'หน้าปัจจุบันใช้ [ดาวน์โหลด Excel] และรายการทั้งหมดตามเงื่อนไขค้นหาใช้ [ดาวน์โหลดทั้งหมด]'] }]
      }
    },
    {
      version: '9.02', kind: 'minor', date: '2026-12-11',
      items: {
        KO: ['업체이동내역의 상태는 이동 또는 완료로 표시하고, 복원 열은 복원요청 또는 복원완료로 표시합니다', '업체관리에서 이동한 가맹점 아이콘은 파란색 파스텔, 복원한 가맹점 아이콘은 빨강색 파스텔로 표시합니다'],
        EN: ['Company move history shows status as Moved or Complete, and the restore column as Request restore or Restore complete', 'In company management, a moved merchant icon is pastel blue and a restored merchant icon is pastel red'],
        JP: ['事業者移動履歴の状態は移動または完了と表示し、復元列は復元依頼または復元完了と表示します', '加盟店管理では、移動した加盟店のアイコンを青のパステル、復元した加盟店のアイコンを赤のパステルで表示します'],
        CH: ['企业移动记录的状态显示为已移动或完成，恢复列显示为请求恢复或恢复完成', '商户管理中，已移动商户图标为蓝色粉彩，已恢复商户图标为红色粉彩'],
        TH: ['ประวัติการย้ายบริษัทแสดงสถานะเป็นย้ายแล้วหรือเสร็จสิ้น และคอลัมน์กู้คืนเป็นขอกู้คืนหรือกู้คืนเสร็จแล้ว', 'ในการจัดการร้านค้า ไอคอนร้านค้าที่ย้ายเป็นสีฟ้าพาสเทล และไอคอนร้านค้าที่กู้คืนเป็นสีแดงพาสเทล']
      },
      howTo: {
        KO: [{ title: '이동·복원 표시', steps: ['업체관리 → 업체이동내역에서 상태는 이동 또는 완료, 복원 열은 복원요청 또는 복원완료인지 확인합니다', '업체관리 → 업체관리에서 이동한 가맹점 아이콘은 파란색 파스텔, 복원한 가맹점 아이콘은 빨강색 파스텔입니다'] }],
        EN: [{ title: 'Move and restore marks', steps: ['Open Company management → Company move history and check that status is Moved or Complete, and the restore column is Request restore or Restore complete', 'In Company management → Company management, a moved merchant icon is pastel blue and a restored merchant icon is pastel red'] }],
        JP: [{ title: '移動・復元の表示', steps: ['加盟店管理 → 事業者移動履歴で、状態は移動または完了、復元列は復元依頼または復元完了かを確認します', '加盟店管理 → 加盟店管理で、移動した加盟店のアイコンは青のパステル、復元した加盟店のアイコンは赤のパステルです'] }],
        CH: [{ title: '移动和恢复标记', steps: ['打开商户管理 → 企业移动记录，确认状态为已移动或完成，恢复列为请求恢复或恢复完成', '在商户管理 → 商户管理中，已移动商户图标为蓝色粉彩，已恢复商户图标为红色粉彩'] }],
        TH: [{ title: 'เครื่องหมายการย้ายและกู้คืน', steps: ['เปิดการจัดการร้านค้า → ประวัติการย้ายบริษัท แล้วดูว่าสถานะเป็นย้ายแล้วหรือเสร็จสิ้น และคอลัมน์กู้คืนเป็นขอกู้คืนหรือกู้คืนเสร็จแล้ว', 'ในการจัดการร้านค้า → การจัดการร้านค้า ไอคอนร้านค้าที่ย้ายเป็นสีฟ้าพาสเทล และไอคอนร้านค้าที่กู้คืนเป็นสีแดงพาสเทล'] }]
      }
    },
    {
      version: '9.01', kind: 'minor', date: '2026-12-11',
      items: {
        KO: ['이동 기록 화면 이름을 업체이동내역으로 바꿉니다', '업체이동내역에서 이동을 취소하면 이동 전 소속과 설정으로 되돌립니다', '이동 후 바꾼 설정은 복원할 때 버리고, 이동 전에 저장된 설정을 다시 적용합니다'],
        EN: ['The move history screen is named Company move history', 'Cancelling a move on Company move history returns the affiliation and settings from before the move', 'Settings changed after the move are discarded on restore, and the settings saved before the move are applied again'],
        JP: ['移動記録画面の名前を事業者移動履歴に変更します', '事業者移動履歴で移動を取り消すと、移動前の所属と設定に戻します', '移動後に変更した設定は復元時に捨て、移動前に保存した設定を再び適用します'],
        CH: ['移动记录页面名称改为企业移动记录', '在企业移动记录中取消移动时，恢复移动前的所属和设置', '恢复时忽略移动后更改的设置，并重新应用移动前保存的设置'],
        TH: ['เปลี่ยนชื่อหน้าบันทึกการย้ายเป็นประวัติการย้ายบริษัท', 'เมื่อยกเลิกการย้ายในประวัติการย้ายบริษัท จะคืนสังกัดและการตั้งค่าก่อนย้าย', 'การตั้งค่าที่เปลี่ยนหลังย้ายจะถูกทิ้งเมื่อกู้คืน และใช้การตั้งค่าที่บันทึกไว้ก่อนย้ายอีกครั้ง']
      },
      howTo: {
        KO: [{ title: '업체 이동 복원', steps: ['업체관리 → 업체이동내역에서 이동 기록을 조회합니다', '가장 최근 이동 행의 복원을 누릅니다', '복원 후 업체는 이동 전 상위 조직으로 돌아가고, 이동 후 바꾼 설정은 이동 전 값으로 돌아갑니다'] }],
        EN: [{ title: 'Restore a company move', steps: ['Open Company management → Company move history and search the move records', 'Click Restore on the most recent move row', 'After restore, the company returns to the parent from before the move, and settings changed after the move return to the pre-move values'] }],
        JP: [{ title: '事業者移動の復元', steps: ['加盟店管理 → 事業者移動履歴で移動記録を照会します', '最新の移動行の復元を押します', '復元後、事業者は移動前の上位組織に戻り、移動後に変更した設定は移動前の値に戻ります'] }],
        CH: [{ title: '恢复企业移动', steps: ['在商户管理 → 企业移动记录中查询移动记录', '点击最近一次移动行的恢复', '恢复后，企业回到移动前的上级组织，移动后更改的设置回到移动前的值'] }],
        TH: [{ title: 'กู้คืนการย้ายบริษัท', steps: ['เปิดการจัดการร้านค้า → ประวัติการย้ายบริษัท แล้วค้นหาบันทึกการย้าย', 'กดกู้คืนที่แถวการย้ายล่าสุด', 'หลังกู้คืน บริษัทจะกลับไปองค์กรแม่ก่อนย้าย และการตั้งค่าที่เปลี่ยนหลังย้ายจะกลับเป็นค่าก่อนย้าย'] }]
      }
    },
    {
      version: '9.00', kind: 'minor', date: '2026-12-11',
      items: {
        KO: ['결제내역에서 표시시간을 고르면 1줄 거래시간은 그대로 두고, 2줄만 선택한 나라 시간으로 바꿉니다', '업체 상세를 이어서 열 때 가맹점 기준 화폐 목록이 이전 상위 조직의 통화로 바뀌지 않게 합니다'],
        EN: ['Choosing a display time on payment history keeps the first transaction-time line and changes only the second line to the selected country time', 'Opening company details in sequence keeps the merchant currency list tied to the current parent'],
        JP: ['決済履歴で表示時間を選ぶと、1行目の取引時刻はそのままで、2行目だけ選んだ国の時刻に変わります', '事業者詳細を続けて開いても、加盟店の基準通貨一覧は現在の上位組織に合わせます'],
        CH: ['在支付记录中选择显示时间时，第一行交易时间保持不变，仅第二行改为所选国家时间', '连续打开公司详情时，商户基准货币列表保持对应当前上级组织'],
        TH: ['เมื่อเลือกเวลาที่แสดงในประวัติการชำระ บรรทัดแรกของเวลาธุรกรรมยังคงเดิม และเปลี่ยนเฉพาะบรรทัดที่สองเป็นเวลาของประเทศที่เลือก', 'เมื่อเปิดรายละเอียดบริษัทต่อเนื่อง รายการสกุลเงินหลักของร้านค้าจะยังตรงกับองค์กรแม่ปัจจุบัน']
      },
      howTo: {
        KO: [{ title: '확인 위치', steps: ['결제관리 → 결제내역에서 표시시간을 KR로 고른 뒤 검색합니다', '1줄은 기존 거래시간이고, 2줄은 KR 시간입니다', '업체관리 → 업체관리에서 총판을 연 다음 가맹점을 열면 기준 화폐는 그 가맹점 상위가 허용한 통화만 보입니다'] }],
        EN: [{ title: 'Where to check', steps: ['In Payment management → Payment history, choose KR as the display time and search', 'The first line stays the original transaction time, and the second line shows KR time', 'In Company management → Company management, open a distributor and then a merchant; base currency shows only currencies allowed by that merchant parent'] }],
        JP: [{ title: '確認場所', steps: ['決済管理 → 決済履歴で表示時間を KR にして検索します', '1行目は従来の取引時刻で、2行目は KR 時刻です', '加盟店管理 → 加盟店管理で総販を開いたあと加盟店を開くと、基準通貨はその加盟店の上位が許可した通貨だけ表示されます'] }],
        CH: [{ title: '查看位置', steps: ['在支付管理 → 支付记录中将显示时间选为 KR 后搜索', '第一行保持原交易时间，第二行显示 KR 时间', '在商户管理 → 商户管理中先打开总经销再打开商户时，基准货币只显示该商户上级允许的货币'] }],
        TH: [{ title: 'ตำแหน่งที่ตรวจ', steps: ['ในการจัดการชำระเงิน → ประวัติการชำระ เลือกเวลาที่แสดงเป็น KR แล้วค้นหา', 'บรรทัดแรกเป็นเวลาธุรกรรมเดิม และบรรทัดที่สองเป็นเวลา KR', 'ในการจัดการร้านค้า → การจัดการร้านค้า เปิดตัวแทนหลักแล้วเปิดร้านค้า สกุลเงินหลักจะแสดงเฉพาะที่องค์กรแม่ของร้านค้านั้นอนุญาต'] }]
      }
    },
    {
      version: '8.99', kind: 'minor', date: '2026-12-11',
      items: {
        KO: ['목록의 표시시간 선택란은 맨 위에 표시시간을 두고, 그 아래에 본사설정과 나라 시간을 둡니다', '표시시간과 본사설정은 화면 언어를 바꾸면 함께 바뀝니다'],
        EN: ['The display-time list shows Display time at the top, with HQ settings and country times below', 'Display time and HQ settings change when the screen language changes'],
        JP: ['一覧の表示時間は先頭に表示時間を置き、その下に本社設定と国の時刻を置きます', '表示時間と本社設定は画面言語を変えると一緒に変わります'],
        CH: ['列表的显示时间在顶部显示“显示时间”，下方为总部设置和国家时间', '更改画面语言时，显示时间和总部设置会一起切换'],
        TH: ['รายการเวลาที่แสดงจะแสดงเวลาที่แสดงไว้ด้านบน และมีการตั้งค่าสำนักงานใหญ่กับเวลาประเทศอยู่ด้านล่าง', 'เวลาที่แสดงและการตั้งค่าสำนักงานใหญ่จะเปลี่ยนตามภาษาของหน้าจอ']
      },
      howTo: {
        KO: [{ title: '확인 위치', steps: ['결제관리 → 결제내역 상단 오른쪽 새로고침 옆 선택란을 엽니다', '맨 위는 표시시간이고, 그 아래 본사설정이 기본입니다', '상단 JP·KR·EN·CH·TH로 언어를 바꾸면 표시시간과 본사설정 문구가 바뀝니다'] }],
        EN: [{ title: 'Where to check', steps: ['Open Payment management → Payment history and open the list next to Refresh at the top right', 'Display time is at the top, and HQ settings below it is the default', 'Change language with JP, KR, EN, CH, or TH to update Display time and HQ settings'] }],
        JP: [{ title: '確認場所', steps: ['決済管理 → 決済履歴の右上、更新の横の選択欄を開きます', '先頭は表示時間で、その下の本社設定が初期値です', '上部の JP・KR・EN・CH・TH で言語を変えると、表示時間と本社設定の文言が変わります'] }],
        CH: [{ title: '查看位置', steps: ['打开支付管理 → 支付记录，打开右上角刷新旁边的选择框', '顶部是显示时间，其下的总部设置为默认值', '用顶部 JP、KR、EN、CH、TH 切换语言后，显示时间和总部设置会更新'] }],
        TH: [{ title: 'ตำแหน่งที่ตรวจ', steps: ['เปิดการจัดการชำระเงิน → ประวัติการชำระ แล้วเปิดรายการข้างปุ่มรีเฟรชด้านขวาบน', 'ด้านบนคือเวลาที่แสดง และค่าเริ่มต้นคือการตั้งค่าสำนักงานใหญ่ด้านล่าง', 'เปลี่ยนภาษาด้วย JP, KR, EN, CH หรือ TH เพื่ออัปเดตเวลาที่แสดงและการตั้งค่าสำนักงานใหญ่'] }]
      }
    },
    {
      version: '8.98', kind: 'minor', date: '2026-12-11',
      items: {
        KO: ['가맹점을 다른 총판으로 옮기면 거래내역은 같은 가맹점 코드에 남습니다', '이동한 가맹점은 업체관리에서 업체코드 앞 아이콘이 청록색으로 표시됩니다', '이동 기록은 업체관리의 업체이동내역에 남습니다'],
        EN: ['Moving a merchant to another distributor keeps transaction history on the same merchant code', 'A moved merchant shows a teal icon before the company code in company management', 'Move records are kept in Company move history under company management'],
        JP: ['加盟店を別の総販へ移すと、取引履歴は同じ加盟店コードに残ります', '移動した加盟店は加盟店管理で事業者コード前のアイコンが青緑で表示されます', '移動記録は加盟店管理の事業者移動履歴に残ります'],
        CH: ['将商户移到其他总经销后，交易记录仍留在同一商户代码下', '已移动的商户在商户管理中，公司代码前的图标显示为青绿色', '移动记录保存在商户管理的企业移动记录中'],
        TH: ['เมื่อย้ายร้านค้าไปตัวแทนหลักอื่น ประวัติธุรกรรมยังอยู่กับรหัสร้านเดิม', 'ร้านค้าที่ย้ายแล้วจะแสดงไอคอนสีเขียวอมฟ้าหน้าหัสร้านในการจัดการร้านค้า', 'บันทึกการย้ายจะอยู่ในประวัติการย้ายบริษัทของการจัดการร้านค้า']
      },
      howTo: {
        KO: [{ title: '가맹점 이동', steps: ['업체관리 → 업체관리에서 가맹점을 열고 상위 조직을 다른 총판 또는 그 하위 조직으로 바꾼 뒤 저장합니다', '이동한 가맹점은 업체코드 앞 아이콘이 청록색입니다', '업체관리 → 업체이동내역에서 이전 총판, 이동 총판, 이동자를 확인합니다'] }],
        EN: [{ title: 'Move a merchant', steps: ['Open the merchant in Company management, change the parent to another distributor or its child organization, then save', 'A moved merchant shows a teal icon before the company code', 'Open Company move history to see the previous distributor, new distributor, and who moved it'] }],
        JP: [{ title: '加盟店の移動', steps: ['加盟店管理で加盟店を開き、上位を別の総販またはその下位組織に変えて保存します', '移動した加盟店は事業者コード前のアイコンが青緑です', '事業者移動履歴で移動前の総販、移動先の総販、移動者を確認します'] }],
        CH: [{ title: '移动商户', steps: ['在商户管理中打开商户，将上级改为其他总经销或其下级组织后保存', '已移动的商户在公司代码前显示青绿色图标', '在企业移动记录中查看原总经销、目标总经销和移动人'] }],
        TH: [{ title: 'ย้ายร้านค้า', steps: ['เปิดร้านค้าในการจัดการร้านค้า เปลี่ยนต้นสังกัดเป็นตัวแทนหลักอื่นหรือองค์กรภายใต้ตัวแทนนั้น แล้วบันทึก', 'ร้านค้าที่ย้ายแล้วจะมีไอคอนสีเขียวอมฟ้าหน้าหัสร้าน', 'ดูตัวแทนหลักเดิม ตัวแทนหลักปลายทาง และผู้ย้ายได้ที่ประวัติการย้ายบริษัท'] }]
      }
    },
    {
      version: '8.97', kind: 'minor', date: '2026-12-11',
      items: {
        KO: ['결제내역 등 목록의 시간 보기 이름을 표시시간으로 바꿉니다. 기본 선택은 본사설정이며, 조회 표시만 바꿉니다'],
        EN: ['The time view on payment history and similar lists is named Display time. The default choice stays HQ settings and only changes the list display'],
        JP: ['決済履歴などの一覧にある時間表示の名前を表示時間に変更します。初期選択は本社設定のままで、一覧の表示だけを変えます'],
        CH: ['支付记录等列表的时间查看名称改为显示时间。默认选项仍为总部设置，只改变列表显示'],
        TH: ['เปลี่ยนชื่อการดูเวลาในประวัติการชำระและรายการที่คล้ายกันเป็นเวลาที่แสดง ตัวเลือกเริ่มต้นยังเป็นการตั้งค่าสำนักงานใหญ่ และเปลี่ยนเฉพาะการแสดงผลของรายการ']
      },
      howTo: {
        KO: [{ title: '확인 위치', steps: ['결제관리 → 결제내역 상단 오른쪽 새로고침 옆에서 표시시간을 확인합니다', '기본값 본사설정을 유지하거나 나라 시간을 골라 목록 표시만 바꿉니다'] }],
        EN: [{ title: 'Where to check', steps: ['Open Payment management → Payment history and check Display time next to Refresh at the top right', 'Keep the default HQ settings, or choose a country time to change only the list display'] }],
        JP: [{ title: '確認場所', steps: ['決済管理 → 決済履歴の右上、更新の横で表示時間を確認します', '初期値の本社設定のままにするか、国の時刻を選んで一覧表示だけを変えます'] }],
        CH: [{ title: '查看位置', steps: ['打开支付管理 → 支付记录，在右上角刷新旁边查看显示时间', '保持默认的总部设置，或选择国家时间，仅改变列表显示'] }],
        TH: [{ title: 'ตำแหน่งที่ตรวจ', steps: ['เปิดการจัดการชำระเงิน → ประวัติการชำระ แล้วดูเวลาที่แสดงข้างปุ่มรีเฟรชด้านขวาบน', 'คงค่าเริ่มต้นการตั้งค่าสำนักงานใหญ่ หรือเลือกเวลาประเทศเพื่อเปลี่ยนเฉพาะการแสดงผลของรายการ'] }]
      }
    },
    {
      version: '8.96', kind: 'minor', date: '2026-12-11',
      items: {
        KO: ['후속조치 시간 경계에서 원가 대행사별로 기준 국가를 지정합니다', '본사 기준 화폐는 최대 4개이며, 총판은 본사 통화 중에서 필요한 통화를 고르고 가맹점은 그중 하나를 선택합니다', '총판 거래시간을 저장하면 해당 총판의 결제내역과 가맹 정산 일정이 그 나라 시간으로 표시됩니다'],
        EN: ['Each cost agency can set its own country for follow-up time limits', 'The head office can use up to 4 base currencies, a distributor selects needed currencies from that list, and a merchant selects one of them', 'Saving a distributor transaction time shows that distributor payment history and merchant settlement schedule in that country time'],
        JP: ['後続処理の時間境界で、原価代行会社ごとに基準国を指定します', '本社の基準通貨は最大4つで、総販は本社通貨から必要な通貨を選び、加盟店はそのうち1つを選びます', '総販の取引時間を保存すると、その総販の決済履歴と加盟店精算予定がその国の時刻で表示されます'],
        CH: ['后续处理时间边界可为各成本机构指定基准国家', '总部基准货币最多 4 种，总经销从总部货币中选择所需货币，商户从中选择一种', '保存总经销交易时间后，该总经销的支付记录和商户结算日程按该国时间显示'],
        TH: ['ขอบเขตเวลาดำเนินการต่อสามารถกำหนดประเทศอ้างอิงแยกตามหน่วยงานต้นทุน', 'สกุลเงินหลักของสำนักงานใหญ่ใช้ได้สูงสุด 4 สกุล ตัวแทนหลักเลือกสกุลที่ต้องการจากรายการนั้น และร้านค้าเลือกได้หนึ่งสกุล', 'เมื่อบันทึกเวลาทำรายการของตัวแทนหลัก ประวัติการชำระและกำหนดการชำระบัญชีของร้านค้าจะแสดงตามเวลาประเทศนั้น']
      },
      howTo: {
        KO: [{ title: '확인 위치', steps: ['본사정책 → 플랫폼 → 전산·동기화에서 원가 대행사별 기준 국가를 저장합니다', '업체관리 → 업체관리에서 본사 통화 4개, 총판 통화, 가맹점 통화를 저장합니다', '본사정책 → 정산·영업일 → 정산관리설정에서 총판 거래시간을 저장합니다'] }],
        EN: [{ title: 'Where to check', steps: ['Save the country for each cost agency under Head office policy → Platform → System and sync', 'Save up to 4 head office currencies, distributor currencies, and the merchant currency under Company management → Company management', 'Save the distributor transaction time under Head office policy → Settlement and business day → Settlement management settings'] }],
        JP: [{ title: '確認場所', steps: ['本社ポリシー → プラットフォーム → 電算・同期で原価代行会社ごとの基準国を保存します', '業者管理 → 業者管理で本社通貨4つ、総販通貨、加盟店通貨を保存します', '本社ポリシー → 精算・営業日 → 精算管理設定で総販の取引時間を保存します'] }],
        CH: [{ title: '查看位置', steps: ['在总部政策 → 平台 → 电算与同步中保存各成本机构的基准国家', '在企业管理 → 企业管理中保存总部最多 4 种货币、总经销货币和商户货币', '在总部政策 → 结算与营业日 → 结算管理设置中保存总经销交易时间'] }],
        TH: [{ title: 'ตำแหน่งที่ตรวจ', steps: ['บันทึกประเทศของแต่ละหน่วยงานต้นทุนที่ นโยบายสำนักงานใหญ่ → แพลตฟอร์ม → ระบบและซิงค์', 'บันทึกสกุลเงินสำนักงานใหญ่สูงสุด 4 สกุล สกุลของตัวแทนหลัก และสกุลของร้านค้าที่ จัดการบริษัท → จัดการบริษัท', 'บันทึกเวลาทำรายการของตัวแทนหลักที่ นโยบายสำนักงานใหญ่ → ชำระบัญชีและวันทำการ → ตั้งค่าจัดการชำระบัญชี'] }]
      }
    },
    {
      version: '8.95', kind: 'minor', date: '2026-12-10',
      items: {
        KO: ['신규 결제대행사 승인시각은 원장 표준시각인 태국 표준시로 저장합니다', '결제대행사별 표시 시간을 화면에서 따로 맞추지 않습니다'],
        EN: ['A new payment provider approval time is stored in Thailand standard time, the ledger standard time', 'Display time is not adjusted separately for each payment provider'],
        JP: ['新規決済代行の承認時刻は、元帳の標準時刻であるタイ標準時で保存します', '決済代行ごとの表示時刻を画面で個別に合わせることはしません'],
        CH: ['新增支付机构的批准时间按账本标准时间即泰国标准时间保存', '不为各支付机构单独调整画面显示时间'],
        TH: ['เวลาอนุมัติของผู้ให้บริการชำระเงินรายใหม่บันทึกเป็นเวลามาตรฐานไทยซึ่งเป็นเวลามาตรฐานของบัญชี', 'ไม่ปรับเวลาแสดงแยกตามผู้ให้บริการชำระเงินบนหน้าจอ']
      }
    },
    {
      version: '8.94', kind: 'minor', date: '2026-12-10',
      items: {
        KO: ['KSNET 승인 성공 시각을 태국 표준시로 저장합니다', '이미 저장된 KSNET 성공 거래의 승인시각은 2시간을 빼 태국 표준시로 맞춥니다'],
        EN: ['KSNET approval success times are stored in Thailand standard time', 'Previously stored KSNET success approval times are shifted back by 2 hours to Thailand standard time'],
        JP: ['KSNETの承認成功時刻をタイ標準時で保存します', '保存済みのKSNET成功取引の承認時刻は2時間戻してタイ標準時に合わせます'],
        CH: ['KSNET 批准成功时间按泰国标准时间保存', '已保存的 KSNET 成功交易批准时间减去 2 小时，改为泰国标准时间'],
        TH: ['บันทึกเวลาอนุมัติสำเร็จของ KSNET เป็นเวลามาตรฐานไทย', 'เวลาอนุมัติของรายการ KSNET ที่สำเร็จและบันทึกไว้แล้วจะถูกเลื่อนกลับ 2 ชั่วโมงให้เป็นเวลามาตรฐานไทย']
      }
    },
    {
      version: '8.93', kind: 'minor', date: '2026-12-10',
      items: {
        KO: ['웹결제 카드 다음의 통합결제설정에서 통합결제 URL을 복사해 URL 결제처럼 사용합니다', '카드와 간편결제의 경로가 다르면 통합결제창에서 신용카드와 간편결제를 따로 고릅니다', '통합결제창은 간편결제 로고·금액·주문번호·상품명·성명·이메일·전화번호·국가코드·배송주소를 선택해 표시합니다'],
        EN: ['Copy the unified checkout URL from Unified checkout settings below the web payment card and use it like URL payment', 'When card and wallet take different paths, unified checkout shows card and wallet as separate choices', 'Unified checkout can show wallet logos, amount, order number, product name, name, email, phone, country code, and shipping address'],
        JP: ['ウェブ決済カードの次にある統合決済設定から統合決済URLをコピーし、URL決済のように使います', 'カードとウォレットの経路が違う場合、統合決済画面でカードとウォレットを別に選びます', '統合決済画面はウォレットロゴ・金額・注文番号・商品名・氏名・メール・電話番号・国コード・配送先を選んで表示します'],
        CH: ['在网页支付卡片之后的统一支付设置中复制统一支付 URL，并像 URL 支付一样使用', '银行卡与钱包路径不同时，统一支付页分别显示银行卡和钱包', '统一支付页可选择显示钱包标志、金额、订单号、商品名称、姓名、邮箱、电话、国家代码和收货地址'],
        TH: ['คัดลอก URL ชำระรวมจากการตั้งค่าชำระรวมถัดจากการ์ดชำระเว็บ แล้วใช้แบบชำระผ่าน URL', 'เมื่อบัตรและวอลเล็ตใช้เส้นทางต่างกัน หน้าชำระรวมจะให้เลือกบัตรและวอลเล็ตแยกกัน', 'หน้าชำระรวมเลือกแสดงโลโก้วอลเล็ต จำนวนเงิน หมายเลขคำสั่งซื้อ ชื่อสินค้า ชื่อ อีเมล โทรศัพท์ รหัสประเทศ และที่อยู่จัดส่งได้']
      },
      howTo: {
        KO: [{ title: '통합결제 URL', steps: ['업체관리에서 가맹 상세를 열고 웹결제 카드 다음의 통합결제설정을 확인', '카드·간편결제·QR·크립토 중 2개 이상이면 통합결제 URL을 복사', '로고와 주문번호·상품명·금액·구매자 항목을 선택한 뒤 저장', '복사한 /checkout-all/업체코드 주소로 통합결제창을 열어 수단을 선택'] }],
        EN: [{ title: 'Unified checkout URL', steps: ['Open the merchant in merchant management and check Unified checkout settings below the web payment card', 'Copy the unified checkout URL when two or more of card, wallet, QR, and crypto are on', 'Choose the logo and the order, product, amount, and buyer fields, then save', 'Open the copied /checkout-all/{merchant code} address and choose a payment method'] }],
        JP: [{ title: '統合決済URL', steps: ['加盟店管理で詳細を開き、ウェブ決済カードの次にある統合決済設定を確認', 'カード・ウォレット・QR・クリプトのうち2つ以上なら統合決済URLをコピー', 'ロゴと注文番号・商品名・金額・購入者項目を選んで保存', 'コピーした /checkout-all/加盟店コード を開き、支払い方法を選択'] }],
        CH: [{ title: '统一支付 URL', steps: ['在商户管理打开商户详情，查看网页支付卡片之后的统一支付设置', '银行卡、钱包、QR、加密中启用两项及以上时复制统一支付 URL', '选择标志以及订单号、商品名称、金额和买家项目后保存', '打开复制的 /checkout-all/商户代码 并选择支付方式'] }],
        TH: [{ title: 'URL ชำระรวม', steps: ['เปิดรายละเอียดร้านในจัดการร้าน แล้วดูการตั้งค่าชำระรวมถัดจากการ์ดชำระเว็บ', 'คัดลอก URL ชำระรวมเมื่อเปิดอย่างน้อย 2 จากบัตร วอลเล็ต QR และคริปโต', 'เลือกโลโก้และรายการหมายเลขคำสั่งซื้อ ชื่อสินค้า จำนวนเงิน และข้อมูลผู้ซื้อ แล้วบันทึก', 'เปิดที่อยู่ /checkout-all/รหัสร้าน ที่คัดลอก แล้วเลือกวิธีชำระ'] }]
      }
    },
    {
      version: '8.92', kind: 'minor', date: '2026-12-10',
      items: {
        KO: ['카드브랜드를 사용안함으로 두어도 APM을 켜면 결제 URL이 활성화됩니다', '카드 없이 APM만 사용하는 가맹도 /checkout 결제 URL로 간편결제를 진행합니다'],
        EN: ['The payment URL stays active when the card brand is unused and APM is on', 'A merchant that uses only APM can take wallet payments from the /checkout payment URL'],
        JP: ['カードブランドを使用しないでもAPMをオンにすると決済URLが有効になります', 'カードなしでAPMだけ使う加盟店も /checkout の決済URLからウォレット決済できます'],
        CH: ['卡品牌设为不使用时，只要开启 APM，支付 URL 仍会启用', '仅使用 APM 的商户也可通过 /checkout 支付 URL 完成钱包支付'],
        TH: ['แม้ตั้งแบรนด์บัตรเป็นไม่ใช้ หากเปิด APM แล้ว URL ชำระเงินยังใช้งานได้', 'ร้านที่ใช้เฉพาะ APM ชำระวอลเล็ตผ่าน URL /checkout ได้']
      },
      howTo: {
        KO: [{ title: 'APM 결제 URL', steps: ['업체관리에서 가맹 상세를 열고 결제대행사 설정의 카드브랜드를 사용안함으로 저장', '같은 행의 APM을 사용안함이 아닌 값으로 저장', '웹결제 카드의 결제 URL이 활성화되면 /checkout/업체코드 로 간편결제를 진행'] }],
        EN: [{ title: 'APM payment URL', steps: ['Open the merchant in merchant management and save the card brand as Unused', 'Save APM on the same row to a value other than Unused', 'When the payment URL in the web payment card is active, take wallet payments at /checkout/{merchant code}'] }],
        JP: [{ title: 'APM決済URL', steps: ['加盟店管理で詳細を開き、決済代行設定のカードブランドを使用しないで保存', '同じ行のAPMを使用しない以外で保存', 'ウェブ決済カードの決済URLが有効なら /checkout/加盟店コード でウォレット決済'] }],
        CH: [{ title: 'APM 支付 URL', steps: ['在商户管理打开商户详情，将支付机构设置的卡品牌保存为不使用', '将同一行的 APM 保存为不使用以外的值', '网页支付卡片的支付 URL 启用后，通过 /checkout/商户代码 进行钱包支付'] }],
        TH: [{ title: 'URL ชำระ APM', steps: ['เปิดรายละเอียดร้านในจัดการร้าน แล้วบันทึกแบรนด์บัตรเป็นไม่ใช้', 'บันทึก APM ในแถวเดียวกันเป็นค่าที่ไม่ใช่ไม่ใช้', 'เมื่อ URL ชำระเงินในการ์ดชำระเว็บใช้งานได้ ให้ชำระวอลเล็ตที่ /checkout/รหัสร้าน'] }]
      }
    },
    {
      version: '8.91', kind: 'minor', date: '2026-12-10',
      items: {
        KO: ['결제창의 카카오페이·네이버페이·페이코·삼성페이를 로고와 이름으로 고릅니다', '신용카드는 카드 브랜드 로고와 함께 표시합니다'],
        EN: ['Checkout shows Kakao Pay, Naver Pay, PAYCO, and Samsung Pay with logos and names', 'Card payment is shown with card brand logos'],
        JP: ['決済画面のカカオペイ・ネイバーペイ・PAYCO・Samsung Payをロゴと名称で選びます', 'クレジットカードはカードブランドのロゴと一緒に表示します'],
        CH: ['支付页以标志和名称选择 Kakao Pay、Naver Pay、PAYCO 和 Samsung Pay', '银行卡支付同时显示卡品牌标志'],
        TH: ['หน้าชำระเงินเลือก Kakao Pay, Naver Pay, PAYCO และ Samsung Pay ด้วยโลโก้และชื่อ', 'การชำระบัตรแสดงพร้อมโลโก้แบรนด์บัตร']
      },
      howTo: {
        KO: [{ title: '간편결제 로고', steps: ['결제창에서 결제수단을 확인', '카카오페이·네이버페이·페이코·삼성페이는 로고와 이름으로 선택', '간편결제를 고르면 카드 입력칸이 숨겨지고 원화 금액이 표시'] }],
        EN: [{ title: 'Wallet logos', steps: ['Check the payment methods on checkout', 'Choose Kakao Pay, Naver Pay, PAYCO, or Samsung Pay by logo and name', 'Choosing a wallet hides the card fields and shows the KRW amount'] }],
        JP: [{ title: 'ウォレットのロゴ', steps: ['決済画面で支払い方法を確認', 'カカオペイ・ネイバーペイ・PAYCO・Samsung Payはロゴと名称で選択', 'ウォレットを選ぶとカード入力欄が隠れ、ウォン金額が表示'] }],
        CH: [{ title: '钱包标志', steps: ['在支付页确认支付方式', '按标志和名称选择 Kakao Pay、Naver Pay、PAYCO 或 Samsung Pay', '选择钱包后隐藏银行卡输入并显示韩元金额'] }],
        TH: [{ title: 'โลโก้วอลเล็ต', steps: ['ดูวิธีชำระบนหน้าชำระเงิน', 'เลือก Kakao Pay, Naver Pay, PAYCO หรือ Samsung Pay จากโลโก้และชื่อ', 'เลือกวอลเล็ตแล้วช่องบัตรจะซ่อนและแสดงยอด KRW'] }]
      }
    },
    {
      version: '8.90', kind: 'minor', date: '2026-12-10',
      items: {
        KO: ['업체관리 결제대행사 설정의 APM 열에서 간편결제를 드롭다운으로 고릅니다', 'APM은 카카오페이·네이버페이·페이코·삼성페이만 정하고, 사용안함이면 간편결제를 쓰지 않습니다', '카드는 같은 행의 카드브랜드를 설정하면 사용하고, 카드브랜드가 사용안함이면 카드를 쓰지 않습니다'],
        EN: ['Merchant payment agency settings choose wallet payments from the APM dropdown', 'APM controls Kakao Pay, Naver Pay, PAYCO, and Samsung Pay only, and Unused turns wallets off', 'Cards are used when the card brand on the same row is set, and cards are unused when the card brand is Unused'],
        JP: ['加盟店の決済代行設定のAPM列でウォレット決済をドロップダウンから選びます', 'APMはカカオペイ・ネイバーペイ・PAYCO・Samsung Payだけを決め、使用しない場合はウォレットを使いません', 'カードは同じ行のカードブランドを設定すると使い、カードブランドが使用しないならカードを使いません'],
        CH: ['商户支付机构设置的 APM 列用下拉选择钱包支付', 'APM 只决定 Kakao Pay、Naver Pay、PAYCO 和 Samsung Pay，不使用则关闭钱包', '同一行设置了卡品牌时使用银行卡，卡品牌为不使用时不使用银行卡'],
        TH: ['ตั้งค่าหน่วยงานชำระเงินของร้านเลือกวอลเล็ตจากรายการ APM', 'APM กำหนดเฉพาะ Kakao Pay, Naver Pay, PAYCO และ Samsung Pay และไม่ใช้จะปิดวอลเล็ต', 'ใช้บัตรเมื่อตั้งแบรนด์บัตรในแถวเดียวกัน และไม่ใช้บัตรเมื่อแบรนด์บัตรเป็นไม่ใช้']
      },
      howTo: {
        KO: [{ title: 'APM 설정', steps: ['본사정책 → 결제·URL → 결제 라우팅에서 사용할 간편결제를 허용', '업체관리에서 가맹 상세를 열고 결제대행사 설정의 APM에서 본사설정 따름, ALL, 조합 코드, 사용안함 중 하나를 선택', '카드는 같은 행의 카드브랜드를 설정하고, 카드를 쓰지 않으려면 카드브랜드를 사용안함으로 저장', '결제창에는 카드브랜드와 APM 설정에 맞는 수단만 표시'] }],
        EN: [{ title: 'APM setup', steps: ['Allow the wallet methods in HQ policy, payment and URL, payment routing', 'Open the merchant in merchant management and choose Follow HQ, ALL, a combination code, or Unused in the APM column', 'Set the card brand on the same row, or set the card brand to Unused to turn cards off', 'Checkout shows only the methods allowed by the card brand and APM settings'] }],
        JP: [{ title: 'APM設定', steps: ['本社政策 → 決済・URL → 決済ルーティングで使うウォレットを許可', '加盟店管理で詳細を開き、決済代行設定のAPMで本社設定に従う、ALL、組み合わせコード、使用しないのいずれかを選択', 'カードは同じ行のカードブランドを設定し、カードを使わない場合はカードブランドを使用しないで保存', '決済画面にはカードブランドとAPM設定に合う手段だけを表示'] }],
        CH: [{ title: 'APM 设置', steps: ['在总部政策 → 支付·URL → 支付路由中允许要使用的钱包', '在商户管理打开商户详情，在支付机构设置的 APM 中选择跟随总部、ALL、组合代码或不使用', '在同一行设置卡品牌；不用银行卡时将卡品牌设为不使用并保存', '支付页只显示符合卡品牌和 APM 设置的方式'] }],
        TH: [{ title: 'ตั้งค่า APM', steps: ['อนุญาตวอลเล็ตที่จะใช้ที่นโยบาย HQ → ชำระเงิน·URL → เส้นทางชำระเงิน', 'เปิดรายละเอียดร้านในจัดการร้าน แล้วเลือกตาม HQ, ALL, รหัสชุด หรือไม่ใช้ ในคอลัมน์ APM', 'ตั้งแบรนด์บัตรในแถวเดียวกัน หรือตั้งแบรนด์บัตรเป็นไม่ใช้เมื่อไม่ใช้บัตร', 'หน้าชำระเงินแสดงเฉพาะวิธีที่ตรงกับแบรนด์บัตรและการตั้งค่า APM'] }]
      }
    },
    {
      version: '8.89', kind: 'minor', date: '2026-12-10',
      items: {
        KO: ['가맹 결제창에서 카카오페이·네이버페이·페이코·삼성페이를 선택해 결제할 수 있습니다', '업체관리 결제대행사 설정의 tp수단에서 가맹별 카드·간편결제를 고릅니다', '간편결제는 금액을 원화로 환산한 뒤 결제 화면으로 이동합니다', '간편결제 복귀 후 결제 결과와 금액을 확인합니다'],
        EN: ['Checkout can offer Kakao Pay, Naver Pay, PAYCO, and Samsung Pay', 'Merchant payment agency settings choose card and wallet methods per merchant', 'Wallet payments convert the amount to KRW before redirect', 'After wallet return, the payment result and amount are confirmed'],
        JP: ['決済画面でカカオペイ・ネイバーペイ・PAYCO・Samsung Payを選べます', '加盟店の決済代行設定のtp手段でカードとウォレットを選びます', 'ウォレット決済は金額をウォンに換算してから移動します', 'ウォレット決済から戻った後に結果と金額を確認します'],
        CH: ['支付页可选择 Kakao Pay、Naver Pay、PAYCO 和 Samsung Pay', '商户支付机构设置的 tp方式可按商户选择银行卡和钱包', '钱包支付会先将金额换算为韩元再跳转', '钱包支付返回后确认支付结果和金额'],
        TH: ['หน้าชำระเงินเลือก Kakao Pay, Naver Pay, PAYCO และ Samsung Pay ได้', 'ตั้งค่าหน่วยงานชำระเงินของร้านเลือกบัตรและวอลเล็ตได้', 'การชำระวอลเล็ตแปลงยอดเป็น KRW ก่อนเปลี่ยนหน้า', 'หลังกลับจากวอลเล็ตจะยืนยันผลและจำนวนเงิน']
      },
      howTo: {
        KO: [{ title: '간편결제 설정', steps: ['본사정책 → 결제·URL → 결제 라우팅에서 카드와 간편결제를 허용', '업체관리에서 가맹 상세를 열고 결제대행사 설정의 tp수단을 수정', '본사설정 따름을 끄고 사용할 수단을 선택한 뒤 저장', '결제창에서 간편결제를 고르면 원화 금액이 표시되고 해당 결제 화면으로 이동'] }],
        EN: [{ title: 'Wallet payment setup', steps: ['Allow card and wallet methods in HQ policy, payment and URL, payment routing', 'Open the merchant in merchant management and edit tp methods in payment agency settings', 'Turn off Follow HQ, choose the methods, and save', 'On checkout, choosing a wallet shows the KRW amount and opens that payment screen'] }],
        JP: [{ title: 'ウォレット決済設定', steps: ['本社政策 → 決済・URL → 決済ルーティングでカードとウォレットを許可', '加盟店管理で詳細を開き、決済代行設定のtp手段を編集', '本社設定に従うを外し、使う手段を選んで保存', '決済画面でウォレットを選ぶとウォン金額が表示され、その決済画面へ移動'] }],
        CH: [{ title: '钱包支付设置', steps: ['在总部政策 → 支付·URL → 支付路由中允许银行卡和钱包', '在商户管理打开商户详情，编辑支付机构设置中的 tp方式', '关闭跟随总部，选择要使用的方式后保存', '支付页选择钱包后显示韩元金额并进入对应支付页'] }],
        TH: [{ title: 'ตั้งค่าชำระวอลเล็ต', steps: ['อนุญาตบัตรและวอลเล็ตที่นโยบาย HQ → ชำระเงิน·URL → เส้นทางชำระเงิน', 'เปิดรายละเอียดร้านในจัดการร้าน แล้วแก้วิธี tp ในการตั้งค่าหน่วยงานชำระเงิน', 'ปิดตาม HQ เลือกวิธีที่ใช้ แล้วบันทึก', 'เลือกวอลเล็ตบนหน้าชำระเงิน จะแสดงยอด KRW และไปหน้าชำระนั้น'] }]
      }
    },
    {
      version: '8.88', kind: 'minor', date: '2026-12-10',
      items: {
        KO: ['카드 결제 완료 통보를 받아 거래 내역에 결제 완료로 반영', '결제 완료된 거래가 만료 상태로 실패 처리되지 않도록 보정'],
        EN: ['Completed card payment notices update the transaction as paid', 'A paid transaction is no longer marked failed because its status is expired'],
        JP: ['カード決済完了の通知を受け、取引履歴を支払済みに更新', '支払済み取引が期限切れ状態のため失敗扱いにならないよう修正'],
        CH: ['收到银行卡支付完成通知后，将交易记录更新为已支付', '已支付交易不会因状态为过期而被记为失败'],
        TH: ['รับการแจ้งชำระบัตรสำเร็จแล้วอัปเดตรายการเป็นชำระแล้ว', 'รายการที่ชำระแล้วจะไม่ถูกทำเป็นล้มเหลวเพราะสถานะหมดอายุ']
      },
      howTo: {
        KO: [{ title: '확인', steps: ['카드 결제를 완료', '관리자 거래 내역에서 해당 주문이 결제 완료인지 확인'] }],
        EN: [{ title: 'Check', steps: ['Complete a card payment', 'Confirm the order is paid in the admin transaction list'] }],
        JP: [{ title: '確認', steps: ['カード決済を完了', '管理者の取引履歴で該当注文が支払済みか確認'] }],
        CH: [{ title: '确认', steps: ['完成银行卡支付', '在管理员交易记录中确认该订单为已支付'] }],
        TH: [{ title: 'ตรวจ', steps: ['ชำระบัตรให้เสร็จ', 'ตรวจในรายการธุรกรรมของผู้ดูแลว่ารายการนั้นชำระแล้ว'] }]
      }
    },
    {
      version: '8.87', kind: 'minor', date: '2026-12-10',
      items: {
        KO: ['카드 결제창 입력 정보로 샌드박스 카드 결제를 승인', '결제 완료 화면에 금액과 통화를 유지'],
        EN: ['Sandbox card payment is approved from the card form details', 'The completed payment screen keeps the amount and currency'],
        JP: ['カード入力内容でサンドボックスのカード決済を承認', '決済完了画面に金額と通貨を維持'],
        CH: ['使用银行卡填写信息完成沙盒银行卡支付授权', '支付完成页继续显示金额与币种'],
        TH: ['อนุมัติการชำระบัตรแซนด์บ็อกซ์จากข้อมูลในแบบฟอร์มบัตร', 'หน้าชำระเงินสำเร็จยังแสดงจำนวนเงินและสกุลเงิน']
      },
      howTo: {
        KO: [{ title: '확인', steps: ['결제창에서 금액과 통화를 확인', '카드 정보를 입력하고 결제 결과를 확인'] }],
        EN: [{ title: 'Check', steps: ['Confirm the amount and currency on the payment page', 'Enter card details and confirm the payment result'] }],
        JP: [{ title: '確認', steps: ['決済画面で金額と通貨を確認', 'カード情報を入力し、決済結果を確認'] }],
        CH: [{ title: '确认', steps: ['在支付页确认金额与币种', '填写银行卡信息并确认支付结果'] }],
        TH: [{ title: 'ตรวจ', steps: ['ตรวจจำนวนเงินและสกุลเงินในหน้าชำระเงิน', 'กรอกข้อมูลบัตรแล้วตรวจผลการชำระ'] }]
      }
    },
    {
      version: '8.86', kind: 'minor', date: '2026-12-10',
      items: {
        KO: ['카드 결제 금액을 결제대행사 규격(소수 2자리 정수)으로 전송', '샌드박스 카드 승인 요청 경로 보정'],
        EN: ['Card payment amount is sent in the processor format of a 2-decimal integer', 'Sandbox card approval request path corrected'],
        JP: ['カード決済金額を決済仕様（小数2桁の整数）で送信', 'サンドボックスのカード承認リクエスト経路を修正'],
        CH: ['银行卡支付金额按处理器规范（两位小数整数）传送', '修正沙盒银行卡授权请求路径'],
        TH: ['ส่งจำนวนเงินชำระบัตรตามรูปแบบจำนวนเต็มทศนิยม 2 ตำแหน่ง', 'แก้เส้นทางคำขออนุมัติบัตรในแซนด์บ็อกซ์']
      },
      howTo: {
        KO: [{ title: '확인', steps: ['개발 결제창에서 금액과 통화가 보이는지 확인', '샌드박스 카드로 결제를 진행하고 결과를 확인'] }],
        EN: [{ title: 'Check', steps: ['Confirm amount and currency on the checkout page', 'Pay with a sandbox card and confirm the result'] }],
        JP: [{ title: '確認', steps: ['決済画面で金額と通貨が表示されることを確認', 'サンドボックスカードで支払い、結果を確認'] }],
        CH: [{ title: '确认', steps: ['在结账页确认金额与币种', '使用沙盒卡完成支付并确认结果'] }],
        TH: [{ title: 'ตรวจ', steps: ['ตรวจจำนวนเงินและสกุลเงินในหน้าชำระเงิน', 'ชำระด้วยบัตรแซนด์บ็อกซ์แล้วตรวจผล'] }]
      }
    },
    {
      version: '8.85', kind: 'minor', date: '2026-12-10',
      items: {
        KO: ['카드 결제창: 결제 정보에 금액·통화를 표시', '업체등록 기준 화폐에 HKD 추가'],
        EN: ['Card checkout shows amount and currency in payment details', 'Company registration base currency includes HKD'],
        JP: ['カード決済画面: 決済情報に金額と通貨を表示', '業者登録の基準通貨にHKDを追加'],
        CH: ['银行卡结账：支付信息显示金额与币种', '商户登记基准货币增加 HKD'],
        TH: ['หน้าชำระบัตร: แสดงจำนวนเงินและสกุลเงินในข้อมูลการชำระ', 'เพิ่ม HKD ในสกุลเงินหลักของการลงทะเบียนบริษัท']
      },
      howTo: {
        KO: [{ title: '확인', steps: ['결제창 금액란에서 금액과 통화를 확인', '업체등록에서 총판 기준 화폐로 HKD를 선택'] }],
        EN: [{ title: 'Check', steps: ['Confirm amount and currency on the checkout amount field', 'Select HKD as the distributor base currency on company registration'] }],
        JP: [{ title: '確認', steps: ['決済画面の金額欄で金額と通貨を確認', '業者登録で総販の基準通貨としてHKDを選択'] }],
        CH: [{ title: '确认', steps: ['在结账金额栏确认金额与币种', '在商户登记中将总经销基准货币选为 HKD'] }],
        TH: [{ title: 'ตรวจ', steps: ['ตรวจจำนวนเงินและสกุลเงินในช่องจำนวนเงิน', 'เลือก HKD เป็นสกุลเงินหลักของตัวแทนจำหน่ายตอนลงทะเบียนบริษัท'] }]
      }
    },
    {
      version: '8.84', kind: 'minor', date: '2026-12-10',
      items: {
        KO: ['카드 결제창: 외부 카드 입력창 대신 ICOPAY 인라인 카드 입력으로 결제'],
        EN: ['Card checkout: ICOPAY inline card fields instead of the external card form'],
        JP: ['カード決済画面: 外部カード入力ではなくICOPAYのインライン入力で決済'],
        CH: ['银行卡结账：改用 ICOPAY 内联卡信息输入完成支付'],
        TH: ['หน้าชำระบัตร: กรอกข้อมูลบัตรในแบบฟอร์ม ICOPAY โดยตรง']
      },
      howTo: {
        KO: [{ title: '확인', steps: ['결제창에서 카드번호·유효기간·CVV·이름을 입력', '결제하기를 눌러 진행'] }],
        EN: [{ title: 'Check', steps: ['Enter card number, expiry, CVV, and name on the checkout', 'Press Pay to continue'] }],
        JP: [{ title: '確認', steps: ['決済画面でカード番号・期限・CVV・氏名を入力', '支払うを押して進む'] }],
        CH: [{ title: '确认', steps: ['在结账页输入卡号、有效期、CVV 和姓名', '点击付款继续'] }],
        TH: [{ title: 'ตรวจ', steps: ['กรอกหมายเลขบัตร วันหมดอายุ CVV และชื่อในหน้าชำระ', 'กดชำระเงินเพื่อดำเนินการ'] }]
      }
    },
    {
      version: '8.83', kind: 'minor', date: '2026-12-10',
      items: {
        KO: ['비활성카드등록: 검색에 PG 필터 추가 · KSNET USDP 등 세부 코드는 해당 PG 패밀리만 조회 · 목록 PG명 표시'],
        EN: ['Inactive cards: PG filter on search · detail codes like KSNET USDP match that PG family · list shows PG name'],
        JP: ['無効カード登録: 検索にPGフィルタ追加 · KSNET USDP等は該当PGのみ · 一覧にPG名表示'],
        CH: ['停用卡登记：搜索增加 PG 筛选 · KSNET USDP 等按该 PG 系列查询 · 列表显示 PG 名称'],
        TH: ['บัตรปิด: เพิ่มตัวกรอง PG ตอนค้นหา · รหัสย่อยเช่น KSNET USDP กรองตามตระกูล PG · แสดงชื่อ PG']
      },
      howTo: {
        KO: [{ title: '확인', steps: ['운영관리 → 카드관리', '등록 PG 또는 검색 PG에서 KSNET USDP 선택 후 검색', '목록 PG가 KSNET 계열만 나오는지 확인'] }],
        EN: [{ title: 'Check', steps: ['Ops → Card management', 'Set register or search PG to KSNET USDP, then search', 'List shows KSNET family only'] }],
        JP: [{ title: '確認', steps: ['運用管理 → カード管理', '登録PGまたは検索PGでKSNET USDPを選び検索', '一覧がKSNET系のみ'] }],
        CH: [{ title: '确认', steps: ['运营管理 → 卡片管理', '在登记 PG 或搜索 PG 选择 KSNET USDP 后搜索', '列表仅 KSNET 系列'] }],
        TH: [{ title: 'ตรวจ', steps: ['ปฏิบัติการ → จัดการบัตร', 'เลือก PG ลงทะเบียนหรือค้นหาเป็น KSNET USDP แล้วค้นหา', 'รายการเฉพาะตระกูล KSNET'] }]
      }
    },
    {
      version: '8.82', kind: 'minor', date: '2026-12-10',
      items: {
        KO: [
          '위험관리: KSNET·전 PG 실패 확정 시 실패 쿨다운·자동 비활성카드 집계(마스킹 카드 포함) · 승인 성공 시 횟수 초기화'
        ],
        EN: [
          'Risk: fail cooldown / auto inactive card on all PG fail outcomes incl. KSNET (masked PAN) · reset on approve success'
        ],
        JP: [
          'リスク: KSNET含む全PG失敗確定で失敗クールダウン・自動無効カード集計(マスク可) · 承認成功で回数リセット'
        ],
        CH: [
          '风控：含 KSNET 在内全 PG 失败确认定失败冷却/自动停用卡（含掩码）· 批准成功重置次数'
        ],
        TH: [
          'ความเสี่ยง: รวม KSNET ทุก PG เมื่อล้มเหลว นับคูลดาวน์/บัตรปิดอัตโนมัติ (รวมมาสก์) · สำเร็จแล้วรีเซ็ต'
        ]
      },
      howTo: {
        KO: [{ title: 'DV 검증(KSNET)', steps: ['동일 마스킹 카드로 실패를 트리거 횟수만큼', '운영관리→리스크 현황·비활성카드등록 확인', '다음 시도 차단·성공 1건 후 횟수 초기화'] }],
        EN: [{ title: 'DV check (KSNET)', steps: ['Fail same masked card N times (trigger)', 'Ops→risk status + inactive card', 'Next attempt blocked; success resets count'] }],
        JP: [{ title: 'DV確認(KSNET)', steps: ['同一マスクで失敗をトリガー回数', '運用→リスク・無効カード', '次試行遮断・成功でリセット'] }],
        CH: [{ title: 'DV验证(KSNET)', steps: ['同一掩码失败达触发次数', '运营→风险现状·停用卡', '下次拦截·成功后重置'] }],
        TH: [{ title: 'ตรวจ DV (KSNET)', steps: ['ล้มเหลวบัตรมาสก์เดียวกันตามครั้งทริกเกอร์', 'Ops→สถานะความเสี่ยง+บัตรปิด', 'ครั้งถัดไปบล็อก·สำเร็จแล้วรีเซ็ต'] }]
      }
    },
    {
      version: '8.81', kind: 'minor', date: '2026-12-10',
      items: {
        KO: [
          'tp(Tazapay): DV return URL이 라이브로 덮이지 않도록 api-dev 허용 · confirmPayment 성공(payin) 처리·오류 문구 보강'
        ],
        EN: [
          'tp (Tazapay): keep api-dev return URLs (not overwritten by live) · confirmPayment success(payin) + clearer errors'
        ],
        JP: [
          'tp(Tazapay): DV return URLをライブで上書きしない(api-dev許可) · confirmPayment成功(payin)・エラー表示改善'
        ],
        CH: [
          'tp(Tazapay)：保留 api-dev 回跳 URL（不被正式环境覆盖）· confirmPayment 成功(payin)与错误提示'
        ],
        TH: [
          'tp(Tazapay): คง URL กลับ api-dev (ไม่ทับด้วยไลฟ์) · จัดการสำเร็จ confirmPayment(payin) และข้อความผิดพลาด'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['/checkout/6000000069 새로고침', 'Pay → 테스트카드 입력 → Pay', 'Payment completed 표시·거래 status 10'] }],
        EN: [{ title: 'Check', steps: ['Reload /checkout/6000000069', 'Pay → test card → Pay', 'Payment completed + txn status 10'] }],
        JP: [{ title: '確認', steps: ['/checkout/6000000069を再読込', 'Pay→テストカード→Pay', 'Payment completed・取引status10'] }],
        CH: [{ title: '确认', steps: ['刷新 /checkout/6000000069', 'Pay → 测试卡 → Pay', '显示 Payment completed 且交易 status 10'] }],
        TH: [{ title: 'ตรวจ', steps: ['รีโหลด /checkout/6000000069', 'Pay → บัตรทดสอบ → Pay', 'ขึ้น Payment completed และ status 10'] }]
      }
    },
    {
      version: '8.80', kind: 'minor', date: '2026-12-10',
      items: {
        KO: [
          'tp(Tazapay) 결제창: /checkout/{compId} 경로에서 가맹코드 인식 · 금액·이메일 입력 · api-dev 호스트 보정(인라인 카드 샌드박스 테스트)'
        ],
        EN: [
          'tp (Tazapay) pay page: resolve merchant from /checkout/{compId}, amount/email fields, api-dev host fix (inline card sandbox)'
        ],
        JP: [
          'tp(Tazapay)決済画面: /checkout/{compId}から加盟認識・金額/メール入力・api-dev補正（インラインカードsandbox）'
        ],
        CH: [
          'tp(Tazapay) 支付页：从 /checkout/{compId} 识别商户、金额/邮箱、api-dev 主机修正（内联卡沙盒）'
        ],
        TH: [
          'หน้าชำระ tp(Tazapay): อ่านร้านจาก /checkout/{compId} · ช่องจำนวน/อีเมล · แก้โฮสต์ api-dev (ทดสอบบัตรอินไลน์)'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['DV 가맹 6000000069 → /checkout/6000000069', '금액 입력 후 Pay → 카드 embed', '테스트카드 4556218578001529'] }],
        EN: [{ title: 'Check', steps: ['DV merchant 6000000069 → /checkout/6000000069', 'Enter amount → Pay → card embed', 'Test card 4556218578001529'] }],
        JP: [{ title: '確認', steps: ['DV加盟6000000069→/checkout/6000000069', '金額入力→Pay→カードembed', 'テストカード4556218578001529'] }],
        CH: [{ title: '确认', steps: ['DV 商户 6000000069 → /checkout/6000000069', '输入金额 → Pay → 卡 embed', '测试卡 4556218578001529'] }],
        TH: [{ title: 'ตรวจ', steps: ['ร้าน DV 6000000069 → /checkout/6000000069', 'ใส่จำนวน → Pay → การ์ด embed', 'บัตรทดสอบ 4556218578001529'] }]
      }
    },
    {
      version: '8.79', kind: 'minor', date: '2026-12-10',
      items: {
        KO: [
          'ICOPAY 개발 서버: https://dev.icopay.co.kr · https://api-dev.icopay.co.kr — 평소 배포는 Deploy-Dev, 라이브는 「라이브로 배포」만'
        ],
        EN: [
          'ICOPAY staging: https://dev.icopay.co.kr · https://api-dev.icopay.co.kr — daily Deploy-Dev; live only on explicit “deploy to live”'
        ],
        JP: [
          'ICOPAY開発: https://dev.icopay.co.kr · https://api-dev.icopay.co.kr — 通常はDeploy-Dev、本番は「ライブへデプロイ」のみ'
        ],
        CH: [
          'ICOPAY 开发服：https://dev.icopay.co.kr · https://api-dev.icopay.co.kr — 日常 Deploy-Dev；正式环境仅在「部署到线上」时'
        ],
        TH: [
          'ICOPAY dev: https://dev.icopay.co.kr · https://api-dev.icopay.co.kr — ปกติ Deploy-Dev · ไลฟ์เมื่อสั่ง「deploy to live」เท่านั้น'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['https://dev.icopay.co.kr 로그인', '평소 배포 후 개발만 바뀌는지', '라이브는 명시 배포 시에만'] }],
        EN: [{ title: 'Check', steps: ['Login https://dev.icopay.co.kr', 'Daily deploy hits staging only', 'Live only on explicit request'] }],
        JP: [{ title: '確認', steps: ['https://dev.icopay.co.kr ログイン', '通常デプロイは開発のみ', '本番は明示時のみ'] }],
        CH: [{ title: '确认', steps: ['登录 https://dev.icopay.co.kr', '日常部署只到开发', '线上仅明示时'] }],
        TH: [{ title: 'ตรวจ', steps: ['เข้า https://dev.icopay.co.kr', 'deploy ปกติไปแค่ dev', 'ไลฟ์เมื่อสั่งชัด'] }]
      }
    },
    {
      version: '8.78', kind: 'minor', date: '2026-12-10',
      items: {
        KO: [
          '본사정책→정산·영업일 탭 라벨: 「정산주기」→「정산관리설정」(신메뉴 표기와 통일)'
        ],
        EN: [
          'HQ Policy → Settlement/Biz-day tab label: Settlement cycle → Settlement admin (match new menu)'
        ],
        JP: [
          '本社政策→精算・営業日タブラベル:「精算サイクル」→「精算管理設定」(新メニュー表記に統一)'
        ],
        CH: [
          '总部政策→结算·营业日选项卡：「结算周期」→「结算管理设置」（与新菜单一致）'
        ],
        TH: [
          'นโยบาย HQ→ชำระ/วันทำการ แท็บ:「รอบชำระ」→「ตั้งค่าชำระบัญชี」(ให้ตรงเมนูใหม่)'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['본사정책 → 정산·영업일 → 정산관리설정 탭이 보이는지'] }],
        EN: [{ title: 'Check', steps: ['HQ Policy → Settlement/Biz-day → Settlement admin tab'] }],
        JP: [{ title: '確認', steps: ['本社政策→精算・営業日→精算管理設定タブ'] }],
        CH: [{ title: '确认', steps: ['总部政策→结算·营业日→结算管理设置'] }],
        TH: [{ title: 'ตรวจ', steps: ['นโยบาย HQ → ชำระ/วันทำการ → ตั้งค่าชำระบัญชี'] }]
      }
    },
    {
      version: '8.77', kind: 'minor', date: '2026-12-10',
      items: {
        KO: [
          '가맹 정책「총판·본사 따름」이면 종속 항목(거래명세서 발송 등) 비활성 · 「가맹 직접」이면 활성 — 수수료·보류율·QR·CRYPTO 커스텀 영역도 동일',
          '결제 요청(08) 30분 초과 시 전 PG 실패(99) 만료 보강: created_at Asia/Bangkok 통일·Instant 경과 판정·스케줄 2분 — KSNET 등 Zone 불일치로 「요청」고착 해소'
        ],
        EN: [
          'Merchant policy Follow HQ disables dependents (receipt email send, etc.); Direct enables — same for commission/hold/QR/CRYPTO custom blocks',
          'Pending(08) >30m → fail(99) for all PGs: unify created_at Asia/Bangkok, Instant age check, cron every 2m — fixes KSNET stuck REQUEST'
        ],
        JP: [
          '加盟「総販・本社に従う」時は従属項目(明細メール送信等)を無効・「加盟直接」で有効 — 手数料・保留・QR・CRYPTOも同様',
          '要求(08)30分超は全PG失敗(99): created_atをAsia/Bangkok統一・Instant判定・2分間隔 — KSNET等のREQUEST固着を解消'
        ],
        CH: [
          '商户「跟随总代/总部」时禁用从属项（回执邮件发送等）；「商户直接」时启用 — 手续费/保留/QR/CRYPTO 自定义区同理',
          '请求(08)超30分钟全 PG 失败(99)：created_at 统一 Asia/Bangkok、Instant 判定、每2分钟调度 — 修复 KSNET 等卡在请求'
        ],
        TH: [
          'นโยบายร้าน「ตามตัวแทนหลัก/HQ」จะปิดช่องตาม (ส่งอีเมลใบเสร็จ ฯลฯ) ·「ร้านตั้งเอง」จึงเปิด — ค่าธรรมเนียม/กันไว้/QR/CRYPTO เหมือนกัน',
          'สถานะขอ(08)เกิน 30 นาที → ล้มเหลว(99) ทุก PG: รวม created_at Asia/Bangkok · ตรวจ Instant · cron ทุก 2 นาที — แก้ KSNET ค้างคำขอ'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: [
          '업체관리 가맹 → 거래명세서: 정책을 총판·본사 따름으로 두면 발송 셀렉트가 비활성(회색)인지',
          '가맹 직접으로 바꾸면 발송(사용/미사용) 선택이 가능한지',
          '결제내역에서 30분 이상 「요청」인 건이 2분 주기 스케줄 후 「실패」·처리사유로 바뀌는지(전 PG)'
        ]}],
        EN: [{ title: 'Check', steps: [
          'Merchant receipt email: Follow HQ disables Send select (gray)',
          'Direct enables Send (Use / Unused)',
          'Payment list: REQUEST older than 30m becomes FAIL after cron (all PGs)'
        ]}],
        JP: [{ title: '確認', steps: [
          '加盟明細メール: 総販・本社に従うと送信セレクト無効',
          '加盟直接で送信選択可',
          '決済一覧: 30分超の要求が失敗になること'
        ]}],
        CH: [{ title: '确认', steps: [
          '商户回执邮件：跟随总代/总部时发送下拉禁用',
          '商户直接时可选择发送',
          '支付列表：超30分钟的请求变为失败'
        ]}],
        TH: [{ title: 'ตรวจ', steps: [
          'อีเมลใบเสร็จร้าน: ตาม HQ แล้วช่องส่งถูกปิด',
          'ร้านตั้งเองแล้วเลือกส่งได้',
          'รายการชำระ: คำขอเกิน 30 นาทีเป็นล้มเหลว'
        ]}]
      }
    },
    {
      version: '8.76', kind: 'minor', date: '2026-12-09',
      items: {
        KO: [
          '가맹 서버 통보: 수신통보의 NOTI PG 입구(/noti/ksnet·payso 등)로 ICOPAY 직송·HMAC 금지 — NOTI 미러→가맹 callback만(raw-body 서명 안정화)',
          'KSNET·PAYSO 대기만료·승인·후속무효: NOTI 경유 통보. 웹훅 서명 안내 문구 보강'
        ],
        EN: [
          'Merchant server notify: no ICOPAY direct HMAC POST to NOTI PG ingress (/noti/ksnet·payso) — NOTI mirror→merchant callback only (stable raw-body HMAC)',
          'KSNET·PAYSO pending-expire / approve / follow-up: notify via NOTI; webhook sign help text updated'
        ],
        JP: [
          '加盟サーバ通知: 受信通知のNOTI PG入口(/noti/ksnet·payso等)へICOPAY直送・HMAC禁止 — NOTIミラー→加盟callbackのみ(raw-body署名安定)',
          'KSNET・PAYSO待機期限切れ・承認・後続取消はNOTI経由。Webhook署名案内を補強'
        ],
        CH: [
          '商户服务器通知：禁止 ICOPAY 向接收通知里的 NOTI PG 入口(/noti/ksnet·payso)直送并带 HMAC — 仅 NOTI 镜像→商户 callback（稳定 raw-body 签名）',
          'KSNET·PAYSO 等待超时/批准/后续作废经 NOTI；Webhook 签名说明已更新'
        ],
        TH: [
          'แจ้งร้าน: ห้าม ICOPAY POST+HMAC ตรงไปทางเข้า NOTI PG (/noti/ksnet·payso) — ใช้มิเรอร์ NOTI→callback ร้านเท่านั้น (HMAC raw-body คงที่)',
          'KSNET·PAYSO หมดเวลารอ/อนุมัติ/ติดตาม: แจ้งผ่าน NOTI · อัปเดตข้อความลายเซ็น Webhook'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: [
          'KSNET 결제 성공 후 가맹이 NOTI 릴레이 1통만 받는지(이중 통보·서명 불일치 없음)',
          '대기 만료 실패 시에도 NOTI→가맹으로 FAILED 통보·X-Icopay-Signature 검증 가능',
          '수신통보 URL이 /noti/ksnet 이어도 ICOPAY 로그에 NOTI_PG_INGRESS_SKIPPED_USE_MIRROR'
        ]}],
        EN: [{ title: 'Check', steps: [
          'After KSNET paid: merchant gets one NOTI relay (no dual HMAC mismatch)',
          'Pending expire fail still reaches merchant via NOTI with verifiable signature',
          'If recv URL is /noti/ksnet, ICOPAY logs NOTI_PG_INGRESS_SKIPPED_USE_MIRROR'
        ]}],
        JP: [{ title: '確認', steps: [
          'KSNET成功後、加盟はNOTIリレー1通のみ',
          '待機期限切れ失敗もNOTI経由で署名検証可能',
          '受信URL=/noti/ksnetならSKIPログ'
        ]}],
        CH: [{ title: '确认', steps: [
          'KSNET 成功后商户仅收到一条 NOTI 转发',
          '等待超时失败仍经 NOTI 且可验签',
          '接收 URL=/noti/ksnet 时见 SKIP 日志'
        ]}],
        TH: [{ title: 'ตรวจ', steps: [
          'หลัง KSNET สำเร็จ ร้านได้รีเลย์ NOTI ครั้งเดียว',
          'หมดเวลารอล้มเหลวยังไปร้านผ่าน NOTI และตรวจลายเซ็นได้',
          'ถ้า URL รับ=/noti/ksnet จะมีล็อก SKIP'
        ]}]
      }
    },
    {
      version: '8.75', kind: 'minor', date: '2026-12-09',
      items: {
        KO: [
          '가맹 웹훅 서명 「실효」칸: 읽기 전용(회색)·직접 입력 불가. Y=파스텔 녹색, N=회색. 「본사설정 따름」이면 본사 실효 Y/N 그대로 표시'
        ],
        EN: [
          'Merchant webhook sign Effective field: read-only (gray), not editable. Y=pastel green, N=gray. Follow HQ shows HQ effective Y/N as-is'
        ],
        JP: [
          '加盟Webhook署名「実効」欄: 読み取り専用(灰)・入力不可。Y=パステル緑、N=灰。「本社設定に従う」は本社実効Y/Nをそのまま表示'
        ],
        CH: [
          '商户 Webhook 签名「实效」栏：只读（灰）、不可编辑。Y=淡绿，N=灰。「跟随总部」原样显示总部实效 Y/N'
        ],
        TH: [
          'ช่อง「ผลจริง」ลายเซ็น Webhook ร้าน: อ่านอย่างเดียว(เทา)·แก้ไม่ได้ Y=เขียวพาสเทล N=เทา · ตามสำนักงานใหญ่ แสดง Y/N ของ HQ ตามจริง'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: [
          '업체관리 → 가맹 상세 → 웹훅 서명 카드의 「실효」칸이 입력 불가(회색 계열)인지',
          '웹훅 서명=활성 → 실효 Y(파스텔 녹색), 비활성 → N(회색)',
          '본사설정 따름 → 본사 기본에 따른 Y/N이 실효에 표시되는지'
        ]}],
        EN: [{ title: 'Check', steps: [
          'Merchant detail → Webhook sign → Effective is read-only',
          'Active → Effective Y (pastel green); Inactive → N (gray)',
          'Follow HQ → Effective shows HQ Y/N'
        ]}],
        JP: [{ title: '確認', steps: [
          '加盟詳細→Webhook署名の実効が入力不可',
          '有効→Y(緑)、無効→N(灰)',
          '本社設定に従う→本社のY/N表示'
        ]}],
        CH: [{ title: '确认', steps: [
          '商户详情→Webhook 签名实效只读',
          '启用→Y（淡绿），停用→N（灰）',
          '跟随总部→显示总部 Y/N'
        ]}],
        TH: [{ title: 'ตรวจ', steps: [
          'รายละเอียดร้าน→ลายเซ็น Webhook ช่องผลจริงอ่านอย่างเดียว',
          'เปิด→Y (เขียว) / ปิด→N (เทา)',
          'ตาม HQ→แสดง Y/N ของ HQ'
        ]}]
      }
    },
    {
      version: '8.74', kind: 'minor', date: '2026-12-09',
      items: {
        KO: [
          '결제대행사 등록 기본정보에 FX(BOT·ECOS) 추가 — 목록에 FX 열 표시',
          'DP 환산: AUTO일 때 근원원가 FX를 따름. KSNET·TAZAPAY=ECOS(한국은행), 그 외=BOT(태국은행)으로 기존 원가 백필'
        ],
        EN: [
          'PG cost register: FX (BOT·ECOS) on basic info + FX column in list',
          'DP FX AUTO follows cost FX source; backfill KSNET·TAZAPAY=ECOS (BOK), others=BOT (Thailand)'
        ],
        JP: [
          '決済代行登録の基本情報にFX(BOT・ECOS)追加・一覧にFX列',
          'DP換算AUTOは原価FXに従う。KSNET・TAZAPAY=ECOS(韓国銀行)、他=BOT(タイ中央銀行)で既存を埋める'
        ],
        CH: [
          '收单方成本登记基本信息增加 FX(BOT·ECOS)，列表显示 FX 列',
          'DP 自动汇率跟随成本 FX；既有 KSNET·TAZAPAY=ECOS（韩国银行），其余=BOT（泰国）'
        ],
        TH: [
          'ลงทะเบียนต้นทุน PG: เพิ่ม FX (BOT·ECOS) ในข้อมูลพื้นฐาน + คอลัมน์ FX',
          'DP AUTO ตาม FX ของต้นทุน; เติม KSNET·TAZAPAY=ECOS (เกาหลี), อื่นๆ=BOT (ไทย)'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: [
          '연동·배포 → 결제대행사 등록 → 기본정보에서 FX=BOT/ECOS 선택·저장',
          '목록에 FX 열이 BOT 또는 ECOS로 보이는지',
          'KSNET·TAZAPAY 행이 ECOS인지, 기타는 BOT인지',
          'KSNET USDP 표시 JPY→청구 USD 견적이 ECOS(한국은행) 기준인지'
        ]}],
        EN: [{ title: 'Check', steps: [
          'Integration → PG cost register → set FX=BOT/ECOS and save',
          'List FX column shows BOT or ECOS',
          'KSNET·TAZAPAY = ECOS; others = BOT',
          'KSNET USDP JPY→USD quote uses ECOS (BOK)'
        ]}],
        JP: [{ title: '確認', steps: [
          '連携・配信 → 決済代行登録 → FX=BOT/ECOS を保存',
          '一覧のFX列がBOT/ECOS',
          'KSNET・TAZAPAY=ECOS、他=BOT',
          'KSNET USDP のJPY→USD見積がECOSか'
        ]}],
        CH: [{ title: '确认', steps: [
          '对接·部署 → 收单方成本登记 → 选择 FX=BOT/ECOS 并保存',
          '列表 FX 列为 BOT 或 ECOS',
          'KSNET·TAZAPAY=ECOS，其余=BOT',
          'KSNET USDP JPY→USD 报价走 ECOS'
        ]}],
        TH: [{ title: 'ตรวจ', steps: [
          'เชื่อมต่อ·ดีพลอย → ลงทะเบียนต้นทุน PG → เลือก FX=BOT/ECOS แล้วบันทึก',
          'คอลัมน์ FX แสดง BOT หรือ ECOS',
          'KSNET·TAZAPAY=ECOS ที่เหลือ=BOT',
          'KSNET USDP JPY→USD ใช้ ECOS'
        ]}]
      }
    },
    {
      version: '8.73', kind: 'minor', date: '2026-12-09',
      items: {
        KO: [
          '긴급: NOTI→ICOPAY pg-notify 경로 코드 KSNET(및 OMSPAY·PAYSO·Tazapay) 허용 — UNKNOWN_NOTIFY_TARGET「경로 코드 미등록」으로 노티 미러가 거절되던 문제 수정'
        ],
        EN: [
          'Hotfix: allow KSNET (and OMSPAY·PAYSO·Tazapay) on NOTI→ICOPAY pg-notify path — fixed UNKNOWN_NOTIFY_TARGET rejecting notify mirror'
        ],
        JP: [
          '緊急: NOTI→ICOPAY pg-notify の経路コード KSNET(およびOMSPAY・PAYSO・Tazapay)を許可 — UNKNOWN_NOTIFY_TARGETでノティミラーが拒否される不具合を修正'
        ],
        CH: [
          '紧急：允许 NOTI→ICOPAY pg-notify 路径码 KSNET（及 OMSPAY·PAYSO·Tazapay）— 修复 UNKNOWN_NOTIFY_TARGET 导致通知镜像被拒'
        ],
        TH: [
          'ด่วน: อนุญาตรหัสพาธ KSNET (และ OMSPAY·PAYSO·Tazapay) บน pg-notify NOTI→ICOPAY — แก้ UNKNOWN_NOTIFY_TARGET ที่ทำให้มิเรอร์โนติถูกปฏิเสธ'
        ]
      }
    },
    {
      version: '8.72', kind: 'minor', date: '2026-12-09',
      items: {
        KO: [
          'KSNET 가맹 API: 결제 성공 후 ICOPAY 완료화면에 머물지 않고 NOTI Result → 가맹 resultUrl 사이트백',
          '상품명 사용 3모드: 활성(직접입력)·미사용(PG 중립명 Online Payment)·가맹점 사용(API 상품명) — ICOPAY 전산 실명과 KSNET 전송명 분리'
        ],
        EN: [
          'KSNET merchant API: after paid, site-back via NOTI Result → merchant resultUrl (no stuck ICOPAY done page)',
          'Product name 3 modes: Active (form) · Off (neutral Online Payment to PG) · Merchant API name — ICOPAY keeps real name separately'
        ],
        JP: [
          'KSNET加盟API: 決済成功後ICOPAY完了画面に止まらず NOTI Result→加盟resultUrlへサイトバック',
          '商品名3モード: 有効(直接入力)・未使用(PGへ中立名Online Payment)・加盟API名 — ICOPAY内部実名とKSNET送信名を分離'
        ],
        CH: [
          'KSNET 商户 API：支付成功后经 NOTI Result→商户 resultUrl 回跳，不停留 ICOPAY 完成页',
          '商品名三模式：启用(直接输入)·未使用(PG 中立名 Online Payment)·商户 API 名 — ICOPAY 实名与 KSNET 发送分离'
        ],
        TH: [
          'KSNET API ร้าน: หลังจ่ายสำเร็จ กลับร้านผ่าน NOTI Result→resultUrl ไม่ค้างหน้าเสร็จ ICOPAY',
          'โหมดชื่อสินค้า 3 แบบ: เปิด (พิมพ์)·ปิด (ชื่อกลาง Online Payment ถึง PG)·ชื่อจาก API ร้าน — แยกชื่อจริงใน ICOPAY กับที่ส่ง KSNET'
        ]
      }
    },
    {
      version: '8.71', kind: 'minor', date: '2026-12-09',
      items: {
        KO: [
          'KSNET 복귀: k.payKey(승인키)를 주문번호로 오인해 「주문을 찾을 수 없습니다」가 나던 오류 수정',
          'callback 경로 주문번호 우선·authYn은 Y/N/X만 인정, 승인키 별도 추출 보강'
        ],
        EN: [
          'KSNET return: fixed mistaking k.payKey (approve key) for orderNo → “order not found”',
          'Prefer callback path orderNo; authYn only Y/N/X; stronger payKey extraction'
        ],
        JP: [
          'KSNET復帰: k.payKey(承認キー)を注文番号と誤認し「注文が見つかりません」になる不具合を修正',
          'callback経路の注文番号を優先、authYnはY/N/Xのみ、承認キー抽出を強化'
        ],
        CH: [
          'KSNET 回跳: 修复将 k.payKey（批准键）误当作订单号导致“找不到订单”',
          '优先 callback 路径订单号；authYn 仅认 Y/N/X；加强批准键提取'
        ],
        TH: [
          'KSNET กลับมา: แก้จับ k.payKey เป็นเลขคำสั่งซื้อแล้วขึ้น “ไม่พบคำสั่งซื้อ”',
          'ใช้เลขคำสั่งใน path ก่อน, authYn รับแค่ Y/N/X, ดึง payKey ให้ชัดขึ้น'
        ]
      }
    },
    {
      version: '8.70', kind: 'minor', date: '2026-12-09',
      items: {
        KO: [
          'KSNET 모바일·3DS 복귀 시 reCommConId(승인키) 수신 후 서버에서 바로 승인',
          '「Checking the payment result」에서 폴링만 하다 실패하던 문제 수정'
        ],
        EN: [
          'KSNET mobile/3DS return: approve on server when reCommConId (pay key) is received',
          'Fixed hang on “Checking the payment result” then fail after polling only'
        ],
        JP: [
          'KSNETモバイル・3DS復帰でreCommConId(承認キー)受信後にサーバーで即承認',
          '「Checking the payment result」でポーリングのみして失敗する問題を修正'
        ],
        CH: [
          'KSNET 移动/3DS 回跳收到 reCommConId（批准键）后由服务器直接批准',
          '修复停在 Checking the payment result 仅轮询后失败'
        ],
        TH: [
          'KSNET มือถือ/3DS กลับมาแล้วได้ reCommConId แล้วอนุมัติที่เซิร์ฟเวอร์ทันที',
          'แก้ค้างที่ Checking the payment result แล้วล้มเหลวหลังโพลอย่างเดียว'
        ]
      }
    },
    {
      version: '8.69', kind: 'minor', date: '2026-12-09',
      items: {
        KO: [
          'KSNET 3DS 후 api 루트(/)로 복귀 시 관리자 로그인 화면으로 떨어지던 오류 수정',
          '브라우저 복귀 URL을 /api/pay/ksnet/browser-return 으로 통일(PC·모바일), 루트 오인입도 결제창으로 재연결'
        ],
        EN: [
          'Fixed KSNET 3DS return to api root (/) dropping buyers on the admin login screen',
          'Unified browser return to /api/pay/ksnet/browser-return (PC+mobile); root misfires re-route to checkout'
        ],
        JP: [
          'KSNET 3DS後にapiルート(/)へ戻り管理ログイン画面になる不具合を修正',
          'ブラウザ復帰URLを /api/pay/ksnet/browser-return に統一(PC・モバイル)、ルート誤着も決済画面へ'
        ],
        CH: [
          '修复 KSNET 3DS 后回到 api 根路径(/) 落入管理登录页的问题',
          '浏览器回跳统一为 /api/pay/ksnet/browser-return（PC+移动）；误入根路径也导回支付页'
        ],
        TH: [
          'แก้ KSNET 3DS แล้วกลับ root api (/) แล้วเจอหน้าล็อกอินแอดมิน',
          'รวม URL กลับเป็น /api/pay/ksnet/browser-return (PC+มือถือ) และพา root ผิดทางกลับหน้าชำระ'
        ]
      }
    },
    {
      version: '8.68', kind: 'minor', date: '2026-12-09',
      items: {
        KO: [
          '월 거래액 약정: 금액·비율 빈칸 저장 시 「금액/비율 형식이 올바르지 않습니다」오류 수정(빈값=0)'
        ],
        EN: [
          'Volume commitment: fixed “invalid amount/rate format” when saving blank amount/rate fields (blank = 0)'
        ],
        JP: [
          '月取引額約定: 金額・比率が空欄の保存で「形式が正しくない」エラーになる不具合を修正(空=0)'
        ],
        CH: [
          '月交易额约定: 修复金额/比例留空保存时报“格式不正确”(空白按0处理)'
        ],
        TH: [
          'ข้อผูกพันยอดรายเดือน: แก้ข้อผิดพลาดรูปแบบจำนวน/% เมื่อช่องว่าง (ว่าง=0)'
        ]
      }
    },
    {
      version: '8.67', kind: 'minor', date: '2026-12-09',
      items: {
        KO: [
          '업체등록(이동 복사 포함): 로그인ID를 저장한 뒤 중복검사해 본인 ID를 「사용 중」으로 오인하던 오류 수정',
          '이동 복사 시 원본과 같은 로그인ID 입력·저장을 막고 새 ID 안내'
        ],
        EN: [
          'Company register (incl. move-copy): fixed false “login ID in use” after saving own ID before duplicate check',
          'Move-copy blocks reusing the source merchant login ID and prompts for a new one'
        ],
        JP: [
          '業者登録(移動コピー含む): ログインID保存後の重複検査で自IDを使用中と誤判定する不具合を修正',
          '移動コピー時、元と同じログインIDの入力・保存を防ぎ新IDを案内'
        ],
        CH: [
          '商户注册(含移动复制): 修复先保存登录ID再查重导致把自身判为“已占用”的错误',
          '移动复制禁止沿用原商户登录ID并提示使用新ID'
        ],
        TH: [
          'ลงทะเบียนร้าน(รวมย้ายคัดลอก): แก้ตรวจซ้ำหลังบันทึกแล้วคิดว่ารหัสตัวเองถูกใช้',
          'ย้ายคัดลอกห้ามใช้รหัสเข้าใช้ต้นทาง และแนะนำให้ใส่รหัสใหม่'
        ]
      }
    },
    {
      version: '8.66', kind: 'minor', date: '2026-12-09',
      items: {
        KO: [
          'KSNET·Eximbay 결제창 하드코딩 부제「해외·간편결제」제거',
          '상단 부제 비활성 시 언어 전환 후에도 다시 나타나지 않도록 수정'
        ],
        EN: [
          'Removed hardcoded KSNET/Eximbay subtitle “overseas / simple pay”',
          'Header subtitle stays hidden after language switch when set to Disabled'
        ],
        JP: [
          'KSNET・Eximbay決済の固定サブタイトル「海外・かんたん決済」を削除',
          '上部サブタイトル非活性時、言語切替後も再表示されないよう修正'
        ],
        CH: [
          '移除 KSNET/Eximbay 支付页硬编码副标题「海外·便捷支付」',
          '顶部副标题设为停用后，切换语言也不再显示'
        ],
        TH: [
          'ลบคำบรรทัดรองฮาร์ดโค้ด「ชำระต่างประเทศ/ง่าย」ในหน้า KSNET/Eximbay',
          'เมื่อปิดคำบรรทัดบน สลับภาษาแล้วยังไม่โชว์ซ้ำ'
        ]
      }
    },
    {
      version: '8.65', kind: 'minor', date: '2026-12-09',
      items: {
        KO: [
          '노티관리: PG=KSNET·PAYSO·Tazapay·QBANG 선택 시 정산대상이 JPAY/ChillPay로 잘못 나오던 오류 수정',
          'KSNET 선택 시 KSNET 전산 대상만 표시(없으면 노티 추가등록 안내)'
        ],
        EN: [
          'NOTI provision: fixed KSNET/PAYSO/Tazapay/QBANG wrongly listing JPAY/ChillPay ledger targets',
          'KSNET shows only KSNET ledger targets (or register guidance if none)'
        ],
        JP: [
          'ノティ管理: PG=KSNET・PAYSO・Tazapay・QBANGで全算対象がJPAY/ChillPayになる不具合を修正',
          'KSNET選択時はKSNET全算対象のみ(無ければ追加登録案内)'
        ],
        CH: [
          '通知管理：修复选 KSNET/PAYSO/Tazapay/QBANG 时账务目标误显示为 JPAY/ChillPay',
          '选 KSNET 时仅显示 KSNET 账务目标（无则提示追加登记）'
        ],
        TH: [
          'จัดการ NOTI: แก้เลือก KSNET/PAYSO/Tazapay/QBANG แล้วโชว์เป้าหมาย JPAY/ChillPay ผิด',
          'เลือก KSNET แสดงเฉพาะเป้าหมาย KSNET (ถ้าไม่มีจะแนะนำให้ลงทะเบียน)'
        ]
      }
    },
    {
      version: '8.64', kind: 'minor', date: '2026-12-09',
      items: {
        KO: [
          '가맹 상세·수정 저장 시 본인 로그인ID를 「사용 중」으로 잘못 막는 오류 수정',
          '로그인ID 중복확인·ID변경이 동일 가맹 소속 계정은 허용(excludeCompId)'
        ],
        EN: [
          'Fixed merchant detail save wrongly treating own login ID as already in use',
          'Login ID check / change allows the same merchant’s account (excludeCompId)'
        ],
        JP: [
          '加盟詳細保存で自ログインIDを使用中と誤判定する不具合を修正',
          'ログインID重複確認・変更は同一加盟のアカウントを許可(excludeCompId)'
        ],
        CH: [
          '修复商户详情保存时将本店登录ID误判为已占用',
          '登录ID查重/变更允许同一商户账号（excludeCompId）'
        ],
        TH: [
          'แก้บันทึกรายละเอียดร้านที่ติดว่า Login ID ตัวเองถูกใช้แล้ว',
          'ตรวจซ้ำ/เปลี่ยน Login ID อนุญาตบัญชีร้านเดียวกัน (excludeCompId)'
        ]
      }
    },
    {
      version: '8.63', kind: 'minor', date: '2026-12-09',
      items: {
        KO: [
          '「추가등록」→ 버튼명 「이동 복사」(관리자 전용, 가맹점 비노출)',
          '이동 복사는 업체등록 미리채움만 — 하단 [저장] 후에야 등록 반영',
          '이동 복사 세션 반영 실패 수정(대상 총판 상위 유지·성공 후 세션 삭제)'
        ],
        EN: [
          '“Additional registration” button renamed “Move copy” (admins only; hidden for merchants)',
          'Move copy only pre-fills registration — applied after bottom Save',
          'Fixed move-copy session apply (keep target parent; clear session only on success)'
        ],
        JP: [
          '「追加登録」ボタン名を「移動コピー」に(管理者専用・加盟非表示)',
          '移動コピーは登録の事前入力のみ — 下部[保存]後に反映',
          '移動コピーのセッション反映失敗を修正(対象総販維持・成功後に削除)'
        ],
        CH: [
          '「追加注册」按钮更名为「移动复制」（仅管理员；商户不显示）',
          '移动复制仅预填注册页 — 底部[保存]后才生效',
          '修复移动复制会话未生效（保留目标总代；成功后才清除会话）'
        ],
        TH: [
          'ปุ่ม「ลงทะเบียนเพิ่ม」→「ย้ายคัดลอก」(ผู้ดูแลเท่านั้น ซ่อนจากร้าน)',
          'ย้ายคัดลอกเติมล่วงหน้าเท่านั้น — มีผลหลังกด[บันทึก]ด้านล่าง',
          'แก้เซสชันย้ายคัดลอกไม่ติด (คงต้นสังกัดปลายทาง ล้างเซสชันเมื่อสำเร็จ)'
        ]
      },
      howTo: {
        KO: [{ title: '사용', steps: [
          '관리자: 원본 가맹 업체정보 → 「추가등록」에서 대상 총판 선택 → [이동 복사]',
          '업체등록에서 미리 채워진 항목·상위 확인, 로그인ID·비밀번호 입력',
          '하단 [저장]을 눌러야 신규 가맹으로 반영 (이동 복사만으로는 미등록)',
          '저장 후 수수료·결제대행사 설정'
        ]}],
        EN: [{ title: 'How to', steps: [
          'Admin: source merchant detail → Additional registration → choose target → Move copy',
          'On registration, confirm pre-filled fields/parent, enter login ID/password',
          'Press Save at the bottom to register (move copy alone does not create the merchant)',
          'Then set fees and PG'
        ]}],
        JP: [{ title: '使い方', steps: [
          '管理者: 元加盟情報→「追加登録」で対象総販選択→[移動コピー]',
          '登録で事前入力・上位を確認しログインID・パスワード入力',
          '下部[保存]で新規加盟として反映(移動コピーだけでは未登録)',
          '保存後に手数料・決済代行を設定'
        ]}],
        CH: [{ title: '用法', steps: [
          '管理员：原商户详情 →「追加注册」选择目标总代 →[移动复制]',
          '在注册页确认预填与上级，输入登录ID/密码',
          '必须点底部[保存]才注册（仅移动复制不会建档）',
          '保存后设置手续费与支付机构'
        ]}],
        TH: [{ title: 'วิธีใช้', steps: [
          'ผู้ดูแล: รายละเอียดร้านต้นทาง →「ลงทะเบียนเพิ่ม」เลือกตัวแทน →[ย้ายคัดลอก]',
          'ในหน้าลงทะเบียนตรวจข้อมูลที่เติมไว้/ต้นสังกัด กรอก Login ID/รหัสผ่าน',
          'ต้องกด[บันทึก]ด้านล่างจึงลงทะเบียน (ย้ายคัดลอกอย่างเดียวไม่สร้างร้าน)',
          'หลังบันทึกตั้งค่าธรรมเนียมและ PG'
        ]}]
      }
    },
    {
      version: '8.62', kind: 'minor', date: '2026-12-09',
      items: {
        KO: [
          '가맹 업체정보에 빨강 파스텔 「추가등록」 카드(기본정보↔가맹점 상세 사이)',
          '대상 총판 드롭다운 선택 + 더블확인 후 다른 총판으로 복사'
        ],
        EN: [
          'Merchant detail: red-pastel “Additional registration” card (between Basic and Merchant detail)',
          'Target distributor dropdown + double confirm before copy'
        ],
        JP: [
          '加盟情報に赤パステル「追加登録」カード(基本情報↔加盟詳細の間)',
          '対象総販ドロップダウン＋ダブル確認後にコピー'
        ],
        CH: [
          '商户详情新增红色粉彩「追加注册」卡片（基本信息与商户详细之间）',
          '目标总代下拉选择 + 双重确认后复制'
        ],
        TH: [
          'หน้ารายละเอียดร้าน: การ์ด「ลงทะเบียนเพิ่ม」โทนแดงพาสเทล (ระหว่างข้อมูลพื้นฐานกับรายละเอียดร้าน)',
          'เลือกตัวแทนปลายทางแบบดรอปดาวน์ + ยืนยันสองครั้งก่อนคัดลอก'
        ]
      }
    },
    {
      version: '8.61', kind: 'minor', date: '2026-12-09',
      items: {
        KO: [
          '「다른 총판으로 복사」 버튼을 가맹 업체정보 기본정보 카드 상단으로 이동(찾기 쉽게)'
        ],
        EN: [
          'Moved “Copy to another distributor” to the top of merchant Basic info card'
        ],
        JP: [
          '「別の総販へコピー」を加盟基本情報カード上部へ移動'
        ],
        CH: [
          '「复制到其他总代」移到商户基本信息卡片顶部'
        ],
        TH: [
          'ย้ายปุ่ม「คัดลอกไปตัวแทนหลักอื่น」ไปด้านบนการ์ดข้อมูลพื้นฐาน'
        ]
      }
    },
    {
      version: '8.60', kind: 'minor', date: '2026-12-09',
      items: {
        KO: [
          '가맹 「다른 총판으로 복사」: 업체상세→업체등록으로 기본·웹결제·정산방법 가져오기(대상 총판에서 등록)',
          '수수료·결제대행사·로그인은 복사하지 않음(저장 후 수동 설정). 기준통화는 대상 총판 상속'
        ],
        EN: [
          'Merchant “Copy to another distributor”: detail → registration imports basic/web-pay/settlement (register under target)',
          'Fees, PG bindings, and login are not copied (set after save). Base currency inherits from target distributor'
        ],
        JP: [
          '加盟「別の総販へコピー」: 詳細→登録で基本・WEB決済・精算方法を取込(対象総販配下で登録)',
          '手数料・決済代行・ログインは未コピー(保存後設定)。基準通貨は対象総販を継承'
        ],
        CH: [
          '商户「复制到其他总代」：详情→注册带入基本/网页支付/结算方式（在目标总代下注册）',
          '不复制手续费、支付机构、登录（保存后设置）。基准货币继承目标总代'
        ],
        TH: [
          'ร้าน「คัดลอกไปตัวแทนหลักอื่น」: รายละเอียด→ลงทะเบียน ดึงพื้นฐาน/เว็บเพย์/วิธีชำระ (ลงใต้ตัวแทนปลายทาง)',
          'ไม่คัดลอกค่าธรรมเนียม/PG/ล็อกอิน (ตั้งหลังบันทึก) สกุลฐานสืบทอดจากตัวแทนปลายทาง'
        ]
      },
      howTo: {
        KO: [{ title: '사용', steps: [
          '원본 가맹 업체정보 → 기본정보 상단 [다른 총판으로 복사]',
          '업체등록에서 상위=USD 총판(예: OTL JP USD) 선택·로그인 입력 후 저장',
          '저장 후 수수료·결제대행사 설정'
        ]}],
        EN: [{ title: 'How to', steps: [
          'Source merchant detail → Basic info top “Copy to another distributor”',
          'On registration, set parent = target distributor, enter login, save',
          'Then set fees and PG bindings'
        ]}],
        JP: [{ title: '使い方', steps: [
          '元加盟の情報→基本情報上部「別の総販へコピー」',
          '登録で上位=対象総販・ログイン入力後保存',
          '保存後に手数料・決済代行を設定'
        ]}],
        CH: [{ title: '用法', steps: [
          '原商户详情→基本信息顶部「复制到其他总代」',
          '注册页选择上级=目标总代、填写登录后保存',
          '保存后再设手续费与支付机构'
        ]}],
        TH: [{ title: 'วิธีใช้', steps: [
          'หน้ารายละเอียดร้าน → ด้านบนข้อมูลพื้นฐาน「คัดลอกไปตัวแทนหลักอื่น」',
          'หน้าลงทะเบียนเลือกต้นสังกัด=ตัวแทนปลายทาง กรอกล็อกอินแล้วบันทึก',
          'หลังบันทึกตั้งค่าธรรมเนียมและ PG'
        ]}]
      }
    },
    {
      version: '8.59', kind: 'minor', date: '2026-12-07',
      items: {
        KO: [
          'tp(Tazapay) 가맹별 결제수단 분리: 카드만·간편결제만·카카오만 등 (본사 허용 ∩ 가맹 tp수단)',
          '업체관리 → 결제대행사 설정 행에 「tp수단」 컬럼 · 빈값=본사설정 따름'
        ],
        EN: [
          'Per-merchant tp (Tazapay) method scope: card-only, wallets-only, Kakao-only, etc. (HQ ∩ merchant)',
          'Merchant PG binding table adds "tp methods" column; blank = Follow HQ'
        ],
        JP: [
          '加盟別tp(Tazapay)決済手段分離: カードのみ・ウォレットのみ・カカオのみ等(本社∩加盟)',
          '加盟決済代行設定に「tp手段」列。空=本社設定に従う'
        ],
        CH: [
          '按商户拆分 tp(Tazapay) 支付方式：仅卡、仅钱包、仅 Kakao 等（总部∩商户）',
          '商户结算机构绑定表新增「tp方式」列；空=跟随总部'
        ],
        TH: [
          'แยกวิธีชำระ tp(Tazapay) ต่อร้าน: บัตรอย่างเดียว / วอลเล็ตอย่างเดียว / Kakao เท่านั้น (HQ ∩ ร้าน)',
          'ตารางผูก PG ของร้านมีคอลัมน์ 「tp methods」 ว่าง=ตาม HQ'
        ]
      }
    },
    {
      version: '8.58', kind: 'minor', date: '2026-12-07',
      items: {
        KO: [
          'Tazapay 한국 간편결제(APM) 연동: 카카오페이·네이버페이·페이코·삼성페이(토스 제외)',
          '가맹 통합 checkout prepare에 paymentMethods 노출 · 결제창 수단 선택 후 APM은 리다이렉트',
          '본사 결제로직설정에 Tazapay 결제방식 ON/OFF · 가맹·구매자에는 ICOPAY 중립 유지'
        ],
        EN: [
          'Tazapay Korea APM: Kakao Pay, Naver Pay, PAYCO, Samsung Pay (Toss excluded)',
          'Merchant unified checkout prepare exposes paymentMethods; APM uses redirect after method pick',
          'HQ payment orchestration toggles Tazapay methods; merchants/buyers still see ICOPAY only'
        ],
        JP: [
          'Tazapay韓国APM連携: カカオペイ・ネイバーペイ・PAYCO・サムスンペイ(トス除外)',
          '加盟統一checkout prepareにpaymentMethods公開・APMは手段選択後リダイレクト',
          '本社決済ロジック設定でTazapay手段ON/OFF・加盟・購入者はICOPAY中立維持'
        ],
        CH: [
          'Tazapay 韩国 APM：Kakao Pay、Naver Pay、PAYCO、Samsung Pay（不含 Toss）',
          '商户统一 checkout prepare 返回 paymentMethods；APM 选手段后跳转',
          '总部支付编排可开关 Tazapay 方式；对商户/买家仍仅展示 ICOPAY'
        ],
        TH: [
          'Tazapay APM เกาหลี: Kakao Pay, Naver Pay, PAYCO, Samsung Pay (ไม่รวม Toss)',
          'prepare ของ checkout รวมร้านแสดง paymentMethods · APM รีไดเรกต์หลังเลือกวิธี',
          'ตั้งค่า HQ เปิด/ปิดวิธี Tazapay · ร้าน/ผู้ซื้อยังเห็นเฉพาะ ICOPAY'
        ]
      }
    },
    {
      version: '8.57', kind: 'minor', date: '2026-12-03',
      items: {
        KO: [
          '결제내역 검색 시 세부 결제대행사(KSNET USDP, PAYSO JPDP 등) 선택 시 해당 결제대행사 거래만 조회(목록 표시는 기존 대표명 유지)',
          '과거 거래에도 실제 결제대행사 코드(pg_cd) 1회 보정 적용',
          '결제대행사 설정 저장 시 앞 4자+*****+뒤 4자 마스킹 문자열 원문 저장 차단 보강'
        ],
        EN: [
          'Payment History search now filters accurately by specific PG agency code (e.g. KSNET USDP, PAYSO JPDP) while keeping the display column as the base vendor name',
          'Backfilled historical transactions with resolved pg_cd for granular search',
          'Hardened PG agency save guard to block first-4+*****+last-4 masked strings from overwriting raw keys'
        ],
        JP: [
          '決済履歴検索で個別決済代行コード（KSNET USDP、PAYSO JPDP等）指定時に該当取引のみ抽出（一覧表示は代表名を維持）',
          '過去取引にも実績決済代行コード（pg_cd）を1回補正適用',
          '決済代行設定保存時、先頭4+*****+末尾4マスク文字列の誤保存防止を補強'
        ],
        CH: [
          '支付明细按细分结算机构（如 KSNET USDP、PAYSO JPDP）筛选时仅返回对应机构交易（列表仍显示代表名称）',
          '为历史交易一次性回填实际结算机构代码（pg_cd）以支持细分查询',
          '加强结算机构保存校验，防止前4+*****+后4掩码覆盖原始密钥'
        ],
        TH: [
          'การค้นหาประวัติชำระเงินกรองตามรหัสผู้ให้บริการย่อย (เช่น KSNET USDP, PAYSO JPDP) ได้แม่นยำขึ้น โดยคงชื่อหลักในคอลัมน์แสดงผล',
          'เติมรหัส pg_cd ให้รายการย้อนหลังเพื่อให้ค้นหาแบบละเอียดได้',
          'เสริมการป้องกันไม่ให้ค่ามาสก์ 4 ตัวแรก+*****+4 ตัวท้าย ถูกบันทึกทับคีย์จริง'
        ]
      }
    },
    {
      version: '8.56', kind: 'minor', date: '2026-12-03',
      items: {
        KO: [
          '결제대행사 API Key·MD5 등 키 표시를 앞 4자 + ***** + 뒤 4자로 변경(구분 용이, 원문 미노출)',
          '키가 짧은 경우 노출 글자 수를 키 길이의 1/4 이하로 자동 제한'
        ],
        EN: [
          'PG agency API Key/MD5 display changed to first 4 + ***** + last 4 characters (easier to tell apart; raw value still hidden)',
          'For short keys, visible characters are automatically limited to 1/4 of the key length'
        ],
        JP: [
          '決済代行会社のAPI Key・MD5等の表示を先頭4文字+*****+末尾4文字に変更(区別しやすく、原文は非表示)',
          '短いキーは表示文字数をキー長の1/4以下に自動制限'
        ],
        CH: [
          '结算机构 API Key/MD5 等显示改为前4位+*****+后4位（便于区分，原文仍不显示）',
          '密钥较短时，显示位数自动限制为密钥长度的 1/4 以内'
        ],
        TH: [
          'การแสดง API Key/MD5 ของผู้ให้บริการชำระเงินเปลี่ยนเป็น 4 ตัวแรก + ***** + 4 ตัวท้าย (แยกแยะได้ง่าย, ค่าจริงยังซ่อนอยู่)',
          'สำหรับคีย์สั้น จำนวนตัวอักษรที่แสดงจะถูกจำกัดอัตโนมัติไม่เกิน 1/4 ของความยาวคีย์'
        ]
      }
    },
    {
      version: '8.55', kind: 'minor', date: '2026-12-02',
      items: {
        KO: [
          '결제내역 VIEW SETTING·헬로에 ADMIN 전용 「외부취소」 열 추가(기본 OFF, 총본사 일반·하위 조직 미노출)',
          '실행 시 1차 확인 → 사유 필수 입력 → 2차 최종 확인의 2단계 확인 후 무효(40) 동기화 및 NOTI 무효 통보'
        ],
        EN: [
          'Added ADMIN-only "External cancel" column to Payment History VIEW SETTING/Hello (default OFF; hidden from non-ADMIN users)',
          'Requires 2-step confirmation (1st confirm → required reason → 2nd final confirm) before syncing to Void (40) and notifying NOTI'
        ],
        JP: [
          '決済履歴 VIEW SETTING・Hello に ADMIN専用の「KSNET外部取消同期」列を追加(既定OFF、ADMIN以外には非表示)',
          '実行時は 1次確認 → 理由必須入力 → 2次最終確認の2段階確認後に無効(40)同期およびNOTI無効通知を実行'
        ],
        CH: [
          '在支付明细 VIEW SETTING·Hello 中新增仅限 ADMIN 的「KSNET外部取消同步」列(默认关，非 ADMIN 不可见)',
          '执行时需经过 1次确认 → 必填原因 → 2次最终确认的两步确认后，再执行作废(40)同步与 NOTI 通知'
        ],
        TH: [
          'เพิ่มคอลัมน์เฉพาะ ADMIN "ซิงค์ยกเลิกภายนอก KSNET" ใน VIEW SETTING·Hello ของประวัติชำระเงิน (ปิดเป็นค่าเริ่ม ซ่อนจากผู้ใช้ที่ไม่ใช่ ADMIN)',
          'ยืนยัน 2 ขั้นตอน (ยืนยันครั้งที่ 1 → กรอกเหตุผลจำเป็น → ยืนยันครั้งสุดท้าย) ก่อนซิงค์เป็นโมฆะ (40) และแจ้ง NOTI'
        ]
      }
    },
    {
      version: '8.54', kind: 'minor', date: '2026-12-02',
      items: {
        KO: [
          'KSNET 관리자에서 이미 취소된 거래를 ICOPAY에 동기화하는 무효 처리 추가(KSNET 취소 API 미호출, 가맹 통보·NOTI 무효 미러 포함, 관리자 전용)',
          'NOTI 미러 전송 실패 시 최대 3회 재시도하고, 최종 실패를 오류 로그로 남김'
        ],
        EN: [
          'Added KSNET external-cancel sync void: marks an already-cancelled KSNET transaction as void in ICOPAY without calling the KSNET cancel API (admin only; merchant notify and NOTI void mirror included)',
          'NOTI mirror retries up to 3 times on failure and logs a final failure as an error'
        ],
        JP: [
          'KSNET管理画面で既にキャンセル済みの取引をICOPAYへ同期する無効処理を追加(KSNETキャンセルAPIは呼ばない・管理者のみ・加盟店通知とNOTI無効ミラーを含む)',
          'NOTIミラー送信失敗時は最大3回再試行し、最終失敗はエラーログに記録'
        ],
        CH: [
          '新增KSNET外部取消同步作废：在ICOPAY中将已在KSNET取消的交易标记为作废，不调用KSNET取消API（仅管理员，含商户通知与NOTI作废镜像）',
          'NOTI镜像发送失败时最多重试3次，最终失败记录为错误日志'
        ],
        TH: [
          'เพิ่มการซิงค์โมฆะยกเลิกภายนอก KSNET: ทำเครื่องหมายธุรกรรมที่ยกเลิกใน KSNET แล้วเป็นโมฆะใน ICOPAY โดยไม่เรียก KSNET cancel API (เฉพาะผู้ดูแล รวมการแจ้งร้านค้าและมิเรอร์ NOTI)',
          'มิเรอร์ NOTI ลองส่งใหม่สูงสุด 3 ครั้งเมื่อล้มเหลว และบันทึกความล้มเหลวสุดท้ายเป็นบันทึกข้อผิดพลาด'
        ]
      }
    },
    {
      version: '8.53', kind: 'minor', date: '2026-12-02',
      items: {
        KO: [
          'KSNET 후속조치(자동무효·자동환불·강제환불) 시 ICOPAY 상태 변경을 NOTI /noti/ksnet 으로 통보(취소 웹훅 없음 보완)',
          'NOTI KSNET 취소 본문을 승인 오인 없이 무효·환불로 처리하고 노티거래내역 무효·환불 이력 기록·가맹 릴레이'
        ],
        EN: [
          'KSNET follow-up (auto void/refund/force refund) mirrors the ICOPAY status change to NOTI /noti/ksnet (no KSNET cancel webhook)',
          'NOTI treats KSNET cancel payloads as void/refund (not approval), logs void-refund history and relays to the merchant'
        ],
        JP: [
          'KSNET後続処理(自動無効・自動返金・強制返金)でICOPAYの状態変更をNOTI /noti/ksnetへ通知(KSNETキャンセルWebhookなしを補完)',
          'NOTIでKSNETキャンセルを承認と誤認せず無効・返金として処理し、通知履歴記録と加盟店リレー'
        ],
        CH: [
          'KSNET后续处理（自动作废、自动退款、强制退款）时，将ICOPAY状态变更镜像至NOTI /noti/ksnet（无KSNET取消Webhook的补充）',
          'NOTI将KSNET取消报文按作废/退款处理而非批准，记录作废退款历史并转发商户'
        ],
        TH: [
          'KSNET follow-up (auto void/refund/force refund) มิเรอร์การเปลี่ยนสถานะ ICOPAY ไป NOTI /noti/ksnet (เติมช่องว่างที่ไม่มี webhook ยกเลิกจาก KSNET)',
          'NOTI ประมวลผลข้อมูลยกเลิก KSNET เป็น void/refund (ไม่ใช่อนุมัติ) บันทึกประวัติและส่งต่อร้านค้า'
        ]
      }
    },
    {
      version: '8.52', kind: 'minor', date: '2026-11-30',
      items: {
        KO: [
          'PAYSO Void는 Post Back 재송이 없어(공식 가이드·실측) ICOPAY 무효·환불 후 NOTI /noti/payso 미러로 가맹 통보',
          '결제내역 무효·환불 상태가 가맹 아웃바운드에도 포함되도록 상태 코드 전송 범위 보완'
        ],
        EN: [
          'PAYSO Void has no Post Back resend (guideline/ops); ICOPAY mirrors void/refund to NOTI /noti/payso for merchant notify',
          'Pay-list void/refund statuses are included in merchant outbound notify'
        ],
        JP: [
          'PAYSO VoidはPost Back再送なし(公式・実測)。ICOPAY無効・返金後にNOTI /noti/paysoへミラーし加盟店通知',
          '決済一覧の無効・返金ステータスを加盟店アウトバウンドに含めるよう補完'
        ],
        CH: [
          'PAYSO作废无重新发送Post Back（指南与实测）；ICOPAY作废/退款后镜像至NOTI /noti/payso以通知商户',
          '支付列表作废/退款状态纳入商户出站通知'
        ],
        TH: [
          'PAYSO Void ไม่ส่ง Post Back ซ้ำ(คู่มือ/实测) — ICOPAY มิเรอร์ void/refund ไป NOTI /noti/payso เพื่อแจ้งร้าน',
          'สถานะ void/refund ในรายการชำระรวมใน outbound แจ้งร้านแล้ว'
        ]
      }
    },
    {
      version: '8.51', kind: 'minor', date: '2026-11-30',
      items: {
        KO: ['PAYSO 무효(Void): 성공 메시지(voided successfully)를 실패로 오인하던 응답 판정 수정', '이미 Void된 건은 Inquiry로 확인 후 ICOPAY 상태를 무효로 동기화'],
        EN: ['PAYSO void: treat voided successfully responses as success instead of failure', 'Already-voided deals sync ICOPAY to voided after Inquiry confirmation'],
        JP: ['PAYSO Void: voided successfully を成功として判定するよう修正', '既にVoid済みはInquiry確認後にICOPAYを無効同期'],
        CH: ['PAYSO作废：将 voided successfully 正确识别为成功', '已作废交易经Inquiry确认后同步ICOPAY为作废'],
        TH: ['PAYSO Void: ถือข้อความ voided successfully เป็นสำเร็จ ไม่ใช่ล้มเหลว', 'รายการที่ Void แล้วซิงก์สถานะ ICOPAY หลังยืนยันด้วย Inquiry']
      }
    },
    {
      version: '8.50', kind: 'minor', date: '2026-11-30',
      items: {
        KO: ['월 거래액 약정: 승인 거래 FIAT·QR·CRYPTO 합산, 미달 비율+고정 패널티, 면제월', '차기 월 첫 정산 미수금 FIFO 차감과 원가 CARD·QR 지급 추적'],
        EN: ['Monthly volume commitment: approved FIAT/QR/CRYPTO volume, percentage plus fixed shortfall penalty, exempt months', 'Next-month first-settlement receivable FIFO and CARD/QR cost payable tracking'],
        JP: ['月間取引額約定: 承認済FIAT・QR・CRYPTO合算、未達率+固定違約金、免除月', '翌月初回精算の未収金FIFO控除とCARD・QR原価支払追跡'],
        CH: ['月交易额承诺：仅批准的FIAT、QR、CRYPTO合计，不足比例加固定罚金及豁免月份', '次月首次结算应收款FIFO扣除及CARD、QR成本应付跟踪'],
        TH: ['ข้อผูกพันยอดรายเดือน: รวมเฉพาะ FIAT/QR/CRYPTO ที่อนุมัติ ค่าปรับเปอร์เซ็นต์บวกคงที่ และเดือนยกเว้น', 'หักลูกหนี้ FIFO ในการชำระครั้งแรกเดือนถัดไปและติดตามยอดต้นทุน CARD/QR']
      }
    },
    {
      version: '8.49',
      kind: 'minor',
      date: '2026-11-30',
      items: {
        KO: [
          '전산 후속조치 표: 활성·비활성·옵저버를 한 줄·작은 글씨로 표시하고 빨강/회색/노랑 파스텔로 구분',
          '「본사설정 따름」열 이름을 「기본값」으로 줄여 표 가독성 개선'
        ],
        EN: [
          'Ledger follow-up matrix: compact one-line ACTIVE/INACTIVE/OBSERVER selects with red/gray/yellow pastel tones',
          'Renamed Follow HQ column to Default for a narrower header'
        ],
        JP: [
          '全算後続表: 活性・非活性・オブザーバーを1行・小さめ文字で表示し赤/灰/黄パステルで区分',
          '「本社設定に従う」列を「基本値」に短縮して見やすさ改善'
        ],
        CH: [
          '账务后续表：活性/非活性/观察模式单行小号字显示，并以红/灰/黄粉彩区分',
          '将“跟随总部设置”列改为“默认值”以缩小列宽'
        ],
        TH: [
          'ตารางติดตามบัญชี: แสดง ACTIVE/INACTIVE/OBSERVER บรรทัดเดียวตัวเล็ก พร้อมโทนพาสเทลแดง/เทา/เหลือง',
          'เปลี่ยนชื่อคอลัมน์ตาม HQ เป็น ค่าเริ่มต้น เพื่อลดความกว้าง'
        ]
      }
    },
    {
      version: '8.48',
      kind: 'minor',
      date: '2026-11-30',
      items: {
        KO: [
          '결제대행사 후속조치를 원가 정책 기준 ACTIVE·INACTIVE·OBSERVER 3단계로 통합',
          '대행사 설정에 계약대행사·원가 결제코드를 표시하고, 전산 시간 경계표를 원가 정책별 편집으로 개편'
        ],
        EN: [
          'Unified processor follow-up controls under cost policies with ACTIVE, INACTIVE, and OBSERVER modes',
          'Agency settings now show contracted processor and cost code; ledger time windows are edited per cost policy'
        ],
        JP: [
          '決済代行の後続措置を原価政策基準のACTIVE・INACTIVE・OBSERVER 3段階に統合',
          '代行設定に契約代行・原価決済コードを表示し、全算時間境界表を原価政策別編集に刷新'
        ],
        CH: [
          '支付机构后续处理统一为成本政策下的 ACTIVE、INACTIVE、OBSERVER 三种模式',
          '机构设置显示签约机构与成本支付代码，账务时间边界改为按成本政策编辑'
        ],
        TH: [
          'รวมการติดตามของผู้ให้บริการตามนโยบายต้นทุนเป็น 3 โหมด ACTIVE, INACTIVE และ OBSERVER',
          'หน้าตั้งค่าแสดงผู้ให้บริการตามสัญญาและรหัสต้นทุน พร้อมแก้ช่วงเวลาบัญชีตามนโยบายต้นทุน'
        ]
      }
    },
    {
      version: '8.47',
      kind: 'minor',
      date: '2026-11-30',
      items: {
        KO: [
          '결제대행사 검색: 거래 van(실처리 PG)만 필터 — 가맹 바인딩 OR로 OMSPAY·CRYPTO 등이 섞이던 오탐 수정',
          '결제내역·일별집계·원가/대행 거래목록 공통 적용 (PAYSO JPDP 등 계열 코드→van PAYSO 매칭 유지)'
        ],
        EN: [
          'PG search: filter by transaction van only — fix merchant-binding OR that mixed OMSPAY/CRYPTO into PAYSO results',
          'Applied to pay list, daily summary, and agency cost txn lists (family codes like PAYSO JPDP still match van PAYSO)'
        ],
        JP: [
          '決済代行検索: 取引vanのみで絞込 — 加盟バインドORでOMSPAY・CRYPTOが混ざる誤表示を修正',
          '決済履歴・日別集計・原価/代行一覧に共通適用 (PAYSO JPDP等はvan PAYSOに対応)'
        ],
        CH: [
          '支付机构搜索：仅按交易 van 过滤 — 修复因商户绑定 OR 混入 OMSPAY/CRYPTO 的误显示',
          '支付明细、按日汇总、成本/机构交易列表统一适用（PAYSO JPDP 等仍匹配 van PAYSO）'
        ],
        TH: [
          'ค้นหาผู้ให้บริการ: กรองเฉพาะ van ของธุรกรรม — แก้ OR จาก binding ที่ปน OMSPAY/CRYPTO ในผล PAYSO',
          'ใช้กับรายการชำระ สรุปรายวัน และรายการต้นทุน/เอเจนซี (รหัสตระกูลเช่น PAYSO JPDP ยังจับ van PAYSO)'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['결제내역에서 결제대행사=PAYSO JPDP · 상태=성공 검색', '목록에 OMSPAY·CRYPTO 행이 없는지', 'PAYSO(van) 성공 건만 보이는지'] }],
        EN: [{ title: 'Check', steps: ['Pay list: PG=PAYSO JPDP + status=Success', 'No OMSPAY/CRYPTO rows', 'Only PAYSO van successes'] }],
        JP: [{ title: '確認', steps: ['決済履歴で代行=PAYSO JPDP・状態=成功', 'OMSPAY・CRYPTO行がない', 'van=PAYSOの成功のみ'] }],
        CH: [{ title: '确认', steps: ['支付明细选 PAYSO JPDP + 成功', '无 OMSPAY/CRYPTO 行', '仅 van=PAYSO 成功'] }],
        TH: [{ title: 'ตรวจ', steps: ['รายการชำระ: PG=PAYSO JPDP + สำเร็จ', 'ไม่มีแถว OMSPAY/CRYPTO', 'เห็นเฉพาะ van=PAYSO ที่สำเร็จ'] }]
      }
    },
    {
      version: '8.46',
      kind: 'minor',
      date: '2026-11-29',
      items: {
        KO: [
          '요청(08) 30분 만료: created_at(표준 TH)과 서울 now 비교로 수 분 만에 실패 처리되던 오탐 수정',
          '만료 시각을 원장 표준 벽시계 기준으로 맞춤 (PAYSO 등)'
        ],
        EN: [
          'Fix pending 30m expire false fail: Seoul now vs TH created_at caused expiry in minutes',
          'Expire cutoff uses ledger standard wall clock (PAYSO etc.)'
        ],
        JP: [
          '请求(08)30分満了の誤判定修正: 標準THのcreated_atとソウルnow比較で数分で失敗になっていた',
          '満了判定を台帳標準壁時計基準に (PAYSO等)'
        ],
        CH: [
          '修复请求(08)30分钟超时误判：标准TH的created_at与首尔now比较导致数分钟内失败',
          '超时截止改用台账标准墙钟（PAYSO等）'
        ],
        TH: [
          'แก้หมดเวลาคำขอ(08) 30 นาทีผิด: เทียบ created_at (TH) กับ now โซล ทำให้ล้มในไม่กี่นาที',
          'ใช้นาฬิกาผนังมาตรฐานบัญชีเป็นเกณฑ์ (PAYSO ฯลฯ)'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['PAYSO 요청 직후 수 분 내 실패로 안 바뀌는지', '실제 30분 무응답 후에만 만료되는지'] }],
        EN: [{ title: 'Check', steps: ['PAYSO pending is not failed within minutes', 'Expires only after ~30m without approval'] }],
        JP: [{ title: '確認', steps: ['PAYSO请求直後に数分で失敗にならない', '約30分無応答後のみ満了'] }],
        CH: [{ title: '确认', steps: ['PAYSO 请求后数分钟内不会误失败', '约 30 分钟无批准才超时'] }],
        TH: [{ title: 'ตรวจ', steps: ['PAYSO ไม่ล้มในไม่กี่นาทีหลังเริ่ม', 'หมดเวลาเมื่อไม่มีอนุมัติประมาณ 30 นาที'] }]
      }
    },
    {
      version: '8.45',
      kind: 'minor',
      date: '2026-11-28',
      items: {
        KO: [
          '원가검수: 적용건수·원가는 대사(대행사)만 — ICOPAY는 참고, 대사 없을 때 보강 적용 금지',
          '데이터출처 「대사없음(참고만)」표시 · 안내 문구 정리'
        ],
        EN: [
          'Cost audit: applied count/cost from acquirer recon only — ICOPAY reference, no fallback apply',
          'Data source label “no recon (ref only)” · notice copy updated'
        ],
        JP: [
          '原価検収: 適用件数・原価は代行突合のみ — ICOPAYは参考、突合なしで適用しない',
          'データ出典「突合なし(参考のみ)」・案内文整理'
        ],
        CH: [
          '成本检核：适用笔数/成本仅用收单对账 — ICOPAY 仅参考，无对账不套用',
          '数据来源「无对账(仅参考)」· 说明文案更新'
        ],
        TH: [
          'ตรวจต้นทุน: จำนวน/ต้นทุนใช้เฉพาะยอดกระทบยอด — ICOPAY อ้างอิงเท่านั้น ไม่นำมาใช้เมื่อไม่มีกระทบยอด',
          'แหล่งข้อมูล「ไม่มีกระทบยอด (อ้างอิง)」 · ปรับข้อความแนะนำ'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['대사 없는 행의 적용건수·원가가 0인지', 'ICOPAY건수는 참고로만 보이는지'] }],
        EN: [{ title: 'Check', steps: ['Rows without recon show applied count/cost 0', 'ICOPAY count is reference only'] }],
        JP: [{ title: '確認', steps: ['突合なし行の適用件数・原価が0', 'ICOPAY件数は参考のみ'] }],
        CH: [{ title: '确认', steps: ['无对账行适用笔数/成本为 0', 'ICOPAY 笔数仅作参考'] }],
        TH: [{ title: 'ตรวจ', steps: ['แถวไม่มีกระทบยอด จำนวน/ต้นทุนเป็น 0', 'จำนวน ICOPAY เป็นแค่ข้อมูลอ้างอิง'] }]
      }
    },
    {
      version: '8.44',
      kind: 'minor',
      date: '2026-11-28',
      items: {
        KO: [
          '결제내역 당일·전일·당월·1주·2주·전월 = 전산설정 운영 시간대(기본 JP) — PC 로컬 금지',
          '검색·거래일 컬럼은 운영일, 거래시간 1줄=운영·2줄·paid_at=표준(TH)'
        ],
        EN: [
          'Pay list Today/Prev/Month/weeks use HQ operational TZ (default JP) — not PC local',
          'Search & date column = operational day; time line1=op, line2 & paid_at=standard (TH)'
        ],
        JP: [
          '決済履歴の当日・前日・当月・1/2週・前月=電算の運用TZ(既定JP) — PCローカル禁止',
          '検索・取引日列=運用日、時刻1行=運用・2行とpaid_at=標準(TH)'
        ],
        CH: [
          '支付明细今日/昨日/本月/1·2周/上月=账务运营时区(默认JP)—禁止PC本地',
          '搜索与日期列=运营日；时间第1行=运营，第2行与 paid_at=标准(TH)'
        ],
        TH: [
          'รายการชำระ วันนี้/เมื่อวาน/เดือนนี้/1·2 สัปดาห์/เดือนก่อน = โซนปฏิบัติการ HQ (ค่าเริ่ม JP) — ห้ามเวลาเครื่อง',
          'ค้นหาและคอลัมน์วัน = วันปฏิบัติการ เวลาบรรทัด1=ปฏิบัติการ บรรทัด2 และ paid_at=มาตรฐาน (TH)'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['전산·동기화 운영=JP 일 때 결제내역 당일이 JP 달력인지', '태국 PC에서도 당일이 JP와 같은지'] }],
        EN: [{ title: 'Check', steps: ['With operational=JP, pay-list Today follows JP calendar', 'Same on a Thailand PC'] }],
        JP: [{ title: '確認', steps: ['運用=JPなら決済履歴の当日がJP暦', 'タイPCでも同じ'] }],
        CH: [{ title: '确认', steps: ['运营=JP 时支付明细“今日”为日本日历', '泰国电脑上也应相同'] }],
        TH: [{ title: 'ตรวจ', steps: ['เมื่อปฏิบัติการ=JP ปุ่มวันนี้ตามปฏิทิน JP', 'ใช้ PC ไทยก็ต้องเหมือนกัน'] }]
      }
    },
    {
      version: '8.43',
      kind: 'minor',
      date: '2026-11-28',
      items: {
        KO: [
          'PAYSO 승인시각 +7시간 오류 수정 — orderDateTime 의 Z를 UTC로 읽던 문제(포털·CSV와 불일치)',
          '기존 PAYSO 승인 건 paid_at DB 일괄 보정(+7h/+2h) · 포털 Date와 동일 태국 벽시계 저장'
        ],
        EN: [
          'Fix PAYSO paid_at +7h — do not treat orderDateTime Z as UTC (match portal/CSV)',
          'One-shot DB correct existing PAYSO paid_at (+7h/+2h) to Thailand wall clock'
        ],
        JP: [
          'PAYSO承認時刻+7時間修正 — orderDateTimeのZをUTC扱いしない(ポータル/CSV一致)',
          '既存PAYSO承認のpaid_atをDB一括補正(+7h/+2h)・タイ壁時計で保存'
        ],
        CH: [
          '修复 PAYSO 批准时间 +7 小时 — orderDateTime 的 Z 不按 UTC 解读（与门户/CSV 一致）',
          '一次性校正已有 PAYSO paid_at（+7h/+2h）为泰国墙钟'
        ],
        TH: [
          'แก้เวลาอนุมัติ PAYSO +7 ชม. — ไม่ตีความ Z ของ orderDateTime เป็น UTC (ตรงพอร์ทัล/CSV)',
          'แก้ paid_at เดิมใน DB ครั้งเดียว (+7/+2 ชม.) เป็นนาฬิกาไทย'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['결제내역 PAYSO 시각이 Payso 포털 Date/Payment Date 와 초 단위로 같은지(태국 표시)'] }],
        EN: [{ title: 'Check', steps: ['PAYSO pay list time matches Payso portal Date/Payment Date (TH display)'] }],
        JP: [{ title: '確認', steps: ['決済履歴のPAYSO時刻がポータルDateと一致(タイ表示)'] }],
        CH: [{ title: '确认', steps: ['支付明细 PAYSO 时间与门户 Date 一致（泰国显示）'] }],
        TH: [{ title: 'ตรวจ', steps: ['เวลา PAYSO ในรายการชำระตรง Date บนพอร์ทัล (แสดง TH)'] }]
      }
    },
    {
      version: '8.42',
      kind: 'minor',
      date: '2026-11-28',
      items: {
        KO: [
          'PAYSO 승인시각(paid_at) +2시간 오류 수정 — JVM 시각 대신 원장 표준(TH) 벽시계·orderDateTime 저장',
          'Inquiry/카드보강 시 orderDateTime 으로 기존 오저장 건 자동 정정'
        ],
        EN: [
          'Fix PAYSO paid_at +2h bug — store ledger standard (TH) wall clock / orderDateTime, not JVM now',
          'Inquiry/card enrich auto-corrects existing wrong paid_at from orderDateTime'
        ],
        JP: [
          'PAYSO承認時刻(+2時間)不具合修正 — JVMではなく台帳標準(TH)壁時計・orderDateTimeを保存',
          'Inquiry/カード補完で既存の誤ったpaid_atをorderDateTimeで自動補正'
        ],
        CH: [
          '修复 PAYSO 批准时间 +2 小时错误 — 存台账标准(TH)墙钟/orderDateTime，不用 JVM now',
          'Inquiry/卡补全时用 orderDateTime 自动纠正已错存记录'
        ],
        TH: [
          'แก้เวลาอนุมัติ PAYSO +2 ชม. — บันทึกนาฬิกาผนังมาตรฐาน (TH)/orderDateTime ไม่ใช่ JVM',
          'Inquiry/เติมการ์ด แก้ paid_at ที่ผิดด้วย orderDateTime อัตโนมัติ'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['신규 PAYSO 승인 건의 거래시간이 Payso 포털·Inquiry 와 동일한지', '통합내역 조회 후 기존 +2시간 건이 정정되는지'] }],
        EN: [{ title: 'Check', steps: ['New PAYSO paid time matches Payso portal/Inquiry', 'After Inquiry, old +2h rows are corrected'] }],
        JP: [{ title: '確認', steps: ['新規PAYSO承認時刻がポータル/Inquiryと一致', 'Inquiry後に+2時間ずれが補正される'] }],
        CH: [{ title: '确认', steps: ['新 PAYSO 批准时间与门户/Inquiry 一致', 'Inquiry 后旧 +2 小时记录被纠正'] }],
        TH: [{ title: 'ตรวจ', steps: ['เวลาอนุมัติ PAYSO ใหม่ตรงพอร์ทัล/Inquiry', 'หลัง Inquiry แถว +2 ชม. เดิมถูกแก้'] }]
      }
    },
    {
      version: '8.41',
      kind: 'minor',
      date: '2026-11-28',
      items: {
        KO: [
          '통합체크: PAYSO(대행사) 더블클릭 상세가 비던 문제 수정 · 일별 집계와 동일 일자·시간대 기준',
          '전체 모드 ICOPAY 상세는 짝 대행사(PG)로 필터'
        ],
        EN: [
          'Integrated check: fix empty PAYSO detail on double-click · same day/timezone as summary',
          'All mode: ICOPAY detail filters by paired acquirer'
        ],
        JP: [
          '統合チェック: PAYSO行ダブルクリック詳細が空になる不具合修正 · 日次集計と同じ日付基準',
          '全体モードのICOPAY詳細は対の代行でフィルタ'
        ],
        CH: [
          '整合检查：修复PAYSO双击详情为空 · 与日汇总同一日期/时区',
          '全部模式下ICOPAY详情按配对收单过滤'
        ],
        TH: [
          'เช็ครวม: แก้รายละเอียด PAYSO ดับเบิลคลิกว่าง · ใช้วัน/โซนเดียวกับสรุป',
          'โหมดทั้งหมด: รายละเอียด ICOPAY กรองตามผู้รับชำระคู่'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['통합체크에서 PAYSO 행 더블클릭 시 요약 건수와 맞게 상세가 나오는지', 'ICOPAY 행은 실패 등 적재 건만 나오는지'] }],
        EN: [{ title: 'Check', steps: ['PAYSO double-click detail matches summary count', 'ICOPAY shows stored txns only'] }],
        JP: [{ title: '確認', steps: ['PAYSO詳細が集計件数と一致', 'ICOPAYは登録取引のみ'] }],
        CH: [{ title: '确认', steps: ['PAYSO详情与汇总笔数一致', 'ICOPAY仅已落库交易'] }],
        TH: [{ title: 'ตรวจ', steps: ['รายละเอียด PAYSO ตรงจำนวนสรุป', 'ICOPAY เห็นเฉพาะที่บันทึก'] }]
      }
    },
    {
      version: '8.40',
      kind: 'minor',
      date: '2026-11-28',
      items: {
        KO: [
          '통합체크·원가검수: 「무건수노출」드롭다운(미사용/사용) · 결제대행사와 동일 크기'
        ],
        EN: [
          'Integrated check & Cost audit: Show-zero-counts dropdown (Off/On) · same size as acquirer'
        ],
        JP: [
          '統合チェック・原価検収: 「件数0表示」ドロップダウン(未使用/使用) · 代行と同じ幅'
        ],
        CH: [
          '整合检查·成本检核：「显示0笔」下拉(未使用/使用) · 与收单同宽'
        ],
        TH: [
          'เช็ครวม·ตรวจต้นทุน: ดรอปดาวน์「แสดงจำนวน 0」(ไม่ใช้/ใช้) · ขนาดเท่าผู้รับชำระ'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['무건수노출 기본=미사용(0건 숨김)', '사용 선택 후 검색 시 빈 행 표시'] }],
        EN: [{ title: 'Check', steps: ['Show zero counts default Off', 'On + search shows empty rows'] }],
        JP: [{ title: '確認', steps: ['件数0表示は既定未使用', '使用+検索で空行'] }],
        CH: [{ title: '确认', steps: ['显示0笔默认未使用', '使用后搜索见空行'] }],
        TH: [{ title: 'ตรวจ', steps: ['แสดงจำนวน 0 ค่าเริ่มต้น=ไม่ใช้', 'ใช้แล้วค้นหาเห็นแถวว่าง'] }]
      }
    },
    {
      version: '8.39',
      kind: 'minor',
      date: '2026-11-28',
      items: {
        KO: [
          '통합체크·원가검수: 기본은 건수 0 행 숨김 · 「건수 0 포함」체크 시 모두 표시'
        ],
        EN: [
          'Integrated check & Cost audit: hide zero-count rows by default · Include zero counts shows all'
        ],
        JP: [
          '統合チェック・原価検収: 既定で件数0行を非表示 · 「件数0も表示」で全表示'
        ],
        CH: [
          '整合检查·成本检核：默认隐藏0笔行 · 勾选「含0笔」显示全部'
        ],
        TH: [
          'เช็ครวม·ตรวจต้นทุน: ค่าเริ่มต้นซ่อนแถวจำนวน 0 · ติ๊ก「รวมจำนวน 0」แสดงทั้งหมด'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['통합체크·원가검수 기본 조회 시 0건 행이 안 보이는지', '「건수 0 포함」체크 후 검색하면 빈 행도 나오는지'] }],
        EN: [{ title: 'Check', steps: ['Default search hides zero rows', 'With Include zero counts, empty rows appear'] }],
        JP: [{ title: '確認', steps: ['既定検索で0行が消えるか', '件数0も表示ONで空行が出るか'] }],
        CH: [{ title: '确认', steps: ['默认查询不显示0笔行', '勾选含0笔后空行出现'] }],
        TH: [{ title: 'ตรวจ', steps: ['ค้นหาเริ่มต้นไม่โชว์แถว 0', 'ติ๊กแล้วเห็นแถวว่าง'] }]
      }
    },
    {
      version: '8.38',
      kind: 'minor',
      date: '2026-11-28',
      items: {
        KO: [
          '검수관리: 「통합」→「전체」, 「당일 통합」제거 · 결제개요·대행수수료 기본=당일+전체',
          '통합체크·원가검수: 「전체」=전 대행사 일자 행 나열'
        ],
        EN: [
          'Inspect: Integrated→All, remove Today-integrated · Overview/Agency fee default=today+all',
          'Integrated check & Cost audit: All lists every acquirer day-row'
        ],
        JP: [
          '検収: 統合→全体、当日統合削除 · 概要/代行手数料は当日+全体が既定',
          '統合チェック・原価検収: 全体=全代行を行で列挙'
        ],
        CH: [
          '检核：整合→全部，移除当日整合 · 概览/代行费默认=当日+全部',
          '整合检查·成本检核：全部=各收单按日行列出'
        ],
        TH: [
          'ตรวจ: รวม→ทั้งหมด ลบรวมวัน · ภาพรวม/ค่าธรรมเนียมตัวแทน ค่าเริ่มต้น=วันนี้+ทั้งหมด',
          'เช็ครวม·ตรวจต้นทุน: ทั้งหมด=แถวรายวันทุกผู้รับชำระ'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['검수관리 결제개요·대행수수료 진입 시 당일·전체', '통합체크·원가검수에서 전체 선택'] }],
        EN: [{ title: 'Check', steps: ['Overview/agency fee open as today+all', 'Pick All on check/cost audit'] }],
        JP: [{ title: '確認', steps: ['概要/代行は当日+全体', 'チェック/原価で全体'] }],
        CH: [{ title: '确认', steps: ['概览/代行默认当日全部', '检查/成本选全部'] }],
        TH: [{ title: 'ตรวจ', steps: ['เปิดภาพรวม=วันนี้ทั้งหมด', 'เลือกทั้งหมดที่เช็ค/ต้นทุน'] }]
      }
    },
    {
      version: '8.37',
      kind: 'minor',
      date: '2026-11-28',
      items: {
        KO: [
          '결제대행사 등록(원가): 목록 「비고」열·삭제·수정/저장/삭제 2단 확인 · 연결 설정 있으면 삭제 거부',
          '결제대행사 설정 목록에 대행사명 표시 · 엔드포인트 열 폭 축소',
          '업체 결제대행사 추가: 사용만 선택 · 이미 묶인 미사용은 예외 유지'
        ],
        EN: [
          'PG cost register: Remarks column, delete, double-confirm · refuse delete if linked',
          'PG settings list shows cost name · narrower endpoints column',
          'Merchant PG add: use=Y only · keep unused already bound'
        ],
        JP: [
          '決済代行登録: 備考列・削除・二重確認 · 連携あれば削除拒否',
          '決済代行設定に代行名 · エンドポイント列を縮小',
          '加盟店追加: 使用のみ · 既存未使用は例外維持'
        ],
        CH: [
          '收单成本登记：备注列·删除·双重确认 · 有关联则拒删',
          '收单设置列表显示代行名 · 收窄端点列',
          '商户新增：仅使用 · 已绑未用保留'
        ],
        TH: [
          'ลงทะเบียนต้นทุน PG: คอลัมน์หมายเหตุ·ลบ·ยืนยัน 2 ครั้ง · ปฏิเสธถ้ามีการเชื่อม',
          'รายการตั้งค่า PG แสดงชื่อต้นทุน · แคบคอลัมน์ endpoint',
          'เพิ่ม PG ร้าน: เฉพาะใช้ · คงที่ผูกไว้แล้วแม้ไม่ใช้'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['연동·배포→결제대행사 등록에서 삭제·2단확인', '결제대행사 설정에 대행사명', '업체관리 결제대행사 추가 콤보=사용만'] }],
        EN: [{ title: 'Check', steps: ['Deploy→PG cost register delete/confirm', 'PG settings cost name column', 'Merchant add combo=use only'] }],
        JP: [{ title: '確認', steps: ['登録画面の削除・確認', '設定一覧の代行名', '加盟店コンボ=使用のみ'] }],
        CH: [{ title: '确认', steps: ['成本登记删除/确认', '设置列表代行名', '商户下拉仅使用'] }],
        TH: [{ title: 'ตรวจ', steps: ['หน้าต้นทุน ลบ/ยืนยัน', 'คอลัมน์ชื่อต้นทุน', 'คอมโบร้าน=ใช้เท่านั้น'] }]
      }
    },
    {
      version: '8.36',
      kind: 'minor',
      date: '2026-11-28',
      items: {
        KO: [
          '후속조치 수수료 분리: 무효처리=무효수수료 · 수동무효=수무효수수료(신규) · 이메일무효=이무효수수료 · 환불처리=환불수수료 · 수동환불=수환불수수료(신규) · 강제환불=차지백',
          '본사 기본수수료·가맹 수수료·결제대행사 등록 수수료 카드에 수무효·이무효·수환불 반영 · 정책목록 기타열 1개'
        ],
        EN: [
          'Follow-up fees split: Auto void / Manual void (new) / Email void / Auto refund / Manual refund (new) / Force=chargeback',
          'HQ default + merchant + PG cost register cards updated · policy list Extra cols reduced to 1'
        ],
        JP: [
          '後続手数料分離: 自動無効/手動無効(新規)/メール無効/自動返金/手動返金(新規)/強制=チャージバック',
          '本社基本・加盟・決済代行登録に反映 · 一覧のその他列を1つに'
        ],
        CH: [
          '后续手续费分离：自动无效/手动无效(新)/邮件无效/自动退款/手动退款(新)/强制=拒付',
          '总部默认·商户·收单登记已更新 · 列表其他列减为1'
        ],
        TH: [
          'แยกค่าธรรมเนียมหลังชำระ: ยกเลิกอัตโนมัติ/มือ(ใหม่)/อีเมล/คืนอัตโนมัติ/มือ(ใหม่)/บังคับ=chargeback',
          'อัปเดตค่าธรรมเนียม HQ·ร้าน·ลงทะเบียน PG · คอลัมน์อื่นๆ เหลือ 1'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['본사정책→수수료설정에 수무효·이무효·수환불', '연동·배포→결제대행사 등록 수수료 카드', '후속조치 발생 시 해당 수수료 차감'] }],
        EN: [{ title: 'Check', steps: ['HQ fee settings new rows', 'PG cost register fee card', 'Follow-up deducts matching fee'] }],
        JP: [{ title: '確認', steps: ['本社手数料に手無・メ無・手返', '決済代行登録', '後続で該当手数料'] }],
        CH: [{ title: '确认', steps: ['总部手续费新行', '收单登记', '后续扣对应费'] }],
        TH: [{ title: 'ตรวจ', steps: ['ค่าธรรมเนียม HQ', 'ลงทะเบียน PG', 'หักตามเหตุการณ์'] }]
      }
    },
    {
      version: '8.35',
      kind: 'minor',
      date: '2026-11-28',
      items: {
        KO: [
          '연동·배포 사이드바(Layout B): 결제대행사 등록 → 결제대행사 설정 순서로 수정(등록이 먼저)'
        ],
        EN: [
          'Deploy sidebar (Layout B): PG cost register before PG agency settings'
        ],
        JP: [
          '連携・配信サイドバー(Layout B): 決済代行登録→設定の順(登録が先)'
        ],
        CH: [
          '对接·发布侧栏(Layout B)：收单登记在收单设置之前'
        ],
        TH: [
          'แถบด้านข้าง เผยแพร่ (Layout B): ลงทะเบียนต้นทุน PG ก่อนตั้งค่า PG'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['연동·배포 메뉴에서 「결제대행사 등록」이 「결제대행사 설정」보다 위에 있는지'] }],
        EN: [{ title: 'Check', steps: ['Under Deploy, PG cost register appears above PG agency settings'] }],
        JP: [{ title: '確認', steps: ['連携・配信で登録が設定より上'] }],
        CH: [{ title: '确认', steps: ['对接·发布中登记在设置上方'] }],
        TH: [{ title: 'ตรวจ', steps: ['ในเมนูเผยแพร่ ลงทะเบียนอยู่เหนือตั้งค่า'] }]
      }
    },
    {
      version: '8.34',
      kind: 'minor',
      date: '2026-11-28',
      items: {
        KO: [
          '결제대행사 등록 기본정보: 라벨·입력 여백을 본사정책 폼과 동일하게 정리',
          '「사용」→「운영유무」(필수)로 변경·맨 앞 배치 · 「멀티」→「멀티유무」',
          '필드 순서: 운영유무·대행사명·계약대행사·결제코드·부가세율 / 멀티유무·표시통화·청구통화·롤링·보류일수 / 정산주기 / 정책비고'
        ],
        EN: [
          'PG cost register Basic info: label–input spacing matches HQ policy forms',
          'Renamed Use → Operational status (required, first) · Multi → Multi status',
          'Field order: operational · agency · contract · pay code · VAT / multi · display · charge · rolling · hold / settle / remark'
        ],
        JP: [
          '決済代行登録 基本情報: ラベル・入力余白を本社ポリシーフォームと統一',
          '「使用」→「運用有無」(必須・先頭) · 「マルチ」→「マルチ有無」',
          '並び: 運用・代行名・契約・決済コード・付加税 / マルチ・表示・請求・ローリング・保留 / 精算 / 備考'
        ],
        CH: [
          '收单登记基本信息：标签与输入间距与总部政策表单一致',
          '「使用」→「运营状态」(必填、置顶) · 「多币种」→「多币种有无」',
          '顺序：运营·机构名·签约·支付码·增值税 / 多币种·显示·扣款·滚动·保留 / 结算 / 备注'
        ],
        TH: [
          'ลงทะเบียนต้นทุน PG ข้อมูลพื้นฐาน: ช่องว่างป้าย–ช่องกรอกเท่าฟอร์ม HQ',
          'เปลี่ยน ใช้งาน → สถานะใช้งาน (จำเป็น อยู่หน้า) · มัลติ → สถานะมัลติ',
          'ลำดับ: สถานะ·ชื่อ·สัญญา·รหัส·VAT / มัลติ·แสดง·เรียกเก็บ·โรลลิ่ง·พัก / ชำระ / หมายเหตุ'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['연동·배포 → 결제대행사 등록 → 기본정보', '운영유무가 맨 앞·필수(*)인지', '라벨과 입력창 사이 여백이 본사정책과 비슷한지'] }],
        EN: [{ title: 'Check', steps: ['Deploy → PG cost register → Basic info', 'Operational status first + required', 'Label–input spacing like HQ forms'] }],
        JP: [{ title: '確認', steps: ['連携・配信→決済代行登録→基本情報', '運用有無が先頭・必須', 'ラベル余白'] }],
        CH: [{ title: '确认', steps: ['对接·发布→收单登记→基本信息', '运营状态置顶且必填', '标签间距'] }],
        TH: [{ title: 'ตรวจ', steps: ['เผยแพร่→ลงทะเบียนต้นทุน PG→ข้อมูลพื้นฐาน', 'สถานะใช้งานอยู่หน้าและจำเป็น', 'ช่องว่างป้าย'] }]
      }
    },
    {
      version: '8.33',
      kind: 'minor',
      date: '2026-11-28',
      items: {
        KO: [
          '검수관리 메뉴: 통합체크 → 결제개요 → 원가검수 → 대행수수료',
          '대행수수료 복원: 결제내역(ICOPAY) 건별 원가 계산 유지',
          '원가검수 신규: 대사(대행사 일별) 우선 · 없으면 결제내역 보강 · 근원원가 수식'
        ],
        EN: [
          'Inspection menu: Integrated check → Payment overview → Cost audit → Agency fees',
          'Agency fees restored: per-txn cost from ICOPAY payment history',
          'New Cost audit: reconciliation daily first · pay-history fill if missing · root-cost formula'
        ],
        JP: [
          '検収メニュー: 統合チェック→決済概要→原価検収→代行手数料',
          '代行手数料復元: ICOPAY決済履歴の件別原価',
          '原価検収新規: 突合(日次)優先・なければ決済履歴補完・根原価算式'
        ],
        CH: [
          '检收菜单：整合检查→支付概览→成本检收→代行手续费',
          '代行手续费恢复：按 ICOPAY 支付明细计成本',
          '新成本检收：对账日汇总优先·无则支付明细补全·根成本公式'
        ],
        TH: [
          'เมนูตรวจรับ: ตรวจสอบรวม → ภาพรวมการชำระ → ตรวจต้นทุน → ค่าธรรมเนียมตัวแทน',
          'คืนค่าธรรมเนียมตัวแทน: คำนวณต้นทุนรายรายการจากประวัติ ICOPAY',
          'ตรวจต้นทุนใหม่: กระทบยอดรายวันก่อน · ไม่มีแล้วเสริมประวัติชำระ · สูตรต้นทุนราก'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['검수관리에 원가검수·대행수수료가 순서대로 보이는지', '원가검수: 대사/결제내역보강 출처·원가 열', '대행수수료: 결제내역 건별 목록'] }],
        EN: [{ title: 'Check', steps: ['Cost audit then Agency fees in Inspection', 'Cost audit: recon/fill source + cost cols', 'Agency fees: per-txn pay history'] }],
        JP: [{ title: '確認', steps: ['検収に原価検収→代行手数料', '原価検収の出典・原価列', '代行手数料の件別一覧'] }],
        CH: [{ title: '确认', steps: ['检收看成本检收→代行手续费', '成本检收来源与成本列', '代行手续费按笔列表'] }],
        TH: [{ title: 'ตรวจ', steps: ['เมนูตรวจต้นทุน→ค่าธรรมเนียมตัวแทน', 'แหล่งข้อมูล/คอลัมน์ต้นทุน', 'รายการรายรายการของค่าธรรมเนียมตัวแทน'] }]
      }
    },
    {
      version: '8.32',
      kind: 'minor',
      date: '2026-11-28',
      items: {
        KO: [
          '결제대행사 등록: 필수(멀티·롤링·보류일수·정산주기) · 「사용」=원가 활성(설정 선택 가능) · 카드수수료%(통합/개별·0=브랜드 미사용)를 수수료와 APM 사이 배치',
          '결제개요: 기본「통합」·「당일 통합」 · 결제대행사 목록 사용(Y)↑ / ------------ / 미사용↓',
          '원가검수: 결제개요형 결제대행사 필터 · 카드·APM 원가 수식 · 통합체크와 분리 유지'
        ],
        EN: [
          'PG cost register: required Multi/rolling/hold days/settle cycle · Use=active cost · Card fee % (unified/per-brand; 0=unused) between fees and APM',
          'Payment overview: default Integrated · Today integrated · PG list used↑ / ---- / unused↓',
          'Cost audit: overview-style PG filter · card/APM cost formula · Integrated check unchanged'
        ],
        JP: [
          '決済代行登録: 必須(マルチ・ローリング・保留日数・精算) · 使用=原価有効 · カード手数料%(統合/個別・0=未使用)を手数料とAPMの間に',
          '決済概要: 既定「統合」・「当日統合」 · 代行一覧 使用↑/----/未使用↓',
          '原価検収: 決済概要型PGフィルタ · カード・APM原価 · 統合チェックは維持'
        ],
        CH: [
          '收单登记：必填多币种/滚动/保留天数/结算 · 使用=成本启用 · 卡手续费%(整合/按品牌·0=未用)置于手续费与 APM 之间',
          '支付概览：默认「整合」·「当日整合」 · 机构列表 使用↑/----/未用↓',
          '成本检收：概览式机构筛选 · 卡/APM 成本公式 · 整合检查不变'
        ],
        TH: [
          'ลงทะเบียนต้นทุน: บังคับมัลติ/โรลลิ่ง/วันพัก/รอบชำระ · ใช้=เปิดใช้ต้นทุน · ค่าธรรมเนียมบัตร% (รวม/รายแบรนด์·0=ไม่ใช้) ระหว่างค่าธรรมเนียมกับ APM',
          'ภาพรวมการชำระ: ค่าเริ่ม「รวม」·「รวมวันนี้」 · รายการ PG ใช้↑/----/ไม่ใช้↓',
          'ตรวจต้นทุน: ตัวกรอง PG แบบภาพรวม · สูตรต้นทุนบัตร/APM · ตรวจสอบรวมคงเดิม'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['연동·배포→결제대행사 등록: 카드수수료 개별·0 브랜드 저장', '검수관리→결제개요: 통합·당일 통합·사용 대행사 상단', '검수관리→원가검수: 결제대행사 필터·원가 열'] }],
        EN: [{ title: 'Check', steps: ['Deploy→PG cost register: per-brand card fee / 0 unused', 'Inspection→Payment overview: Integrated / Today / used on top', 'Inspection→Cost audit: PG filter · cost columns'] }],
        JP: [{ title: '確認', steps: ['連携→決済代行登録でカード個別・0未使用', '検収→決済概要で統合・当日・使用上段', '検収→原価検収でPG・原価列'] }],
        CH: [{ title: '确认', steps: ['对接→收单登记按品牌卡费/0未用', '检收→支付概览整合/当日/使用在上', '检收→成本检收机构筛选·成本列'] }],
        TH: [{ title: 'ตรวจ', steps: ['เผยแพร่→ลงทะเบียนต้นทุน ค่าธรรมเนียมรายแบรนด์/0', 'ตรวจรับ→ภาพรวม รวม/วันนี้/ใช้ด้านบน', 'ตรวจรับ→ตรวจต้นทุน กรอง PG · คอลัมน์ต้นทุน'] }]
      }
    },
    {
      version: '8.31',
      kind: 'minor',
      date: '2026-11-28',
      items: {
        KO: [
          '결제대행사 등록: 「대행사원가」→「대행사명」, 「계약대행사」·멀티(표시≠청구)·필수(*) 검증',
          'APM 카드 수수료(%) 추가: 크립토·PayPay·라쿠텐페이·PromptPay·LINE·카카오·위챗',
          '연동·배포 메뉴 순서: 결제대행사 등록 → 결제대행사 설정'
        ],
        EN: [
          'PG cost register: 「Agency cost」→「Agency name」, contracted acquirer · Multi (display≠charge) · required (*)',
          'APM card fees (%): crypto, PayPay, Rakuten Pay, PromptPay, LINE, Kakao, WeChat',
          'Deploy menu order: PG cost register → Agency settings'
        ],
        JP: [
          '決済代行 登録: 「代行原価」→「代行名」、契約代行・マルチ(表示≠請求)・必須(*)',
          'APMカード手数料(%): クリプト・PayPay・楽天ペイ・PromptPay・LINE・カカオ・WeChat',
          '連携メニュー順: 決済代行 登録 → 決済代行 設定'
        ],
        CH: [
          '收单登记：「机构成本」→「机构名称」、签约收单方·多币种(显示≠扣款)·必填(*)',
          'APM 卡手续费(%): 加密、PayPay、乐天Pay、PromptPay、LINE、Kakao、微信',
          '对接菜单顺序：收单登记 → 机构设置'
        ],
        TH: [
          'ลงทะเบียนต้นทุน: 「ต้นทุนตัวแทน」→「ชื่อตัวแทน」、ตัวแทนตามสัญญา · มัลติ (แสดง≠เรียกเก็บ) · บังคับ (*)',
          'ค่าธรรมเนียม APM (%): คริปโต, PayPay, Rakuten, PromptPay, LINE, Kakao, WeChat',
          'ลำดับเมนูเผยแพร่: ลงทะเบียนต้นทุน → ตั้งค่า PG'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['연동·배포→결제대행사 등록에서 대행사명·계약대행사·멀티·APM 수수료 저장', '결제대행사 설정에서 대행사명 선택(필수)', '메뉴가 등록→설정 순인지 확인'] }],
        EN: [{ title: 'Check', steps: ['Deploy→PG cost register: save agency name, contracted acquirer, Multi, APM fees', 'Agency settings: pick agency name (required)', 'Confirm menu order register→settings'] }],
        JP: [{ title: '確認', steps: ['連携→決済代行 登録で代行名・契約・マルチ・APM保存', '設定で代行名必須選択', 'メニュー順 登録→設定'] }],
        CH: [{ title: '确认', steps: ['对接→收单登记保存机构名称/签约/多币种/APM', '机构设置必选机构名称', '确认菜单顺序 登记→设置'] }],
        TH: [{ title: 'ตรวจ', steps: ['เผยแพร่→ลงทะเบียนต้นทุน บันทึกชื่อ/สัญญา/มัลติ/APM', 'ตั้งค่า PG เลือกชื่อตัวแทน (จำเป็น)', 'ตรวจลำดับเมนู ลงทะเบียน→ตั้งค่า'] }]
      }
    },
    {
      version: '8.30',
      kind: 'minor',
      date: '2026-11-28',
      items: {
        KO: [
          '결제대행사 등록=근원원가: 설정과 분리·통화별 복수 원가 · VIEW SETTING/칸구분·더블클릭 수정·히스토리',
          '결제대행사 설정에 「대행사원가」필수 드롭다운(결제대행사→대행사원가→연동용도) · 원가검수는 설정 FK로 해석'
        ],
        EN: [
          'PG cost register = root cost (separate from agency settings; multi by currency) · VIEW SETTING / borders / dbl-click edit / history',
          'Agency settings: required Cost profile dropdown · Cost audit resolves via settings FK'
        ],
        JP: [
          '決済代行 登録=根原価: 設定と分離・通貨別複数 · VIEW SETTING/罫線・ダブルクリック編集・履歴',
          '決済代行設定に「代行原価」必須ドロップダウン · 原価検収は設定FKで解決'
        ],
        CH: [
          '收单成本登记=根成本：与机构设置分离、按币种可多条 · VIEW SETTING/格线/双击编辑/历史',
          '支付机构设置必选「机构成本」· 成本检收按设置 FK 解析'
        ],
        TH: [
          'ลงทะเบียนต้นทุน PG=ต้นทุนราก แยกจากตั้งค่า · หลายสกุล · VIEW SETTING/เส้นตาราง/ดับเบิลคลิก/ประวัติ',
          'ตั้งค่า PG ต้องเลือก「ต้นทุนตัวแทน」· ตรวจต้นทุนใช้ FK จากตั้งค่า'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['연동·배포→결제대행사 등록에서 PAYSO JPY 원가 저장', '결제대행사 설정 추가 시 대행사원가 선택(필수)', '목록 VIEW SETTING·셀 더블클릭 저장·하단 히스토리'] }],
        EN: [{ title: 'Check', steps: ['Deploy→PG cost register save PAYSO JPY cost', 'Add agency settings → pick cost profile (required)', 'VIEW SETTING · dbl-click save · history'] }],
        JP: [{ title: '確認', steps: ['連携→決済代行 登録でPAYSO JPY原価', '設定追加で代行原価必須選択', 'VIEW SETTING・ダブルクリック保存・履歴'] }],
        CH: [{ title: '确认', steps: ['对接→收单登记保存 PAYSO JPY 成本', '添加机构设置必选机构成本', 'VIEW SETTING·双击保存·历史'] }],
        TH: [{ title: 'ตรวจ', steps: ['เผยแพร่→ลงทะเบียนต้นทุน PAYSO JPY', 'เพิ่มตั้งค่า PG ต้องเลือกต้นทุน', 'VIEW SETTING · ดับเบิลคลิก · ประวัติ'] }]
      }
    },
    {
      version: '8.29',
      kind: 'minor',
      date: '2026-11-28',
      items: {
        KO: [
          '검수관리 「대행수수료」→「원가검수」: 계약 원가·부가세(세전/세후) 열 추가 · 통합체크 유지',
          '연동·배포 「결제대행사등록」: 대행수수료설정 이전 · 위(신규·편집)/아래(목록) 레이아웃'
        ],
        EN: [
          'Inspection 「Agency fees」→「Cost audit」: contract cost + VAT (ex/inc) columns · Integrated check kept',
          'Deploy 「PG cost register」: moved from HQ agency-fee settings · top edit / bottom list layout'
        ],
        JP: [
          '検収管理「代行手数料」→「原価検収」: 契約原価・付加税(税前/税込)列 · 統合チェック維持',
          '連携・配信「決済代行登録」: 代行手数料設定を移動 · 上(入力・編集)/下(一覧)'
        ],
        CH: [
          '检收管理「代行手续费」→「成本检收」: 合同成本与增值税(未税/含税)列 · 保留整合核对',
          '对接·发布「收单方成本登记」: 由总部代行手续费设置迁入 · 上编辑/下列表'
        ],
        TH: [
          'ตรวจรับ「ค่าธรรมเนียมตัวแทน」→「ตรวจต้นทุน」: คอลัมน์ต้นทุนสัญญา·VAT (ก่อน/รวม) · คง Integrated check',
          'เชื่อมต่อ·เผยแพร่「ลงทะเบียนต้นทุน PG」: ย้ายจากตั้งค่าตัวแทน · บนแก้ไข / ล่างรายการ'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['연동·배포 → 결제대행사등록에서 원가 저장', '검수관리 → 원가검수에서 세전·부가세·세후 열 확인', '본사정책 수수료·리스크 허브에 대행수수료 탭 없음'] }],
        EN: [{ title: 'Check', steps: ['Deploy → PG cost register → save cost', 'Inspection → Cost audit → ex-VAT / VAT / inc-VAT columns', 'No Agency-fee tab under HQ policy-fees hub'] }],
        JP: [{ title: '確認', steps: ['連携・配信→決済代行登録で原価保存', '検収管理→原価検収で税前・付加税・税込', '本社ポリシー手数料ハブに代行タブなし'] }],
        CH: [{ title: '确认', steps: ['对接·发布→收单登记保存成本', '检收→成本检收查看未税/增值税/含税', '总部手续费枢纽无代行页签'] }],
        TH: [{ title: 'ตรวจ', steps: ['เชื่อมต่อ·เผยแพร่→ลงทะเบียนต้นทุน PG', 'ตรวจรับ→ตรวจต้นทุน ดูก่อน VAT / VAT / รวม', 'ไม่มีแท็บตัวแทนในฮับค่าธรรมเนียม HQ'] }]
      }
    },
    {
      version: '8.28',
      kind: 'minor',
      date: '2026-11-28',
      items: {
        KO: [
          '거래명세서 메일 언어(전 PG 공통): 결제창 선택 → 단말 → DP 표시통화 → 청구통화 순',
          '명세서 라벨·제목·결과배지: 영어ㅣ선택언어(ENG만 영어 단독) · 전 결제대행사 checkout/device lang 적재'
        ],
        EN: [
          'Receipt email language (all PGs): pay-window → device → DP display currency → charge currency',
          'Receipt labels/subject/badge: Englishㅣselected locale (ENG alone) · persist checkout/device lang for every acquirer'
        ],
        JP: [
          '取引明細書メール言語(全PG共通): 決済画面選択 → 端末 → DP表示通貨 → 請求通貨',
          '明細ラベル・件名・バッジ: 英語ㅣ選択言語(ENGのみ英語) · 全決済代行で checkout/device lang保存'
        ],
        CH: [
          '交易明细邮件语言（全PG共用）：支付窗 → 终端 → DP显示币种 → 扣款币种',
          '明细标签/主题/徽章：英语ㅣ所选语言（仅ENG）· 各收单方均保存 checkout/device lang'
        ],
        TH: [
          'ภาษาอีเมลใบเสร็จ (ทุก PG): หน้าชำระ → อุปกรณ์ → สกุลแสดง DP → สกุลเรียกเก็บ',
          'ป้าย/หัวข้อ/แบดจ์: อังกฤษㅣภาษาที่เลือก (ENG อย่างเดียว) · บันทึก checkout/device lang ทุกผู้ให้บริการ'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['결제창에서 일본어 선택 후 결제·실패 메일 → Payment failedㅣ決済失敗 형태', 'lang 미저장 구거래는 표시통화→청구통화 폴백'] }],
        EN: [{ title: 'Check', steps: ['Select JPN on pay window → receipt shows Payment failedㅣ決済失敗', 'Legacy txns without lang fall back display→charge currency'] }],
        JP: [{ title: '確認', steps: ['決済画面で日本語選択→メールが Payment failedㅣ決済失敗', 'lang未保存の旧取引は表示通貨→請求通貨'] }],
        CH: [{ title: '确认', steps: ['支付窗选日语→邮件为 Payment failedㅣ決済失敗', '无lang旧单按显示币→扣款币回退'] }],
        TH: [{ title: 'ตรวจ', steps: ['เลือกญี่ปุ่นในหน้าชำระ→เมลเป็น Payment failedㅣ決済失敗', 'รายการเก่าไม่มี lang ใช้สกุลแสดง→เรียกเก็บ'] }]
      }
    },
    {
      version: '8.27',
      kind: 'minor',
      date: '2026-11-27',
      items: {
        KO: [
          'PAYSO Void 정책 문서화: API는 정산 전 취소만 · 운영상 태국(Asia/Bangkok) 달력 당일만 Void 성공 · ICOPAY 무효 창=시간 선택 국가 당일 · 4A010 안내 문구 보강'
        ],
        EN: [
          'PAYSO Void policy documented: API = pre-settlement cancel only · operationally same calendar day Asia/Bangkok · ICOPAY void window = selected-country same day · clearer 4A010 message'
        ],
        JP: [
          'PAYSO Void方針を文書化: APIは精算前取消のみ · 運用上タイ(Asia/Bangkok)当日のみ成功 · ICOPAY無効窓=時間選択国の当日 · 4A010案内を補強'
        ],
        CH: [
          'PAYSO Void 政策成文：API 仅结算前取消 · 运营上泰国(Asia/Bangkok)日历当日可 Void · ICOPAY 作废窗=选时区国家当日 · 强化 4A010 提示'
        ],
        TH: [
          'บันทึกนโยบาย Void ของ PAYSO: API ยกเลิกก่อนเคลียร์เท่านั้น · ปฏิบัติการสำเร็จเฉพาะวันปฏิทินไทย (Asia/Bangkok) · หน้าต่างโมฆะ ICOPAY=วันเดียวกันตามโซนที่เลือก · ปรับข้อความ 4A010'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['본사정책→플랫폼→전산·동기화→결제 후속조치: 시간 선택 국가·무효 당일 창', 'PAYSO 승인 당일(태국)만 무효/Void · 익일·정산 후는 포털 환불'] }],
        EN: [{ title: 'Check', steps: ['HQ → Platform → Ledger & sync → Pay follow-up: Zone + same-day void', 'PAYSO void only approval day (TH) · next day/settled → portal refund'] }],
        JP: [{ title: '確認', steps: ['本社→プラットフォーム→全算・同期→決済後続: Zone・当日無効', 'PAYSOはタイ当日のみVoid · 翌日・精算後はポータル返金'] }],
        CH: [{ title: '确认', steps: ['总部→平台→账务·同步→支付后续：时区与当日作废', 'PAYSO 仅泰国当日 Void · 次日/已结算→门户退款'] }],
        TH: [{ title: 'ตรวจ', steps: ['HQ → แพลตฟอร์ม → บัญชี·ซิงก์ → มาตรการ: โซน+โมฆะวันเดียวกัน', 'PAYSO void ได้เฉพาะวันอนุมัติ (ไทย) · วันถัดไป/เคลียร์แล้ว→คืนที่พอร์ทัล'] }]
      }
    },
    {
      version: '8.26',
      kind: 'minor',
      date: '2026-11-27',
      items: {
        KO: [
          '업체 저장: 웹훅 서명(outboundWebhookSignYn)을 요청 본문 앞쪽(priority)으로 이동 — pgBindings 등 대용량 저장 시 잘려 「활성」이 FOLLOW_HQ로 되돌아가던 문제 수정'
        ],
        EN: [
          'Merchant save: move webhook signing (outboundWebhookSignYn) to request priority fields — fixes Active reverting to FOLLOW_HQ when large pgBindings truncates the body'
        ],
        JP: [
          '加盟保存: Webhook署名(outboundWebhookSignYn)をリクエスト先頭(priority)へ — 大容量pgBindingsで切れて「有効」がFOLLOW_HQに戻る問題を修正'
        ],
        CH: [
          '商户保存：将 Webhook 签名(outboundWebhookSignYn)提前到请求优先字段 — 修复大体积 pgBindings 截断导致「启用」回退 FOLLOW_HQ'
        ],
        TH: [
          'บันทึกร้าน: ย้าย outboundWebhookSignYn ไปหัวคำขอ (priority) — แก้ถูกตัดเมื่อ pgBindings ใหญ่แล้ว「เปิด」กลับเป็น FOLLOW_HQ'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['업체관리 → 가맹 → 웹훅 서명=활성 → 하단 저장', '다시 조회 시 실효=Y 유지 확인'] }],
        EN: [{ title: 'Check', steps: ['Merchant → Webhook signing=Active → Save', 'Reload and confirm Effective=Y stays'] }],
        JP: [{ title: '確認', steps: ['加盟→Webhook署名=有効→保存', '再表示で実効=Y維持を確認'] }],
        CH: [{ title: '确认', steps: ['商户→Webhook签名=启用→保存', '再打开确认实效=Y 保持'] }],
        TH: [{ title: 'ตรวจ', steps: ['ร้าน → ลายเซ็น=เปิด → บันทึก', 'เปิดใหม่แล้วผลจริง=Y คงอยู่'] }]
      }
    },
    {
      version: '8.25',
      kind: 'minor',
      date: '2026-11-27',
      items: {
        KO: [
          '웹훅 서명: 시크릿 발급 시 화면의 「활성」선택을 함께 저장·NOTI 동기 — FOLLOW_HQ(실효 N)로 남아 X-Icopay-Signature 미부착되던 문제 방지'
        ],
        EN: [
          'Webhook signing: issuing secret also persists UI Active and syncs NOTI — prevents FOLLOW_HQ (Effective N) missing X-Icopay-Signature'
        ],
        JP: [
          'Webhook署名: シークレット発行時に画面の「有効」も保存・NOTI同期 — FOLLOW_HQ(実効N)でX-Icopay-Signatureが付かない問題を防止'
        ],
        CH: [
          'Webhook 签名：签发密钥时同步保存界面「启用」并同步 NOTI — 避免仍为 FOLLOW_HQ（实效 N）导致缺少 X-Icopay-Signature'
        ],
        TH: [
          'ลายเซ็น Webhook: เมื่อออก secret จะบันทึก「เปิด」บนจอและซิงก์ NOTI — กันค้าง FOLLOW_HQ (ผลจริง N) จนไม่มี X-Icopay-Signature'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['업체관리 → 가맹 → 웹훅 서명=활성', '서명 시크릿 발급(저장 없이도 활성 반영·NOTI 동기)', '실효=Y · 테스트 결제 후 가맹에서 헤더 확인'] }],
        EN: [{ title: 'Check', steps: ['Merchant → Webhook signing=Active', 'Issue secret (persists Active + NOTI sync)', 'Effective=Y · test pay and verify header'] }],
        JP: [{ title: '確認', steps: ['加盟→Webhook署名=有効', 'シークレット発行(有効保存・NOTI同期)', '実効=Y・テスト決済でヘッダ確認'] }],
        CH: [{ title: '确认', steps: ['商户→Webhook签名=启用', '签发密钥（保存启用并同步 NOTI）', '实效=Y · 测试支付并核对请求头'] }],
        TH: [{ title: 'ตรวจ', steps: ['ร้าน → ลายเซ็น=เปิด', 'ออก secret (บันทึกเปิด+ซิงก์ NOTI)', 'ผลจริง=Y · ทดสอบชำระแล้วตรวจหัว'] }]
      }
    },
    {
      version: '8.24',
      kind: 'minor',
      date: '2026-11-27',
      items: {
        KO: [
          '웹훅 서명 시크릿 발급: 인증 토큰·API Base 수정 · 빈 응답 JSON 파싱 오류 해소 · NOTI 동기 타임아웃·활성 저장 후 동기'
        ],
        EN: [
          'Webhook signing secret issue: fix auth token/API base · empty JSON parse error · NOTI sync timeout; sync after Active save'
        ],
        JP: [
          'Webhook署名シークレット発行: 認証トークン・API Base修正 · 空応答JSONエラー解消 · NOTI同期タイムアウト・有効保存後同期'
        ],
        CH: [
          'Webhook 签名密钥签发：修复认证令牌/API Base · 空响应 JSON 解析错误 · NOTI 同步超时；启用保存后再同步'
        ],
        TH: [
          'ออก secret ลายเซ็น Webhook: แก้ token/API base · แก้ parse JSON ว่าง · timeout ซิงก์ NOTI · ซิงก์หลังบันทึกเปิดใช้'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['업체관리 → 가맹 상세 → 웹훅 서명 = 활성 → 저장(실효=Y)', '서명 시크릿 발급 → 노란 상자 평문 복사(마스킹 칸 아님)', '가맹에 안전하게 전달'] }],
        EN: [{ title: 'Check', steps: ['Merchant → Webhook signing = Active → Save (Effective=Y)', 'Issue secret → copy yellow-box plaintext (not masked field)', 'Share securely with merchant'] }],
        JP: [{ title: '確認', steps: ['加盟詳細→Webhook署名=有効→保存(実効=Y)', 'シークレット発行→黄色枠の平文をコピー', '加盟へ安全に共有'] }],
        CH: [{ title: '确认', steps: ['商户详情→Webhook签名=启用→保存(实效=Y)', '签发密钥→复制黄框明文（非掩码栏）', '安全交给商户'] }],
        TH: [{ title: 'ตรวจ', steps: ['ร้าน → ลายเซ็น Webhook = เปิด → บันทึก (ผลจริง=Y)', 'ออก secret → คัดลอกข้อความในกล่องเหลือง', 'ส่งให้ร้านอย่างปลอดภัย'] }]
      }
    },
    {
      version: '8.23',
      kind: 'minor',
      date: '2026-11-27',
      items: {
        KO: [
          '환불처리: 무효 마감(이메일무효 사용 시 이메일 마감) 다음 분부터 N×24시간(예: ~21:59·N=1 → 당일 22:00~익일 21:59) — 「시간 선택 국가」시계',
          '강제환불: 환불 창 종료 후 M×24시간',
          'PG 추가 시 계열별 가능 후속조치 항목 자동 체크·빨강 강조'
        ],
        EN: [
          'Refund: from the minute after void end (email-void end if On) for N×24h (e.g. ~21:59·N=1 → 22:00–next day 21:59) — selected-country clock',
          'Force refund: M×24h after the refund window ends',
          'On PG add: auto-check family-capable follow-up actions with red highlight'
        ],
        JP: [
          '返金: 無効締切(メール無効ON時はメール締切)の次の分からN×24時間（例:~21:59·N=1→22:00〜翌日21:59）—時間選択国時計',
          '強制返金: 返金窓終了後からM×24時間',
          'PG追加時: 系列で可能な後続項目を自動チェック・赤強調'
        ],
        CH: [
          '退款：自作废截止（邮件作废开启时为邮件截止）后下一分钟起 N×24 小时（例：~21:59·N=1 → 22:00–次日21:59）—所选国家时钟',
          '强制退款：退款窗口结束后起 M×24 小时',
          '新增 PG 时：按系列自动勾选可用后续项并红色强调'
        ],
        TH: [
          'คืนเงิน: จากนาทีถัดจากจบโมฆะ (หรือจบอีเมลเมื่อเปิด) N×24ชม. (เช่น ~21:59·N=1 → 22:00–วันถัดไป 21:59) — นาฬิกาประเทศที่เลือก',
          'บังคับคืน: M×24ชม. หลังจบหน้าต่างคืน',
          'เมื่อเพิ่ม PG: ติ๊กอัตโนมัติรายการที่ตระกูลรองรับและเน้นสีแดง'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['본사정책 → 플랫폼 → 전산·동기화 → 결제 후속조치', '무효 마감 21:59 · 환불 일수 N=1 저장 후 결제내역에서 22:00부터 환불 버튼 확인', '연동·배포 → 결제대행사 설정 → PG 추가 시 가능 항목 빨강 체크 확인'] }],
        EN: [{ title: 'Check', steps: ['HQ Policy → Platform → Ledger & sync → Pay follow-up', 'Set void end 21:59 · refund N=1, confirm refund from 22:00 on pay list', 'Integration → Agency settings → on PG add, confirm red-checked capable actions'] }],
        JP: [{ title: '確認', steps: ['本社政策→プラットフォーム→全算・同期→決済後続', '無効締切21:59・返金N=1保存後、決済一覧で22:00から返金ボタン確認', '連携・配布→決済代行設定→PG追加時の赤チェック確認'] }],
        CH: [{ title: '确认', steps: ['总部政策→平台→账务·同步→支付后续', '无效截止21:59·退款N=1保存后，在支付列表确认22:00起退款按钮', '对接·部署→支付机构设置→新增PG时确认红色勾选'] }],
        TH: [{ title: 'ตรวจ', steps: ['นโยบาย HQ → แพลตฟอร์ม → บัญชี·ซิงก์ → มาตรการหลังชำระ', 'ตั้งจบโมฆะ 21:59 · คืน N=1 แล้วตรวจปุ่มคืนตั้งแต่ 22:00 ในรายการชำระ', 'เชื่อมต่อ·배포 → ตั้งค่าเอเย่นต์ → เมื่อเพิ่ม PG ตรวจติ๊กแดง'] }]
      }
    },
    {
      version: '8.22',
      kind: 'minor',
      date: '2026-11-27',
      items: {
        KO: [
          '결제 후속조치 시간 선택: 분 단위 1분 간격(21:59 등) 선택 가능 — 기존 10분 단위 제한 해제(후속조치 시각)'
        ],
        EN: [
          'Pay follow-up time pickers: 1-minute steps (e.g. 21:59) — no longer limited to 10-minute grid for follow-up times'
        ],
        JP: [
          '決済後続の時刻選択: 1分単位(21:59等)を選択可能 — 後続時刻の10分刻み制限を解除'
        ],
        CH: [
          '支付后续时间选择：支持 1 分钟步进（如 21:59）— 后续时间不再限 10 分钟刻度'
        ],
        TH: [
          'ตัวเลือกเวลามาตรการหลังชำระ: เลือกนาทีทีละ 1 (เช่น 21:59) — ไม่จำกัดขั้น 10 นาทีสำหรับเวลามาตรการ'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['본사정책 → 플랫폼 → 전산·동기화 → 결제 후속조치', '무효 마감에서 21:59 선택·저장'] }],
        EN: [{ title: 'Check', steps: ['HQ Policy → Platform → Ledger & sync → Pay follow-up', 'Select void end 21:59 and save'] }],
        JP: [{ title: '確認', steps: ['本社政策→プラットフォーム→全算・同期→決済後続', '無効締切で21:59を選択・保存'] }],
        CH: [{ title: '确认', steps: ['总部政策→平台→账务·同步→支付后续', '无效截止选 21:59 并保存'] }],
        TH: [{ title: 'ตรวจ', steps: ['นโยบาย HQ → แพลตฟอร์ม → บัญชี·ซิงก์ → มาตรการหลังชำระ', 'เลือกจบโมฆะ 21:59 แล้วบันทึก'] }]
      }
    },
    {
      version: '8.21',
      kind: 'minor',
      date: '2026-11-27',
      items: {
        KO: [
          '후속조치 시간: 본사정책→플랫폼→전산·동기화에 통합 · 기본값 표 비고「기본값」·시간 표시 보강',
          '대행사별 「본사설정 따름」/개별설정 · 결제대행사 설정 화면의 시간 경계 표 제거',
          '이메일무효는 ChillPay 예외로 기본값 표에만 유지'
        ],
        EN: [
          'Follow-up times unified under HQ Policy → Platform → Ledger & sync · default table remark “Default” + clearer time labels',
          'Per-agency “Follow HQ settings” / custom · removed time matrix from Agency settings',
          'Email void remains ChillPay-only on the default table'
        ],
        JP: [
          '後続時間を本社政策→プラットフォーム→全算・同期に統合 · 基本値表の備考「基本値」・時間表示強化',
          '代行別「本社設定に従う」/個別 · 決済代行設定の時間表を削除',
          'メール無効はChillPay例外として基本値表のみ'
        ],
        CH: [
          '后续时间并入总部政策→平台→账务·同步 · 默认表备注「默认值」·时间显示加强',
          '按机构「跟随总部设置」/单独 · 移除支付机构设置中的时间表',
          '邮件作废仅 ChillPay，保留在默认表'
        ],
        TH: [
          'รวมเวลามาตรการที่นโยบาย HQ → แพลตฟอร์ม → บัญชี·ซิงก์ · หมายเหตุ「ค่าเริ่มต้น」+ป้ายเวลาชัดขึ้น',
          'ต่อเอเย่นต์「ตามตั้งค่า HQ」/เฉพาะ · ลบตารางเวลาจากตั้งค่าเอเย่นต์',
          'อีเมลโมฆะเฉพาะ ChillPay ที่ตารางค่าเริ่มต้น'
        ]
      },
      howTo: {
        KO: [
          { title: '확인', steps: ['본사정책 → 플랫폼 → 전산·동기화 → 결제 후속조치', '기본값 표 비고「기본값」·당일/정산 전/정산 후 표시 확인', '아래 대행사별 표에서 「본사설정 따름」 또는 개별 시간 저장'] }
        ],
        EN: [
          { title: 'Check', steps: ['HQ Policy → Platform → Ledger & sync → Pay follow-up', 'Confirm Default remark and time badges', 'Agency rows: Follow HQ or custom save'] }
        ],
        JP: [
          { title: '確認', steps: ['本社政策→プラットフォーム→全算・同期→決済後続', '備考「基本値」確認', '代行表で本社従う/個別保存'] }
        ],
        CH: [
          { title: '确认', steps: ['总部政策→平台→账务·同步→支付后续', '确认备注默认值', '机构行跟随/单独保存'] }
        ],
        TH: [
          { title: 'ตรวจ', steps: ['นโยบาย HQ → แพลตฟอร์ม → บัญชี·ซิงก์ → มาตรการหลังชำระ', 'ตรวจหมายเหตุค่าเริ่มต้น', 'แถวเอเย่นต์ ตาม HQ หรือบันทึกเฉพาะ'] }
        ]
      }
    },
    {
      version: '8.20',
      kind: 'minor',
      date: '2026-11-27',
      items: {
        KO: [
          'PAYSO 복귀 폴링 120초·성급 실패(99) 완화 · 동일 orderNo 이중 HPP 방지',
          '대행사별 후속조치 시간창 · PAYSO/KSNET 당일무효·정산전환불·정산후강제',
          'PAYSO 강제환불=수동 반영(빨간 pill·확인) · JPAY 수동무효/환불도 동일 빨간 확인 UI'
        ],
        EN: [
          'PAYSO return poll 120s · no premature fail(99) · same orderNo double-HPP guard',
          'Per-agency follow-up time windows · PAYSO/KSNET same-day void / pre-settle refund / post-settle force',
          'PAYSO force refund = manual reflect (red pill + confirm) · JPAY manual void/refund same red confirm'
        ],
        JP: [
          'PAYSO復帰ポーリング120秒·性急失敗(99)緩和 · 同一orderNo二重HPP防止',
          '代行別後続時間 · PAYSO/KSNET当日無効・精算前返金・精算後強制',
          'PAYSO強制返金=手動反映(赤pill・確認) · JPAY手動無効/返金も同UI'
        ],
        CH: [
          'PAYSO 返回轮询 120 秒·缓和过早失败(99) · 同 orderNo 防双重 HPP',
          '按机构后续时间 · PAYSO/KSNET 当日无效/结算前退款/结算后强制',
          'PAYSO 强制退款=手动反映（红 pill+确认）· JPAY 手动无效/退款同 UI'
        ],
        TH: [
          'PAYSO โพลกลับ 120วิ · ลดความล้มเหลวก่อนกำหนด(99) · กัน HPP ซ้ำ orderNo เดิม',
          'ช่วงเวลาต่อเอเย่นต์ · PAYSO/KSNET โมฆะวันเดียวกัน/คืนก่อนเคลียร์/บังคับหลังเคลียร์',
          'PAYSO บังคับคืน=สะท้อนก่อนมือ (pill แดง+ยืนยัน) · JPAY โมฆะ/คืนมือเหมือนกัน'
        ]
      },
      howTo: {
        KO: [
          { title: '후속조치 시간창', steps: ['본사정책→플랫폼→전산·동기화→결제 후속조치에서 기본값·대행사별 확인', '결제내역에서 PAYSO/KSNET 당일=무효·정산전=환불·정산후=강제 버튼 확인'] },
          { title: '수동 반영·폴링', steps: ['PAYSO 강제환불·JPAY 수동은 빨간 pill → 확인 후 반영', 'PAYSO 결제 복귀 후 최대 120초 확인 중 유지(조기 99 없음)'] }
        ],
        EN: [
          { title: 'Follow-up windows', steps: ['HQ Policy → Platform → Ledger & sync → Pay follow-up', 'Pay list: PAYSO/KSNET void/refund/force by window'] },
          { title: 'Manual + poll', steps: ['Red pill confirm for PAYSO force / JPAY manual', 'PAYSO return waits up to 120s without early 99'] }
        ],
        JP: [
          { title: '後続時間', steps: ['本社政策→プラットフォーム→全算・同期→決済後続', '決済履歴でPAYSO/KSNETボタン確認'] },
          { title: '手動・ポーリング', steps: ['赤pill確認', 'PAYSO復帰は最大120秒待機'] }
        ],
        CH: [
          { title: '后续时间窗', steps: ['总部政策→平台→账务·同步→支付后续', '支付明细确认按钮'] },
          { title: '手动与轮询', steps: ['红 pill 确认', 'PAYSO 返回最长等 120 秒'] }
        ],
        TH: [
          { title: 'ช่วงเวลา', steps: ['นโยบาย HQ → แพลตฟอร์ม → บัญชี·ซิงก์ → มาตรการหลังชำระ', 'ตรวจปุ่มในประวัติ'] },
          { title: 'มือ+โพล', steps: ['ยืนยัน pill แดง', 'รอกลับ PAYSO สูงสุด 120วิ'] }
        ]
      }
    },
    {
      version: '8.19',
      kind: 'minor',
      date: '2026-11-27',
      items: {
        KO: [
          'PAYSO 후속조치: Void API(정산 전 취소) 연동 · 결제내역 자동무효·자동환불·강제환불 사용 가능 · 정산 후는 포털 환불'
        ],
        EN: [
          'PAYSO follow-up: Void API (pre-settlement cancel) · pay list auto-void/auto-refund/force-refund · after settlement use PG portal'
        ],
        JP: [
          'PAYSO後続処理: Void API(精算前取消)連携 · 決済履歴の自動無効・自動返金・強制返金 · 精算後はポータル返金'
        ],
        CH: [
          'PAYSO 后续处理：对接 Void API（结算前取消）· 支付明细支持自动无效/自动退款/强制退款 · 结算后请在门户退款'
        ],
        TH: [
          'PAYSO มาตรการต่อเนื่อง: เชื่อม Void API (ยกเลิกก่อนเคลียร์) · ใช้ยกเลิกอัตโนมัติ/คืนเงินอัตโนมัติ/บังคับคืนในประวัติ · หลังเคลียร์ใช้พอร์ทัล'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['연동·배포→결제대행사 설정에서 PAYSO 후속조치(자동무효·환불·강제환불) ON 확인', '결제관리→결제내역에서 PAYSO 승인 건 후속조치 실행(정산 전)'] }],
        EN: [{ title: 'Check', steps: ['Agency settings: PAYSO follow-up flags ON', 'Pay list: run void/refund on unpaid-settled PAYSO txn'] }],
        JP: [{ title: '確認', steps: ['決済代行設定でPAYSO後続ON', '決済履歴で精算前PAYSO件を取消/返金'] }],
        CH: [{ title: '确认', steps: ['支付机构设置中开启 PAYSO 后续', '支付明细对未结算 PAYSO 执行取消/退款'] }],
        TH: [{ title: 'ตรวจ', steps: ['ตั้งค่าเอเย่นต์ PAYSO เปิดมาตรการต่อเนื่อง', 'ในประวัติชำระ ยกเลิก/คืนเงินรายการ PAYSO ก่อนเคลียร์'] }]
      }
    },
    {
      version: '8.18',
      kind: 'minor',
      date: '2026-11-26',
      items: {
        KO: [
          'KSNET 통합내역 보강: 거래조회(대사)로 카드·수수료·결제시각 채움 · 거래일/거래시간/결제시각·입력통화(결제내역) 표시 수정 · 승인 시 trddt/trdtm 반영'
        ],
        EN: [
          'KSNET integrated list enrich: card/fee/paid-at from trade inquire · fix trnDate/trnTime/payCompletedAt + input currency from pay history · approve uses trddt/trdtm'
        ],
        JP: [
          'KSNET統合取引補完: 取引照会でカード・手数料・決済時刻 · 取引日/時間/決済時刻・入力通貨(決済履歴)表示修正 · 承認時trddt/trdtm反映'
        ],
        CH: [
          'KSNET 整合交易补全：交易查询写入卡号/手续费/支付时间 · 修正交易日/时间/完成时间与输入币种(支付明细) · 批准使用 trddt/trdtm'
        ],
        TH: [
          'เสริมรายการรวม KSNET: เติมบัตร/ค่าธรรมเนียม/เวลาชำระจาก trade · แก้ trnDate/trnTime/payCompletedAt และสกุลที่ป้อนจากประวัติ · อนุมัติใช้ trddt/trdtm'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['결제관리→통합내역→KSNET 기간 검색', '거래일·거래시간·결제시각·입력통화·수수료·카드번호 표시 확인'] }],
        EN: [{ title: 'Check', steps: ['Integrated list → KSNET', 'Confirm date/time/paid-at/input currency/fee/card'] }],
        JP: [{ title: '確認', steps: ['統合取引→KSNET', '日付・時刻・入力通貨・手数料・カード確認'] }],
        CH: [{ title: '确认', steps: ['整合交易→KSNET', '确认日期时间/输入币种/手续费/卡号'] }],
        TH: [{ title: 'ตรวจ', steps: ['รายการรวม→KSNET', 'ตรวจวันเวลา/สกุลที่ป้อน/ค่าธรรมเนียม/บัตร'] }]
      }
    },
    {
      version: '8.17',
      kind: 'minor',
      date: '2026-11-26',
      items: {
        KO: [
          'KSNET 카드번호: 승인 응답·WebFEP 거래조회(대사)로 마스킹 카드 적재 · 통합내역/통합체크에 KSNET 추가'
        ],
        EN: [
          'KSNET card no.: persist masked PAN from approve/WebFEP trade inquire · add KSNET to integrated list/check'
        ],
        JP: [
          'KSNETカード番号: 承認応答・WebFEP取引照会でマスクカード格納 · 統合取引/統合チェックにKSNET追加'
        ],
        CH: [
          'KSNET 卡号：从批准响应/WebFEP 交易查询写入掩码卡号 · 整合交易/整合核对增加 KSNET'
        ],
        TH: [
          'เลขบัตร KSNET: เก็บเลขมาสก์จากอนุมัติ/WebFEP trade · เพิ่ม KSNET ในรายการรวม/ตรวจรวม'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['결제관리→통합내역에서 KSNET 선택·기간 검색', '결제내역 카드번호 확인', '신규 KSNET 결제 후 카드번호 표시'] }],
        EN: [{ title: 'Check', steps: ['Integrated list → KSNET', 'Confirm masked card on pay list', 'New KSNET payment shows card'] }],
        JP: [{ title: '確認', steps: ['統合取引でKSNET選択', 'カード番号確認', '新規KSNET決済で表示'] }],
        CH: [{ title: '确认', steps: ['整合交易选 KSNET', '确认卡号', '新 KSNET 支付显示卡号'] }],
        TH: [{ title: 'ตรวจ', steps: ['เลือกรายการรวม KSNET', 'ตรวจเลขบัตร', 'ชำระ KSNET ใหม่'] }]
      }
    },
    {
      version: '8.16',
      kind: 'minor',
      date: '2026-11-26',
      items: {
        KO: [
          'KSNET 승인번호: ICOPAY 생성 ref를 PAYSO와 동일 숫자 12자리로 통일 · 결제내역에 KSNET tid 장문 대신 12자리 표시'
        ],
        EN: [
          'KSNET approval no.: ICOPAY ref unified to 12 digits like PAYSO · pay list shows 12-digit ref instead of long KSNET tid'
        ],
        JP: [
          'KSNET承認番号: ICOPAY生成refをPAYSOと同じ数字12桁に統一 · 決済履歴は長いKSNET tidではなく12桁を表示'
        ],
        CH: [
          'KSNET 批准号：ICOPAY 生成 ref 与 PAYSO 同为 12 位数字 · 支付明细显示 12 位而非长 KSNET tid'
        ],
        TH: [
          'เลขออนุมัติ KSNET: ref ของ ICOPAY เป็นตัวเลข 12 หลักเหมือน PAYSO · ประวัติชำระแสดง 12 หลักแทน tid ยาวของ KSNET'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['KSNET 신규 테스트 결제', '결제내역 승인번호·PG승인번호가 숫자 12자리인지 확인'] }],
        EN: [{ title: 'Check', steps: ['New KSNET test payment', 'Pay list approval / PG approve = 12 digits'] }],
        JP: [{ title: '確認', steps: ['KSNET新規テスト決済', '承認番号・PG承認が数字12桁'] }],
        CH: [{ title: '确认', steps: ['KSNET 新测试支付', '批准号/PG批准为12位数字'] }],
        TH: [{ title: 'ตรวจ', steps: ['ทดสอบชำระ KSNET ใหม่', 'เลขออนุมัติเป็นตัวเลข 12 หลัก'] }]
      }
    },
    {
      version: '8.15',
      kind: 'minor',
      date: '2026-11-26',
      items: {
        KO: [
          '웹훅 「서명 시크릿」: 발급/재발급 분리 · 직후 평문 1회+복사 · 이후 앞5자리 마스킹(복사 없음) · 가맹점 계정 카드 그레이 비활성(관리자만 조작)'
        ],
        EN: [
          'Webhook “Signing secret”: Issue vs Rotate · plaintext+copy once after issue · then first-5 masked (no copy) · merchant login card grayed (admin-only)'
        ],
        JP: [
          'Webhook「署名シークレット」: 発行/再発行 · 直後平文1回+コピー · 以降先頭5桁マスク(コピーなし) · 加盟ログインはグレー無効(管理者のみ)'
        ],
        CH: [
          'Webhook「签名密钥」：签发/重新签发 · 签发后明文一次+复制 · 之后前5位掩码(无复制) · 商户登录卡片灰色禁用(仅管理员)'
        ],
        TH: [
          'Webhook 「Signing secret」: ออก/ออกใหม่ · ข้อความชัด+คัดลอกครั้งเดียว · ภายหลัง 5 ตัวแรกปกปิด (ไม่มีคัดลอก) · บัญชีร้านการ์ดเทาปิด (แอดมินเท่านั้น)'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['업체관리→가맹 상세→웹훅 서명', '관리자: 서명 시크릿 발급→노란 상자 복사→재조회 시 마스킹만', '가맹점 로그인: 카드 회색·조작 불가'] }],
        EN: [{ title: 'Check', steps: ['Company→merchant→Webhook signing', 'Admin: Issue → copy yellow box → reload shows mask only', 'Merchant login: gray card, no edit'] }],
        JP: [{ title: '確認', steps: ['事業者→加盟→Webhook署名', '管理者: 発行→黄枠コピー→再表示はマスクのみ', '加盟ログイン: グレー・操作不可'] }],
        CH: [{ title: '确认', steps: ['公司→商户→Webhook 签名', '管理员：签发→黄框复制→再开仅掩码', '商户登录：灰卡不可操作'] }],
        TH: [{ title: 'ตรวจ', steps: ['บริษัท→ร้าน→ลายเซ็น Webhook', 'แอดมิน: ออก→คัดลอกกล่องเหลือง→โหลดใหม่เหลือมาสก์', 'ร้าน: การ์ดเทา แก้ไม่ได้'] }]
      }
    },
    {
      version: '8.14',
      kind: 'minor',
      date: '2026-11-26',
      items: {
        KO: [
          '운영 메뉴얼: 「서버 웹훅(HMAC) API 연동 메뉴얼」PDF 신설(V1.00·5개국어) — 총본사·가맹점 목록에 표시 · 가맹점 운영 메뉴얼 요약 절은 유지'
        ],
        EN: [
          'Ops manuals: new “Server Webhook (HMAC) API Manual” PDF (V1.00, 5 langs) — listed for Super HQ & merchants · keep summary section in Merchant Ops manual'
        ],
        JP: [
          '運営マニュアル:「サーバーWebhook(HMAC) API連携マニュアル」PDF新設(V1.00・5言語) — 総本部・加盟一覧に表示 · 加盟運営マニュアル要約は維持'
        ],
        CH: [
          '运营手册：新增「服务器 Webhook(HMAC) API 对接手册」PDF（V1.00·五语）— 总本部与商户列表可见 · 商户运营手册摘要保留'
        ],
        TH: [
          'คู่มือปฏิบัติการ: เพิ่ม PDF 「Server Webhook (HMAC) API」(V1.00·5 ภาษา) — แสดงใน HQ สูงสุดและร้าน · คงสรุปในคู่มือปฏิบัติการร้าน'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['운영관리 → 운영 메뉴얼 → 가맹점용 「서버 웹훅(HMAC) API 연동 메뉴얼」', '가맹점 로그인에서도 동일 목록', 'PDF 한글·HMAC 규격·샘플 링크'] }],
        EN: [{ title: 'Check', steps: ['Ops → Ops manuals → merchant “Server Webhook (HMAC) API Manual”', 'Same list as merchant login', 'PDF Korean + HMAC spec + samples'] }],
        JP: [{ title: '確認', steps: ['運営→運営マニュアル→加盟向けHMACマニュアル', '加盟ログインでも同じ一覧', 'PDF・署名仕様・サンプル'] }],
        CH: [{ title: '确认', steps: ['运营→运营手册→商户 Webhook HMAC 手册', '商户登录同列表', 'PDF 与签名规范'] }],
        TH: [{ title: 'ตรวจ', steps: ['Ops → คู่มือ → คู่มือ HMAC ของร้าน', 'ล็อกอินร้านเห็นรายการเดียวกัน', 'PDF + สเปค HMAC'] }]
      }
    },
    {
      version: '8.13',
      kind: 'minor',
      date: '2026-11-26',
      items: {
        KO: [
          '가맹점 운영 메뉴얼 PDF: 한글 ??? 깨짐 수정(Chrome UTF-8 재생성 V2.82) · 서버 웹훅 HMAC·NOTI 절·체크리스트 반영'
        ],
        EN: [
          'Merchant Ops manual PDF: fix Korean ??? garbled text (Chrome UTF-8 rebuild V2.82) · add server webhook HMAC·NOTI section & checklist'
        ],
        JP: [
          '加盟店運営マニュアルPDF: 韓国語???文字化け修正(Chrome UTF-8再生成 V2.82) · サーバーWebhook HMAC·NOTI節を追加'
        ],
        CH: [
          '商户运营手册 PDF：修复韩文 ??? 乱码（Chrome UTF-8 重生 V2.82）· 补充服务器 Webhook HMAC·NOTI 章节'
        ],
        TH: [
          'คู่มือปฏิบัติการร้าน PDF: แก้ข้อความเกาหลี ??? (สร้างใหม่ Chrome UTF-8 V2.82) · เพิ่มตอน Webhook HMAC·NOTI'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['운영관리 → 운영 메뉴얼 → 가맹점 운영 메뉴얼', '표지·목차 한글 정상 · V2.82 · 웹훅 HMAC 절'] }],
        EN: [{ title: 'Check', steps: ['Ops → Ops manuals → Merchant Operations Manual', 'Korean text OK · V2.82 · HMAC section'] }],
        JP: [{ title: '確認', steps: ['運営管理→運営マニュアル→加盟店運営', 'ハングル正常 · V2.82 · HMAC節'] }],
        CH: [{ title: '确认', steps: ['运营→运营手册→商户运营手册', '韩文正常 · V2.82 · HMAC 节'] }],
        TH: [{ title: 'ตรวจ', steps: ['Ops → คู่มือ → คู่มือปฏิบัติการร้าน', 'ข้อความปกติ · V2.82 · ตอน HMAC'] }]
      }
    },
    {
      version: '8.12',
      kind: 'minor',
      date: '2026-11-26',
      items: {
        KO: [
          '웹훅 서명 UI: 시크릿 재발급 버튼을 시크릿(마스킹)과 동일 라인 정렬 · 가맹점 운영매뉴얼(목차)·체크리스트에 HMAC·NOTI 연동 절 보강'
        ],
        EN: [
          'Webhook signing UI: align Rotate secret with Secret (masked) · expand merchant ops manual TOC and checklist for HMAC·NOTI'
        ],
        JP: [
          'Webhook署名UI: シークレット再発行をマスク欄と同じラインに整列 · 加盟運用マニュアル・チェックリストにHMAC·NOTIを補強'
        ],
        CH: [
          'Webhook 签名 UI：重新签发按钮与掩码密钥同行对齐 · 商户运营手册目录与检查清单补充 HMAC·NOTI'
        ],
        TH: [
          'UI ลายเซ็น Webhook: ปุ่มออก secret ใหม่ให้อยู่บรรทัดเดียวกับช่องปกปิด · เสริมคู่มือ/เช็คลิสต์ HMAC·NOTI'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['업체관리→가맹 상세→웹훅 서명에서 재발급 버튼 높이', '가맹점API 체크리스트·활성화된 기능 안내·webhook-hmac-noti.ko.md'] }],
        EN: [{ title: 'Check', steps: ['Company→merchant→Webhook signing button alignment', 'Merchant API checklist / feature docs / webhook-hmac-noti.md'] }],
        JP: [{ title: '確認', steps: ['事業者→加盟→Webhook署名の再発行ボタン位置', '加盟APIチェックリスト・webhook-hmac-noti.ja.md'] }],
        CH: [{ title: '确认', steps: ['公司→商户→Webhook 签名按钮对齐', '商户 API 检查清单与 webhook-hmac-noti.ch.md'] }],
        TH: [{ title: 'ตรวจ', steps: ['บริษัท→ร้าน→ปุ่มลายเซ็น Webhook', 'เช็คลิสต์ Merchant API และ webhook-hmac-noti.th.md'] }]
      }
    },
    {
      version: '8.11',
      kind: 'minor',
      date: '2026-11-26',
      items: {
        KO: [
          '웹훅 HMAC: NOTI→가맹 릴레이에도 X-Icopay-Signature 적용 · ICOPAY→NOTI 시크릿 동기 · 가맹점API·webhook-hmac-noti 5개국어 메뉴얼(본사 OFF·가맹 ON 유지)'
        ],
        EN: [
          'Webhook HMAC: also sign NOTI→merchant relay · ICOPAY→NOTI secret sync · merchant portal & webhook-hmac-noti manuals in 5 languages (HQ OFF / merchant ON unchanged)'
        ],
        JP: [
          'Webhook HMAC: NOTI→加盟リレーにもX-Icopay-Signature · ICOPAY→NOTIシークレット同期 · 加盟API・webhook-hmac-noti 5言語(本社OFF・加盟ON維持)'
        ],
        CH: [
          'Webhook HMAC：NOTI→商户转发也签 X-Icopay-Signature · ICOPAY→NOTI 密钥同步 · 商户 API 与 webhook-hmac-noti 五语手册（总部 OFF、商户 ON 不变）'
        ],
        TH: [
          'Webhook HMAC: ลงลายเซ็น NOTI→ร้าน ด้วย · ซิงก์ secret ICOPAY→NOTI · คู่มือพอร์ทัลร้านและ webhook-hmac-noti 5 ภาษา (HQ ปิด/ร้านเปิดเหมือนเดิม)'
        ]
      },
      howTo: {
        KO: [
          { title: '가맹', steps: ['업체관리→웹훅 서명 활성·시크릿 재발급', '가맹점API「서버 웹훅 보안(HMAC) — NOTI」확인', 'callbackUrl에서 X-Icopay-Signature 검증'] },
          { title: '본사', steps: ['웹훅 서명 본사 기본=OFF 유지', 'NOTI Provision 설정되어 있으면 저장/재발급 시 NOTI 자동 동기'] }
        ],
        EN: [
          { title: 'Merchant', steps: ['Company→Webhook signing Active + rotate', 'See Merchant API feature “HMAC — NOTI”', 'Verify X-Icopay-Signature on callbackUrl'] },
          { title: 'HQ', steps: ['Keep HQ webhook signing default OFF', 'With NOTI Provision configured, save/rotate syncs to NOTI'] }
        ],
        JP: [
          { title: '加盟', steps: ['Webhook署名を有効・再発行', '加盟API「HMAC — NOTI」を確認', 'callbackUrlで署名検証'] },
          { title: '本社', steps: ['本社既定OFFを維持', 'NOTI Provision設定時は保存/再発行で同期'] }
        ],
        CH: [
          { title: '商户', steps: ['启用 Webhook 签名并轮换密钥', '查看商户 API「HMAC — NOTI」', '在 callbackUrl 校验签名'] },
          { title: '总部', steps: ['保持总部默认 OFF', '已配置 NOTI Provision 时保存/轮换会同步'] }
        ],
        TH: [
          { title: 'ร้าน', steps: ['เปิดลายเซ็น Webhook + ออก secret', 'ดูฟีเจอร์ HMAC — NOTI ในพอร์ทัล', 'ตรวจหัวที่ callbackUrl'] },
          { title: 'HQ', steps: ['คงค่าเริ่ม HQ เป็นปิด', 'ถ้าตั้ง Provision แล้ว บันทึก/ออกใหม่จะซิงก์ไป NOTI'] }
        ]
      }
    },
    {
      version: '8.10',
      kind: 'minor',
      date: '2026-11-26',
      items: {
        KO: [
          '가맹 서버통보(웹훅) HMAC 서명: 본사 기본 OFF · 가맹 FOLLOW_HQ|Y|N(가맹 우선) · 헤더 X-Icopay-Signature v1= · 시크릿 재발급 · 메뉴얼·PHP/JSP 샘플(5개국어)'
        ],
        EN: [
          'Merchant server webhook HMAC: HQ default OFF · merchant FOLLOW_HQ|Y|N (merchant overrides) · header X-Icopay-Signature v1= · rotate secret · manuals & PHP/JSP samples (5 languages)'
        ],
        JP: [
          '加盟サーバWebhook HMAC署名: 本社既定OFF · 加盟FOLLOW_HQ|Y|N(加盟優先) · ヘッダX-Icopay-Signature v1= · シークレット再発行 · マニュアル・PHP/JSPサンプル(5言語)'
        ],
        CH: [
          '商户服务器 Webhook HMAC 签名：总部默认 OFF · 商户 FOLLOW_HQ|Y|N（商户优先）· 头 X-Icopay-Signature v1= · 密钥轮换 · 手册与 PHP/JSP 样例（5 语）'
        ],
        TH: [
          'ลายเซ็น HMAC Webhook เซิร์ฟเวอร์ร้าน: ค่าเริ่ม HQ ปิด · ร้าน FOLLOW_HQ|Y|N (ร้านมาก่อน) · หัว X-Icopay-Signature v1= · ออก secret ใหม่ · คู่มือและตัวอย่าง PHP/JSP (5 ภาษา)'
        ]
      },
      howTo: {
        KO: [
          { title: '본사', steps: ['본사정책 → 결제 라우팅 → 웹훅 서명(본사 기본)=비활성(기본)', '필요 시만 활성'] },
          { title: '가맹', steps: ['업체관리 → 가맹 상세 → 웹훅 서명', '활성 후 「시크릿 재발급」→ 가맹 서버에 ICOPAY_WEBHOOK_SIGN_SECRET 설정', 'notify_webhook.php 로 HMAC 검증'] }
        ],
        EN: [
          { title: 'HQ', steps: ['HQ Policy → Payment routing → Webhook signing (HQ default)=Inactive (default)', 'Enable only when needed'] },
          { title: 'Merchant', steps: ['Company → merchant detail → Webhook signing', 'Set Active → Rotate secret → set ICOPAY_WEBHOOK_SIGN_SECRET on merchant server', 'Verify with notify_webhook.php'] }
        ],
        JP: [
          { title: '本社', steps: ['本社ポリシー→決済ルーティング→Webhook署名(本社既定)=非活性(既定)', '必要な場合のみ有効'] },
          { title: '加盟', steps: ['事業者管理→加盟詳細→Webhook署名', '有効→シークレット再発行→加盟サーバにICOPAY_WEBHOOK_SIGN_SECRET', 'notify_webhook.phpで検証'] }
        ],
        CH: [
          { title: '总部', steps: ['总部政策→支付路由→Webhook 签名(总部默认)=停用(默认)', '仅在需要时启用'] },
          { title: '商户', steps: ['公司管理→商户详情→Webhook 签名', '启用→重新签发密钥→在商户服务器设置 ICOPAY_WEBHOOK_SIGN_SECRET', '用 notify_webhook.php 校验'] }
        ],
        TH: [
          { title: 'HQ', steps: ['นโยบาย HQ → เส้นทางชำระ → ลายเซ็น Webhook (ค่าเริ่ม HQ)=ปิด (ค่าเริ่ม)', 'เปิดเฉพาะเมื่อจำเป็น'] },
          { title: 'ร้าน', steps: ['จัดการบริษัท → รายละเอียดร้าน → ลายเซ็น Webhook', 'เปิด → ออก secret ใหม่ → ตั้ง ICOPAY_WEBHOOK_SIGN_SECRET ที่เซิร์ฟเวอร์ร้าน', 'ตรวจด้วย notify_webhook.php'] }
        ]
      }
    },
    {
      version: '8.9',
      kind: 'minor',
      date: '2026-11-26',
      items: {
        KO: [
          '해외(KSNET) 결제창: KSPAY language=ENG 전달·기본 영문 — 상점 영문명(ONTHELINE CO., LTD.) 표시. USD 매입 MID 세팅'
        ],
        EN: [
          'Overseas (KSNET) checkout: pass KSPAY language=ENG by default — English store name (ONTHELINE CO., LTD.). USD merchant MID configured'
        ],
        JP: [
          '海外(KSNET)決済画面: KSPAY language=ENGを既定で送信 — 店舗英名(ONTHELINE CO., LTD.)表示。USD加盟MID設定'
        ],
        CH: [
          '海外(KSNET)支付窗：默认传 KSPAY language=ENG — 显示店铺英文名(ONTHELINE CO., LTD.)。已配置 USD 商户 MID'
        ],
        TH: [
          'หน้าต่างชำระต่างประเทศ (KSNET): ส่ง language=ENG เป็นค่าเริ่ม — ชื่อร้านอังกฤษ (ONTHELINE CO., LTD.) ตั้งค่า MID USD แล้ว'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['해외 결제창 열기(lang 생략 시 ENG)', 'KSPAY 팝업 상점명이 ONTHELINE CO., LTD. 영문인지 확인'] }],
        EN: [{ title: 'Check', steps: ['Open overseas checkout (defaults to ENG)', 'Confirm KSPAY popup shows ONTHELINE CO., LTD.'] }],
        JP: [{ title: '確認', steps: ['海外決済画面を開く(lang省略時ENG)', 'KSPAYの店舗名がONTHELINE CO., LTD.か確認'] }],
        CH: [{ title: '确认', steps: ['打开海外支付窗（省略 lang 时为 ENG）', '确认 KSPAY 弹窗店名为 ONTHELINE CO., LTD.'] }],
        TH: [{ title: 'ตรวจ', steps: ['เปิดหน้าต่างชำระต่างประเทศ (ไม่ใส่ lang = ENG)', 'ตรวจชื่อร้านใน KSPAY เป็น ONTHELINE CO., LTD.'] }]
      }
    },
    {
      version: '8.8',
      kind: 'minor',
      date: '2026-11-26',
      items: {
        KO: [
          '가맹 수신통보 URL: 운영 PG·노티이력에 더해 결제내역(van) PG도 표시 — 운영 OFF여도 OMSPAY 등 사용 이력이 있으면 입구 유지(기존 로직 additive)'
        ],
        EN: [
          'Merchant inbound notify URLs: also include PGs from payment history (van) — e.g. OMSPAY stays visible when operational is OFF if history exists (additive to existing logic)'
        ],
        JP: [
          '加盟受信通知URL: 運用PG・ノティ履歴に加え決済履歴(van)のPGも表示 — 運用OFFでもOMSPAY等の利用履歴があれば入口を維持(既存ロジックにadditive)'
        ],
        CH: [
          '商户接收通知 URL：在运营 PG、通知履历之外，也显示交易记录(van)中的 PG — 即使关闭运营，若有 OMSPAY 等使用记录仍保留入口（在既有逻辑上叠加）'
        ],
        TH: [
          'URL รับแจ้งร้าน: นอกจาก PG ที่เปิดใช้และประวัติ NOTI ยังแสดง PG จากประวัติชำระ (van) — แม้ปิดใช้งาน ถ้าเคยใช้ OMSPAY ฯลฯ ทางเข้ายังอยู่ (เพิ่มบนตรรกะเดิม)'
        ]
      },
      howTo: {
        KO: [{ title: '확인', steps: ['업체관리 → 가맹 상세 → 수신통보 URL', '운영 OFF인 PG라도 결제내역 van 이 있으면 표에 표시'] }],
        EN: [{ title: 'Check', steps: ['Merchants → detail → Inbound notify URLs', 'PGs with payment history appear even when operational is OFF'] }],
        JP: [{ title: '確認', steps: ['加盟詳細→受信通知URL', '運用OFFでも決済履歴vanがあれば表に表示'] }],
        CH: [{ title: '确认', steps: ['商户详情→接收通知 URL', '即使运营关闭，有交易 van 仍显示'] }],
        TH: [{ title: 'ตรวจ', steps: ['รายละเอียดร้าน → URL รับแจ้ง', 'แม้ปิดใช้งาน ถ้ามีประวัติ van จะโชว์'] }]
      }
    },
    {
      version: '8.7',
      kind: 'minor',
      date: '2026-11-24',
      items: {
        KO: [
          '이메일증명: 본사(기본 활성)·가맹(본사설정 따름) — 활성 시 PG에 실제 구매자 이메일, 비활성 시 noreply@icopay.co.kr 치환(PAYSO·TAZAPAY)'
        ],
        EN: [
          'Buyer email to PG: HQ default Active, merchant Follow HQ — Active sends real buyer email; Inactive uses noreply@icopay.co.kr (PAYSO·TAZAPAY)'
        ],
        JP: [
          'メール証明: 本社(既定・有効)・加盟(本社設定に従う) — 有効時は実購入者メールをPGへ、無効時はnoreply@icopay.co.kr(PAYSO・TAZAPAY)'
        ],
        CH: [
          '邮箱证明：总部默认启用、商户跟随总部 — 启用向 PG 发真实买家邮箱，停用则 noreply@icopay.co.kr（PAYSO·TAZAPAY）'
        ],
        TH: [
          'ยืนยันอีเมล: HQ เปิดเป็นค่าเริ่ม · ร้านตาม HQ — เปิดส่งอีเมลผู้ซื้อจริง / ปิดใช้ noreply@icopay.co.kr (PAYSO·TAZAPAY)'
        ]
      },
      howTo: {
        KO: [
          {
            title: '설정 위치',
            steps: [
              '본사정책 → 결제·URL → 결제 라우팅 → 「이메일증명」(기본 활성)',
              '업체관리 → 가맹 상세 → 「이메일증명」카드(기본 본사설정 따름). 가맹이 활성/비활성으로 바꾸면 가맹 우선'
            ]
          }
        ],
        EN: [
          {
            title: 'Where to set',
            steps: [
              'HQ Policy → Payment·URL → Payment routing → Buyer email to PG (default Active)',
              'Merchant detail → Buyer email to PG card (default Follow HQ). Merchant Active/Inactive overrides HQ'
            ]
          }
        ],
        JP: [
          {
            title: '設定場所',
            steps: [
              '本社ポリシー→決済・URL→決済ルーティング→メール証明(既定・有効)',
              '加盟詳細→メール証明カード(既定・本社設定に従う)。加盟の有効/無効が本社より優先'
            ]
          }
        ],
        CH: [
          {
            title: '设置位置',
            steps: [
              '总部政策→支付·URL→支付路由→邮箱证明（默认启用）',
              '商户详情→邮箱证明卡（默认跟随总部）。商户启用/停用优先于总部'
            ]
          }
        ],
        TH: [
          {
            title: 'ที่ตั้งค่า',
            steps: [
              'นโยบาย HQ → ชำระ·URL → เส้นทางชำระ → ยืนยันอีเมล (ค่าเริ่มเปิด)',
              'รายละเอียดร้าน → การ์ดยืนยันอีเมล (ค่าเริ่มตาม HQ) ถ้าร้านเลือกเปิด/ปิดจะมาก่อน HQ'
            ]
          }
        ]
      }
    },
    {
      version: '8.6',
      kind: 'minor',
      date: '2026-11-23',
      items: {
        KO: [
          'Tazapay 카드 인라인 연동 — Create Payin·client_token·embed 결제창, ICOPAY/NOTI 웹훅만 노출',
          '가맹 비식별: reference_id 불투명 ref·description=Payment·statement_descriptor=ICOPAY'
        ],
        EN: [
          'Tazapay inline card — Create Payin, client_token embed checkout, ICOPAY/NOTI webhooks only',
          'Merchant privacy: opaque reference_id, description=Payment, statement_descriptor=ICOPAY'
        ],
        JP: [
          'Tazapayカードインライン連携 — Payin作成・client_token・embed、ICOPAY/NOTI Webhookのみ',
          '加盟非識別: 不透明reference_id・description=Payment・statement_descriptor=ICOPAY'
        ],
        CH: [
          'Tazapay 卡内嵌 — Create Payin·client_token·embed，仅 ICOPAY/NOTI  webhook',
          '商户脱敏：不透明 reference_id、description=Payment、statement_descriptor=ICOPAY'
        ],
        TH: [
          'Tazapay การ์ด inline — Create Payin·client_token·embed, webhook เฉพาะ ICOPAY/NOTI',
          'ความเป็นส่วนตัวร้าน: reference_id ไม่ระบุตัวตน · description=Payment · descriptor=ICOPAY'
        ]
      }
    },
    {
      version: '8.5',
      kind: 'minor',
      date: '2026-11-23',
      items: {
        KO: [
          '간편결제 UI URL: 부제 아래에 미리보기 주소·복사 — /pay-simple/{업체}?preview=1 로 저장된 로고·노출·안내·모형 QR 확인(금액 0)'
        ],
        EN: [
          'Simple pay UI URL under subtitle with copy — /pay-simple/{mid}?preview=1 shows saved logo, visibility, copy, mock QR (zeros)'
        ],
        JP: [
          'かんたん決済UI URLを副題下に表示・コピー — /pay-simple/{MID}?preview=1 で保存設定・模型QR確認(金額0)'
        ],
        CH: [
          '简易支付 UI URL（副标题下，可复制）— /pay-simple/{商户}?preview=1 查看已存标志/显隐/文案与示意二维码（金额0）'
        ],
        TH: [
          'URL UI ชำระง่ายใต้หัวข้อรอง + คัดลอก — /pay-simple/{ร้าน}?preview=1 ดูโลโก้ การแสดง ข้อความ และ QR จำลอง (ยอด 0)'
        ]
      }
    },
    {
      version: '8.4',
      kind: 'minor',
      date: '2026-11-23',
      items: {
        KO: [
          '가맹 비식별 보강: 결제사(PG)에는 ICOPAY·NOTI만 전달 — 가맹 상호·홈페이지·도메인·IP·가맹 도메인 이메일 차단',
          'PAYSO/OMSPAY return·postback URL 화이트리스트·customerEmail 중립화·description=Payment 강제'
        ],
        EN: [
          'Merchant privacy harden: PG sees only ICOPAY/NOTI — block merchant trade name, homepage, domain, IP, merchant-domain email',
          'PAYSO/OMSPAY: whitelist return/postback; neutral customerEmail; force description=Payment'
        ],
        JP: [
          '加盟非識別強化: PGにはICOPAY・NOTIのみ — 加盟商号・HP・ドメイン・IP・加盟ドメインメール遮断',
          'PAYSO/OMSPAY: return/postback許可・customerEmail中立・description=Payment強制'
        ],
        CH: [
          '商户脱敏加强：PG仅知 ICOPAY/NOTI — 拦截商户字号、官网、域名、IP、商户域名邮箱',
          'PAYSO/OMSPAY：return/postback 白名单、中立邮箱、强制 description=Payment'
        ],
        TH: [
          'เสริมความเป็นส่วนตัวร้าน: PG รู้แค่ ICOPAY/NOTI — บล็อกชื่อร้าน โฮมเพจ โดเมน IP อีเมลโดเมนร้าน',
          'PAYSO/OMSPAY: whitelist return/postback · อีเมลกลาง · description=Payment'
        ]
      }
    },
    {
      version: '8.3',
      kind: 'minor',
      date: '2026-11-23',
      items: {
        KO: [
          'PAYSO: PG 웹훅이 없어도 ICOPAY가 실패(만료·복귀타임아웃 등)로 확정하면 가맹 수신통보(실패) 필수 송신',
          '실패 통보 본문에 outcomeReasonCode·사유 포함·미송신 실패건 주기적 catch-up'
        ],
        EN: [
          'PAYSO: on ICOPAY-confirmed fail (expire/return timeout) always send merchant fail notify even without PG webhook',
          'Fail payload includes outcomeReasonCode; catch-up for fails missing outbound'
        ],
        JP: [
          'PAYSO: PGウェブフック無しでもICOPAY失敗確定時は加盟へ失敗通知を必須送信',
          '失敗通知にoutcomeReasonCode・未送信失敗のcatch-up'
        ],
        CH: [
          'PAYSO：即使无 PG Webhook，ICOPAY 确认失败时也必须向商户发送失败通知',
          '失败通知含 outcomeReasonCode；补发未外发失败单'
        ],
        TH: [
          'PAYSO: แม้ไม่มี webhook จาก PG เมื่อ ICOPAY ยืนยันล้มเหลวต้องแจ้งร้าน (fail)',
          'payload มี outcomeReasonCode และ catch-up รายการที่ยังไม่ส่ง'
        ]
      }
    },
    {
      version: '8.2',
      kind: 'minor',
      date: '2026-11-22',
      items: {
        KO: [
          '간편결제 미사용(redirect): 가맹 API payUrl 진입 시 ICOPAY 확인창에 정지·「결제하기」클릭 후에만 PG 카드창 이동(자동 건너뛰기 제거)'
        ],
        EN: [
          'Simple QR OFF (redirect): stop on ICOPAY confirm form for merchant API payUrl; go to PG card only after Pay click (no auto-skip)'
        ],
        JP: [
          'かんたんOFF(redirect): 加盟API payUrlはICOPAY確認画面で停止・「支払う」後のみPGカードへ(自動スキップ廃止)'
        ],
        CH: [
          '简易支付关(redirect)：商户 API payUrl 停在 ICOPAY 确认页，点「支付」后才进 PG 卡窗（取消自动跳过）'
        ],
        TH: [
          'ปิดชำระง่าย(redirect): หยุดที่หน้ายืนยัน ICOPAY สำหรับ payUrl API · กดชำระก่อนไปหน้าบัตร PG (เลิกข้ามอัตโนมัติ)'
        ]
      }
    },
    {
      version: '8.1',
      kind: 'minor',
      date: '2026-11-22',
      items: {
        KO: [
          'PAYSO 오성공 방지: 웹훅 키 없/주문번호만이면 Order Detail 실승인 확인 후에만 성공·이미 실패(99)는 미검증 웹훅으로 덮지 않음',
          '복귀 타임아웃 직전 Order Detail 재확인·오성공(폴링실패 사유 남은 10) 정정 가능·이력 정정(6000000057)',
          '간편결제 미사용 redirect: payUrl=/checkout(PC·모바일 동일). 간편결제 ON만 /pay-simple'
        ],
        EN: [
          'PAYSO false-paid guard: without usable webhook keys require Order Detail paid; never overwrite fail(99) without verify',
          'Order Detail check before return-timeout fail; correct inconsistent paid rows (6000000057)',
          'Simple QR OFF → payUrl=/checkout (PC+mobile). Simple ON → /pay-simple only'
        ],
        JP: [
          'PAYSO誤成功防止: ウェブフックキー不良時はOrder Detail確認後のみ成功・失敗(99)は未検証で上書きしない',
          'タイムアウト前にOrder Detail再確認・誤成功履歴訂正(6000000057)',
          'かんたんOFF→payUrl=/checkout。ONのみ/pay-simple'
        ],
        CH: [
          'PAYSO 防误成功：Webhook 无有效键时须 Order Detail 确认后才成功；未验证不覆盖失败(99)',
          '超时前 Order Detail 复核·误成功记录订正(6000000057)',
          '简易支付关→payUrl=/checkout；开→仅 /pay-simple'
        ],
        TH: [
          'กัน PAYSO สำเร็จเท็จ: ไม่มีคีย์ webhook ที่ใช้ได้ต้องยืนยัน Order Detail ก่อน · ไม่ทับ 99 โดยไม่ตรวจ',
          'ตรวจ Order Detail ก่อน timeout · แก้ประวัติสำเร็จผิด (6000000057)',
          'ปิดชำระง่าย→payUrl=/checkout · เปิด→/pay-simple'
        ]
      }
    },
    {
      version: '8.0',
      kind: 'minor',
      date: '2026-11-22',
      items: {
        KO: [
          'PAYSO 리다이렉트: 웹훅이 주문번호를 PG키로 보내도 저장 ref로 승인 확정 + 복귀 폴링 시 Order Detail 재조회(확인중 타임아웃 실패 방지)'
        ],
        EN: [
          'PAYSO redirect: confirm paid using stored ref when webhook sends orderNo as PG key + Order Detail probe on return poll (avoid awaiting timeout fail)'
        ],
        JP: [
          'PAYSOリダイレクト: ウェブフックが注文番号をPGキーにしても保存refで承認確定 + 復帰ポーリングでOrder Detail再照会'
        ],
        CH: [
          'PAYSO 跳转：Webhook 用订单号当 PG 键时改用已存 ref 确认成功 + 返回轮询 Order Detail 复核'
        ],
        TH: [
          'PAYSO redirect: ยืนยันด้วย ref ที่เก็บไว้เมื่อ webhook ส่งเลขคำสั่งเป็นคีย์ PG + ตรวจ Order Detail ตอน poll กลับ'
        ]
      }
    },
    {
      version: '7.9',
      kind: 'minor',
      date: '2026-11-22',
      items: {
        KO: [
          '결제창 구매자입력 기본·API 금액고정을 간편결제 QR URL 블록에서 분리 →「결제창 표시 기본값」으로 이동(간편결제 노출 설정과 혼동 방지)'
        ],
        EN: [
          'Move checkout buyer-input defaults & API amount lock out of Simple-pay QR URL block → Checkout display defaults (avoid confusion)'
        ],
        JP: [
          '購入者入力既定・API金額固定をかんたんQR URLブロックから分離→決済画面表示既定へ(混同防止)'
        ],
        CH: [
          '将购买人输入默认与 API 金额锁定移出简易支付 QR URL 区块→支付窗显示默认（防混淆）'
        ],
        TH: [
          'ย้ายค่าเริ่มผู้ซื้อ/ล็อกยอด API ออกจากบล็อกชำระง่าย QR URL → ค่าเริ่มแสดงหน้าชำระ (กันสับสน)'
        ]
      }
    },
    {
      version: '7.8',
      kind: 'minor',
      date: '2026-11-22',
      items: {
        KO: [
          '웹결제 구매자입력(배송·이메일·국가·전화·성명·주문번호): 가맹「본사설정 따름」+ 본사「결제창 구매자입력 기본」(간편결제 안내와 분리)'
        ],
        EN: [
          'Web-pay buyer fields (ship/email/country/phone/name/order no.): merchant Follow-HQ + HQ buyer-input defaults (separate from Simple pay copy)'
        ],
        JP: [
          'ウェブ決済の購入者入力(配送・メール・国・電話・氏名・注文番号): 加盟「本社設定に従う」+ 本社「決済画面購入者入力既定」(かんたん案内と分離)'
        ],
        CH: [
          '网页支付购买人字段(配送/邮箱/国家/电话/姓名/订单号)：商户「跟随总部」+ 总部「支付窗购买人输入默认」(与简易支付提示分离)'
        ],
        TH: [
          'ฟิลด์ผู้ซื้อชำระเว็บ (ที่อยู่/อีเมล/ประเทศ/โทร/ชื่อ/เลขคำสั่ง): ตาม HQ + ค่าเริ่ม HQ (แยกจากข้อความชำระง่าย)'
        ]
      }
    },
    {
      version: '7.7',
      kind: 'minor',
      date: '2026-11-22',
      items: {
        KO: [
          '「간편결제 QR URL 결제 안내」를 REDIRECT 결제 안내와 분리(간편결제 ON 업체 /pay-simple 전용)',
          '본사「카드+크립토 수단선택창 문구」카드 제목 표시 복구'
        ],
        EN: [
          'Separate 「Simple pay QR URL messages」 from REDIRECT copy (only when Simple QR ON /pay-simple)',
          'Restore HQ card title for Card+Crypto means-selection copy'
        ],
        JP: [
          '「かんたんQR URL案内」をREDIRECT案内から分離(かんたんON加盟/pay-simpleのみ)',
          '本社「カード+暗号 手段選択文言」カードタイトル表示を復旧'
        ],
        CH: [
          '将「简易支付 QR URL 提示」与 REDIRECT 提示分离（仅简易支付 ON 的 /pay-simple）',
          '恢复总部「卡+加密手段选择文案」卡片标题'
        ],
        TH: [
          'แยก「ข้อความชำระง่าย QR URL」จาก REDIRECT (เฉพาะร้านที่เปิด /pay-simple)',
          'คืนหัวการ์ดข้อความเลือกช่องทางบัตร+คริปโตของ HQ'
        ]
      }
    },
    {
      version: '7.6',
      kind: 'minor',
      date: '2026-11-22',
      items: {
        KO: [
          '본사 결제 라우팅: 「카드+크립토 수단선택창 문구」카드 제목 누락 수정'
        ],
        EN: [
          'HQ Payment routing: restore missing card title for Card+Crypto means-selection copy'
        ],
        JP: [
          '本社決済ルーティング: 「カード+暗号 手段選択文言」カードタイトル欠落を修正'
        ],
        CH: [
          '总部支付路由：修复「卡+加密手段选择文案」卡片标题缺失'
        ],
        TH: [
          'เส้นทางชำระ HQ: แก้หัวการ์ดข้อความเลือกช่องทางบัตร+คริปโตที่หายไป'
        ]
      }
    },
    {
      version: '7.5',
      kind: 'minor',
      date: '2026-11-22',
      items: {
        KO: [
          '간편결제 로고·부제: 가맹이 「본사설정 따름」이 아니면 가맹이 본사보다 우선(안내 문구 명시)'
        ],
        EN: [
          'Simple pay logo/subtitle: when merchant is not Follow-HQ, merchant settings override HQ (stated in UI notes)'
        ],
        JP: [
          'かんたんロゴ・副題: 加盟が「本社設定に従う」でない場合は加盟が本社より優先(案内に明記)'
        ],
        CH: [
          '简易支付 Logo/副标题：商户非「跟随总部」时商户优先于总部（界面说明已写明）'
        ],
        TH: [
          'โลโก้/คำบรรยายชำระง่าย: ถ้าร้านไม่ใช่ตาม HQ ร้านมีลำดับเหนือ HQ (ระบุในคำอธิบาย)'
        ]
      }
    },
    {
      version: '7.4',
      kind: 'minor',
      date: '2026-11-22',
      items: {
        KO: [
          '간편결제(/pay-simple) 로고·부제: 본사·가맹에서 웹결제 따름·API 따름·직접설정·미활성. 웹용 QR은 URL /checkout 전용(간편결제 아님) 문구 명확화'
        ],
        EN: [
          'Simple pay (/pay-simple) logo/subtitle: HQ/merchant FOLLOW_WEB·FOLLOW_API·direct·off. Web QR labeled as URL /checkout only (not Simple pay)'
        ],
        JP: [
          'かんたん(/pay-simple)ロゴ・副題: 本社・加盟でウェブ従う・API従う・直接・非活性。ウェブ用QRはURL /checkout専用と明記'
        ],
        CH: [
          '简易支付(/pay-simple) Logo/副标题：总部/商户可跟随网页·API·直接设置·关闭。网页用QR标明仅为 URL /checkout'
        ],
        TH: [
          'ชำระง่าย(/pay-simple) โลโก้/คำบรรยาย: HQ/ร้าน ตามเว็บ·ตาม API·ตั้งเอง·ปิด ระบุ QR เว็บเป็น /checkout เท่านั้น'
        ]
      }
    },
    {
      version: '7.3',
      kind: 'minor',
      date: '2026-11-22',
      items: {
        KO: [
          '가맹 등록·정보 「웹결제 사용 / 대표 기본상품정보」카드를 빨강 파스텔로 구분(중요 URL 결제 설정)'
        ],
        EN: [
          'Merchant register/detail: Web pay / default product card uses red pastel to mark important URL-pay settings'
        ],
        JP: [
          '加盟登録・情報「ウェブ決済/代表基本商品」カードを赤パステルで区分(重要URL決済)'
        ],
        CH: [
          '商户注册/详情「网页支付/代表默认商品」卡片用红色粉彩区分（重要 URL 支付设置）'
        ],
        TH: [
          'หน้าร้าน「เว็บชำระ/สินค้าเริ่มต้น」ใช้พาสเทลแดงแยก (ตั้งค่า URL สำคัญ)'
        ]
      }
    },
    {
      version: '7.2',
      kind: 'minor',
      date: '2026-11-22',
      items: {
        KO: [
          '간편결제(/pay-simple): 언어 전환 시 「결제 완료를 확인하는 중…」폴링 문구도 5개국어로 갱신'
        ],
        EN: [
          'Simple pay (/pay-simple): polling status text updates in all 5 languages when switching language'
        ],
        JP: [
          'かんたん(/pay-simple): 言語切替時に「支払い完了を確認中…」も5言語で更新'
        ],
        CH: [
          '简易支付(/pay-simple)：切换语言时轮询「确认支付中…」文案同步五语更新'
        ],
        TH: [
          'ชำระง่าย(/pay-simple): สลับภาษาแล้วข้อความรอตรวจชำระอัปเดต 5 ภาษา'
        ]
      }
    },
    {
      version: '7.1',
      kind: 'minor',
      date: '2026-11-22',
      items: {
        KO: [
          '간편결제(/pay-simple) DP 금액: 「금액」행·「예상 청구」행으로 분리(표시 통화 행 없음). STANDARD는 금액만'
        ],
        EN: [
          'Simple pay (/pay-simple) DP: separate Amount and Est. charge rows (no Display-currency row). STANDARD shows amount only'
        ],
        JP: [
          'かんたん(/pay-simple) DP: 「金額」行と「予想請求」行に分離(表示通貨行なし)。一般は金額のみ'
        ],
        CH: [
          '简易支付(/pay-simple) DP：金额行与预计扣款行分开（无显示货币行）。普通仅显示金额'
        ],
        TH: [
          'ชำระง่าย(/pay-simple) DP: แยกแถวยอดกับยอดเรียกเก็บโดยประมาณ (ไม่มีแถวสกุลแสดง) STANDARD แสดงยอดอย่างเดียว'
        ]
      }
    },
    {
      version: '7.0',
      kind: 'minor',
      date: '2026-11-22',
      items: {
        KO: [
          '【필수】간편결제 PC/모바일 규칙 명시: 가맹은 redirect/prepare만 유지·ON 시 payUrl 자동 /pay-simple(연동 수정 없음). PC=QR만·모바일=확인 후 「결제하기」→ 기존 /checkout. API는 UA로 payUrl 미분기. 본사·가맹 UI·API 힌트에 동일 명시'
        ],
        EN: [
          '[Required] Simple pay PC/Mobile rules documented: merchant keeps redirect/prepare; ON auto-rewrites payUrl to /pay-simple (no code change). PC=QR only·Mobile=confirm then Pay → existing /checkout. API does not split payUrl by UA. Same text on HQ/merchant UI and API hint'
        ],
        JP: [
          '【必須】かんたん決済PC/モバイル規則を明示: 加盟はredirect/prepareのまま、ON時payUrl自動/pay-simple。PC=QRのみ・モバイル=確認後「支払う」→既存/checkout。APIはUAでpayUrlを分けない。本社・加盟UI・APIヒントに同文'
        ],
        CH: [
          '【必需】明示简易支付 PC/手机规则：商户仍只调 redirect/prepare；开启后 payUrl 自动 /pay-simple。PC=仅二维码·手机=确认后「支付」→现有 /checkout。API 不按 UA 分 payUrl。总部/商户 UI 与 API 提示同文'
        ],
        TH: [
          '[จำเป็น] ระบุกฎชำระง่าย PC/มือถือ: ร้านใช้ redirect/prepare อย่างเดิม เมื่อเปิด payUrl เป็น /pay-simple อัตโนมัติ PC=QR อย่างเดียว·มือถือ=ยืนยันแล้วกดชำระ→/checkout เดิม API ไม่แยก payUrl ตาม UA ข้อความเดียวกันที่ HQ/ร้านและ API hint'
        ]
      }
    },
    {
      version: '6.99',
      kind: 'minor',
      date: '2026-11-22',
      items: {
        KO: [
          '간편결제: DP 금액 2줄(표시·청구금액). RE 상·하단 안내를 /pay-simple 과 공유. 「결제 완료 확인」파란 바 버튼. 가맹 간편결제 ON 시 redirect/prepare 가 자동 /pay-simple (가맹 수정 없음)'
        ],
        EN: [
          'Simple pay: DP amount on 2 lines; RE lead/hint shared with /pay-simple; Check-status is a blue bar button; when Simple QR ON, redirect/prepare returns /pay-simple (no merchant code change)'
        ],
        JP: [
          'かんたん決済: DP金額2行、RE上下案内を/pay-simpleと共有、「支払い完了確認」青バー、加盟ON時redirect/prepareが自動/pay-simple'
        ],
        CH: [
          '简易支付：DP 金额两行；RE 上下文案与 /pay-simple 共用；「确认支付」蓝条按钮；商户开启后 redirect/prepare 自动返回 /pay-simple'
        ],
        TH: [
          'ชำระง่าย: ยอด DP 2 บรรทัด ข้อความบน/ล่าง RE ใช้ร่วม /pay-simple ปุ่มยืนยันแถบน้ำเงิน เมื่อเปิดแล้ว redirect/prepare ได้ /pay-simple อัตโนมัติ'
        ]
      }
    },
    {
      version: '6.98',
      kind: 'minor',
      date: '2026-11-22',
      items: {
        KO: [
          '간편결제 QR: DP면 「금액 100 JPY / 청구통화 100 THB」표시·청구통화 결제. STANDARD는 금액만. 가맹 API 연동 채널에서 주문번호·상품·성명·이메일·전화 노출 활성/비활성'
        ],
        EN: [
          'Simple QR: DP shows 「100 JPY / Charge currency 100 THB」 and charges settlement currency; STANDARD shows amount only. Per-field show toggles on Merchant API channels'
        ],
        JP: [
          'かんたんQR: DPは「100 JPY / 請求通貨 100 THB」表示・請求通貨決済。一般は金額のみ。加盟APIチャネルで注文番号・商品・氏名・メール・電話の表示ON/OFF'
        ],
        CH: [
          '简易QR：DP 显示「100 JPY / 扣款货币 100 THB」并以扣款货币结算；普通仅显示金额。商户 API 渠道可开关订单号·商品·姓名·邮箱·电话显示'
        ],
        TH: [
          'QR ง่าย: DP แสดง 「100 JPY / สกุลเรียกเก็บ 100 THB」และเรียกเก็บด้วยสกุลนั้น STANDARD แสดงยอดอย่างเดียว สวิตช์แสดงเลขคำสั่ง·สินค้า·ชื่อ·อีเมล·โทร ที่ช่อง Merchant API'
        ]
      }
    },
    {
      version: '6.97',
      kind: 'minor',
      date: '2026-11-22',
      items: {
        KO: [
          '간편결제(/pay-simple): PC는「이 기기에서 결제」·「QR 코드로 결제」버튼 없이 QR만 자동 표시·문구「휴대폰 카메라로 스캔 후 결제 진행」「결제후 자동 완료」. 모바일만 이 기기 결제'
        ],
        EN: [
          'Simple pay (/pay-simple): On PC, no Pay-here/QR buttons—QR auto-shown with scan & auto-complete copy. Pay-on-device only on mobile'
        ],
        JP: [
          'かんたん決済(/pay-simple): PCは「この端末で支払う」・QRボタンなし、QR自動表示とスキャン/自動完了文言。端末払いはモバイルのみ'
        ],
        CH: [
          '简易支付(/pay-simple)：PC 无「本机支付」/二维码按钮，仅自动显示二维码及扫码/自动完成文案；仅手机可本机支付'
        ],
        TH: [
          'ชำระง่าย(/pay-simple): บน PC ไม่มีปุ่มชำระที่นี่/QR — แสดง QR อัตโนมัติและข้อความสแกน/ปิดงานอัตโนมัติ ชำระบนเครื่องได้เฉพาะมือถือ'
        ]
      }
    },
    {
      version: '6.96',
      kind: 'minor',
      date: '2026-11-22',
      items: {
        KO: [
          '가맹「가맹 API 연동 채널」카드 보라색 파스텔(헤더·본문)로 구분 표시'
        ],
        EN: [
          'Merchant「API integration channels」card uses purple pastel header and body'
        ],
        JP: [
          '加盟「加盟店 API 連携チャネル」カードを紫パステル(ヘッダ・本文)で区別'
        ],
        CH: [
          '商户「商户 API 对接渠道」卡片改为紫色粉彩（标题与正文）'
        ],
        TH: [
          'การ์ด「ช่อง Merchant API」ของร้านเป็นพาสเทลม่วง (หัว+เนื้อ)'
        ]
      }
    },
    {
      version: '6.95',
      kind: 'minor',
      date: '2026-11-22',
      items: {
        KO: [
          '간편결제(QR URL): REDIRECT 확장. 가맹·본사 ON 시 simple/prepare → /pay-simple 확인·QR·이 기기 결제 → 기존 checkout·NOTI. 기본 미사용(기존 연동 무영향). 다른 기기 경고·브라우저 Autofill 유지'
        ],
        EN: [
          'Simple pay (QR URL): REDIRECT extension. When HQ+merchant ON: simple/prepare → /pay-simple confirm·QR·pay here → existing checkout·NOTI. Default OFF (no impact). Soft device warn; browser Autofill unchanged'
        ],
        JP: [
          'かんたん決済(QR URL): REDIRECT拡張。本社・加盟ON時 simple/prepare→/pay-simple確認・QR・この端末払い→既存checkout・NOTI。既定OFF。端末警告・ブラウザAutofill'
        ],
        CH: [
          '简易支付(QR URL)：REDIRECT 扩展。总部+商户开启后 simple/prepare→/pay-simple 确认·QR·本机支付→现有 checkout·NOTI。默认关。异设备提示；浏览器自动填充不变'
        ],
        TH: [
          'ชำระง่าย(QR URL): ส่วนขยาย REDIRECT เมื่อ HQ+ร้านเปิด simple/prepare→/pay-simple ยืนยัน·QR·ชำระที่เครื่อง→checkout·NOTI เดิม ค่าเริ่มปิด คำเตือนเครื่องอื่น; Autofill เบราว์เซอร์'
        ]
      }
    },
    {
      version: '6.94',
      kind: 'minor',
      date: '2026-11-22',
      items: {
        KO: [
          'RE 결제창 상·하단 안내 가운데 정렬·문구 정리. 본사정책·가맹「API URL REDIRECT 중계 결제」에서 본사따름/활성/직접입력/비활성 설정(가맹 우선, REDIRECT·RE URL만)'
        ],
        EN: [
          'RE checkout top/bottom messages centered; HQ + merchant API URL REDIRECT card: Follow HQ/Active/Custom/Off (merchant wins; RE only)'
        ],
        JP: [
          'RE決済の上下案内を中央寄せ・文言整理。本社・加盟「API URL REDIRECT中継」で本社設定/活性/直接入力/非活性(加盟優先、REのみ)'
        ],
        CH: [
          'RE 支付页上下提示居中并改文案；总部与商户「API URL REDIRECT 中继」支持跟随总部/启用/手输/关闭(商户优先，仅 RE)'
        ],
        TH: [
          'จัดกลางข้อความบน/ล่างหน้า RE และตั้งค่า HQ+ร้าน「API URL REDIRECT」: ตาม HQ/เปิด/กรอกเอง/ปิด (ร้านมาก่อน, เฉพาะ RE)'
        ]
      }
    },
    {
      version: '6.93',
      kind: 'minor',
      date: '2026-11-22',
      items: {
        KO: [
          '리다이렉트 결제창 하단 안내: 「다음 화면에서 카드정보를 입력하고 결제 합니다.」(PAYSO·OMSPAY·KSNET, 5개국어)'
        ],
        EN: [
          'Redirect checkout footer hint: enter card details on the next screen to pay (PAYSO·OMSPAY·KSNET, 5 languages)'
        ],
        JP: [
          'リダイレクト決済の下部案内を「次の画面でカード情報を入力してお支払い」に簡略化(PAYSO・OMSPAY・KSNET、5言語)'
        ],
        CH: [
          '跳转支付页底部提示改为「请在下一屏输入卡信息并完成支付」(PAYSO·OMSPAY·KSNET，五语)'
        ],
        TH: [
          'ข้อความท้ายหน้าระบบ redirect: กรอกข้อมูลบัตรในหน้าถัดไปแล้วชำระ (PAYSO·OMSPAY·KSNET, 5 ภาษา)'
        ]
      }
    },
    {
      version: '6.92',
      kind: 'minor',
      date: '2026-11-22',
      items: {
        KO: [
          'KSNET 리다이렉트 결제창 UI를 PAYSO·OMSPAY와 동일 pay-row 구조로 통일. 주문번호 행은 가맹「주문번호」설정(기본 비활성)일 때만 표시(서버 orderNo는 유지)'
        ],
        EN: [
          'Unify KSNET redirect checkout UI to PAYSO/OMSPAY pay-row layout. Order-no row shows only when merchant Order no. setting is ON (default OFF; server orderNo kept)'
        ],
        JP: [
          'KSNETリダイレクト決済UIをPAYSO・OMSPAYと同じpay-row構成に統一。注文番号行は加盟「注文番号」設定ON時のみ表示(既定OFF、サーバorderNoは維持)'
        ],
        CH: [
          'KSNET 跳转支付页 UI 与 PAYSO/OMSPAY 的 pay-row 结构统一。订单号行仅在商户「订单号」开启时显示(默认关，服务端 orderNo 仍保留)'
        ],
        TH: [
          'รวม UI หน้า redirect ของ KSNET ให้โครง pay-row เหมือน PAYSO/OMSPAY — แสดงแถวเลขคำสั่งเมื่อร้านเปิด「เลขคำสั่ง」(ปิดเป็นค่าเริ่ม, เก็บ orderNo ฝั่งเซิร์ฟเวอร์)'
        ]
      }
    },
    {
      version: '6.91',
      kind: 'minor',
      date: '2026-11-22',
      items: {
        KO: [
          '결제내역 VIEW SETTING(총본사): 「주문번호(PG)」열·헬로 추가(기본 OFF). PAYSO 승인 후 Order Detail로 마스킹 카드 적재, KSNET 노티·미러에 카드번호 보강'
        ],
        EN: [
          'Pay history VIEW SETTING (root HQ): add Order no. (PG) column/hello (default OFF); PAYSO fills masked card via Order Detail after pay; KSNET notify/mirror stores card'
        ],
        JP: [
          '決済履歴 VIEW SETTING(総本部):「注文番号(PG)」列・Hello追加(既定OFF)。PAYSO承認後Order Detailでマスクカード格納、KSNETノティ・ミラーにカード番号補強'
        ],
        CH: [
          '支付明细 VIEW SETTING(总总部)：新增「订单号(PG)」列/Hello(默认关)；PAYSO 支付后经 Order Detail 写入掩码卡号；KSNET 通知/镜像补全卡号'
        ],
        TH: [
          'ประวัติชำระ VIEW SETTING (HQ ราก): เพิ่มคอลัมน์/Hello「เลขคำสั่ง(PG)」(ปิดเป็นค่าเริ่ม); PAYSO เติมบัตรหลังชำระผ่าน Order Detail; KSNET เก็บเลขบัตรใน notify/mirror'
        ]
      }
    },
    {
      version: '6.90',
      kind: 'minor',
      date: '2026-11-22',
      items: {
        KO: [
          'KSNET 결제창: 가맹 URL결제「구매자 국가」활성 시 국가코드 노출·필수, 안내문구에서 통화(JPY 등) 표기 제거'
        ],
        EN: [
          'KSNET checkout: show required country code when merchant URL-pay buyer-country is ON; remove currency (e.g. JPY) from hosted note'
        ],
        JP: [
          'KSNET決済画面: 加盟URL決済「購入者国」ON時に国コード表示・必須、案内文から通貨(JPY等)表記を削除'
        ],
        CH: [
          'KSNET 支付页：商户 URL 支付「购买者国家」开启时显示并必填国家代码；托管提示去掉币种(JPY等)'
        ],
        TH: [
          'หน้าชำระ KSNET: แสดงรหัสประเทศเมื่อร้านเปิดใช้ประเทศผู้ซื้อ และลบสกุลเงิน (เช่น JPY) จากข้อความแนะนำ'
        ]
      }
    },
    {
      version: '6.89',
      kind: 'minor',
      date: '2026-11-22',
      items: {
        KO: [
          'PAYSO 통합내역: 기간 무거래(4A008/404)는 빈 목록으로 처리(오류 아님). Order Detail FeeRate로 수수료 보강'
        ],
        EN: [
          'PAYSO integrated list: empty period (4A008/404) returns empty list (not an error); fee enriched from Order Detail FeeRate'
        ],
        JP: [
          'PAYSO統合履歴: 期間内無取引(4A008/404)は空一覧(エラーではない)。Order Detail FeeRateで手数料補強'
        ],
        CH: [
          'PAYSO 综合明细：无交易期间(4A008/404)返回空列表(非错误)；用 Order Detail FeeRate 补全手续费'
        ],
        TH: [
          'รายการรวม PAYSO: ช่วงไม่มีรายการ (4A008/404) แสดงว่าง (ไม่ใช่ error) และเติมค่าธรรมเนียมจาก FeeRate'
        ]
      }
    },
    {
      version: '6.88',
      kind: 'minor',
      date: '2026-11-22',
      items: {
        KO: [
          'PAYSO 승인번호(ICOPAY→PG Reference): 전 가맹 동일 형식 숫자 12자리만 표시·저장. 가맹 주문(FS…)·PG hex txn 은 승인번호에 넣지 않음'
        ],
        EN: [
          'PAYSO approval no. (ICOPAY→PG Reference): always 12-digit numeric for every merchant; never show merchant order (FS…) or PG hex txn as approval no.'
        ],
        JP: [
          'PAYSO承認番号(ICOPAY→PG Reference): 全加盟同一の数字12桁のみ表示・保存。加盟注文(FS…)・PG hex txnは承認番号に入れない'
        ],
        CH: [
          'PAYSO 批准号(ICOPAY→PG Reference)：全商户统一 12 位数字显示/存储；不把商户订单(FS…)或 PG hex txn 当作批准号'
        ],
        TH: [
          'เลขอนุมัติ PAYSO (ICOPAY→PG Reference): ทุกร้านรูปแบบเดียวกัน ตัวเลข 12 หลักเท่านั้น — ไม่ใส่เลขคำสั่งร้าน (FS…) หรือ hex ของ PG'
        ]
      }
    },
    {
      version: '6.87',
      kind: 'minor',
      date: '2026-11-22',
      items: {
        KO: [
          '결제내역 승인번호: ICOPAY→PG 조인 키(pay_no/Reference) 우선 표시·검색(전 PG 공통 1안)',
          'PAYSO 통합내역: Inquiry·Order Detail 대사로 수수료 표시, 마스킹 카드를 결제내역(card_pan_display)에 반영'
        ],
        EN: [
          'Payment list approval no.: prefer ICOPAY→PG join key (pay_no/Reference) for display and search (all-PG option 1)',
          'PAYSO integrated list: show fee via Inquiry/Order Detail reconcile; persist masked card to payment history'
        ],
        JP: [
          '決済履歴の承認番号: ICOPAY→PG結合キー(pay_no/Reference)を優先表示・検索(全PG共通案1)',
          'PAYSO統合履歴: Inquiry・Order Detail突合で手数料表示、マスクカードを決済履歴へ反映'
        ],
        CH: [
          '支付明细批准号：优先显示/搜索 ICOPAY→PG 关联键(pay_no/Reference)（全 PG 方案1）',
          'PAYSO 综合明细：Inquiry/Order Detail 对账显示手续费，并将掩码卡号写入支付明细'
        ],
        TH: [
          'เลขอนุมัติในประวัติชำระ: แสดง/ค้นด้วยคีย์เชื่อม ICOPAY→PG (pay_no/Reference) เป็นหลัก (แผน 1 ทุก PG)',
          'รายการรวม PAYSO: แสดงค่าธรรมเนียมจาก Inquiry/Order Detail และบันทึกบัตรแบบมาสก์ลงประวัติชำระ'
        ]
      },
      howTo: {
        KO: [
          {
            title: '승인번호·카드·수수료 확인',
            steps: [
              '결제내역「승인번호」= 우리가 PG에 보낸 참조(PAYSO면 Reference 12자리). 「거래번호(우리)」= PS… 「주문번호」= 가맹 주문',
              'PAYSO 통합내역을 기간 조회하면 수수료가 채워지고, 매칭된 건의 마스킹 카드가 결제내역 카드번호에 반영됩니다',
              '가맹·구매자 통보에는 PG Order No·카드 원문을 넣지 않습니다'
            ]
          }
        ],
        EN: [
          {
            title: 'Check approval no., card, fee',
            steps: [
              'Payment list “Approval no.” = ICOPAY→PG ref (PAYSO: 12-digit Reference). “Txn (ours)” = PS…. “Order no.” = merchant order',
              'Open PAYSO integrated list for a date range to fill fees and persist masked cards onto payment history',
              'Merchant/buyer notifies do not include PG Order No or full PAN'
            ]
          }
        ],
        JP: [
          {
            title: '承認番号・カード・手数料の確認',
            steps: [
              '決済履歴「承認番号」= PGへ送った参照(PAYSOはReference 12桁)。「取引番号(自社)」= PS… 「注文番号」= 加盟注文',
              'PAYSO統合履歴を期間照会すると手数料が入り、突合済み件のマスクカードが決済履歴へ反映されます',
              '加盟・購入者通知にPG Order NoやPAN原文は含めません'
            ]
          }
        ],
        CH: [
          {
            title: '核对批准号、卡号、手续费',
            steps: [
              '支付明细「批准号」= 发给 PG 的关联键（PAYSO 为 12 位 Reference）。「交易号(我方)」= PS… 「订单号」= 商户订单',
              '按日期打开 PAYSO 综合明细可填充手续费，并将掩码卡号写入支付明细',
              '商户/买家通知不含 PG Order No 或完整卡号'
            ]
          }
        ],
        TH: [
          {
            title: 'ตรวจเลขอนุมัติ บัตร ค่าธรรมเนียม',
            steps: [
              'ประวัติชำระ「เลขอนุมัติ」= คีย์ที่ส่งไป PG (PAYSO คือ Reference 12 หลัก) 「เลขรายการ(เรา)」= PS… 「เลขคำสั่ง」= ของร้าน',
              'เปิดรายการรวม PAYSO ตามช่วงวัน จะเติมค่าธรรมเนียม และบันทึกบัตรมาสก์ลงประวัติชำระ',
              'แจ้งร้าน/ผู้ซื้อไม่ใส่ PG Order No หรือเลขบัตรเต็ม'
            ]
          }
        ]
      }
    },
    {
      version: '6.86',
      kind: 'minor',
      date: '2026-11-22',
      items: {
        KO: [
          'PAYSO: 가맹 주문번호를 승인키로 쓰는 오성공(미결제·성공 표시) 차단. 오성공 건은 forceCorrect로 실패(99) 정정·실패 통보 가능'
        ],
        EN: [
          'PAYSO: block false success when merchant orderNo is used as approval key; forceCorrect can set false-paid to failed(99) and send fail notify'
        ],
        JP: [
          'PAYSO: 加盟店注文番号を承認キーにする誤成功を拒否。誤成功はforceCorrectで失敗(99)訂正・失敗通知可能'
        ],
        CH: [
          'PAYSO：禁止用商户订单号当审批键造成假成功；可用 forceCorrect 将假成功改为失败(99)并发送失败通知'
        ],
        TH: [
          'PAYSO: บล็อกสำเร็จปลอมเมื่อใช้ orderNo ร้านเป็นคีย์อนุมัติ — forceCorrect แก้เป็นล้มเหลว(99) และแจ้งล้มเหลวได้'
        ]
      }
    },
    {
      version: '6.85',
      kind: 'minor',
      date: '2026-11-22',
      items: {
        KO: [
          '가맹 통보: NOTI 구매자 Result URL(/noti/result/…)·404 등 영구 오류는 재시도하지 않음 — 통보 폭주로 관리자 페이지가 안 열리던 장애 방지',
          '가맹 통보는 전용 스레드 풀·짧은 타임아웃으로 처리해 결제 API 요청 스레드를 막지 않음'
        ],
        EN: [
          'Merchant notify: skip NOTI buyer Result URLs (/noti/result/…) and do not retry permanent 4xx — prevents notify storms that freeze the admin UI',
          'Merchant notify runs on a dedicated pool with short timeouts so payment API threads stay free'
        ],
        JP: [
          '加盟通知: NOTI購入者Result URL(/noti/result/…)と404等の恒久エラーは再試行しない — 通知嵐で管理画面が止まる障害を防止',
          '加盟通知は専用プール・短いタイムアウトで処理し、決済APIスレッドを塞がない'
        ],
        CH: [
          '商户通知：跳过 NOTI 买家 Result URL（/noti/result/…），4xx 永久错误不重试 — 防止通知风暴导致管理页打不开',
          '商户通知在专用线程池与短超时下执行，不阻塞支付 API 线程'
        ],
        TH: [
          'แจ้งร้าน: ข้าม URL Result ของผู้ซื้อ NOTI (/noti/result/…) และไม่รีทราย 4xx ถาวร — กันพายุแจ้งจนหน้าแอดมินค้าง',
          'แจ้งร้านรันบนพูลแยกพร้อม timeout สั้น ไม่บล็อกเธรด API ชำระ'
        ]
      }
    },
    {
      version: '6.84',
      kind: 'minor',
      date: '2026-11-20',
      items: {
        KO: [
          'PAYSO Wrong payment·실패 웹훅·복귀/폴링 타임아웃 시 요청중(08)→실패(99) 반영(요청중 노랑 잔류 해소)',
          '만료·실패·성공 가맹 통보: 수신통보(JPAY_NOTIFY/CALLBACK) 우선. 결제통보 URL이 없어도 수신통보만으로 통보·경고 억제',
          'QR: 금액·이메일이 잠긴 ICOPAY 결제 URL을 QR에 넣는 방식은 가능(세션 prepare→payUrl). 별도 QR UI는 후속'
        ],
        EN: [
          'PAYSO: Wrong payment / fail webhook / return·poll timeout clears pending(08)→failed(99)',
          'Merchant notify: prefer recv-notify (JPAY_NOTIFY/CALLBACK); no “missing pay-notify URL” warn when recv-notify exists',
          'QR: feasible via ICOPAY checkout URL with locked amount/email session (prepare→payUrl); dedicated QR UI later'
        ],
        JP: [
          'PAYSO: Wrong payment・失敗Webhook・復帰/ポーリングタイムアウトで依頼中(08)→失敗(99)',
          '加盟通知は受信通知(JPAY_NOTIFY/CALLBACK)優先。決済通知URLがなくても受信通知のみで通知・警告抑制',
          'QR: 金額・メール固定のICOPAY決済URLをQR化可能（prepare→payUrl）。専用QR UIは後日'
        ],
        CH: [
          'PAYSO：Wrong payment / 失败 Webhook / 返回·轮询超时将请求中(08)→失败(99)',
          '商户通知优先接收通知(JPAY_NOTIFY/CALLBACK)；仅有接收通知时不再警告缺少付款通知 URL',
          'QR：可将含金额·邮箱会话的 ICOPAY 支付 URL 做成二维码（prepare→payUrl）；专用 QR UI 后续'
        ],
        TH: [
          'PAYSO: Wrong payment / webhook ล้มเหลว / กลับ·หมดเวลาโพล → รอ(08) เป็นล้มเหลว(99)',
          'แจ้งร้าน: ใช้รับแจ้ง (JPAY_NOTIFY/CALLBACK) ก่อน ไม่เตือนขาด URL แจ้งชำระถ้ามีรับแจ้ง',
          'QR: ทำได้ด้วย URL ชำระ ICOPAY ที่ล็อกยอด·อีเมล (prepare→payUrl) UI QR แยกตามมา'
        ]
      }
    },
    {
      version: '6.83',
      kind: 'minor',
      date: '2026-11-20',
      items: {
        KO: [
          '전 PG: 가맹 주문번호는 가맹↔ICOPAY만 사용. 결제대행사에는 ICOPAY 불투명 주문번호(동일 자리수 패턴)만 전달',
          '웹훅·취소·환불은 PG ref(pay_no)로 역추적 후 가맹에는 기존 orderNo로 통보'
        ],
        EN: [
          'All PGs: merchant orderNo stays merchant↔ICOPAY only; acquirers receive ICOPAY opaque order refs (fixed-length pattern)',
          'Webhooks/cancel/refund resolve via PG ref (pay_no), then notify merchants with their original orderNo'
        ],
        JP: [
          '全PG: 加盟店注文番号は加盟↔ICOPAYのみ。決済代行にはICOPAY不透明注文番号（同一桁パターン）のみ送信',
          'Webhook・取消・返金はPG ref(pay_no)で逆引きし、加盟店へは従来のorderNoで通知'
        ],
        CH: [
          '全 PG：商户订单号仅用于商户↔ICOPAY；收单机构只收到 ICOPAY 不透明订单号（固定位数）',
          'Webhook/取消/退款经 PG ref(pay_no) 反查后，仍以商户原 orderNo 通知'
        ],
        TH: [
          'ทุก PG: เลขคำสั่งร้านใช้แค่ร้าน↔ICOPAY ส่งให้ตัวแทนรับชำระเฉพาะเลขออเปค ICOPAY (ความยาวคงที่)',
          'Webhook/ยกเลิก/คืนเงินแมปด้วย PG ref (pay_no) แล้วแจ้งร้านด้วย orderNo เดิม'
        ]
      }
    },
    {
      version: '6.82',
      kind: 'minor',
      date: '2026-11-20',
      items: {
        KO: [
          'PAYSO: customerName 하이픈·기호로 HPP「Invalid data」나던 오류 수정(영문·공백만 전달)',
          'PAYSO↔ICOPAY: 가맹 주문번호·상품명을 PG에 보내지 않음 — 12자리 해시 referenceNo·중립 description만 공유, 통보는 ICOPAY 주문으로 역추적'
        ],
        EN: [
          'PAYSO: fixed HPP “Invalid data, check customerName” when names had hyphens/symbols (Latin letters+spaces only)',
          'PAYSO↔ICOPAY: merchant orderNo/product not sent to PG — 12-digit hashed referenceNo + neutral description; callbacks mapped via ICOPAY order'
        ],
        JP: [
          'PAYSO: 氏名のハイフン等でHPP「Invalid data, customerName」になる不具合を修正（英字・空白のみ）',
          'PAYSO↔ICOPAY: 加盟店注文番号・商品名をPGへ送らない — 12桁ハッシュreferenceNoと中立descriptionのみ。通知はICOPAY注文で逆引き'
        ],
        CH: [
          'PAYSO：修复姓名含连字符等导致 HPP「Invalid data, customerName」— 仅传英文字母与空格',
          'PAYSO↔ICOPAY：不向 PG 发送商户订单号/商品名 — 仅 12 位哈希 referenceNo 与中立 description，回调用 ICOPAY 订单反查'
        ],
        TH: [
          'PAYSO: แก้ HPP “Invalid data, customerName” เมื่อชื่อมีขีด/สัญลักษณ์ (ส่งเฉพาะอักษรอังกฤษ+ช่องว่าง)',
          'PAYSO↔ICOPAY: ไม่ส่งเลขคำสั่ง/ชื่อสินค้าของร้านไป PG — ใช้ referenceNo แฮช 12 หลักกับ description กลาง และแมป callback ด้วยออเดอร์ ICOPAY'
        ]
      }
    },
    {
      version: '6.81',
      kind: 'minor',
      date: '2026-11-20',
      items: {
        KO: [
          'PAYSO·OMSPAY 가맹 API(DP) 결제: 환율 견적 완료 전 자동시작으로 「환율 견적 없음」에 막히던 오류 수정 — 견적 대기 후 HPP 이동'
        ],
        EN: [
          'PAYSO/OMSPAY merchant API (DP): fixed auto-start blocking with missing FX quote — wait for quote before HPP redirect'
        ],
        JP: [
          'PAYSO・OMSPAY加盟API(DP): 為替見積完了前の自動開始で「見積なし」停止していた不具合を修正 — 見積待ち後にHPPへ'
        ],
        CH: [
          'PAYSO·OMSPAY 商户 API(DP)：修复汇率报价完成前自动跳转导致「无报价」卡住 — 等待报价后再进入 HPP'
        ],
        TH: [
          'PAYSO·OMSPAY API ร้าน (DP): แก้ auto-start ก่อนได้ FX quote แล้วค้างข้อความไม่มีใบเสนอ — รอ quote แล้วค่อยไป HPP'
        ]
      }
    },
    {
      version: '6.80',
      kind: 'minor',
      date: '2026-11-20',
      items: {
        KO: [
          'KSNET URL 확인창 안내: 「다음결제 창에서 카드정보를 입력 후 완료 합니다.」로 문구 변경·결제하기 버튼 위에 표시(통화 동적)'
        ],
        EN: [
          'KSNET URL confirm note: reworded to enter card details in the next window; shown above Pay (currency dynamic)'
        ],
        JP: [
          'KSNET URL確認画面案内: 「次の決済画面でカード情報を入力して完了」に変更・支払うボタンの上に表示(通貨は動的)'
        ],
        CH: [
          'KSNET URL确认页提示：改为「在下一个支付窗口填写卡信息后完成」，显示在支付按钮上方（币种动态）'
        ],
        TH: [
          'ข้อความยืนยัน KSNET URL: เปลี่ยนเป็นกรอกบัตรในหน้าต่างถัดไป และแสดงเหนือปุ่มชำระ (สกุลเงินไดนามิก)'
        ]
      }
    },
    {
      version: '6.79',
      kind: 'minor',
      date: '2026-11-20',
      items: {
        KO: [
          '결제창 성명 노출: URL결제·API결제 분리 설정. KSNET 등 RE/URL에서도 성명·이메일·전화 비활성 시 미표시. 전화 국가번호(+82 등) 드롭다운 노출 설정 본사·가맹·전 입력방식 적용'
        ],
        EN: [
          'Checkout name visibility: separate URL vs API settings. RE/URL (e.g. KSNET) hides name/email/phone when off. Phone dial-code (+82) toggle applies HQ/merchant across all input modes'
        ],
        JP: [
          '決済画面の氏名表示: URL決済とAPI決済を分離。KSNET等のRE/URLでも氏名・メール・電話を非表示可能。電話国番号(+82等)ドロップダウン設定を本社・加盟・全入力方式に適用'
        ],
        CH: [
          '支付页姓名显示：URL与API分开设置。KSNET等RE/URL在关闭时隐藏姓名/邮箱/电话。电话国家区号(+82)开关适用于总部/商户及全部输入方式'
        ],
        TH: [
          'การแสดงชื่อหน้าชำระ: แยก URL กับ API. RE/URL เช่น KSNET ซ่อนชื่อ/อีเมล/โทรเมื่อปิด. สวิตช์รหัสประเทศโทร (+82) ใช้ได้ทั้ง HQ/ร้านและทุกโหมดป้อน'
        ]
      }
    },
    {
      version: '6.78',
      kind: 'minor',
      date: '2026-11-20',
      items: {
        KO: [
          '가맹 「수신통보 URL」: PAYSO·KSNET 고정 Webhook/Result 입구 표시 보강 — 운영 결제대행사 변경 시 해당 PG 입구가 보이도록'
        ],
        EN: [
          'Merchant receive-notify card: added PAYSO/KSNET fixed Webhook/Result URLs so the row matches the operational PG after a PG change'
        ],
        JP: [
          '加盟「受信通知URL」: PAYSO・KSNET固定Webhook/Result入口表示を補強 — 運用決済代行変更時に該当PG入口が表示されるよう'
        ],
        CH: [
          '商户「接收通知 URL」：补强 PAYSO·KSNET 固定 Webhook/Result，更换运营支付机构后显示对应入口'
        ],
        TH: [
          'การ์ด URL รับแจ้งร้าน: เสริม Webhook/Result คงที่ของ PAYSO·KSNET ให้ตรง PG ปฏิบัติการหลังเปลี่ยนเกตเวย์'
        ]
      }
    },
    {
      version: '6.77',
      kind: 'minor',
      date: '2026-11-20',
      items: {
        KO: [
          '노티생성·이력 수정: PG 선택 시 「NOTI 전산 대상 ID」를 해당 PG 연동 대상만 표시 (PAYSO 등 전용 PG 필터 누락 수정)'
        ],
        EN: [
          'NOTI create/edit history: internal target ID list filtered by selected PG (fixed missing PAYSO and other dedicated PG filters)'
        ],
        JP: [
          'ノティ作成・履歴修正: PG選択時「NOTI全算対象ID」を該当PG連動分のみ表示（PAYSO等専用フィルタ欠落を修正）'
        ],
        CH: [
          '通知创建/履历修改：按所选 PG 仅显示对应「NOTI 账务目标 ID」（修复 PAYSO 等专用过滤缺失）'
        ],
        TH: [
          'สร้าง/แก้ประวัติ NOTI: แสดงเฉพาะ internal target ที่ผูกกับ PG ที่เลือก (แก้ตัวกรอง PAYSO และ PG เฉพาะที่ขาด)'
        ]
      }
    },
    {
      version: '6.76',
      kind: 'minor',
      date: '2026-11-20',
      items: {
        KO: [
          '노티 생성 이력 수정: OMSPAY→PAYSO 등 PG 변경·저장 시 NOTI 동기화 실패 수정 (PAYSO provision·고정입구 PUT/DELETE 보강)'
        ],
        EN: [
          'NOTI provision history edit: fixed sync failure when changing PG (e.g. OMSPAY→PAYSO) — PAYSO provision and fixed-ingress PUT/DELETE'
        ],
        JP: [
          'ノティ作成履歴の修正: OMSPAY→PAYSO等のPG変更保存時のNOTI同期失敗を修正（PAYSO provision・固定入口PUT/DELETE補強）'
        ],
        CH: [
          '通知创建履历修改：修复 OMSPAY→PAYSO 等更换 PG 保存时 NOTI 同步失败（补强 PAYSO provision 与固定入口 PUT/DELETE）'
        ],
        TH: [
          'แก้ซิงก์ NOTI ล้มเหลวตอนแก้ประวัติสร้างโนติเปลี่ยน PG (เช่น OMSPAY→PAYSO) — เสริม provision PAYSO และ PUT/DELETE ทางเข้าคงที่'
        ]
      }
    },
    {
      version: '6.75',
      kind: 'minor',
      date: '2026-11-20',
      items: {
        KO: [
          '결제내역 「요청」(노랑) 장기 미완료: 기본 30분 후 자동 실패(99) 처리·처리사유 명시·가맹 통보 — KSNET·PAYSO·OMSPAY 등 전 PG 공통'
        ],
        EN: [
          'Payment history long-pending Request (yellow): after ~30 minutes auto-fail (99) with reason and merchant notify — all PGs (KSNET, PAYSO, OMSPAY, etc.)'
        ],
        JP: [
          '決済履歴の長期「リクエスト」(黄): 約30分後に自動失敗(99)・処理事由明示・加盟店通知 — KSNET・PAYSO・OMSPAYなど全PG共通'
        ],
        CH: [
          '支付明细长期「请求」(黄)：约30分钟后自动失败(99)并写明原因、通知商户 — KSNET·PAYSO·OMSPAY 等全 PG 通用'
        ],
        TH: [
          'ประวัติชำระที่ค้างสถานะขอ (เหลือง) นาน: หลัง ~30 นาที เปลี่ยนเป็นล้มเหลว(99) พร้อมเหตุผลและแจ้งร้าน — ใช้ร่วมทุก PG (KSNET, PAYSO, OMSPAY ฯลฯ)'
        ]
      }
    },
    {
      version: '6.74',
      kind: 'minor',
      date: '2026-11-20',
      items: {
        KO: [
          'PAYSO Return URL: 가맹코드(m)·주문번호 평문 제거 → 암호화 rt 토큰만 전달(OMSPAY와 동일). PG가 ICOPAY 가맹을 식별하지 못하도록 보강'
        ],
        EN: [
          'PAYSO return URL: stop sending plaintext merchant code (m) and orderNo — opaque rt token only (same as OMSPAY), so the PG cannot identify ICOPAY merchants'
        ],
        JP: [
          'PAYSO Return URL: 加盟店コード(m)・注文番号の平文を廃止し暗号化rtトークンのみ(OMSPAYと同じ)。PGがICOPAY加盟店を識別できないよう強化'
        ],
        CH: [
          'PAYSO 返回 URL：不再明文传递商户代码(m)与订单号，仅用加密 rt 令牌（与 OMSPAY 相同），防止 PG 识别 ICOPAY 商户'
        ],
        TH: [
          'PAYSO Return URL: เลิกส่งรหัสร้าน(m)/เลขคำสั่งซื้อแบบข้อความชัด — ใช้โทเคน rt เข้ารหัสเท่านั้น (เหมือน OMSPAY) เพื่อไม่ให้ PG ระบุร้าน ICOPAY ได้'
        ]
      }
    },
    {
      version: '6.73',
      kind: 'minor',
      date: '2026-11-20',
      items: {
        KO: [
          'KSNET URL결제(DP): 표시통화 환율 견적·예상 청구 UI 및 sale 시 fxQuoteToken 전송 보강 — 「환율 견적이 유효하지 않거나 만료」오류 수정',
          '표시통화=실결제 통화(예: USD→USD)일 때 견적 토큰 없이도 1:1 청구 허용'
        ],
        EN: [
          'KSNET URL pay (DP): added display-FX quote UI and fxQuoteToken on sale — fixed invalid/expired FX quote error',
          'When display currency equals settlement (e.g. USD→USD), allow 1:1 charge without a quote token'
        ],
        JP: [
          'KSNET URL決済(DP): 表示通貨の為替見積・請求見込みUIとsale時のfxQuoteToken送信を補強 — 無効/期限切れ為替見積エラーを修正',
          '表示通貨=実決済通貨(例:USD→USD)の場合は見積トークンなしでも1:1請求を許可'
        ],
        CH: [
          'KSNET URL支付(DP)：补充显示货币汇率报价与预计扣款UI，sale时发送fxQuoteToken — 修复汇率报价无效/过期错误',
          '显示货币=实结算货币（如USD→USD）时允许无报价令牌按1:1计费'
        ],
        TH: [
          'KSNET URLชำระ(DP): เสริม UI อัตราแลกเปลี่ยน/ยอดโดยประมาณ และส่ง fxQuoteToken ตอน sale — แก้ข้อผิดพลาดใบเสนอราคาหมดอายุ',
          'เมื่อสกุลแสดง=สกุลชำระจริง (เช่น USD→USD) อนุญาตคิด 1:1 โดยไม่ต้องมีโทเคนใบเสนอราคา'
        ]
      }
    },
    {
      version: '6.72',
      kind: 'minor',
      date: '2026-11-20',
      items: {
        KO: [
          'PAYSO·OMSPAY 등 URL 확인창: 성명(리다이렉트용) 비활성인데 숨겨진 이름란 required가 남아 「결제하기」가 무반응이던 오류 수정'
        ],
        EN: [
          'Fixed Pay/OMSPAY URL confirm: with Name (redirect) Off, hidden name fields kept required so Pay did nothing'
        ],
        JP: [
          'PAYSO・OMSPAY等のURL確認画面: 氏名(リダイレクト用)オフなのに隠し氏名欄のrequiredが残り「支払う」無反応だった不具合を修正'
        ],
        CH: [
          '修复 PAYSO·OMSPAY 等 URL 确认页：关闭「姓名（跳转用）」后隐藏姓名栏仍带 required，导致点「付款」无反应'
        ],
        TH: [
          'แก้หน้ายืนยัน URL ของ PAYSO·OMSPAY: ปิดชื่อ (redirect) แล้วช่องชื่อที่ซ่อนยัง required ทำให้กดชำระแล้วไม่มีปฏิกิริยา'
        ]
      }
    },
    {
      version: '6.71',
      kind: 'minor',
      date: '2026-11-20',
      items: {
        KO: [
          '가맹 크립토 「미사용」저장이 재진입 후 「사용」으로 되돌아가던 오류 수정: 하단 저장 시 서버에 미사용이 유지되고 수취지갑 입력을 다시 요구하지 않음'
        ],
        EN: [
          'Fixed merchant crypto Unused reverting to Used after reopen: bottom save now persists Unused on the server and no longer re-asks for wallets'
        ],
        JP: [
          '加盟店クリプト「未使用」保存後に再入場で「使用」に戻る不具合を修正: 下部保存で未使用がサーバーに維持され、受取ウォレット再入力を求めない'
        ],
        CH: [
          '修复商户加密「未使用」保存后再次进入又变回「使用」的问题：底部保存会在服务器保持未使用，且不再要求重新填写收款钱包'
        ],
        TH: [
          'แก้บั๊กคริปโตร้านที่บันทึกเป็นไม่ใช้แล้วเปิดใหม่กลับเป็นใช้: บันทึกด้านล่างคงสถานะไม่ใช้บนเซิร์ฟเวอร์และไม่ขอที่อยู่กระเป๋าซ้ำ'
        ]
      }
    },
    {
      version: '6.70',
      kind: 'minor',
      date: '2026-11-20',
      items: {
        KO: [
          '통합내역·통합체크에 PAYSO Inquiry 연동: 기간 목록·icopay 매칭·일자별 건수·상태·금액 대조(PAYSO JPDP 포함)'
        ],
        EN: [
          'PAYSO Inquiry on Integrated history & Integrated check: period list, icopay match, daily count/status/amount compare (incl. PAYSO JPDP)'
        ],
        JP: [
          '統合履歴・統合チェックにPAYSO Inquiry連携: 期間一覧・icopay照合・日別件数・状態・金額対照(PAYSO JPDP含む)'
        ],
        CH: [
          '整合明细与整合核对接入 PAYSO Inquiry：期间列表、icopay 匹配、按日笔数/状态/金额对照（含 PAYSO JPDP）'
        ],
        TH: [
          'เชื่อม Inquiry ของ PAYSO ในประวัติรวมและตรวจรวม: รายการช่วงเวลา จับคู่ icopay เทียบจำนวน/สถานะ/ยอดรายวัน (รวม PAYSO JPDP)'
        ]
      }
    },
    {
      version: '6.60',
      kind: 'minor',
      date: '2026-11-20',
      items: {
        KO: [
          '결제대행사 「PAYSO JPDP」 추가: URL결제 표시통화 DP(표시 JPY · 실결제 THB)·기존 Payso 리다이렉트 연동 공유. 본사에서 API Key/Secret·가맹 바인딩 후 사용'
        ],
        EN: [
          'Added payment agency PAYSO JPDP: URL-pay display FX (display JPY, settle THB) sharing existing Payso redirect. Enter API Key/Secret and bind merchants in HQ'
        ],
        JP: [
          '決済代行「PAYSO JPDP」追加: URL決済の表示通貨DP(表示JPY・実決済THB)、既存Paysoリダイレクト共用。本社でAPI Key/Secretと加盟店バインド後に利用'
        ],
        CH: [
          '新增支付机构「PAYSO JPDP」：URL 支付显示货币 DP（显示 JPY、实付 THB），共用既有 Payso 跳转。请在总部填写 API Key/Secret 并绑定商户后使用'
        ],
        TH: [
          'เพิ่มตัวกลางชำระเงิน PAYSO JPDP: URL จ่ายแบบ DP (แสดง JPY ชำระจริง THB) ใช้รีไดเร็กต์ Payso เดิม กรอก API Key/Secret และผูกร้านที่ HQ'
        ]
      }
    },
    {
      version: '6.50',
      kind: 'minor',
      date: '2026-11-19',
      items: {
        KO: [
          '해외 USD 결제창 연동: 통합 prepare·중립 /checkout·팝업(PC)/모바일 결제창 → 서버 승인(auth≠paid), 승인 성공 시에만 결제 완료. 환불은 결제내역 후속조치'
        ],
        EN: [
          'Overseas USD payment window: unified prepare, neutral /checkout, popup (PC) / mobile window → server approval (auth ≠ paid); paid only after approval. Refund via payment-list follow-up'
        ],
        JP: [
          '海外USD決済画面連携: 統合prepare・中立/checkout・ポップアップ(PC)/モバイル決済画面→サーバー承認(認証≠決済完了)、承認成功時のみ完了。返金は決済履歴の後続処理'
        ],
        CH: [
          '海外美元支付窗口对接：统一 prepare、中立 /checkout、PC 弹窗/移动端支付窗口 → 服务器授权（认证≠已支付），仅授权成功才完成。退款通过支付记录后续操作'
        ],
        TH: [
          'เชื่อมหน้าต่างชำระเงิน USD ต่างประเทศ: prepare รวม, /checkout เป็นกลาง, ป๊อปอัป (PC)/หน้าต่างมือถือ → อนุมัติที่เซิร์ฟเวอร์ (auth ≠ paid) สำเร็จเมื่ออนุมัติเท่านั้น คืนเงินผ่านการดำเนินการต่อในรายการชำระเงิน'
        ]
      }
    },
    {
      version: '6.40',
      kind: 'minor',
      date: '2026-11-13',
      items: {
        KO: [
          'TronGrid V1(TRC20) 입금감시 강화: Base58↔hex 주소 매칭, 이벤트·계정 TRC20 폴백, 본사 「Alchemy/TronGrid 연결 테스트」·문서 링크'
        ],
        EN: [
          'TronGrid V1 (TRC20) watch hardened: Base58↔hex address match, events+account TRC20 fallback, HQ Alchemy/TronGrid connection test + docs links'
        ],
        JP: [
          'TronGrid V1(TRC20)監視強化: Base58↔hex照合、イベント・口座TRC20フォールバック、本社接続テスト・ドキュメントリンク'
        ],
        CH: [
          'TronGrid V1（TRC20）监视加强：Base58↔hex 地址匹配、事件+账户 TRC20 回退、总部 Alchemy/TronGrid 连接测试与文档链接'
        ],
        TH: [
          'เสริม TronGrid V1 (TRC20): จับคู่ที่อยู่ Base58↔hex, fallback เหตุการณ์+บัญชี, ทดสอบเชื่อมต่อ Alchemy/TronGrid ที่ HQ + ลิงก์เอกสาร'
        ]
      }
    },
    {
      version: '6.39',
      kind: 'minor',
      date: '2026-11-13',
      items: {
        KO: [
          '본사정책 → 크립토설정: 「온체인 입금 감시 API」카드 — Alchemy·TronGrid 키·감시 ON/OFF를 UI에서 저장(OTP). DB 우선, 없으면 서버 env'
        ],
        EN: [
          'HQ Crypto settings: On-chain deposit watch API card — Alchemy/TronGrid keys & watch ON/OFF (OTP). DB first, else server env'
        ],
        JP: [
          '本社クリプト設定:「オンチェーン入金監視API」カード — Alchemy・TronGridキー・監視ON/OFF(OTP)。DB優先、なければenv'
        ],
        CH: [
          '总部加密货币设置：「链上入金监视 API」卡片 — Alchemy·TronGrid 密钥与监视开关（OTP）。优先 DB，否则服务器环境变量'
        ],
        TH: [
          'ตั้งค่าคริปโต HQ: การ์ด API เฝ้าฝากบนเชน — คีย์ Alchemy/TronGrid และเปิด/ปิด (OTP) ใช้ DB ก่อน แล้วค่อย env'
        ]
      }
    },
    {
      version: '6.38',
      kind: 'minor',
      date: '2026-11-13',
      items: {
        KO: [
          '크립토 온체인 입금확정 운영 완성: 관리자 확정 시 체인 검증(강제=OTP), 구매자 미매칭→입금대기·워처 연동',
          '크립토 AUTO 출금: 스텁 SENT 제거 — 지갑 API(HTTP) 연동 시에만 실 Tx로 SENT, 미연동 시 READY 유지·반자동 Tx+OTP'
        ],
        EN: [
          'Crypto on-chain deposit ops: admin confirm verifies chain (force=OTP); buyer mismatch → AWAITING + watcher',
          'Crypto AUTO payout: no stub SENT — real Tx only via wallet HTTP API; otherwise READY + manual Tx+OTP'
        ],
        JP: [
          'クリプトオンチェーン入金確定: 管理者確定はチェーン検証(強制=OTP)、未マッチは入金待ち+ウォッチャー',
          'クリプトAUTO出金: スタブSENT廃止 — ウォレットHTTP API時のみ実Tx、未接続はREADY・半自動Tx+OTP'
        ],
        CH: [
          '加密货币链上入金确认：管理员确认校验链上（强制=OTP），未匹配→等待入金+监视',
          '加密货币 AUTO 出金：取消伪 SENT — 仅钱包 HTTP API 实 Tx；未接入保持 READY + 半自动 Tx+OTP'
        ],
        TH: [
          'ยืนยันฝากคริปโตบนเชน: แอดมินตรวจเชน (บังคับ=OTP) ไม่ตรง→รอฝาก+วอตเชอร์',
          'จ่าย AUTO คริปโต: เลิก SENT ปลอม — ส่งจริงเมื่อมี wallet HTTP API; ไม่ต่อคง READY + Tx กึ่งอัตโนมัติ+OTP'
        ]
      }
    },
    {
      version: '6.37',
      kind: 'minor',
      date: '2026-11-09',
      items: {
        KO: [
          'QR 결제(/checkout-qr)·통합결제(/checkout-all) 고정 URL PNG QR 생성·열기·저장 — 웹용 QR과 동일 UX (테이블·POP용)'
        ],
        EN: [
          'QR checkout (/checkout-qr) and unified (/checkout-all) fixed-URL PNG QR generate/open/save — same UX as web pay QR (tables/POP)'
        ],
        JP: [
          'QR決済(/checkout-qr)・統合(/checkout-all)固定URL PNG QRの生成・開く・保存 — ウェブ用QRと同じUX（テーブル・POP）'
        ],
        CH: [
          'QR 支付(/checkout-qr)与整合支付(/checkout-all)固定 URL PNG QR 生成/打开/保存 — 与网页支付 QR 相同 UX（桌台·POP）'
        ],
        TH: [
          'สร้าง/เปิด/บันทึก PNG QR URL คงที่ สำหรับชำระ QR (/checkout-qr) และรวม (/checkout-all) — UX เดียวกับ QR ชำระเว็บ (โต๊ะ/POP)'
        ]
      }
    },
    {
      version: '6.36',
      kind: 'minor',
      date: '2026-11-06',
      items: {
        KO: [
          'QBANG 실운영 posId 반영(api.qr-road.com): 00000000-2026-1103-0004-300781505930 — 실 PayPay 앱 테스트용 LIVE'
        ],
        EN: [
          'QBANG live posId on api.qr-road.com: 00000000-2026-1103-0004-300781505930 — for real PayPay app tests'
        ],
        JP: [
          'QBANG本番posId反映(api.qr-road.com): 00000000-2026-1103-0004-300781505930 — 実PayPayアプリ試験用'
        ],
        CH: [
          'QBANG 正式 posId 已接 api.qr-road.com：00000000-2026-1103-0004-300781505930 — 供真实 PayPay 应用测试'
        ],
        TH: [
          'ตั้ง posId QBANG ไลฟ์ (api.qr-road.com): 00000000-2026-1103-0004-300781505930 — ทดสอบแอป PayPay จริง'
        ]
      }
    },
    {
      version: '6.35',
      kind: 'minor',
      date: '2026-11-06',
      items: {
        KO: [
          'QBANG·PayPay(Alipay+) 큐뱅 회신 보강: KRW 원단위 절사, F/E에 AT 생략, PL remainingTime(최대120초) UI 동기, OKAY·TTL·규칙 문서 정합'
        ],
        EN: [
          'QBANG·PayPay(Alipay+) align with vendor reply: KRW integer truncate, skip AT on F/E, sync PL remainingTime (max 120s), OKAY/TTL rules'
        ],
        JP: [
          'QBANG・PayPay(Alipay+)ベンダー回答反映: KRW整数切捨て、F/EでAT省略、PL remainingTime(最大120秒)同期、OKAY・TTL整合'
        ],
        CH: [
          'QBANG·PayPay(Alipay+)按厂商回函加强：KRW 去小数、F/E 不调 AT、同步 PL remainingTime（最长120秒）、OKAY/TTL 规则'
        ],
        TH: [
          'ปรับ QBANG·PayPay(Alipay+) ตามอีเมลคิวแบง: ตัดทศนิยม KRW ไม่เรียก AT เมื่อ F/E ซิงก์ remainingTime (สูงสุด 120วินาที)'
        ]
      }
    },
    {
      version: '6.34',
      kind: 'minor',
      date: '2026-11-06',
      items: {
        KO: [
          'URL QR 주문번호 접두 QR 대문자(신규만). QBANG PayPay QR 렌더 보강(공백 제거·ECC·크기)·스캔 안내'
        ],
        EN: [
          'URL QR order prefix QR uppercase (new only). Harden QBANG PayPay QR render (strip spaces, ECC, size) and scan hint'
        ],
        JP: [
          'URL QR注文番号接頭辞をQR大文字(新規のみ)。QBANG PayPay QR描画強化(空白除去・ECC・サイズ)と案内'
        ],
        CH: [
          'URL QR 订单号前缀改为大写 QR（仅新单）。强化 QBANG PayPay QR 渲染（去空白·纠错·尺寸）与扫码提示'
        ],
        TH: [
          'คำสั่ง URL QR ขึ้นต้น QR ตัวพิมพ์ใหญ่ (เฉพาะใหม่) ปรับเรนเดอร์ QR PayPay/QBANG และข้อความสแกน'
        ]
      }
    },
    {
      version: '6.33',
      kind: 'minor',
      date: '2026-11-06',
      items: {
        KO: [
          '결제내역: QBANG QR 실결제 KRW를 가맹 기준화폐(THB)로 덮어쓰던 표시 수정, 결제대행=거래 van. 기존 테스트 display_cur 오표기(THB=금액동일) 정정'
        ],
        EN: [
          'Pay list: keep QBANG QR settle KRW (do not overwrite with merchant base THB); PG column=txn van. Fix legacy test rows with mislabeled display THB'
        ],
        JP: [
          '決済履歴: QBANG QR実決済KRWを加盟基準通貨(THB)で上書きしない。決済代行=取引van。旧テストのdisplay THB誤表示を修正'
        ],
        CH: [
          '支付列表：QBANG QR 实付 KRW 不再被商户基准货币(THB)覆盖；收单列=交易 van。修正测试单 display THB 误标'
        ],
        TH: [
          'รายการชำระ: คง KRW ของ QBANG QR ไม่ทับด้วยสกุลฐานร้าน (THB) คอลัมน์ PG=van แก้ display THB ผิดในรายการทดสอบ'
        ]
      }
    },
    {
      version: '6.32',
      kind: 'minor',
      date: '2026-11-06',
      items: {
        KO: [
          'QR 결제 통화: /checkout-qr(QBANG)가 카드 PG가 아닌 QBANG URL결제 표시·실결제·FX를 사용. 결제내역 통화=실결제(KRW), 입력통화 분리. QR 수수료 통화는 수수료 장부용(결제 통화 아님)'
        ],
        EN: [
          'QR pay currency: /checkout-qr (QBANG) uses QBANG URL-pay display/settle/FX (not card PG). List currency=settle (KRW); input currency separate. QR fee currency is fee-ledger only'
        ],
        JP: [
          'QR決済通貨:/checkout-qr(QBANG)はカードPGではなくQBANGのURL決済表示・実決済・FXを使用。一覧通貨=実決済(KRW)、入力通貨は分離。QR手数料通貨は手数料台帳用'
        ],
        CH: [
          'QR 支付币种：/checkout-qr(QBANG) 使用 QBANG 的 URL 支付显示/实付/FX（非卡 PG）。列表币种=实付(KRW)，输入币种分离。QR 手续费币种仅用于手续费台账'
        ],
        TH: [
          'สกุล QR: /checkout-qr (QBANG) ใช้แสดง/ชำระจริง/FX ของ URL QBANG ไม่ใช่ PG บัตร รายการ=KRW แยกสกุลป้อน ค่าธรรมเนียม QR เป็นบัญชีค่าธรรมเนียมเท่านั้น'
        ]
      }
    },
    {
      version: '6.31',
      kind: 'minor',
      date: '2026-11-06',
      items: {
        KO: [
          'URL결제 DP FX 소스 추가: 자동(BOT) / 자동(ECOS·한국은행 731Y001) / 수동 — PG별 선택. 본사에 ECOS 인증키 등록'
        ],
        EN: [
          'URL-pay DP FX sources: Auto(BOT) / Auto(ECOS·BOK 731Y001) / Manual — per PG. Register ECOS API key at HQ'
        ],
        JP: [
          'URL決済DPのFXソース追加:自動(BOT)/自動(ECOS・韓国銀行731Y001)/手動 — PG別選択。本社にECOSキー登録'
        ],
        CH: [
          'URL 支付 DP 汇率源：自动(BOT)/自动(ECOS·韩国银行731Y001)/手动 — 按 PG 选择。总部登记 ECOS 密钥'
        ],
        TH: [
          'แหล่ง FX ของ URL DP: อัตโนมัติ(BOT)/อัตโนมัติ(ECOS·BOK 731Y001)/มือ — เลือกราย PG ลงทะเบียนคีย์ ECOS ที่ HQ'
        ]
      }
    },
    {
      version: '6.30',
      kind: 'minor',
      date: '2026-11-06',
      items: {
        KO: [
          'QBANG DP 예상 청구(—) 수정: JPY→KRW 견적 시 BOT KRW 누락이면 MANUAL·THB다리+KRW 폴백으로 견적 표시'
        ],
        EN: [
          'QBANG DP estimated charge (—) fix: JPY→KRW quote falls back to MANUAL or THB bridge + KRW rate when BOT KRW missing'
        ],
        JP: [
          'QBANG DP請求見込み(—)修正: JPY→KRW見積でBOTのKRW欠落時はMANUALまたはTHB経由+KRWフォールバック'
        ],
        CH: [
          'QBANG DP 预计扣款(—)修复：JPY→KRW 报价在 BOT 缺 KRW 时回退 MANUAL 或经 THB+KRW 回退'
        ],
        TH: [
          'แก้ QBANG DP ยอดประมาณ (—): JPY→KRW เมื่อ BOT ไม่มี KRW ใช้ MANUAL หรือสะพาน THB+KRW'
        ]
      }
    },
    {
      version: '6.29',
      kind: 'minor',
      date: '2026-11-06',
      items: {
        KO: [
          'QBANG QR: 원미만 절사 고정 제거 → 본사 URL결제 「통화별 커스텀」청구 반올림(권장 KRW 활성·절상)과 동일 적용'
        ],
        EN: [
          'QBANG QR: removed hardcoded KRW floor; uses HQ URL-pay per-currency charge rounding (recommend KRW active + ceiling)'
        ],
        JP: [
          'QBANG QR:KRW切捨て固定を削除 → 本社URL決済の通貨別カスタム請求丸め(推奨KRW活性・切上げ)を適用'
        ],
        CH: [
          'QBANG QR：去掉硬编码 KRW 舍去 → 与总部 URL 支付「按币种自定义」扣款进位一致（建议 KRW 启用·进位）'
        ],
        TH: [
          'QBANG QR: เลิกปัดลง KRW ตายตัว → ใช้การปัดเงินเรียกเก็บตามสกุลใน HQ (แนะนำ KRW เปิด + ปัดขึ้น)'
        ]
      }
    },
    {
      version: '6.28',
      kind: 'minor',
      date: '2026-11-06',
      items: {
        KO: [
          'QBANG QR DP: 표시통화(JPY 등)·예상 청구(KRW) UI·견적 토큰 연동. 본사 URL결제설정 DISPLAY+실결제 KRW 시 카드와 동일 경로'
        ],
        EN: [
          'QBANG QR DP: display currency (e.g. JPY) + estimated KRW charge + FX quote token (same path as card when HQ DISPLAY + settle KRW)'
        ],
        JP: [
          'QBANG QR DP:表示通貨(JPY等)・請求見込み(KRW)UI・見積トークン連携。本社DISPLAY+実決済KRWでカードと同経路'
        ],
        CH: [
          'QBANG QR DP：显示货币（如 JPY）+ 预计 KRW 扣款 + 汇率报价令牌（总部 DISPLAY+实付 KRW 时与卡相同）'
        ],
        TH: [
          'QBANG QR DP: สกุลแสดง (เช่น JPY) + ประมาณการ KRW + โทเคน FX (เหมือนบัตรเมื่อ HQ DISPLAY + settle KRW)'
        ]
      }
    },
    {
      version: '6.27',
      kind: 'minor',
      date: '2026-11-06',
      items: {
        KO: [
          'QBANG QR: 실결제 KRW 환전 실패 보완 — BOT 장애 시 본사 MANUAL·THB 다리·agency 폴백(LIVE 포함)으로 QR 생성 가능'
        ],
        EN: [
          'QBANG QR: KRW FX fail recovery — on BOT outage use HQ MANUAL, THB bridge, agency fallback (incl. LIVE)'
        ],
        JP: [
          'QBANG QR:実決済KRW換算失敗を補完 — BOT障害時は本社MANUAL・THB経由・agencyフォールバック(LIVE含む)'
        ],
        CH: [
          'QBANG QR：实付 KRW 兑换失败补强 — BOT 不可用时用总部 MANUAL、经 THB、agency 回退（含 LIVE）'
        ],
        TH: [
          'QBANG QR: แก้แปลงเป็น KRW ล้มเหลว — BOT ล่มใช้ MANUAL ของ HQ / สะพาน THB / agency (รวม LIVE)'
        ]
      }
    },
    {
      version: '6.26',
      kind: 'minor',
      date: '2026-11-06',
      items: {
        KO: [
          '가맹 QR·크립토: 본사 차지백설정에 저장한 유형을 수수료정책 카드에서 선택·저장(수수료 본사따름과 별도, 카드 FIAT와 동일)'
        ],
        EN: [
          'Merchant QR/crypto: pick HQ chargeback types on the fee card (independent of Follow HQ; same as FIAT card)'
        ],
        JP: [
          '加盟QR・クリプト:本社CB設定の類型を手数料カードで選択保存(本社準拠と別、カードFIATと同)'
        ],
        CH: [
          '商户 QR/加密：在手续费卡选择总部拒付类型并保存（与跟随总部手续费独立，同卡 FIAT）'
        ],
        TH: [
          'ร้าน QR/คริปโต: เลือกประเภท chargeback จาก HQ บนการ์ดค่าธรรมเนียม (แยกจากตาม HQ เหมือนบัตร FIAT)'
        ]
      }
    },
    {
      version: '6.25',
      kind: 'minor',
      date: '2026-11-06',
      items: {
        KO: [
          '가맹 QR/크립토 수수료정책: 차지백 선택 라벨을 「QR 차지백 정책」「CRYPTO 차지백 정책」으로 표기(본사따름 시에도 정책명 표시)'
        ],
        EN: [
          'Merchant QR/crypto fee cards: chargeback select labels are “QR chargeback policy” / “CRYPTO chargeback policy” (name shown when Follow HQ)'
        ],
        JP: [
          '加盟QR/クリプト手数料:チャージバック選択を「QR CB政策」「CRYPTO CB政策」表示(本社準拠時も名称表示)'
        ],
        CH: [
          '商户 QR/加密手续费：拒付下拉标为「QR 拒付政策」「CRYPTO 拒付政策」（跟随总部时仍显示名称）'
        ],
        TH: [
          'การ์ดค่าธรรมเนียม QR/คริปโต: ป้าย chargeback เป็น「QR 차지백 정책」「CRYPTO 차지백 정책」(ตาม HQ ก็เห็นชื่อ)'
        ]
      }
    },
    {
      version: '6.24',
      kind: 'minor',
      date: '2026-11-06',
      items: {
        KO: [
          '가맹: QR 수수료·보류·차지백을 「QR 수수료정책」한 카드(노란 파스텔), 크립토는 「크립토 수수료정책」한 카드(하늘 파스텔)로 묶음'
        ],
        EN: [
          'Merchant: QR fee/hold/chargeback in one QR fee card (yellow pastel); crypto bundled in one crypto fee card (sky pastel)'
        ],
        JP: [
          '加盟: QR手数料・保留・CBを「QR手数料」1カード(黄パステル)、クリプトは「クリプト手数料」1カード(空色)'
        ],
        CH: [
          '商户：QR 手续费/留存/拒付合并为「QR 手续费」黄粉卡片；加密合并为「加密手续费」天蓝卡片'
        ],
        TH: [
          'ร้าน: รวมค่าธรรมเนียม/กัก/chargeback QR ในบัตร QR สีเหลือง และคริปโตในบัตรคริปโตสีฟ้า'
        ]
      }
    },
    {
      version: '6.23',
      kind: 'minor',
      date: '2026-11-06',
      items: {
        KO: [
          '가맹 수수료: 카드·QR·크립토를 동일 구성(수수료정책·보류율 정책·차지백 정책). QR/크립토 차지백·보류율 카드 분리, 본사 채널 기본 보류율·차지백설정 연동'
        ],
        EN: [
          'Merchant fees: FIAT/QR/CRYPTO same layout (fee · hold · chargeback). Separate QR/crypto hold & chargeback cards; HQ channel defaults'
        ],
        JP: [
          '加盟手数料:カード・QR・クリプト同一構成(手数料・保留率・チャージバック)。QR/クリプトカード分離、本社チャネル準拠'
        ],
        CH: [
          '商户手续费：卡/QR/加密同结构（手续费·留存·拒付）。QR/加密留存与拒付分卡，跟随总部渠道默认'
        ],
        TH: [
          'ค่าธรรมเนียมร้าน: บัตร/QR/คริปโตโครงเดียวกัน (ค่าธรรมเนียม·อัตรากัก·chargeback) แยกการ์ด QR/คริปโต ผูก HQ'
        ]
      }
    },
    {
      version: '6.22',
      kind: 'minor',
      date: '2026-11-06',
      items: {
        KO: [
          'URL QR·크립토: 주문번호 자동채번(qr…/cr…), 이름·성 분리, 국가코드+전화 필수 — 카드 URL/API와 동일 구매자 필수값'
        ],
        EN: [
          'URL QR & crypto: auto orderNo (qr…/cr…), first/last name, country+phone required — same buyer fields as card URL/API'
        ],
        JP: [
          'URL QR・クリプト:注文番号自動採番(qr…/cr…)、名・姓分離、国コード+電話必須 — カードURL/APIと同'
        ],
        CH: [
          'URL QR与加密：订单号自动生成(qr…/cr…)、名/姓分离、国家代码+电话必填 — 与卡 URL/API 相同'
        ],
        TH: [
          'URL QR และคริปโต: เลขคำสั่งอัตโนมัติ(qr…/cr…) แยกชื่อ-นามสกุล รหัสประเทศ+โทรบังคับ — เหมือนบัตร URL/API'
        ]
      }
    },
    {
      version: '6.21',
      kind: 'minor',
      date: '2026-11-06',
      items: {
        KO: [
          'QBANG QR: 승인 후 가맹 결제통보(Background/Result) 송출 누락 수정(카드와 동일). URL QR 결제 완료 시 /pay-result.html 결과 페이지 이동'
        ],
        EN: [
          'QBANG QR: fix missing merchant Background/Result notify after approval (same as card). URL QR success/fail redirects to /pay-result.html'
        ],
        JP: [
          'QBANG QR:承認後の加盟決済通知(Background/Result)欠落を修正(カードと同). URL QR完了時/pay-result.htmlへ遷移'
        ],
        CH: [
          'QBANG QR：修复批准后未向商户发送 Background/Result 通知（与卡相同）。URL QR 完成跳转 /pay-result.html'
        ],
        TH: [
          'QBANG QR: แก้ไม่ส่งแจ้งร้าน Background/Result หลังอนุมัติ (เหมือนบัตร) URL QR สำเร็จ/ล้มเหลวไป /pay-result.html'
        ]
      }
    },
    {
      version: '6.20',
      kind: 'minor',
      date: '2026-11-06',
      items: {
        KO: [
          '크립토·QR 로고설정을 각 카드로 이동: 본사설정 따름 ≠ 웹결제 로고 따름. 총판/HTML/가맹점 로고·미활성 지원. 웹결제 카드의 크립토 로고 항목 제거'
        ],
        EN: [
          'Crypto/QR logo settings moved to each card: Follow HQ ≠ Follow web payment logo. Supports distributor/HTML/merchant logo/Inactive. Removed crypto logo from web payment card'
        ],
        JP: [
          'クリプト・QRロゴ設定を各カードへ:本社準拠≠Web決済ロゴ準拠。総販/HTML/加盟ロゴ・非活性対応。Web決済カードのクリプトロゴ削除'
        ],
        CH: [
          '加密/QR 标志设置移至各卡片：跟随总部 ≠ 跟随网页支付标志。支持总经销/HTML/商户标志/停用。网页支付卡移除加密标志项'
        ],
        TH: [
          'ย้ายตั้งค่าโลโก้คริปโต/QR ไปการ์ดแต่ละใบ: ตาม HQ ≠ ตามโลโก้ชำระเว็บ รองรับตัวแทน/HTML/โลโก้ร้าน/ไม่ใช้ ลบโลโก้คริปโตจากการ์ดชำระเว็บ'
        ]
      }
    },
    {
      version: '6.19',
      kind: 'minor',
      date: '2026-11-06',
      items: {
        KO: [
          'QR결제(PayPay) 브랜드: 가맹점 로고·PayPay QR 제목·스캔안내·푸터 — 본사설정 따름/활성/비활성 (기본 본사따름). 본사정책·가맹 QR결제설정 카드·/checkout-qr'
        ],
        EN: [
          'QR (PayPay) branding: merchant logo, PayPay QR title, scan notice, footer — Follow HQ / Active / Inactive (default Follow HQ). HQ policy, merchant QR card, /checkout-qr'
        ],
        JP: [
          'QR(PayPay)ブランド:加盟ロゴ・PayPay QRタイトル・スキャン案内・フッター — 本社準拠/有効/無効(既定は本社準拠)。本社政策・加盟QRカード・/checkout-qr'
        ],
        CH: [
          'QR(PayPay) 品牌：商户标志、PayPay QR 标题、扫描提示、页脚 — 跟随总部/启用/停用（默认跟随总部）。总部政策、商户 QR 卡、/checkout-qr'
        ],
        TH: [
          'แบรนด์ QR(PayPay): โลโก้ร้าน ชื่อ PayPay QR ข้อความสแกน ฟุตเตอร์ — ตาม HQ/เปิด/ปิด (ค่าเริ่มตาม HQ) นโยบาย HQ การ์ด QR ร้าน /checkout-qr'
        ]
      }
    },
    {
      version: '6.18',
      kind: 'minor',
      date: '2026-11-06',
      items: {
        KO: [
          '가맹 크립토 미사용 시 수취지갑·USDC 등 상세·검증·OTP 문의 숨김 — 사용=Y 일 때만 크립토설정 상세 노출'
        ],
        EN: [
          'Merchant crypto Unused: hide receive wallet/USDC details and validation prompts — show only when Use=Y'
        ],
        JP: [
          '加盟クリプト未使用時は受取・USDC等の詳細・検証・OTPを非表示 — 使用=Yのときのみ表示'
        ],
        CH: [
          '商户加密为未使用时隐藏收款钱包/USDC 等详情与校验提示 — 仅使用=Y 时显示'
        ],
        TH: [
          'คริปโตร้านเป็นไม่ใช้: ซ่อนรายละเอียดกระเป๋ารับ/USDC และการถามตรวจ — แสดงเมื่อใช้=Y เท่านั้น'
        ]
      }
    },
    {
      version: '6.17',
      kind: 'minor',
      date: '2026-11-06',
      items: {
        KO: [
          'QBANG LIVE·SANDBOX 분리: LIVE=8601191/api.qr-road.com, SANDBOX=DEV posId/api-test. 가맹 운영 바인딩은 LIVE만'
        ],
        EN: [
          'QBANG LIVE vs SANDBOX split: LIVE=8601191/api.qr-road.com; SANDBOX=DEV posId/api-test. Merchant ops bindings LIVE only'
        ],
        JP: [
          'QBANG LIVEとSANDBOX分離: LIVE=8601191/api.qr-road.com、SANDBOX=DEV posId/api-test。加盟運用はLIVEのみ'
        ],
        CH: [
          'QBANG LIVE 与 SANDBOX 分离：LIVE=8601191/api.qr-road.com；SANDBOX=DEV posId/api-test。商户运营绑定仅 LIVE'
        ],
        TH: [
          'แยก QBANG LIVE/SANDBOX: LIVE=8601191/api.qr-road.com, SANDBOX=DEV posId/api-test ผูกปฏิบัติการร้านเฉพาะ LIVE'
        ]
      }
    },
    {
      version: '6.16',
      kind: 'minor',
      date: '2026-11-06',
      items: {
        KO: [
          'QBANG 라이브 전환: 집계 posId(MID) 8601191, api.qr-road.com, sandbox 해제(agencyCode=OTL). 가맹 바인딩 QBANG LIVE·실결제 KRW 유지'
        ],
        EN: [
          'QBANG live: aggregate posId/MID 8601191, api.qr-road.com, sandbox off (agencyCode=OTL). Merchant bindings on QBANG LIVE; settle KRW'
        ],
        JP: [
          'QBANGライブ: 集計posId(MID)8601191、api.qr-road.com、sandbox解除(agencyCode=OTL)。加盟バインドQBANG LIVE・実決済KRW'
        ],
        CH: [
          'QBANG 正式环境：汇总 posId(MID) 8601191、api.qr-road.com、关闭 sandbox（agencyCode=OTL）。商户绑定 QBANG LIVE，实付 KRW'
        ],
        TH: [
          'QBANG ไลฟ์: posId/MID รวม 8601191, api.qr-road.com, ปิด sandbox (agencyCode=OTL) ผูก QBANG LIVE ชำระ KRW'
        ]
      }
    },
    {
      version: '6.15',
      kind: 'minor',
      date: '2026-11-06',
      items: {
        KO: [
          'QBANG QR 유효시간: 큐뱅 서버 기본(~66초)에 맞춤(120초 연장은 큐뱅 API/POS 설정 확인 후). QR 보증금(보류율)을 카드와 분리 — 본사 QR 정책 기본 10%·180일, 가맹 QR 카드에서 본사따름/직접입력'
        ],
        EN: [
          'QBANG QR TTL matched to ~66s (120s needs QBANG API/POS). QR deposit/hold separated from card — HQ QR default 10%/180d; merchant QR card Follow HQ / custom'
        ],
        JP: [
          'QBANG QR有効を約66秒に合わせる(120秒はキューバンAPI/POS要確認)。QR保証金をカードと分離 — 本社QR既定10%・180日、加盟QRカードで本社準拠/直接入力'
        ],
        CH: [
          'QBANG QR 有效时间对齐约 66 秒（120 秒需确认 QBANG API/POS）。QR 保证金与卡分离 — 总部 QR 默认 10%/180 天；商户 QR 卡跟随总部/直接输入'
        ],
        TH: [
          'อายุ QR QBANG ปรับ ~66 วิ (120 วิ ต้องยืนยัน API/POS) แยกมัดจำ QR จากบัตร — HQ QR ค่าเริ่ม 10%/180 วัน ร้านเลือกตาม HQ/กรอกเอง'
        ]
      }
    },
    {
      version: '6.14',
      kind: 'minor',
      date: '2026-11-06',
      items: {
        KO: [
          'QBANG/PayPay QR 유효·화면 카운트다운을 120초로 통일(큐뱅 최대 연장 기준). 결제창 남은 시간 표시·폴링 상한 반영'
        ],
        EN: [
          'QBANG/PayPay QR validity & on-screen countdown set to 120s (QBANG max). Checkout timer and poll window updated'
        ],
        JP: [
          'QBANG/PayPay QR有効・画面カウントダウンを120秒に統一。決済画面の残り時間・ポーリング上限を反映'
        ],
        CH: [
          'QBANG/PayPay QR 有效与画面倒计时统一为 120 秒。支付页剩余时间与轮询上限已更新'
        ],
        TH: [
          'ตั้งอายุ QR QBANG/PayPay และนาฬิกานับถอยหลังเป็น 120 วินาที อัปเดตหน้าชำระและช่วงโพล'
        ]
      }
    },
    {
      version: '6.13',
      kind: 'minor',
      date: '2026-11-06',
      items: {
        KO: [
          'QR 수수료 통화: 가맹점등록 QR 카드에서 KRW·JPY·THB·USD·CNY·SGD 선택(KRW 고정 해제). Alipay/WeChat 등 추가 시에도 동일 설정 사용'
        ],
        EN: [
          'QR fee currency: selectable on merchant QR card (KRW·JPY·THB·USD·CNY·SGD; no longer hard-fixed KRW). Same setting for future Alipay/WeChat'
        ],
        JP: [
          'QR手数料通貨: 加盟登録QRカードでKRW·JPY·THB·USD·CNY·SGD選択(KRW固定解除)。Alipay/WeChat追加時も同設定'
        ],
        CH: [
          'QR 手续费币种：商户注册 QR 卡可选 KRW·JPY·THB·USD·CNY·SGD（不再固定 KRW）。今后 Alipay/WeChat 共用'
        ],
        TH: [
          'สกุลเงินค่าธรรมเนียม QR: เลือกร้านได้ KRW·JPY·THB·USD·CNY·SGD (ไม่ล็อก KRW) ใช้ร่วมเมื่อเพิ่ม Alipay/WeChat'
        ]
      }
    },
    {
      version: '6.12',
      kind: 'minor',
      date: '2026-11-06',
      items: {
        KO: [
          'OMSPAY/PAYSO: 「결제 확인 중」에서 다시결제·닫기가 안 되던 루프 수정(session pending 제거). 폴링 타임아웃은 가짜 성공 대신 안내. result-status 시 OMS 승인 재조회'
        ],
        EN: [
          'OMSPAY/PAYSO: fix Pay again/Close loop on confirming screen (clear session pending); poll timeout no longer fake-success; result-status reconciles OMS paid'
        ],
        JP: [
          'OMSPAY/PAYSO: 確認中画面の再決済・閉じるループ修正(pendingクリア)。タイムアウトは偽成功にしない。result-statusでOMS承認再照会'
        ],
        CH: [
          'OMSPAY/PAYSO：修复确认中「重新支付/关闭」无效循环(清除 pending)；超时不再伪成功；result-status 向 OMS 对账'
        ],
        TH: [
          'OMSPAY/PAYSO: แก้ปุ่มชำระอีกครั้ง/ปิดวนลูปตอนยืนยัน (ล้าง pending) หมดเวลาไม่ขึ้นสำเร็จปลอม และ result-status เช็ค OMS'
        ]
      }
    },
    {
      version: '6.11',
      kind: 'minor',
      date: '2026-11-06',
      items: {
        KO: [
          '운영: 서버 재부팅 후 pg-app 미기동(502) 방지 — systemd 자동 기동·5분 워치독. 사고(2026-11-06 Power key) 기록·재발 방지'
        ],
        EN: [
          'Ops: prevent 502 after reboot (pg-app not started) — systemd auto-start + 5‑min watchdog. Incident 2026-11-06 (Power key) documented'
        ],
        JP: [
          '運用: 再起動後pg-app未起動(502)防止 — systemd自動起動・5分ウォッチドッグ。事故(2026-11-06 Power key)記録'
        ],
        CH: [
          '运维：防止重启后 pg-app 未启动(502) — systemd 开机自启 + 5分钟看门狗。事故(2026-11-06 Power key)已记录'
        ],
        TH: [
          'Ops: ป้องกัน 502 หลังรีบูต (pg-app ไม่ขึ้น) — systemd เปิดอัตโนมัติ + watchdog 5 นาที บันทึกเหตุการณ์ 2026-11-06'
        ]
      }
    },
    {
      version: '6.10',
      kind: 'minor',
      date: '2026-11-05',
      items: {
        KO: [
          'QBANG: 여러 가맹 → ICOPAY 집계 posId 1개만 사용(가맹 binding mid로 posId 덮지 않음). 가맹 구분은 orderNo·transactionNo'
        ],
        EN: [
          'QBANG: all merchants share one ICOPAY aggregate posId (binding mid no longer overrides). Merchant split via orderNo/transactionNo'
        ],
        JP: [
          'QBANG: 複数加盟はICOPAY集計posId1つのみ(binding midで上書きしない)。加盟区分はorderNo・transactionNo'
        ],
        CH: [
          'QBANG：多商户共用 ICOPAY 汇总 posId（不再用 binding mid 覆盖）。商户区分靠 orderNo/transactionNo'
        ],
        TH: [
          'QBANG: หลายร้านใช้ posId รวมของ ICOPAY เพียงตัวเดียว (ไม่ให้ binding mid ทับ) แยกร้านด้วย orderNo/transactionNo'
        ]
      }
    },
    {
      version: '6.09',
      kind: 'minor',
      date: '2026-11-05',
      items: {
        KO: [
          'QBANG QR=PayPay(Alipay+): paymentCompanyId 미전송, 실결제 KRW·원미만 절사, OKAY completedTime(KST), PL 1초·서버 폴링·승인 즉시 OKAY, 결제창 PayPay 안내'
        ],
        EN: [
          'QBANG QR=PayPay (Alipay+): omit paymentCompanyId; settle KRW floor; OKAY completedTime(KST); 1s PL + server poll; checkout copy PayPay'
        ],
        JP: [
          'QBANG QR=PayPay(Alipay+): paymentCompanyId未送信、実決済KRW切捨て、OKAY completedTime(KST)、PL1秒+サーバポーリング、画面はPayPay'
        ],
        CH: [
          'QBANG QR=PayPay(Alipay+)：不传 paymentCompanyId；实付 KRW 向下取整；OKAY completedTime(KST)；PL 1秒+服务端轮询；页面引导 PayPay'
        ],
        TH: [
          'QBANG QR=PayPay(Alipay+): ไม่ส่ง paymentCompanyId, ชำระ KRW ปัดลง, OKAY completedTime(KST), PL 1วิ+โพลเซิร์ฟเวอร์, หน้าจอ PayPay'
        ]
      }
    },
    {
      version: '6.08',
      kind: 'minor',
      date: '2026-11-04',
      items: {
        KO: [
          'OMSPAY: 동일 주문 요청(08) 재시작 시 새 SO 생성 금지 — 기존 OMS 주문으로 결제 URL만 재발급(연타·재시도 SO 덮어쓰기 방지)'
        ],
        EN: [
          'OMSPAY: pending (08) restart reuses existing OMS SO — re-issues payment URL only (no SO overwrite on double start)'
        ],
        JP: [
          'OMSPAY: 同一注文の依頼(08)再開始時は新規SOを作らず既存OMS注文で決済URLのみ再発行'
        ],
        CH: [
          'OMSPAY：同一订单请求(08)再次开始时不新建 SO，仅对已有 OMS 订单重发支付 URL'
        ],
        TH: [
          'OMSPAY: คำสั่งซื้อสถานะรอ(08) เริ่มซ้ำแล้วไม่สร้าง SO ใหม่ — ออก URL ชำระใหม่จาก OMS เดิม'
        ]
      }
    },
    {
      version: '6.07',
      kind: 'minor',
      date: '2026-11-03',
      items: {
        KO: [
          '크립토내역·출금큐: UI 페이지(1부터)→서버 0-based 보정 — 목록 공백 수정',
          'QBANG QR=Alipay 전용: paymentCompanyId=Alipay 로 QR 요청(위챗 기본 방지), 결제창 안내 Alipay'
        ],
        EN: [
          'Crypto deposit/payout lists: fix 1-based UI page → 0-based server index (empty list bug)',
          'QBANG QR=Alipay only: paymentCompanyId=Alipay on QR request; checkout copy Alipay'
        ],
        JP: [
          'クリプト入金・出金一覧: UIページ(1起算)を0起算に補正',
          'QBANG QR=Alipay専用: paymentCompanyId=Alipay、画面案内もAlipay'
        ],
        CH: [
          '加密入金/出金列表：修正 UI 页码(从1)与服务器 0 基索引',
          'QBANG QR=仅 Alipay：请求带 paymentCompanyId=Alipay，页面文案 Alipay'
        ],
        TH: [
          'รายการฝาก/จ่ายคริปโต: แก้ page UI (เริ่ม1) ให้ตรง 0-based',
          'QBANG QR=Alipay เท่านั้น: ส่ง paymentCompanyId=Alipay และข้อความหน้าจอ Alipay'
        ]
      }
    },
    {
      version: '6.06',
      kind: 'minor',
      date: '2026-11-03',
      items: {
        KO: [
          '크립토 결제창 「송금 완료 · 입금 확인」이 실제 입금확정 API 호출 — Tx해시(선택) 입력, 확정·수수료·출금큐·NOTI 미러'
        ],
        EN: [
          'Crypto checkout 「I sent it · Check deposit」 now calls deposit-confirm API — optional Tx hash; confirm, fee, payout queue, NOTI mirror'
        ],
        JP: [
          'クリプト決済「送金完了 · 入金確認」が実入金確定APIを呼出 — Tx任意、確定・手数料・出金キュー・NOTIミラー'
        ],
        CH: [
          '加密支付「已汇出 · 确认入金」改为调用入金确认 API — 可选 Tx；确认、手续费、出金队列、NOTI 镜像'
        ],
        TH: [
          'หน้าคริปโต「โอนแล้ว · ตรวจยอดฝาก」เรียก API ยืนยันฝากจริง — Tx ไม่บังคับ ยืนยัน/ค่าธรรมเนียม/คิวจ่าย/NOTI'
        ]
      }
    },
    {
      version: '6.05',
      kind: 'minor',
      date: '2026-11-03',
      items: {
        KO: [
          '본사 대표수탁: Ethereum(ERC20) USDT·USDC 실주소 등록 — DEALMAI DEMO 허용망 ERC20·BEP20, /checkout-crypto 입금 가능'
        ],
        EN: [
          'HQ custody: register real Ethereum(ERC20) USDT·USDC addresses — DEALMAI DEMO allows ERC20·BEP20; /checkout-crypto deposits work'
        ],
        JP: [
          '本社代表カストディ: Ethereum(ERC20) USDT・USDC実住所登録 — DEALMAI DEMOはERC20・BEP20許可、入金可'
        ],
        CH: [
          '总部代表托管：登记 Ethereum(ERC20) USDT·USDC 真实地址 — DEALMAI DEMO 允许 ERC20·BEP20，可入金'
        ],
        TH: [
          'custody HQ: ลงทะเบียนที่อยู่จริง ERC20 USDT·USDC — DEALMAI DEMO อนุญาต ERC20·BEP20 ฝากได้'
        ]
      }
    },
    {
      version: '6.04',
      kind: 'minor',
      date: '2026-11-03',
      items: {
        KO: [
          'DEALMAI DEMO 크립토: 허용 네트워크에 BEP20 추가 — 본사 실수탁(BEP20)과 매칭, /checkout-crypto CUSTODY_MISSING 해소'
        ],
        EN: [
          'DEALMAI DEMO crypto: add BEP20 to allowed networks — match HQ real custody; fix /checkout-crypto CUSTODY_MISSING'
        ],
        JP: [
          'DEALMAI DEMOクリプト: 許可ネットワークにBEP20追加 — 本社実カストディと一致、CUSTODY_MISSING解消'
        ],
        CH: [
          'DEALMAI DEMO 加密：允许网络加入 BEP20 — 匹配总部真实托管，消除 CUSTODY_MISSING'
        ],
        TH: [
          'DEALMAI DEMO คริปโต: เพิ่ม BEP20 ในเครือข่ายที่อนุญาต — จับคู่ custody จริงของ HQ แก้ CUSTODY_MISSING'
        ]
      }
    },
    {
      version: '6.03',
      kind: 'minor',
      date: '2026-11-03',
      items: {
        KO: [
          '크립토 입금: ReplaceMe 임시 수탁주소 구매자 노출 차단·DB 비활성. 실주소만 입금 QR(ERC20는 본사 대표수탁 재등록 필요, BEP20 실주소는 유지)'
        ],
        EN: [
          'Crypto deposit: block ReplaceMe placeholder custody from buyers; disable in DB. Only real addresses for deposit QR (re-register ERC20 at HQ custody; BEP20 real address kept)'
        ],
        JP: [
          'クリプト入金: ReplaceMe仮住所の購入者露出を遮断・DB無効。実住所のみ(ERC20は本社代表カストディ再登録、BEP20実住所は維持)'
        ],
        CH: [
          '加密入金：禁止 ReplaceMe 临时托管地址对买家展示并在库中停用。仅真实地址(ERC20 须在总部重登；BEP20 真址保留)'
        ],
        TH: [
          'ฝากคริปโต: บล็อกที่อยู่ชั่วคราว ReplaceMe ไม่ให้ผู้ซื้อเห็น และปิดใน DB ใช้ที่อยู่จริงเท่านั้น (ERC20 ลงทะเบียนใหม่ที่ HQ; BEP20 จริงคงไว้)'
        ]
      }
    },
    {
      version: '6.02',
      kind: 'minor',
      date: '2026-11-03',
      items: {
        KO: [
          'QR 결제=PayPay 전용: /checkout-qr 안내를 PayPay 앱 스캔으로 명시(위챗·알리 등 타 지갑 미연동). 큐뱅 POS는 PayPay 중계만'
        ],
        EN: [
          'QR checkout = PayPay only: /checkout-qr prompts PayPay app scan (no WeChat/Alipay). Qbang POS relays PayPay only'
        ],
        JP: [
          'QR決済=PayPay専用: /checkout-qrはPayPayアプリ読取を明示(WeChat・Alipay等なし)。キューバンPOSはPayPay中継のみ'
        ],
        CH: [
          'QR 支付=仅 PayPay：/checkout-qr 明确用 PayPay 扫码（不接微信/支付宝）。QBANG POS 仅中继 PayPay'
        ],
        TH: [
          'ชำระ QR=PayPay เท่านั้น: /checkout-qr ระบุสแกนด้วยแอป PayPay (ไม่ต่อ WeChat/Alipay) QBANG POS ส่งต่อ PayPay อย่างเดียว'
        ]
      }
    },
    {
      version: '6.01',
      kind: 'minor',
      date: '2026-11-03',
      items: {
        KO: [
          'QR 결제(/checkout-qr/{compId}): 브라우저 URL에 m= 없어도 path에서 가맹코드 인식 — DEALMAI DEMO 등 중립 QR URL 테스트 가능'
        ],
        EN: [
          'QR checkout (/checkout-qr/{compId}): resolve merchant code from path when m= is missing — DEALMAI DEMO neutral QR URL works'
        ],
        JP: [
          'QR決済(/checkout-qr/{compId}): URLにm=がなくてもpathから加盟コード認識 — DEALMAI DEMO中立QRテスト可'
        ],
        CH: [
          'QR 支付(/checkout-qr/{compId})：无 m= 时从 path 识别商户代码 — DEALMAI DEMO 中立 QR 可测'
        ],
        TH: [
          'ชำระ QR (/checkout-qr/{compId}): อ่านรหัสร้านจาก path เมื่อไม่มี m= — ทดสอบ URL กลาง DEALMAI DEMO ได้'
        ]
      }
    },
    {
      version: '6.00',
      kind: 'minor',
      date: '2026-11-03',
      items: {
        KO: [
          '본사 URL결제설정: QBANG 일반형에서도 실결제 통화(KRW 등) 예외 지정·저장 가능 — DEV 샌드박스 테스트용'
        ],
        EN: [
          'HQ URL-pay settings: QBANG Standard mode can exceptionally set settlement currency (e.g. KRW) for DEV sandbox'
        ],
        JP: [
          '本社URL決済設定: QBANG一般型でも実決済通貨(KRW等)を例外指定・保存可能 — DEVサンドボックステスト用'
        ],
        CH: [
          '总部 URL 支付设置：QBANG 一般型也可例外指定并保存实结算货币（如 KRW）— 供 DEV 沙箱测试'
        ],
        TH: [
          'ตั้งค่า URL pay ของ HQ: โหมดทั่วไป QBANG ระบุสกุลชำระจริง (เช่น KRW) เป็นข้อยกเว้นได้ — สำหรับทดสอบ DEV'
        ]
      }
    },
    {
      version: '5.99',
      kind: 'minor',
      date: '2026-11-03',
      items: {
        KO: [
          'QBANG(큐뱅) QR DEV 샌드박스 실연동: 온더라인 POS-ID·agencyCode(OTL)·api-test.qr-road.com, 실결제 KRW 환전 — DEALMAI DEMO /checkout-qr 테스트'
        ],
        EN: [
          'QBANG QR DEV sandbox: On The Line POS-ID + agencyCode(OTL) + api-test.qr-road.com, settle in KRW (FX) — DEALMAI DEMO /checkout-qr'
        ],
        JP: [
          'QBANG QR DEVサンドボックス: On The Line POS-ID・agencyCode(OTL)・api-test.qr-road.com、実決済KRW換算 — DEALMAI DEMO /checkout-qr'
        ],
        CH: [
          'QBANG QR DEV 沙箱：On The Line POS-ID、agencyCode(OTL)、api-test.qr-road.com，实付 KRW 换汇 — DEALMAI DEMO /checkout-qr'
        ],
        TH: [
          'QBANG QR DEV: POS-ID On The Line + agencyCode(OTL) + api-test.qr-road.com ชำระจริง KRW (FX) — /checkout-qr DEALMAI DEMO'
        ]
      }
    },
    {
      version: '5.98',
      kind: 'minor',
      date: '2026-11-03',
      items: {
        KO: [
          'DEALMAI DEMO 통합결제: 크립토 수단 ON(카드·QR·크립토 동시 선택) — /checkout-all 에서 3수단 UX 확인'
        ],
        EN: [
          'DEALMAI DEMO unified checkout: crypto means ON (card+QR+crypto together) — verify 3-means UX on /checkout-all'
        ],
        JP: [
          'DEALMAI DEMO統合決済: クリプト手段ON(カード・QR・クリプト同時選択) — /checkout-allで3手段UX確認'
        ],
        CH: [
          'DEALMAI DEMO 统一支付：开启加密手段（银行卡+QR+加密同屏）— 在 /checkout-all 确认三手段 UX'
        ],
        TH: [
          'DEALMAI DEMO ชำระรวม: เปิดคริปโต (บัตร+QR+คริปโตพร้อมกัน) — ตรวจ UX 3 ช่องทางที่ /checkout-all'
        ]
      }
    },
    {
      version: '5.97',
      kind: 'minor',
      date: '2026-11-03',
      items: {
        KO: [
          '통합결제(/checkout-all·수단선택)에 QR 선택 노출: context qrMeans, 서버 활성 수단만 표시, DEALMAI DEMO QBANG QR 구성·payMeans=QR 샘플'
        ],
        EN: [
          'Unified checkout (/checkout-all) shows QR when enabled: context qrMeans, only server-active means, DEALMAI DEMO QBANG QR setup, payMeans=QR sample'
        ],
        JP: [
          '統合決済(/checkout-all)にQR選択を表示: context qrMeans、サーバー有効手段のみ、DEALMAI DEMO QBANG QR構成、payMeans=QRサンプル'
        ],
        CH: [
          '统一支付(/checkout-all)展示 QR：context qrMeans、仅显示服务端启用手段、DEALMAI DEMO QBANG QR 配置、payMeans=QR 示例'
        ],
        TH: [
          'หน้าชำระรวม(/checkout-all) แสดง QR เมื่อเปิด: context qrMeans แสดงเฉพาะช่องทางที่เซิร์ฟเวอร์เปิด ตั้ง QBANG QR ให้ DEALMAI DEMO และตัวอย่าง payMeans=QR'
        ]
      }
    },
    {
      version: '5.96',
      kind: 'minor',
      date: '2026-11-03',
      items: {
        KO: [
          '가맹 사업장 주소는 PG·공개 결제에 ICOPAY 주소만 사용(본사 프로필/설정). 가맹 addr·쇼핑몰 도메인 차단 정책·자리값 주소 강제'
        ],
        EN: [
          'Merchant business address: only ICOPAY address on PG/public checkout (HQ profile/config). Block merchant addr/shop domain; force placeholder address to ICOPAY'
        ],
        JP: [
          '加盟事業所住所はPG・公開決済でICOPAY住所のみ(本社プロフィール/設定)。加盟addr・店舗ドメイン遮断、プレースホルダ住所をICOPAYに強制'
        ],
        CH: [
          '商户经营地址在 PG/公开支付仅使用 ICOPAY 地址（总部资料/配置）。拦截商户 addr/店铺域名，占位地址强制为 ICOPAY'
        ],
        TH: [
          'ที่อยู่ร้านค้า: ใช้เฉพาะที่อยู่ ICOPAY บน PG/หน้าชำระสาธารณะ (โปรไฟล์ HQ/ตั้งค่า) บล็อก addr ร้าน/โดเมน และบังคับที่อยู่ตัวแทนเป็น ICOPAY'
        ]
      }
    },
    {
      version: '5.95',
      kind: 'minor',
      date: '2026-11-03',
      items: {
        KO: [
          'OMSPAY·PAYSO HPP: return_url 가맹코드/주문번호 평문 제거(암호화 rt), Beam 이동 시 Referer 차단 — 가맹 상호·주소·쇼핑몰 도메인 비노출 강화'
        ],
        EN: [
          'OMSPAY/PAYSO HPP: opaque encrypted return_url (no plain merchant code/order); no-referrer to Beam — strengthen hiding merchant name/address/shop domain'
        ],
        JP: [
          'OMSPAY・PAYSO HPP: return_urlから加盟コード/注文番号の平文を排除(暗号化rt)、Beam遷移時Referer遮断 — 加盟名・住所・店舗ドメイン非露出を強化'
        ],
        CH: [
          'OMSPAY·PAYSO HPP：return_url 去除商户代码/订单号明文（加密 rt），跳转 Beam 时屏蔽 Referer — 加强隐藏商户名称/地址/店铺域名'
        ],
        TH: [
          'OMSPAY·PAYSO HPP: ตัดรหัสร้าน/เลขออเดอร์ใน return_url (ใช้ rt เข้ารหัส) ตัด Referer ตอนไป Beam — ซ่อนชื่อ/ที่อยู่/โดเมนร้านเข้มขึ้น'
        ]
      }
    },
    {
      version: '5.94',
      kind: 'minor',
      date: '2026-10-31',
      items: {
        KO: [
          '검증: V5.92 Comp-Id Bypass·order-lookup(ch_ 제외·SO 우선) 유지, OMSPAY+PAYSO 공존·app.js 문법 복구',
          'PAYSO 역추적도 ch_ 제외(OMSPAY와 동일). 노티추가등록·카드입력 비활성(RE) 안내 5개국어 보강'
        ],
        EN: [
          'Verified: V5.92 Comp-Id Bypass and order-lookup (exclude ch_, prefer SO) intact; OMSPAY+PAYSO coexist; app.js syntax restored',
          'PAYSO lookup also excludes ch_ (same as OMSPAY). Noti-provision and card-input-off (RE) strings in 5 languages'
        ],
        JP: [
          '検証: V5.92 Comp-Id Bypass・order-lookup(ch_除外・SO優先)維持、OMSPAY+PAYSO共存、app.js構文復旧',
          'PAYSO照会もch_除外(OMSPAY同等)。ノティ追加登録・カード入力オフ(RE)案内を5言語補強'
        ],
        CH: [
          '核验：V5.92 Comp-Id Bypass、order-lookup（排除 ch_、优先 SO）保持；OMSPAY+PAYSO 并存；app.js 语法已恢复',
          'PAYSO 逆查同样排除 ch_（与 OMSPAY 一致）。通知追加登记与关闭卡片输入(RE)说明 5 语补齐'
        ],
        TH: [
          'ตรวจแล้ว: คง V5.92 Comp-Id Bypass และ order-lookup (ตัด ch_ ใช้ SO ก่อน) OMSPAY+PAYSO อยู่ด้วยกัน กู้ไวยากรณ์ app.js',
          'PAYSO ตัด ch_ เหมือน OMSPAY และเติมข้อความลงทะเบียน NOTI / ปิดป้อนบัตร (RE) ครบ 5 ภาษา'
        ]
      }
    },
    {
      version: '5.93',
      kind: 'minor',
      date: '2026-10-31',
      items: {
        KO: [
          'PAYSO(Pay Solutions) RE 결제 연동: 통합 prepare·중립 /checkout·HPP 리다이렉트·NOTI 웹훅/Result·노티거래내역 PAYSO 탭'
        ],
        EN: [
          'PAYSO (Pay Solutions) RE checkout: unified prepare, neutral /checkout, HPP redirect, NOTI webhook/Result, Payso tab in notify history'
        ],
        JP: [
          'PAYSO(Pay Solutions) RE決済連携: 統合prepare・中立/checkout・HPPリダイレクト・NOTI Webhook/Result・通知履歴PAYSOタブ'
        ],
        CH: [
          'PAYSO（Pay Solutions）RE 支付对接：统一 prepare、中立 /checkout、HPP 跳转、NOTI Webhook/Result、通知记录 PAYSO 页签'
        ],
        TH: [
          'PAYSO (Pay Solutions) RE: prepare รวม, /checkout เป็นกลาง, HPP redirect, NOTI webhook/Result, แท็บ PAYSO ในประวัติแจ้งเตือน'
        ]
      }
    },
    {
      version: '5.92',
      kind: 'minor',
      date: '2026-10-31',
      items: {
        KO: [
          'OMSPAY NOTI: pg-notify Bypass가 X-Icopay-Comp-Id 헤더를 누락하던 오류 수정 — Comp-Id 미확인·가맹 릴레이 스킵 방지'
        ],
        EN: [
          'OMSPAY NOTI: fixed pg-notify Bypass dropping X-Icopay-Comp-Id — prevents unknown merchant and skipped relay'
        ],
        JP: [
          'OMSPAY NOTI: pg-notify BypassがX-Icopay-Comp-Idを落とす不具合を修正 — Comp-Id未確認・加盟リレー欠落を防止'
        ],
        CH: [
          'OMSPAY NOTI：修复 pg-notify Bypass 丢失 X-Icopay-Comp-Id — 避免 Comp-Id 未确认与商户转发跳过'
        ],
        TH: [
          'OMSPAY NOTI: แก้ Bypass ของ pg-notify ที่ตัด X-Icopay-Comp-Id — ป้องกัน Comp-Id ว่างและข้าม relay'
        ]
      }
    },
    {
      version: '5.91',
      kind: 'minor',
      date: '2026-10-31',
      items: {
        KO: [
          '가맹 결제통보를 통합 API 필드로 정리(orderNo·compId·trnId·paymentStatus·pgTxnId 등). PG명·레거시 별칭(orderid/OrderNo/van/so 등) 제거'
        ],
        EN: [
          'Merchant payment notify aligned to unified API fields only (orderNo, compId, trnId, paymentStatus, pgTxnId). Removed PG names and legacy aliases'
        ],
        JP: [
          '加盟店決済通知を統合APIフィールドのみに整理(orderNo・compId・trnId・paymentStatus・pgTxnId等)。PG名・レガシー別名を削除'
        ],
        CH: [
          '商户支付通知仅保留统一 API 字段（orderNo、compId、trnId、paymentStatus、pgTxnId 等）。移除 PG 名与旧别名'
        ],
        TH: [
          'ปรับแจ้งเตือนร้านให้เหลือฟิลด์ Unified API เท่านั้น (orderNo, compId, trnId, paymentStatus, pgTxnId) ลบชื่อ PG และนามแฝงเก่า'
        ]
      }
    },
    {
      version: '5.90',
      kind: 'minor',
      date: '2026-10-31',
      items: {
        KO: [
          'OMSPAY 결제통보: orderNo/orderid에 prepare 가맹 주문번호 전달(SO는 so/pgTxnId). status에 omsOrderCode 추가'
        ],
        EN: [
          'OMSPAY notify: orderNo/orderid carry merchant prepare order id (SO in so/pgTxnId); status adds omsOrderCode'
        ],
        JP: [
          'OMSPAY通知: orderNo/orderidにprepare加盟店注文番号を送付(SOはso/pgTxnId)。statusにomsOrderCode追加'
        ],
        CH: [
          'OMSPAY通知：orderNo/orderid 传 prepare 商户订单号（SO 在 so/pgTxnId）；status 增加 omsOrderCode'
        ],
        TH: [
          'OMSPAY แจ้งเตือน: orderNo/orderid เป็นเลขคำสั่งร้านจาก prepare (SO อยู่ so/pgTxnId); status เพิ่ม omsOrderCode'
        ]
      }
    },
    {
      version: '5.89',
      kind: 'minor',
      date: '2026-10-31',
      items: {
        KO: [
          'OMSPAY: 가맹 iframe(EMP 인라인 embed) 안에서 Beam 결제창이 거부되던 오류 수정 — HPP는 최상위 창으로 이동'
        ],
        EN: [
          'OMSPAY: fixed Beam HPP refused inside merchant iframe (EMP inline embed) — navigate top window for hosted pay'
        ],
        JP: [
          'OMSPAY: 加盟iframe(EMPインラインembed)内でBeam決済が拒否される不具合を修正 — HPPは最上位ウィンドウへ'
        ],
        CH: [
          'OMSPAY：修复商户 iframe（EMP 内联 embed）内 Beam 支付被拒绝 — 托管页跳转至顶层窗口'
        ],
        TH: [
          'OMSPAY: แก้ Beam ถูกปฏิเสธใน iframe ร้าน (EMP inline embed) — เปิด HPP ที่หน้าต่างบนสุด'
        ]
      }
    },
    {
      version: '5.88',
      kind: 'minor',
      date: '2026-10-31',
      items: {
        KO: [
          '본사정책 화면 미표시 오류 수정(screens.js 문법 오류 — 결제URL 등 메뉴 클릭 시 내용이 비던 문제)'
        ],
        EN: [
          'Fixed blank HQ Policy screens (screens.js syntax error — Payment URL and other menus showed empty content)'
        ],
        JP: [
          '本社政策画面が空白になる不具合を修正(screens.js構文エラー — URL決済などメニュー内容が表示されない)'
        ],
        CH: [
          '修复总部政策页面空白（screens.js 语法错误 — 点击支付URL等菜单无内容）'
        ],
        TH: [
          'แก้หน้านโยบายสำนักงานใหญ่ว่าง (syntax error ใน screens.js — เมนูเช่น URLชำระไม่แสดงเนื้อหา)'
        ]
      }
    },
    {
      version: '5.87',
      kind: 'minor',
      date: '2026-10-31',
      items: {
        KO: [
          '성명·카드명의: 모바일 영문 키보드 유도(lang=en)·영문만 입력·붙여넣기 차단, 서버(URL sale·prepare)에서도 영문만 허용(BUYER_NAME_LATIN_ONLY)'
        ],
        EN: [
          'Name fields: prefer English mobile keyboard (lang=en), Latin-only input/paste, server rejects non-English names on URL sale/prepare (BUYER_NAME_LATIN_ONLY)'
        ],
        JP: [
          '氏名: モバイルで英字キーボード誘導(lang=en)・英字のみ入力、サーバー(URL sale・prepare)でも英字のみ(BUYER_NAME_LATIN_ONLY)'
        ],
        CH: [
          '姓名：移动端优先英文键盘(lang=en)、仅英文字母；服务端 URL sale/prepare 亦仅允许英文（BUYER_NAME_LATIN_ONLY）'
        ],
        TH: [
          'ชื่อ: คีย์บอร์ดอังกฤษบนมือถือ (lang=en) รับเฉพาะอังกฤษ และเซิร์ฟเวอร์ URL sale/prepare ปฏิเสธชื่อที่ไม่ใช่อังกฤษ (BUYER_NAME_LATIN_ONLY)'
        ]
      }
    },
    {
      version: '5.86',
      kind: 'minor',
      date: '2026-10-31',
      items: {
        KO: [
          'OMSPAY 등 RE·URL 확인창: 카드입력 비활성이어도 성명(리다이렉트용)·금액·DP 표시통화·결제하기가 숨겨지던 오류 수정(인라인 카드란이 있을 때만 카드입력 비활성 적용)'
        ],
        EN: [
          'RE/URL confirm (e.g. OMSPAY): fixed name/amount/DP currency/Pay hidden when Card input is Off (Card-input Off applies only when inline card fields exist)'
        ],
        JP: [
          'OMSPAY等のRE・URL確認画面: カード入力オフでも氏名・金額・DP表示通貨・支払うボタンが隠れる不具合を修正(インラインカード欄がある場合のみ適用)'
        ],
        CH: [
          'OMSPAY 等 RE/URL 确认页：修复「卡片输入」关闭时姓名/金额/DP 显示币/付款按钮被隐藏（仅在有内联卡片栏时生效）'
        ],
        TH: [
          'หน้า RE/URL (เช่น OMSPAY): แก้กรณีปิดป้อนบัตรแล้วซ่อนชื่อ/ยอด/สกุล DP/ปุ่มชำระ (ใช้เฉพาะเมื่อมีช่องบัตรอินไลน์)'
        ]
      }
    },
    {
      version: '5.85',
      kind: 'minor',
      date: '2026-10-31',
      items: {
        KO: [
          'RE·URL 결제 Order no. 수정 불가 고정(PC·모바일 공통, 입력·붙여넣기 차단·잠금 표시)'
        ],
        EN: [
          'RE/URL checkout: Order no. locked (PC & mobile; block typing/paste; locked styling)'
        ],
        JP: [
          'RE・URL決済の Order no. を編集不可に固定(PC・モバイル共通、入力・貼り付け遮断・ロック表示)'
        ],
        CH: [
          'RE/URL 支付：Order no. 固定不可改（PC/手机通用，禁止输入/粘贴并显示锁定样式）'
        ],
        TH: [
          'RE/URL: ล็อก Order no. แก้ไขไม่ได้ (PC และมือถือ กันพิมพ์/วาง และแสดงสถานะล็อก)'
        ]
      }
    },
    {
      version: '5.84',
      kind: 'minor',
      date: '2026-10-31',
      items: {
        KO: [
          '다이나믹 결제: 모바일에서 성명·이메일·국가·전화 등이 숨겨지던 오류 수정(필드는 항상 표시, 포커스 줌·자동스크롤·자동이동만 유지)'
        ],
        EN: [
          'Dynamic checkout: fixed mobile hiding name/email/country/phone (fields always visible; keep focus zoom, auto-scroll, auto-advance only)'
        ],
        JP: [
          'ダイナミック決済: モバイルで氏名・メール・国・電話が隠れる不具合を修正(項目は常時表示、フォーカス拡大・自動スクロール・自動移動のみ)'
        ],
        CH: [
          '动态支付：修复手机端隐藏姓名/邮箱/国家/电话（字段始终显示，仅保留聚焦放大、自动滚动、自动跳转）'
        ],
        TH: [
          'ฟอร์มไดนามิก: แก้มือถือที่ซ่อนชื่อ/อีเมล/ประเทศ/โทร (ช่องแสดงเสมอ คงซูมโฟกัส เลื่อนอัตโนมัติ และข้ามช่องอัตโนมัติ)'
        ]
      }
    },
    {
      version: '5.83',
      kind: 'minor',
      date: '2026-10-31',
      items: {
        KO: [
          '본사정책 결제라우팅「다이나믹 결제방식」: 활성 시 모바일·태블릿 ICOPAY 카드 입력창에 단계형 포커스·자동스크롤(PC·embed·크립토·QR·PG호스티드는 일반)'
        ],
        EN: [
          'HQ payment routing “Dynamic checkout form”: when ON, mobile/tablet ICOPAY card forms use stepped focus & auto-scroll (PC, embed, crypto, QR, PG-hosted stay standard)'
        ],
        JP: [
          '本社決済ルーティング「ダイナミック決済方式」: 有効時、モバイル/タブレットのICOPAYカード入力で段階フォーカス・自動スクロール(PC・embed・クリプト・QR・PGホストは通常)'
        ],
        CH: [
          '总部支付路由「动态支付表单」：开启后，手机/平板 ICOPAY 卡输入为分步聚焦与自动滚动（PC、embed、加密、QR、PG托管仍为普通）'
        ],
        TH: [
          'เส้นทางชำระ HQ「ฟอร์มไดนามิก」: เมื่อเปิด มือถือ/แท็บเล็ตใช้โฟกัสทีละขั้นและเลื่อนอัตโนมัติที่ฟอร์มบัตร ICOPAY (PC/embed/คริปโต/QR/หน้า PG คงแบบปกติ)'
        ]
      }
    },
    {
      version: '5.82',
      kind: 'minor',
      date: '2026-10-31',
      items: {
        KO: [
          '성명(리다이렉트용) 기본값=활성. 본사·가맹 미설정·FOLLOW_HQ도 활성으로 맞춤(명시 비활성만 N 유지). 프리셋 잠금 제외'
        ],
        EN: [
          'Name (redirect) default=ON. HQ/merchant unset or FOLLOW_HQ treated as ON (only explicit N stays off). Outside preset lock'
        ],
        JP: [
          '氏名(リダイレクト用) 既定=有効。本社・加盟の未設定/FOLLOW_HQも有効(明示Nのみ無効)。プリセットロック外'
        ],
        CH: [
          '姓名（跳转）默认=启用。总部/商户未设或 FOLLOW_HQ 视为启用（仅显式 N 关闭）。不在预设锁定内'
        ],
        TH: [
          'ชื่อ(redirect) ค่าเริ่มต้น=เปิด ไม่ตั้งค่า/FOLLOW_HQ ถือว่าเปิด (N ที่ตั้งเองเท่านั้นที่ปิด) นอก preset'
        ]
      }
    },
    {
      version: '5.81',
      kind: 'minor',
      date: '2026-10-31',
      items: {
        KO: [
          '웹결제 카드: 배송·이메일·국가·전화·성명(리다이렉트용) 한 줄 활성/비활성. 성명은 프리셋과 별도',
          'OMSPAY RE 결제창: 국가코드·이름/성 분리·배송 표시. 설정 YN·가맹 prepare 구매자정보 그대로 반영'
        ],
        EN: [
          'Web pay card: shipping, email, country, phone, name(redirect) toggles in one row. Name is outside presets',
          'OMSPAY RE checkout: country code, first/last name, shipping. Apply HQ/merchant YN and prepare buyer as-is'
        ],
        JP: [
          'WEB決済カード: 配送・メール・国・電話・氏名(リダイレクト用)を1行でON/OFF。氏名はプリセット外',
          'OMSPAY RE決済画面: 国コード・名・姓・配送。設定YNとprepare購入者情報をそのまま反映'
        ],
        CH: [
          '网页支付卡片：配送/邮箱/国家/电话/姓名（跳转）同一行开关。姓名不在预设锁定内',
          'OMSPAY 跳转支付页：国家代码、名/姓、配送。按设置 YN 与 prepare 买家信息原样回填'
        ],
        TH: [
          'การ์ดชำระเว็บ: ที่อยู่ อีเมล ประเทศ โทร ชื่อ(redirect) สวิตช์แถวเดียว ชื่ออยู่นอก preset',
          'หน้า OMSPAY RE: รหัสประเทศ ชื่อ/นามสกุล ที่อยู่ สะท้อน YN และ buyer จาก prepare ตามเดิม'
        ]
      }
    },
    {
      version: '5.80',
      kind: 'minor',
      date: '2026-10-31',
      items: {
        KO: [
          '가맹 API prepare: buyer.name(또는 firstName+lastName) 필수 — 쇼핑몰 회원명 전달. 누락 시 BUYER_NAME_REQUIRED',
          'OMSPAY 결제창: 이름 없을 때 Customer 자동 채움 제거(가짜 성명으로 결제 진행 금지)'
        ],
        EN: [
          'Merchant API prepare: buyer.name (or firstName+lastName) required — pass shop member name. Missing → BUYER_NAME_REQUIRED',
          'OMSPAY checkout: removed Customer auto-fill when name is missing (no fake name payment)'
        ],
        JP: [
          '加盟店API prepare: buyer.name（または firstName+lastName）必須 — ショップ会員名を渡す。欠落時 BUYER_NAME_REQUIRED',
          'OMSPAY決済画面: 氏名欠落時の Customer 自動入力を削除（偽氏名での決済不可）'
        ],
        CH: [
          '商户 API prepare：buyer.name（或 firstName+lastName）必填 — 传递商城会员姓名。缺省 → BUYER_NAME_REQUIRED',
          'OMSPAY 支付页：取消姓名缺失时自动填 Customer（禁止用假名支付）'
        ],
        TH: [
          'prepare API ร้าน: ต้องมี buyer.name (หรือ firstName+lastName) — ส่งชื่อสมาชิกร้าน หากขาด BUYER_NAME_REQUIRED',
          'หน้า OMSPAY: เลิกเติม Customer อัตโนมัติเมื่อไม่มีชื่อ (ห้ามชำระด้วยชื่อปลอม)'
        ]
      }
    },
    {
      version: '5.79',
      kind: 'minor',
      date: '2026-10-30',
      items: {
        KO: [
          '웹용 QR 열기: 상단 가맹명·하단 Provided by ICOPAY HTML(/url-pay-qr). 본사 URL결제설정·가맹 웹결제에서 본사따름/직접입력/미활성',
          '직접입력 시 옆 입력창. 상단 비우면 가맹점명, 하단 비우면 Provided by ICOPAY'
        ],
        EN: [
          'Web payment QR open: title (merchant name) + footer Provided by ICOPAY HTML (/url-pay-qr). HQ URL settings & merchant: Follow HQ / Direct / Off',
          'Direct input shows side field. Empty title→merchant name; empty footer→Provided by ICOPAY'
        ],
        JP: [
          'ウェブ用QR開く: 上に加盟店名・下にProvided by ICOPAYのHTML(/url-pay-qr)。本社URL設定・加盟で本社従う/直接入力/非活性',
          '直接入力は横に入力欄。上空白=加盟店名、下空白=Provided by ICOPAY'
        ],
        CH: [
          '网页支付 QR 打开：上方商户名、下方 Provided by ICOPAY 的 HTML(/url-pay-qr)。总部 URL 设置与商户：跟随总部/直接输入/停用',
          '直接输入旁有输入框。上留空=商户名；下留空=Provided by ICOPAY'
        ],
        TH: [
          'เปิด QR ชำระเว็บ: ชื่อร้านด้านบน + Provided by ICOPAY ด้านล่าง (/url-pay-qr) HQ/ร้าน: ตาม HQ/กรอกเอง/ปิด',
          'กรอกเองมีช่องข้าง ว่างบน=ชื่อร้าน ว่างล่าง=Provided by ICOPAY'
        ]
      }
    },
    {
      version: '5.78',
      kind: 'minor',
      date: '2026-10-30',
      items: {
        KO: [
          '가맹점: 웹용 QR 실효 ON이면 업체정보에서 PNG 다운로드·열기 가능(모드 생성/변경은 총본사만)',
          '가맹점 상단 메뉴: 나의정보와 로그아웃 사이 「결제QR」 — 클릭 시 QR 팝업(미리보기·열기·PNG 저장)'
        ],
        EN: [
          'Merchant: when Web payment QR is effective, download/open PNG from company info (mode change HQ-only)',
          'Merchant header: 「Payment QR」 between My profile and Log out — popup with preview·open·save PNG'
        ],
        JP: [
          '加盟店: ウェブ用QR実効ONなら加盟店情報でPNGダウンロード・開く可(モード変更は総本部のみ)',
          '加盟店上部メニュー: マイ情報とログアウトの間「決済QR」— クリックでQRポップアップ'
        ],
        CH: [
          '商户：网页支付 QR 生效时可在商户信息下载/打开 PNG（模式仅总总部可改）',
          '商户顶部菜单：我的信息与退出之间「支付 QR」— 点击弹出预览·打开·保存'
        ],
        TH: [
          'ร้าน: เมื่อ QR ชำระเว็บมีผล ดาวน์โหลด/เปิด PNG จากข้อมูลร้านได้ (เปลี่ยนโหมดได้เฉพาะ HQ)',
          'เมนูบนร้าน: 「QR ชำระเงิน」ระหว่างข้อมูลของฉันกับออกจากระบบ — คลิกแล้วป๊อปอัป QR'
        ]
      }
    },
    {
      version: '5.77',
      kind: 'minor',
      date: '2026-10-30',
      items: {
        KO: [
          '웹용 QR 안내: 「활성」=API 인라인·리다이렉트·WordPress와 무관, 웹결제 ON이면 어느 조건에서든 표시. 「자동」만 URL 전용 조건 적용'
        ],
        EN: [
          'Web payment QR help: Active=show whenever WEB checkout is ON, regardless of API inline·redirect·WordPress. Auto alone uses the URL-only rule'
        ],
        JP: [
          'ウェブ用QR案内: 「活性」=APIインライン・リダイレクト・WordPressに関係なくWEB決済ONなら表示。「自動」のみURL専用条件'
        ],
        CH: [
          '网页支付 QR 说明：「启用」=与 API 内联·重定向·WordPress 无关，网页支付开启即可显示；仅「自动」适用仅 URL 条件'
        ],
        TH: [
          'คำอธิบาย QR ชำระเว็บ: 「ใช้งาน」=แสดงเมื่อเปิดชำระ WEB โดยไม่สน API inline·redirect·WordPress 「อัตโนมัติ」เท่านั้นที่ใช้เงื่อนไข URL อย่างเดียว'
        ]
      }
    },
    {
      version: '5.76',
      kind: 'minor',
      date: '2026-10-30',
      items: {
        KO: [
          '가맹 웹결제: 「웹용 QR」(공개 /checkout) — 모드 자동/활성/비활성(총본사만 변경). 자동=URL 전용(API IN·RE·WO 미사용)일 때 표시',
          '웹용 QR PNG 미리보기·열기·저장 — 챗봇 결제 QR과 동일 UX. 공개 API GET /api/pub/url-pay/pay-qr'
        ],
        EN: [
          'Merchant WEB checkout: 「Web payment QR」(/checkout) — Auto/Active/Disabled (HQ only). Auto=show for URL-only merchants (API IN·RE·WO off)',
          'Web payment QR PNG preview·open·save — same UX as chatbot QR. Public API GET /api/pub/url-pay/pay-qr'
        ],
        JP: [
          '加盟WEB決済: 「ウェブ用QR」(/checkout) — 自動/活性/非活性(総本部のみ)。自動=URL専用(API IN・RE・WO未使用)のとき表示',
          'ウェブ用QR PNGプレビュー・開く・保存 — チャットボット決済QRと同じUX。公開API GET /api/pub/url-pay/pay-qr'
        ],
        CH: [
          '商户网页支付：「网页支付 QR」(/checkout) — 自动/启用/停用(仅总总部)。自动=仅 URL 商户(API IN·RE·WO 关闭)时显示',
          '网页支付 QR PNG 预览·打开·保存 — 与聊天机器人支付 QR 相同。公开 API GET /api/pub/url-pay/pay-qr'
        ],
        TH: [
          'ชำระ WEB ร้าน: 「QR ชำระเว็บ」(/checkout) — อัตโนมัติ/ใช้งาน/ปิด (เฉพาะ HQ) อัตโนมัติ=ร้าน URL อย่างเดียว (ปิด API IN·RE·WO)',
          'PNG QR ชำระเว็บ ดูตัวอย่าง·เปิด·บันทึก — UX เดียวกับ QR chatbot API สาธารณะ GET /api/pub/url-pay/pay-qr'
        ]
      }
    },
    {
      version: '5.75',
      kind: 'minor',
      date: '2026-10-30',
      items: {
        KO: [
          'OMSPAY 가맹 API REDIRECT: 결제 후 ICOPAY 완료화면에 머물지 않고 NOTI Result(/noti/result/omspay) → 가맹 resultUrl 사이트백',
          'URL 공개 결제는 기존처럼 ICOPAY 완료화면(다시 결제·닫기) 유지'
        ],
        EN: [
          'OMSPAY merchant API REDIRECT: after pay, site-back via NOTI Result(/noti/result/omspay) → merchant resultUrl (no stuck ICOPAY done page)',
          'Public URL pay still uses ICOPAY done screen (Pay again / Close)'
        ],
        JP: [
          'OMSPAY加盟API REDIRECT: 決済後ICOPAY完了画面に止まらず NOTI Result(/noti/result/omspay)→加盟resultUrlへサイトバック',
          '公開URL決済は従来どおりICOPAY完了画面(もう一度支払う・閉じる)'
        ],
        CH: [
          'OMSPAY 商户 API REDIRECT：支付后不停留 ICOPAY 完成页，经 NOTI Result(/noti/result/omspay)→商户 resultUrl 回跳',
          '公开 URL 支付仍用 ICOPAY 完成页（再支付/关闭）'
        ],
        TH: [
          'OMSPAY Merchant API REDIRECT: หลังชำระไม่ค้างหน้าเสร็จ ICOPAY กลับร้านผ่าน NOTI Result(/noti/result/omspay)→resultUrl',
          'ชำระ URL สาธารณะยังใช้หน้าเสร็จ ICOPAY (จ่ายอีก/ปิด)'
        ]
      }
    },
    {
      version: '5.74',
      kind: 'minor',
      date: '2026-10-30',
      items: {
        KO: [
          '가맹 API 연동 채널: 안내를「prepare 경로 허용」으로 정리(인라인·리다이렉트 라벨·카드 안내)',
          '신규 가맹 기본값: API 인라인·리다이렉트 prepare 허용 모두 사용(ON). 기존 가맹 설정값 유지'
        ],
        EN: [
          'Merchant API channels: copy clarified as「prepare path allow」(inline·redirect labels & card notice)',
          'New merchants: both API inline and redirect prepare allow default ON (existing merchants unchanged)'
        ],
        JP: [
          '加盟店API連携チャネル: 案内を「prepare経路許可」に整理(インライン・リダイレクト)',
          '新規加盟店の既定: APIインライン・リダイレクト prepare許可ともON(既存設定は維持)'
        ],
        CH: [
          '商户 API 渠道：文案改为「prepare 路径允许」（内联·重定向标签与卡片说明）',
          '新商户默认：API 内联与重定向 prepare 允许均开启（已有商户不变）'
        ],
        TH: [
          'ช่อง Merchant API: ปรับข้อความเป็น「อนุญาตเส้นทาง prepare」(ป้าย inline·redirect และคำอธิบายการ์ด)',
          'ร้านใหม่ค่าเริ่มต้น: เปิดอนุญาต prepare ทั้ง inline และ redirect (ร้านเดิมไม่เปลี่ยน)'
        ]
      }
    },
    {
      version: '5.73',
      kind: 'minor',
      date: '2026-10-30',
      items: {
        KO: [
          '거래 영수증 메일: OMSPAY·QXIPAY·ox·QBANG(QR) 승인/실패 시에도 ElementPay·JPAY 등과 동일하게 고객 결과 메일 발송',
          'NOTI 전 PG 공통 Comp-Id 조회 API: /api/middleware/notify/v1/order-lookup?order={order} (카드·QR·전 결제대행사)'
        ],
        EN: [
          'Receipt email: OMSPAY·QXIPAY·ox·QBANG(QR) now send the same customer result mail on paid/fail as ElementPay·JPAY',
          'NOTI all-PG Comp-Id lookup: /api/middleware/notify/v1/order-lookup?order={order} (card, QR, every acquirer)'
        ],
        JP: [
          '取引明細メール: OMSPAY・QXIPAY・ox・QBANG(QR)も承認/失敗時にElementPay・JPAYと同じ顧客結果メールを送信',
          'NOTI全PG共通Comp-Id照会: /api/middleware/notify/v1/order-lookup?order={order}'
        ],
        CH: [
          '交易收据邮件：OMSPAY·QXIPAY·ox·QBANG(QR) 成功/失败时与 ElementPay·JPAY 同样发送客户结果邮件',
          'NOTI 全 PG 共用 Comp-Id 查询：/api/middleware/notify/v1/order-lookup?order={order}'
        ],
        TH: [
          'อีเมลใบเสร็จ: OMSPAY·QXIPAY·ox·QBANG(QR) ส่งเมลผลให้ลูกค้าเมื่อสำเร็จ/ล้มเหลวเหมือน ElementPay·JPAY',
          'NOTI ค้น Comp-Id ร่วมทุก PG: /api/middleware/notify/v1/order-lookup?order={order}'
        ]
      }
    },
    {
      version: '5.72',
      kind: 'minor',
      date: '2026-10-30',
      items: {
        KO: [
          'OMSPAY→NOTI: 웹훅 응답에 X-Icopay-Comp-Id 강화(서명 실패 시에도 주문 역추적으로 Comp-Id 반환). 주문→Comp-Id 조회 API /api/pay/omspay/order-lookup?order={order} 추가 — NOTI 노티전송 이력 가맹명 자동 표시용'
        ],
        EN: [
          'OMSPAY→NOTI: stronger X-Icopay-Comp-Id on webhook response (still returned when signature fails if order matches). Added order→Comp-Id lookup GET /api/pay/omspay/order-lookup?order={order} for NOTI merchant name on notify logs'
        ],
        JP: [
          'OMSPAY→NOTI: ウェブフック応答のX-Icopay-Comp-Id強化(署名失敗時も注文照合でComp-Id返却)。注文→Comp-Id照会API追加 — NOTI通知履歴の加盟店名自動表示'
        ],
        CH: [
          'OMSPAY→NOTI：加强 webhook 响应 X-Icopay-Comp-Id（签名失败时若能匹配订单仍返回）。新增订单→Comp-Id 查询 API，供 NOTI 通知履历自动显示商户名'
        ],
        TH: [
          'OMSPAY→NOTI: เสริม X-Icopay-Comp-Id ในตอบ webhook (แม้ลายเซ็นผิดก็คืน Comp-Id ถ้าจับออเดอร์ได้) เพิ่ม API แปลงออเดอร์→Comp-Id ให้ NOTI โชว์ชื่อร้านในประวัติแจ้ง'
        ]
      }
    },
    {
      version: '5.71',
      kind: 'minor',
      date: '2026-10-30',
      items: {
        KO: [
          '결제통보: BACKGROUND/RESULT/MIDDLEWARE URL이 없으면 전송 생략 시 경고 로그(가맹 미등록으로 알림 누락 원인 추적)'
        ],
        EN: [
          'Payment notify: warn in logs when BACKGROUND/RESULT/MIDDLEWARE URLs are missing (helps trace skipped merchant alerts)'
        ],
        JP: [
          '決済通知: BACKGROUND/RESULT/MIDDLEWARE URL未登録で送信省略時に警告ログ'
        ],
        CH: [
          '支付通知：未配置 BACKGROUND/RESULT/MIDDLEWARE URL 而跳过发送时写警告日志'
        ],
        TH: [
          'แจ้งชำระ: บันทึกเตือนเมื่อไม่มี URL BACKGROUND/RESULT/MIDDLEWARE จึงข้ามส่ง'
        ]
      }
    },
    {
      version: '5.70',
      kind: 'minor',
      date: '2026-10-30',
      items: {
        KO: [
          'OMSPAY 결제 복귀: OMS가 return_url 쿼리를 잘라도 결과 화면으로 진입(해시·sessionStorage). 결제 후 입력 폼이 다시 열리던 오류 수정'
        ],
        EN: [
          'OMSPAY return: still shows the result screen if OMS strips return_url query (hash + sessionStorage). Fixes reopening the payment form after pay'
        ],
        JP: [
          'OMSPAY復帰: OMSがreturn_urlクエリを落としても結果画面へ(ハッシュ・sessionStorage)。決済後に入力フォームが再表示される不具合を修正'
        ],
        CH: [
          'OMSPAY 回跳：即使 OMS 去掉 return_url 查询参数也进入结果页（哈希 + sessionStorage）。修复支付后又打开输入表单'
        ],
        TH: [
          'OMSPAY กลับหลังชำระ: แม้ OMS ตัด query ของ return_url ก็เข้าหน้าผล (hash + sessionStorage) แก้บั๊กเปิดฟอร์มชำระซ้ำ'
        ]
      }
    },
    {
      version: '5.69',
      kind: 'minor',
      date: '2026-10-30',
      items: {
        KO: [
          '가맹 API RE(payUrl) 연속성: 인라인·리다이렉트 중 하나만 켜도 prepare 허용 — 운영 PG 교체 시 가맹 재연동 불필요',
          'OMSPAY: 가맹 API 세션(payUrl) 진입 시 확인 화면에 멈추지 않고 OMS 카드 결제창으로 자동 이동'
        ],
        EN: [
          'Merchant API RE continuity: prepare allowed if either inline or redirect is on — no merchant re-integration when switching operational PG',
          'OMSPAY: merchant API payUrl sessions auto-continue to the OMS card page (no stuck confirm screen)'
        ],
        JP: [
          '加盟店API RE継続性: インライン/リダイレクトのどちらかONならprepare可 — 運用PG変更時の再連携不要',
          'OMSPAY: 加盟店APIのpayUrl入場時、確認画面で止まらずOMSカード画面へ自動遷移'
        ],
        CH: [
          '商户 API RE 连续性：内联或跳转任一开启即可 prepare — 更换运营 PG 无需商户重对接',
          'OMSPAY：商户 API payUrl 进入后自动进入 OMS 卡页，不再停在确认页'
        ],
        TH: [
          'ต่อเนื่อง Merchant API แบบ RE: เปิดอินไลน์หรือรีไดเรกต์อย่างใดอย่างหนึ่งก็ prepare ได้ — เปลี่ยน PG ไม่ต้องเชื่อมร้านใหม่',
          'OMSPAY: เข้า payUrl จาก Merchant API แล้วไปหน้าบัตร OMS อัตโนมัติ ไม่ค้างหน้ายืนยัน'
        ]
      }
    },
    {
      version: '5.68',
      kind: 'minor',
      date: '2026-10-30',
      items: {
        KO: [
          '본사정책 결제라우팅「결제 실행방식·경로」에 「API 결제 금액 고정」추가(기본 사용=수정 불가). 미사용 시 가맹 API 결제창에서 금액 변경 가능. 전 PG 공통·일반 URL결제 미적용'
        ],
        EN: [
          'HQ payment routing: added 「Lock API payment amount」(default On=not editable). When Off, buyers can edit amount on merchant API checkout. Applies to all PGs; not to public URL pay'
        ],
        JP: [
          '本社決済ルーティング「決済実行方式・経路」に「API決済金額の固定」を追加(既定=変更不可)。未使用なら加盟店API決済画面で金額変更可。全PG共通・一般URL決済は対象外'
        ],
        CH: [
          '总部支付路由「支付执行方式与路径」新增「锁定 API 支付金额」(默认启用=不可改)。关闭后商户 API 支付窗可改金额。全 PG 通用，普通 URL 支付不适用'
        ],
        TH: [
          'เส้นทางชำระ HQ เพิ่ม「ล็อกยอดชำระ API」(ค่าเริ่มต้น=แก้ไม่ได้) ถ้าปิด ผู้ซื้อแก้ยอดในหน้า Merchant API ได้ ใช้ร่วมทุก PG ไม่กระทบ URL จ่ายทั่วไป'
        ]
      }
    },
    {
      version: '5.67',
      kind: 'minor',
      date: '2026-10-29',
      items: {
        KO: [
          'OMSPAY 「요청」대기 건: 기본 30분 경과 후 OMS 조회·미완료면 실패(99)로 확정하고 가맹 실패 통보(웹훅 없이 고착되던 문제 해소)'
        ],
        EN: [
          'OMSPAY pending (request) rows: after 30 minutes by default, OMS is checked; if still unpaid they become failed (99) and the merchant gets a failure notify'
        ],
        JP: [
          'OMSPAY「リクエスト」待機: 既定30分後にOMS照会し未完了なら失敗(99)確定・加盟店へ失敗通知'
        ],
        CH: [
          'OMSPAY「请求」等待单：默认 30 分钟后查询 OMS，未完成则定为失败(99)并向商户发送失败通知'
        ],
        TH: [
          'รายการ OMSPAY สถานะคำขอ: หลัง 30 นาที (ค่าเริ่มต้น) ตรวจ OMS ถ้ายังไม่สำเร็จเป็นล้มเหลว(99) และแจ้งร้าน'
        ]
      }
    },
    {
      version: '5.66',
      kind: 'minor',
      date: '2026-10-29',
      items: {
        KO: [
          'OMSPAY 결제내역에 구매자 위치(국가·도시)·단말기(PC/모바일) 적재',
          'OMSPAY prepare: API 인라인 또는 리다이렉트 연동 중 하나만 사용이면 허용(리다이렉트 전환 시 인라인만 검사하던 오류 수정)'
        ],
        EN: [
          'OMSPAY payment history now stores payer location (country/city) and device (PC/mobile)',
          'OMSPAY prepare allows either API inline or redirect channel (fixes redirect-only merchants blocked by the inline-only check)'
        ],
        JP: [
          'OMSPAY決済履歴に購入者の位置(国・都市)・端末(PC/モバイル)を記録',
          'OMSPAY prepare: APIインラインまたはリダイレクトのいずれかが使用なら許可'
        ],
        CH: [
          'OMSPAY 支付明细记录购买人位置（国家/城市）与终端（PC/手机）',
          'OMSPAY prepare：API 内联或跳转任一开启即可（修复仅检查内联导致跳转商户被拒）'
        ],
        TH: [
          'ประวัติ OMSPAY บันทึกตำแหน่งผู้ซื้อ (ประเทศ/เมือง) และอุปกรณ์ (PC/มือถือ)',
          'OMSPAY prepare: อนุญาตถ้าเปิดอินไลน์หรือรีไดเรกต์อย่างใดอย่างหนึ่ง'
        ]
      }
    },
    {
      version: '5.65',
      kind: 'minor',
      date: '2026-10-29',
      items: {
        KO: [
          '크립토 사용 저장 시 결제수단을 CRYPTO 단독으로 강제하던 오류 수정(BOTH) — 카드/OMSPAY 가맹이 수수료관리 FIAT에서 사라지지 않음',
          '수수료관리 FIAT: 운영 WEB 카드 PG가 있으면 크립토 사용 중이어도 목록에 표시·슬롯 복구'
        ],
        EN: [
          'Saving crypto use no longer forces checkout means to CRYPTO-only (uses BOTH) so card/OMSPAY merchants stay on the FIAT commission list',
          'Commission FIAT: merchants with an operational WEB card PG stay listed even when crypto is on; FIAT slot is restored'
        ],
        JP: [
          'クリプト使用保存時に決済手段をCRYPTO単独へ強制していた不具合を修正(BOTH) — カード/OMSPAY加盟が手数料管理FIATから消えない',
          '手数料管理FIAT: 運用WEBカードPGがあればクリプト使用中でも一覧表示・スロット復旧'
        ],
        CH: [
          '保存加密货币使用时不再强制支付手段为仅 CRYPTO（改为 BOTH），卡/OMSPAY 商户不会从手续费管理 FIAT 消失',
          '手续费管理 FIAT：只要有运营中的 WEB 卡 PG，即使开启加密货币也显示并恢复槽位'
        ],
        TH: [
          'บันทึกการใช้คริปโตจะไม่บังคับเป็น CRYPTO อย่างเดียวแล้ว (ใช้ BOTH) — ร้านบัตร/OMSPAY ไม่หายจากแท็บ FIAT',
          'จัดการค่าธรรมเนียม FIAT: มี PG บัตร WEB ที่ใช้งานอยู่แล้วยังแสดงแม้เปิดคริปโต และกู้ช่อง FIAT'
        ]
      }
    },
    {
      version: '5.64',
      kind: 'minor',
      date: '2026-10-29',
      items: {
        KO: [
          '수수료관리 FIAT: 크립토전용이 아닌 가맹(카드/OMSPAY 등)이 fiatCommissionSlotYn=N 잔존으로 목록에서 빠지던 오류 수정·슬롯 자동 복구',
          '수수료관리: 총판·지사 등 조직 선택 후에도 업체코드·업체명으로 가맹을 검색할 수 있게 수정'
        ],
        EN: [
          'Commission FIAT list: merchants that are not crypto-only (card/OMSPAY etc.) no longer disappear due to a stuck fiatCommissionSlotYn=N; the slot is restored automatically',
          'Commission search: merchant code/name still match when an ancestor org type (distributor etc.) is selected'
        ],
        JP: [
          '手数料管理FIAT: クリプト専用でない加盟(カード/OMSPAY等)が fiatCommissionSlotYn=N 残留で一覧から消える不具合を修正・スロット自動復旧',
          '手数料管理: 総販・支社など組織選択後も加盟コード・名称で検索可能'
        ],
        CH: [
          '手续费管理 FIAT：非加密专用商户（卡/OMSPAY 等）不再因残留 fiatCommissionSlotYn=N 从列表消失，并自动恢复槽位',
          '手续费管理：选择总代/分公司等组织后仍可用商户代码/名称搜索'
        ],
        TH: [
          'จัดการค่าธรรมเนียม FIAT: ร้านที่ไม่ใช่คริปโตอย่างเดียว (บัตร/OMSPAY ฯลฯ) จะไม่หายจากรายการเพราะ fiatCommissionSlotYn=N ค้าง และกู้ช่องอัตโนมัติ',
          'ค้นหาค่าธรรมเนียม: เลือกองค์กรระดับตัวแทนฯ แล้วยังค้นด้วยรหัส/ชื่อร้านได้'
        ]
      }
    },
    {
      version: '5.63',
      kind: 'minor',
      date: '2026-10-29',
      items: {
        KO: [
          'OMSPAY URL 리다이렉트 결제: 복귀 시 done·주문번호가 유지되고 「결제 완료」결과 화면이 표시됩니다(/checkout forward 쿼리 유실·입력창 재노출 수정)'
        ],
        EN: [
          'OMSPAY URL redirect: return keeps done/orderNo and shows a Payment complete result (fixes /checkout forward dropping query and reopening the form)'
        ],
        JP: [
          'OMSPAY URLリダイレクト: 復帰時にdone・注文番号を保持し「決済完了」画面を表示(/checkout forwardのクエリ欠落・入力再表示を修正)'
        ],
        CH: [
          'OMSPAY URL 跳转支付：回跳保留 done/订单号并显示「支付完成」结果页（修复 /checkout 转发丢参导致再次出现输入页）'
        ],
        TH: [
          'OMSPAY URL redirect: คืนค่า done/เลขคำสั่งซื้อและแสดงหน้า「ชำระเงินสำเร็จ」(แก้ forward /checkout ที่ตัด query แล้วเปิดฟอร์มใหม่)'
        ]
      }
    },
    {
      version: '5.62',
      kind: 'minor',
      date: '2026-10-29',
      items: {
        KO: [
          '업체관리 「대행」열: 가맹에 결제대행사를 여러 개 등록해도 운영(사용) 체크된 결제대행사만 표시합니다'
        ],
        EN: [
          'Merchant list 「Agency」 column: only operational (in-use) PG bindings are shown, even if several PGs are registered'
        ],
        JP: [
          '加盟一覧「代行」列: 複数の決済代行を登録していても運用(使用)チェックされたものだけ表示'
        ],
        CH: [
          '商户列表「代行」列：即使登记了多个收单方，也只显示已勾选运营(使用)的收单方'
        ],
        TH: [
          'คอลัมน์「대행」ในรายการร้าน: แม้ผูก PG หลายตัว จะโชว์เฉพาะที่ติ๊กใช้งาน (operational) เท่านั้น'
        ]
      }
    },
    {
      version: '5.61',
      kind: 'minor',
      date: '2026-10-29',
      items: {
        KO: [
          '노티 생성 시 동일 가맹에 ElementPay(EPS)·OMSPAY 등 고정 입구 PG를 여러 개 등록할 수 있습니다. 「동일 가맹 ID가 다른 설정으로 이미 존재」충돌을 해소합니다'
        ],
        EN: [
          'NOTI provision allows multiple fixed-ingress PGs on one merchant (e.g. ElementPay/EPS + OMSPAY). Removes the “merchant ID already exists with different settings” conflict'
        ],
        JP: [
          '同一加盟に ElementPay(EPS)・OMSPAY など固定入口PGを複数登録可能。「同一加盟IDが別設定で既に存在」衝突を解消'
        ],
        CH: [
          '同一商户可注册多个固定入口 PG（如 ElementPay/EPS + OMSPAY）。消除「同一商户 ID 已以不同设置存在」冲突'
        ],
        TH: [
          'ลงทะเบียน NOTI หลาย PG แบบ ingress คงที่บนร้านเดียวได้ (เช่น ElementPay/EPS + OMSPAY) แก้ข้อความชนกันว่ามี merchant ID อยู่แล้วด้วยการตั้งค่าอื่น'
        ]
      }
    },
    {
      version: '5.60',
      kind: 'minor',
      date: '2026-10-29',
      items: {
        KO: [
          '가맹 「수신통보 URL」카드를 결제대행사·크립토·QR(QBANG/PayPay)별로 Webhook·Result·연동상태를 표로 표시합니다. 멀티 PG(예: EPS+OMSPay)에서도 입구가 한 칸에 덮이지 않고 각각 보입니다'
        ],
        EN: [
          'Merchant inbound-notify card lists Webhook/Result/status per PG, crypto, and QR (QBANG/PayPay). Multi-PG (e.g. EPS+OMSPay) no longer collapses into one overwritten field'
        ],
        JP: [
          '加盟「受信通知URL」を決済代行・クリプト・QR(QBANG/PayPay)別にWebhook・Result・状態の表で表示。マルチPGでも1欄上書きになりません'
        ],
        CH: [
          '商户「接收通知 URL」按收单方、加密、QR(QBANG/PayPay)分行列出 Webhook/Result/状态。多 PG 不再被单栏覆盖'
        ],
        TH: [
          'การ์ด URL แจ้งรับของร้านแสดง Webhook/Result/สถานะแยกตาม PG คริปโต และ QR (QBANG/PayPay) หลาย PG จะไม่ถูกทับช่องเดียว'
        ]
      }
    },
    {
      version: '5.59',
      kind: 'minor',
      date: '2026-10-29',
      items: {
        KO: [
          'QR결제설정에 사용유무(본사설정 따름/사용/미사용)·안내문구(본사설정 따름/활성/비활성)를 추가합니다. 실효 QR은 사용=Y(또는 본사 기본 Y)이고 운영 WEB QR 바인딩이 있을 때만 /checkout-qr·통합수단에 노출됩니다'
        ],
        EN: [
          'QR settings add use (Follow HQ / Use / Unused) and notice (Follow HQ / Active / Disabled). Effective QR shows on /checkout-qr and unified means only when Use=Y (or HQ default Y) and an operational WEB QR binding exists'
        ],
        JP: [
          'QR決済設定に利用有無(本社設定に従う/使用/未使用)・案内(本社設定に従う/活性/非活性)を追加。実効QRは使用=Y(または本社既定Y)かつ運用WEB QRがある場合のみ/checkout-qr・統合手段に表示'
        ],
        CH: [
          'QR 支付设置新增使用(跟随总部/使用/未使用)与提示(跟随总部/启用/停用)。实际 QR 仅在使用=Y(或总部默认 Y)且有运营 WEB QR 绑定时出现在 /checkout-qr 与整合手段'
        ],
        TH: [
          'ตั้งค่า QR เพิ่มการใช้ (ตาม HQ/ใช้/ไม่ใช้) และข้อความ (ตาม HQ/เปิด/ปิด) QR จริงโชว์ใน /checkout-qr และช่องทางรวมเมื่อใช้=Y (หรือ HQ=Y) และมีผูก WEB QR'
        ]
      }
    },
    {
      version: '5.58',
      kind: 'minor',
      date: '2026-10-29',
      items: {
        KO: [
          '가맹 「QR결제설정」카드를 크립토설정 위에 노란색으로 분리하고, 결제 URL(/checkout)·QR(/checkout-qr)·크립토(/checkout-crypto)·통합(/checkout-all) 경로를 서로 다르게 표시합니다'
        ],
        EN: [
          'Merchant QR settings card (yellow) sits above crypto; payment URLs are distinct: /checkout, /checkout-qr, /checkout-crypto, /checkout-all'
        ],
        JP: [
          '加盟店「QR決済設定」カードをクリプトの上に黄色で分離し、/checkout・/checkout-qr・/checkout-crypto・/checkout-all を別URLで表示'
        ],
        CH: [
          '商户「QR支付设置」黄卡置于加密上方；支付 URL 分别为 /checkout、/checkout-qr、/checkout-crypto、/checkout-all'
        ],
        TH: [
          'การ์ดตั้งค่า QR (เหลือง) อยู่เหนือคริปโต และแยก URL เป็น /checkout · /checkout-qr · /checkout-crypto · /checkout-all'
        ]
      }
    },
    {
      version: '5.57',
      kind: 'minor',
      date: '2026-10-29',
      items: {
        KO: [
          '카드·QR·크립토를 CRYPTO와 같은 방식으로 구성합니다. 가맹 결제대행사 QR에 QBANG 선택, /checkout-qr 전용 URL, 카드·QR·크립토 2개 이상이면 /checkout-all, QR 수수료 채널(FIAT·CRYPTO와 분리)을 안내합니다'
        ],
        EN: [
          'Card/QR/crypto checkout mirrors the CRYPTO pattern: QBANG in merchant PG QR scope, /checkout-qr dedicated URL, /checkout-all when two or more means are on, and QR fee channel separate from FIAT/CRYPTO'
        ],
        JP: [
          'カード・QR・クリプトをCRYPTO同様に構成。加盟店決済代行のQRにQBANG、専用/checkout-qr、手段2つ以上で/checkout-all、QR手数料チャネルをFIAT・CRYPTOと分離'
        ],
        CH: [
          '银行卡/二维码/加密按 CRYPTO 方式配置：商户收单 QR 可选 QBANG、专用 /checkout-qr、两种及以上手段时 /checkout-all，QR 手续费通道与 FIAT/CRYPTO 分离'
        ],
        TH: [
          'จัดบัตร/QR/คริปโตแบบ CRYPTO: เลือก QBANG ใน QR ของร้าน, URL /checkout-qr, /checkout-all เมื่อมีอย่างน้อย 2 ช่องทาง, ค่าธรรมเนียม QR แยกจาก FIAT/CRYPTO'
        ]
      }
    },
    {
      version: '5.56',
      kind: 'minor',
      date: '2026-10-29',
      items: {
        KO: [
          'QBANG(큐뱅) QR을 ILK와 분리된 결제대행사로 연동합니다. 가맹에 카드+QBANG QR 동시 바인딩 시 /checkout-all 수단 선택에 QR이 보이며, QR 표시·폴링 승인·가맹 통보·NOTI 노티거래내역 QBANG 탭을 지원합니다'
        ],
        EN: [
          'QBANG (Qbank) QR is integrated as a PG separate from ILK. With card+QBANG QR bindings, /checkout-all shows QR; supports QR display, poll approval, merchant notify, and NOTI QBANG tab'
        ],
        JP: [
          'QBANG（キューバン）QRをILKと別の決済代行として連携。カード+QBANG QR同時バインド時、/checkout-allにQRが表示され、表示・ポーリング承認・加盟店通知・NOTIのQBANGタブに対応'
        ],
        CH: [
          'QBANG（Qbank）二维码作为独立于 ILK 的收单方接入。绑定银行卡+QBANG 二维码时，/checkout-all 显示二维码，支持展示、轮询确认、商户通知及 NOTI QBANG 页签'
        ],
        TH: [
          'เชื่อม QBANG (คิวแบงก์) QR เป็น PG แยกจาก ILK เมื่อผูกบัตร+QBANG QR จะเห็น QR ใน /checkout-all รองรับแสดง QR โพลอนุมัติ แจ้งร้านค้า และแท็บ QBANG ใน NOTI'
        ]
      }
    },
    {
      version: '5.55',
      kind: 'minor',
      date: '2026-10-29',
      items: {
        KO: [
          'OMSPAY URL 결제는 성명 한 칸을 유지합니다(이름·성 분리 없음). 성명은 결제내역 고객명용이며, 다음 카드 화면에서 카드 명의를 다시 입력한다는 안내를 5개국어로 표시합니다'
        ],
        EN: [
          'OMSPAY URL checkout keeps a single Name field (no first/last split). The name is for payment-history customer display; a 5-language note explains that the name on the card is entered again on the next screen'
        ],
        JP: [
          'OMSPAY URL決済は氏名1欄のまま（名・姓の分割なし）。氏名は決済履歴の顧客表示用で、次のカード画面でカード名義を再入力する旨を5言語で案内します'
        ],
        CH: [
          'OMSPAY URL 支付保持单栏姓名（不拆名/姓）。姓名用于支付明细客户栏，并以五语提示下一屏需再输入卡面姓名'
        ],
        TH: [
          'ชำระ URL ของ OMSPAY คงช่องชื่อเดียว (ไม่แยกชื่อ/นามสกุล) ชื่อสำหรับคอลัมน์ลูกค้าในประวัติ และมีข้อความ 5 ภาษาว่าในหน้าถัดไปต้องกรอกชื่อบนบัตรอีกครั้ง'
        ]
      }
    },
    {
      version: '5.54',
      kind: 'minor',
      date: '2026-10-29',
      items: {
        KO: [
          'URL 결제창 DP(표시통화·예상청구)는 지금 운영 PG가 DISPLAY/BLIND일 때만 켭니다. 일반형 OMSPAY인데 다른 PG(DP) 때문에 DP UI가 나오던 문제와, OMSPAY 창에서 비활성인데도 표시통화 행이 보이던 문제를 수정했습니다. 성명 라벨을 짧게 통일합니다'
        ],
        EN: [
          'URL checkout DP (display currency / estimated charge) turns on only when the operational PG is DISPLAY/BLIND. Fixes STANDARD OMSPAY still showing DP UI due to another DP PG, and FX rows remaining visible when DP is off. Shortens the name field label'
        ],
        JP: [
          'URL決済のDP（表示通貨・請求見込み）は運用PGがDISPLAY/BLINDのときだけ有効です。一般型OMSPAYなのに他PG(DP)でDP UIが出る問題と、無効なのに表示通貨行が見える問題を修正。氏名ラベルを短く統一しました'
        ],
        CH: [
          'URL 支付的 DP（展示货币/预计扣款）仅在运营 PG 为 DISPLAY/BLIND 时开启。修复标准型 OMSPAY 因其他 DP PG 仍显示 DP UI、以及关闭后仍显示展示货币行的问题；姓名标签改为简短'
        ],
        TH: [
          'DP ในหน้าชำระ URL (สกุลแสดง/ยอดโดยประมาณ) เปิดเฉพาะเมื่อ PG ปฏิบัติการเป็น DISPLAY/BLIND แก้ OMSPAY แบบมาตรฐานแล้วยังโชว์ DP จาก PG อื่น และแถวสกุลแสดงที่ยังโผล่เมื่อปิด พร้อมย่อป้ายชื่อ'
        ]
      }
    },
    {
      version: '5.53',
      kind: 'minor',
      date: '2026-10-29',
      items: {
        KO: [
          'OMSPAY URL 결제를 기존 URL 인라인과 동일 UI(카드 입력 제외)로 통일합니다. 웹결제 사용·대표 기본상품·헤더/언어/구매자 이메일·전화 등 설정값을 그대로 적용하고, 결제하기 시 OMS 호스티드 창으로 이동합니다'
        ],
        EN: [
          'OMSPAY URL checkout uses the same URL-inline UI (no card fields). Web-payment on/off, default product, header/lang/buyer email·phone settings apply; Pay opens the OMS hosted page'
        ],
        JP: [
          'OMSPAY URL決済を既存URLインラインと同じUI（カード入力なし）に統一。ウェブ決済ON/OFF・代表基本商品・ヘッダー/言語/購入者メール・電話などの設定を適用し、支払うでOMSホスト画面へ進みます'
        ],
        CH: [
          'OMSPAY URL 支付与现有 URL 内联 UI 统一（无卡输入）。沿用网页支付开关、代表默认商品、页眉/语言/购买人邮箱电话等设置；点付款进入 OMS 托管页'
        ],
        TH: [
          'ชำระ URL ของ OMSPAY ใช้ UI แบบอินไลน์ URL เดิม (ไม่มีช่องบัตร) ใช้การตั้งค่าเว็บชำระ/สินค้าเริ่มต้น/หัว/ภาษา/อีเมลโทรผู้ซื้อ และกดชำระเพื่อไปหน้า OMS'
        ]
      }
    },
    {
      version: '5.52',
      kind: 'minor',
      date: '2026-10-29',
      items: {
        KO: [
          '노티 생성 이력 수정에서 PG(ElementPay→OMSPAY 등)를 변경할 수 있습니다. 저장 시 NOTI 가맹·고정 Callback/Result 입구가 해당 PG로 맞춰지고, ElementPay 수정 시 입구 URL이 비던 문제도 함께 고칩니다'
        ],
        EN: [
          'Notification provision edit can change PG (e.g. ElementPay→OMSPAY). Save re-aligns the NOTI merchant and fixed Callback/Result ingress; also fixes ElementPay edits clearing ingress URLs'
        ],
        JP: [
          'ノティ作成履歴の修正でPG（ElementPay→OMSPAY等）を変更できます。保存時にNOTI加盟・固定Callback/Result入口を合わせ、ElementPay修正で入口URLが空になる問題も修正します'
        ],
        CH: [
          '通知创建履历修改可更改 PG（如 ElementPay→OMSPAY）。保存时对齐 NOTI 商户与固定 Callback/Result 入口，并修复 ElementPay 修改后入口 URL 被清空的问题'
        ],
        TH: [
          'แก้ประวัติสร้างแจ้งแล้วเปลี่ยน PG ได้ (เช่น ElementPay→OMSPAY) บันทึกแล้วจัด NOTI ร้านและ Callback/Result คงที่ให้ตรง PG และแก้กรณีแก้ ElementPay แล้ว URL ว่าง'
        ]
      }
    },
    {
      version: '5.51',
      kind: 'minor',
      date: '2026-10-29',
      items: {
        KO: [
          '관리자 화면에서 브라우저 뒤로·앞으로 가 메뉴·허브 탭 이동을 따라가도록 History API를 연동합니다. 권한은 기존처럼 세션·메뉴 권한으로 검사하며, 히스토리만으로 권한이 생기지 않습니다'
        ],
        EN: [
          'Admin browser Back/Forward now follows menu and hub-tab navigation via the History API. Access still requires session and menu permissions; history alone does not grant access'
        ],
        JP: [
          '管理画面のブラウザ戻る・進むがメニュー／ハブタブ移動に追従するよう History API を連携しました。権限は従来どおりセッション・メニュー権限で検査し、履歴だけでは権限は付きません'
        ],
        CH: [
          '管理端浏览器后退/前进现随菜单与枢纽页签切换（History API）。权限仍按会话与菜单权限校验，仅历史记录不会赋予权限'
        ],
        TH: [
          'ปุ่มย้อนกลับ/ไปข้างหน้าของเบราว์เซอร์ในหน้าแอดมินติดตามการสลับเมนูและแท็บฮับผ่าน History API สิทธิ์ยังตรวจจากเซสชันและเมนู ประวัติอย่างเดียวไม่ให้สิทธิ์'
        ]
      }
    },
    {
      version: '5.50',
      kind: 'minor',
      date: '2026-10-28',
      items: {
        KO: [
          '결제대행사 OMSPAY(Waylar OMS)를 통합 리다이렉트(HPP)로 연동합니다. 가맹 API는 ICOPAY 그대로이며, 웹훅은 NOTI /noti/omspay 경유·거래내역 탭 OMSPAY입니다. 환불 API는 없습니다'
        ],
        EN: [
          'Adds OMSPAY (Waylar OMS) as an integrated redirect (HPP) gateway. Merchants keep the ICOPAY API; webhooks go through NOTI /noti/omspay with an OMSPAY transaction tab. No refund API'
        ],
        JP: [
          '決済代行 OMSPAY（Waylar OMS）を統合リダイレクト（HPP）で接続します。加盟 API は ICOPAY のまま、Webhook は NOTI /noti/omspay 経由・取引履歴タブ OMSPAY です。返金 API はありません'
        ],
        CH: [
          '新增支付机构 OMSPAY（Waylar OMS）统一跳转（HPP）对接。商户仍用 ICOPAY API，Webhook 经 NOTI /noti/omspay，交易明细页签为 OMSPAY。无退款 API'
        ],
        TH: [
          'เพิ่ม OMSPAY (Waylar OMS) เป็นเกตเวย์รีไดเรกต์ (HPP) รวม ร้านยังใช้ API ของ ICOPAY เว็บฮุคผ่าน NOTI /noti/omspay และแท็บประวัติ OMSPAY ไม่มี API คืนเงิน'
        ]
      }
    },
    {
      version: '5.49',
      kind: 'minor',
      date: '2026-10-28',
      items: {
        KO: [
          'NOTI 노티거래내역·로그분석 PG 탭에 QXIPAY(및 ILK)를 추가하고, 웹훅 수신 건이 해당 PG로만 분류·적재되도록 합니다. 신규 결제대행사 연동 시 NOTI 거래내역 반영을 필수 규율로 고정합니다'
        ],
        EN: [
          'Adds QXIPAY (and ILK) to NOTI transaction/log PG tabs and classifies webhook rows under that PG. Making NOTI transaction-history coverage a mandatory checklist item whenever a new acquirer is added'
        ],
        JP: [
          'NOTI の取引履歴・ログ分析 PG タブに QXIPAY（および ILK）を追加し、Webhook 受信を当該 PG のみに分類します。新規決済代行追加時は NOTI 取引履歴反映を必須規律とします'
        ],
        CH: [
          '在 NOTI 交易明细/日志分析的 PG 页签中加入 QXIPAY（及 ILK），并将 Webhook 记录归入对应 PG。新增支付机构时必须同步 NOTI 交易明细列为强制规则'
        ],
        TH: [
          'เพิ่ม QXIPAY (และ ILK) ในแท็บ PG ของประวัติธุรกรรม/บันทึก NOTI และจัดประเภทเว็บฮุคตาม PG นั้น บังคับให้เพิ่มประวัติธุรกรรม NOTI ทุกครั้งที่เพิ่มผู้รับชำระใหม่'
        ]
      }
    },
    {
      version: '5.48',
      kind: 'minor',
      date: '2026-10-28',
      items: {
        KO: [
          '결제대행사 QXIPAY를 통합 인라인(카드 토큰·차지·3DS)으로 연동합니다. 가맹 API는 ICOPAY 그대로이며, 웹훅은 NOTI /noti/qxipay 경유입니다'
        ],
        EN: [
          'Adds QXIPAY as an integrated inline gateway (card token, charge, 3DS). Merchants keep the ICOPAY API; webhooks go through NOTI /noti/qxipay'
        ],
        JP: [
          '決済代行 QXIPAY を統合インライン（カードトークン・チャージ・3DS）で接続します。加盟 API は ICOPAY のまま、Webhook は NOTI /noti/qxipay 経由です'
        ],
        CH: [
          '新增支付机构 QXIPAY 的统一内联对接（卡令牌、扣款、3DS）。商户仍用 ICOPAY API，Webhook 经 NOTI /noti/qxipay'
        ],
        TH: [
          'เพิ่ม QXIPAY เป็นเกตเวย์แบบอินไลน์รวม (โทเคนบัตร/ชาร์จ/3DS) ร้านยังใช้ API ของ ICOPAY และเว็บฮุคผ่าน NOTI /noti/qxipay'
        ]
      }
    },
    {
      version: '5.47',
      kind: 'minor',
      date: '2026-10-27',
      items: {
        KO: [
          '담당자(보조) 메뉴 기본 권한 저장 시, 태블릿 미노출 메뉴의 「접근불가」표시가 데스크톱 권한을 덮어쓰지 않도록 수정합니다. 총본사 Manager 검수관리(통합체크·결제개요·대행수수료)가 다시 보이도록 권한을 복구합니다'
        ],
        EN: [
          'Saving Assistant menu defaults no longer lets tablet-hidden “Access denied” cells overwrite desktop permissions. Headquarters Manager Inspection menus (Integrated check, Payment overview, Agency commission) are restored'
        ],
        JP: [
          '担当者メニュー基本権限の保存時、タブレット非表示メニューの「アクセス不可」表示がデスクトップ権限を上書きしないよう修正。総本社 Manager の検収管理（統合チェック・決済概要・代行手数料）を復元します'
        ],
        CH: [
          '保存担当者菜单默认权限时，平板未露出菜单的「不可访问」显示不再覆盖桌面权限。已恢复总本部 Manager 的检核管理（综合核对、支付概览、代理手续费）'
        ],
        TH: [
          'เมื่อบันทึกสิทธิ์เมนูผู้ช่วย ค่า「เข้าถึงไม่ได้」ของเมนูที่ไม่โชว์ในแท็บเล็ตจะไม่ทับสิทธิ์เดสก์ท็อปอีก และกู้สิทธิ์เมนูตรวจทานของ Manager สำนักงานใหญ่ (ตรวจรวม/ภาพรวมชำระ/ค่าธรรมเนียมตัวแทน)'
        ]
      }
    },
    {
      version: '5.46',
      kind: 'minor',
      date: '2026-10-27',
      items: {
        KO: [
          '정산실행·정산배포·정산대기 목록의 「결제액」열 이름을 「순매출」(승인−취소)로 바꿉니다'
        ],
        EN: [
          'On Run / Distribute / Hold settlement lists, the “Payment amount” column is renamed to “Net sales” (approved − cancelled)'
        ],
        JP: [
          '精算実行・配布・待機一覧の「決済額」列名を「純売上」（承認−取消）に変更します'
        ],
        CH: [
          '结算执行/发放/等待列表的「支付额」列名改为「净销售额」（授权−取消）'
        ],
        TH: [
          'ในรายการรัน/แจกจ่าย/รอชำระบัญชี เปลี่ยนชื่อคอลัมน์「ยอดชำระ」เป็น「ยอดขายสุทธิ」(อนุมัติ−ยกเลิก)'
        ]
      }
    },
    {
      version: '5.45',
      kind: 'minor',
      date: '2026-10-27',
      items: {
        KO: [
          'ILK(PayPay QR 포함) Back Noti를 ChillPay·EP와 같이 NOTI(/noti/ilk) 경유로 맞춥니다. 기존 가맹 Callback은 Comp-Id로 동일 통보'
        ],
        EN: [
          'ILK Back Noti (including PayPay QR) goes through NOTI (/noti/ilk) like ChillPay and EP; merchant Callback stays the same via Comp-Id'
        ],
        JP: [
          'ILK（PayPay QR 含む）Back Noti を ChillPay・EP と同じく NOTI（/noti/ilk）経由に揃え、加盟 Callback は Comp-Id で同一通報'
        ],
        CH: [
          'ILK（含 PayPay QR）Back Noti 与 ChillPay、EP 一样经 NOTI（/noti/ilk）；商户 Callback 仍按 Comp-Id 同一通告'
        ],
        TH: [
          'ILK Back Noti (รวม PayPay QR) ผ่าน NOTI (/noti/ilk) แบบ ChillPay/EP และ Callback ร้านเดิมด้วย Comp-Id'
        ]
      }
    },
    {
      version: '5.44',
      kind: 'minor',
      date: '2026-10-27',
      items: {
        KO: [
          'ElementPay 웹훅: NOTI가 넘긴 출구 IP(X-ElementPay-Source-Ip)를 ICOPAY에서 감사·기록합니다(1차 거절은 NOTI 화이트리스트)'
        ],
        EN: [
          'ElementPay webhooks: ICOPAY audits and records the egress IP from NOTI (X-ElementPay-Source-Ip); NOTI still does the primary allowlist'
        ],
        JP: [
          'ElementPay Webhook：NOTI が渡す出元 IP（X-ElementPay-Source-Ip）を ICOPAY で監査・記録します（一次拒否は NOTI ホワイトリスト）'
        ],
        CH: [
          'ElementPay Webhook：ICOPAY 审计并记录 NOTI 传来的出口 IP（X-ElementPay-Source-Ip）；第一道白名单仍由 NOTI 负责'
        ],
        TH: [
          'Webhook ElementPay: ICOPAY ตรวจสอบและบันทึก IP ขาออกจาก NOTI (X-ElementPay-Source-Ip) โดย NOTI ยังทำ allowlist ชั้นแรก'
        ]
      }
    },
    {
      version: '5.43',
      kind: 'minor',
      date: '2026-10-27',
      items: {
        KO: ['카드와 크립토를 같이 쓰는 가맹은 FIAT 수수료 슬롯을 다시 켜서, 수수료관리 FIAT 탭에 표시되게 합니다'],
        EN: ['Merchants that use both card and crypto keep the FIAT fee slot on, so they appear on the FIAT commission tab'],
        JP: ['カードとクリプトを併用する加盟店は FIAT 手数料スロットを再度有効にし、手数料管理の FIAT タブに表示します'],
        CH: ['同时使用银行卡与加密货币的商户会重新开启 FIAT 手续费槽，并显示在手续费管理的 FIAT 页签'],
        TH: ['ร้านที่ใช้ทั้งบัตรและคริปโตจะเปิดช่องค่าธรรมเนียม FIAT อีกครั้ง เพื่อให้แสดงในแท็บ FIAT ของจัดการค่าธรรมเนียม']
      }
    },
    {
      version: '5.42',
      kind: 'minor',
      date: '2026-10-26',
      items: {
        KO: ['가맹 결제대행사 설정 표의 QR 열 이름을 QR로 줄이고, 표가 카드 너비 안에 들어가게 맞춥니다'],
        EN: ['On the merchant payment-agency table, the QR column is labeled QR and the table stays inside the card'],
        JP: ['加盟店の決済代行設定表で QR 列名を QR にし、表をカード幅の中に収めます'],
        CH: ['商户支付机构设置表的 QR 列名改为 QR，表格收在卡片宽度内'],
        TH: ['ตารางตั้งค่าผู้ให้บริการชำระเงินของร้าน เปลี่ยนชื่อคอลัมน์ QR เป็น QR และให้ตารางอยู่ในการ์ด']
      }
    },
    {
      version: '5.41',
      kind: 'minor',
      date: '2026-10-26',
      items: {
        KO: [
          '같은 가맹에서 카드 승인은 FIAT 수수료정책, QR 승인은 QR 수수료정책, 크립토 확정 입금은 CRYPTO 수수료정책을 따릅니다. QR 정책을 고르기 전에는 카드 수수료와 같게 계산됩니다. 수수료관리·기본 수수료·일별/수수료 채널에 QR가 추가됩니다'
        ],
        EN: [
          'On one merchant, card approvals use the FIAT fee policy, QR approvals use the QR fee policy, and confirmed crypto deposits use the CRYPTO fee policy. Until a QR policy is chosen, QR is charged like the card fee. Fee management, default fees, and daily/fee channel filters include QR'
        ],
        JP: [
          '同一加盟店で、カード承認は FIAT 手数料政策、QR 承認は QR 手数料政策、クリプト確定入金は CRYPTO 手数料政策に従います。QR 政策を選ぶまではカード手数料と同じ計算です。手数料管理・基本手数料・日次/手数料チャネルに QR を追加しました'
        ],
        CH: [
          '同一商户中，银行卡批准使用 FIAT 手续费政策，QR 批准使用 QR 手续费政策，加密货币确认入账使用 CRYPTO 手续费政策。选定 QR 政策前，按卡手续费计算。手续费管理、默认手续费和日别/手续费渠道增加了 QR'
        ],
        TH: [
          'ร้านเดียวกัน การอนุมัติบัตรใช้นโยบาย FIAT การอนุมัติ QR ใช้นโยบาย QR และการฝากคริปโตที่ยืนยันแล้วใช้นโยบาย CRYPTO ก่อนเลือกนโยบาย QR จะคิดเท่ากับค่าธรรมเนียมบัตร เพิ่ม QR ในจัดการค่าธรรมเนียม ค่าธรรมเนียมเริ่มต้น และช่องรายวัน/ค่าธรรมเนียม'
        ]
      }
    },
    {
      version: '5.40',
      kind: 'minor',
      date: '2026-10-26',
      items: {
        KO: [
          'QR 결제(PayPay)는 기존 ILK 주문·승인·노티(/ILK)와 같은 구조로 연결됩니다. 통합 결제에서 카드·QR·크립토를 함께 고를 수 있습니다. 노티 생성의 ILK는 슬롯 없이 Webhook=/noti/ilk, Result=/noti/result/ilk 입니다. 카드 가맹에 QR 행을 추가하면 같은 가맹에서 카드와 QR를 같이 씁니다'
        ],
        EN: [
          'QR payment (PayPay) uses the same ILK order, approval, and notification (/ILK) path. Unified checkout can offer card, QR, and crypto together. NOTI provisioning for ILK has no slot: Webhook=/noti/ilk, Result=/noti/result/ilk. Adding a QR row to a card merchant lets that merchant use card and QR together'
        ],
        JP: [
          'QR 決済(PayPay)は既存 ILK の注文・承認・通知(/ILK)と同じ構造で接続します。統合決済でカード・QR・暗号資産を一緒に選べます。通知作成の ILK はスロットなしで Webhook=/noti/ilk、Result=/noti/result/ilk です。カード加盟店に QR 行を足すと、同じ加盟店でカードと QR を併用できます'
        ],
        CH: [
          'QR 支付（PayPay）沿用现有 ILK 的订单、批准与通知（/ILK）。统一结账可同时提供银行卡、QR 与加密货币。NOTI 创建 ILK 无槽位：Webhook=/noti/ilk，Result=/noti/result/ilk。给已有卡支付的商户增加 QR 行后，同一商户可同时使用卡与 QR'
        ],
        TH: [
          'การชำระ QR (PayPay) ใช้โครงสร้างคำสั่งซื้อ การอนุมัติ และการแจ้งเตือน (/ILK) ของ ILK เดิม หน้าชำระรวมเลือกบัตร QR และคริปโตพร้อมกันได้ การสร้าง NOTI ของ ILK ไม่มีช่อง: Webhook=/noti/ilk, Result=/noti/result/ilk เพิ่มแถว QR ให้ร้านที่ใช้บัตรอยู่แล้ว ร้านนั้นใช้บัตรและ QR พร้อมกันได้'
        ]
      }
    },
    {
      version: '5.39',
      kind: 'minor',
      date: '2026-10-26',
      items: {
        KO: [
          '가맹 결제대행사 설정: 카드브랜드·라우팅 통화와 같은 행에 QR 지갑(PayPay)을 둘 수 있습니다. QR만 다른 결제대행사라면 카드브랜드를 카드 없음으로 둡니다. 수수료는 카드와 같은 FIAT입니다. QR 승인 호출은 대행사 규격 이후 연결합니다'
        ],
        EN: [
          'Merchant processor settings: a QR wallet (PayPay) can sit on the same row as card brand and routing currency. A QR-only processor row uses card brand No card. Fees stay on the card FIAT channel. The QR charge call connects after the processor specification arrives'
        ],
        JP: [
          '加盟店の決済代行設定: カードブランド・ルーティング通貨と同じ行に QR ウォレット(PayPay)を置けます。QR だけの行はカードブランドをカードなしにします。手数料はカードと同じ FIAT です。QR 承認の呼び出しは代行仕様の後に接続します'
        ],
        CH: [
          '商户支付服务机构设置：QR 钱包（PayPay）可与卡品牌、路由货币放在同一行。仅 QR 的行把卡品牌设为无卡。手续费与卡同属 FIAT。QR 扣款调用在机构规格到达后连接'
        ],
        TH: [
          'ตั้งค่าผู้ให้บริการของร้าน: กระเป๋า QR (PayPay) อยู่แถวเดียวกับแบรนด์บัตรและสกุลเงินเส้นทางได้ แถวที่รับเฉพาะ QR ตั้งแบรนด์บัตรเป็นไม่มีบัตร ค่าธรรมเนียมอยู่ช่อง FIAT เดียวกับบัตร การเรียกอนุมัติ QR จะเชื่อมหลังได้ข้อกำหนด'
        ]
      }
    },
    {
      version: '5.38',
      kind: 'minor',
      date: '2026-10-26',
      items: {
        KO: [
          '결제창: 1회 최소 한도는 청구예상 금액과 같은 반올림 금액으로 비교합니다. 최소 20이면 청구예상 20은 통과합니다'
        ],
        EN: [
          'Checkout: the per-transaction minimum is compared with the same rounded charge shown as the estimate. A minimum of 20 allows an estimated charge of 20'
        ],
        JP: [
          '決済画面: 1回下限は請求見込みと同じ丸め金額で比較します。下限20なら請求見込み20は通ります'
        ],
        CH: [
          '支付页：单笔最低限额按与预计扣款相同的舍入金额比较。最低 20 时，预计扣款 20 可以通过'
        ],
        TH: [
          'หน้าชำระ: วงเงินขั้นต่ำต่อครั้งเทียบกับยอดเรียกเก็บที่ปัดแล้วแบบเดียวกับยอดประมาณ ขั้นต่ำ 20 ยอดประมาณ 20 ผ่านได้'
        ]
      }
    },
    {
      version: '5.37',
      kind: 'minor',
      date: '2026-10-23',
      items: {
        KO: [
          '결제창: 은행 거절 안내가 선택한 언어(한국어·영어·일본어·중국어·태국어)로 표시됩니다'
        ],
        EN: [
          'Checkout: the bank-decline notice follows the selected language (Korean, English, Japanese, Chinese, Thai)'
        ],
        JP: [
          '決済画面: 銀行拒否の案内が選択した言語（韓国語・英語・日本語・中国語・タイ語）で表示されます'
        ],
        CH: [
          '支付页：银行拒绝提示会按所选语言显示（韩语、英语、日语、中文、泰语）'
        ],
        TH: [
          'หน้าชำระ: ข้อความที่ธนาคารปฏิเสธแสดงตามภาษาที่เลือก (เกาหลี อังกฤษ ญี่ปุ่น จีน ไทย)'
        ]
      }
    },
    {
      version: '5.36',
      kind: 'minor',
      date: '2026-10-23',
      items: {
        KO: [
          '결제창: 승인은 요청됐지만 응답이 아직 없으면 실패 대신 응답 대기로 표시합니다'
        ],
        EN: [
          'Checkout: if approval was requested and no response has arrived yet, the page shows waiting for a response instead of a failure'
        ],
        JP: [
          '決済画面: 承認を依頼済みで応答がまだない場合は、失敗ではなく応答待ちと表示します'
        ],
        CH: [
          '支付页：已请求核准但尚未收到回应时，显示等待回应，而不显示失败'
        ],
        TH: [
          'หน้าชำระ: หากส่งคำขออนุมัติแล้วแต่ยังไม่มีการตอบกลับ จะแสดงว่ารอการตอบกลับ ไม่แสดงว่าล้มเหลว'
        ]
      }
    },
    {
      version: '5.35',
      kind: 'minor',
      date: '2026-10-22',
      items: {
        KO: [
          'ox: 통합내역·통합체크·결제개요·대행수수료에 자리를 추가. 결제 목록 API와 별도 샌드박스는 아직 없고, 저장된 ox 거래만 결제개요·대행수수료·통합체크 ICOPAY 줄에서 봅니다'
        ],
        EN: [
          'ox is added to integrated history, integrated check, payment overview, and agency fees. There is no payment-list API and no separate sandbox yet; saved ox transactions show in overview, agency fees, and the ICOPAY row of integrated check'
        ],
        JP: [
          'oxを統合履歴・統合チェック・決済概要・代行手数料に追加。決済一覧APIと別サンドボックスはまだなく、保存済みox取引は概要・代行手数料・統合チェックのICOPAY行で表示'
        ],
        CH: [
          'ox 已加入综合明细、整合检查、支付概览与代行手续费。尚无支付列表 API，也没有单独沙箱；已保存的 ox 交易在概览、代行手续费和整合检查的 ICOPAY 行查看'
        ],
        TH: [
          'เพิ่ม ox ในประวัติรวม ตรวจสอบรวม ภาพรวมการชำระ และค่าธรรมเนียมตัวแทน ยังไม่มี API รายการชำระและไม่มี sandbox แยก ธุรกรรม ox ที่บันทึกไว้ดูที่ภาพรวม ค่าธรรมเนียม และแถว ICOPAY ของตรวจสอบรวม'
        ]
      }
    },
    {
      version: '5.34',
      kind: 'minor',
      date: '2026-10-22',
      items: {
        KO: [
          '송금관리: 송금 잔액 파란 배경을 총액까지 글자 너비로 맞추고, 송금 가능액 글자를 빨강으로 표시'
        ],
        EN: [
          'Remittance: the balance bar background fits the text through Total, and Available to send is shown in red'
        ],
        JP: [
          '送金管理: 残高バーの青背景を合計までの文字幅に合わせ、送金可能額の文字を赤で表示'
        ],
        CH: [
          '汇款管理：余额条蓝色背景收到合计文字的宽度，可汇金额文字显示为红色'
        ],
        TH: [
          'จัดการโอน: พื้นหลังแถบยอดคงเหลือกว้างเท่าข้อความถึงยอดรวม และตัวอักษรยอดที่โอนได้เป็นสีแดง'
        ]
      }
    },
    {
      version: '5.33',
      kind: 'minor',
      date: '2026-10-22',
      items: {
        KO: [
          '송금관리: 수취계좌 입력란을 두 배, 설명 입력란을 세 배로 넓히고 입력 글자를 가운데 정렬'
        ],
        EN: [
          'Remittance: the account field is twice as wide, the note field is three times as wide, and typed text is centered'
        ],
        JP: [
          '送金管理: 受取口座欄を2倍、説明欄を3倍に広げ、入力文字を中央揃え'
        ],
        CH: [
          '汇款管理：收款账户栏加宽为两倍，说明栏加宽为三倍，输入文字居中'
        ],
        TH: [
          'จัดการโอน: ช่องบัญชีรับกว้างเป็น 2 เท่า ช่องคำอธิบายกว้างเป็น 3 เท่า และตัวอักษรอยู่กึ่งกลาง'
        ]
      }
    },
    {
      version: '5.32',
      kind: 'minor',
      date: '2026-10-22',
      items: {
        KO: [
          '송금관리: 표시 시간을 목록 조회 앞에 두고, 등록일시는 태국 시간과 선택한 시간을 함께 표시'
        ],
        EN: [
          'Remittance: the time control sits before the list button. Registered time shows Thailand time and the selected time'
        ],
        JP: [
          '送金管理: 表示時刻を一覧照会の前に配置。登録日時はタイ時間と選択した時間を一緒に表示'
        ],
        CH: [
          '汇款管理：时间选择放在列表查询前面。登记时间同时显示泰国时间和所选时间'
        ],
        TH: [
          'จัดการโอน: ตัวเลือกเวลาอยู่หน้าปุ่มดูรายการ เวลาที่ลงทะเบียนแสดงเวลาไทยและเวลาที่เลือก'
        ]
      }
    },
    {
      version: '5.31',
      kind: 'minor',
      date: '2026-10-22',
      items: {
        KO: [
          '송금관리: 송금 가능액을 빨간색으로 표시. 신청 금액은 가능액에서 수수료 25를 뺀 금액까지이며, 송금 요청은 두 번 확인'
        ],
        EN: [
          'Remittance: the available amount is shown in red. A request cannot exceed the available amount minus a fee of 25, and the request is confirmed twice'
        ],
        JP: [
          '送金管理: 送金可能額を赤で表示。申請は可能額から手数料25を引いた金額までで、送金依頼は2回確認'
        ],
        CH: [
          '汇款管理：可汇款金额显示为红色。申请金额不能超过可汇款金额减去手续费 25，汇款申请需要确认两次'
        ],
        TH: [
          'จัดการโอน: แสดงยอดที่โอนได้เป็นสีแดง ขอได้ไม่เกินยอดที่โอนได้หักค่าธรรมเนียม 25 และยืนยันคำขอสองครั้ง'
        ]
      }
    },
    {
      version: '5.30',
      kind: 'minor',
      date: '2026-10-21',
      items: {
        KO: [
          '계좌관리: ElementPay 회사 지급계좌를 목록으로 가져오고, 화면을 열면 계좌 추가가 동작'
        ],
        EN: [
          'Accounts: import the ElementPay company payout account, and Add account works when the screen opens'
        ],
        JP: [
          '口座管理: ElementPayの会社支払口座を一覧に取り込み、画面を開くと口座追加が動作'
        ],
        CH: [
          '账户管理：导入 ElementPay 公司付款账户，打开画面后可以添加账户'
        ],
        TH: [
          'จัดการบัญชี: นำบัญชีจ่ายบริษัทจาก ElementPay มาแสดง และปุ่มเพิ่มบัญชีทำงานเมื่อเปิดหน้า'
        ]
      }
    },
    {
      version: '5.29',
      kind: 'minor',
      date: '2026-10-21',
      items: {
        KO: [
          '본사설정: 정산주기와 환수·미수금 사이에 계좌관리를 추가. ElementPay에 있는 수취계좌를 기본 계좌로 가져오고, 새 계좌는 송금계좌관리에서만 등록',
          '송금관리: 잔액을 검색창 아래 한 줄로 표시하고, 등록된 수취계좌·금액·설명만으로 송금 요청'
        ],
        EN: [
          'HQ settings: Accounts menu between Settlement cycle and Recovery. Existing ElementPay recipients are imported as default accounts, and new accounts are added only there',
          'Remittance: balance sits on one line under the search form. A transfer needs a saved account, an amount, and a note'
        ],
        JP: [
          '本社設定: 精算周期と回収・未収の間に口座管理を追加。ElementPayの受取口座を基本口座として取り込み、新しい口座は送金口座管理だけで登録',
          '送金管理: 残高を検索の下に1行で表示。登録済み受取口座・金額・説明だけで送金依頼'
        ],
        CH: [
          '本社设置：在结算周期与回款应收之间增加账户管理。已有 ElementPay 收款账户导入为默认账户，新账户只在汇款账户管理中登记',
          '汇款管理：余额显示在搜索框下方一行。汇款只选择已登记账户并填写金额和说明'
        ],
        TH: [
          'ตั้งค่าสำนักงานใหญ่: เพิ่มจัดการบัญชีระหว่างรอบชำระและกู้คืนลูกหนี้ นำบัญชีรับที่มีใน ElementPay มาเป็นบัญชีเริ่มต้น และเพิ่มบัญชีใหม่ได้เฉพาะหน้าจัดการบัญชีโอน',
          'จัดการโอน: แสดงยอดหนึ่งบรรทัดใต้ช่องค้นหา คำขอโอนใช้บัญชีที่ลงไว้ จำนวนเงิน และคำอธิบาย'
        ]
      }
    },
    {
      version: '5.28',
      kind: 'minor',
      date: '2026-10-21',
      items: {
        KO: [
          '송금관리: 입금될 금액·송금 중인액·송금 가능액·총액을 송금 요청 위에 표시'
        ],
        EN: [
          'Remittance: show incoming hold, transfer in progress, available amount, and total above the transfer request'
        ],
        JP: [
          '送金管理: 入金予定・送金処理中・送金可能額・総額を送金依頼の上に表示'
        ],
        CH: [
          '汇款管理：在汇款申请上方显示待入账、处理中、可汇款金额与总额'
        ],
        TH: [
          'จัดการโอน: แสดงยอดที่จะเข้า กำลังโอน โอนได้ และยอดรวมเหนือคำขอโอน'
        ]
      }
    },
    {
      version: '5.27',
      kind: 'minor',
      date: '2026-10-21',
      items: {
        KO: [
          '통합체크: 비교정렬·1줄추가(대행사)·2줄추가(ICOPAY) 시간을 나눠 ElementPay와 ICOPAY를 같은 기준으로 비교'
        ],
        EN: [
          'Integrated check: separate compare, acquirer extra, and ICOPAY extra clocks so ElementPay and ICOPAY share one base time'
        ],
        JP: [
          '統合チェック: 比較基準・1行目追加(代行)・2行目追加(ICOPAY)を分け、ElementPay と ICOPAY を同じ基準で比較'
        ],
        CH: [
          '整合检查：分开比较基准、机构附加时间与 ICOPAY 附加时间，使 ElementPay 与 ICOPAY 按同一基准比较'
        ],
        TH: [
          'ตรวจสอบรวม: แยกเวลาเทียบ เวลาเพิ่มของผู้ให้บริการ และเวลาเพิ่มของ ICOPAY เพื่อเทียบ ElementPay กับ ICOPAY บนฐานเวลาเดียวกัน'
        ]
      }
    },
    {
      version: '5.26',
      kind: 'minor',
      date: '2026-10-21',
      items: {
        KO: [
          '결제개요: ElementPay를 기본으로 보고, 단말기·위치·IP·실패 원인을 결제내역보다 추가로 표시'
        ],
        EN: [
          'Payment overview: opens on ElementPay and shows device, location, IP, and failure cause beyond payment history'
        ],
        JP: [
          '決済概要: ElementPay を初期表示し、端末・位置・IP・失敗原因を決済履歴より追加表示'
        ],
        CH: [
          '支付概览：默认显示 ElementPay，并在支付历史之外显示终端、位置、IP 与失败原因'
        ],
        TH: [
          'ภาพรวมการชำระ: เปิดที่ ElementPay และแสดงอุปกรณ์ ตำแหน่ง IP และสาเหตุความล้มเหลวเพิ่มจากประวัติ'
        ]
      }
    },
    {
      version: '5.25',
      kind: 'minor',
      date: '2026-10-21',
      items: {
        KO: [
          '통합체크: 결제대행사(ElementPay·JPAY)를 골라 ICOPAY 같은 대행사 거래와 일자별로 비교'
        ],
        EN: [
          'Integrated check: choose ElementPay or JPAY and compare that acquirer with the same ICOPAY transactions by day'
        ],
        JP: [
          '統合チェック: ElementPay・JPAY を選び、同じ代行の ICOPAY 取引と日別に比較'
        ],
        CH: [
          '整合检查：选择 ElementPay 或 JPAY，按日比较该机构与 ICOPAY 中同一机构的交易'
        ],
        TH: [
          'ตรวจสอบรวม: เลือก ElementPay หรือ JPAY แล้วเทียบรายวันกับธุรกรรม ICOPAY ของผู้ให้บริการเดียวกัน'
        ]
      }
    },
    {
      version: '5.24',
      kind: 'minor',
      date: '2026-10-21',
      items: {
        KO: [
          '통합내역: 거래시간 첫 줄은 태국시간, 새로고침 옆 시간대는 그 아래에 표시'
        ],
        EN: [
          'Integrated history shows Thailand time on the first line and the timezone next to Refresh on the line below'
        ],
        JP: [
          '統合履歴の取引時刻は1行目がタイ時間、再読込横の時間帯は下の行に表示'
        ],
        CH: [
          '综合明细的交易时间第一行为泰国时间，刷新旁所选时区显示在下一行'
        ],
        TH: [
          'ประวัติรวมแสดงเวลาไทยที่บรรทัดแรก และเขตเวลาข้างรีเฟรชที่บรรทัดถัดไป'
        ]
      }
    },
    {
      version: '5.23',
      kind: 'minor',
      date: '2026-10-21',
      items: {
        KO: [
          '통합내역: 번호·업체명·업체코드·거래일·거래시간·승인번호·거래번호(우리)·주문번호 순으로 표시',
          '통합내역: 결제금액·수수료·총금액·통화는 실결제 THB, 입력통화(통화ㅣ금액)는 결제내역과 같은 입력통화'
        ],
        EN: [
          'Integrated history columns start with number, merchant, merchant code, date, time, approval no., our txn no., and order no.',
          'Integrated history: payment amount, fee, total, and currency are the charge currency (THB). Input currency matches payment history'
        ],
        JP: [
          '統合履歴は番号・加盟店名・コード・取引日・時刻・承認番号・当社取引番号・注文番号の順',
          '統合履歴の決済金額・手数料・合計・通貨は実決済THB、入力通貨は決済履歴と同じ入力通貨'
        ],
        CH: [
          '综合明细按编号、商户名、商户代码、交易日、时间、批准号、我方交易号、订单号排列',
          '综合明细的支付金额、手续费、总额、币种为实付 THB，输入币种与支付明细的输入币种相同'
        ],
        TH: [
          'ประวัติรวมเรียง หมายเลข ชื่อร้าน รหัสร้าน วันที่ เวลา เลขอนุมัติ เลขรายการของเรา เลขคำสั่งซื้อ',
          'ประวัติรวม: ยอดชำระ ค่าธรรมเนียม ยอดรวม สกุลเงินเป็นสกุลที่เรียกเก็บ (THB) สกุลที่ป้อนตรงกับประวัติการชำระ'
        ]
      }
    },
    {
      version: '5.22',
      kind: 'minor',
      date: '2026-10-21',
      items: {
        KO: [
          '통합내역 ElementPay: 성공·실패·환불 색을 결제내역과 같게 표시',
          '통합내역 ElementPay: 건수·총거래·승인·실패·수수료·담보·추정정산 요약을 결제내역과 같게 표시'
        ],
        EN: [
          'Integrated history for ElementPay uses the same success, failure, and refund colors as payment history',
          'Integrated history for ElementPay shows the same count, gross, approval, failure, fee, hold, and estimated settlement summary as payment history'
        ],
        JP: [
          '統合履歴のElementPayは決済履歴と同じ成功・失敗・返金の色で表示',
          '統合履歴のElementPayは決済履歴と同じ件数・総取引・承認・失敗・手数料・担保・推定精算の要約を表示'
        ],
        CH: [
          '综合明细的 ElementPay 使用与支付明细相同的成功、失败、退款颜色',
          '综合明细的 ElementPay 显示与支付明细相同的笔数、总交易、批准、失败、手续费、保证金、预计结算汇总'
        ],
        TH: [
          'ประวัติรวมของ ElementPay ใช้สีสำเร็จ ล้มเหลว และคืนเงินแบบเดียวกับประวัติการชำระ',
          'ประวัติรวมของ ElementPay แสดงสรุปจำนวน ยอดรวม อนุมัติ ล้มเหลว ค่าธรรมเนียม หลักประกัน และยอดชำระโดยประมาณแบบเดียวกับประวัติการชำระ'
        ]
      }
    },
    {
      version: '5.21',
      kind: 'minor',
      date: '2026-10-21',
      items: {
        KO: [
          '운영관리 송금관리: 송금 요청을 만들고, ElementPay 관리자와 같은 송금 기록을 조회. 은행 이체 서명은 관리자 2차 인증',
          '결제관리 통합내역: 정렬 옆에서 결제대행사를 고르면 ElementPay 결제 검색 또는 ChillPay 조회',
          '후속 환불: 환불 접수는 승인 상태를 유지. 결제대행사에서 환불이 끝나면 환불 완료'
        ],
        EN: [
          'Operations remittance: create a transfer request and view the same transfer records as the ElementPay admin. Bank transfer still needs the admin second-factor signature',
          'Integrated history: choose the processor next to sort to search ElementPay payments or ChillPay',
          'Follow-up refund: an accepted refund request keeps the paid status. It becomes refund completed when the processor finishes the refund'
        ],
        JP: [
          '運用の送金管理: 送金依頼を作成し、ElementPay管理画面と同じ送金記録を表示。銀行振込の署名は管理画面の二要素認証',
          '統合履歴: 並べ替えの横で決済代行を選ぶとElementPayの決済検索またはChillPay照会',
          '後続返金: 返金受付は承認のまま。決済代行で返金が終わると返金完了'
        ],
        CH: [
          '运营汇款管理：创建汇款申请，并查看与 ElementPay 管理后台相同的汇款记录。银行汇款签名仍用管理后台二次认证',
          '综合明细：在排序旁选择支付机构后，可查询 ElementPay 支付或 ChillPay',
          '后续退款：退款受理保持支付成功。支付机构完成退款后变为退款完成'
        ],
        TH: [
          'จัดการโอนในปฏิบัติการ: สร้างคำขอโอนและดูบันทึกโอนชุดเดียวกับผู้ดูแล ElementPay ลายเซ็นโอนธนาคารยังเป็นการยืนยันขั้นที่สองของผู้ดูแล',
          'ประวัติรวม: เลือกผู้ให้บริการข้างการจัดเรียงเพื่อค้นหาการชำระ ElementPay หรือ ChillPay',
          'คืนเงินภายหลัง: คำขอคืนเงินที่รับแล้วคงสถานะชำระสำเร็จ และเป็นคืนเงินสำเร็จเมื่อผู้ให้บริการทำคืนเงินเสร็จ'
        ]
      }
    },
    {
      version: '5.20',
      kind: 'minor',
      date: '2026-10-21',
      items: {
        KO: [
          '거래명세서: 표시통화와 실결제통화가 다르면 둘 다 표시. 같으면 금액 한 줄',
          '환불 요청(대기)에는 결제성공 메일을 다시 보내지 않음. 환불이 완료되면 환불 완료 메일'
        ],
        EN: [
          'Receipts show the display amount and the charged amount when they differ. One line when they match',
          'A refund request that is still waiting does not send another payment-success email. A refund-completed email goes out when the refund is finished'
        ],
        JP: [
          '取引明細書は表示通貨と請求通貨が異なるとき両方を表示。同じときは1行',
          '返金依頼（処理中）では決済成功メールを再送しない。返金完了時に返金完了メール'
        ],
        CH: [
          '交易明细在显示币种与实付币种不同时同时显示。相同时只显示一行',
          '退款申请仍在处理时不再发送支付成功邮件。退款完成后发送退款完成邮件'
        ],
        TH: [
          'ใบเสร็จแสดงสกุลเงินที่แสดงและสกุลเงินที่เรียกเก็บเมื่อไม่เหมือนกัน ถ้าเหมือนกันแสดงบรรทัดเดียว',
          'คำขอคืนเงินที่ยังรออยู่จะไม่ส่งอีเมลชำระสำเร็จซ้ำ ส่งอีเมลคืนเงินสำเร็จเมื่อคืนเงินเสร็จ'
        ]
      }
    },
    {
      version: '5.19',
      kind: 'minor',
      date: '2026-10-20',
      items: {
        KO: [
          '메일관리 미리보기: 거래가 실패·취소면 결제성공으로 보이지 않음. 목록 상태는 발송성공·발송실패(메일 전달 결과)'
        ],
        EN: [
          'Mail-log preview follows the payment status. A failed or cancelled payment is not shown as successful. The list status is delivery sent or send failed'
        ],
        JP: [
          'メールログのプレビューは取引状態に従う。失敗・取消を決済成功と表示しない。一覧の状態は送信成功・送信失敗'
        ],
        CH: [
          '邮件日志预览跟随交易状态。失败或取消不会显示为支付成功。列表状态是发送成功或发送失败'
        ],
        TH: [
          'ตัวอย่างในบันทึกเมลตามสถานะรายการ ไม่แสดงรายการไม่สำเร็จหรือยกเลิกเป็นชำระสำเร็จ สถานะในรายการคือส่งสำเร็จหรือส่งไม่สำเร็จ'
        ]
      }
    },
    {
      version: '5.18',
      kind: 'minor',
      date: '2026-10-20',
      items: {
        KO: [
          '고객 거래명세서: 배지를 결제성공(연두)·결제실패(빨강)·결제취소(회색)로 표시. 결제 완료 문구는 사용하지 않음. 성공 후 실패로 바뀌면 실패 메일이 한 통 더 감'
        ],
        EN: [
          'Customer receipt badge: Payment successful (green), failed (red), cancelled (gray). “Payment complete” is not used. A later failure sends one more mail'
        ],
        JP: [
          '顧客明細バッジ: 決済成功(緑)・決済失敗(赤)・決済取消(灰)。「お支払い完了」は使わない。成功後に失敗へ変わると失敗メールがもう1通'
        ],
        CH: [
          '客户收据角标：支付成功(绿)、支付失败(红)、支付取消(灰)。不再使用“支付完成”。成功后变为失败会再发一封失败邮件'
        ],
        TH: [
          'ป้ายใบเสร็จ: ชำระสำเร็จ (เขียว) ไม่สำเร็จ (แดง) ยกเลิก (เทา) ไม่ใช้คำว่าชำระเสร็จ ถ้าสำเร็จแล้วเปลี่ยนเป็นไม่สำเร็จจะส่งอีกหนึ่งฉบับ'
        ]
      }
    },
    {
      version: '5.17',
      kind: 'minor',
      date: '2026-10-20',
      items: {
        KO: [
          '고객 거래명세서 메일: 승인 건은 결제 완료, 실패·취소 건은 결제 실패. 실패 건에 결제 완료 배지가 붙지 않음'
        ],
        EN: [
          'Customer receipt email: paid payments say payment successful, failed or cancelled payments say payment failed'
        ],
        JP: [
          '顧客取引明細メール: 承認はお支払い完了、失敗・取消は決済失敗。失敗に完了バッジは付かない'
        ],
        CH: [
          '客户收据邮件：成功为支付成功，失败或取消为支付失败。失败不再显示支付成功'
        ],
        TH: [
          'อีเมลใบเสร็จลูกค้า: สำเร็จแสดงชำระเงินสำเร็จ ไม่สำเร็จหรือยกเลิกแสดงชำระไม่สำเร็จ'
        ]
      }
    },
    {
      version: '5.16',
      kind: 'minor',
      date: '2026-10-20',
      items: {
        KO: [
          '카드 구매자 불일치 필터: 직전에 차단된 시도(취소)는 비교 기준이 되지 않음. 다른 이메일로 바로 다시 결제해도 같은 카드는 다시 차단'
        ],
        EN: [
          'Card buyer-mismatch filter: a just-blocked attempt (cancel) is not the comparison baseline. Retrying at once with a different email on the same card is blocked again'
        ],
        JP: [
          'カード購入者不一致フィルタ: 直前に遮断した試行(取消)は比較基準にしない。別メールですぐ再決済しても同じカードは再度遮断'
        ],
        CH: [
          '持卡人信息不一致过滤：刚被拦截的尝试（取消）不再作为比对基准。同一张卡立刻换邮箱重试仍会被拦截'
        ],
        TH: [
          'ตัวกรองผู้ซื้อบัตรไม่ตรง: รายการที่เพิ่งถูกปฏิเสธ (ยกเลิก) ไม่ถูกใช้เป็นฐานเทียบ การลองใหม่ทันทีด้วยอีเมลอื่นบนบัตรเดิมยังถูกปฏิเสธ'
        ]
      }
    },
    {
      version: '5.15',
      kind: 'minor',
      date: '2026-10-19',
      items: {
        KO: [
          'URL 결제(카드): 결제 후 구매자는 ICOPAY 결제창 성공·실패 카드로 복귀. 가맹이 API 연동이어도 URL 결제는 가맹 Result 주소로 보내지 않음'
        ],
        EN: [
          'URL card pay: after payment the buyer returns to the ICOPAY checkout result card. API-integrated merchants still stay on that card for URL pay'
        ],
        JP: [
          'URL決済(カード): 決済後はICOPAY決済画面の成功・失敗カードへ戻る。API連携の加盟でもURL決済は加盟Resultへ送らない'
        ],
        CH: [
          'URL 支付（卡）：支付后购买者回到 ICOPAY 结账成功/失败卡片。即使商户已做 API 对接，URL 支付也不跳到商户 Result'
        ],
        TH: [
          'URL ชำระ (บัตร): หลังชำระ ผู้ซื้อกลับการ์ดผลบนหน้า ICOPAY แม้ร้านเชื่อม API แล้ว URL ชำระก็ไม่ส่งไป Result ของร้าน'
        ]
      }
    },
    {
      version: '5.14',
      kind: 'minor',
      date: '2026-10-16',
      items: {
        KO: [
          '크립토 결제 안내: 본사 기본 문구 편집(본사정책→크립토설정), 가맹은 「본사설정 따름」·활성·비활성',
          '시스템 기본: 「암호화폐로 결제합니다. 자산·네트워크·지갑을 선택한 뒤 안내 주소로 입금해 주세요.」(KOR·ENG·JPN·CHN·THA)'
        ],
        EN: [
          'Crypto checkout subtitle: HQ-editable default (HQ Policy → Crypto settings); merchant Follow HQ / Active / Disabled',
          'System default: “Pay with cryptocurrency. Choose asset, network and wallet, then deposit to the address shown.” (5 langs)'
        ],
        JP: [
          'クリプト案内: 本社で既定文編集(本社ポリシー→クリプト設定)、加盟は本社設定に従う/活性/非活性',
          'システム既定: 「暗号資産でお支払いください。…」(5言語)'
        ],
        CH: [
          '加密支付说明：总部可编辑默认文案（总部政策→加密设置）；商户跟随总部/启用/停用',
          '系统默认：「请使用加密货币支付。…」(5语)'
        ],
        TH: [
          'ข้อความนำหน้าคริปโต: HQ แก้ค่าเริ่มต้นได้ (นโยบาย HQ → ตั้งค่าคริปโต); ร้านตาม HQ / เปิด / ปิด',
          'ค่าเริ่มระบบ: 「ชำระด้วยคริปโต …」(5 ภาษา)'
        ]
      }
    },
    {
      version: '5.13',
      kind: 'minor',
      date: '2026-10-16',
      items: {
        KO: [
          '크립토 결제창: 언어 전환 시 「USD 상당」청구예상 문구도 함께 갱신'
        ],
        EN: [
          'Crypto checkout: USD-equivalent expected-charge text updates when language changes'
        ],
        JP: [
          'クリプト決済: 言語切替時に「USD相当」請求予定表示も更新'
        ],
        CH: [
          '加密支付：切换语言时同步更新「USD 等值」预计扣款文案'
        ],
        TH: [
          'หน้าคริปโต: เปลี่ยนภาษาแล้วข้อความ「เทียบเท่า USD」อัปเดตตาม'
        ]
      }
    },
    {
      version: '5.12',
      kind: 'minor',
      date: '2026-10-16',
      items: {
        KO: [
          '크립토 결제창: 청구예상을 「USD 상당」으로 표기(KO·EN·JP·CH·TH) — 실송금은 자산 선택 후 USDC/USDT/EURC'
        ],
        EN: [
          'Crypto checkout: expected charge labeled as USD equivalent (5 langs) — remittance asset chosen next (USDC/USDT/EURC)'
        ],
        JP: [
          'クリプト決済: 請求予定を「USD相当」表示(5言語) — 実送金は資産選択後(USDC/USDT/EURC)'
        ],
        CH: [
          '加密支付页：预计扣款标为「USD 等值」(5语) — 实际汇出在下一步选择资产(USDC/USDT/EURC)'
        ],
        TH: [
          'หน้าคริปโต: ยอดเรียกเก็บแสดงเป็น「เทียบเท่า USD」(5 ภาษา) — ส่งจริงเลือกสินทรัพย์ทีหลัง (USDC/USDT/EURC)'
        ]
      }
    },
    {
      version: '5.11',
      kind: 'minor',
      date: '2026-10-16',
      items: {
        KO: [
          '카드 제목 파스텔: 일반=그레이, 크립토 전용=하늘색, FIAT·CRYPTO 공통(수수료 채널·통합결제설정)=노란색',
          '수수료 채널을 CRYPTO로 바꾸면 기본 수수료·보류율·정책목록 카드 제목이 하늘색으로 전환'
        ],
        EN: [
          'Card header pastels: general=gray, crypto-only=sky blue, shared FIAT/CRYPTO (fee channel · unified checkout)=yellow',
          'Switching fee channel to CRYPTO turns default fee/hold/policy list card headers sky-blue'
        ],
        JP: [
          'カード見出しパステル: 一般=グレー、クリプト専用=水色、FIAT・CRYPTO共通(手数料チャネル・統合決済)=黄色',
          '手数料チャネルをCRYPTOにすると基本手数料・保留率・一覧カード見出しが水色に'
        ],
        CH: [
          '卡片标题粉彩：一般=灰、加密专用=天蓝、FIAT/CRYPTO 共用(手续费通道·统一支付)=黄',
          '手续费通道切到 CRYPTO 时，默认手续费/留存率/政策列表标题变为天蓝'
        ],
        TH: [
          'หัวการ์ดพาสเทล: ทั่วไป=เทา คริปโตเท่านั้น=ฟ้า ร่วม FIAT/CRYPTO (ช่องค่าธรรมเนียม·ชำระรวม)=เหลือง',
          'เปลี่ยนช่องค่าธรรมเนียมเป็น CRYPTO แล้วหัวการ์ดนโยบาย/อัตราพัก/รายการเป็นฟ้า'
        ]
      }
    },
    {
      version: '5.10',
      kind: 'minor',
      date: '2026-10-16',
      items: {
        KO: [
          '본사정책 카드 제목: 일반=그레이 파스텔 유지, 크립토 관련=하늘색 파스텔로 구분'
        ],
        EN: [
          'HQ policy card headers: keep gray pastel for general; sky-blue pastel for crypto-related cards'
        ],
        JP: [
          '本社ポリシーカード見出し: 一般はグレー維持、クリプト関連は水色パステル'
        ],
        CH: [
          '总部政策卡片标题：一般保持灰色；加密相关为天蓝色粉彩'
        ],
        TH: [
          'หัวการ์ดนโยบาย HQ: ทั่วไปเทาเหมือนเดิม คริปโตเป็นพาสเทลฟ้า'
        ]
      }
    },
    {
      version: '5.9',
      kind: 'minor',
      date: '2026-10-16',
      items: {
        KO: [
          '통합결제 기본문구: 상단안내·푸터메시지(5개국어), 추가푸터 영어 고정(ICOPAY, a service operated by ONTHELINE.)'
        ],
        EN: [
          'Unified checkout defaults: top notice & footer message (5 langs); extra footer English-fixed (ICOPAY, a service operated by ONTHELINE.)'
        ],
        JP: [
          '統合決済デフォルト: 上部案内・フッター(5言語)、追加フッターは英語固定(ICOPAY, a service operated by ONTHELINE.)'
        ],
        CH: [
          '统一支付默认文案：顶部说明与页脚消息(5语)；附加页脚固定英文(ICOPAY, a service operated by ONTHELINE.)'
        ],
        TH: [
          'ค่าเริ่มชำระรวม: ข้อความบน+ฟุตเตอร์(5 ภาษา) ฟุตเตอร์เพิ่มเป็นอังกฤษตายตัว (ICOPAY, a service operated by ONTHELINE.)'
        ]
      }
    },
    {
      version: '5.8',
      kind: 'minor',
      date: '2026-10-16',
      items: {
        KO: [
          '통합결제 수단선택: 다국어 메뉴·카드/암호화폐·노란 주의 배경 가로폭을 동일하게 맞춤(높이는 유지)'
        ],
        EN: [
          'Unified means picker: align language bar, card/crypto buttons, and yellow notice to the same width (height unchanged)'
        ],
        JP: [
          '統合手段選択: 言語メニュー・カード/暗号資産・黄色注意背景の横幅を同一に(高さは維持)'
        ],
        CH: [
          '统一支付方式选择：语言栏、卡/加密按钮、黄色提示背景同宽（高度不变）'
        ],
        TH: [
          'ตัวเลือกช่องทางรวม: แถบภาษา ปุ่มการ์ด/คริปโต และพื้นกล่องเตือนเหลืองให้กว้างเท่ากัน (สูงเท่าเดิม)'
        ]
      }
    },
    {
      version: '5.7',
      kind: 'minor',
      date: '2026-10-16',
      items: {
        KO: [
          '통합결제 수단선택: 카드·암호화폐 버튼 높이는 유지하고 가로만 노란 주의박스(420px)에 맞춤',
          '본사·가맹 통합결제설정: 상단안내·푸터메시지·추가푸터 ACTIVE|DISABLED(가맹은 본사따름)'
        ],
        EN: [
          'Unified means picker: keep card/crypto button height; widen grid only to match notice (420px)',
          'HQ/merchant unified checkout copy: top notice · footer · extra footer ACTIVE|DISABLED (merchant FOLLOW_HQ)'
        ],
        JP: [
          '統合手段選択: カード・暗号資産ボタンの高さは維持し横幅のみ注意ボックス(420px)に合わせる',
          '本社・加盟 統合決済設定: 上部案内・フッター・追加フッター ACTIVE|DISABLED(加盟は本社準拠)'
        ],
        CH: [
          '统一支付方式选择：卡片/加密按钮高度不变，仅加宽至与黄色提示框同宽(420px)',
          '总部/商户统一支付文案：顶部说明·页脚·附加页脚 ACTIVE|DISABLED（商户跟随总部）'
        ],
        TH: [
          'ตัวเลือกช่องทางรวม: สูงปุ่มการ์ด/คริปโตเท่าเดิม กว้างเฉพาะให้เท่ากล่องเตือน(420px)',
          'ตั้งค่าข้อความชำระรวม HQ/ร้าน: บน·ฟุตเตอร์·ฟุตเตอร์เพิ่ม ACTIVE|DISABLED (ร้านตาม HQ)'
        ]
      }
    },
    {
      version: '5.6',
      kind: 'minor',
      date: '2026-10-15',
      items: {
        KO: [
          '크립토 결제창: 본사 수탁이 있는 자산×네트워크만 표시',
          '자산당 네트워크 1개면 자동 선택(추가 클릭 불필요)'
        ],
        EN: [
          'Crypto checkout: show only asset×network pairs with HQ custody',
          'Auto-select network when an asset has exactly one network'
        ],
        JP: [
          'クリプト決済画面: 本社カストディがある資産×ネットワークのみ表示',
          '資産にネットワークが1つなら自動選択(追加クリック不要)'
        ],
        CH: [
          '加密支付页：仅显示有总部托管的资产×网络',
          '某资产仅一个网络时自动选中（无需再点）'
        ],
        TH: [
          'หน้าชำระคริปโต: แสดงเฉพาะสินทรัพย์×เครือข่ายที่มี custody ของ HQ',
          'ถ้าสินทรัพย์มีเครือข่ายเดียว เลือกอัตโนมัติ (ไม่ต้องคลิกเพิ่ม)'
        ]
      }
    },
    {
      version: '5.5',
      kind: 'minor',
      date: '2026-10-15',
      items: {
        KO: [
          '크립토 prepare: 수탁 주소가 있는 네트워크를 자동 선택(CUSTODY_MISSING 방지)',
          '오류 메시지에 자산×네트워크 표기 · TINPASS 허용망 BEP20 우선'
        ],
        EN: [
          'Crypto prepare: auto-pick a network that has HQ custody (avoids CUSTODY_MISSING)',
          'Error message shows asset×network · TINPASS allowed nets prefer BEP20'
        ],
        JP: [
          'クリプトprepare: 本社カストディがあるネットワークを自動選択(CUSTODY_MISSING防止)',
          'エラーに資産×ネットワーク表示 · TINPASS許可網はBEP20優先'
        ],
        CH: [
          '加密 prepare：自动选择有总部托管地址的网络（避免 CUSTODY_MISSING）',
          '错误信息显示资产×网络 · TINPASS 允许网络优先 BEP20'
        ],
        TH: [
          'คริปโต prepare: เลือกเครือข่ายที่มี custody ของ HQ อัตโนมัติ (กัน CUSTODY_MISSING)',
          'ข้อความผิดพลาดแสดงสินทรัพย์×เครือข่าย · TINPASS เน้น BEP20'
        ]
      }
    },
    {
      version: '5.4',
      kind: 'minor',
      date: '2026-10-15',
      items: {
        KO: [
          '가맹 API·샘플: 크립토 Checkout 연동 문서 5개국어(payMeans=CRYPTO·Callback 재사용)',
          '운영·가맹 메뉴얼: 크립토 URL·내역·정산·API 안내 보강'
        ],
        EN: [
          'Merchant API samples: crypto checkout docs in 5 languages (payMeans=CRYPTO · Callback reuse)',
          'Ops/merchant manuals: crypto URL · deposits · settlement · API guidance'
        ],
        JP: [
          '加盟APIサンプル: クリプトCheckout連携文書5言語(payMeans=CRYPTO・Callback再利用)',
          '運営・加盟マニュアル: クリプトURL・入金・精算・API案内を補強'
        ],
        CH: [
          '商户 API 样例：加密 Checkout 对接文档五语（payMeans=CRYPTO·复用 Callback）',
          '运营/商户手册：加密 URL·入金·结算·API 说明加强'
        ],
        TH: [
          'ตัวอย่าง API ร้าน: เอกสารคริปโต Checkout 5 ภาษา (payMeans=CRYPTO·ใช้ Callback ซ้ำ)',
          'คู่มือปฏิบัติการ/ร้าน: URL คริปโต·ฝาก·เคลียร์·API'
        ]
      }
    },
    {
      version: '5.3',
      kind: 'minor',
      date: '2026-10-15',
      items: {
        KO: [
          '크립토 네트워크별 가스피: USDC·USDT·EURC 탭 분리',
          '카탈로그 네트워크(Solana·Base·TRC20·ERC20·BEP20·Polygon·Arbitrum·Optimism·Avalanche·Kaia·Stellar 등) 가스피 행 확장·적용'
        ],
        EN: [
          'Crypto per-network gas fees: separate USDC·USDT·EURC tabs',
          'Expand gas rows to catalog networks (Solana·Base·TRC20·ERC20·BEP20·Polygon·Arbitrum·Optimism·Avalanche·Kaia·Stellar, etc.)'
        ],
        JP: [
          'クリプトネットワーク別ガス費: USDC・USDT・EURCタブ分離',
          'カタログネットワーク(Solana・Base・TRC20・ERC20等)のガス費行を拡張・適用'
        ],
        CH: [
          '加密货币按网络 Gas 费：USDC·USDT·EURC 分标签页',
          '按目录网络扩展 Gas 行（Solana·Base·TRC20·ERC20 等）并生效'
        ],
        TH: [
          'ค่าแก๊สคริปโตตามเครือข่าย: แยกแท็บ USDC·USDT·EURC',
          'ขยายแถวค่าแก๊สตามแคตตาล็อกเครือข่าย (Solana·Base·TRC20·ERC20 ฯลฯ)'
        ]
      }
    },
    {
      version: '5.2',
      kind: 'minor',
      date: '2026-10-15',
      items: {
        KO: [
          '크립토설정 반영(OTP) 후 전체 저장 시 — 미변경이면 OTP 재요청 안 함(한 번만)'
        ],
        EN: [
          'After crypto apply (OTP), full save skips OTP if crypto unchanged (once only)'
        ],
        JP: [
          'クリプト設定反映(OTP)後の全体保存 — 未変更ならOTP再要求なし(1回のみ)'
        ],
        CH: [
          '加密设置反映(OTP)后整单保存 — 未改则不再要 OTP（仅一次）'
        ],
        TH: [
          'หลังสะท้อนคริปโต (OTP) บันทึกทั้งฟอร์ม — ไม่ถาม OTP ซ้ำถ้าไม่แก้ (ครั้งเดียว)'
        ]
      }
    },
    {
      version: '5.1',
      kind: 'minor',
      date: '2026-10-15',
      items: {
        KO: [
          '가맹 저장: Google OTP를 로딩(dimm)보다 먼저 표시 — OTP 입력 가능',
          '크립토카드 「크립토설정 반영」버튼 — 수취지갑만 OTP 후 별도 저장'
        ],
        EN: [
          'Merchant save: Google OTP before loading overlay — OTP input works',
          'Crypto card「Apply crypto settings」— wallet-only save after OTP'
        ],
        JP: [
          '加盟保存: ローディングより先に Google OTP 表示 — OTP入力可能',
          'クリプトカード「クリプト設定を反映」— 受取のみ OTP 後に別保存'
        ],
        CH: [
          '商户保存：在加载遮罩前显示 Google OTP — 可输入 OTP',
          '加密卡片「应用加密设置」— 仅收款钱包 OTP 后单独保存'
        ],
        TH: [
          'บันทึกร้าน: แสดง Google OTP ก่อนโหลด — กรอก OTP ได้',
          'การ์ดคริปโต「สะท้อนการตั้งค่าคริปโต」— บันทึกกระเป๋ารับแยกหลัง OTP'
        ]
      }
    },
    {
      version: '5.0',
      kind: 'minor',
      date: '2026-10-15',
      items: {
        KO: [
          '크립토 결제: 표시통화·청구예상(USD)·송금금액(USDC/USDT/EURC FX) — 카드 DP와 동일 UX',
          '가맹 크립토설정에 표시통화 추가(기준통화 USD 유지)',
          '구매자 성명·이메일 영문만·이메일 형식·전화번호 숫자만'
        ],
        EN: [
          'Crypto checkout: display currency · expected charge (USD) · remittance (USDC/USDT/EURC FX) — same UX as card DP',
          'Merchant crypto settings: add display currency (billing stays USD)',
          'Buyer name/email English-only · email format · phone digits only'
        ],
        JP: [
          'クリプト決済: 表示通貨・請求予定(USD)・送金額(USDC/USDT/EURC FX) — カードDPと同UX',
          '加盟クリプト設定に表示通貨追加(基準通貨USD維持)',
          '購入者氏名・メール英字のみ・メール形式・電話は数字のみ'
        ],
        CH: [
          '加密结账：显示货币·预计扣款(USD)·汇款额(USDC/USDT/EURC FX) — 与卡片DP同UX',
          '商户加密设置新增显示货币（基准货币仍为USD）',
          '买家姓名·邮箱仅英文·邮箱格式·电话仅数字'
        ],
        TH: [
          'คริปโต: สกุลแสดง · ยอดเรียกเก็บ (USD) · ยอดโอน (USDC/USDT/EURC FX) — UX แบบ DP การ์ด',
          'ตั้งค่าคริปโตร้าน: เพิ่มสกุลแสดง (ฐานยังเป็น USD)',
          'ชื่อ/อีเมลภาษาอังกฤษ · รูปแบบอีเมล · โทรศัพท์ตัวเลขเท่านั้น'
        ]
      }
    },
    {
      version: '4.99',
      kind: 'minor',
      date: '2026-10-15',
      items: {
        KO: [
          '업체관리: 통합결제 URL·크립토 결제 URL 복사 버튼 — 클립보드 복사 및 「복사되었습니다.」안내 (결제 URL과 동일)'
        ],
        EN: [
          'Company admin: Unified payment URL & crypto payment URL copy — clipboard +「Copied.」toast (same as payment URL)'
        ],
        JP: [
          '業者管理: 統合決済URL・クリプト決済URLのコピー — クリップボード＋「コピーしました。」(決済URLと同様)'
        ],
        CH: [
          '企业管理：统一支付URL·加密支付URL复制 — 剪贴板＋「已复制。」（与支付URL相同）'
        ],
        TH: [
          'จัดการร้าน: คัดลอก URL รวม/คริปโต — คลิปบอร์ด＋「คัดลอกแล้ว」(เหมือน URL ชำระเงิน)'
        ]
      }
    },
    {
      version: '4.98',
      kind: 'minor',
      date: '2026-10-15',
      items: {
        KO: [
          '크립토 「입금 주소 받기」버튼: 그레이 파스텔 톤 배경'
        ],
        EN: [
          'Crypto「Get deposit address」button: gray pastel background'
        ],
        JP: [
          'クリプト「入金アドレスを表示」ボタン: グレーパステル背景'
        ],
        CH: [
          '加密「获取充值地址」按钮：灰色柔和背景'
        ],
        TH: [
          'ปุ่มคริปโต「รับที่อยู่ฝาก」: พื้นหลังเทาพาสเทล'
        ]
      }
    },
    {
      version: '4.97',
      kind: 'minor',
      date: '2026-10-15',
      items: {
        KO: [
          '크립토 결제: 송금 지갑 선택 UI 제거 — 자산·네트워크 후 입금 주소·QR만 (원클릭/딥링크 보류)'
        ],
        EN: [
          'Crypto checkout: removed sending-wallet picker — asset·network then deposit address·QR only (deep-link deferred)'
        ],
        JP: [
          'クリプト決済: 送金ウォレット選択UIを削除 — 資産・NWの後は入金アドレス・QRのみ'
        ],
        CH: [
          '加密结账：移除汇款钱包选择 — 资产·网络后仅显示充值地址·QR'
        ],
        TH: [
          'คริปโต: ลบตัวเลือกกระเป๋าโอน — เหลือสินทรัพย์·เครือข่ายแล้วที่อยู่ฝาก·QR'
        ]
      }
    },
    {
      version: '4.96',
      kind: 'minor',
      date: '2026-10-15',
      items: {
        KO: [
          '크립토 결제: 「나의 송금 지갑 선택 (OTHER=기타)」로 표기 명확화(고객 송금용 지갑 · 5개국어)'
        ],
        EN: [
          'Crypto checkout: label clarified to「Select my sending wallet (OTHER=other)」· 5 languages'
        ],
        JP: [
          'クリプト決済: 「送金ウォレットを選択（OTHER=その他）」に表記明確化 · 5言語'
        ],
        CH: [
          '加密结账：标题改为「选择我的汇款钱包（OTHER=其他）」· 5语'
        ],
        TH: [
          'คริปโต: เปลี่ยนชื่อเป็น「เลือกกระเป๋าโอนของฉัน (OTHER=อื่นๆ)」· 5 ภาษา'
        ]
      }
    },
    {
      version: '4.95',
      kind: 'minor',
      date: '2026-10-15',
      items: {
        KO: [
          '크립토 자산 선택: 기존 큰 타일 복원(1~3개), 1개면 가로 전체 폭 · 지갑 5열 축소는 유지'
        ],
        EN: [
          'Crypto asset tiles restored to large layout (1–3); single asset fills full width · wallet 5-col kept'
        ],
        JP: [
          'クリプト資産タイルを従来の大サイズに復帰(1〜3)。1個時は全幅 · ウォレット5列は維持'
        ],
        CH: [
          '加密资产瓦片恢复大尺寸(1–3个)；仅1个时铺满宽度 · 钱包5列保持'
        ],
        TH: [
          'ช่องสินทรัพย์คริปโตกลับขนาดใหญ่ (1–3) ถ้ามีอันเดียวเต็มความกว้าง · คงแถวกระเป๋า 5'
        ]
      }
    },
    {
      version: '4.94',
      kind: 'minor',
      date: '2026-10-15',
      items: {
        KO: [
          '크립토 지갑 타일: 한 줄 5개(5+4 두 줄) 축소 그리드',
          '통합·크립토 결제창 브라우저 탭 파비콘: 카드와 동일 총본사 브랜드 파비콘 적용'
        ],
        EN: [
          'Crypto wallet tiles: 5 per row (5+4 two-line) compact grid',
          'Unified/crypto checkout tab favicon: same HQ brand favicon as card pay'
        ],
        JP: [
          'クリプトウォレットタイル: 1行5個(5+4の2行)コンパクト',
          '統合・クリプト画面のタブfavicon: カードと同じ総本社ブランド'
        ],
        CH: [
          '加密钱包瓦片：每行 5 个（5+4 两行）紧凑网格',
          '整合/加密结账页签 favicon：与卡页相同总本社品牌'
        ],
        TH: [
          'ช่องกระเป๋าคริปโต: แถวละ 5 (5+4 สองแถว) แบบกระชับ',
          'favicon แท็บหน้ารวม/คริปโต: ใช้แบรนด์สำนักงานใหญ่เหมือนบัตร'
        ]
      }
    },
    {
      version: '4.93',
      kind: 'minor',
      date: '2026-10-15',
      items: {
        KO: [
          '크립토 결제창 UI: 카드(URL결제)와 동일 pay-shell·행 레이아웃·이름 분할·연락처·파란 결제 버튼',
          '이질감 제거 — Bootstrap·pay-inline.css 공용, 선택 타일·입금 단계도 동일 톤'
        ],
        EN: [
          'Crypto checkout UI aligned with card URL pay: same pay-shell, row layout, name split, contact fields, blue pay button',
          'Shared Bootstrap·pay-inline.css; asset tiles and deposit step match the card tone'
        ],
        JP: [
          'クリプト画面UIをカード(URL決済)と統一: pay-shell・行レイアウト・氏名分割・連絡先・青い決済ボタン',
          'Bootstrap・pay-inline.css共用。選択タイル・入金段階も同トーン'
        ],
        CH: [
          '加密结账 UI 与卡页(URL支付)统一：同一 pay-shell、行布局、姓名分栏、联系方式、蓝色支付按钮',
          '共用 Bootstrap·pay-inline.css；资产选择与入金步骤同风格'
        ],
        TH: [
          'UI คริปโตให้เหมือนบัตร (URL): pay-shell แถวฟอร์ม ชื่อแยก ติดต่อ ปุ่มน้ำเงิน',
          'ใช้ Bootstrap·pay-inline.css ร่วม โทนเลือกสินทรัพย์และฝากเงินเหมือนบัตร'
        ]
      }
    },
    {
      version: '4.92',
      kind: 'minor',
      date: '2026-10-15',
      items: {
        KO: [
          '크립토 결제: ①구매자·금액 → ②자산·네트워크·지갑 → ③입금주소 (카드와 동일 이메일·성명·국가·전화·배송 Y/N)',
          '통합수단선택 「결제 수단」제목 제거 · 로고 HTML 폴백 · API prepare buyer 필수와 동일'
        ],
        EN: [
          'Crypto checkout: ①buyer·amount → ②asset·network·wallet → ③deposit (same email/name/country/phone/shipping Y/N as card)',
          'Removed「Payment method」title on means page · logo HTML fallback · same API buyer required fields'
        ],
        JP: [
          'クリプト決済: ①購入者・金額 → ②資産・NW・ウォレット → ③入金 (カードと同じメール・氏名・国・電話・配送 Y/N)',
          '統合画面の「お支払い方法」見出し削除 · ロゴHTMLフォールバック · API buyer必須同一'
        ],
        CH: [
          '加密支付：①买家·金额 → ②资产·网络·钱包 → ③充值地址（与卡页相同邮箱·姓名·国家·电话·配送 Y/N）',
          '整合页去掉「支付方式」标题 · logo HTML 回退 · API buyer 必填一致'
        ],
        TH: [
          'คริปโต: ①ผู้ซื้อ·จำนวน → ②สินทรัพย์·เครือข่าย·กระเป๋า → ③ที่อยู่ฝาก (อีเมล·ชื่อ·ประเทศ·โทร·ที่อยู่ Y/N เหมือนบัตร)',
          'ลบหัวข้อ「วิธีชำระ」หน้ารวม · โลโก้ HTML สำรอง · buyer API บังคับเหมือนกัน'
        ]
      }
    },
    {
      version: '4.91',
      kind: 'minor',
      date: '2026-10-15',
      items: {
        KO: [
          '통합·크립토 결제창: 카드와 동일 로고·안내문구·다국어(JPN/KOR/ENG/CHN/THA) UI',
          '웹결제「통합결제 안내」·크립토설정「크립토 안내」별도 편집(기본/직접입력/비활성)'
        ],
        EN: [
          'Unified/crypto checkout: same logo · notice · lang menu UI as card (JPN/KOR/ENG/CHN/THA)',
          'Separate editable「Unified notice」and「Crypto notice」(Default / Active / Off)'
        ],
        JP: [
          '統合・クリプト画面: カードと同じロゴ・案内・多言語(JPN/KOR/ENG/CHN/THA) UI',
          'ウェブ「統合案内」・クリプト「クリプト案内」を別編集(基本/直接入力/非活性)'
        ],
        CH: [
          '整合/加密结账：与卡页相同的 logo·提示·多语言(JPN/KOR/ENG/CHN/THA) UI',
          '网页「整合提示」与加密「加密提示」可分别编辑（默认/直接输入/关闭）'
        ],
        TH: [
          'หน้ารวม/คริปโต: UI โลโก้·ข้อความ·เมนูภาษาเหมือนบัตร (JPN/KOR/ENG/CHN/THA)',
          'แก้ไข「ข้อความรวม」กับ「ข้อความคริปโต」แยก (ค่าเริ่ม/พิมพ์เอง/ปิด)'
        ]
      }
    },
    {
      version: '4.90',
      kind: 'minor',
      date: '2026-10-15',
      items: {
        KO: [
          '결제 URL 분리: /checkout=카드 · /checkout-crypto=크립토 · /checkout-all=통합(수단선택)',
          '웹결제「통합결제 URL」·크립토설정「크립토 결제 URL」자동표시(활성 시 파스텔) · 통합페이지 가운데정렬·주의문구·다국어'
        ],
        EN: [
          'Payment URLs split: /checkout=card · /checkout-crypto=crypto · /checkout-all=unified means',
          'Web-pay「Unified URL」· crypto card「Crypto URL」auto (pastel when active) · centered means page + notice + i18n'
        ],
        JP: [
          '決済URL分離: /checkout=カード · /checkout-crypto=クリプト · /checkout-all=統合',
          'ウェブ「統合決済URL」·クリプト「クリプト決済URL」自動(有効時パステル) · 統合画面中央寄せ·注意·多言語'
        ],
        CH: [
          '支付 URL 分离：/checkout=卡 · /checkout-crypto=加密 · /checkout-all=整合选方式',
          '网页「整合支付 URL」·加密卡片「加密支付 URL」自动(启用时粉彩) · 整合页居中·注意·多语言'
        ],
        TH: [
          'แยก URL: /checkout=บัตร · /checkout-crypto=คริปโต · /checkout-all=รวมเลือกวิธี',
          'ชำระเว็บ「URL รวม」·คริปโต「URL คริปโต」อัตโนมัติ(พาสเทลเมื่อเปิด) · หน้ารวมจัดกลาง·คำเตือน·หลายภาษา'
        ]
      }
    },
    {
      version: '4.89',
      kind: 'minor',
      date: '2026-10-15',
      items: {
        KO: [
          '웹결제 「크립토 로고」: 웹결제 로고 따름(기본)·미활성 — 크립토·수단선택 상단에 동일 로고 적용',
          '미활성 시 크립토 결제창 상단 로고 미노출(별도 업로드 없음)'
        ],
        EN: [
          'Web-pay “Crypto logo”: Follow web-pay logo (default) or Inactive — same logo on crypto/means pages',
          'Inactive hides crypto header logo (no separate upload)'
        ],
        JP: [
          'ウェブ決済「クリプトロゴ」: ウェブ決済ロゴに従う(既定)/非活性 — クリプト・手段選択上部に同ロゴ',
          '非活性時はクリプト画面上部ロゴ非表示（別アップロードなし）'
        ],
        CH: [
          '网页支付「加密货币 Logo」：跟随网页支付 logo（默认）/未启用 — 加密与方式选择页同 logo',
          '未启用时加密页顶部不显示 logo（无单独上传）'
        ],
        TH: [
          'ชำระเว็บ「โลโก้คริปโต」: ตามโลโก้ชำระเว็บ(ค่าเริ่ม)/ไม่ใช้งาน — ใช้โลโก้เดียวกันที่หน้าคริปโต/เลือกวิธี',
          'ไม่ใช้งานจะไม่แสดงโลโก้หัวหน้าคริปโต (ไม่อัปโหลดแยก)'
        ]
      }
    },
    {
      version: '4.88',
      kind: 'minor',
      date: '2026-10-14',
      items: {
        KO: [
          'URL 결제: 카드·크립토 모두 활성이면 수단 선택, 한쪽만이면 해당 창 직행',
          '크립토창: 지갑 OTHER · 입금주소 QR+COPY · 「송금 완료 · 입금 확인」분홍 CTA'
        ],
        EN: [
          'URL pay: means chooser when card+crypto both on; otherwise open that means directly',
          'Crypto checkout: wallet OTHER · deposit QR+COPY · pink 「I sent it · Check deposit」 CTA'
        ],
        JP: [
          'URL決済: カード・クリプト両方ONなら手段選択、片方のみなら直進',
          'クリプト画面: ウォレットOTHER · 入金QR+COPY · ピンク「送金完了 · 入金確認」'
        ],
        CH: [
          'URL 支付：卡与加密均启用时先选方式，仅一种则直进',
          '加密货币页：钱包 OTHER · 入金二维码+COPY · 粉色「已汇出 · 确认入金」'
        ],
        TH: [
          'URL pay: เลือกวิธีเมื่อเปิดบัตร+คริปโตทั้งคู่ ถ้าเปิดอย่างเดียวเข้าหน้านั้นเลย',
          'หน้าคริปโต: กระเป๋า OTHER · QR+COPY · ปุ่มชมพู「โอนแล้ว · ตรวจยอดฝาก」'
        ]
      }
    },
    {
      version: '4.87',
      kind: 'minor',
      date: '2026-10-14',
      items: {
        KO: [
          '결제·URL 크립토: 설정저장·목록 비고(수정/삭제)·더블확인·Google OTP(수취지갑·삭제)',
          '업체관리 크립토카드: 하늘색 파스텔 구분 + 저장 시 OTP'
        ],
        EN: [
          'Pay·URL crypto: settings save, Notes (edit/delete), double confirm, Google OTP (wallet/delete)',
          'Company admin crypto card: sky pastel highlight + OTP on save'
        ],
        JP: [
          '決済・URLクリプト: 設定保存・備考(修正/削除)・二重確認・Google OTP(受取/削除)',
          '業者管理クリプトカード: 水色パステル区分 + 保存時OTP'
        ],
        CH: [
          '支付·URL 加密货币：设置保存、备注(修改/删除)、双重确认、Google OTP（收款钱包/删除）',
          '公司管理加密货币卡片：天蓝粉彩区分 + 保存时 OTP'
        ],
        TH: [
          'คริปโต Pay·URL: บันทึกตั้งค่า · หมายเหตุ(แก้ไข/ลบ) · ยืนยันสองครั้ง · Google OTP (กระเป๋ารับ/ลบ)',
          'การ์ดคริปโตจัดการร้าน: สีพาสเทลฟ้า + OTP เมื่อบันทึก'
        ]
      }
    },
    {
      version: '4.86',
      kind: 'minor',
      date: '2026-10-14',
      items: {
        KO: [
          '가맹 크립토 보증금: 「본사정책 따름」이면 수수료·리스크 CRYPTO 기본 보류율(롤링%·일수) 적용',
          '업체관리·결제·URL 크립토설정 동일 필드(보증금 정책·%·보류일)·다국어 5개'
        ],
        EN: [
          'Merchant crypto reserve: 「Follow HQ」 uses Fees & risk CRYPTO default hold (rolling % · days)',
          'Company admin and Pay·URL crypto settings share the same fields; 5-language i18n'
        ],
        JP: [
          '加盟クリプト保証金:「本社ポリシーに従う」で手数料・リスク CRYPTO 基本保留率(ローリング%・日数)を適用',
          '業者管理・決済・URLクリプト設定で同一項目・5言語'
        ],
        CH: [
          '商户加密货币保证金：「遵循总部」时采用手续费与风险 CRYPTO 默认留存率（滚动%·天数）',
          '公司管理与支付·URL 加密货币设置共用字段；五语'
        ],
        TH: [
          'เงินประกันคริปโตร้าน:「ตามนโยบาย HQ」ใช้ อัตราพักเริ่มต้น CRYPTO ในค่าธรรมเนียมและความเสี่ยง (% โรล·วัน)',
          'หน้าจัดการร้านกับคริปโต Pay·URL ใช้ฟิลด์เดียวกัน · 5 ภาษา'
        ]
      }
    },
    {
      version: '4.85',
      kind: 'minor',
      date: '2026-10-14',
      items: {
        KO: [
          '수수료·리스크 CRYPTO: 매입/에스크로/인증 수수료를 상단 분리 입력에서 과금 테이블 행으로 이동'
        ],
        EN: [
          'Fees & risk CRYPTO: moved acquisition/escrow/auth fees from top fields into the billing tier table'
        ],
        JP: [
          '手数料・リスク CRYPTO: 買取/エスクロー/認証手数料を上部入力から課金テーブル行へ移動'
        ],
        CH: [
          '手续费与风险 CRYPTO：收购/托管/认证手续费从上部分离输入移入计费表行'
        ],
        TH: [
          'ค่าธรรมเนียมและความเสี่ยง CRYPTO: ย้ายค่า acquisition/escrow/auth จากช่องบนไปแถวตารางคิดค่า'
        ]
      }
    },
    {
      version: '4.84',
      kind: 'minor',
      date: '2026-10-14',
      items: {
        KO: [
          '크립토 입금확정 통보: ICOPAY→NOTI(/noti/crypto)→가맹 Callback(기존 Comp-Id·JPAY 스키마)',
          '수신통보 URL 안내·운영계약 문서(ICOPAY_CRYPTO_NOTI)·NOTI 운영매뉴얼 CRYPTO 추가'
        ],
        EN: [
          'Crypto deposit confirm notify: ICOPAY→NOTI(/noti/crypto)→merchant Callback (existing Comp-Id, JPAY schema)',
          'Inbound-notify help text · ICOPAY_CRYPTO_NOTI contract · NOTI ops manual CRYPTO section'
        ],
        JP: [
          'クリプト入金確定通知: ICOPAY→NOTI(/noti/crypto)→加盟Callback(既存Comp-Id・JPAYスキーマ)',
          '受信通知案内・契約文書・NOTI運用マニュアル CRYPTO 追加'
        ],
        CH: [
          '加密入金确认通知：ICOPAY→NOTI(/noti/crypto)→商户 Callback（既有 Comp-Id、JPAY 模式）',
          '接收通知说明·契约文档·NOTI 运营手册 CRYPTO'
        ],
        TH: [
          'แจ้งยืนยันคริปโต: ICOPAY→NOTI(/noti/crypto)→Callback ร้าน (Comp-Id เดิม·สคีมา JPAY)',
          'ข้อความ URL รับแจ้ง · สัญญา ICOPAY_CRYPTO_NOTI · คู่มือ NOTI CRYPTO'
        ]
      }
    },
    {
      version: '4.83',
      kind: 'minor',
      date: '2026-10-14',
      items: {
        KO: [
          '정산리포트 FIAT|CRYPTO 서버 필터·채널 행 분리(집계/실시/집계표)',
          '일별결제 전체 조회 시 일자+채널 행 분리(일별수수료와 동일 규칙)'
        ],
        EN: [
          'Settlement report FIAT|CRYPTO server filter and channel row split (AGG/EXE/SUM)',
          'Daily pay: day+channel row split on “all channels” (same rule as daily fee)'
        ],
        JP: [
          '精算レポート FIAT|CRYPTO サーバフィルタ・チャネル行分割(集計/実施/集計表)',
          '日別決済: 全チャネル時に日付+チャネル行分割(日別手数料と同一)'
        ],
        CH: [
          '结算报表 FIAT|CRYPTO 服务端筛选与通道分行（汇总/执行/汇总表）',
          '按日支付：全部通道时按日+通道分行（同按日手续费）'
        ],
        TH: [
          'รายงานเคลียร์ริ่ง กรอง FIAT|CRYPTO ฝั่งเซิร์ฟเวอร์ และแยกแถวช่อง (AGG/EXE/SUM)',
          'ชำระรายวัน: แยกแถววัน+ช่องเมื่อเลือกทั้งหมด (กฎเดียวกับค่าธรรมเนียมรายวัน)'
        ]
      }
    },
    {
      version: '4.82',
      kind: 'minor',
      date: '2026-10-14',
      items: {
        KO: [
          'CRYPTO 수수료관리 변경이력(FIAT와 동일·채널 분리), 가맹 크립토 카드 차지백(기존 유형·USDC/EURC 통화)',
          '일별·수수료·정산 리포트 FIAT|CRYPTO 필터·행 분리',
          '본사 네트워크별 가스피 마스터·출금 시 가스/정산수수료/reserve 차감(조직%와 별개)'
        ],
        EN: [
          'CRYPTO commission change history (same depth as FIAT, by channel); merchant crypto card chargeback (saved types + USDC/EURC)',
          'Daily / fee / settlement reports: FIAT|CRYPTO filter and row split',
          'HQ per-network gas fee master; deduct gas/settlement fee/reserve on payout (separate from org %)'
        ],
        JP: [
          'CRYPTO手数料変更履歴(FIAT同等・チャネル分離)、加盟クリプトカードのチャージバック(保存類型・USDC/EURC)',
          '日別・手数料・精算レポート FIAT|CRYPTO フィルタ・行分割',
          '本社ネットワーク別ガス費マスタ・出金時にガス/精算手数料/reserve差引(組織%と別)'
        ],
        CH: [
          'CRYPTO 手续费变更历史（同 FIAT、按通道）；商户加密卡拒付（已存类型 + USDC/EURC）',
          '按日/手续费/结算报表 FIAT|CRYPTO 筛选与分行',
          '总部按网络 Gas 费主数据；出款扣 Gas/结算费/reserve（与组织%分开）'
        ],
        TH: [
          'ประวัติค่าธรรมเนียม CRYPTO (ลึกเท่า FIAT แยกช่อง); chargeback บนการ์ดคริปโต (ประเภทที่บันทึก + USDC/EURC)',
          'รายงานรายวัน/ค่าธรรมเนียม/เคลียร์ริ่ง: กรอง FIAT|CRYPTO และแยกแถว',
          'มาสเตอร์ค่าแก๊สรายเครือข่าย HQ; หัก gas/ค่าธรรมเนียมเคลียร์/reserve ตอนจ่าย (แยกจาก org %)'
        ]
      }
    },
    {
      version: '4.81',
      kind: 'minor',
      date: '2026-10-14',
      items: {
        KO: [
          '수수료 채널 FIAT|CRYPTO: 기본수수료·수수료관리 탭, CRYPTO 매입/에스크로/인증 수수료',
          '가맹 크립토 수수료 슬롯(본사정책 따름) 자동 부여, 크립토전용 시 FIAT 슬롯 비활성',
          '크립토 확정입금 시 수수료 과금(승인 성공과 동일)·결제내역 연동'
        ],
        EN: [
          'Fee channels FIAT|CRYPTO: HQ policy + commission list tabs; CRYPTO acquisition/escrow/auth fees',
          'Merchant CRYPTO fee slot auto-assign (follow HQ); disable FIAT slot when crypto-only',
          'Charge CRYPTO fees on confirmed deposit (same as approve success) + pay-list link'
        ],
        JP: [
          '手数料チャネル FIAT|CRYPTO: 基本手数料・手数料管理タブ、CRYPTO買収/エスクロー/認証手数料',
          '加盟CRYPTO手数料スロット自動付与、CRYPTO専用時はFIATスロット無効',
          'CRYPTO入金確定時に手数料課金(承認成功と同等)・決済明細連携'
        ],
        CH: [
          '手续费通道 FIAT|CRYPTO：总部政策与手续费管理选项卡；CRYPTO 收购/托管/认证费',
          '商户 CRYPTO 手续费槽位自动分配；仅加密时禁用 FIAT 槽位',
          '确认入金时收取 CRYPTO 手续费（同审批成功）并关联支付明细'
        ],
        TH: [
          'ช่องค่าธรรมเนียม FIAT|CRYPTO: แท็บนโยบาย HQ และรายการค่าธรรมเนียม; ค่า acquisition/escrow/auth ของ CRYPTO',
          'กำหนดช่องค่าธรรมเนียม CRYPTO ของร้านอัตโนมัติ; ปิดช่อง FIAT เมื่อใช้คริปโตอย่างเดียว',
          'คิดค่าธรรมเนียม CRYPTO เมื่อยืนยันเงินเข้า (เหมือนอนุมัติสำเร็จ) และเชื่อมรายการชำระ'
        ]
      }
    },
    {
      version: '4.80',
      kind: 'minor',
      date: '2026-10-13',
      items: {
        KO: [
          'Google OTP: 6자리 입력 후 「확인」으로만 진행(미완성 입력·조기 실행 방지)',
          '대표수탁지갑 삭제 API 호출 보강·캐시 갱신, 같은 자산·네트워크는 대표 1건만 유지(기존 대표 해제 안내)'
        ],
        EN: [
          'Google OTP: proceed only via Confirm after all 6 digits (blocks premature submit)',
          'Custody delete API call hardened + cache bump; only one primary per asset·network (with demote notice)'
        ],
        JP: [
          'Google OTP: 6桁入力後「確認」でのみ進行(未完成・早期実行防止)',
          '代表カストディ削除API強化・キャッシュ更新、同一資産・ネットワークは代表1件のみ'
        ],
        CH: [
          'Google OTP：输满 6 位后须点「确认」才继续（防止未完成即执行）',
          '代表托管删除 API 加固并刷新缓存；同资产·网络仅保留一个代表'
        ],
        TH: [
          'Google OTP: ดำเนินการต่อเมื่อกรอกครบ 6 หลักแล้วกดยืนยันเท่านั้น',
          'เสริม API ลบกระเป๋าดูแล + รีเฟรชแคช; ตัวแทนได้เพียง 1 ต่อสินทรัพย์·เครือข่าย'
        ]
      }
    },
    {
      version: '4.79',
      kind: 'minor',
      date: '2026-10-12',
      items: {
        KO: [
          '대표수탁지갑 QR: CDN(qrcode@1.5.4) 404로 생성이 실패하던 문제 — qrcode.min.js를 정적 site에 포함해 로컬 로드로 복구'
        ],
        EN: [
          'Custody QR: fix generation failure from CDN 404 (qrcode@1.5.4) by shipping qrcode.min.js on admin static and loading locally'
        ],
        JP: [
          '代表カストディQR: CDN(qrcode@1.5.4)404で生成失敗していた問題を、静的siteにqrcode.min.jsを同梱して復旧'
        ],
        CH: [
          '代表托管二维码：CDN(qrcode@1.5.4) 404 导致无法生成 — 将 qrcode.min.js 放入静态站本地加载'
        ],
        TH: [
          'QR กระเป๋าดูแล: แก้ CDN (qrcode@1.5.4) 404 โดยใส่ qrcode.min.js ใน static และโหลดในเครื่อง'
        ]
      }
    },
    {
      version: '4.78',
      kind: 'minor',
      date: '2026-10-12',
      items: {
        KO: [
          '대표수탁지갑: 등록 주소 행·주소 칸·네트워크 뱃지를 네트워크 로고색 파스텔로 표시(예: BEP20 노랑) — 네트워크별 시각 구분'
        ],
        EN: [
          'Primary custody: registered address rows, address cells, and network badges use logo pastel colors (e.g. BEP20 yellow) for network distinction'
        ],
        JP: [
          '代表カストディ: 登録住所の行・住所欄・ネットワークバッジをロゴ色パステルで表示（例: BEP20黄）'
        ],
        CH: [
          '代表托管：已登记地址行、地址格、网络徽章按 Logo 色柔和显示（如 BEP20 黄）'
        ],
        TH: [
          'กระเป๋าดูแลหลัก: แถวที่อยู่/ช่องที่อยู่/ป้ายเครือข่ายใช้สีพาสเทลตามโลโก้ (เช่น BEP20 เหลือง)'
        ]
      }
    },
    {
      version: '4.77',
      kind: 'minor',
      date: '2026-10-12',
      items: {
        KO: [
          '대표수탁지갑·가맹 수취: 네트워크를 아이콘 없이 글자만 표시하는 통일 드롭다운(select)으로 변경 — 네트워크별 아이콘 크기 불일치 해소'
        ],
        EN: [
          'Primary custody / merchant receive: network picker is a uniform text-only dropdown (no icons) — fixes uneven icon sizes'
        ],
        JP: [
          '代表カストディ・加盟受取: ネットワークをアイコンなし文字のみの統一ドロップダウンに変更 — アイコンサイズ不一致を解消'
        ],
        CH: [
          '代表托管/商户收款：网络改为统一纯文字下拉（无图标）— 消除图标大小不一'
        ],
        TH: [
          'กระเป๋าดูแลหลัก/รับร้านค้า: เลือกเครือข่ายเป็นดร็อปดาวน์ข้อความอย่างเดียว (ไม่มีไอคอน) — แก้ขนาดไอคอนไม่เท่ากัน'
        ]
      }
    },
    {
      version: '4.76',
      kind: 'minor',
      date: '2026-10-12',
      items: {
        KO: [
          '결제내역: 새로고침 앞 TH/JP/KR 표시 시간대 선택·거래시간 2줄 표시 복원(pg-view-display-tz.js 정적 누락)',
          '관리자 정적 site에 빠진 JS 일괄 동기화(표 리사이즈·대시보드·QR 등), hq-holiday-calendar 403 → 파일명 교체',
          '메뉴 다국어: 크립토내역·크립토정산·크립토설정·샌드박스내역·샌드박스통보 URL 라벨 추가'
        ],
        EN: [
          'Payment list: restore TH/JP/KR display-timezone control before Refresh and dual txn-time lines (missing pg-view-display-tz.js on static)',
          'Bulk-sync missing admin static JS (column resize, dashboard, QR, …); rename hq-holiday-calendar blocked by HTTP 403',
          'Menu i18n: Crypto deposits/settlement/settings and Sandbox history/notify URL labels'
        ],
        JP: [
          '決済一覧: 更新前のTH/JP/KR表示タイムゾーン・取引時刻2行表示を復元（静的pg-view-display-tz.js欠落）',
          '管理静的site欠落JS一括同期、hq-holiday-calendar 403をファイル名変更で回避',
          'メニュー多言語: クリプト入金/精算/設定・サンドボックス履歴/通報'
        ],
        CH: [
          '支付明细：恢复刷新前的 TH/JP/KR 显示时区与交易时间双行（静态缺少 pg-view-display-tz.js）',
          '批量同步缺失的管理端静态 JS；hq-holiday-calendar 403 改为新文件名',
          '菜单多语言：加密货币入金/结算/设置、沙箱明细/通知'
        ],
        TH: [
          'รายการชำระ: คืนตัวเลือกโซนเวลา TH/JP/KR ก่อนรีเฟรช และเวลาธุรกรรม 2 บรรทัด (ไฟล์ pg-view-display-tz.js หายจาก static)',
          'ซิงค์ JS static ที่ขาดทั้งชุด และเปลี่ยนชื่อ hq-holiday-calendar ที่โดน 403',
          'เมนูหลายภาษา: คริปโตฝาก/เคลียร์/ตั้งค่า และ sandbox ประวัติ/แจ้ง'
        ]
      }
    },
    {
      version: '4.75',
      kind: 'minor',
      date: '2026-10-12',
      items: {
        KO: [
          '결제내역: 성공·실패·취소 등 행·상태 뱃지 색상 복원 — 정적 경로에서 pg-ui.js가 HTTP 403으로 차단되어 icopay-pg-ui.js로 교체·배포'
        ],
        EN: [
          'Payment list: restore success/fail/cancel row and status badge colors — pg-ui.js was HTTP 403 on static path; served as icopay-pg-ui.js instead'
        ],
        JP: [
          '決済一覧: 成功・失敗・取消などの行・ステータスバッジ色を復元 — 静的パスで pg-ui.js が403のため icopay-pg-ui.js に差し替え'
        ],
        CH: [
          '支付明细：恢复成功/失败/取消等行与状态徽章颜色 — 静态路径上 pg-ui.js 被 403，改为部署 icopay-pg-ui.js'
        ],
        TH: [
          'รายการชำระ: คืนสีแถว/ป้ายสถานะ — pg-ui.js ถูก 403 บน static จึงเปลี่ยนเป็น icopay-pg-ui.js'
        ]
      }
    },
    {
      version: '4.74',
      kind: 'minor',
      date: '2026-10-12',
      items: {
        KO: [
          '결제내역·성공·실패·취소: 관리자 정적 경로에 열 카탈로그(JS) 누락으로 그리드가 비고 검색이 동작하지 않던 문제 수정',
          '배포: 정적 site 업로드 시 nginx 웹루트(/var/www/icopay)에도 동기화해 JAR만 올려도 카탈로그가 빠지지 않도록 함'
        ],
        EN: [
          'Payment / success / fail / cancel lists: fix missing column catalog JS on admin static path that left the grid empty and disabled search',
          'Deploy: sync SiteFiles to nginx web root (/var/www/icopay) so catalog JS is not missing when only the JAR was updated'
        ],
        JP: [
          '決済・成功・失敗・取消一覧: 管理静的パスの列カタログJS欠落でグリッド空・検索不能だった問題を修正',
          'デプロイ: 静的siteをnginxウェブルート(/var/www/icopay)にも同期しJARのみ更新時の欠落を防止'
        ],
        CH: [
          '支付/成功/失败/取消明细：修复管理端静态路径缺少列目录 JS 导致表格空白、搜索无效',
          '部署：SiteFiles 同步到 nginx 网站根目录(/var/www/icopay)，避免只更新 JAR 时目录文件缺失'
        ],
        TH: [
          'รายการชำระ/สำเร็จ/ล้มเหลว/ยกเลิก: แก้ไฟล์แคตตาล็อกคอลัมน์ JS หายจาก static แอดมิน ทำให้ตารางว่างและค้นหาไม่ได้',
          'Deploy: ซิงค์ SiteFiles ไปยัง nginx web root (/var/www/icopay) เพื่อไม่ให้แคตตาล็อกหายเมื่ออัปเดตแค่ JAR'
        ]
      }
    },
    {
      version: '4.73',
      kind: 'minor',
      date: '2026-10-12',
      items: {
        KO: [
          '결제내역: 기본 조회기간을 전일~당일로 복구(당일만 조회되던 문제), 노티 레이아웃 로드 누락 보완',
          '결제내역: 당월·당일 등 빠른기간 클릭 시 즉시 재조회, 거래일자 파라미터가 화면 입력값과 어긋나 0건 나오던 문제 수정'
        ],
        EN: [
          'Payment list: restore default date range to yesterday–today (was today-only); fix missing notify layout load',
          'Payment list: quick date (month/day) re-searches immediately; fix date params mismatch that returned 0 rows'
        ],
        JP: [
          '決済一覧: 初期期間を前日〜当日に復元(当日のみ問題)、ノティレイアウト読込漏れを修正',
          '決済一覧: 当月・当日などクイック期間クリックで即再検索、日付パラメータずれによる0件を修正'
        ],
        CH: [
          '支付明细：默认查询恢复为昨日起至今日（此前仅当日）；补上通知布局加载遗漏',
          '支付明细：点击当月/当日等快捷期间立即重新查询，修复日期参数不一致导致0条'
        ],
        TH: [
          'รายการชำระ: คืนช่วงวันที่เริ่มต้นเป็นเมื่อวาน–วันนี้ (เคยเหลือแค่วันนี้) และแก้โหลด layout แจ้งเตือนที่ขาด',
          'รายการชำระ: กดช่วงด่วน (เดือนนี้/วันนี้) แล้วค้นหาทันที แก้พารามิเตอร์วันที่ไม่ตรงจนได้ 0 รายการ'
        ]
      }
    },
    {
      version: '4.72',
      kind: 'minor',
      date: '2026-10-12',
      items: {
        KO: [
          'API·웹결제 상단 로고: 파일 선택 시 입력창에 파일명 표시, 업로드·최적화로 서버 URL 반영(선택 파일 유지·이벤트 위임 보강)'
        ],
        EN: [
          'API/web-pay header logo: show file name in the field on select; Upload & optimize fills the server URL (keep selected file; delegated events)'
        ],
        JP: [
          'API・ウェブ決済上部ロゴ: ファイル選択で入力欄にファイル名表示、アップロード・最適化でサーバーURL反映（選択保持・イベント委譲）'
        ],
        CH: [
          'API/网页支付顶部 logo：选择文件后在输入框显示文件名，上传并优化后填入服务器 URL（保留所选文件；事件委托加固）'
        ],
        TH: [
          'โลโก้หัว API/ชำระเว็บ: เลือกไฟล์แล้วขึ้นชื่อในช่อง อัปโหลดและปรับแล้วได้ URL เซิร์ฟเวอร์ (เก็บไฟล์ที่เลือก + event delegation)'
        ]
      }
    },
    {
      version: '4.71',
      kind: 'minor',
      date: '2026-10-12',
      items: {
        KO: [
          '「API 로고설정」을 웹결제 카드에서 「가맹 API 연동 채널」(모바일 결제창 아래)로 이동 — API/URL 설정 혼동 방지'
        ],
        EN: [
          'Moved “API logo settings” from Web payment card to Merchant API channels (below Mobile checkout) to avoid mixing API/URL settings'
        ],
        JP: [
          '「APIロゴ設定」をウェブ決済から「加盟API連携チャネル」(モバイル決済の下)へ移動 — API/URLの混同防止'
        ],
        CH: [
          '将「API logo 设置」从网页支付移至「商户 API 对接渠道」（移动结账下方），避免 API/URL 混淆'
        ],
        TH: [
          'ย้าย「ตั้งค่าโลโก้ API」จากการ์ดชำระเว็บไป「ช่อง API ร้าน」(ใต้หน้าชำระมือถือ) กันสับสน API/URL'
        ]
      }
    },
    {
      version: '4.70',
      kind: 'minor',
      date: '2026-10-12',
      items: {
        KO: [
          '가맹 웹결제 카드에 「API 로고설정」추가 — API/embed 결제창 전용(미활성·웹결제 로고 따름·기본·HTML·활성)',
          'entry=merchant_api 일 때 API 로고설정이 활성(또는 웹결제 따름)이면 URL과 같이 상단 로고 노출'
        ],
        EN: [
          'Merchant web-pay card: new “API logo settings” for API/embed only (Disabled / Follow web-pay / Default / HTML / Active)',
          'On entry=merchant_api, show header logo like URL when API logo is Active (or follows web-pay)'
        ],
        JP: [
          '加盟ウェブ決済に「APIロゴ設定」追加 — API/embed専用(未活性・ウェブ決済に従う・基本・HTML・有効)',
          'entry=merchant_api でAPIロゴが有効(またはウェブ決済に従う)ならURL同様に上部ロゴ表示'
        ],
        CH: [
          '商户网页支付新增「API logo 设置」— 仅 API/embed（停用/跟随网页支付/默认/HTML/启用）',
          'entry=merchant_api 时若 API logo 启用（或跟随网页支付）则与 URL 一样显示顶部 logo'
        ],
        TH: [
          'การ์ดชำระเว็บร้าน: เพิ่ม「ตั้งค่าโลโก้ API」เฉพาะ API/embed (ปิด/ตามเว็บ/ค่าเริ่ม/HTML/เปิด)',
          'เมื่อ entry=merchant_api และโลโก้ API เปิด (หรือตามเว็บ) แสดงโลโก้หัวเหมือน URL'
        ]
      }
    },
    {
      version: '4.69',
      kind: 'minor',
      date: '2026-10-12',
      items: {
        KO: [
          '구매자입력 프리셋 동작 유지: 프리셋 ON이면 이메일·국가·전화·배송 잠금(자동 비활성 해제 없음)',
          '잠긴 항목 클릭 시 「구매자입력 프리셋을 비활성화하세요.」안내 — 저장 파라미터 우선 전송(잘림 방지)은 유지'
        ],
        EN: [
          'Keep buyer-input preset behavior: preset ON locks email·country·phone·shipping (no auto-clear)',
          'Clicking locked fields shows “Please set Buyer input preset to Inactive.” Priority save params kept'
        ],
        JP: [
          '購入者入力プリセット動作維持: ON時はメール・国・電話・配送をロック(自動非活性なし)',
          'ロック項目クリックで「プリセットを非活性に」案内。優先送信(欠落防止)は維持'
        ],
        CH: [
          '保留买家输入预设：开启时锁定邮箱·国家·电话·配送（不自动停用）',
          '点击锁定项提示「请将买家输入预设设为停用」；优先传参防截断仍保留'
        ],
        TH: [
          'คงพรีเซ็ตช่องผู้ซื้อ: เปิดแล้วล็อกอีเมล·ประเทศ·โทร·ที่อยู่ (ไม่ปิดอัตโนมัติ)',
          'คลิกช่องล็อกแล้วขึ้นข้อความให้ปิดพรีเซ็ต — ส่งพารามิเตอร์สำคัญก่อนยังคงอยู่'
        ]
      }
    },
    {
      version: '4.68',
      kind: 'minor',
      date: '2026-10-12',
      items: {
        KO: [
          '가맹 결제창 이메일·국가·전화 활성 저장이 pgBindings 잘림으로 되돌아가던 버그 수정(파라미터 우선 전송)',
          '개별 활성/비활성 변경 시 구매자입력 프리셋 자동 비활성 — 6000000064 이메일·국가·전화 활성 반영',
          '가맹 크립토 기본값: 사용=미사용, 허용자산·네트워크 비활성'
        ],
        EN: [
          'Fix merchant checkout email/country/phone Active not sticking (priority params before large pgBindings)',
          'Changing the four fields auto-clears buyer-input preset; merchant 6000000064 contact fields activated',
          'Merchant crypto default remains Unused with empty assets/networks'
        ],
        JP: [
          '加盟決済のメール・国・電話「活性」が保存後に戻る不具合を修正(pgBindingsより先に送信)',
          '4項目変更時に購入者入力プリセットを自動非活性。6000000064の連絡先を活性',
          '加盟クリプト既定は未使用・資産空のまま'
        ],
        CH: [
          '修复商户结账邮箱/国家/电话启用保存后回退（优先于大体积 pgBindings 传参）',
          '改四项时自动停用买家输入预设；6000000064 联系项已启用',
          '商户加密货币默认仍为未使用、资产为空'
        ],
        TH: [
          'แก้บั๊กเปิดใช้อีเมล/ประเทศ/โทรร้านแล้วเด้งกลับ (ส่งพารามิเตอร์ก่อน pgBindings ใหญ่)',
          'แก้ 4 ช่องแล้วพรีเซ็ตผู้ซื้อปิดอัตโนมัติ · เปิดติดต่อ 6000000064',
          'ค่าเริ่มต้นคริปโตร้านยังเป็นไม่ใช้·สินทรัพย์ว่าง'
        ]
      }
    },
    {
      version: '4.67',
      kind: 'minor',
      date: '2026-10-12',
      items: {
        KO: [
          '가맹 크립토 기본값: 사용=미사용, 허용자산·네트워크 비활성(빈값) — USDT/TRC20 자동 기본 제거',
          '미등록 가맹 조회·신규 저장 시에도 동일 기본 적용'
        ],
        EN: [
          'Merchant crypto defaults: Use=Unused; assets/networks empty (inactive) — no auto USDT/TRC20',
          'Same defaults for merchants with no crypto row yet'
        ],
        JP: [
          '加盟クリプト既定: 使用=未使用、資産・ネットワーク空(非活性) — USDT/TRC20自動既定を削除',
          '未登録加盟の照会・新規保存でも同既定'
        ],
        CH: [
          '商户加密货币默认：使用=未使用，资产/网络为空（停用）— 取消 USDT/TRC20 自动默认',
          '未登记商户查询与新建保存同样适用'
        ],
        TH: [
          'ค่าเริ่มต้นคริปโตร้าน: ใช้=ไม่ใช้ สินทรัพย์/เครือข่ายว่าง (ปิด) — ไม่ตั้ง USDT/TRC20 อัตโนมัติ',
          'ร้านที่ยังไม่มีแถวคริปโตก็ใช้ค่าเดียวกัน'
        ]
      }
    },
    {
      version: '4.66',
      kind: 'minor',
      date: '2026-10-12',
      items: {
        KO: [
          '가맹 웹결제·챗봇 로고 업로드: 허용 목표 기본 2MB(최소 512KB로 보정) — 과도한 소용량 목표(예: 21KB) 무시',
          '2MB 이하 원본은 재압축 없이 유지 · 성공 메시지「업로드 완료」로 명확화'
        ],
        EN: [
          'Merchant web-pay/chatbot logo upload: default 2MB target (floor 512KB) — ignores tiny targets (e.g. 21KB)',
          'Keep original when ≤2MB; clearer “Upload complete” success message'
        ],
        JP: [
          '加盟ウェブ決済・チャットロゴ: 目標既定2MB(下限512KB) — 過小さな目標(例21KB)を補正',
          '2MB以下は再圧縮せず保持 · 成功メッセージを明確化'
        ],
        CH: [
          '商户网页支付/聊天 logo：默认目标 2MB（下限 512KB）— 忽略过小目标（如 21KB）',
          '≤2MB 保留原图；成功提示改为「上传完成」'
        ],
        TH: [
          'โลโก้ร้านเว็บชำระ/แชท: เป้าหมายเริ่ม 2MB (ขั้นต่ำ 512KB) — ไม่ใช้เป้าเล็กเกิน (เช่น 21KB)',
          '≤2MB เก็บต้นฉบับ · ข้อความสำเร็จชัดเจนขึ้น'
        ]
      }
    },
    {
      version: '4.65',
      kind: 'minor',
      date: '2026-10-12',
      items: {
        KO: [
          '크립토 네트워크: 전체 리스트 → 드롭다운(접힘 시 선택 네트워크만 표시)',
          '네트워크 아이콘·행·주소 입력 크기 약 50% 축소(가맹 수취·대표수탁)'
        ],
        EN: [
          'Crypto network: full list → dropdown (collapsed shows selected network only)',
          'Network icons, rows and address fields ~50% smaller (merchant receive & custody)'
        ],
        JP: [
          'クリプトネットワーク: 全リスト→ドロップダウン(折りたたみ時は選択のみ)',
          'アイコン・行・住所入力を約50%縮小'
        ],
        CH: [
          '加密货币网络：完整列表→下拉（收起仅显示已选网络）',
          '图标、行高与地址栏约缩小 50%'
        ],
        TH: [
          'เครือข่ายคริปโต: รายการเต็ม→ดรอปดาวน์ (พับแล้วเห็นเฉพาะที่เลือก)',
          'ไอคอน แถว และช่องที่อยู่เล็กลงประมาณ 50%'
        ]
      }
    },
    {
      version: '4.64',
      kind: 'minor',
      date: '2026-10-12',
      items: {
        KO: [
          '크립토 허용자산: USDC·USDT·EURC 활성/비활성 — 활성만 네트워크·주소 입력',
          '크립토 사용: 사용/미사용 표시 · 정산에 보증금(%)·보증금보류일수 추가(USD)',
          '출금 큐에 보증금 차감액 반영'
        ],
        EN: [
          'Crypto assets: USDC·USDT·EURC enable/disable — address only when enabled',
          'Crypto use: Use/Unused labels · settle adds reserve(%) and reserve hold days (USD)',
          'Payout queue stores reserve deduction'
        ],
        JP: [
          'クリプト許可資産: USDC・USDT・EURC 有効/無効 — 有効時のみ住所入力',
          '使用: 使用/未使用表示 · 精算に保証金(%)・保留日数追加(USD)',
          '出金キューに保証金控除を反映'
        ],
        CH: [
          '加密货币允许资产：USDC·USDT·EURC 启用/停用 — 仅启用时填地址',
          '使用：使用/未使用 · 结算增加保证金(%)与保留天数(USD)',
          '出金队列反映保证金扣减'
        ],
        TH: [
          'สินทรัพย์คริปโต: USDC·USDT·EURC เปิด/ปิด — กรอกที่อยู่เมื่อเปิดเท่านั้น',
          'การใช้: ใช้/ไม่ใช้ · เพิ่มเงินประกัน(%) และวันพัก (USD)',
          'คิวจ่ายสะท้อนหักเงินประกัน'
        ]
      }
    },
    {
      version: '4.63',
      kind: 'minor',
      date: '2026-10-12',
      items: {
        KO: [
          '크립토 게이트: 결제수단(CARD/CRYPTO/BOTH) UI 제거 — 가맹 사용(Y/N)만으로 활성',
          '업체등록 미사용·영구정지 시 크립토 결제 차단(카드는 URL·PG 설정 우선)',
          '크립토 금액·수수료·한도·견적 기준통화 USD 고정(표시·prepare 검증)'
        ],
        EN: [
          'Crypto gate: removed CARD/CRYPTO/BOTH UI — enabled by merchant use Y/N only',
          'Org unused/permanent stop blocks crypto (card stays under URL/PG settings)',
          'Crypto amounts/fees/limits/quotes fixed to USD (UI + prepare validation)'
        ],
        JP: [
          'クリプトゲート: 決済手段(CARD/CRYPTO/BOTH)UI削除 — 加盟使用(Y/N)のみで有効',
          '業者未使用・永久停止時はクリプト決済遮断(カードはURL・PG設定優先)',
          'クリプト金額・手数料・限度・見積はUSD固定'
        ],
        CH: [
          '加密货币门控：移除 CARD/CRYPTO/BOTH UI — 仅按商户启用(Y/N)',
          '公司未使用/永久停用时阻断加密货币支付（卡片仍走 URL/PG 设置）',
          '加密货币金额/手续费/限额/报价固定为 USD'
        ],
        TH: [
          'เกตคริปโต: ลบ UI วิธีชำระ CARD/CRYPTO/BOTH — เปิดด้วยใช้ร้าน Y/N เท่านั้น',
          'ปิดใช้/หยุดถาวรของบริษัทจะบล็อกคริปโต (บัตรยังผ่าน URL/PG)',
          'จำนวน/ค่าธรรมเนียม/วงเงิน/ใบเสนอราคาคริปโตยึด USD'
        ]
      }
    },
    {
      version: '4.62',
      kind: 'minor',
      date: '2026-10-12',
      items: {
        KO: [
          '네트워크 선택 UI: Base·Arbitrum·BNB·Ethereum·OP·Polygon·Kaia·Tron·Solana·Stellar 로고·색톤 리스트',
          '가맹 수취: 허용자산 1개당 네트워크+주소 1세트(대표 주소만) — 대표수탁과 동일 패턴'
        ],
        EN: [
          'Network picker UI: logo+color list (Base·Arbitrum·BNB·Ethereum·OP·Polygon·Kaia·Tron·Solana·Stellar)',
          'Merchant receive: one network+address set per allowed asset (primary only) — same pattern as custody'
        ],
        JP: [
          'ネットワーク選択UI: ロゴ・色調リスト(Base・Arbitrum・BNB・Ethereum・OP・Polygon・Kaia・Tron・Solana・Stellar)',
          '加盟受取: 許可資産1つにつきネットワーク+住所1セット(代表のみ)'
        ],
        CH: [
          '网络选择 UI：Logo+色调列表（Base·Arbitrum·BNB·Ethereum·OP·Polygon·Kaia·Tron·Solana·Stellar）',
          '商户收款：每个允许资产一组网络+地址（仅代表）— 与托管相同'
        ],
        TH: [
          'UI เลือกเครือข่าย: รายการโลโก้+สี (Base·Arbitrum·BNB·Ethereum·OP·Polygon·Kaia·Tron·Solana·Stellar)',
          'ที่อยู่รับร้าน: สินทรัพย์ที่อนุญาต 1 ตัว = เครือข่าย+ที่อยู่ 1 ชุด (หลักเท่านั้น)'
        ]
      }
    },
    {
      version: '4.61',
      kind: 'minor',
      date: '2026-10-12',
      items: {
        KO: [
          '크립토: 자산 선택 후 네트워크 선택(선택 자산에 가능한 망만 표시)',
          '바이낸스 주요 네트워크 확장 — USDT 10·USDC 10·EURC 8 (TRC20/ERC20/BEP20/Polygon/Arbitrum/Optimism/AVAX/SOL/TON/Base 등)'
        ],
        EN: [
          'Crypto: select asset first, then network (only networks valid for selected assets)',
          'Binance major networks expanded — USDT 10 · USDC 10 · EURC 8 (TRC20/ERC20/BEP20/Polygon/Arbitrum/Optimism/AVAX/SOL/TON/Base, etc.)'
        ],
        JP: [
          'クリプト: 先に資産、次にネットワーク(選択資産で使える網のみ表示)',
          'バイナンス主要ネット拡張 — USDT10・USDC10・EURC8'
        ],
        CH: [
          '加密货币：先选资产再选网络（仅显示所选资产可用网络）',
          '扩展币安主要网络 — USDT 10 · USDC 10 · EURC 8'
        ],
        TH: [
          'คริปโต: เลือกสินทรัพย์ก่อน แล้วเลือกเครือข่าย (แสดงเฉพาะที่ใช้ได้)',
          'ขยายเครือข่ายหลัก Binance — USDT 10 · USDC 10 · EURC 8'
        ]
      }
    },
    {
      version: '4.60',
      kind: 'minor',
      date: '2026-10-12',
      items: {
        KO: [
          '대표수탁지갑: USDC·USDT·EURC 자산별 카드 분리(표시 순서 USDC→USDT→EURC)',
          '자산×네트워크별 「대표」수탁 지정 — 같은 네트워크에 여러 주소 등록 가능, 입금은 대표만 사용',
          '운영할 네트워크만 등록하면 됨(전 네트워크 사전 준비 불필요). 대표지정·삭제 OTP'
        ],
        EN: [
          'Primary custody: separate cards per USDC·USDT·EURC (order USDC→USDT→EURC)',
          'Set Primary custody per asset×network — multiple addresses allowed; deposits use Primary only',
          'Register only networks you operate (no need to prepare all). OTP for set-primary/delete'
        ],
        JP: [
          '代表カストディ: USDC・USDT・EURC資産別カード(表示順USDC→USDT→EURC)',
          '資産×ネットワークごとに「代表」指定—同一ネット複数住所可、入金は代表のみ',
          '運用ネットワークだけ登録で可。代表指定・削除にOTP'
        ],
        CH: [
          '代表托管：按 USDC·USDT·EURC 分卡片（顺序 USDC→USDT→EURC）',
          '按资产×网络设「代表」托管—同网络可多地址，入金仅用代表',
          '只登记运营网络即可。设代表/删除需 OTP'
        ],
        TH: [
          'กระเป๋าดูแลหลัก: แยกการ์ด USDC·USDT·EURC (ลำดับ USDC→USDT→EURC)',
          'ตั้ง「หลัก」ต่อสินทรัพย์×เครือข่าย — หลายที่อยู่ได้ ใช้หลักรับฝากเท่านั้น',
          'ลงทะเบียนเฉพาะเครือข่ายที่ใช้งาน ตั้งหลัก/ลบต้อง OTP'
        ]
      }
    },
    {
      version: '4.59',
      kind: 'minor',
      date: '2026-10-12',
      items: {
        KO: [
          '크립토: 네트워크·자산은 카탈로그 드롭다운 선택(직접 입력 아님)',
          '가맹 크립토: 허용자산·네트워크 다중 선택 시 조합별 수취 주소 칸 자동 생성·필수 입력'
        ],
        EN: [
          'Crypto: network and asset chosen from catalog dropdowns (not free text)',
          'Merchant crypto: multi-select assets/networks creates one required receive address per pair'
        ],
        JP: [
          'クリプト: ネットワーク・資産はカタログのドロップダウン選択(直接入力なし)',
          '加盟クリプト: 許可資産・ネットワーク複数選択で組合せごとの受取住所欄を自動生成・必須'
        ],
        CH: [
          '加密货币：网络与资产从目录下拉选择（非手输）',
          '商户加密：多选允许资产/网络后按组合自动生成并必填收款地址'
        ],
        TH: [
          'คริปโต: เลือกเครือข่าย·สินทรัพย์จากเมนูแคตตาล็อก (ไม่พิมพ์เอง)',
          'คริปโตร้าน: เลือกหลายสินทรัพย์/เครือข่ายแล้วสร้างช่องที่อยู่รับต่อคู่ และต้องกรอก'
        ]
      }
    },
    {
      version: '4.58',
      kind: 'minor',
      date: '2026-10-12',
      items: {
        KO: [
          '대표수탁지갑 추가·수정·삭제 시 Google OTP 6자리 필수(서버 검증)',
          '크립토설정에 대표수탁지갑 삭제 버튼 추가'
        ],
        EN: [
          'Primary custody wallet add/update/delete requires Google OTP (6 digits, server-verified)',
          'Delete button added on Crypto settings for custody wallets'
        ],
        JP: [
          '代表カストディの追加・修正・削除にGoogle OTP 6桁必須(サーバー検証)',
          'クリプト設定に代表カストディ削除ボタンを追加'
        ],
        CH: [
          '代表托管钱包新增/修改/删除须 Google OTP 6 位（服务端校验）',
          '加密货币设置增加代表托管钱包删除按钮'
        ],
        TH: [
          'เพิ่ม/แก้/ลบกระเป๋าดูแลหลักต้อง Google OTP 6 หลัก (ตรวจที่เซิร์ฟเวอร์)',
          'เพิ่มปุ่มลบกระเป๋าดูแลหลักในตั้งค่าคริปโต'
        ]
      }
    },
    {
      version: '4.57',
      kind: 'minor',
      date: '2026-10-12',
      items: {
        KO: [
          '크립토설정: 대표수탁지갑·가맹점 크립토 모두 「등록 폼 위 → 등록 목록 아래」',
          '가맹점 크립토설정 저장 시 하단 전체 목록에 즉시 표시·행 클릭으로 수정 로드'
        ],
        EN: [
          'Crypto settings: custody and merchant forms on top, registered lists below',
          'Merchant crypto saves appear in the bottom list; click a row to edit'
        ],
        JP: [
          'クリプト設定: 代表カストディ・加盟とも登録フォーム上・一覧下',
          '加盟クリプト保存後は下部一覧に表示、行クリックで編集読込'
        ],
        CH: [
          '加密货币设置：代表托管与商户均为「上方登记表单 → 下方已登记列表」',
          '保存商户加密设置后立即出现在下方列表，单击行加载编辑'
        ],
        TH: [
          'ตั้งค่าคริปโต: ฟอร์มลงทะเบียนด้านบน รายการด้านล่าง (กระเป๋าดูแลหลักและร้าน)',
          'บันทึกคริปโตร้านแล้วขึ้นรายการด้านล่าง คลิกแถวเพื่อแก้'
        ]
      }
    },
    {
      version: '4.56',
      kind: 'minor',
      date: '2026-10-12',
      items: {
        KO: [
          '크립토설정: 상단 「대표수탁지갑」(ICOPAY 입금)과 「가맹점 크립토설정」카드 분리',
          '업체등록·업체상세·내업체에 크립토설정 추가 — 가맹은 조회·QR만, 본사 크립토설정 저장 우선',
          '지갑 주소 더블클릭·가맹 화면 QR 미리보기로 주소 확인'
        ],
        EN: [
          'Crypto settings: top Primary custody wallet (ICOPAY deposit) vs Merchant crypto card',
          'Company register/detail/my-company crypto card — merchant view/QR only; HQ page wins on save',
          'Double-click address / inline QR preview to confirm wallets'
        ],
        JP: [
          'クリプト設定: 上部「代表カストディウォレット」(ICOPAY入金)と加盟クリプト設定を分離',
          '業者登録/詳細/自社にクリプト設定 — 加盟は照会・QRのみ、本社画面保存が優先',
          '住所ダブルクリック・QRプレビューで確認'
        ],
        CH: [
          '加密货币设置：顶部「代表托管钱包」(ICOPAY 入金)与商户加密设置卡片分离',
          '公司注册/详情/本公司增加加密设置 — 商户仅查看/二维码，总部页保存优先',
          '双击地址与二维码预览确认钱包'
        ],
        TH: [
          'ตั้งค่าคริปโต: แยกกระเป๋าดูแลหลัก (ฝาก ICOPAY) กับการตั้งค่าคริปโตของร้าน',
          'เพิ่มการ์ดคริปโตในลงทะเบียน/รายละเอียด/บริษัทฉัน — ร้านดู/QR เท่านั้น HQ มาก่อน',
          'ดับเบิลคลิกที่อยู่และดู QR เพื่อยืนยันกระเป๋า'
        ]
      },
      howTo: {
        KO: [
          {
            title: '대표수탁지갑·가맹 수취 지갑 등록',
            steps: [
              '본사정책 → 결제·URL → 크립토설정 → 대표수탁지갑에 ICOPAY 입금 주소 저장',
              '같은 화면 「가맹점 크립토설정」또는 업체등록/업체상세 「크립토설정」에 가맹 수취 주소 저장',
              '가맹점 로그인 → 내업체정보에서 주소·QR 조회(수정 불가)'
            ]
          }
        ],
        EN: [
          {
            title: 'Register custody and merchant wallets',
            steps: [
              'HQ Policy → Pay·URL → Crypto settings → save Primary custody wallet',
              'Same page Merchant crypto, or company register/detail Crypto card for merchant receive address',
              'Merchant login → My company: view address/QR only'
            ]
          }
        ],
        JP: [
          {
            title: '代表カストディ・加盟受取の登録',
            steps: [
              '本社政策→決済・URL→クリプト設定→代表カストディウォレットを保存',
              '同画面の加盟クリプト、または業者登録/詳細のクリプト設定で受取住所を保存',
              '加盟ログイン→自社情報で住所・QR照会（編集不可）'
            ]
          }
        ],
        CH: [
          {
            title: '登记代表托管与商户收款钱包',
            steps: [
              '总部政策→支付·URL→加密货币设置→保存代表托管钱包',
              '同页商户加密设置，或公司注册/详情加密设置保存收款地址',
              '商户登录→本公司信息查看地址/二维码（不可改）'
            ]
          }
        ],
        TH: [
          {
            title: 'ลงทะเบียนกระเป๋าดูแลหลักและกระเป๋ารับของร้าน',
            steps: [
              'นโยบาย HQ→ชำระ·URL→คริปโต→บันทึกกระเป๋าดูแลหลัก',
              'หน้าเดียวกันหรือลงทะเบียน/รายละเอียดบริษัท บันทึกที่อยู่รับของร้าน',
              'ร้านล็อกอิน→ข้อมูลบริษัทฉันดูที่อยู่/QR เท่านั้น'
            ]
          }
        ]
      }
    },
    {
      version: '4.55',
      kind: 'minor',
      date: '2026-10-06',
      items: {
        KO: [
          '가맹 연동 매뉴얼·키트: 샌드박스 시크릿은 prepare 후 complete(payUrl 금지), 확인은 샌드박스내역',
          '다른 가맹 배포 체크: 샌드박스 사용 활성·테스트 통보 URL 전용·라이브 키 혼용 금지'
        ],
        EN: [
          'Merchant kit/manuals: sandbox secret → prepare then complete (no payUrl); check Sandbox history',
          'Rollout: enable sandbox use, test-only notify URLs, never mix the live secret'
        ],
        JP: [
          '加盟マニュアル: サンドボックス鍵は prepare 後 complete（payUrl禁止）、確認はサンドボックス履歴',
          '他加盟配布: 使用有効化・テスト通報URLのみ・ライブ鍵混用禁止'
        ],
        CH: [
          '商户手册：沙箱密钥 prepare 后 complete（禁止 payUrl），核对沙箱明细',
          '向其他商户发放：启用沙箱、仅测试通知 URL、勿混用线上密钥'
        ],
        TH: [
          'คู่มือร้าน: คีย์ sandbox ให้ prepare แล้ว complete (ห้าม payUrl) ตรวจประวัติ sandbox',
          'ปล่อยร้านอื่น: เปิดใช้ sandbox, URL แจ้งทดสอบเท่านั้น, ห้ามปนคีย์ไลฟ์'
        ]
      },
      howTo: {
        KO: [
          {
            title: '다른 가맹에 샌드박스 배포',
            steps: [
              '연동·배포 → 가맹 API 출시 → 키·문서 → 샌드박스 시크릿 발급',
              '업체관리 → 결제통보 URL(SANDBOX) 활성, URL은 테스트 수신만',
              '가맹 서버 헤더=샌드박스 키, data.sandbox=true 이면 complete',
              '결제관리 → 샌드박스내역에서 확인 (결제내역이면 라이브 키)'
            ]
          }
        ],
        EN: [
          {
            title: 'Sandbox rollout to another merchant',
            steps: [
              'Integration & deploy → Merchant API launch → Keys & docs → Issue sandbox secret',
              'Company admin → Payment notify URL (SANDBOX) = Active; test receive URLs only',
              'Merchant header = sandbox key; if data.sandbox=true call complete',
              'Payments → Sandbox history (live list means the live key was used)'
            ]
          }
        ],
        JP: [
          {
            title: '他加盟へのサンドボックス配布',
            steps: [
              '連携・デプロイ→加盟API出市→キー・文書→サンドボックス鍵発行',
              '業者管理→決済通報URL(SANDBOX)有効、URLはテスト受信用のみ',
              '加盟ヘッダ=サンドボックス鍵、sandbox=true なら complete',
              '決済管理→サンドボックス履歴（決済一覧ならライブ鍵）'
            ]
          }
        ],
        CH: [
          {
            title: '向其他商户发放沙箱',
            steps: [
              '联动与部署→商户API上线→密钥与文档→签发沙箱密钥',
              '企业管理→支付通知 URL(SANDBOX) 启用，仅测试接收地址',
              '商户头=沙箱密钥，sandbox=true 则 complete',
              '支付管理→沙箱明细（出现在支付列表=用了线上密钥）'
            ]
          }
        ],
        TH: [
          {
            title: 'ปล่อย sandbox ให้ร้านอื่น',
            steps: [
              'เชื่อมต่อและใช้งานจริง→เปิดใช้ API ร้าน→คีย์·เอกสาร→ออกคีย์ sandbox',
              'จัดการร้าน→URL แจ้งชำระ (SANDBOX) เปิดใช้ ใช้ URL รับทดสอบเท่านั้น',
              'header ของร้าน=คีย์ sandbox ถ้า sandbox=true ให้ complete',
              'จัดการชำระ→ประวัติ sandbox (รายการไลฟ์แปลว่าใช้คีย์ไลฟ์)'
            ]
          }
        ]
      }
    },
    {
      version: '4.54',
      kind: 'minor',
      date: '2026-10-06',
      items: {
        KO: [
          '가맹 샌드박스 시크릿: 모든 checkout API에서 실PG(EP 등) 미호출, complete로 시뮬 승인',
          '샌드박스 세션(/checkout?session=sb_…)은 EP 결제창으로 가지 않음'
        ],
        EN: [
          'Merchant sandbox secret: no live acquirer on any checkout API; simulate with complete',
          'Sandbox session tokens never open the live ElementPay window'
        ],
        JP: [
          '加盟サンドボックス鍵: 全checkout APIで実PG非呼出、completeで模擬承認',
          'サンドボックスセッションはEP決済画面へ進まない'
        ],
        CH: [
          '商户沙箱密钥：所有 checkout 不调用真实 PG，用 complete 模拟批准',
          '沙箱会话不会打开 ElementPay 支付窗'
        ],
        TH: [
          'คีย์ sandbox ของร้าน: API checkout ทั้งหมดไม่เรียก PG จริง อนุมัติจำลองด้วย complete',
          'เซสชัน sandbox ไม่เปิดหน้าต่าง ElementPay'
        ]
      },
      howTo: {
        KO: [
          {
            title: '샌드박스 vs 라이브 키',
            steps: [
              '샌드박스 시크릿 + prepare + complete → 샌드박스내역, EP 없음',
              '라이브 시크릿 + prepare → payUrl 카드창 → 결제내역·EP',
              'TINPASS는 넣은 키에 따라 자동 분기'
            ]
          }
        ],
        EN: [
          {
            title: 'Sandbox vs live key',
            steps: [
              'Sandbox secret + prepare + complete → sandbox history, no EP',
              'Live secret + prepare → payUrl card window → payment list and EP',
              'TINPASS follows whichever key is stored'
            ]
          }
        ],
        JP: [
          {
            title: 'サンドボックス鍵とライブ鍵',
            steps: [
              'サンドボックス鍵+prepare+complete→サンドボックス履歴、EPなし',
              'ライブ鍵+prepare→payUrlカード画面→決済一覧・EP',
              'TINPASSは保存した鍵に従う'
            ]
          }
        ],
        CH: [
          {
            title: '沙箱密钥与线上密钥',
            steps: [
              '沙箱密钥 + prepare + complete → 沙箱明细，无 EP',
              '线上密钥 + prepare → payUrl 卡窗 → 支付列表与 EP',
              'TINPASS 随所存密钥分支'
            ]
          }
        ],
        TH: [
          {
            title: 'คีย์ sandbox กับไลฟ์',
            steps: [
              'คีย์ sandbox + prepare + complete → ประวัติ sandbox ไม่มี EP',
              'คีย์ไลฟ์ + prepare → หน้าต่างบัตร payUrl → รายการชำระและ EP',
              'TINPASS ตามคีย์ที่บันทึก'
            ]
          }
        ]
      }
    },
    {
      version: '4.53',
      kind: 'minor',
      date: '2026-10-06',
      items: {
        KO: [
          '결제통보 URL(SANDBOX): 총본사·본사 세션으로 수정 가능하도록 권한 판정 수정',
          '가맹 6000000064 샌드박스 사용 활성'
        ],
        EN: [
          'Payment notify URL (SANDBOX): fix HQ/regional session so the card is editable',
          'Enable sandbox use for merchant 6000000064'
        ],
        JP: [
          '決済通報URL(SANDBOX): 本社セッションで編集できるよう権限判定を修正',
          '加盟6000000064のサンドボックス使用を有効化'
        ],
        CH: [
          '支付通知 URL(SANDBOX)：修正总部会话权限判定，卡片可编辑',
          '商户 6000000064 启用沙箱'
        ],
        TH: [
          'URL แจ้งชำระ (SANDBOX): แก้การตรวจสิทธิ์เซสชัน HQ ให้แก้ไขการ์ดได้',
          'เปิดใช้ sandbox สำหรับร้าน 6000000064'
        ]
      },
      howTo: {
        KO: [
          {
            title: 'SANDBOX 카드 수정',
            steps: [
              '총본사·본사로 로그인 → 업체관리 → 가맹 상세 → 결제통보 URL (SANDBOX)',
              '샌드박스 사용 = 활성 후 저장',
              '연동·배포 → 가맹 API 출시 → 키·문서 → 샌드박스 시크릿 발급'
            ]
          }
        ],
        EN: [
          {
            title: 'Edit SANDBOX card',
            steps: [
              'Log in as HQ/regional → Company admin → merchant detail → Payment notify URL (SANDBOX)',
              'Set Sandbox use = Active and save',
              'Integration & deploy → Merchant API launch → Keys & docs → Issue sandbox secret'
            ]
          }
        ],
        JP: [
          {
            title: 'SANDBOXカード編集',
            steps: [
              '本社でログイン → 業者管理 → 加盟詳細 → 決済通報 URL (SANDBOX)',
              'サンドボックス使用=有効にして保存',
              '連携・デプロイ → 加盟API出市 → キー・文書 → サンドボックス秘密鍵発行'
            ]
          }
        ],
        CH: [
          {
            title: '编辑 SANDBOX 卡片',
            steps: [
              '以总部登录 → 企业管理 → 商户详情 → 支付通知 URL (SANDBOX)',
              '沙箱启用=启用并保存',
              '联动与部署 → 商户API上线 → 密钥与文档 → 签发沙箱密钥'
            ]
          }
        ],
        TH: [
          {
            title: 'แก้ไขการ์ด SANDBOX',
            steps: [
              'ล็อกอิน HQ → จัดการร้าน → รายละเอียด → URL แจ้งชำระ (SANDBOX)',
              'ตั้งใช้ sandbox = เปิดใช้ แล้วบันทึก',
              'เชื่อมต่อและใช้งานจริง → เปิดใช้ API ร้าน → คีย์·เอกสาร → ออกคีย์ sandbox'
            ]
          }
        ]
      }
    },
    {
      version: '4.52',
      kind: 'minor',
      date: '2026-10-05',
      items: {
        KO: [
          '크립토내역: 결제관리에서 결제내역 바로 아래 배치',
          '크립토정산: 정산관리에서 수수료내역 바로 아래 배치'
        ],
        EN: [
          'Crypto deposits menu placed directly under Payment list',
          'Crypto settlement menu placed directly under Fee history'
        ],
        JP: [
          'クリプト入金履歴を決済一覧の直下に配置',
          'クリプト精算を手数料一覧の直下に配置'
        ],
        CH: [
          '加密入金明细移至支付列表正下方',
          '加密结算移至手续费明细正下方'
        ],
        TH: [
          'เมนูประวัติฝากคริปโตอยู่ถัดจากรายการชำระเงิน',
          'เมนูเคลียร์คริปโตอยู่ถัดจากประวัติค่าธรรมเนียม'
        ]
      },
      howTo: {
        KO: [
          {
            title: '크립토 메뉴 위치',
            steps: [
              '결제관리 → 결제내역 아래 「크립토내역」',
              '정산관리 → 수수료내역 아래 「크립토정산」',
              '본사정책 → 결제·URL → 「크립토설정」 탭 (수탁·가맹)'
            ]
          }
        ],
        EN: [
          {
            title: 'Crypto menu order',
            steps: [
              'Payments → Crypto deposits (under Payment list)',
              'Settlement → Crypto settlement (under Fee history)',
              'HQ Policy → Payment & URL → Crypto settings tab'
            ]
          }
        ],
        JP: [
          {
            title: 'クリプトメニュー位置',
            steps: [
              '決済管理→決済一覧の下「クリプト入金履歴」',
              '精算管理→手数料一覧の下「クリプト精算」',
              '本社政策→決済・URL→「クリプト設定」タブ'
            ]
          }
        ],
        CH: [
          {
            title: '加密菜单位置',
            steps: [
              '支付管理→支付列表下方「加密入金明细」',
              '结算管理→手续费明细下方「加密结算」',
              '总部政策→支付·URL→「加密设置」标签'
            ]
          }
        ],
        TH: [
          {
            title: 'ตำแหน่งเมนูคริปโต',
            steps: [
              'การชำระเงิน → ประวัติฝากคริปโต (ใต้รายการชำระเงิน)',
              'การเคลียร์ → เคลียร์คริปโต (ใต้ประวัติค่าธรรมเนียม)',
              'นโยบาย HQ → การชำระ·URL → แท็บตั้งค่าคริปโต'
            ]
          }
        ]
      }
    },
    {
      version: '4.51',
      kind: 'minor',
      date: '2026-10-05',
      items: {
        KO: [
          '크립토 결제 PG(CRYPTO) 연동: USDT·USDC·EURC 동시 모델, 지갑 10종 파스텔 타일',
          '가맹 결제수단 CARD/CRYPTO/BOTH, 정산 IMMEDIATE/SCHEDULED, 출금 MANUAL(반자동)·AUTO',
          '본사 크립토설정·크립토내역·크립토정산 메뉴, ICOPAY 수탁 입금 후 출금 큐',
          '복원 태그 pre-crypto-dev (크립토 개발 직전)'
        ],
        EN: [
          'Crypto PG (CRYPTO): USDT/USDC/EURC shared model, 10 pastel wallet tiles',
          'Merchant means CARD/CRYPTO/BOTH; settle IMMEDIATE/SCHEDULED; payout MANUAL/AUTO',
          'HQ Crypto settings, deposit list, payout queue; ICOPAY custody then settle',
          'Restore tag pre-crypto-dev (before crypto work)'
        ],
        JP: [
          'クリプトPG(CRYPTO): USDT/USDC/EURC共通モデル、ウォレット10種パステル',
          '加盟手段CARD/CRYPTO/BOTH、精算IMMEDIATE/SCHEDULED、出金MANUAL/AUTO',
          '本社クリプト設定・入金・精算キュー、ICOPAYカストディ後に出金',
          '復元タグ pre-crypto-dev'
        ],
        CH: [
          '加密货币 PG(CRYPTO)：USDT/USDC/EURC 统一模型，10 种粉彩钱包',
          '商户手段 CARD/CRYPTO/BOTH；结算 IMMEDIATE/SCHEDULED；出金 MANUAL/AUTO',
          '总部加密设置、入金明细、出金队列；ICOPAY 托管后结算',
          '还原标签 pre-crypto-dev'
        ],
        TH: [
          'PG คริปโต (CRYPTO): โมเดลร่วม USDT/USDC/EURC กระเป๋าพาสเทล 10 แบบ',
          'วิธีชำระ CARD/CRYPTO/BOTH เคลียร์ IMMEDIATE/SCHEDULED จ่าย MANUAL/AUTO',
          'เมนูตั้งค่า/ฝาก/เคลียร์คริปโต HQ ฝากเข้า ICOPAY แล้วคิวจ่าย',
          'แท็กคืนค่า pre-crypto-dev'
        ]
      },
      howTo: {
        KO: [
          {
            title: '크립토 사용 순서',
            steps: [
              '본사정책 → 결제·URL → 크립토설정: 수탁 주소·가맹 사용/수단/정산·출금 모드',
              '결제관리 → 결제내역 아래 크립토내역: 입금 Tx로 확정',
              '정산관리 → 수수료내역 아래 크립토정산: 반자동 Tx등록 또는 AUTO 실행'
            ]
          }
        ],
        EN: [
          {
            title: 'Crypto setup',
            steps: [
              'HQ Policy → Payment & URL → Crypto settings: custody address + merchant means/settle/payout',
              'Payments → Crypto deposits: confirm with deposit Tx',
              'Settlement → Crypto settlement: manual Tx or Run AUTO'
            ]
          }
        ],
        JP: [
          {
            title: 'クリプト設定手順',
            steps: [
              '本社政策→決済・URL→クリプト設定でカストディ住所・加盟手段/精算/出金',
              '決済管理→クリプト入金でTx確定',
              '精算管理→クリプト精算で半自動TxまたはAUTO'
            ]
          }
        ],
        CH: [
          {
            title: '加密货币使用步骤',
            steps: [
              '总部政策→支付·URL→加密设置：登记托管地址与商户手段/结算/出金',
              '支付管理→加密入金：用入金 Tx 确认',
              '结算管理→加密结算：半自动登记 Tx 或执行 AUTO'
            ]
          }
        ],
        TH: [
          {
            title: 'ขั้นตอนคริปโต',
            steps: [
              'นโยบาย HQ → การชำระ·URL → ตั้งค่าคริปโต: ที่อยู่ดูแล + โหมดร้าน/เคลียร์/จ่าย',
              'การชำระ → ประวัติฝากคริปโต: ยืนยันด้วย Tx',
              'เคลียร์ → เคลียร์คริปโต: ลง Tx กึ่งอัตโนมัติ หรือรัน AUTO'
            ]
          }
        ]
      }
    },
    {
      version: '4.50',
      kind: 'minor',
      date: '2026-10-01',
      items: {
        KO: [
          '거래명세서 PDF 상단: ICOPAY 왼쪽·상태배지 오른쪽·금액 가운데 — 미리보기와 동일 정렬로 수정'
        ],
        EN: [
          'Receipt PDF header: ICOPAY left, status badge right, amount centered — same as Preview'
        ],
        JP: [
          '取引明細PDF上部: ICOPAY左・状態バッジ右・金額中央 — プレビューと同じ配置'
        ],
        CH: [
          '交易明细 PDF 顶部：ICOPAY 居左、状态徽章居右、金额居中 — 与预览一致'
        ],
        TH: [
          'หัว PDF ใบเสร็จ: ICOPAY ซ้าย ป้ายสถานะขวา จำนวนเงินกลาง — เหมือนตัวอย่าง'
        ]
      }
    },
    {
      version: '4.49',
      kind: 'minor',
      date: '2026-10-01',
      items: {
        KO: [
          '거래명세서 미리보기: 카드 폭을 수정 전(max 520px)으로 복원. PDF 다운로드 폭은 현행(약 70%) 유지'
        ],
        EN: [
          'Receipt Preview: restore card width (max 520px). PDF download width stays as-is (~70%)'
        ],
        JP: [
          '取引明細プレビュー: カード幅を変更前(max 520px)に復元。PDFダウンロード幅は現状維持'
        ],
        CH: [
          '交易明细预览：卡片宽度恢复为修改前(max 520px)。PDF 下载宽度保持现状'
        ],
        TH: [
          'ตัวอย่างใบเสร็จ: คืนความกว้างการ์ดเท่าเดิม (max 520px) ความกว้าง PDF ดาวน์โหลดคงเดิม'
        ]
      }
    },
    {
      version: '4.48',
      kind: 'minor',
      date: '2026-10-01',
      items: {
        KO: [
          '거래명세서 Acquirer·Switcher 활성/비활성·가맹 운영 PG 매칭: ElementPay 전용이 아니라 JPAY·ChillPay·Eximbay·ILK·ox·향후 추가 PG 전부 동일 규칙'
        ],
        EN: [
          'Receipt Acquirer/Switcher Active/Inactive and merchant PG binding match: same for all PGs (not ElementPay-only)'
        ],
        JP: [
          '取引明細 Acquirer・Switcher 有効/無効・加盟運用PG照合: ElementPay専用ではなく全PG同一'
        ],
        CH: [
          '交易明细 Acquirer/Switcher 启用/停用与商户运营 PG 匹配：全支付机构同一规则（非 ElementPay 专用）'
        ],
        TH: [
          'ใบเสร็จ Acquirer/Switcher เปิด/ปิด และการจับคู่ PG ของร้าน: ใช้กฎเดียวกันทุก PG ไม่เฉพาะ ElementPay'
        ]
      }
    },
    {
      version: '4.47',
      kind: 'minor',
      date: '2026-10-01',
      items: {
        KO: [
          '거래명세서 미리보기·PDF: 표 폭 30% 축소·페이지 가운데 배치, 금액은 표 안 가운데 정렬'
        ],
        EN: [
          'Receipt Preview/PDF: card width −30%, centered on page; amount centered in the card'
        ],
        JP: [
          '取引明細プレビュー・PDF: 表幅30%縮小・ページ中央配置、金額は表内中央'
        ],
        CH: [
          '交易明细预览/PDF：表格宽度缩小30%、页面居中，金额在表内居中'
        ],
        TH: [
          'ตัวอย่าง/PDF ใบเสร็จ: ลดความกว้างตาราง 30% จัดกลางหน้า จำนวนเงินอยู่กลางในตาราง'
        ]
      }
    },
    {
      version: '4.46',
      kind: 'minor',
      date: '2026-10-01',
      items: {
        KO: [
          '거래명세서 Acquirer·Switcher: 거래 van(ELEMENTPAY) 대신 가맹 운영 PG(ELEMENTPAY DPL 등) 설정을 우선 적용 — 활성인데 안 보이던 문제 수정'
        ],
        EN: [
          'Receipt Acquirer/Switcher: prefer merchant operational PG row (e.g. ELEMENTPAY DPL) over generic van ELEMENTPAY'
        ],
        JP: [
          '取引明細 Acquirer・Switcher: 取引vanではなく加盟店の運用PG設定（ELEMENTPAY DPL等）を優先'
        ],
        CH: [
          '交易明细 Acquirer/Switcher：优先使用商户运营 PG（如 ELEMENTPAY DPL）而非通用 van'
        ],
        TH: [
          'ใบเสร็จ Acquirer/Switcher: ใช้ PG ที่ร้านตั้งค่า (เช่น ELEMENTPAY DPL) ก่อน van ทั่วไป'
        ]
      }
    },
    {
      version: '4.45',
      kind: 'minor',
      date: '2026-10-01',
      items: {
        KO: [
          '결제대행사 설정: 거래명세서 Acquirer·Payment Switcher에 활성/비활성 드롭다운 추가',
          '활성만 메일·PDF·미리보기에 표시. 비활성 시 명칭·전화·이메일 입력칸 회색 비활성(값은 유지)'
        ],
        EN: [
          'PG agency: Active/Inactive dropdown for receipt Acquirer and Payment Switcher',
          'Only Active rows appear on email/PDF/preview. Inactive grays out name/phone/email (values kept)'
        ],
        JP: [
          '決済代行設定: 取引明細 Acquirer・Payment Switcher に有効/無効ドロップダウン',
          '有効のみメール・PDF・プレビュー表示。無効時は名称・電話・メールを灰色で無効化（値は保持）'
        ],
        CH: [
          '支付机构设置：交易明细 Acquirer/Payment Switcher 增加启用/停用下拉',
          '仅启用显示于邮件/PDF/预览；停用时名称/电话/邮箱灰显（保留值）'
        ],
        TH: [
          'ตั้งค่า PG: เพิ่มเมนูเปิด/ปิด สำหรับ Acquirer และ Payment Switcher ในใบเสร็จ',
          'เฉพาะเปิดใช้จึงแสดงในอีเมล/PDF/ตัวอย่าง ปิดใช้จะทำช่องชื่อ/โทร/อีเมลเป็นสีเทา (เก็บค่าไว้)'
        ]
      }
    },
    {
      version: '4.44',
      kind: 'minor',
      date: '2026-10-01',
      items: {
        KO: [
          '메일 PDF: 미리보기와 동일하게 왼쪽 정렬·글자 축소·A4 한 장 맞춤',
          'PDF 생성 속도 개선(폰트 캐시·subset 임베드)'
        ],
        EN: [
          'Mail PDF: left-align like Preview, smaller type, fit one A4 page',
          'Faster PDF generation (font cache + subset embed)'
        ],
        JP: [
          'メールPDF: プレビューと同じ左寄せ・文字縮小・A41ページ',
          'PDF生成高速化（フォントキャッシュ・subset）'
        ],
        CH: [
          '邮件 PDF：与预览相同左对齐、缩小字号、尽量一页 A4',
          '加快 PDF 生成（字体缓存与 subset）'
        ],
        TH: [
          'PDF อีเมล: ชิดซ้ายเหมือนตัวอย่าง ตัวอักษรเล็กลง พอดี A4 หน้าเดียว',
          'สร้าง PDF เร็วขึ้น (แคชฟอนต์ + subset)'
        ]
      }
    },
    {
      version: '4.43',
      kind: 'minor',
      date: '2026-10-01',
      items: {
        KO: [
          '메일관리 미리보기·PDF: 영수증은 저장된 HTML 대신 현재 결제대행사(Acquirer 등)·총판·가맹 설정으로 재생성 — 설정 변경 후 바로 반영(쿠키 문제 아님)',
          '미리보기와 PDF는 동일 HTML 경로 사용. PDF 다국어 폰트 임베드(subset 해제)로 글자 깨짐 보강'
        ],
        EN: [
          'Mail Preview/PDF: receipt HTML is rebuilt from current Acquirer/PG/distributor/merchant settings (not a stale snapshot; not a cookie issue)',
          'Preview and PDF share the same HTML. Stronger Unicode font embed for PDF'
        ],
        JP: [
          'メール管理プレビュー・PDF: 領収書は保存HTMLではなく現行のAcquirer等設定から再生成（クッキー問題ではない）',
          'プレビューとPDFは同一HTML。PDF多言語フォント埋め込みを強化'
        ],
        CH: [
          '邮件预览/PDF：收据按当前收单行等设置重新生成（非缓存快照，非 Cookie）',
          '预览与 PDF 同一 HTML；加强 PDF 多语言字体嵌入'
        ],
        TH: [
          'ตัวอย่าง/PDF อีเมล: สร้างใบเสร็จใหม่จากตั้งค่า Acquirer ปัจจุบัน (ไม่ใช่คุกกี้)',
          'ตัวอย่างกับ PDF ใช้ HTML เดียวกัน และฝังฟอนต์หลายภาษาใน PDF'
        ]
      }
    },
    {
      version: '4.42',
      kind: 'minor',
      date: '2026-10-01',
      items: {
        KO: [
          '메일관리 PDF: 한글·일어·중국어·태국어 폰트 임베드로 영수증 글자 깨짐(#) 수정',
          'PDF 파일명: 일자_구분(거래번호) 형식 (예: 20261001_RECEIPT_25621335.pdf)'
        ],
        EN: [
          'Mail PDF: embed Unicode fonts so KOR/JPN/CHN/THA receipt text no longer shows as #',
          'PDF filename: date_kind(_txnId) e.g. 20261001_RECEIPT_25621335.pdf'
        ],
        JP: [
          'メール管理PDF: 多言語フォント埋め込みで領収書の文字化け(#)を修正',
          'PDFファイル名: 日付_区分(取引番号)形式（例: 20261001_RECEIPT_25621335.pdf）'
        ],
        CH: [
          '邮件管理 PDF：嵌入多语言字体，修复收据文字显示为 #',
          'PDF 文件名：日期_类型(交易号)，如 20261001_RECEIPT_25621335.pdf'
        ],
        TH: [
          'PDF บันทึกอีเมล: ฝังฟอนต์หลายภาษา แก้ตัวอักษรใบเสร็จเป็น #',
          'ชื่อไฟล์ PDF: วันที่_ประเภท(_เลขอ้างอิง) เช่น 20261001_RECEIPT_25621335.pdf'
        ]
      }
    },
    {
      version: '4.41',
      kind: 'minor',
      date: '2026-10-01',
      items: {
        KO: [
          '메일관리 미리보기·PDF: HTML이 없는 과거 영수증 로그도 거래번호로 디자인 영수증 HTML을 재생성해 표시'
        ],
        EN: [
          'Mail Preview/PDF: rebuild designed receipt HTML from transaction ID when older logs lack stored HTML'
        ],
        JP: [
          'メール管理プレビュー・PDF: HTML未保存の過去領収書ログも取引番号からデザインHTMLを再生成して表示'
        ],
        CH: [
          '邮件管理预览/PDF：无 HTML 的旧收据日志也按交易号重新生成设计版收据 HTML'
        ],
        TH: [
          'ดูตัวอย่าง/PDF เมล: บันทึกใบเสร็จเก่าที่ไม่มี HTML สร้าง HTML ใบเสร็จดีไซน์ใหม่จากเลขธุรกรรม'
        ]
      }
    },
    {
      version: '4.40',
      kind: 'minor',
      date: '2026-10-01',
      items: {
        KO: [
          '운영관리 → 메일관리: 「본문」열 글자 축소, 오류·본문 사이「성격」(영수증/메일취소), 실행자 옆「비고」에 미리보기·PDF·재전송·삭제',
          '영수증 자동발송 실행자는 AUTO. 신규 발송부터 HTML 본문 보관(미리보기·PDF)'
        ],
        EN: [
          'Ops → Mail: smaller Body column; Nature (receipt/cancel) between Error and Body; Remarks with Preview/PDF/Resend/Delete beside Actor',
          'Auto receipt sends show actor AUTO. New sends store HTML for preview/PDF'
        ],
        JP: [
          '運営管理→メール管理:「本文」文字縮小、誤りと本文の間に「性質」(領収書/メール取消)、実行者横「備考」にプレビュー・PDF・再送・削除',
          '領収書自動送信の実行者は AUTO。新規送信から HTML 本文を保管(プレビュー・PDF)'
        ],
        CH: [
          '运营管理→邮件管理：“正文”字号缩小；错误与正文之间“性质”(收据/邮件取消)；执行者旁“备注”含预览·PDF·重发·删除',
          '收据自动发送执行者显示 AUTO。新发送起保存 HTML（预览·PDF）'
        ],
        TH: [
          'จัดการปฏิบัติการ→เมล: คอลัมน์เนื้อหาตัวอักษรเล็กลง เพิ่ม “ประเภท”(ใบเสร็จ/ยกเลิกเมล) ระหว่างข้อผิดพลาดกับเนื้อหา และ “หมายเหตุ” ข้างผู้ดำเนินการ มีดูตัวอย่าง·PDF·ส่งอีก·ลบ',
          'ส่งใบเสร็จอัตโนมัติแสดงผู้ดำเนินการ AUTO เก็บ HTML ตั้งแต่ส่งใหม่ (ดูตัวอย่าง·PDF)'
        ]
      }
    },
    {
      version: '4.39',
      kind: 'minor',
      date: '2026-09-30',
      items: {
        KO: [
          'URL 결제창 한도 경고·Pay 실패 문구가 언어 메뉴 전환 시 즉시 해당 언어로 바뀌도록 수정',
          'pay.html 스크립트 문법 오류 복구(언어 전환·한도 표시 로직이 동작하지 않던 문제)'
        ],
        EN: [
          'URL checkout limit warnings and Pay failure text now switch language immediately with the language menu',
          'Fixed a pay.html script syntax error that broke language switch and limit display logic'
        ],
        JP: [
          'URL決済の限度警告・Pay失敗文が言語メニュー切替で即時に切り替わるよう修正',
          'pay.html のスクリプト構文エラーを修復(言語切替・限度表示が動かない問題)'
        ],
        CH: [
          'URL 支付限额警告与 Pay 失败文案随语言菜单立即切换',
          '修复 pay.html 脚本语法错误（导致语言切换与限额显示失效）'
        ],
        TH: [
          'ข้อความเตือนวงเงินและข้อความ Pay ล้มเหลวในหน้า URL เปลี่ยนภาษาทันทีตามเมนูภาษา',
          'แก้ syntax error ใน pay.html ที่ทำให้สลับภาษาและแสดงวงเงินไม่ทำงาน'
        ]
      }
    },
    {
      version: '4.38',
      kind: 'minor',
      date: '2026-09-30',
      items: {
        KO: [
          '결제창 한도 표시에 「비활성」 추가 — 앞단 안내 없이 Pay 시에만 서버 경고. 가맹 설정이 총판보다 우선',
          'URL 결제창 한도 경고 문구가 언어 메뉴 전환에 맞춰 즉시 다국어로 바뀌도록 수정'
        ],
        EN: [
          'Checkout limit display adds Disabled — no front-end hint; server warns only on Pay. Merchant setting overrides distributor',
          'URL checkout limit warning text now switches language immediately with the language menu'
        ],
        JP: [
          '決済画面の限度表示に「無効」を追加 — 画面では案内せず Pay 時のみサーバ警告。加盟設定が総販より優先',
          'URL決済の限度警告文が言語メニュー切替に合わせて即時に多言語化されるよう修正'
        ],
        CH: [
          '支付窗口限额显示增加“停用”——前端不提示，仅在 Pay 时服务器警告。商户设置优先于总代理',
          'URL 支付限额警告文案随语言菜单立即切换多语言'
        ],
        TH: [
          'เพิ่ม “ปิดใช้งาน” ในแสดงวงเงินหน้าชำระ — ไม่เตือนหน้าจอ เตือนตอนกด Pay จากเซิร์ฟเวอร์ การตั้งร้านมาก่อนตัวแทนหลัก',
          'ข้อความเตือนวงเงินหน้า URL เปลี่ยนภาษาทันทีตามเมนูภาษา'
        ]
      }
    },
    {
      version: '4.37',
      kind: 'minor',
      date: '2026-09-30',
      items: {
        KO: [
          '기본 결제한도에 「결제창 한도 표시」(경고만/항상 표시) 추가. 웹결제·대표상품이 아니라 한도 카드에서 설정',
          'URL·챗봇 결제창은 1회 최소·최대를 즉시 안내하고, API prepare에서도 한도를 미리 거절'
        ],
        EN: [
          'Payment limits add “Checkout limit display” (warn-only / always). Set on the limit card, not web pay or default product',
          'URL/chatbot checkout warns on per-transaction min/max immediately; API prepare rejects over-limit amounts early'
        ],
        JP: [
          '基本決済限度に「決済画面の限度表示」(警告のみ/常時)を追加。ウェブ決済・代表商品ではなく限度カードで設定',
          'URL・チャットボット決済は1回上下限を即時案内し、API prepareでも限度外を先に拒否'
        ],
        CH: [
          '默认支付限额增加“支付窗口限额显示”(仅警告/始终)。在限额卡片设置，不在网页支付或默认商品',
          'URL/聊天机器人支付立即提示单笔上下限；API prepare 也会提前拒绝超限金额'
        ],
        TH: [
          'เพิ่ม “การแสดงวงเงินในหน้าชำระ” (เตือนเมื่อเกิน/แสดงเสมอ) ในการ์ดวงเงิน ไม่ใช่การ์ดเว็บชำระหรือสินค้าเริ่มต้น',
          'หน้า URL/แชทบอทเตือนขั้นต่ำ-สูงสุดต่อครั้งทันที และ API prepare ปฏิเสธวงเงินเกินล่วงหน้า'
        ]
      }
    },
    {
      version: '4.36',
      kind: 'minor',
      date: '2026-09-30',
      items: {
        KO: ['결제 URL·챗봇결제 URL 고정 주소 칸에 기준 화폐와 같은 파스텔 배경 적용'],
        EN: ['Payment URL and chatbot payment URL fields use the same pastel read-only background as base currency'],
        JP: ['決済URL・チャットボット決済URLの固定欄に基準貨幣と同じパステル背景を適用'],
        CH: ['支付 URL、聊天机器人支付 URL 固定栏使用与基准货币相同的粉色只读背景'],
        TH: ['ช่องที่อยู่ URL ชำระเงินและแชทบอทใช้พื้นหลังพาสเทลแบบอ่านอย่างเดียวเดียวกับสกุลฐาน']
      }
    },
    {
      version: '4.35',
      kind: 'minor',
      date: '2026-09-30',
      items: {
        KO: ['기본 결제한도 기준 통화 칸을 총판 기준 화폐와 같은 필수·파스텔 읽기 전용 스타일로 맞춤'],
        EN: ['Payment-limit base currency uses the same required pastel read-only style as distributor base currency'],
        JP: ['基本決済限度の基準通貨を総販の基準貨幣と同じ必須・パステルの読取専用表示に統一'],
        CH: ['支付限额基准货币与总代理基准货币使用相同的必填粉色只读样式'],
        TH: ['ช่องสกุลฐานของวงเงินชำระใช้สไตล์บังคับสีพาสเทลแบบอ่านอย่างเดียวเดียวกับสกุลฐานของตัวแทนหลัก']
      }
    },
    {
      version: '4.34',
      kind: 'minor',
      date: '2026-09-30',
      items: {
        KO: ['기본 결제한도 입력을 한 줄에 모아 첫 줄은 기준 통화·1회 최대·1회 최소, 다음 줄은 일·월·연(법인)·연(개인)로 배치'],
        EN: ['Payment limit fields sit on two rows: base currency, per-transaction max and min, then daily, monthly, and both yearly limits'],
        JP: ['基本決済限度の入力を2行に整理。1行目は基準通貨・1回上限・1回下限、2行目は日・月・年(法人)・年(個人)'],
        CH: ['默认支付限额改为两行：基准货币、单笔最高、单笔最低，以及日、月、年(企业)、年(个人)'],
        TH: ['จัดช่องวงเงินชำระเป็นสองแถว: สกุลฐาน วงเงินสูงสุดและต่ำสุดต่อครั้ง แล้วตามด้วยรายวัน รายเดือน และรายปีสองแบบ']
      }
    },
    {
      version: '4.33',
      kind: 'minor',
      date: '2026-09-30',
      items: {
        KO: [
          '기본 결제한도(1회 최대·최소, 일·월·연)를 본사에서 빼고 총판으로 옮김. 금액 단위는 총판 기준 통화',
          '가맹 등록에 같은 카드 추가. 기본은 총판설정따름, 직접설정이면 그 가맹 금액이 우선. 실결제 통화가 다르면 결제 시 기준 통화로 환산해 차단'
        ],
        EN: [
          'Default payment limits (per-transaction max and min, daily, monthly, yearly) moved from HQ to the distributor. Amounts use the distributor base currency',
          'The same card is on merchant registration. Default follows the distributor; a direct amount overrides it. A different charge currency is converted at payment time'
        ],
        JP: [
          '基本決済限度(1回の上限・下限、日・月・年)を本社から外し総販へ移動。単位は総販の基準通貨',
          '加盟登録に同じカードを追加。初期値は総販設定に従い、直接設定はその加盟店が優先。実決済通貨が違う場合は決済時に換算して遮断'
        ],
        CH: [
          '默认支付限额(单笔最高/最低、日、月、年)从总部移到总代理。金额使用总代理基准货币',
          '商户注册增加同一卡片。默认跟随总代理，单独设置则本商户优先。实扣货币不同时在支付时换算后拦截'
        ],
        TH: [
          'ย้ายวงเงินชำระเริ่มต้น (สูงสุด/ต่ำสุดต่อครั้ง, วัน, เดือน, ปี) จากสำนักงานใหญ่ไปตัวแทนหลัก หน่วยเป็นสกุลฐานของตัวแทนหลัก',
          'เพิ่มการ์ดเดียวกันตอนลงทะเบียนร้าน ค่าเริ่มต้นใช้ค่าตัวแทนหลัก ถ้ากำหนดเองยอดร้านมาก่อน สกุลที่ตัดจริงต่างกันจะแปลงตอนชำระแล้วบล็อก'
        ]
      }
    },
    {
      version: '4.32',
      kind: 'minor',
      date: '2026-09-29',
      items: {
        KO: [
          '추가 결제대행사 채널을 웹 결제·API 인라인·API 리다이렉트·챗봇·분할·WooCommerce에 연결. 가맹 응답은 ICOPAY만',
          'NOTI 고정 입구 통보를 기존 성공/실패 스키마로 거래에 반영. 카드 실승인·구독은 대행사 상세 스펙 이후'
        ],
        EN: [
          'New acquirer channels wired for web pay, API inline, API redirect, chatbot, split pay, and WooCommerce. Merchant responses stay ICOPAY',
          'Fixed NOTI ingress updates transactions with the existing success/fail schema. Live card approval and subscriptions wait for the acquirer spec'
        ],
        JP: [
          '追加決済代行のチャネルをウェブ決済・APIインライン・APIリダイレクト・チャットボット・分割・WooCommerceに接続。加盟応答はICOPAYのみ',
          'NOTI固定入口の通知を既存の成功/失敗スキーマで取引に反映。カード本承認・定期は代行詳細仕様の後'
        ],
        CH: [
          '新支付通道已接入网页支付、API 内联、API 重定向、聊天机器人、分期与 WooCommerce。商户响应仅 ICOPAY',
          '固定 NOTI 入口按现有成功/失败格式写入交易。银行卡实扣与订阅待通道详细规格'
        ],
        TH: [
          'เชื่อมช่องทางผู้ให้บริการใหม่กับจ่ายเว็บ, API อินไลน์, API รีไดเรกต์, แชทบอท, แบ่งจ่าย และ WooCommerce คำตอบร้านเป็น ICOPAY',
          'ทางเข้า NOTI คงที่อัปเดตธุรกรรมด้วยรูปแบบสำเร็จ/ล้มเหลวเดิม การอนุมัติบัตรจริงและสมาชิกจะทำหลังได้สเปก'
        ]
      }
    },
    {
      version: '4.31',
      kind: 'minor',
      date: '2026-09-29',
      items: {
        KO: [
          'ox(OxPay Financial) 결제대행사 추가 착수: NOTI 고정 입구 /noti/ox · /noti/result/ox · pgKind=ox 노티생성',
          'ICOPAY: PgVendor OX · 통합 인라인 분기 · Merchant Hosted 골격(Create Payment는 OxPay API 문서 확정 후 완성). 가맹 노출 ICOPAY 중립'
        ],
        EN: [
          'ox (OxPay Financial) PG kickoff: NOTI fixed ingress /noti/ox · /noti/result/ox · pgKind=ox provision',
          'ICOPAY: PgVendor OX · unified inline branch · Merchant Hosted scaffold (Create Payment after OxPay API pack). Merchant-facing brand stays ICOPAY'
        ],
        JP: [
          'ox(OxPay Financial)決済代行追加着手: NOTI固定 /noti/ox · /noti/result/ox · pgKind=ox ノティ作成',
          'ICOPAY: PgVendor OX · 統合インライン分岐 · Merchant Hosted骨格(Create PaymentはOxPay API文書確定後)。加盟表示はICOPAY中立'
        ],
        CH: [
          'ox(OxPay Financial) 支付通道开工：NOTI 固定入口 /noti/ox · /noti/result/ox · pgKind=ox 通知创建',
          'ICOPAY：PgVendor OX · 统一内联分支 · Merchant Hosted 骨架（Create Payment 待 OxPay API 文档）。商户侧仍为 ICOPAY'
        ],
        TH: [
          'เริ่ม ox(OxPay Financial): NOTI /noti/ox · /noti/result/ox · สร้างแจ้ง pgKind=ox',
          'ICOPAY: PgVendor OX · สาขา inline รวม · โครง Merchant Hosted (Create Payment หลังได้เอกสาร API). ร้านเห็น ICOPAY'
        ]
      }
    },
    {
      version: '4.30',
      kind: 'minor',
      date: '2026-09-28',
      items: {
        KO: [
          'ElementPay: 브라우저 RESULT로 선승인된 뒤 EP Cabinet rejected/getStatus 204 가 오면 로컬 성공(10)을 실패로 정정',
          'ElementPay URL 건은 JPAY RESULT·3DS 복귀의 returncode=00 만으로 승인하지 않음 — EP pay/getStatus 만 승인 권한'
        ],
        EN: [
          'ElementPay: if RESULT marked paid early but EP Cabinet rejected / getStatus 204, correct local success (10) to failed',
          'ElementPay URL payments are not approved by JPAY RESULT/3DS returncode=00 alone — only EP pay/getStatus may approve'
        ],
        JP: [
          'ElementPay: RESULTで先行承認後にEP Cabinet rejected/getStatus 204ならローカル成功(10)を失敗へ訂正',
          'ElementPay URL決済はJPAY RESULT・3DSのreturncode=00だけでは承認しない — EP pay/getStatusのみ承認'
        ],
        CH: [
          'ElementPay：若 RESULT 提前标为成功但 EP Cabinet 为 rejected/getStatus 204，将本地成功(10)纠正为失败',
          'ElementPay URL 支付不因 JPAY RESULT/3DS 的 returncode=00 单独批准 — 仅 EP pay/getStatus 可批准'
        ],
        TH: [
          'ElementPay: หาก RESULT อนุมัติก่อนแต่ EP Cabinet เป็น rejected/getStatus 204 จะแก้สถานะสำเร็จ(10) เป็นล้มเหลว',
          'การชำระ ElementPay URL ไม่ถือว่าอนุมัติจาก returncode=00 ของ JPAY RESULT/3DS อย่างเดียว — อนุมัติได้เฉพาะ EP pay/getStatus'
        ]
      }
    },
    {
      version: '4.29',
      kind: 'minor',
      date: '2026-09-23',
      items: {
        KO: [
          '결제관리 → 샌드박스내역, 통보관리 → 샌드박스통보를 본사권한 메뉴 카탈로그에 등록 — 관리자 로그인 시 사이드바에 표시'
        ],
        EN: [
          'Payments → Sandbox history and Notify → Sandbox notify registered in HQ menu catalog — visible in admin sidebar'
        ],
        JP: [
          '決済管理→サンドボックス履歴、通報管理→サンドボックス通報を本社権限カタログに登録 — 管理者サイドバーに表示'
        ],
        CH: [
          '支付管理→沙箱明细、通知管理→沙箱通知已加入总部菜单目录 — 管理员侧栏可见'
        ],
        TH: [
          'จัดการชำระ→ประวัติ sandbox และ จัดการแจ้ง→แจ้ง sandbox ลงแคตตาล็อกเมนู HQ — แสดงในแถบข้างผู้ดูแล'
        ]
      }
    },
    {
      version: '4.28',
      kind: 'minor',
      date: '2026-09-23',
      items: {
        KO: [
          '연동·배포 → 가맹 API 출시 → 키·문서: 샌드박스 시크릿 발급 버튼을 파스텔 빨강으로 표시',
          '가맹점 목록에 샌드박스 시크릿·발행일자·발행자(발행/미발행/재발행) 열 추가 — 라이브 브로커 시크릿과 동일 형식'
        ],
        EN: [
          'Integration & deploy → Merchant API launch → Keys & docs: pastel-red Issue sandbox secret button',
          'Merchant list shows Sandbox secret / issued date / issuer (issued / not issued / reissued) like live broker secret'
        ],
        JP: [
          '連携・デプロイ→加盟API出市→キー・文書: サンドボックス秘密鍵発行ボタンをパステル赤に',
          '加盟店一覧にサンドボックスシークレット・発行日・発行者(発行/未発行/再発行)列を追加'
        ],
        CH: [
          '联动与部署→商户API上线→密钥与文档：沙箱密钥签发按钮改为粉红（pastel red）',
          '商户列表增加沙箱密钥·发行日·发行者（已发行/未发行/重新发行）列，与线上 Broker 密钥相同'
        ],
        TH: [
          'เชื่อมต่อและใช้งานจริง→เปิดใช้ API ร้าน→คีย์·เอกสาร: ปุ่มออกคีย์ sandbox เป็นสีแดงพาสเทล',
          'รายการร้านแสดงคีย์ sandbox / วันออก / ผู้ออก (ออกแล้ว/ยังไม่ออก/ออกใหม่) แบบเดียวกับ Broker secret'
        ]
      }
    },
    {
      version: '4.27',
      kind: 'minor',
      date: '2026-09-23',
      items: {
        KO: [
          '샌드박스 안내·메뉴얼을 왼쪽 메뉴 현재 이름으로 통일: 배포설정→가맹점 API 생성(샌드박스 시크릿), 업체관리→업체관리(결제통보 URL SANDBOX), 결제관리→샌드박스내역, 통보관리→샌드박스통보, 배포설정→API배포설정(보관일)'
        ],
        EN: [
          'Sandbox guides use current left-menu names: Deploy settings→Merchant API generate (sandbox secret), Company→Company admin (SANDBOX notify URLs), Payments→Sandbox history, Notify→Sandbox notify, Deploy→API deploy settings (retain days)'
        ],
        JP: [
          'サンドボックス案内を左メニュー現行名に統一: デプロイ設定→加盟店API生成、業者管理→業者管理(SANDBOX通報URL)、決済管理→サンドボックス履歴、通報管理→サンドボックス通報、API配信設定(保管日)'
        ],
        CH: [
          '沙箱说明统一为当前左侧菜单名：部署设置→商户 API 生成、企业管理→企业管理(SANDBOX 通知 URL)、支付管理→沙箱明细、通知管理→沙箱通知、API 部署设置(保留天数)'
        ],
        TH: [
          'คู่มือ sandbox ใช้ชื่อเมนูซ้ายปัจจุบัน: การตั้งค่าปรับใช้→สร้าง API ร้าน, จัดการร้าน→จัดการร้าน (URL SANDBOX), จัดการชำระ→ประวัติ sandbox, จัดการแจ้ง→แจ้ง sandbox, ตั้งค่า API (วันเก็บ)'
        ]
      },
      howTo: {
        KO: [
          {
            title: '샌드박스 사용 (현재 메뉴명)',
            steps: [
              '배포설정 → 가맹점 API 생성 → 가맹 선택 → 샌드박스 시크릿 발급',
              '업체관리 → 업체관리 → 가맹 상세 → 결제통보 URL (SANDBOX): 활성 + Background/Result URL 저장',
              '가맹은 샌드박스 시크릿으로 prepare → complete → status 호출',
              '결제관리 → 샌드박스내역 / 통보관리 → 샌드박스통보(재송부)에서 확인',
              '보관일: 배포설정 → API배포설정 → 샌드박스 이력 보관'
            ]
          }
        ],
        EN: [
          {
            title: 'Sandbox (current menu names)',
            steps: [
              'Deploy settings → Merchant API generate → select merchant → Issue sandbox secret',
              'Company mgmt → Company admin → merchant detail → Payment notify URL (SANDBOX): enable + save URLs',
              'Merchant calls prepare → complete → status with sandbox secret',
              'Payments → Sandbox history / Notify → Sandbox notify (resend)',
              'Retain days: Deploy settings → API deploy settings → Sandbox history retention'
            ]
          }
        ],
        JP: [
          {
            title: 'サンドボックス（現行メニュー名）',
            steps: [
              'デプロイ設定 → 加盟店 API 生成 → 加盟選択 → サンドボックス秘密鍵発行',
              '業者管理 → 業者管理 → 加盟詳細 → 決済通報 URL (SANDBOX) を有効化・保存',
              '加盟はサンドボックス鍵で prepare → complete → status',
              '決済管理 → サンドボックス履歴 / 通報管理 → サンドボックス通報（再送）',
              '保管日: デプロイ設定 → API配信設定 → サンドボックス履歴保管'
            ]
          }
        ],
        CH: [
          {
            title: '沙箱（当前菜单名）',
            steps: [
              '部署设置 → 商户 API 生成 → 选择商户 → 签发沙箱密钥',
              '企业管理 → 企业管理 → 商户详情 → 支付通知 URL (SANDBOX) 启用并保存',
              '商户用沙箱密钥调用 prepare → complete → status',
              '支付管理 → 沙箱明细 / 通知管理 → 沙箱通知（重发）',
              '保留天数：部署设置 → API 部署设置 → 沙箱历史保留'
            ]
          }
        ],
        TH: [
          {
            title: 'Sandbox (ชื่อเมนูปัจจุบัน)',
            steps: [
              'การตั้งค่าปรับใช้ → สร้าง API ร้าน → เลือกร้าน → ออกคีย์ sandbox',
              'จัดการร้าน → จัดการร้าน → รายละเอียด → URL แจ้งชำระ (SANDBOX) เปิดใช้และบันทึก',
              'ร้านเรียก prepare → complete → status ด้วยคีย์ sandbox',
              'จัดการชำระ → ประวัติ sandbox / จัดการแจ้ง → แจ้ง sandbox (ส่งซ้ำ)',
              'วันเก็บ: การตั้งค่าปรับใช้ → ตั้งค่า API → เก็บประวัติ sandbox'
            ]
          }
        ]
      }
    },
    {
      version: '4.26',
      kind: 'minor',
      date: '2026-09-23',
      items: {
        KO: [
          '가맹 ICOPAY 샌드박스: Live/Sandbox 브로커 키 분리, 결제통보 URL(SANDBOX) 카드(관리자만), prepare/complete/status 시뮬, 샌드박스내역·샌드박스통보(재송부), N일 자동삭제(기본 3일)'
        ],
        EN: [
          'Merchant ICOPAY sandbox: separate Live/Sandbox broker keys, SANDBOX payment-notify URL card (admin-only), prepare/complete/status simulation, Sandbox history & notify (resend), auto-purge after N days (default 3)'
        ],
        JP: [
          '加盟ICOPAYサンドボックス: Live/Sandbox鍵分離、決済通報URL(SANDBOX)カード(管理者のみ)、prepare/complete/statusシミュ、サンドボックス履歴・通報(再送)、N日自動削除(既定3日)'
        ],
        CH: [
          '商户 ICOPAY 沙箱：Live/Sandbox 密钥分离、支付通知 URL(SANDBOX) 卡片（仅管理员）、prepare/complete/status 模拟、沙箱明细与通知（重发）、N 天后自动删除（默认 3 天）'
        ],
        TH: [
          'Sandbox ของ ICOPAY สำหรับร้าน: แยกคีย์ Live/Sandbox การ์ด URL แจ้งชำระ (SANDBOX) เฉพาะผู้ดูแล จำลอง prepare/complete/status ประวัติ/แจ้ง sandbox (ส่งซ้ำ) ลบอัตโนมัติหลัง N วัน (ค่าเริ่ม 3)'
        ]
      }
    },
    {
      version: '4.25',
      kind: 'minor',
      date: '2026-09-17',
      items: {
        KO: [
          '운영 메뉴얼·가이드 반영: 사용자관리(조직·설정권한·VIEW SETTING), 관리자 링크 미리보기(OG). 운영매뉴얼 PDF 「사용자관리 · 링크 미리보기 안내」V2.81 추가 · 관리자 메뉴 운영 가이드 V4.25'
        ],
        EN: [
          'Ops manuals/guides updated: User management (org level, applied grant, VIEW SETTING) and admin link preview (OG). New ops PDF “User Management · Link Preview” V2.81 · admin menu ops guide V4.25'
        ],
        JP: [
          '運営マニュアル・ガイド反映: ユーザー管理（組織・設定権限・VIEW SETTING）、管理者リンクプレビュー(OG)。運営マニュアルPDF「ユーザー管理・リンクプレビュー案内」V2.81追加 · 管理者メニュー運用ガイド V4.25'
        ],
        CH: [
          '运营手册/指南更新：用户管理（组织、已设权限、VIEW SETTING）与管理员链接预览(OG)。新增运营手册 PDF「用户管理·链接预览」V2.81 · 管理员菜单运营指南 V4.25'
        ],
        TH: [
          'อัปเดตคู่มือ: จัดการผู้ใช้ และตัวอย่างลิงก์ผู้ดูแล (OG) เพิ่ม PDF คู่มือ V2.81 · คู่มือเมนูผู้ดูแล V4.25'
        ]
      }
    },
    {
      version: '4.24',
      kind: 'minor',
      date: '2026-09-17',
      items: {
        KO: [
          '사용자관리: 설정권한 표기를 단축(감독·관리·운영·정산·기술·대표·일반·챗봇). 열 이름 「설정된 권한그룹」→「설정권한」'
        ],
        EN: [
          'User management: shorter applied-grant labels (Supervisor, Admin, Ops, Settlement, Tech, Primary, General, Chatbot). Column renamed to Applied grant'
        ],
        JP: [
          'ユーザー管理: 設定権限表示を短縮（監督・管理・運用・精算・技術・代表・一般・チャットボット）。列名を「設定権限」に変更'
        ],
        CH: [
          '用户管理：已设权限简称（督导、管理、运营、结算、技术、主账号、普通、机器人）。列名改为「已设权限」'
        ],
        TH: [
          'จัดการผู้ใช้: ย่อป้ายสิทธิ์ที่ตั้ง (ผู้กำกับ บริหาร ปฏิบัติการ ชำระบัญชี เทคนิค บัญชีหลัก ทั่วไป แชทบอท) เปลี่ยนชื่อคอลัมน์เป็น สิทธิ์ที่ตั้ง'
        ]
      }
    },
    {
      version: '4.23',
      kind: 'minor',
      date: '2026-09-17',
      items: {
        KO: [
          '사용자관리: 연락처와 권한그룹 사이에 「조직」(총본사·본사·총판 등) 열 추가. 「역할」을 「설정된 권한그룹」으로 바꿔 시스템 USER가 아닌 현재 권한그룹명(관리담당·운영담당 등)을 표시. VIEW SETTING·5개국어'
        ],
        EN: [
          'User management: Org level column between Contact and Permission group. Role column renamed to Applied permission group (shows current group, not system USER). VIEW SETTING and 5 languages'
        ],
        JP: [
          'ユーザー管理: 連絡先と権限グループの間に「組織」列を追加。「ロール」を「設定済み権限グループ」にし、システムUSERではなく現在の権限グループ名を表示。VIEW SETTING・5言語'
        ],
        CH: [
          '用户管理：在联系方式与权限组之间增加「组织」列。将「角色」改为「已应用权限组」，显示当前权限组名而非系统 USER。含 VIEW SETTING 与五语'
        ],
        TH: [
          'จัดการผู้ใช้: เพิ่มคอลัมน์องค์กรระหว่างติดต่อกับกลุ่มสิทธิ์ เปลี่ยนบทบาทเป็นกลุ่มสิทธิ์ที่ตั้งไว้ แสดงชื่อกลุ่มปัจจุบัน ไม่ใช่ USER ของระบบ พร้อม VIEW SETTING และ 5 ภาษา'
        ]
      }
    },
    {
      version: '4.22',
      kind: 'minor',
      date: '2026-09-16',
      items: {
        KO: [
          '총본사 https://icopay.co.kr 링크 미리보기: 정적 HTML 기본값(ICOPAY…)이 나가던 문제를 수정. jpjp·hqth와 같이 브랜드에 저장한 제목·설명이 첫 HTML에 반영'
        ],
        EN: [
          'HQ https://icopay.co.kr link preview: fixed static HTML defaults (ICOPAY…) so saved branding title and description are in the first HTML, same as jpjp and hqth'
        ],
        JP: [
          '総本部 https://icopay.co.kr のリンクプレビュー: 静的HTMLの既定値(ICOPAY…)が出ていた問題を修正。jpjp・hqthと同様、ブランドに保存したタイトル・説明が最初のHTMLに入る'
        ],
        CH: [
          '总部 https://icopay.co.kr 链接预览：修复仍输出静态 HTML 默认值（ICOPAY…）的问题。与 jpjp、hqth 一样，品牌中保存的标题和说明写入首份 HTML'
        ],
        TH: [
          'ตัวอย่างลิงก์ HQ https://icopay.co.kr: แก้ที่ส่งค่าเริ่มต้น HTML คงที่ (ICOPAY…) ให้ชื่อและคำอธิบายที่บันทึกในแบรนด์อยู่ใน HTML แรก เหมือน jpjp และ hqth'
        ]
      }
    },
    {
      version: '4.21',
      kind: 'minor',
      date: '2026-09-16',
      items: {
        KO: [
          '관리자 링크 미리보기(Open Graph): LINE·WhatsApp 공유 시 첫 HTML에 제목·설명·이미지. 총본사·본사·총판 브랜드에서 본사설정 따름/직접 입력(5개국어)'
        ],
        EN: [
          'Admin link preview (Open Graph): title, description, and image in the first HTML for LINE/WhatsApp. Headquarters, regional, and distributor branding with Follow HQ or Custom (KOR·ENG·JPN·CHN·THA)'
        ],
        JP: [
          '管理者リンクプレビュー(Open Graph): LINE・WhatsApp共有時に最初のHTMLへタイトル・説明・画像。総本部・本社・総代理ブランドで本社設定に従う/直接入力（5言語）'
        ],
        CH: [
          '管理员链接预览（Open Graph）：LINE/WhatsApp 分享时首份 HTML 含标题、说明、图片。总部、区域、总代理品牌支持遵循总部或自行输入（五语）'
        ],
        TH: [
          'ตัวอย่างลิงก์ผู้ดูแล (Open Graph): แชร์ LINE/WhatsApp แล้ว HTML แรกมีชื่อ คำอธิบาย รูป แบรนด์ HQ/ภูมิภาค/ตัวแทนใหญ่ ตาม HQ หรือกรอกเอง (5 ภาษา)'
        ]
      }
    },
    {
      version: '4.20',
      kind: 'minor',
      date: '2026-09-16',
      items: {
        KO: [
          '관리자 로그인 사칭 주의 안내: 영어 등 다른 언어에서도 한글로 남던 본문(최근 본사나 PG사 사칭…)을 5개국어로 표시. 본사 공지도 화면 언어에 맞춤'
        ],
        EN: [
          'Admin login impersonation notice: the Korean leftover paragraph now follows KOR·ENG·JPN·CHN·THA. Headquarters login notices use the on-screen language'
        ],
        JP: [
          '管理者ログインのなりすまし注意: 英語表示でも韓国語のままだった本文を5言語化。本社告知も画面言語に合わせる'
        ],
        CH: [
          '管理员登录防冒充提示：英语等界面中仍显示韩文的正文现支持五语。总部公告随界面语言'
        ],
        TH: [
          'ประกาศแอบอ้างหน้าล็อกอินผู้ดูแล: ย่อหน้าที่ค้างภาษาเกาหลีเมื่อเป็นภาษาอังกฤษ แสดง 5 ภาษาแล้ว ประกาศ HQ ตามภาษาหน้าจอ'
        ]
      }
    },
    {
      version: '4.19',
      kind: 'minor',
      date: '2026-09-16',
      items: {
        KO: [
          '결제내역 VIEW SETTING·그리드: 입력통화, 통화｜금액, 위치, 단말기 등 언어 전환 시 한글로 남던 열 이름을 5개국어로 표시'
        ],
        EN: [
          'Payment history VIEW SETTING and grid: column names that stayed in Korean after a language switch (Input currency, Ccy | amount, Location, Device, and related) now follow KOR·ENG·JPN·CHN·THA'
        ],
        JP: [
          '決済履歴 VIEW SETTING・グリッド: 言語切替後も韓国語のままだった列名（入力通貨、通貨｜金額、位置、端末など）を5言語で表示'
        ],
        CH: [
          '支付明细 VIEW SETTING 与表格：语言切换后仍显示韩文的列名（输入币种、币种｜金额、位置、终端等）现支持五语'
        ],
        TH: [
          'ประวัติชำระ VIEW SETTING และตาราง: ชื่อคอลัมน์ที่ค้างภาษาเกาหลีหลังเปลี่ยนภาษา (สกุลที่ป้อน, สกุล｜ยอด, ตำแหน่ง, อุปกรณ์ ฯลฯ) แสดง 5 ภาษาแล้ว'
        ]
      }
    },
    {
      version: '4.18',
      kind: 'minor',
      date: '2026-09-16',
      items: {
        KO: [
          '관리자 로그인(본사·hqth·jpjp 등 포털 공통): 왼쪽 메인 문구·로그인 패널 로고를 가운데 정렬'
        ],
        EN: [
          'Admin login (HQ and portals such as hqth, jpjp): centered the left-pane wordmark and the login-panel logo'
        ],
        JP: [
          '管理者ログイン(本社・hqth・jpjp等ポータル共通): 左メイン文言・ログインパネルロゴを中央揃え'
        ],
        CH: [
          '管理员登录（本部及 hqth、jpjp 等门户共用）：左侧主文案与登录面板 Logo 改为居中'
        ],
        TH: [
          'หน้าเข้าสู่ระบบผู้ดูแล (HQ และพอร์ทัล hqth, jpjp): จัดกึ่งกลางข้อความฝั่งซ้ายและโลโก้แผงเข้าสู่ระบบ'
        ]
      }
    },
    {
      version: '4.17',
      kind: 'minor',
      date: '2026-09-16',
      items: {
        KO: [
          '포털 서브(hqth·jpjp 등) 관리자 로그인: 같은 보안 토큰이 API 도메인과 포털 호스트로 두 번 전송되어 「보안 확인에 실패」하던 문제를 수정. 본사와 같이 해당 호스트 /api 만 사용'
        ],
        EN: [
          'Portal subdomain admin login (hqth, jpjp, …): fixed security check failing because the same Turnstile token was posted twice (API host and portal host). Login now uses same-origin /api like HQ'
        ],
        JP: [
          'ポータルサブ(hqth・jpjp等)管理者ログイン: 同一セキュリティトークンがAPIドメインとポータルホストへ二重送信され「セキュリティ確認に失敗」していた問題を修正。本社と同様に当該ホストの /api のみ使用'
        ],
        CH: [
          '门户子域（hqth、jpjp 等）管理员登录：修复同一安全令牌被发往 API 域名和门户主机各一次导致「安全验证失败」。现与本部一样只使用该主机 /api'
        ],
        TH: [
          'เข้าสู่ระบบผู้ดูแลบนโดเมนย่อยพอร์ทัล (hqth, jpjp ฯลฯ): แก้กรณีโทเคนความปลอดภัยถูกส่งซ้ำไปทั้งโดเมน API และโฮสต์พอร์ทัลจนยืนยันล้มเหลว ตอนนี้ใช้ /api บนโฮสต์เดียวกันเหมือน HQ'
        ]
      }
    },
    {
      version: '4.16',
      kind: 'minor',
      date: '2026-09-16',
      items: {
        KO: [
          '관리자 로그인 Turnstile은 본사·모든 포털 서브(hqth·jpjp·jp 등 *.icopay.co.kr) 공통. 위젯 성공 후 서버가 「보안 확인에 실패」하던 문제를 수정(방문자 IP·호스트 검증)'
        ],
        EN: [
          'Admin login Turnstile is shared across HQ and all portal subdomains (hqth, jpjp, jp, and any *.icopay.co.kr). Fixed server rejecting tokens after the widget already succeeded (visitor IP and hostname checks)'
        ],
        JP: [
          '管理者ログイン Turnstile は本社・全ポータルサブ(hqth・jpjp・jp 等 *.icopay.co.kr)共通。ウィジェット成功後にサーバが「セキュリティ確認に失敗」していた問題を修正(訪問者IP・ホスト検証)'
        ],
        CH: [
          '管理员登录 Turnstile 为本部及所有门户子域（hqth、jpjp、jp 等 *.icopay.co.kr）共用。修复小组件已成功但服务器仍提示「安全验证失败」(访客 IP 与主机名校验)'
        ],
        TH: [
          'Turnstile เข้าสู่ระบบผู้ดูแลใช้ร่วมกันทั้ง HQ และโดเมนย่อยพอร์ทัลทั้งหมด (hqth, jpjp, jp และ *.icopay.co.kr) แก้กรณีวิดเจ็ตสำเร็จแล้วแต่เซิร์ฟเวอร์แจ้งยืนยันความปลอดภัยล้มเหลว (IP ผู้เข้าชมและโฮสต์)'
        ]
      }
    },
    {
      version: '4.15',
      kind: 'minor',
      date: '2026-09-16',
      items: {
        KO: [
          '리스크설정(실패 쿨다운·자동 비활성카드)을 JPAY뿐 아니라 ElementPay·ChillPay·Eximbay·ILK 등 모든 결제대행사에 동일 적용. JPAY 사후 고위험·PY0124 리스크현황만 JPAY 전용'
        ],
        EN: [
          'Risk settings (fail cooldown and auto-inactive cards) now apply the same way to all processors (ElementPay, ChillPay, Eximbay, ILK), not only JPAY. JPAY post-sale high-risk and PY0124 status remain JPAY-only'
        ],
        JP: [
          'リスク設定(失敗クールダウン・自動非活性カード)をJPAYだけでなくElementPay・ChillPay・Eximbay・ILKなど全決済代行に同一適用。JPAY事後高リスク・PY0124リスク状況のみJPAY専用'
        ],
        CH: [
          '风险设置（失败冷却、自动停用卡）现对所有支付机构（ElementPay、ChillPay、Eximbay、ILK）与 JPAY 同样生效。仅 JPAY 事后高风险与 PY0124 风险现状仍为 JPAY 专用'
        ],
        TH: [
          'ตั้งค่าความเสี่ยง (คูลดาวน์ความล้มเหลวและบัตรปิดใช้อัตโนมัติ) ใช้เหมือนกันกับผู้ให้บริการชำระทุกแห่ง ไม่เฉพาะ JPAY สถานะความเสี่ยงสูงหลังขายและ PY0124 ของ JPAY ยังเป็นเฉพาะ JPAY'
        ]
      }
    },
    {
      version: '4.14',
      kind: 'minor',
      date: '2026-09-16',
      items: {
        KO: [
          '관리자 로그인 Turnstile: Cloudflare 배너 대신 「로봇 접근을 확인 중입니다. 잠시 대기해 주세요.」만 표시'
        ],
        EN: [
          'Admin login Turnstile: replaced the Cloudflare banner with a wait message (“Checking that you are not a robot…”)'
        ],
        JP: [
          '管理者ログイン Turnstile: Cloudflareバナーの代わりに「ロボットによるアクセスでないことを確認しています…」のみ表示'
        ],
        CH: [
          '管理员登录 Turnstile：不再显示 Cloudflare 横幅，仅提示「正在确认您不是机器人，请稍候」'
        ],
        TH: [
          'หน้าเข้าสู่ระบบผู้ดูแล Turnstile: แทนแบนเนอร์ Cloudflare ด้วยข้อความรอ 「กำลังตรวจสอบว่าไม่ใช่หุ่นยนต์…」'
        ]
      }
    },
    {
      version: '4.13',
      kind: 'minor',
      date: '2026-09-15',
      items: {
        KO: [
          '관리자 로그인에 Cloudflare Turnstile 보안 확인을 적용했습니다. icopay.co.kr 및 하위 도메인(hqth 등) 공통 로그인 화면에 표시됩니다'
        ],
        EN: [
          'Admin sign-in now uses Cloudflare Turnstile. The check appears on the shared login page for icopay.co.kr and subdomains (e.g. hqth)'
        ],
        JP: [
          '管理者ログインに Cloudflare Turnstile を適用しました。icopay.co.kr およびサブドメイン(hqth 等)の共通ログイン画面に表示されます'
        ],
        CH: [
          '管理员登录已启用 Cloudflare Turnstile 安全验证。icopay.co.kr 及子域名（如 hqth）共用登录页均会显示'
        ],
        TH: [
          'หน้าเข้าสู่ระบบผู้ดูแลใช้ Cloudflare Turnstile แล้ว แสดงที่หน้า login ร่วมของ icopay.co.kr และโดเมนย่อย (เช่น hqth)'
        ]
      }
    },
    {
      version: '4.12',
      kind: 'minor',
      date: '2026-09-15',
      items: {
        KO: [
          '결제창이동 확인 화면 상단 로고: 웹결제 로고설정(기본·HTML·가맹 로고·미활성)을 그대로 따름'
        ],
        EN: [
          'Checkout-redirect confirm page header logo now follows web-pay logo settings (default, HTML, merchant logo, off)'
        ],
        JP: [
          '決済画面移動の確認ページ上部ロゴ: ウェブ決済のロゴ設定(基本・HTML・加盟店ロゴ・非表示)に従う'
        ],
        CH: [
          '结账跳转确认页顶部 Logo 跟随网页支付 Logo 设置（默认、HTML、商户 Logo、关闭）'
        ],
        TH: [
          'โลโก้หัวหน้ายืนยันย้ายหน้าชำระ ตามตั้งค่าโลโก้ชำระเว็บ (ค่าเริ่มต้น·HTML·โลโก้ร้าน·ปิด)'
        ]
      }
    },
    {
      version: '4.11',
      kind: 'minor',
      date: '2026-09-15',
      items: {
        KO: [
          '결제창이동: 본사설정 따름 제거(기본 비활성). 공개 URL 결제만 적용 — 가맹 API 인라인·리다이렉트·WooCommerce는 제외',
          '웹결제 경고메세지 직접입력: 저장 시 AI 5국어 1회 번역, 결제창 다국어 메뉴에서 해당 언어 표시(표시 시 재번역 없음)'
        ],
        EN: [
          'Checkout redirect: removed Follow HQ (default Inactive). Public URL pay only — not merchant API inline, redirect, or WooCommerce',
          'Web-pay warning custom text: AI translates once into 5 languages on save; language menu shows stored text (no re-translate on view)'
        ],
        JP: [
          '決済画面移動: 「本社設定に従う」削除（既定は非活性）。公開URL決済のみ — 加盟APIインライン・リダイレクト・WooCommerceは対象外',
          'ウェブ決済警告の直接入力: 保存時AIが5言語へ1回翻訳。多言語メニューで保存文を表示（表示時再翻訳なし）'
        ],
        CH: [
          '结账跳转：去掉「遵循总部」（默认停用）。仅公开 URL 支付 — 不含商户 API 内联、跳转、WooCommerce',
          '网页支付警告自定义：保存时 AI 一次译成五语；语言菜单显示已存文案（显示时不再翻译）'
        ],
        TH: [
          'ย้ายหน้าชำระ: ลบ「ตาม HQ」(ค่าเริ่มต้นปิด) ใช้เฉพาะ URL สาธารณะ — ไม่ใช้ API ร้าน inline/redirect/WooCommerce',
          'ข้อความเตือนชำระเว็บแบบกรอกเอง: ตอนบันทึก AI แปลครั้งเดียว 5 ภาษา เมนูภาษาแสดงข้อความที่เก็บไว้ (ไม่แปลใหม่ตอนแสดง)'
        ]
      }
    },
    {
      version: '4.10',
      kind: 'minor',
      date: '2026-09-15',
      items: {
        KO: [
          '웹결제 카드입력 비활성: 카드번호·유효·CVV에 더해 금액·성·이름 입력란도 숨김(안내 문구만 표시)'
        ],
        EN: [
          'Web-pay card input Inactive: also hide amount, first and last name (as well as PAN/expiry/CVV); notice text only'
        ],
        JP: [
          'ウェブ決済カード入力オフ: 番号・有効・CVVに加え金額・姓・名も非表示（案内文のみ）'
        ],
        CH: [
          '网页支付卡号输入停用：除卡号/有效期/CVV外同时隐藏金额与姓名（仅显示提示文案）'
        ],
        TH: [
          'ปิดกรอกบัตรชำระเว็บ: ซ่อนจำนวนเงิน ชื่อ นามสกุล รวมถึงเลขบัตร/หมดอายุ/CVV (แสดงเฉพาะข้อความ)'
        ]
      }
    },
    {
      version: '4.09',
      kind: 'minor',
      date: '2026-09-15',
      items: {
        KO: [
          '웹결제 결제창이동: 구 URL에서 업체코드 또는 임의 URL(서브도메인·외부 포함)로 확인 후 이동/자동이동. 안내 문구는 저장 시 5국어 1회 번역'
        ],
        EN: [
          'Web-pay checkout redirect: from the old URL, confirm or auto-go to a merchant code or any URL (other subdomains/external). Notice text translated once into 5 langs on save'
        ],
        JP: [
          'ウェブ決済の画面移動: 旧URLから加盟店コードまたは任意URL(別サブドメイン・外部含む)へ確認後/自動移動。案内文は保存時5言語1回翻訳'
        ],
        CH: [
          '网页支付结账跳转：从旧地址确认或自动跳转到商户编码或任意网址（含子域名/外部）。说明文案保存时一次译成五语'
        ],
        TH: [
          'ย้ายหน้าชำระเว็บ: จาก URL เดิม ยืนยันหรือย้ายอัตโนมัติไปรหัสร้านค้าหรือ URL ใดก็ได้ (ซับโดเมน/ภายนอก) ข้อความแปลครั้งเดียวตอนบันทึกเป็น 5 ภาษา'
        ]
      }
    },
    {
      version: '4.08',
      kind: 'minor',
      date: '2026-09-15',
      items: {
        KO: [
          '업체등록 웹결제: 경고메세지 URL 자동 하이퍼링크 · 로고설정 옆「카드입력」활성/비활성 · 비활성 시 카드번호·유효·CVV 숨김+안내문구(저장 시 5국어 1회 번역·표시 시 재번역 금지)'
        ],
        EN: [
          'Merchant web pay: auto-hyperlink URLs in warning text · Card input Active/Inactive beside logo setting · Inactive hides PAN/expiry/CVV and shows notice (translate once on save into 5 langs; never re-translate on display)'
        ],
        JP: [
          '加盟店ウェブ決済: 警告文のURL自動ハイパーリンク · ロゴ設定横「カード入力」有効/非活性 · 非活性時は番号・有効・CVV非表示+案内(保存時5言語1回翻訳・表示時再翻訳なし)'
        ],
        CH: [
          '商户网页支付：警告文案 URL 自动超链接 · Logo 旁「卡号输入」启用/停用 · 停用时隐藏卡号/有效期/CVV并显示提示（保存时一次译成五语，显示不再翻译）'
        ],
        TH: [
          'ชำระเว็บร้านค้า: ลิงก์ URL ในข้อความเตือนอัตโนมัติ · 「กรอกบัตร」เปิด/ปิดข้างตั้งค่าโลโก้ · ปิดแล้วซ่อนเลขบัตร/หมดอายุ/CVV + ข้อความ (แปลครั้งเดียวตอนบันทึกเป็น 5 ภาษา ไม่แปลใหม่ตอนแสดง)'
        ]
      }
    },
    {
      version: '4.07',
      kind: 'minor',
      date: '2026-09-15',
      items: {
        KO: [
          '노티관리 OTP: 성공 등록 후 20분 유예가 실제 저장에도 적용(메모리·세션·생성이력). 저장 직전 상태 재동기화'
        ],
        EN: [
          'NOTI provision OTP: 20-minute grace after success now applies on save (memory·session·provision log); re-sync before save'
        ],
        JP: [
          'ノティ管理OTP: 成功登録後20分の猶予を保存時にも適用(メモリ・セッション・履歴)。保存直前に再同期'
        ],
        CH: [
          '通知管理 OTP：成功注册后 20 分钟宽限在保存时生效（内存·会话·创建记录）；保存前重新同步'
        ],
        TH: [
          'OTP จัดการ NOTI: ผ่อนผัน 20 นาทีหลังสำเร็จใช้ตอนบันทึกจริง (หน่วยความจำ·เซสชัน·ประวัติ) ซิงก์ก่อนบันทึก'
        ]
      }
    },
    {
      version: '4.06',
      kind: 'minor',
      date: '2026-09-15',
      items: {
        KO: [
          '업체관리: 채널과 정산주기 사이 「통보」열 — 고객 거래명세서 이메일 발송 사용=ON / 미사용=OFF (가맹점)'
        ],
        EN: [
          'Company list: Notify column between Channel and Settlement cycle — receipt email Use=ON / unused=OFF (merchants)'
        ],
        JP: [
          '業者管理: チャネルと精算周期の間に「通知」列 — 顧客取引明細書メール送信が使用=ON / 未使用=OFF（加盟店）'
        ],
        CH: [
          '企业管理：渠道与结算周期之间「通知」列 — 客户交易明细邮件发用=ON / 未使用=OFF（商户）'
        ],
        TH: [
          'จัดการบริษัท: คอลัมน์แจ้งเตือนระหว่างช่องทางกับรอบชำระ — ส่งอีเมลใบเสร็จลูกค้าใช้=ON / ไม่ใช้=OFF (ร้านค้า)'
        ]
      }
    },
    {
      version: '4.05',
      kind: 'minor',
      date: '2026-09-14',
      items: {
        KO: [
          '업체복사 검색: 업체명(·업체코드) 대소문자 구분 없이 조회'
        ],
        EN: [
          'Copy company search: company name (and code) match case-insensitively'
        ],
        JP: [
          '業者コピー検索: 業者名・コードは大文字小文字を区別しない'
        ],
        CH: [
          '复制商户搜索：商户名（及代码）不区分大小写'
        ],
        TH: [
          'ค้นหาคัดลอกบริษัท: ชื่อ(และรหัส) ไม่แยกตัวพิมพ์เล็ก/ใหญ่'
        ]
      }
    },
    {
      version: '4.04',
      kind: 'minor',
      date: '2026-09-14',
      items: {
        KO: [
          '업체등록: [업체복사] — 동일 업체구분 검색 후 기본정보 복사(가맹점은 상세·계좌·출금제한 포함). 로그인ID·비밀번호·상위는 미복사',
          'Cursor Java Language Server: 워크스페이스에서 site/·대용량 경로 제외(크래시 완화)'
        ],
        EN: [
          'Company register: [Copy company] — search same org type; basic fields (merchant also detail/account/withdraw). Login/password/parent not copied',
          'Cursor Java LS: exclude site/ and heavy paths in workspace settings'
        ],
        JP: [
          '業者登録: [業者コピー] — 同一区分を検索し基本情報をコピー(加盟店は詳細・口座・出金制限も)。ログイン・上位は非コピー',
          'Cursor Java LS: ワークスペースで site/ 等を除外'
        ],
        CH: [
          '企业注册：[复制商户] — 同类型搜索后复制基本信息（商户含详情/账户/出金限制）。不复制登录与上级',
          'Cursor Java LS：工作区排除 site/ 等大目录'
        ],
        TH: [
          'ลงทะเบียนบริษัท: [คัดลอก] — ค้นหาประเภทเดียวกัน คัดลอกข้อมูลพื้นฐาน (ร้านค้ามีรายละเอียด/บัญชี/จำกัดถอน) ไม่คัดลอก Login/parent',
          'Cursor Java LS: ตัด site/ และโฟลเดอร์ใหญ่ใน workspace'
        ]
      }
    },
    {
      version: '4.03',
      kind: 'minor',
      date: '2026-09-14',
      items: {
        KO: [
          '결제내역 빠른기간(당일·당월·전일 등): 한국어만 「전체」로 보이던 오류 수정',
          '빠른기간 라벨 사전 KO를 optMap(전체) 오염에서 분리'
        ],
        EN: [
          'Pay list quick-date buttons: fixed Korean-only showing All instead of Today/This month/…',
          'Separated QD Korean labels from optMap All placeholder'
        ],
        JP: [
          '決済履歴のクイック期間: 韓国語だけ「全体」になる不具合を修正',
          'クイック期間の韓国語ラベルを optMap(全体) 汚染から分離'
        ],
        CH: [
          '支付明细快捷期间：修复仅韩语显示「全部」的问题',
          '快捷期间韩文标签与 optMap「全部」占位分离'
        ],
        TH: [
          'ปุ่มช่วงเร็วรายการชำระ: แก้บั๊กภาษาเกาหลีโชว์ 「전체」แทน วันนี้/เดือนนี้',
          'แยกป้าย KO ของช่วงเร็วออกจาก placeholder 「전체」ของ optMap'
        ]
      }
    },
    {
      version: '4.02',
      kind: 'minor',
      date: '2026-09-14',
      items: {
        KO: [
          '결제내역 상태: ElementPay paid 가 언어 전환 후에도 「성공」으로 유지(KO·EN·JP·CH·TH)',
          '승인 반영 시 상태 표시를 내부 코드(10)로 정규화 · 뱃지 언어 전환 시 status 코드 유지'
        ],
        EN: [
          'Pay list status: ElementPay paid stays as Success after language switch (KO·EN·JP·CH·TH)',
          'Normalize paid marker to status 10; badges keep status code across locale changes'
        ],
        JP: [
          '決済履歴の状態: ElementPay paid が言語切替後も「成功」のまま(KO·EN·JP·CH·TH)',
          '承認時は内部コード10へ正規化。バッジは言語切替時もstatusコードを保持'
        ],
        CH: [
          '支付明细状态：语言切换后 ElementPay paid 仍显示为「成功」(KO·EN·JP·CH·TH)',
          '批准时规范为内部码 10；切换语言时徽章保留 status 代码'
        ],
        TH: [
          'สถานะรายการชำระ: ElementPay paid ยังแสดงเป็น สำเร็จ หลังเปลี่ยนภาษา (KO·EN·JP·CH·TH)',
          'เมื่ออนุมัติปรับเป็นรหัส 10 · ป้ายสถานะเก็บรหัส status ตอนสลับภาษา'
        ]
      }
    },
    {
      version: '4.01',
      kind: 'minor',
      date: '2026-09-14',
      items: {
        KO: [
          '결제내역 등 관리자 화면: 일본어·기타 언어 → 한국어로 되돌릴 때 그리드·검색폼·상단이 일본어에 고정되던 오류 수정',
          '헤더·옵션 라벨은 항상 한국어 키로 복원한 뒤 현재 언어로 표시'
        ],
        EN: [
          'Admin pay list and related screens: fixed KO not restoring after JP/other (grid, search form, top chrome stuck in JP)',
          'Headers/options always restore Korean keys then display in the current locale'
        ],
        JP: [
          '決済履歴など管理画面: 日本語などから韓国語に戻すと日本語のまま固定される不具合を修正',
          'ヘッダー・オプションは常に韓国語キーへ復元してから現在言語で表示'
        ],
        CH: [
          '支付明细等管理端：从日语等切回韩语后仍停留在日语的问题已修复',
          '表头与选项始终先恢复韩文键再按当前语言显示'
        ],
        TH: [
          'หน้าประวัติชำระฝั่งแอดมิน: แก้บั๊กที่กลับเป็นเกาหลีแล้วค้างภาษาญี่ปุ่น (กริด ฟอร์มค้นหา แถบบน)',
          'ส่วนหัว/ตัวเลือกคืนคีย์เกาหลีก่อนแล้วแสดงตามภาษาปัจจุบัน'
        ]
      }
    },
    {
      version: '4.00',
      kind: 'minor',
      date: '2026-09-08',
      items: {
        KO: [
          '결제창 카드 종류: 선택과 번호(BIN)가 다르면 막지 않고 인식 브랜드로 자동 교정(멀티 PG 라우팅은 구체 브랜드 유지, AUTO 고정 아님)',
          '안내 문구 5개국어. 서버 승인·resolve-route·card-policy-check도 동일 기준'
        ],
        EN: [
          'Checkout card brand: on select≠BIN mismatch, auto-correct to detected brand (keep concrete brand for multi-PG routing; not forced AUTO)',
          'Notice in 5 languages; sale / resolve-route / card-policy-check aligned'
        ],
        JP: [
          '決済画面カードブランド: 選択≠番号のとき拒否せず認識ブランドへ自動修正(マルチPGは具体ブランド維持、AUTO固定なし)',
          '案内5言語。承認・resolve-route・card-policy-checkも同一'
        ],
        CH: [
          '支付页卡品牌：选择与卡号不符时不拦截，自动更正为识别品牌（多 PG 路由保留具体品牌，非强制 AUTO）',
          '提示五语；批准 / resolve-route / card-policy-check 一致'
        ],
        TH: [
          'หน้าชำระ: ถ้าแบรนด์ที่เลือกไม่ตรงหมายเลข จะปรับเป็นแบรนด์ที่ตรวจจับ (คงแบรนด์จริงสำหรับ multi-PG ไม่บังคับ AUTO)',
          'ข้อความ 5 ภาษา; sale / resolve-route / card-policy-check ตามเกณฑ์เดียวกัน'
        ]
      }
    },
    {
      version: '3.99',
      kind: 'minor',
      date: '2026-09-08',
      items: {
        KO: [
          'ElementPay Pay 콜백: 승인(10) 재통보·주문/금액 표기 차이 시에도 205 확인 응답(206/475 반복→Cabinet disputable 감소)',
          'getStatus 208(콜백 한도): 승인 유지 + 결제내역 「성공 · 콜백이슈」표시(5개국어). NOTI는 EP 응답 즉시 패스스루·가맹 릴레이 비동기'
        ],
        EN: [
          'ElementPay Pay callback: ack 205 on already-paid retries and order/amount label mismatches (fewer 206/475 → less Cabinet disputable)',
          'getStatus 208 (callback limit): keep approval + show Success · Callback issue (5 langs). NOTI returns EP body immediately; merchant relay async'
        ],
        JP: [
          'ElementPay Payコールバック: 承認済再通知・注文/金額表記差でも205確認(206/475反復→Cabinet disputable低減)',
          'getStatus 208(コールバック上限): 承認維持 + 「成功 · コールバック問題」(5言語)。NOTIはEP応答を即パススルー、加盟店リレーは非同期'
        ],
        CH: [
          'ElementPay Pay 回调：已批准重试及订单/金额标注差异仍回 205（减少 206/475→Cabinet disputable）',
          'getStatus 208（回调上限）：保留批准并显示「成功 · 回调异常」（5语）。NOTI 立即透传 EP 正文，商户转发异步'
        ],
        TH: [
          'ElementPay Pay callback: ตอบ 205 เมื่ออนุมัติแล้ว/เลขออเดอร์·ยอดไม่ตรงรูปแบบ (ลด 206/475→disputable)',
          'getStatus 208 (ขีดจำกัด callback): คงการอนุมัติ + แสดง「สำเร็จ · ปัญหา callback」(5 ภาษา). NOTI ส่งต่อ EP ทันที รีเลย์ร้านแบบ async'
        ]
      }
    },
    {
      version: '3.98',
      kind: 'minor',
      date: '2026-09-07',
      items: {
        KO: [
          'URL결제 DP/BL: 「정책 기본값」설정 추가 — 비활성 시 적용(기존 코드 하드코딩 JPY/KRW 0·그 외 2 대체, 본사 저장·수정 가능)',
          '팩토리 기본값 복원·통화별 커스텀과 분리. 견적·결제창은 서버 정책 기본값을 따름'
        ],
        EN: [
          'URL-pay DP/BL: add Policy defaults (used when custom Off) — replaces hardcoded JPY/KRW 0 / others 2; HQ editable',
          'Factory restore; checkout uses server policy defaults'
        ],
        JP: [
          'URL決済DP/BL: 「政策既定値」追加 — カスタム無効時に適用(旧ハードコード代替、本社で編集可)',
          'ファクトリ復元。見積・決済画面はサーバ政策既定に従う'
        ],
        CH: [
          'URL 支付 DP/BL：新增「政策默认值」（自定义停用时应用）— 替代原硬编码，总部可改',
          '恢复出厂默认；支付页跟随服务器政策默认'
        ],
        TH: [
          'URL DP/BL: เพิ่ม「ค่าเริ่มต้นนโยบาย」ใช้เมื่อปิดกำหนดเอง — แทนฮาร์ดโค้ด แก้ที่ HQ ได้',
          'คืนค่าโรงงาน; หน้าชำระตามค่าเริ่มต้นจากเซิร์ฟเวอร์'
        ]
      }
    },
    {
      version: '3.97',
      kind: 'minor',
      date: '2026-09-07',
      items: {
        KO: [
          'URL결제 청구금액 소수(DP/BL): 비활성=레거시 기본으로 계속 청구·표시(끄기 아님). 수정·저장·취소·전역값·기본값 복원 추가',
          '수수료내역(정산금액): 기본값 복원 추가. 「전역값」=기본(통화 미지정) 복사(수정 전 복원 아님)'
        ],
        EN: [
          'URL-pay charge round (DP/BL): Off = legacy defaults still charge/show (not disabled). Add edit/save/cancel/global/restore-defaults',
          'Fee history (settlement): add restore defaults. Global = copy Default (unspecified), not undo-edit'
        ],
        JP: [
          'URL決済請求小数(DP/BL): 無効=レガシー既定で請求・表示継続。修正・保存・取消・全域・既定復元を追加',
          '手数料明細(精算): 既定復元追加。「全域値」=未指定既定のコピー(編集前復元ではない)'
        ],
        CH: [
          'URL 支付请求小数(DP/BL)：停用=仍按旧默认计费/显示。新增修改/保存/取消/全局/恢复默认',
          '手续费明细（结算）：新增恢复默认。「全局值」=复制未指定默认（非撤销编辑）'
        ],
        TH: [
          'ปัดยอดเรียกเก็บ URL (DP/BL): ปิด=ยังคิด/แสดงตามค่าเดิม. เพิ่มแก้/บันทึก/ยกเลิก/ค่ากลาง/คืนค่าเริ่มต้น',
          'ประวัติค่าธรรมเนียม: เพิ่มคืนค่าเริ่มต้น 「ค่ากลาง」=คัดลอกค่าเริ่มต้น (ไม่ใช่ยกเลิกการแก้)'
        ]
      }
    },
    {
      version: '3.96',
      kind: 'minor',
      date: '2026-09-07',
      items: {
        KO: [
          'URL결제: 청구금액 소수 처리를 DP/BL 전용으로 명시 — 사용(활성/비활성)·비고 추가',
          '비활성 시 기존과 동일, 활성 시 실결제 통화별 소수·절상 적용(예: THB 0+절상 123.45→124). 일반(STANDARD)에는 미적용',
          '결제창 청구예상이 HQ 설정과 동일하게 반영되도록 수정'
        ],
        EN: [
          'URL-pay: charge-amount rounding is DP/BL-only — add enable/disable and remarks',
          'When off: legacy defaults; when on: per settlement currency (e.g. THB 0+ceiling 123.45→124). Not applied to STANDARD',
          'Checkout estimate now follows HQ charge-round settings'
        ],
        JP: [
          'URL決済: 請求額小数処理をDP/BL専用に明示 — 有効/無効・備考を追加',
          '無効時は従来どおり、有効時は実決済通貨ごとの小数・切上(例: THB 0+切上 123.45→124)。STANDARDには非適用',
          '決済画面の請求見積が本社設定と同じになるよう修正'
        ],
        CH: [
          'URL 支付：请求金额小数处理标明为 DP/BL 专用 — 增加启用/停用与备注',
          '停用=旧默认；启用=按实付币种小数/进位（如 THB 0+进位 123.45→124）。不适用于 STANDARD',
          '支付页预计扣款与总部设置一致'
        ],
        TH: [
          'URL จ่าย: ปัดทศนิยมยอดเรียกเก็บเป็นเฉพาะ DP/BL — เพิ่มเปิด/ปิดและหมายเหตุ',
          'ปิด=ค่าเดิม; เปิด=ตามสกุลชำระจริง (เช่น THB 0+ปัดขึ้น 123.45→124) ไม่ใช้กับ STANDARD',
          'ประมาณการในหน้าชำระตรงกับการตั้งค่า HQ'
        ]
      }
    },
    {
      version: '3.95',
      kind: 'minor',
      date: '2026-09-07',
      items: {
        KO: [
          '전산·동기화: 수수료내역(정산금액) 소수 0에서도 절상·반올림·버림 정상 적용',
          'URL결제: 청구금액(실결제 통화) 소수·절상/반올림/버림 설정 추가 — DP·일반 URL 청구에 반영'
        ],
        EN: [
          'Ledger sync: fee/settlement rounding modes apply even when decimal places = 0',
          'URL-pay: add charge-amount decimal/ceiling/round/down by settlement currency (DP and standard URL)'
        ],
        JP: [
          '電算・同期: 手数料明細(精算金額)で小数0でも切上・四捨五入・切捨を適用',
          'URL決済: 請求額(実決済通貨)の小数・切上/四捨五入/切捨設定を追加'
        ],
        CH: [
          '账务同步：手续费明细（结算金额）小数位为 0 时仍可应用进位/四舍五入/截断',
          'URL 支付：新增实付币种的请求金额小数与进位规则（DP/普通 URL）'
        ],
        TH: [
          'บัญชี/ซิงค์: ใช้ปัดขึ้น/ปัดเศษ/ตัดทิ้งได้แม้ทศนิยม=0 ในประวัติค่าธรรมเนียม (ยอดชำระบัญชี)',
          'URL จ่าย: เพิ่มตั้งทศนิยม/ปัดขึ้นของยอดเรียกเก็บตามสกุลชำระจริง'
        ]
      }
    },
    {
      version: '3.94',
      kind: 'minor',
      date: '2026-09-05',
      items: {
        KO: [
          '본사 URL결제설정: 표시통화 마진율·금액·BOT 기준일 시뮬레이션(미리보기) 추가 — 저장·실결제 영향 없음'
        ],
        EN: [
          'HQ URL-pay settings: add display-currency margin/amount/BOT rate simulation (preview only — does not save or charge)'
        ],
        JP: [
          '本社URL決済設定: 表示通貨マージン・金額・BOT基準日のシミュレーション(プレビュー)を追加 — 保存・実決済に影響なし'
        ],
        CH: [
          '总部 URL 支付设置：新增显示币种加点/金额/BOT 基准日模拟（仅预览，不影响保存与实付）'
        ],
        TH: [
          'ตั้งค่า URL จ่าย HQ: เพิ่มจำลองมาร์จิ้น/จำนวน/วันอัตรา BOT ตามสกุลแสดง (พรีวิวเท่านั้น ไม่บันทึก/ไม่คิดเงินจริง)'
        ]
      }
    },
    {
      version: '3.93',
      kind: 'minor',
      date: '2026-09-04',
      items: {
        KO: [
          'ElementPay 웹훅: Cabinet Events의 payment.paid·payment.charged를 승인(10)으로 반영 — Events 목록에 pay 항목이 없어도 결제내역 동기화'
        ],
        EN: [
          'ElementPay webhook: map Cabinet Events payment.paid / payment.charged to Paid (10) — sync list even when Events has no separate pay checkbox'
        ],
        JP: [
          'ElementPay Webhook: Cabinet Eventsのpayment.paid・payment.chargedを承認(10)に反映 — Eventsにpayがなくても履歴同期'
        ],
        CH: [
          'ElementPay Webhook：将 Cabinet Events 的 payment.paid / payment.charged 映射为成功(10) — Events 无单独 pay 项也可同步明细'
        ],
        TH: [
          'Webhook ElementPay: แมป payment.paid / payment.charged จาก Cabinet Events เป็นสำเร็จ(10) — ซิงก์รายการแม้ Events ไม่มี pay แยก'
        ]
      }
    },
    {
      version: '3.92',
      kind: 'minor',
      date: '2026-09-04',
      items: {
        KO: [
          'URL 결제 결과(pay-result): 웹결제 로고설정(본사설정따름·기본·기본HTML·활성·미활성)을 결제창과 동일 적용 — 미활성 시 ICOPAY 텍스트'
        ],
        EN: [
          'URL pay-result: apply the same web-pay logo setting (Follow HQ / Default / HTML / Active / Inactive) as checkout — Inactive shows ICOPAY text'
        ],
        JP: [
          'URL決済結果: ウェブ決済ロゴ設定(本社準拠・基本・HTML・有効・無効)を決済画面と同一適用 — 無効時はICOPAYテキスト'
        ],
        CH: [
          'URL 支付结果页：与结账页相同的网页支付 Logo 设置（跟随总部/默认/HTML/启用/停用）— 停用时显示 ICOPAY 文字'
        ],
        TH: [
          'หน้าผล URL จ่าย: ใช้การตั้งโลโก้เว็บชำระเดียวกับหน้าชำระ (ตาม HQ/ค่าเริ่ม/HTML/เปิด/ปิด) — ปิดแล้วแสดงข้อความ ICOPAY'
        ]
      }
    },
    {
      version: '3.91',
      kind: 'minor',
      date: '2026-09-04',
      items: {
        KO: [
          'ElementPay RESULT 노티: merchantId(업체코드)를 PG MID로 오인해 COMP_MID_MISMATCH(MID불일치) 나던 수신 해석 수정 — 노티센터 수령·결제내역 동기화 정상화'
        ],
        EN: [
          'ElementPay RESULT notify: stop treating merchantId (Comp-Id) as PG MID causing COMP_MID_MISMATCH — fix inbound parse so HQ notify log and status sync succeed'
        ],
        JP: [
          'ElementPay RESULT通知: merchantId(店舗コード)をPG MIDと誤認しCOMP_MID_MISMATCHになっていた受信解釈を修正'
        ],
        CH: [
          'ElementPay RESULT 通知：修正将 merchantId（商户编码）误当作 PG MID 导致 COMP_MID_MISMATCH 的接收解析'
        ],
        TH: [
          'แจ้ง RESULT ของ ElementPay: แก้การตีความ merchantId (รหัสร้าน) เป็น PG MID จนเกิด COMP_MID_MISMATCH'
        ]
      }
    },
    {
      version: '3.90',
      kind: 'minor',
      date: '2026-09-04',
      items: {
        KO: [
          'ElementPay URL결제 결과: NOTI PaymentStatus=0(성공)을 실패로 오인하던 pay-result 수정 · getStatus 폴링으로 결제내역 요청→성공 동기화 · success/reject/waiting 복귀 URL 구분'
        ],
        EN: [
          'ElementPay URL-pay result: treat NOTI PaymentStatus=0 as success on pay-result · poll getStatus to sync list from Requested→Paid · distinct success/reject/waiting return URLs'
        ],
        JP: [
          'ElementPay URL決済結果: NOTIのPaymentStatus=0を成功と認識 · getStatusポーリングで履歴をリクエスト→成功へ同期 · success/reject/waiting復帰URLを分離'
        ],
        CH: [
          'ElementPay URL支付结果：pay-result 正确识别 NOTI PaymentStatus=0 为成功 · getStatus 轮询将明细从请求同步为成功 · 区分 success/reject/waiting 回跳 URL'
        ],
        TH: [
          'ผล URL จ่าย ElementPay: รู้จัก PaymentStatus=0 จาก NOTI ว่าสำเร็จ · โพล getStatus ให้รายการจากขอ→สำเร็จ · แยก URL กลับ success/reject/waiting'
        ]
      }
    },
    {
      version: '3.89',
      kind: 'minor',
      date: '2026-09-04',
      items: {
        KO: [
          'ElementPay INLINE: 라이브에서 EP 호스티드 카드폼(Place my order)으로 바로 이동하던 경로 제거 — ICOPAY 1회 입력 후 KTC/Bangkok Bank 자동 제출 우선(이중 카드입력 수정)'
        ],
        EN: [
          'ElementPay INLINE: stop jumping to EP hosted card form (Place my order) on live — prefer KTC/Bangkok Bank auto-submit after one ICOPAY card entry (fix double card entry)'
        ],
        JP: [
          'ElementPay INLINE: 本番でEPホスト型カードフォーム(Place my order)へ直遷移していた経路を廃止 — ICOPAY1回入力後KTC/Bangkok Bank自動送信を優先(二重入力修正)'
        ],
        CH: [
          'ElementPay INLINE：取消正式环境直接跳转 EP 托管卡表单（Place my order）— ICOPAY 一次输入后优先 KTC/Bangkok Bank 自动提交（修复重复输卡）'
        ],
        TH: [
          'ElementPay INLINE: หยุดพาไปฟอร์มบัตรโฮสต์ของ EP (Place my order) บนไลฟ์ — หลังกรอกครั้งเดียวที่ ICOPAY ให้ส่งอัตโนมัติ KTC/Bangkok Bank ก่อน (แก้กรอกบัตรซ้ำ)'
        ]
      }
    },
    {
      version: '3.88',
      kind: 'minor',
      date: '2026-09-04',
      items: {
        KO: [
          '가맹 웹결제: 배송·이메일·국가·전화 선택값을 활성/비활성으로 통일. 구매자입력 프리셋은 비활성|기본형|1형… 선택',
          '프리셋 활성(기본형·N형)이면 프리셋 우선, 비활성일 때만 가맹 개별 4항목 설정이 반영. 다국어(본사·가맹) 보강'
        ],
        EN: [
          'Merchant web pay: shipping·email·country·phone labels are Active/Inactive. Buyer preset: Inactive | Default | 1형…',
          'When a preset is selected it wins; only Inactive allows per-field merchant settings. i18n (HQ·merchant) reinforced'
        ],
        JP: [
          '加盟ウェブ決済: 配送・メール・国・電話を活性/非活性に統一。購入者入力プリセットは非活性|基本型|1型…',
          'プリセット選択時はプリセット優先。非活性のときのみ加盟個別4項目が反映。多言語(本社・加盟)補強'
        ],
        CH: [
          '商户网页支付：配送·邮箱·国家·电话统一为启用/停用。买家输入预设：停用|默认型|1형…',
          '选中预设时以预设为准；仅「停用」时商户四项单独设置生效。多语言（总部·商户）加强'
        ],
        TH: [
          'ชำระเว็บร้าน: ที่อยู่·อีเมล·ประเทศ·โทร เป็นเปิด/ปิดใช้งาน พรีเซ็ตผู้ซื้อ: ปิด|ค่าเริ่มต้น|1형…',
          'เลือกพรีเซ็ตแล้วใช้พรีเซ็ต ปิดใช้งานเท่านั้นที่ตั้ง 4 ช่องเองได้ เสริม i18n (HQ·ร้าน)'
        ]
      }
    },
    {
      version: '3.87',
      kind: 'minor',
      date: '2026-09-04',
      items: {
        KO: [
          '본사 구매자입력 프리셋·결제창 표시 기본값(이메일·국가·전화·배송) 선택 문구를 「사용/미사용」→「활성/비활성」으로 통일'
        ],
        EN: [
          'HQ buyer-input preset and checkout display defaults (email·country·phone·shipping): labels changed from Use/Unused to Active/Inactive'
        ],
        JP: [
          '本社の購入者入力プリセット・決済画面表示既定(メール・国・電話・配送)の選択肢を「使用/未使用」→「活性/非活性」に統一'
        ],
        CH: [
          '总部买家输入预设与结账显示默认（邮箱·国家·电话·配送）选项由「使用/未使用」改为「启用/停用」'
        ],
        TH: [
          'พรีเซ็ตช่องผู้ซื้อและค่าแสดงผลหน้าชำระของ HQ (อีเมล·ประเทศ·โทร·ที่อยู่) เปลี่ยนป้ายจาก ใช้/ไม่ใช้ เป็น เปิด/ปิดใช้งาน'
        ]
      }
    },
    {
      version: '3.86',
      kind: 'minor',
      date: '2026-09-04',
      items: {
        KO: [
          '결제창 구매자입력 프리셋: 본사에서 기본형·1형·2형…을 무제한 관리(표 CRUD). 가맹은 「본사설정따름」=기본형 또는 N형 선택 시 이메일·국가·전화·배송 Y/N 자동 채움',
          '가맹이 사용 중인 프리셋은 삭제 불가. 기본형 수정은 본사 결제창 표시 기본값과 동기화'
        ],
        EN: [
          'Checkout buyer-input presets: HQ manages Default + 1형·2형… (unlimited table CRUD). Merchants: Follow HQ = Default, or pick N형 to fill email·country·phone·shipping Y/N',
          'Cannot delete presets in use by merchants. Editing Default syncs HQ checkout display defaults'
        ],
        JP: [
          '決済画面の購入者入力プリセット: 本社が基本型・1型・2型…を無制限管理(表CRUD)。加盟は「本社設定に従う」=基本型、またはN型選択でメール・国・電話・配送のY/Nを自動入力',
          '加盟使用中のプリセットは削除不可。基本型の編集は本社決済画面表示既定と同期'
        ],
        CH: [
          '结账买家输入预设：总部无限管理默认型·1형·2형…（表 CRUD）。商户「跟随总部」=默认型，或选 N형 自动填入邮箱·国家·电话·配送 Y/N',
          '商户正在使用的预设不可删除。修改默认型与总部结账显示默认同步'
        ],
        TH: [
          'พรีเซ็ตช่องผู้ซื้อหน้าชำระ: HQ จัดการค่าเริ่มต้น·1형·2형… ไม่จำกัด (ตาราง CRUD) ร้านตาม HQ=ค่าเริ่มต้น หรือเลือก N형 เติม Y/N อีเมล·ประเทศ·โทร·ที่อยู่',
          'พรีเซ็ตที่ร้านใช้อยู่ลบไม่ได้ แก้ค่าเริ่มต้นซิงก์กับค่าแสดงผลหน้าชำระของ HQ'
        ]
      }
    },
    {
      version: '3.85',
      kind: 'minor',
      date: '2026-09-04',
      items: {
        KO: [
          '결제창 구매자 입력 공통화: 이메일·국가코드·전화번호(+기존 배송주소)를 본사 기본값·가맹(본사설정 따름)에서 전 PG 동일 적용',
          '구 JPAY 고객 정보 1·2·3형 UI 제거 — 공통 토글로 대체. URL/API 화면 표시 프리셋은 유지'
        ],
        EN: [
          'Checkout buyer fields unified: email, country code, phone (+ shipping) — HQ defaults and merchant Follow HQ apply to all PGs',
          'Removed JPAY-only customer field types 1·2·3 UI — replaced by shared toggles. URL/API display presets unchanged'
        ],
        JP: [
          '決済画面の購入者入力を共通化: メール・国コード・電話(+配送)を本社既定・加盟(本社に従う)で全PG同一適用',
          '旧JPAY顧客情報1・2・3型UI削除—共通トグルに置換。URL/API画面表示プリセットは維持'
        ],
        CH: [
          '结账买家输入统一：邮箱、国家代码、电话（+配送）—总部默认与商户「遵循总部」对全部 PG 生效',
          '移除仅 JPAY 的客户信息 1·2·3 型 UI，改为共用开关。URL/API 显示预设保留'
        ],
        TH: [
          'รวมช่องผู้ซื้อหน้าชำระ: อีเมล รหัสประเทศ โทร (+ที่อยู่) — ค่า HQ และร้านตาม HQ ใช้ร่วมทุก PG',
          'ลบ UI แบบ JPAY 1·2·3 แทนด้วยสวิตช์ร่วม พรีเซ็ตแสดงผล URL/API คงเดิม'
        ]
      }
    },
    {
      version: '3.84',
      kind: 'minor',
      date: '2026-09-04',
      items: {
        KO: [
          'PG 아웃바운드 URL 가맹 비식별 보강: JPAY notify/callback·ElementPay return은 ICOPAY·NOTI(noti.icopay.net)만 허용, 가맹 몰 도메인 차단',
          '업체코드(compId/icopayCompId)는 노티 라우팅용으로 유지. ChillPay ReturnUrl 신뢰 호스트에 NOTI 도메인 추가'
        ],
        EN: [
          'PG outbound URL hardening: JPAY notify/callback and ElementPay return allow only ICOPAY/NOTI hosts; merchant shop domains blocked',
          'Merchant code (compId/icopayCompId) kept for notify routing. ChillPay ReturnUrl trust list includes NOTI'
        ],
        JP: [
          'PG送信URL強化: JPAY notify/callback・ElementPay returnはICOPAY・NOTIのみ許可、加盟店ショップドメイン遮断',
          '業者コード(compId)は通知ルーティング用に維持。ChillPay ReturnUrl信頼ホストにNOTI追加'
        ],
        CH: [
          'PG出站URL加固：JPAY notify/callback、ElementPay return仅允许ICOPAY/NOTI，拦截商户商城域名',
          '保留商户代码(compId)用于通知路由。ChillPay ReturnUrl信任主机加入NOTI'
        ],
        TH: [
          'เสริม URL ขาออก PG: JPAY notify/callback และ ElementPay return อนุญาตเฉพาะ ICOPAY/NOTI บล็อกโดเมนร้านค้า',
          'คงรหัสร้าน (compId) สำหรับเร้าต์ notify และเพิ่ม NOTI ในโฮสต์ที่ ChillPay ไว้ใจ'
        ]
      }
    },
    {
      version: '3.83',
      kind: 'minor',
      date: '2026-09-04',
      items: {
        KO: [
          'ElementPay getStatus 자동 배치 기본 OFF + 완화(최근 2일·5건·30분·지연). 연속 payment_id 조회 재발 방지',
          '상태 맞춤은 가맹 Status API(자사 주문) 또는 본사 수동 reconcile만. 웹훅 정상화가 1차 경로'
        ],
        EN: [
          'ElementPay auto getStatus batch OFF by default + throttle (2 days, 5/batch, 30 min, delay). Prevents sequential payment_id scans',
          'Status sync only via merchant Status API (own orders) or HQ manual reconcile; webhooks remain primary'
        ],
        JP: [
          'ElementPay 自動getStatusバッチ既定OFF＋抑制（直近2日・5件・30分・遅延）。連続payment_id照会の再発防止',
          '状態合わせは加盟Status API（自社注文）または本社手動のみ。Webhookが主経路'
        ],
        CH: [
          'ElementPay 自动 getStatus 批次默认关闭 + 限流（近2天、每批5、30分钟、延迟）。防止连续 payment_id 再发',
          '状态同步仅商户 Status API（本店订单）或总部手动；Webhook 仍为第一路径'
        ],
        TH: [
          'ปิดชุด getStatus อัตโนมัติเป็นค่าเริ่มต้น + จำกัด (2 วัน ชุดละ 5 ทุก 30 นาที มีดีเลย์) กันสแกน payment_id ซ้ำ',
          'ซิงก์สถานะเฉพาะ Status API ของร้าน (ออเดอร์ตนเอง) หรือ HQ มือ; webhook เป็นหลัก'
        ]
      }
    },
    {
      version: '3.82',
      kind: 'minor',
      date: '2026-09-04',
      items: {
        KO: [
          'ElementPay: 웹훅(NOTI→ICOPAY) 누락 시에도 getStatus로 요청(08) 대기건을 성공/거절로 자동·강제 동기화(5분 스케줄·본사 API·가맹 Status API)',
          '가맹 Status API가 EP 대기건 조회 시 getStatus 재동기화. 결제통보(가맹 Callback)도 상태 반영 후 재발송',
          'EP 콜백 금액 검증: 실결제·method_amount·표시금액(DP) 일치 허용 — 금액 불일치 475 오판 완화'
        ],
        EN: [
          'ElementPay: auto/force sync of pending (08) via getStatus when NOTI→ICOPAY webhooks are missing (5‑min job, HQ API, merchant Status API)',
          'Merchant Status API re-syncs EP pending via getStatus; merchant notify fires after update',
          'EP callback amount check accepts settlement, method_amount, or display (DP) amounts'
        ],
        JP: [
          'ElementPay: NOTI→ICOPAY Webhook欠落時も getStatus で待機(08)を成功/拒否へ自動・強制同期（5分・本社API・加盟Status）',
          '加盟Status APIが EP 待機時 getStatus 再同期。状態反映後に加盟通知再送',
          'EPコールバック金額: 実決済・method_amount・表示額(DP)一致を許容'
        ],
        CH: [
          'ElementPay：NOTI→ICOPAY Webhook 缺失时仍用 getStatus 自动/强制同步待处理(08)（5分钟任务、总部 API、商户 Status）',
          '商户 Status API 对待处理 EP 用 getStatus 再同步；状态更新后重发商户通知',
          'EP 回调金额校验：实结算 / method_amount / 展示额(DP) 任一匹配即可'
        ],
        TH: [
          'ElementPay: ซิงก์ค้าง (08) อัตโนมัติ/บังคับด้วย getStatus เมื่อ webhook NOTI→ICOPAY ขาด (งาน 5 นาที, API HQ, Status ร้าน)',
          'Status API ของร้านซิงก์ EP ที่ค้างด้วย getStatus และส่งแจ้งร้านหลังอัปเดต',
          'ตรวจยอด callback EP: ยอมรับยอดชำระจริง / method_amount / ยอดแสดง (DP)'
        ]
      },
      howTo: {
        KO: [
          {
            title: '대기 EP 건 동기화',
            steps: [
              '본사: POST /api/hq/pgApiMng/elementpayReconcilePending — paymentIds 또는 runBatch=true',
              '가맹: Status API로 orderNo 조회 시 대기건이면 getStatus 자동 동기화',
              '스케줄: 5분마다 생성 5분 이상 지난 ElementPay 요청(08) 자동 조회 (15분 이상이면 거절 확정)'
            ]
          }
        ],
        EN: [
          {
            title: 'Sync stuck ElementPay txns',
            steps: [
              'HQ: POST /api/hq/pgApiMng/elementpayReconcilePending with paymentIds or runBatch=true',
              'Merchant Status API auto-syncs pending EP via getStatus',
              'Scheduler every 5 min for ElementPay pending older than 5 min (finalize reject after 15 min)'
            ]
          }
        ],
        JP: [
          {
            title: 'ElementPay 待機の同期',
            steps: [
              '本社: POST /api/hq/pgApiMng/elementpayReconcilePending（paymentIds または runBatch=true）',
              '加盟 Status API が待機時 getStatus 同期',
              '5分ごとスケジューラ（15分超で拒否確定）'
            ]
          }
        ],
        CH: [
          {
            title: '同步卡住的 ElementPay',
            steps: [
              '总部：POST /api/hq/pgApiMng/elementpayReconcilePending（paymentIds 或 runBatch=true）',
              '商户 Status API 对待处理自动 getStatus',
              '每 5 分钟调度（超过 15 分钟则确认拒绝）'
            ]
          }
        ],
        TH: [
          {
            title: 'ซิงก์รายการ ElementPay ที่ค้าง',
            steps: [
              'HQ: POST /api/hq/pgApiMng/elementpayReconcilePending (paymentIds หรือ runBatch=true)',
              'Status API ของร้านซิงก์อัตโนมัติเมื่อค้าง',
              'ทุก 5 นาที (เกิน 15 นาทียืนยันปฏิเสธ)'
            ]
          }
        ]
      }
    },
    {
      version: '3.81',
      kind: 'minor',
      date: '2026-09-02',
      items: {
        KO: [
          'URL결제 가맹 메뉴얼 V2.80: 전 PG 공통 DP·단독/멀티 혼용·API prepare 표시통화·총판통화 vs URL결제설정 실결제 통화 안내. 5개국어 HTML/PDF',
          '플랫폼 가이드·가맹 API 문서 동기화. 신규 PG는 체크리스트 연동 시 동일 DP 사용'
        ],
        EN: [
          'URL pay merchant manual V2.80: all-PG DP, single vs multi mix, API prepare display currency, distributor vs HQ settlement. 5-language HTML/PDF',
          'Platform & merchant API docs synced. New PGs get the same DP when checklist-wired'
        ],
        JP: [
          'URL決済加盟マニュアルV2.80: 全PG共通DP・単独/混在・API表示通貨・総代理通貨と実決済。5言語HTML/PDF',
          'プラットフォーム・加盟API文書同期。新規PGはチェックリスト実装で同一DP'
        ],
        CH: [
          'URL 支付商户手册 V2.80：全 PG DP、单/多混用、API 展示币、总代理币与实结算。5 语 HTML/PDF',
          '平台与商户 API 文档同步。新 PG 按清单接入即可同 DP'
        ],
        TH: [
          'คู่มือ URL ร้าน V2.80: DP ทุก PG เดี่ยว/ผสม API สกุลแสดง สกุลตัวแทน vs ชำระจริง. HTML/PDF 5 ภาษา',
          'ซิงก์คู่มือแพลตฟอร์ม/API PG ใหม่ใช้ DP เดียวกันเมื่อทำเช็คลิสต์'
        ]
      },
      howTo: {
        KO: [
          {
            title: '표시통화 DP 사용 (본사)',
            steps: [
              '본사 → URL결제설정에서 기능 ON',
              '해당 PG 행 amountMode = DISPLAY 또는 BLIND',
              '표시통화·실결제 통화(settlementCurrency)·FX 설정 (일반 STANDARD면 총판 통화만 사용)',
              '가맹 운영 URL PG 바인딩 확인 후 결제 URL·API prepare 테스트'
            ]
          },
          {
            title: '신규 결제대행사 추가 시',
            steps: [
              '통합 prepare/sale·중립 checkout 경로 등록',
              'MerchantCheckoutPrepareCurrencyService 로 DP/일반 통화 공통 처리',
              '결제 HTML이 url-pay-public-shell DP 패턴 공유',
              '다국어 5개 + 플랫폼 버전 +0.1 + 메뉴얼 반영'
            ]
          }
        ],
        EN: [
          {
            title: 'Enable display-currency DP (HQ)',
            steps: [
              'HQ → URL pay settings: feature ON',
              'Set PG amountMode = DISPLAY or BLIND',
              'Set display/settlement currency and FX (STANDARD uses distributor currency only)',
              'Confirm merchant URL PG binding; test checkout URL and API prepare'
            ]
          },
          {
            title: 'When adding a new PG',
            steps: [
              'Register unified prepare/sale and neutral checkout routes',
              'Use MerchantCheckoutPrepareCurrencyService for DP/standard currency',
              'Share url-pay-public-shell DP patterns in checkout HTML',
              '5 languages + platform version +0.1 + update manuals'
            ]
          }
        ],
        JP: [
          {
            title: '表示通貨DPの有効化（本社）',
            steps: [
              '本社→URL決済設定で機能ON',
              '当該PGのamountModeをDISPLAYまたはBLIND',
              '表示・実決済通貨とFXを設定（STANDARDは総代理通貨のみ）',
              '加盟のURL PGバインド確認後、決済URL・API prepareをテスト'
            ]
          },
          {
            title: '新規決済代行追加時',
            steps: [
              '統合prepare/sale・中立checkoutを登録',
              'MerchantCheckoutPrepareCurrencyServiceでDP/通常通貨を共通処理',
              '決済HTMLでurl-pay-public-shellのDPパターンを共有',
              '5言語 + プラットフォーム版+0.1 + マニュアル反映'
            ]
          }
        ],
        CH: [
          {
            title: '启用展示币 DP（总部）',
            steps: [
              '总部 → URL 支付设置：功能开启',
              '该 PG 的 amountMode = DISPLAY 或 BLIND',
              '设置展示/实结算币与 FX（STANDARD 仅用总代理币）',
              '确认商户 URL PG 绑定后测试支付 URL 与 API prepare'
            ]
          },
          {
            title: '新增支付机构时',
            steps: [
              '注册统一 prepare/sale 与中立 checkout',
              '用 MerchantCheckoutPrepareCurrencyService 处理 DP/普通币种',
              '支付页共用 url-pay-public-shell DP 模式',
              '5 语 + 平台版本 +0.1 + 更新手册'
            ]
          }
        ],
        TH: [
          {
            title: 'เปิด DP สกุลแสดง (HQ)',
            steps: [
              'HQ → ตั้งค่า URL pay: เปิดฟีเจอร์',
              'ตั้ง amountMode ของ PG = DISPLAY หรือ BLIND',
              'ตั้งสกุลแสดง/ชำระจริงและ FX (STANDARD ใช้สกุลตัวแทนอย่างเดียว)',
              'ตรวจ binding URL PG ของร้าน แล้วทดสอบ URL และ API prepare'
            ]
          },
          {
            title: 'เมื่อเพิ่ม PG ใหม่',
            steps: [
              'ลงทะเบียน prepare/sale รวมและเส้นทาง checkout กลาง',
              'ใช้ MerchantCheckoutPrepareCurrencyService สำหรับ DP/ปกติ',
              'หน้าชำระใช้แพทเทิร์น DP ของ url-pay-public-shell',
              '5 ภาษา + เวอร์ชันแพลตฟอร์ม +0.1 + อัปเดตคู่มือ'
            ]
          }
        ]
      }
    },
    {
      version: '3.80',
      kind: 'minor',
      date: '2026-09-02',
      items: {
        KO: [
          '전 PG 공통 DP 강화: 실결제 통화는 본사 settlementCurrency(THB·USD 등). API prepare(ChillPay·JPAY·EP·Eximbay·ILK) 동일 필드(urlPayPricingMode·displayCurrency·settlementCurrencyHint)',
          'EP 승인·initPayment도 설정 실결제 통화 사용. 신규 PG 추가 규칙(pg-display-fx-all-pg)·다국어·자동배포 영구 규칙. 5개국어'
        ],
        EN: [
          'All-PG DP hardened: settlement currency = HQ settlementCurrency (THB/USD/…). API prepare (ChillPay/JPAY/EP/Eximbay/ILK) shares the same fields',
          'EP initPayment uses configured settlement currency. New-PG rule (pg-display-fx-all-pg); permanent i18n+auto-deploy. 5 languages'
        ],
        JP: [
          '全PG共通DP強化: 実決済通貨は本社settlementCurrency(THB・USD等)。API prepare(全PG)で同一フィールド',
          'EP initPaymentも設定実決済通貨。新規PG規則・多言語・自動デプロイ恒久化。5言語'
        ],
        CH: [
          '全 PG DP 强化：实结算货币=总部 settlementCurrency(THB/USD 等)。各 PG API prepare 字段统一',
          'EP initPayment 使用配置实结算货币。新增 PG 规则；多语言+自动部署永久。5 种语言'
        ],
        TH: [
          'เสริม DP ทุก PG: สกุลชำระจริง=settlementCurrency ของ HQ (THB/USD ฯลฯ) prepare API ฟิลด์เดียวกันทุก PG',
          'EP initPayment ใช้สกุลชำระตามตั้งค่า กฏ PG ใหม่ + i18n/auto-deploy ถาวร. 5 ภาษา'
        ]
      }
    },
    {
      version: '3.79',
      kind: 'minor',
      date: '2026-09-02',
      items: {
        KO: [
          '전 PG 공통 DP: API prepare 표시통화(JPY 등) 허용 → 승인 시 라우팅 PG별 실결제(EP는 THB). ElementPay 표시금액 저장',
          '멀티 PG 혼용: UI는 DP 통일, 카드 자동인식 후 청구예상·실결제 분기(일반=표시통화 1:1 / DP=FX). 분할결제 EP·EX·ILK 지원. 5개국어'
        ],
        EN: [
          'All-PG DP: API prepare accepts display currency (e.g. JPY) → settlement by routed PG at sale (EP→THB). ElementPay stores shopper display amount',
          'Multi-PG mix: DP UI unified; after card auto-detect, estimate/settlement split (standard=1:1 display / DP=FX). Split-pay supports EP/EX/ILK. 5 languages'
        ],
        JP: [
          '全PG共通DP: API prepareで表示通貨(JPY等)可→承認時ルーティングPG別実決済(EPはTHB)。ElementPay表示金額保存',
          'マルチPG混在: UIはDP統一、カード自動認識後に請求見積・実決済分岐。分割決済にEP・EX・ILK対応。5言語'
        ],
        CH: [
          '全 PG 统一 DP：API prepare 允许展示币种(JPY 等)→批准时按路由 PG 实结算(EP→THB)。ElementPay 保存展示金额',
          '多 PG 混用：UI 统一 DP，卡自动识别后分支预估/实结算。分期支付支持 EP/EX/ILK。5 种语言'
        ],
        TH: [
          'DP ทุก PG: API prepare รับสกุลแสดง (เช่น JPY) → ชำระจริงตาม PG ที่ route (EP→THB) บันทึกยอดแสดง ElementPay',
          'ผสมหลาย PG: UI เป็น DP หลังรู้แบรนด์การ์ดแยกประมาณการ/ชำระจริง แยกชำระรองรับ EP/EX/ILK. 5 ภาษา'
        ]
      }
    },
    {
      version: '3.78',
      kind: 'minor',
      date: '2026-09-02',
      items: {
        KO: [
          '사용자관리: 비밀번호 초기화 후 배지가 OTP와 같이 회색(미등록)으로 표시 — passwordMustChangeYn 반영. 5개국어'
        ],
        EN: [
          'User management: password reset badge turns grey (unregistered) like OTP — reflects passwordMustChangeYn. 5 languages'
        ],
        JP: [
          'ユーザー管理: パスワード初期化後バッジをOTP同様グレー(未登録)表示 — passwordMustChangeYn反映。5言語'
        ],
        CH: [
          '用户管理：密码重置后徽章与OTP相同显示灰色（未注册）— 反映 passwordMustChangeYn。5种语言'
        ],
        TH: [
          'จัดการผู้ใช้: หลังรีเซ็ตรหัสผ่านแสดงป้ายสีเทา(ยังไม่ลงทะเบียน)เหมือน OTP — สะท้อน passwordMustChangeYn. 5 ภาษา'
        ]
      }
    },
    {
      version: '3.77',
      kind: 'minor',
      date: '2026-09-02',
      items: {
        KO: [
          '도메인구성설정: 본사·총판 「타이틀태그」 추가 — 브라우저 탭 제목(설정 이름과 별도)',
          '가맹점 등록: 영업정보/기타(addrEtc) 신규 저장 누락 수정 — 재조회 시 값 유지. 5개국어'
        ],
        EN: [
          'Domain config: HQ/master-distributor Title tag for browser tab (separate from setting name)',
          'Merchant register: fix sales info/other (addrEtc) not saved on create — persists on reopen. 5 languages'
        ],
        JP: [
          'ドメイン構成: 本社・総販「タイトルタグ」追加 — ブラウザタブ題名（設定名と別）',
          '加盟店登録: 営業情報/その他(addrEtc)新規保存漏れ修正 — 再表示で値維持。5言語'
        ],
        CH: [
          '域名配置：总部/总代新增「标题标签」— 浏览器标签标题（与设置名称分开）',
          '商户注册：修复营业信息/其他(addrEtc)新建未保存 — 再次打开保留。5 语'
        ],
        TH: [
          'โดเมน: เพิ่ม Title tag สำนักงานใหญ่/ตัวแทนหลัก — ชื่อแท็บเบราว์เซอร์ (แยกจากชื่อการตั้งค่า)',
          'ลงทะเบียนร้าน: แก้ไม่บันทึกข้อมูลขาย/อื่น(addrEtc) ตอนสร้าง — เปิดใหม่ยังอยู่ 5 ภาษา'
        ]
      }
    },
    {
      version: '3.76',
      kind: 'minor',
      date: '2026-09-02',
      items: {
        KO: [
          '가맹점 등록 저장 후 수수료관리 자동 이동 시 방금 등록한 업체가 바로 조회·선택되도록 수정(기존 탭 재사용 포함). 5개국어'
        ],
        EN: [
          'After merchant register save, commission management now loads the newly registered merchant immediately (including reused tab). 5 languages'
        ],
        JP: [
          '加盟店登録保存後、手数料管理へ自動遷移時に直前登録加盟店を即時表示・選択（既存タブ再利用含む）。5言語'
        ],
        CH: [
          '商户注册保存后跳转手续费管理时，立即查询并选中刚注册的商户（含已打开标签页）。5 语'
        ],
        TH: [
          'หลังบันทึกลงทะเบียนร้าน หน้าค่าธรรมเนียมโหลดร้านที่เพิ่งลงทะเบียนทันที (รวมแท็บเดิม) 5 ภาษา'
        ]
      }
    },
    {
      version: '3.75',
      kind: 'minor',
      date: '2026-09-01',
      items: {
        KO: [
          '업체등록: 메뉴·빨간 [등록] 재진입 시 직전 입력값이 남는 오류 수정(항상 빈 폼으로 신규 등록). 5개국어'
        ],
        EN: [
          'Company register: clear leftover form data when reopening via menu or red Register (always blank for new). 5 languages'
        ],
        JP: [
          '加盟登録: メニュー・赤の[登録]再入場時に前回入力が残る不具合を修正（常に空フォーム）。5言語'
        ],
        CH: [
          '商户注册：经菜单或红色[注册]再次进入时残留上次输入的问题已修复（始终空白新表单）。5 语'
        ],
        TH: [
          'ลงทะเบียนร้าน: แก้ค่าค้างเมื่อเปิดใหม่จากเมนูหรือปุ่มลงทะเบียนสีแดง (ฟอร์มว่างเสมอ) 5 ภาษา'
        ]
      }
    },
    {
      version: '3.74',
      kind: 'minor',
      date: '2026-09-01',
      items: {
        KO: [
          '업체등록: VARCHAR(20) 초과로 저장 실패하던 오류 수정(은행명·우편번호·국가명·HTML표시명·PG코드 길이). 안내 문구 5개국어'
        ],
        EN: [
          'Merchant register: fix save failure from VARCHAR(20) overflow (bank name, postal code, country, HTML title, PG code). 5-language messages'
        ],
        JP: [
          '加盟登録: VARCHAR(20)超過による保存失敗を修正（銀行名・郵便番号・国名・HTML表示名・PGコード）。案内は5言語'
        ],
        CH: [
          '商户注册：修复 VARCHAR(20) 超长导致保存失败（银行名、邮编、国家、HTML 显示名、PG 代码）。提示 5 语'
        ],
        TH: [
          'ลงทะเบียนร้าน: แก้บันทึกไม่สำเร็จจาก VARCHAR(20) (ธนาคาร รหัสไปรษณีย์ ประเทศ ชื่อ HTML รหัส PG) ข้อความ 5 ภาษา'
        ]
      }
    },
    {
      version: '3.73',
      kind: 'minor',
      date: '2026-08-27',
      items: {
        KO: [
          '거래명세서: 결제대행사(총판·본사)·가맹점 전화는 업체등록 국가번호·전화·이메일을 그대로 표시(은행국가로 +82 덮어쓰기 방지). 5개국어'
        ],
        EN: [
          'Receipt: Payment Provider (distributor/HQ) and Merchant phone use registered dial+number+email as-is (do not override with bank-country +82). 5 languages'
        ],
        JP: [
          '取引明細: 決済代行(総販・本社)・加盟店の電話は登録の国番号・電話・メールをそのまま表示(銀行国で+82上書きしない)。5言語'
        ],
        CH: [
          '交易明细：支付服务商(总代/本社)与商户电话按注册国家号·电话·邮箱原样显示(不以银行国家覆盖为+82)。5 语'
        ],
        TH: [
          'ใบเสร็จ: ผู้ให้บริการชำระเงิน(ตัวแทนหลัก/HQ) และร้านค้า ใช้รหัสประเทศ·โทร·อีเมลตามที่ลงทะเบียน (ไม่ทับเป็น +82 จากประเทศธนาคาร) 5 ภาษา'
        ]
      }
    },
    {
      version: '3.72',
      kind: 'minor',
      date: '2026-08-27',
      items: {
        KO: [
          '업체정보 상호명: 업체 전환 시 이전 총판·본사 값이 남는 오류 수정(업체별 재조회). 5개국어'
        ],
        EN: [
          'Trade name on merchant detail: fix leftover value when switching distributors/HQ (reload per org). 5 languages'
        ],
        JP: [
          '加盟情報の屋号: 総販・本社切替時に前値が残る不具合を修正（組織ごとに再読込）。5言語'
        ],
        CH: [
          '商户信息商号：切换总代/本社时残留旧值的问题已修复（按组织重新加载）。5 语'
        ],
        TH: [
          'ชื่อทางการค้าในรายละเอียดร้าน: แก้ค่าค้างเมื่อสลับตัวแทนหลัก/HQ (โหลดใหม่ตามองค์กร) 5 ภาษา'
        ]
      }
    },
    {
      version: '3.71',
      kind: 'minor',
      date: '2026-08-27',
      items: {
        KO: [
          '업체등록·정보: 본사·총판 상호명(필수, 비밀번호 옆). 거래명세서 「결제대행사」에 총판 상호명(없으면 본사) 표시·(총판) 표기 제거. 5개국어'
        ],
        EN: [
          'Merchant reg: required trade name for HQ/distributor (beside password). Receipt「Payment Provider」shows distributor trade name (else regional HQ); drop「(distributor)」. 5 languages'
        ],
        JP: [
          '加盟登録: 本社・総販に屋号必須(パスワード右)。取引明細「決済代行」は総販屋号(なければ本社)。「(総販)」表記削除。5言語'
        ],
        CH: [
          '商户注册：本社/总代必填商号(密码右侧)。交易明细「支付服务商」显示总代商号(无则本社)；去掉「(总代)」。5 语'
        ],
        TH: [
          'ลงทะเบียนร้าน: ชื่อทางการค้าบังคับสำหรับ HQ/ตัวแทนหลัก (ข้างรหัสผ่าน) ใบเสร็จ「ผู้ให้บริการชำระเงิน」ใช้ชื่อทางการค้าตัวแทนหลัก (ไม่มีก็ HQ) ตัด「(ตัวแทน)」 5 ภาษา'
        ]
      }
    },
    {
      version: '3.70',
      kind: 'minor',
      date: '2026-08-26',
      items: {
        KO: [
          '결제내역 후속조치: 결제대행사명·코드 배지 제거(ICOPAY 중립). 버튼만 표시. 5개국어'
        ],
        EN: [
          'Payment list follow-up: hide payment-processor name/code badge (ICOPAY-neutral). Buttons only. 5 languages'
        ],
        JP: [
          '決済一覧の後続措置: 決済代行名・コードバッジ非表示（ICOPAY中立）。ボタンのみ。5言語'
        ],
        CH: [
          '支付列表后续处理：隐藏支付机构名称/代码徽章（ICOPAY 中立），仅显示按钮。5 语'
        ],
        TH: [
          'รายการชำระ·ดำเนินการต่อ: ซ่อนชื่อ/รหัสผู้ให้บริการ (เป็นกลาง ICOPAY) แสดงเฉพาะปุ่ม 5 ภาษา'
        ]
      }
    },
    {
      version: '3.69',
      kind: 'minor',
      date: '2026-08-26',
      items: {
        KO: [
          '본사정책→노티 센터→미러 재전송: ElementPay 성공 건을 재결제 없이 NOTI /noti/elementpay pay 미러 재송신(본사 전용·강제 재전송). 5개국어'
        ],
        EN: [
          'HQ Notify center → Mirror resend: resend ElementPay paid pay-mirror to NOTI /noti/elementpay without recharging (HQ only, force bypass). 5 languages'
        ],
        JP: [
          '本社政策→ノティセンター→ミラー再送: ElementPay成功件を再決済なしでNOTI /noti/elementpayへpayミラー再送（本社専用・強制再送）。5言語'
        ],
        CH: [
          '总部政策→通知中心→镜像重发：无需重新扣款即可将 ElementPay 成功交易 pay 镜像重发至 NOTI /noti/elementpay（仅总部·强制重发）。5 语'
        ],
        TH: [
          'นโยบาย HQ→ศูนย์แจ้งเตือน→ส่งมิเรอร์ซ้ำ: ส่ง pay มิเรอร์ ElementPay สำเร็จไป NOTI /noti/elementpay โดยไม่ชำระซ้ำ (HQ เท่านั้น·บังคับ). 5 ภาษา'
        ]
      }
    },
    {
      version: '3.68',
      kind: 'minor',
      date: '2026-08-26',
      items: {
        KO: [
          'ElementPay URL결제: NOTI Result→ICOPAY(rsJpay 형태)로만 승인돼도 NOTI /noti/elementpay pay 미러 송신. getStatus·3DS복귀 모두. 5개국어'
        ],
        EN: [
          'ElementPay URL pay: also mirror pay to NOTI /noti/elementpay when approved only via NOTI Result→ICOPAY (rsJpay-shaped). getStatus + 3DS return. 5 languages'
        ],
        JP: [
          'ElementPay URL決済: NOTI Result→ICOPAY(rsJpay形)のみ承認でもNOTI /noti/elementpayへpayミラー。getStatus・3DS復帰両方。5言語'
        ],
        CH: [
          'ElementPay URL：仅经 NOTI Result→ICOPAY(rsJpay 形态)批准时也向 NOTI 镜像 pay。getStatus 与 3DS 回跳。5 语'
        ],
        TH: [
          'ElementPay URL: แม้อนุมัติแค่ผ่าน NOTI Result→ICOPAY (rsJpay) ก็ mirror pay ไป NOTI — getStatus และ 3DS 5 ภาษา'
        ]
      }
    },
    {
      version: '3.67',
      kind: 'minor',
      date: '2026-08-26',
      items: {
        KO: [
          'ElementPay URL결제: getStatus 승인 시 ICOPAY→NOTI(/noti/elementpay) pay 미러·X-Icopay-Comp-Id 응답 — NOTI 로그·가맹/Dealmai 적재. Result URL·5개국어'
        ],
        EN: [
          'ElementPay URL pay: on getStatus approve, ICOPAY mirrors pay to NOTI (/noti/elementpay) and returns X-Icopay-Comp-Id — NOTI logs & merchant/Dealmai. Result URL. 5 languages'
        ],
        JP: [
          'ElementPay URL決済: getStatus承認時ICOPAY→NOTI(/noti/elementpay)へpayミラー・X-Icopay-Comp-Id。NOTIログ・加盟/Dealmai。Result URL。5言語'
        ],
        CH: [
          'ElementPay URL 支付：getStatus 批准后 ICOPAY→NOTI 镜像 pay 并返回 X-Icopay-Comp-Id，写入 NOTI/加盟/Dealmai。Result URL。5 语'
        ],
        TH: [
          'ElementPay URL: เมื่อ getStatus อนุมัติ ICOPAY ส่ง pay ไป NOTI + X-Icopay-Comp-Id — บันทึก NOTI/ร้าน/Dealmai และ Result URL 5 ภาษา'
        ]
      }
    },
    {
      version: '3.66',
      kind: 'minor',
      date: '2026-08-26',
      items: {
        KO: [
          'ElementPay URL결제: 브라우저 복귀를 NOTI Result(/noti/result/elementpay) 경유·승인 후 가맹/Dealmai 통보를 JPAY와 동일 파이프. 웹훅·getStatus 동기 모두. 5개국어'
        ],
        EN: [
          'ElementPay URL pay: browser return via NOTI Result (/noti/result/elementpay); merchant/Dealmai notify on same pipe as JPAY after approve (webhook + getStatus). 5 languages'
        ],
        JP: [
          'ElementPay URL決済: ブラウザ復帰はNOTI Result経由。承認後の加盟/Dealmai通知はJPAYと同じパイプ(Webhook・getStatus)。5言語'
        ],
        CH: [
          'ElementPay URL 支付：浏览器经 NOTI Result 返回；批准后加盟/Dealmai 通知与 JPAY 同管道（Webhook+getStatus）。5 语'
        ],
        TH: [
          'ElementPay URL: เบราว์เซอร์กลับผ่าน NOTI Result; แจ้งร้าน/Dealmai หลังอนุมัติท่อเดียวกับ JPAY (webhook+getStatus) 5 ภาษา'
        ]
      }
    },
    {
      version: '3.65',
      kind: 'minor',
      date: '2026-08-26',
      items: {
        KO: [
          '멀티 PG 후속조치: 결제내역 행마다 실제 결제 대행사 태그·버튼 구성(ChillPay≠JPAY). 시간은 전산 표준시. 안내·5개국어'
        ],
        EN: [
          'Multi-PG follow-up: each pay-list row shows the processing agency tag and that agency’s buttons (ChillPay≠JPAY). Time windows use ledger standard TZ. Tips in 5 languages'
        ],
        JP: [
          'マルチPG後続措置: 決済一覧は行ごとに実決済代行タグ・ボタン(ChillPay≠JPAY)。時間は全算標準時。案内5言語'
        ],
        CH: [
          '多机构后续处理：支付列表每行显示实际机构标签与该机构按钮（ChillPay≠JPAY）。时间用账务标准时区。5 语说明'
        ],
        TH: [
          'หลาย PG: รายการชำระแสดงแท็กผู้ให้บริการจริงและปุ่มของแถวนั้น (ChillPay≠JPAY) เวลาใช้โซนมาตรฐาน 5 ภาษา'
        ]
      }
    },
    {
      version: '3.64',
      kind: 'minor',
      date: '2026-08-26',
      items: {
        KO: [
          '사용불가브랜드와 가맹 멀티 PG 카드브랜드 라우팅 충돌 해소: 본사 차단은 「해당 PG」에만 적용. A에 JCB 사용불가도 B로 제공 중인 JCB는 결제창·라우팅 유지. 5개국어'
        ],
        EN: [
          'No conflict between HQ unsupported brands and merchant multi-PG brand routing: HQ blocks apply only to that PG. JCB blocked on A still works via B. 5 languages'
        ],
        JP: [
          '使用不可ブランドと加盟マルチPGブランド振分の衝突解消。本社遮断はそのPGのみ。AでJCB不可でもB提供のJCBは維持。5言語'
        ],
        CH: [
          '总部不可用品牌与商户多机构品牌路由不再冲突：总部限制只作用于该机构。A 禁用 JCB 时仍可由 B 提供。5 语'
        ],
        TH: [
          'แก้การชนระหว่างแบรนด์ HQ ที่ใช้ไม่ได้กับการแบ่งแบรนด์หลาย PG ของร้าน — บล็อก HQ ใช้กับ PG นั้นเท่านั้น JCB บน A ยังใช้ผ่าน B ได้ 5 ภาษา'
        ]
      }
    },
    {
      version: '3.63',
      kind: 'minor',
      date: '2026-08-26',
      items: {
        KO: [
          '전산설정 「사용불가브랜드 등록」: PG별 VISA·MASTER·JCB·UNION·DINERS·AMX 선택 등록. 본사 결제대행사 전체에서 PG 선택. 결제 시 미지원 브랜드 경고·차단. 5개국어'
        ],
        EN: [
          'Ledger “Unsupported card brands”: per-PG VISA/MASTER/JCB/UNION/DINERS/AMX. PG list from all HQ processors. Warn and block unsupported brands at checkout. 5 languages'
        ],
        JP: [
          '全算設定「使用不可ブランド登録」: PGごとにVISA・MASTER・JCB・UNION・DINERS・AMXを選択。本社の決済代行一覧からPG選択。決済時に未対応ブランドを警告・遮断。5言語'
        ],
        CH: [
          '账务设置「不可用卡品牌登记」：按支付机构选择 VISA/MASTER/JCB/UNION/DINERS/AMX。PG 来自总部全部机构。支付时警告并拦截不支持品牌。5 语'
        ],
        TH: [
          'ตั้งค่าบัญชี 「แบรนด์ใช้ไม่ได้」: เลือก VISA/MASTER/JCB/UNION/DINERS/AMX ต่อ PG จากรายการผู้ให้บริการทั้งหมดที่ HQ แจ้งเตือนและบล็อกแบรนด์ที่ไม่รองรับตอนชำระ 5 ภาษา'
        ]
      }
    },
    {
      version: '3.62',
      kind: 'minor',
      date: '2026-08-26',
      items: {
        KO: [
          'VIEW SETTING 열 이름(가맹점 접근 등)을 화면 언어로 표시. 사용불가카드 등록·수정의 PG는 본사 결제대행사 목록 전체에서 선택. 5개국어'
        ],
        EN: [
          'VIEW SETTING column names (Merchant access, etc.) follow the UI language. Blocked-card register/edit PG lists all HQ payment processors. 5 languages'
        ],
        JP: [
          'VIEW SETTINGの列名（加盟店アクセス等）を画面言語で表示。使用不可カードの登録・修正PGは本社の決済代行一覧すべてから選択。5言語'
        ],
        CH: [
          'VIEW SETTING 列名（商户访问等）随界面语言。不可用卡登记/修改的 PG 可选总部全部支付机构。5 语'
        ],
        TH: [
          'ชื่อคอลัมน์ VIEW SETTING ตามภาษาหน้าจอ (เช่น การเข้าถึงร้าน) PG ของบัตรใช้ไม่ได้เลือกได้จากผู้ให้บริการทั้งหมดที่ HQ 5 ภาษา'
        ]
      }
    },
    {
      version: '3.61',
      kind: 'minor',
      date: '2026-08-26',
      items: {
        KO: [
          '관리자 다국어: 전산동기화 주문별 노티 재반영·이메일무효 제목, 가맹점 접근 그리드(업체코드·사용자ID·등록일시), 수수료 「저장 시 자동 부여」. 영업일·노티 재반영 달력은 OS 한글 연도-월-일 대신 오늘 날짜를 기본 표시. 5개국어'
        ],
        EN: [
          'Admin i18n: ledger replay-notify-by-order and email-void heading, merchant-access grid (company code, user ID, registered at), fee “(assigned on save)”. Business-day and replay date pickers default to today instead of empty OS Korean year/month/day chrome. 5 languages'
        ],
        JP: [
          '管理画面の多言語: 全算同期の注文別ノティ再反映・メール無効見出し、加盟店アクセスの列(店番号・ユーザーID・登録日時)、手数料「保存時に自動付与」。営業日・再反映の日付は空の韓国語年/月/日ではなく当日を初期表示。5言語'
        ],
        CH: [
          '管理端多语言：账务同步按订单重放通知与邮件无效标题、商户访问列（商户代码、用户ID、登记时间）、手续费「保存时自动分配」。营业日与重放日期默认今天，避免空的韩文年/月/日。5 语'
        ],
        TH: [
          'หลายภาษาแอดมิน: เล่นซ้ำแจ้งเตือนตามออเดอร์และหัวข้อ void อีเมล คอลัมน์เข้าถึงร้าน (รหัสร้าน รหัสผู้ใช้ วันที่ลงทะเบียน) ค่าธรรมเนียมกำหนดเมื่อบันทึก ปฏิทินวันทำการ/เล่นซ้ำเริ่มเป็นวันนี้แทนปี/เดือน/วันเกาหลีว่าง 5 ภาษา'
        ]
      }
    },
    {
      version: '3.60',
      kind: 'minor',
      date: '2026-08-26',
      items: {
        KO: [
          '대시보드 규칙 인사이트 문장(최근 7일 리스크 점수·구성·미수금 잔액 등)을 문장 단위로 5개국어 번역. 이어 붙인 한글 문장도 화면 언어로 표시'
        ],
        EN: [
          'Dashboard rule-insight sentences (7-day risk score, breakdown, receivable balance, etc.) translated sentence-by-sentence in 5 languages, including concatenated Korean text'
        ],
        JP: [
          'ダッシュボードの規則インサイト文（直近7日リスク・内訳・未収金残など）を文単位で5言語化。連結された韓国語も画面言語で表示'
        ],
        CH: [
          '仪表盘规则洞察句子（近7日风险分、构成、应收余额等）按句翻译为 5 语；拼接的韩文也按界面语言显示'
        ],
        TH: [
          'แปลประโยคอินไซต์แดชบอร์ด (คะแนนความเสี่ยง 7 วัน รายละเอียด ยอดลูกหนี้ ฯลฯ) เป็น 5 ภาษา แม้ต่อกันเป็นข้อความเกาหลี'
        ]
      }
    },
    {
      version: '3.59',
      kind: 'minor',
      date: '2026-08-26',
      items: {
        KO: [
          '관리자 다국어 보강: 대시보드 미수금 잔액(다통화), 전산동기화 받는사람 이메일, 리스크설정 안내, 엑심베이 신용카드, URL결제 폼 탭제목·CHILLPAY 안내문, 영업일 날짜(연·월·일). 5개국어'
        ],
        EN: [
          'Admin i18n: dashboard receivable (multi-currency), ledger recipient email, HQ risk notice, Eximbay credit card, URL-pay tab title and ChillPay copy, business-day date chrome (year/month/day). 5 languages'
        ],
        JP: [
          '管理画面の多言語補強: ダッシュボード未収金(複数通貨)、全算同期の宛先メール、リスク設定案内、Eximbayクレジットカード、URL決済タブ名・CHILLPAY案内、営業日の年/月/日。5言語'
        ],
        CH: [
          '管理端多语言：仪表盘应收（多币种）、账务同步收件邮箱、风险设置说明、Eximbay 信用卡、URL 支付标签名与 CHILLPAY 文案、营业日年/月/日。5 语'
        ],
        TH: [
          'เสริมหลายภาษาแอดมิน: ลูกหนี้แดชบอร์ด (หลายสกุล) อีเมลผู้รับซิงค์บัญชี ข้อความความเสี่ยง บัตรเครดิต Eximbay ชื่อแท็บ URL และข้อความ CHILLPAY ปี/เดือน/วันของวันทำการ 5 ภาษา'
        ]
      }
    },
    {
      version: '3.58',
      kind: 'minor',
      date: '2026-08-26',
      items: {
        KO: [
          '업체등록 결제대행사는 본사 연동배포에서 사용인 항목만 신규 선택. 이미 묶인 대행사가 미사용이면 선택란 회색·목록 업체코드/아이콘 경고색. Hello VIEW SETTING 「대행」열(기본 비활성). 결제대행사마다 ICOPAY 후속조치 허용을 고르며, 노티 미들웨어(적재)와 전산·단계·가맹 스위치가 모두 맞을 때만 결제내역 버튼이 켜집니다. 5개국어'
        ],
        EN: [
          'Merchant PG picker lists only HQ In-use processors; a bound unused processor stays gray and the merchant code/icon use warning color. Hello VIEW SETTING column 「대행」 is off by default. Per-processor ICOPAY follow-up allows AND notify middleware (ingest) AND ledger/org/merchant switches. 5 languages'
        ],
        JP: [
          '加盟店の決済代行は本社「使用」のみ新規選択。既存が未使用なら灰色・一覧コード/アイコンは警告色。Hello VIEW SETTING「代行」は既定オフ。代行業者別後続許可 AND ノティ取込 AND 全算/段階/加盟。5言語'
        ],
        CH: [
          '商户支付机构仅可选总部「使用」项；已绑定后改为未使用则下拉灰色、列表代码/图标警告色。Hello VIEW SETTING「代行」默认关。按机构后续允许 AND 通知入账 AND 账务/层级/商户。5 语'
        ],
        TH: [
          'เลือกร้านได้เฉพาะผู้ให้บริการที่ HQ ตั้งใช้งาน ของเดิมที่ถูกตั้งไม่ใช้เป็นสีเทา รหัสร้าน/ไอคอนเป็นสีเตือน คอลัมน์ Hello 「대행」 ปิดเป็นค่าเริ่ม อนุญาตติดตามต่อผู้ให้บริการ AND โหลด NOTI AND สวิตช์ระบบ/ระดับ/ร้าน 5 ภาษา'
        ]
      }
    },
    {
      version: '3.57',
      kind: 'minor',
      date: '2026-08-26',
      items: {
        KO: [
          '전산설정·조직 단계별 후속조치: 수동무효·수동환불을 무효처리·환불처리와 분리해 각각 사용/미사용 설정. 가맹점 등록에도 동일 항목 추가. 표시명 통일(무효처리·환불처리·수동무효·수동환불·강제환불·당일환불). 5개국어'
        ],
        EN: [
          'Ledger & per-org pay-follow: manual void/refund toggles independent from void/refund processing; merchant registration updated. Unified labels (void processing, refund processing, manual void/refund, force refund, same-day refund). 5 languages'
        ],
        JP: [
          '全算・組織段階別後続措置: 手動無効・手動返金を無効処理・返金処理から分離し個別ON/OFF。加盟店登録も同項目。表示名統一。5言語'
        ],
        CH: [
          '账务与组织层级后续措施：手动作废/手动退款与作废/退款处理独立开关；商户注册同步。名称统一。5 语'
        ],
        TH: [
          'ตั้งค่าระบบ/ตามระดับองค์กร: โมฆะ/คืนเงินด้วยมือแยกจากโมฆะ/คืนเงิน ลงทะเบียนร้านค้าอัปเดต ชื่อรวมศูนย์ 5 ภาษา'
        ]
      }
    },
    {
      version: '3.56',
      kind: 'minor',
      date: '2026-08-26',
      items: {
        KO: [
          '결제내역: URL 환불이 결제망 가용잔액 부족(409)으로 거절되면 원인 안내가 나갑니다. 당일환불은 ICOPAY 버튼 허용이며, 환불은 캐비닛 가용잔액(홀드 해제)이 있어야 됩니다. JPAY 연동 파라미터 변경 없음. 5개국어'
        ],
        EN: [
          'Pay list: URL refunds refused for insufficient available funds (409) now show a clear reason. Same-day refund only unlocks the ICOPAY button; the network still needs cabinet available funds after hold release. JPAY parameters unchanged. 5 languages'
        ],
        JP: [
          '決済一覧: URL返金が利用可能残高不足(409)で拒否されたとき原因案内を表示。当日返金はICOPAYボタン許可のみ。決済網はキャビネット残高（ホールド解除後）が必要。JPAY連携パラメータ変更なし。5言語'
        ],
        CH: [
          '支付明细：URL 退款因可用余额不足(409)被拒时显示原因。当日退款仅开放 ICOPAY 按钮；网络仍需柜面可用余额（解除冻结后）。JPAY 参数未改。5 语'
        ],
        TH: [
          'รายการชำระ: คืนเงิน URL ที่ถูกปฏิเสธเพราะยอดใช้ได้ไม่พอ (409) แสดงเหตุผล คืนวันเดียวกันปลดปุ่ม ICOPAY เท่านั้น เครือข่ายยังต้องมียอดใช้ได้ในตู้หลังปลดโฮลด์ พารามิเตอร์ JPAY ไม่เปลี่ยน 5 ภาษา'
        ]
      }
    },
    {
      version: '3.55',
      kind: 'minor',
      date: '2026-08-26',
      items: {
        KO: [
          '결제내역: 이메일무효는 ChillPay만 표시·실행됩니다. URL·JPAY 건에서는 숨깁니다. JPAY 연동 파라미터 변경 없음. 5개국어'
        ],
        EN: [
          'Pay list: email void is shown and executed for ChillPay only. Hidden on URL and JPAY rows. JPAY parameters unchanged. 5 languages'
        ],
        JP: [
          '決済一覧: メール無効はChillPayのみ表示・実行。URL・JPAY行では非表示。JPAY連携パラメータ変更なし。5言語'
        ],
        CH: [
          '支付明细：邮件作废仅对 ChillPay 显示并执行。URL、JPAY 行隐藏。JPAY 参数未改。5 语'
        ],
        TH: [
          'รายการชำระ: โมฆะอีเมลแสดงและทำงานเฉพาะ ChillPay ซ่อนที่แถว URL และ JPAY พารามิเตอร์ JPAY ไม่เปลี่ยน 5 ภาษา'
        ]
      }
    },
    {
      version: '3.54',
      kind: 'minor',
      date: '2026-08-25',
      items: {
        KO: [
          'URL 결제: 승인·환불·무효 시 구매자 이메일로 거래명세서가 발송됩니다. 결제창 언어(5개국어)로 본문이 나갑니다. JPAY 연동 파라미터 변경 없음.'
        ],
        EN: [
          'URL checkout: the buyer receives a transaction receipt email on approval, refund, and void. Body follows checkout language (5 locales). JPAY parameters unchanged.'
        ],
        JP: [
          'URL決済: 承認・返金・無効時に購入者メールへ取引明細を送信。決済画面言語（5言語）。JPAY連携パラメータ変更なし。'
        ],
        CH: [
          'URL 支付：批准、退款、作废时向买家邮箱发送交易明细。正文随结账语言（5 语）。JPAY 参数未改。'
        ],
        TH: [
          'ชำระ URL: ส่งใบเสร็จไปอีเมลผู้ซื้อเมื่ออนุมัติ คืนเงิน และโมฆะ ตามภาษาหน้าชำระ (5 ภาษา) พารามิเตอร์ JPAY ไม่เปลี่ยน'
        ]
      }
    },
    {
      version: '3.53',
      kind: 'minor',
      date: '2026-08-25',
      items: {
        KO: [
          '결제내역: URL 결제는 본사 전산설정의 당일환불을 켜고 단계별 허용을 주면 승인 당일에도 환불처리가 됩니다. 익일 환불과 별도. JPAY 연동 파라미터 변경 없음. 5개국어'
        ],
        EN: [
          'Pay list: URL payments can use same-day refund when HQ ledger same-day refund is on and the org-level cap allows it. Separate from next-day refund. JPAY parameters unchanged. 5 languages'
        ],
        JP: [
          '決済一覧: URL決済は本社全算の当日返金をオンにし段階別許可があれば承認当日も返金処理。翌日返金とは別。JPAY連携パラメータ変更なし。5言語'
        ],
        CH: [
          '支付明细：URL 支付在总部账务开启当日退款且层级允许时，批准当日也可退款处理。与次日退款分开。JPAY 参数未改。5 语'
        ],
        TH: [
          'รายการชำระ: ชำระ URL คืนเงินวันเดียวกันได้เมื่อสำนักงานใหญ่เปิดและอนุญาตตามระดับ แยกจากคืนวันถัดไป พารามิเตอร์ JPAY ไม่เปลี่ยน 5 ภาษา'
        ]
      }
    },
    {
      version: '3.52',
      kind: 'minor',
      date: '2026-08-25',
      items: {
        KO: [
          '결제내역: URL 결제 건도 자동환불·강제환불을 결제망 API로 요청하고, 캐비닛에서 처리한 환불은 노티로 반영됩니다. 자동무효는 해당 없음. JPAY 연동 파라미터 변경 없음. 5개국어'
        ],
        EN: [
          'Pay list: URL payments can request auto/force refund via the processor API; cabinet refunds apply via notify. Auto-void does not apply. JPAY parameters unchanged. 5 languages'
        ],
        JP: [
          '決済一覧: URL決済も自動・強制返金を決済網APIで依頼し、キャビネット処理は通知で反映。自動無効は対象外。JPAY連携パラメータ変更なし。5言語'
        ],
        CH: [
          '支付明细：URL 支付可通过通道 API 申请自动/强制退款；后台退款经通知回写。不适用自动作废。JPAY 参数未改。5 语'
        ],
        TH: [
          'รายการชำระ: ชำระ URL ขอคืนเงินอัตโนมัติ/บังคับผ่าน API ช่องทางได้ การคืนที่ตู้ถูกแจ้งเตือนกลับ ไม่มีโมฆะอัตโนมัติ พารามิเตอร์ JPAY ไม่เปลี่ยน 5 ภาษา'
        ]
      }
    },
    {
      version: '3.51',
      kind: 'minor',
      date: '2026-08-25',
      items: {
        KO: [
          'URL 결제: 결제내역에 고객명·마스킹 카드번호·위치·단말기가 JPAY와 같이 표시됩니다. JPAY 연동 파라미터 변경 없음. 5개국어'
        ],
        EN: [
          'URL checkout: pay list now shows payer name, masked card, location, and device like JPAY. JPAY parameters unchanged. 5 languages'
        ],
        JP: [
          'URL決済: 決済一覧に顧客名・マスクカード番号・位置・端末がJPAYと同様に表示。JPAY連携パラメータ変更なし。5言語'
        ],
        CH: [
          'URL 支付：支付明细现与 JPAY 一样显示付款人姓名、掩码卡号、位置和终端。JPAY 参数未改。5 语'
        ],
        TH: [
          'ชำระ URL: รายการชำระแสดงชื่อผู้จ่าย เลขบัตรปิดบัง ตำแหน่ง และอุปกรณ์เหมือน JPAY พารามิเตอร์ JPAY ไม่เปลี่ยน 5 ภาษา'
        ]
      }
    },
    {
      version: '3.50',
      kind: 'minor',
      date: '2026-08-25',
      items: {
        KO: [
          'URL 결제: 라이브 카드 초기화는 결제망에 실제로 열린 카드 수단을 사용합니다. 화면 필수는 JPAY와 동일. JPAY 연동 파라미터 변경 없음. 5개국어'
        ],
        EN: [
          'URL checkout: live card init uses the card method actually enabled on the processor. On-screen required still match JPAY. JPAY parameters unchanged. 5 languages'
        ],
        JP: [
          'URL決済: ライブのカード初期化は決済網で実際に開いているカード手段を使用。画面必須はJPAYと同じ。JPAY連携パラメータ変更なし。5言語'
        ],
        CH: [
          'URL 支付：线上卡初始化使用通道上实际开通的卡方式。页面必填仍与 JPAY 相同。JPAY 参数未改。5 语'
        ],
        TH: [
          'ชำระ URL: init บัตรไลฟ์ใช้วิธีบัตรที่เปิดจริงที่ช่องทาง หน้าจอจำเป็นเหมือน JPAY พารามิเตอร์ JPAY ไม่เปลี่ยน 5 ภาษา'
        ]
      }
    },
    {
      version: '3.49',
      kind: 'minor',
      date: '2026-08-25',
      items: {
        KO: [
          'URL 결제: 카드 초기화 서명 오류를 고쳤습니다. 화면 필수는 JPAY와 동일. JPAY 연동 파라미터 변경 없음. 5개국어'
        ],
        EN: [
          'URL checkout: fixed card-init signature errors. On-screen required still match JPAY. JPAY parameters unchanged. 5 languages'
        ],
        JP: [
          'URL決済: カード初期化の署名エラーを修正。画面必須はJPAYと同じ。JPAY連携パラメータ変更なし。5言語'
        ],
        CH: [
          'URL 支付：修复卡初始化签名错误。页面必填仍与 JPAY 相同。JPAY 参数未改。5 语'
        ],
        TH: [
          'ชำระ URL: แก้ข้อผิดพลาดลายเซ็นตอน init บัตร หน้าจอจำเป็นเหมือน JPAY พารามิเตอร์ JPAY ไม่เปลี่ยน 5 ภาษา'
        ]
      }
    },
    {
      version: '3.48',
      kind: 'minor',
      date: '2026-08-25',
      items: {
        KO: [
          '관리자: 로그인 후 메뉴·화면 이동이 되지 않던 오류를 수정했습니다. 5개국어'
        ],
        EN: [
          'Admin: fixed a fault that blocked moving to other pages after login. 5 languages'
        ],
        JP: [
          '管理画面: ログイン後に他画面へ移れなかった不具合を修正。5言語'
        ],
        CH: [
          '管理端：修复登录后无法进入其他页面的问题。5 语'
        ],
        TH: [
          'ผู้ดูแล: แก้ปัญหาเข้าหน้าอื่นไม่ได้หลังล็อกอิน 5 ภาษา'
        ]
      }
    },
    {
      version: '3.47',
      kind: 'minor',
      date: '2026-08-25',
      items: {
        KO: [
          'URL 결제: 라이브 카드 초기화가 결제망에 건을 만들지 못하던 오류를 수정(속성 별칭·Light/구버전 파라미터). 화면 필수는 JPAY와 동일. JPAY 연동 파라미터 변경 없음. 5개국어'
        ],
        EN: [
          'URL checkout: live card init now reaches the processor (attribute aliases and Light/classic parameter shapes). On-screen required still match JPAY. JPAY parameters unchanged. 5 languages'
        ],
        JP: [
          'URL決済: ライブのカード初期化が決済網に届かない不具合を修正。画面必須はJPAYと同じ。JPAY連携パラメータ変更なし。5言語'
        ],
        CH: [
          'URL 支付：修复线上卡初始化无法在通道建单的问题。页面必填仍与 JPAY 相同。JPAY 参数未改。5 语'
        ],
        TH: [
          'ชำระ URL: แก้ init บัตรไลฟ์ที่ไม่สร้างรายการที่ช่องทาง หน้าจอจำเป็นเหมือน JPAY พารามิเตอร์ JPAY ไม่เปลี่ยน 5 ภาษา'
        ]
      }
    },
    {
      version: '3.46',
      kind: 'minor',
      date: '2026-08-25',
      items: {
        KO: [
          'URL 결제: 라이브 카드 초기화는 결제망 필수 속성을 JSON과 함께 보내고, 결제 진행 URL은 초기화 응답의 이동 주소를 사용. 화면 필수는 JPAY와 동일(이메일·전화·국가). JPAY 연동 파라미터 변경 없음. 5개국어'
        ],
        EN: [
          'URL checkout: live card init sends payer attributes (JSON + fields) and continues with the init redirect URL. On-screen required still match JPAY (email, phone, country). JPAY parameters unchanged. 5 languages'
        ],
        JP: [
          'URL決済: ライブのカード初期化は属性をJSONと一緒に送り、初期化応答の遷移URLで続行。画面必須はJPAYと同じ（メール・電話・国）。JPAY連携パラメータ変更なし。5言語'
        ],
        CH: [
          'URL 支付：线上卡初始化同时发送付款人属性（JSON+字段），并用初始化返回的跳转地址继续。页面必填仍与 JPAY 相同（邮箱、电话、国家）。JPAY 参数未改。5 语'
        ],
        TH: [
          'ชำระ URL: โหมดไลฟ์ส่งคุณสมบัติผู้จ่าย (JSON+ฟิลด์) แล้วไปต่อด้วย URL จาก init หน้าจอจำเป็นเหมือน JPAY (อีเมล โทร ประเทศ) พารามิเตอร์ JPAY ไม่เปลี่ยน 5 ภาษา'
        ]
      }
    },
    {
      version: '3.45',
      kind: 'minor',
      date: '2026-08-25',
      items: {
        KO: [
          'URL 결제: 카드 초기화는 필수 속성이 없으면 추가 필드 없이 진행(JPAY와 동일하게 화면 필수는 이메일·전화·국가). 잘못된 오류 문구 제거. JPAY 연동 파라미터 변경 없음. 5개국어'
        ],
        EN: [
          'URL checkout: card init sends extra fields only when the method requires them (on-screen required still email, phone, country like JPAY). Misleading errors removed. JPAY parameters unchanged. 5 languages'
        ],
        JP: [
          'URL決済: カード初期化は必須属性があるときだけ追加送信。画面必須はJPAYと同じメール・電話・国。誤ったエラー文言を削除。JPAY連携パラメータ変更なし。5言語'
        ],
        CH: [
          'URL 支付：仅在方式要求时才发送额外字段。页面必填仍与 JPAY 相同（邮箱、电话、国家）。去掉误导错误文案。JPAY 参数未改。5 语'
        ],
        TH: [
          'ชำระ URL: ส่งฟิลด์เพิ่มเมื่อวิธีบังคับเท่านั้น ค่าจำเป็นบนจอเหมือน JPAY (อีเมล โทร ประเทศ) ตัดข้อความผิด  พารามิเตอร์ JPAY ไม่เปลี่ยน 5 ภาษา'
        ]
      }
    },
    {
      version: '3.44',
      kind: 'minor',
      date: '2026-08-25',
      items: {
        KO: [
          'URL 결제: 필수값은 JPAY와 동일(이메일·전화·국가). 주소는 화면에 없으면 서버만 보완. 카드 진행 실패 문구는 ICOPAY 5개국어. JPAY 연동 파라미터는 변경 없음'
        ],
        EN: [
          'URL checkout: required fields match JPAY (email, phone, country). Hidden address is filled server-side only. Card-path errors are ICOPAY copy in 5 languages. JPAY integration parameters unchanged'
        ],
        JP: [
          'URL決済: 必須はJPAYと同じ（メール・電話・国）。非表示住所はサーバー補完のみ。カード進行エラーはICOPAY 5言語。JPAY連携パラメータは変更なし'
        ],
        CH: [
          'URL 支付：必填与 JPAY 相同（邮箱、电话、国家）。隐藏地址仅由服务器补全。无法继续支付的文案为 ICOPAY 5 语。JPAY 对接参数未改'
        ],
        TH: [
          'ชำระ URL: ค่าจำเป็นเหมือน JPAY (อีเมล โทร ประเทศ) ที่อยู่ที่ซ่อนเซิร์ฟเวอร์เติมเท่านั้น ข้อผิดพลาดเดินหน้าบัตรเป็น ICOPAY 5 ภาษา พารามิเตอร์เชื่อม JPAY ไม่เปลี่ยน'
        ]
      }
    },
    {
      version: '3.43',
      kind: 'minor',
      date: '2026-08-25',
      items: {
        KO: [
          'URL 결제: 도시·우편번호는 필수가 아님. 숨긴 주소는 서버가 채워 보내고, 오류 문구에서 주소 입력을 요구하지 않음(5개국어)'
        ],
        EN: [
          'URL checkout: city and postal code are not required. Hidden address is filled server-side; error copy no longer asks for address (5 languages)'
        ],
        JP: [
          'URL決済: 市区・郵便番号は必須ではない。非表示の住所はサーバーが補完し、エラーで住所入力を求めない（5言語）'
        ],
        CH: [
          'URL 支付：城市、邮编非必填。隐藏地址由服务器补全，错误文案不再要求填写地址（5 语）'
        ],
        TH: [
          'ชำระ URL: เมืองและรหัสไปรษณีย์ไม่บังคับ ที่อยู่ที่ซ่อนเซิร์ฟเวอร์เติมให้ และข้อความผิดพลาดไม่ให้กรอกที่อยู่ (5 ภาษา)'
        ]
      }
    },
    {
      version: '3.42',
      kind: 'minor',
      date: '2026-08-25',
      items: {
        KO: [
          'URL 결제: 화면에 이메일·전화·국가를 넣어도 실패하던 오류를 수정. 숨긴 주소 항목은 서버가 채워 전송. 오류 문구는 결제창 기준 5개국어(prepare 안내와 구분)'
        ],
        EN: [
          'URL checkout: fixed failure even when email, phone, and country were filled. Hidden address fields are filled server-side. Error copy is checkout-page wording in 5 languages (separate from prepare)'
        ],
        JP: [
          'URL決済: 画面にメール・電話・国を入れても失敗していた不具合を修正。非表示の住所はサーバーが補完。エラー文言は決済画面向け5言語（prepare 案内と分離）'
        ],
        CH: [
          'URL 支付：修正已填写邮箱、电话、国家仍失败的问题。隐藏地址由服务器补全。错误文案按支付页 5 语（与 prepare 说明分开）'
        ],
        TH: [
          'ชำระ URL: แก้กรณีกรอกอีเมล โทร ประเทศแล้วยังล้มเหลว ที่อยู่ที่ซ่อนเซิร์ฟเวอร์เติมให้ ข้อความผิดพลาดเป็นหน้าชำระ 5 ภาษา (แยกจาก prepare)'
        ]
      }
    },
    {
      version: '3.41',
      kind: 'minor',
      date: '2026-08-25',
      items: {
        KO: [
          '가맹 ICOPAY 연동 문서(규격 1.2)·키트: prepare 필수값(buyer.email·phone·countryIso2)을 강조. 누락 시 BUYER_* 오류와 5개국어 messages. 빈 문자열도 누락으로 처리'
        ],
        EN: [
          'ICOPAY merchant integration spec 1.2 and kit: required prepare fields (buyer.email, phone, countryIso2) highlighted. Missing values return BUYER_* with 5-language messages. Empty strings count as missing'
        ],
        JP: [
          '加盟店 ICOPAY 連携文書(規格1.2)・キット: prepare 必須(buyer.email・phone・countryIso2)を明示。欠落時は BUYER_* と5言語 messages。空文字も欠落'
        ],
        CH: [
          'ICOPAY 商户对接文档（规格 1.2）与套件：强调 prepare 必填（buyer.email、phone、countryIso2）。缺省返回 BUYER_* 及 5 语 messages。空字符串视为缺失'
        ],
        TH: [
          'เอกสารเชื่อม ICOPAY ของร้าน (สเปก 1.2) และชุด: เน้นค่าจำเป็นใน prepare (buyer.email phone countryIso2) หากขาดได้ BUYER_* พร้อม messages 5 ภาษา ค่าว่างถือว่าขาด'
        ]
      }
    },
    {
      version: '3.40',
      kind: 'minor',
      date: '2026-08-19',
      items: {
        KO: [
          '업체등록 기본정보 주소: 국가가 일본일 때도 우편번호 검색으로 주소를 채울 수 있음(7자리 입력 후 검색, 5개국어)'
        ],
        EN: [
          'Company registration address: Japan postal-code search fills the address (7 digits then Search, 5 languages)'
        ],
        JP: [
          '業者登録の住所: 国が日本のときも郵便番号検索で住所を入力(7桁入力後に検索、5言語)'
        ],
        CH: [
          '商户登记地址：国家为日本时也可按邮编搜索填写地址（输入7位后搜索，5语）'
        ],
        TH: [
          'ที่อยู่ลงทะเบียนร้าน: ประเทศญี่ปุ่นค้นหารหัสไปรษณีย์แล้วกรอกที่อยู่ได้ (7 หลักแล้วค้นหา, 5 ภาษา)'
        ]
      }
    },
    {
      version: '3.39',
      kind: 'minor',
      date: '2026-08-19',
      items: {
        KO: [
          '관리자 표시명: PG사·PG명을 결제대행, PG코드를 결제코드로 통일. 연동·배포 「PG사 연동」을 「결제대행사 설정」으로 변경(5개국어·매뉴얼)'
        ],
        EN: [
          'Admin labels: PG company/name → Payment agency, PG code → Payment code. Integration menu “PG linkage” renamed to Payment agency settings (5 languages, manuals)'
        ],
        JP: [
          '管理画面表示: PG社・PG名を決済代行、PGコードを決済コードに統一。連携「PG連携」を「決済代行業者設定」に変更（5言語・マニュアル）'
        ],
        CH: [
          '管理端名称：PG公司/名称改为支付代理，PG代码改为支付代码。对接菜单「PG 联动」改为「支付服务机构设置」（5语、手册）'
        ],
        TH: [
          'ป้ายผู้ดูแล: PG/ชื่อ PG เป็นตัวแทนรับชำระ รหัส PG เป็นรหัสชำระ เมนูเชื่อม PG เป็นตั้งค่าผู้ให้บริการชำระเงิน (5 ภาษา คู่มือ)'
        ]
      }
    },
    {
      version: '3.38',
      kind: 'minor',
      date: '2026-08-18',
      items: {
        KO: [
          'ElementPay URL결제: 은행 거절(204)을 바로 실패로 확정하지 않고 pay 웹훅·승인 상태를 확인한 뒤 결과를 표시. 결제창 대기 문구 5개국어'
        ],
        EN: [
          'ElementPay URL checkout: bank decline (204) is not finalized until pay webhook/approval is confirmed. Waiting copy in 5 languages'
        ],
        JP: [
          'ElementPay URL決済: 銀行拒否(204)を即失敗確定せず、pay Webhook・承認を確認してから結果表示。待機文言5言語'
        ],
        CH: [
          'ElementPay URL 结账：银行拒绝(204)不立即定为失败，确认 pay Webhook/核准后再显示结果。等待文案 5 语'
        ],
        TH: [
          'ElementPay URL ชำระ: ไม่ปิดสถานะล้มเหลวทันทีเมื่อธนาคารปฏิเสธ (204) รอยืนยัน webhook pay/อนุมัติก่อน ข้อความรอ 5 ภาษา'
        ]
      }
    },
    {
      version: '3.37',
      kind: 'minor',
      date: '2026-08-18',
      items: {
        KO: [
          'ElementPay 라이브: 거절·환불·차지백·환불요청 웹훅을 결제내역 상태에 반영. Merchant API 응답 서명 확인. 결제창 결과 메시지 5개국어'
        ],
        EN: [
          'ElementPay go-live: reject/refund/chargeback/refund-request webhooks update payment history. Merchant API response signature check. Checkout result messages in 5 languages'
        ],
        JP: [
          'ElementPay本番: 拒否・返金・チャージバック・返金依頼Webhookを取引状態へ反映。Merchant API応答署名確認。決済画面結果を5言語'
        ],
        CH: [
          'ElementPay 上线：拒绝/退款/拒付/退款申请 Webhook 写入交易状态。校验 Merchant API 响应签名。结账结果支持 5 语'
        ],
        TH: [
          'ElementPay ไลฟ์: webhook ปฏิเสธ/คืนเงิน/ชาร์จแบ็ก/คำขอคืน อัปเดตประวัติชำระ ตรวจลายเซ็นคำตอบ Merchant API ข้อความผลลัพธ์ 5 ภาษา'
        ]
      }
    },
    {
      version: '3.36',
      kind: 'minor',
      date: '2026-08-18',
      items: {
        KO: [
          '업체관리: 채널과 정산주기 사이에 카드 열 추가. 가맹 결제대행사 카드브랜드를 괄호 설명 없이 표시(예: VM)'
        ],
        EN: [
          'Company management: Card column between Channel and settlement cycle. Shows merchant processor card-brand codes without parenthetical notes (e.g. VM)'
        ],
        JP: [
          '加盟店管理: チャネルと精算周期の間にカード列。決済代行のカードブランドを括弧説明なしで表示(例: VM)'
        ],
        CH: [
          '商户管理：在渠道与结算周期之间增加卡列。显示支付服务机构卡品牌代码、不含括号说明（如 VM）'
        ],
        TH: [
          'จัดการร้าน: คอลัมน์บัตรระหว่างช่องทางกับรอบชำระ แสดงรหัสแบรนด์บัตรโดยไม่มีข้อความในวงเล็บ (เช่น VM)'
        ]
      }
    },
    {
      version: '3.35',
      kind: 'minor',
      date: '2026-08-18',
      items: {
        KO: [
          '가맹 결제대행사 카드브랜드(예: V+M)만 결제창 자동인식에 표시. 그 외 카드 입력 시 사용 가능 브랜드 안내 후 결제 차단'
        ],
        EN: [
          'Checkout auto-detect lists only merchant-allowed card brands (e.g. V+M). Other cards show an allowed-brand notice and payment is blocked'
        ],
        JP: [
          '加盟店決済代行のカードブランド(例: V+M)のみ自動認識に表示。それ以外は利用可能ブランドを案内して決済を遮断'
        ],
        CH: [
          '结账自动识别仅显示商户允许的卡品牌（如 V+M）。其他卡会提示可用品牌并阻止支付'
        ],
        TH: [
          'ตรวจจับบัตรอัตโนมัติแสดงเฉพาะแบรนด์ที่ร้านอนุญาต (เช่น V+M) บัตรอื่นแจ้งแบรนด์ที่ใช้ได้และบล็อกการชำระ'
        ]
      }
    },
    {
      version: '3.34',
      kind: 'minor',
      date: '2026-08-14',
      items: {
        KO: [
          'ElementPay: 별도 인증 팝업을 없애고 같은 탭에서만 처리(대기 창이 두 개 열리던 문제). 샌드박스는 3DS 창이 필수가 아님'
        ],
        EN: [
          'ElementPay: no extra auth popup — same tab only (fixes two waiting windows). Sandbox does not always need a 3DS screen'
        ],
        JP: [
          'ElementPay: 別ウィンドウ認証をやめ同一タブのみ（待機画面が二重になる問題）。サンドボックスでは3DS画面は必須ではない'
        ],
        CH: [
          'ElementPay：取消单独认证弹窗，仅同标签处理（避免两个等待窗）。沙箱不一定需要 3DS 画面'
        ],
        TH: [
          'ElementPay: ไม่เปิดป๊อปอัปยืนยัน ใช้แท็บเดียว (แก้หน้าต่างรอสองอัน) แซนด์บ็อกซ์ไม่จำเป็นต้องมีหน้า 3DS เสมอ'
        ]
      }
    },
    {
      version: '3.33',
      kind: 'minor',
      date: '2026-08-14',
      items: {
        KO: [
          'ElementPay 3DS: 결제 클릭 즉시 인증 창을 열고 은행 승인 폼을 넣음(비동기 후 창이 안 뜨던 문제)'
        ],
        EN: [
          'ElementPay 3DS: open the auth window on Pay click, then post the bank form (fixes blank wait after async)'
        ],
        JP: [
          'ElementPay 3DS: 支払いクリック直後に認証窓を開き銀行フォームを送信（非同期後に画面が出ない問題）'
        ],
        CH: [
          'ElementPay 3DS：点击支付即打开认证窗再提交银行表单（修复异步后不弹出）'
        ],
        TH: [
          'ElementPay 3DS: เปิดหน้าต่างยืนยันทันทีที่กด Pay แล้วส่งฟอร์มธนาคาร (แก้รอแล้วไม่ขึ้นหน้าต่าง)'
        ]
      }
    },
    {
      version: '3.32',
      kind: 'minor',
      date: '2026-08-14',
      items: {
        KO: [
          'ElementPay 샌드박스: 운영 API URL이 있어도 api-sbox 고정, 가이드 테스트카드 안내(REJECT BY BANK 방지)'
        ],
        EN: [
          'ElementPay sandbox: keep api-sbox even if live endpoint is stored; show guide test-card hint (avoid REJECT BY BANK)'
        ],
        JP: [
          'ElementPayサンドボックス: 本番API URLがあってもapi-sbox固定。ガイドのテストカード案内'
        ],
        CH: [
          'ElementPay 沙箱：即使登记了生产 API 也固定 api-sbox，并提示指南测试卡'
        ],
        TH: [
          'ElementPay sandbox: บังคับ api-sbox แม้มี URL จริง และแสดงบัตรทดสอบตามคู่มือ'
        ]
      }
    },
    {
      version: '3.31',
      kind: 'minor',
      date: '2026-08-14',
      items: {
        KO: [
          '신용카드·PayPay·UnionPay·은행페이 공통: 결제 클릭 즉시 보안창을 열고 결제 주소를 넣음(로그인 화면 방지)'
        ],
        EN: [
          'Card, PayPay, UnionPay, bank pay: open the secure window on click, then load the payment URL (avoids login page)'
        ],
        JP: [
          'カード・PayPay・UnionPay・銀行払い: クリック直後に安全画面を開き決済URLを載せる（ログイン画面防止）'
        ],
        CH: [
          '信用卡、PayPay、银联、银行支付：点击即开安全窗再载入支付地址（避免登录页）'
        ],
        TH: [
          'บัตร, PayPay, UnionPay, ธนาคาร: เปิดหน้าต่างปลอดภัยทันทีที่กด แล้วใส่ URL ชำระ (กันหน้าล็อกอิน)'
        ]
      }
    },
    {
      version: '3.30',
      kind: 'minor',
      date: '2026-08-14',
      items: {
        KO: [
          'PayPay 등 호스티드 결제창이 로그인 화면으로 열리던 문제 수정 — 결제 URL을 서버에서 받아 보안창으로 연다'
        ],
        EN: [
          'Fix hosted checkout opening the login page; payment URL is resolved on the server and opened in a secure window'
        ],
        JP: [
          'ホスト決済画面がログインになる不具合を修正。決済URLをサーバーで取得して開く'
        ],
        CH: [
          '修复托管支付窗打开登录页的问题：由服务器取得支付地址后再打开'
        ],
        TH: [
          'แก้หน้าต่างชำระเงินเปิดเป็นหน้าเข้าสู่ระบบ — รับ URL จากเซิร์ฟเวอร์แล้วเปิดหน้าต่างปลอดภัย'
        ]
      }
    },
    {
      version: '3.29',
      kind: 'minor',
      date: '2026-08-14',
      items: {
        KO: [
          '샌드박스 신용카드·PayPay·UnionPay·편의점/은행페이 호스티드 연동, 수단별 다국어(5개) 안내, PayPay·은행은 샌드박스에서 JPY 전송'
        ],
        EN: [
          'Sandbox hosted checkout for card, PayPay, UnionPay, convenience store/bank pay; 5-locale hints; PayPay/bank sent as JPY in sandbox'
        ],
        JP: [
          'サンドボックスでカード・PayPay・UnionPay・コンビニ/銀行払いのホスト決済。5言語案内。PayPay/銀行はJPY送信'
        ],
        CH: [
          '沙箱托管支付：信用卡、PayPay、银联、便利店/银行；五语提示；PayPay/银行按日元发送'
        ],
        TH: [
          'sandbox โฮสต์: บัตร, PayPay, UnionPay, ร้านสะดวกซื้อ/ธนาคาร — คำใบ้ 5 ภาษา, PayPay/ธนาคารส่งเป็น JPY'
        ]
      }
    },
    {
      version: '3.28',
      kind: 'minor',
      date: '2026-08-14',
      items: {
        KO: [
          '샌드박스 신용카드 결제: 호스티드 카드창·테스트 카드 안내, 샌드박스 API(api-test) 고정, 사전 리스크 필터 생략'
        ],
        EN: [
          'Sandbox card checkout: hosted card window, test-card hint, api-test endpoint, skip presale risk filter'
        ],
        JP: [
          'サンドボックスカード決済: ホスト型カード画面、テストカード案内、api-test固定、事前リスク省略'
        ],
        CH: [
          '沙箱信用卡：托管填卡窗口、测试卡提示、固定 api-test、跳过预售风控'
        ],
        TH: [
          'บัตรบน sandbox: หน้าต่างกรอกบัตรของโฮสต์, คำใบ้บัตรทดสอบ, api-test, ข้ามตัวกรองความเสี่ยงก่อนขาย'
        ]
      }
    },
    {
      version: '3.27',
      kind: 'minor',
      date: '2026-08-14',
      items: {
        KO: [
          '엑심베이 샌드박스 PayPay 결제 테스트: 수단코드 P201, JPY 정수, 상품정보·팝업(ostype) 보강'
        ],
        EN: [
          'Eximbay sandbox PayPay checkout: method P201, whole JPY, product line and popup ostype'
        ],
        JP: [
          'EximbayサンドボックスPayPay決済: 手段P201、JPY整数、商品行・ポップアップ(ostype)'
        ],
        CH: [
          'Eximbay 沙箱 PayPay：手段 P201、日元整数、商品行与弹窗 ostype'
        ],
        TH: [
          'ทดสอบ PayPay บน sandbox Eximbay: รหัส P201, JPY จำนวนเต็ม, สินค้าและป๊อปอัป ostype'
        ]
      }
    },
    {
      version: '3.26',
      kind: 'minor',
      date: '2026-08-14',
      items: {
        KO: [
          '본사 결제 라우팅에 엑심베이 결제방식(신용카드·PayPay·편의점/Pay-easy·UnionPay) 추가 — 가맹은 본사설정 따름',
          '신용카드만 켜면 다른 PG와 동일한 카드번호 입력 UI, 신용카드는 등록업체 결제대행사 카드 등록 필요'
        ],
        EN: [
          'HQ payment routing: Eximbay methods (card, PayPay, convenience store/Pay-easy, UnionPay); merchants follow HQ',
          'Card-only uses the same card-entry UI as other PGs; card requires merchant PG binding'
        ],
        JP: [
          '本社決済ルーティングにEximbay決済手段を追加。加盟店は本社設定に従う',
          'クレジットカードのみの場合は他PGと同じカード入力UI。カードは加盟店の決済代行カード登録が必要'
        ],
        CH: [
          '总部支付路由增加 Eximbay 支付方式；商户跟随总部设置',
          '仅信用卡时使用与其他 PG 相同的填卡界面；需在商户绑定支付机构卡片'
        ],
        TH: [
          'เส้นทางชำระ HQ: วิธีชำระ Eximbay — ร้านค้าตาม HQ',
          'ถ้าเปิดเฉพาะบัตร ใช้ UI กรอกบัตรแบบ PG อื่น ต้องผูกบัตร PG ที่ร้าน'
        ]
      }
    },
    {
      version: '3.25',
      kind: 'minor',
      date: '2026-08-14',
      items: {
        KO: [
          '결제창 결제수단을 로고 타일로 표시(신용카드 브랜드·PayPay·편의점/Pay-easy·UnionPay), 5개국어 캡션'
        ],
        EN: [
          'Checkout payment methods as logo tiles (card brands, PayPay, convenience store/Pay-easy, UnionPay) with 5-locale captions'
        ],
        JP: [
          '決済手段をロゴタイル表示（カードブランド・PayPay・コンビニ/Pay-easy・UnionPay）、5言語キャプション'
        ],
        CH: [
          '结账支付方式改为 Logo 磁贴（卡品牌、PayPay、便利店/Pay-easy、银联），5语说明'
        ],
        TH: [
          'แสดงวิธีชำระเป็นไทล์โลโก้ (บัตร, PayPay, ร้านสะดวกซื้อ/Pay-easy, UnionPay) คำบรรยาย 5 ภาษา'
        ]
      }
    },
    {
      version: '3.24',
      kind: 'minor',
      date: '2026-08-14',
      items: {
        KO: [
          '해외 결제창: 신용카드·PayPay·일본 편의점·은행·UnionPay 수단 노출 및 5개국어',
          '결제내역 자동환불·강제환불에 해외 PG 전액 취소(cancel) 연동'
        ],
        EN: [
          'Checkout methods: credit card, PayPay, Japan convenience store/bank, UnionPay (5 locales)',
          'Pay-list auto/force refund wired to full cancel API'
        ],
        JP: [
          '決済画面: クレジットカード・PayPay・コンビニ/銀行・UnionPay（5言語）',
          '決済履歴の自動/強制返金を全額取消APIに連携'
        ],
        CH: [
          '结账方式：银行卡、PayPay、日本便利店/银行、银联（5语）',
          '支付明细自动/强制退款对接全额取消 API'
        ],
        TH: [
          'วิธีชำระ: บัตร, PayPay, ร้านสะดวกซื้อ/ธนาคารญี่ปุ่น, UnionPay (5 ภาษา)',
          'เชื่อม AUTO/FORCE_REFUND กับ API ยกเลิกเต็มจำนวน'
        ]
      }
    },
    {
      version: '3.23',
      kind: 'minor',
      date: '2026-08-13',
      items: {
        KO: [
          'ElementPay: 결제내역 자동환불·강제환불에 initRefund 연동(전액)',
          'ElementPay 자동무효(voidPayment)는 2단계 결제 전용이라 미지원 — 승인 건은 환불 사용',
          'getStatus 207(refunded) 시 로컬 환불 상태(42) 동기화'
        ],
        EN: [
          'ElementPay: wire pay-list auto/force refund to initRefund (full amount)',
          'ElementPay auto-void unsupported (voidPayment is two-step only) — use refund after capture',
          'Sync local refund status (42) when getStatus returns 207'
        ],
        JP: [
          'ElementPay: 決済履歴の自動/強制返金を initRefund に連携（全額）',
          'ElementPay 自動無効は非対応（voidPayment は2段階専用）— 承認後は返金を使用',
          'getStatus 207 時にローカル返金状態(42)を同期'
        ],
        CH: [
          'ElementPay：支付明细自动/强制退款对接 initRefund（全额）',
          'ElementPay 不支持自动作废（voidPayment 仅两阶段）— 已批准请用退款',
          'getStatus 207 时同步本地退款状态(42)'
        ],
        TH: [
          'ElementPay: เชื่อม AUTO/FORCE_REFUND กับ initRefund (เต็มจำนวน)',
          'ElementPay ไม่รองรับ AUTO_VOID (voidPayment สำหรับ 2 ขั้น) — ใช้คืนเงินหลังอนุมัติ',
          'ซิงก์สถานะคืนเงินท้องถิ่น (42) เมื่อ getStatus เป็น 207'
        ]
      }
    },
    {
      version: '3.22',
      kind: 'minor',
      date: '2026-08-13',
      items: {
        KO: [
          'URL 결제 결과 화면(성공/거절)에 「다시 결제하기」「닫기」 추가 — API(merchant_api) 진입에는 미표시',
          'ElementPay·JPAY 공통: 가맹 API는 returnUrl 복귀만, URL 결제는 결제 초기 화면으로 복귀 가능'
        ],
        EN: [
          'Add Pay again / Close on URL checkout result (success/fail) — hidden for merchant_api entry',
          'ElementPay & JPAY: API uses returnUrl only; URL pay can return to fresh checkout'
        ],
        JP: [
          'URL決済の結果画面に「もう一度支払う」「閉じる」を追加 — merchant_api では非表示',
          'ElementPay・JPAY共通: APIはreturnUrlのみ、URL決済は初期画面へ復帰可能'
        ],
        CH: [
          'URL 结账结果页增加「再次支付」「关闭」— merchant_api 入口不显示',
          'ElementPay / JPAY：API 仅 returnUrl；URL 支付可回到结账首页'
        ],
        TH: [
          'เพิ่มปุ่มชำระอีกครั้ง/ปิดในหน้าผล URL — ไม่แสดงเมื่อเข้า merchant_api',
          'ElementPay และ JPAY: API ใช้ returnUrl เท่านั้น URL กลับหน้าชำระใหม่ได้'
        ]
      }
    },
    {
      version: '3.21',
      kind: 'minor',
      date: '2026-08-13',
      items: {
        KO: [
          'ElementPay 결제 결과/대기 복귀 시에도 총판 상단 로고·부제 적용(ICOPAY 텍스트 폴백만 보이던 문제 수정)'
        ],
        EN: [
          'Apply distributor header logo/subtitle on ElementPay result/waiting return (fix ICOPAY text-only fallback)'
        ],
        JP: [
          'ElementPay結果/待機復帰時も総代理店ヘッダーロゴ・字幕を適用（ICOPAYテキストのみ表示を修正）'
        ],
        CH: [
          'ElementPay 结果/等待返回时也应用总代顶部 Logo/副标题（修复仅显示 ICOPAY 文本）'
        ],
        TH: [
          'ใช้โลโก้/คำบรรยายส่วนหัวเมื่อกลับหน้าผล/รอ ElementPay (แก้กรณีเหลือข้อความ ICOPAY)'
        ]
      }
    },
    {
      version: '3.20',
      kind: 'minor',
      date: '2026-08-13',
      items: {
        KO: [
          'ElementPay INLINE: /k/cards/form·check 를 동일 쿠키 세션으로 처리하고 threeDSCustomerIP 에 구매자 IP 우선 적용',
          '샌드박스 3DS 챌린지 생략·EP 공식 테스트카드 안내 및 은행 거절 메시지 5개국어 보강'
        ],
        EN: [
          'ElementPay INLINE: run /k/cards/form and check in one cookie session; prefer buyer IP for threeDSCustomerIP',
          'Clarify sandbox 3DS skip + EP official test-card guidance; localize bank-reject messages (5 locales)'
        ],
        JP: [
          'ElementPay INLINE: /k/cards/form・check を同一Cookieセッションで実行し、threeDSCustomerIP は購入者IP優先',
          'サンドボックス3DS省略とEP公式テストカード案内、銀行拒否メッセージを5言語で補強'
        ],
        CH: [
          'ElementPay INLINE：/k/cards/form 与 check 共用 Cookie 会话，threeDSCustomerIP 优先使用买家 IP',
          '明确沙盒可跳过 3DS，并补充 EP 官方测试卡说明与银行拒付文案（5 语）'
        ],
        TH: [
          'ElementPay INLINE: เรียก /k/cards/form และ check ในคุกกี้เซสชันเดียวกัน และใช้ IP ผู้ซื้อกับ threeDSCustomerIP เป็นหลัก',
          'ชี้แจงการข้าม 3DS ในแซนด์บ็อกซ์ + บัตรทดสอบ EP อย่างเป็นทางการ และแปลข้อความธนาคารปฏิเสธ 5 ภาษา'
        ]
      }
    },
    {
      version: '3.19',
      kind: 'minor',
      date: '2026-08-13',
      items: {
        KO: [
          'ElementPay 실패 시 EP status_message 표시(예: rejected by bank) — 웹훅 오류와 은행 거절 구분',
          'getStatus 최종 거절/승인 시 로컬 대기 거래를 동기화'
        ],
        EN: [
          'Show ElementPay status_message on failure (e.g. rejected by bank) to separate bank decline from webhook errors',
          'Sync local pending txn when getStatus is final reject/approve'
        ],
        JP: [
          'ElementPay失敗時にstatus_message表示（例: rejected by bank）— 銀行拒否とwebhook誤りの切り分け',
          'getStatus最終結果でローカル保留取引を同期'
        ],
        CH: [
          'ElementPay 失败时显示 status_message（如 rejected by bank），区分银行拒付与 webhook 错误',
          'getStatus 最终结果时同步本地待处理交易'
        ],
        TH: [
          'แสดง status_message ของ ElementPay เมื่อล้มเหลว (เช่น rejected by bank) แยกปฏิเสธธนาคารกับ webhook',
          'ซิงก์รายการค้างเมื่อ getStatus เป็นผลสุดท้าย'
        ]
      }
    },
    {
      version: '3.18',
      kind: 'minor',
      date: '2026-08-13',
      items: {
        KO: [
          'ElementPay 웹훅 check 수정: Merchant Key 없이도 agency·서명 검증 → 474 거절(결제 실패) 해소',
          'check 270 승인 후 샌드박스 승인·ICOPAY 결과 페이지 복귀 가능'
        ],
        EN: [
          'ElementPay webhook check fix: resolve agency/signature without Merchant Key — stop 474 reject failures',
          'Allow check 270 so sandbox can approve and return to ICOPAY result page'
        ],
        JP: [
          'ElementPay webhook check修正: Merchant Keyなしでagency・署名検証 → 474拒否(決済失敗)を解消',
          'check 270承認でサンドボックス承認・ICOPAY結果画面へ復帰可能'
        ],
        CH: [
          'ElementPay webhook check 修复：无 Merchant Key 也可解析 agency/签名 — 消除 474 拒绝导致失败',
          'check 返回 270 后沙盒可批准并回到 ICOPAY 结果页'
        ],
        TH: [
          'แก้ ElementPay webhook check: ตรวจ agency/ลายเซ็นโดยไม่ต้องมี Merchant Key — เลิก 474 ที่ทำให้จ่ายล้ม',
          'check ตอบ 270 ให้ sandbox อนุมัติแล้วกลับหน้าผล ICOPAY ได้'
        ]
      }
    },
    {
      version: '3.17',
      kind: 'minor',
      date: '2026-08-13',
      items: {
        KO: [
          'ElementPay INLINE: KTC 제출 전 /k/cards/check 호출 — check 누락으로 fail→waiting 되던 버그 수정',
          '샌드박스 테스트카드 승인 경로 복구 · 다국어 유지'
        ],
        EN: [
          'ElementPay INLINE: call /k/cards/check before KTC submit — fix fail→waiting when check was skipped',
          'Restore sandbox test-card auth path · keep i18n'
        ],
        JP: [
          'ElementPay INLINE: KTC送信前に /k/cards/check を呼出 — check省略によるfail→waitingを修正',
          'サンドボックステストカード承認経路を復旧 · 多言語維持'
        ],
        CH: [
          'ElementPay INLINE：KTC 提交前调用 /k/cards/check — 修复跳过 check 导致 fail→waiting',
          '恢复沙盒测试卡授权路径 · 保留多语言'
        ],
        TH: [
          'ElementPay INLINE: เรียก /k/cards/check ก่อนส่ง KTC — แก้ fail→waiting เมื่อข้าม check',
          'กู้เส้นทางอนุมัติบัตรทดสอบ sandbox · คงหลายภาษา'
        ]
      }
    },
    {
      version: '3.16',
      kind: 'minor',
      date: '2026-08-13',
      items: {
        KO: [
          'ElementPay INLINE 수정: /k/cards/form(KTC) 자동 POST — waiting URL을 ACS로 오인하던 버그 제거',
          '샌드박스 테스트카드 승인 경로 복구 · 다국어 유지'
        ],
        EN: [
          'ElementPay INLINE fix: auto-POST /k/cards/form (KTC) — stop treating waiting URL as ACS',
          'Restore sandbox test-card auth path · keep i18n'
        ],
        JP: [
          'ElementPay INLINE修正: /k/cards/form(KTC)自動POST — waiting URLをACSと誤認する不具合を解消',
          'サンドボックステストカード承認経路を復旧 · 多言語維持'
        ],
        CH: [
          'ElementPay INLINE 修复：自动 POST /k/cards/form(KTC) — 不再把 waiting URL 当成 ACS',
          '恢复沙盒测试卡授权路径 · 保留多语言'
        ],
        TH: [
          'แก้ ElementPay INLINE: POST อัตโนมัติ /k/cards/form(KTC) — ไม่ใช้ waiting เป็น ACS',
          'กู้เส้นทางอนุมัติบัตรทดสอบ sandbox · คงหลายภาษา'
        ]
      }
    },
    {
      version: '3.15',
      kind: 'minor',
      date: '2026-08-13',
      items: {
        KO: [
          'ElementPay waiting 복귀: URL의 pid·orderNo로 상태 폴링 · elementpayReturn 파라미터 깨짐 보정',
          '다국어(KOR/ENG/JPN/CHN/THA) 대기/미완료 안내 유지'
        ],
        EN: [
          'ElementPay waiting return: poll status with pid/orderNo from URL · tolerate broken elementpayReturn param',
          'Keep i18n (KOR/ENG/JPN/CHN/THA) waiting/incomplete copy'
        ],
        JP: [
          'ElementPay waiting復帰: URLのpid・orderNoでポーリング · elementpayReturn破損を補正',
          '多言語の待機/未完了案内を維持'
        ],
        CH: [
          'ElementPay waiting 回跳：用 URL 的 pid/orderNo 轮询 · 兼容损坏的 elementpayReturn',
          '保留多语言等待/未完成提示'
        ],
        TH: [
          'ElementPay waiting: โพลด้วย pid/orderNo จาก URL · รองรับ elementpayReturn ที่พัง',
          'คงข้อความรอ/ไม่สำเร็จหลายภาษา'
        ]
      }
    },
    {
      version: '3.14',
      kind: 'minor',
      date: '2026-08-13',
      items: {
        KO: [
          'ElementPay INLINE: waiting 멈춤 해소 — 폴링 강화·미완료 시 명확한 실패 안내(테스트 카드)',
          '다국어(KOR/ENG/JPN/CHN/THA) · 로컬 거래상태 우선 반영'
        ],
        EN: [
          'ElementPay INLINE: fix stuck waiting — stronger poll and clear incomplete message (test cards)',
          'i18n (KOR/ENG/JPN/CHN/THA) · prefer local txn status'
        ],
        JP: [
          'ElementPay INLINE: waiting滞留解消 — ポーリング強化・未完了時の明確案内(テストカード)',
          '多言語 · ローカル取引状態を優先'
        ],
        CH: [
          'ElementPay INLINE：修复 waiting 卡住 — 加强轮询与未完成提示（测试卡）',
          '多语言 · 优先本地交易状态'
        ],
        TH: [
          'ElementPay INLINE: แก้ค้าง waiting — โพลเข้มขึ้นและข้อความไม่สำเร็จชัดเจน (บัตรทดสอบ)',
          'หลายภาษา · ใช้สถานะธุรกรรมในเครื่องก่อน'
        ]
      }
    },
    {
      version: '3.13',
      kind: 'minor',
      date: '2026-08-13',
      items: {
        KO: [
          'ElementPay: JPAY/ChillPay형 INLINE — 카드 1회 입력·BKB 자동제출·Light 이중입력 제거',
          '결제 결과는 ICOPAY checkout 결과 화면(elementpayReturn) · 다국어(KOR/ENG/JPN/CHN/THA)'
        ],
        EN: [
          'ElementPay: JPAY/ChillPay-style INLINE — enter card once, auto BKB submit, no Light double entry',
          'Results on ICOPAY checkout page (elementpayReturn) · i18n (KOR/ENG/JPN/CHN/THA)'
        ],
        JP: [
          'ElementPay: JPAY/ChillPay型INLINE — カード1回入力・BKB自動送信・Light二重入力なし',
          '結果はICOPAY checkout画面(elementpayReturn) · 多言語'
        ],
        CH: [
          'ElementPay：JPAY/ChillPay 式 INLINE — 卡信息只填一次、BKB 自动提交、无 Light 二次输入',
          '结果回到 ICOPAY checkout（elementpayReturn）· 多语言'
        ],
        TH: [
          'ElementPay: แบบ INLINE เหมือน JPAY/ChillPay — กรอกบัตรครั้งเดียว ส่ง BKB อัตโนมัติ ไม่กรอกซ้ำ Light',
          'ผลกลับหน้า ICOPAY checkout (elementpayReturn) · หลายภาษา'
        ]
      }
    },
    {
      version: '3.12',
      kind: 'minor',
      date: '2026-08-13',
      items: {
        KO: [
          'ElementPay URL결제: Light 카테고리/팝업 제거 → INLINE(카드 입력 후 Bangkok Bank 폼·iframe)',
          '결제 결과 폴링 API · 다국어(KOR/ENG/JPN/CHN/THA) 처리 중 안내'
        ],
        EN: [
          'ElementPay URL pay: remove Light category/popup → INLINE (card then Bangkok Bank form/iframe)',
          'Status poll API · i18n (KOR/ENG/JPN/CHN/THA) processing copy'
        ],
        JP: [
          'ElementPay URL決済: Lightカテゴリ/ポップアップ廃止 → INLINE(カード入力後Bangkok Bankフォーム/iframe)',
          '結果ポーリングAPI · 多言語の処理中案内'
        ],
        CH: [
          'ElementPay URL 支付：去掉 Light 分类/弹窗 → INLINE（填卡后 Bangkok Bank 表单/iframe）',
          '结果轮询 API · 多语言处理中提示'
        ],
        TH: [
          'ElementPay URL: เลิก Light หมวด/ป๊อปอัป → INLINE (กรอกบัตรแล้ว Bangkok Bank ฟอร์ม/iframe)',
          'API โพลสถานะ · ข้อความกำลังประมวลผลหลายภาษา'
        ]
      }
    },
    {
      version: '3.11',
      kind: 'minor',
      date: '2026-08-13',
      items: {
        KO: [
          'ElementPay URL결제: initPayment redirectUrl(카드 전용 폼)을 iframe으로 표시 — 은행·지갑 카테고리 미노출',
          '다국어(KOR/ENG/JPN/CHN/THA) 호스티드 URL 누락 안내'
        ],
        EN: [
          'ElementPay URL pay: embed initPayment redirectUrl (card-only form) in iframe — hide bank/wallet categories',
          'i18n (KOR/ENG/JPN/CHN/THA) when hosted URL is missing'
        ],
        JP: [
          'ElementPay URL決済: initPayment redirectUrl(カード専用)をiframe表示 — 銀行・ウォレットカテゴリ非表示',
          'ホストURL欠如時の多言語案内'
        ],
        CH: [
          'ElementPay URL 支付：将 initPayment redirectUrl（仅卡表单）嵌入 iframe — 不显示银行/钱包分类',
          '缺少托管 URL 时的多语言提示'
        ],
        TH: [
          'ElementPay URL: ฝัง redirectUrl จาก initPayment (ฟอร์มบัตรอย่างเดียว) ใน iframe — ไม่โชว์หมวดธนาคาร/วอลเล็ต',
          'ข้อความหลายภาษาเมื่อไม่มี URL โฮสต์'
        ]
      }
    },
    {
      version: '3.10',
      kind: 'minor',
      date: '2026-08-13',
      items: {
        KO: [
          'ElementPay: 기본 카드 alias kCards · disabled 시 getMethods 추천값으로 1회 자동 재시도',
          'Light URL service 경로를 실제 alias에 맞춤 · 다국어 오류 안내'
        ],
        EN: [
          'ElementPay: default card alias kCards; one auto-retry with getMethods suggestion on disabled',
          'Light URL uses actual service alias · i18n error copy'
        ],
        JP: [
          'ElementPay: 既定カードaliasをkCards・disabled時はgetMethods推奨で1回自動再試行',
          'Light URLを実aliasに合わせる · 多言語エラー案内'
        ],
        CH: [
          'ElementPay：默认卡 alias 为 kCards；disabled 时用 getMethods 推荐值自动重试一次',
          'Light URL 使用实际 alias · 多语言错误提示'
        ],
        TH: [
          'ElementPay: alias บัตรเริ่มต้น kCards และ retry อัตโนมัติ 1 ครั้งจาก getMethods เมื่อ disabled',
          'ปรับ Light URL ตาม alias จริง · ข้อความผิดพลาดหลายภาษา'
        ]
      }
    },
    {
      version: '3.9',
      kind: 'minor',
      date: '2026-08-13',
      items: {
        KO: [
          'PG사 연동: Route No는 ChillPay만 입력 가능(타 PG 비활성·저장 시 비움)',
          'ElementPay 카드 alias 안내·다국어(KOR/ENG/JPN/CHN/THA) — 조회 추천값 예: kCards'
        ],
        EN: [
          'PG integration: Route No enabled only for ChillPay (disabled/cleared for others)',
          'ElementPay card alias help + i18n (KOR/ENG/JPN/CHN/THA) — suggested e.g. kCards'
        ],
        JP: [
          'PG連携: Route NoはChillPayのみ入力可（他PGは無効・保存時クリア）',
          'ElementPayカードalias案内・多言語 — 推奨例 kCards'
        ],
        CH: [
          'PG 对接：Route No 仅 ChillPay 可填（其他 PG 禁用并在保存时清空）',
          'ElementPay 卡 alias 说明与多语言 — 推荐例 kCards'
        ],
        TH: [
          'เชื่อม PG: Route No ใช้ได้เฉพาะ ChillPay (PG อื่นปิดและล้างตอนบันทึก)',
          'คำอธิบาย alias บัตร ElementPay + หลายภาษา — แนะนำเช่น kCards'
        ]
      }
    },
    {
      version: '3.8',
      kind: 'minor',
      date: '2026-08-13',
      items: {
        KO: [
          '본사 API연동설정: ElementPay 결제수단 조회(getMethods)·cardServiceAlias 입력 UI',
          '「Payment method is disabled」안내 다국어 — Cabinet 카드 활성화·alias 맞춤'
        ],
        EN: [
          'HQ API integration: ElementPay getMethods probe and cardServiceAlias field',
          'i18n for “Payment method is disabled” — enable card in Cabinet and align alias'
        ],
        JP: [
          '本社API連携: ElementPay getMethods照会・cardServiceAlias入力UI',
          '「Payment method is disabled」多言語 — Cabinetでカード有効化・alias合わせ'
        ],
        CH: [
          '总部 API 联动：ElementPay getMethods 查询与 cardServiceAlias 输入',
          '“Payment method is disabled” 多语言 — Cabinet 启用卡并核对 alias'
        ],
        TH: [
          'HQ API: ตรวจ getMethods ของ ElementPay และช่อง cardServiceAlias',
          'หลายภาษาสำหรับ Payment method is disabled — เปิดบัตรใน Cabinet และจับคู่ alias'
        ]
      }
    },
    {
      version: '3.7',
      kind: 'minor',
      date: '2026-08-13',
      items: {
        KO: [
          'ElementPay 서명: Postman/PHP와 동일 — 파라미터 삽입 순서(정렬 제거) + RFC3986 body 일치',
          'Wrong signature 재발 수정 · 샌드박스 initPayment'
        ],
        EN: [
          'ElementPay signature: match Postman/PHP — insertion order (no sort) + RFC3986 body alignment',
          'Fix recurring Wrong signature · sandbox initPayment'
        ],
        JP: [
          'ElementPay署名: Postman/PHPと同様 — 挿入順(ソートなし) + RFC3986 body一致',
          'Wrong signature再発を修正 · サンドボックス initPayment'
        ],
        CH: [
          'ElementPay 签名：与 Postman/PHP 一致 — 插入顺序（不排序）+ RFC3986 body',
          '修复反复 Wrong signature · 沙箱 initPayment'
        ],
        TH: [
          'ลายเซ็น ElementPay: ตาม Postman/PHP — ลำดับใส่ค่า (ไม่เรียง) + body RFC3986',
          'แก้ Wrong signature ซ้ำ · sandbox initPayment'
        ]
      }
    },
    {
      version: '3.6',
      kind: 'minor',
      date: '2026-08-13',
      items: {
        KO: [
          'ElementPay initPayment 서명: Result URL 등 특수문자를 PHP RFC3986과 동일하게 인코딩 — Wrong signature 수정',
          '서명 오류 안내 다국어(KOR/ENG/JPN/CHN/THA)'
        ],
        EN: [
          'ElementPay initPayment signature: encode Result URL params like PHP RFC3986 — fixes Wrong signature',
          'Signature-error messages i18n (KOR/ENG/JPN/CHN/THA)'
        ],
        JP: [
          'ElementPay initPayment署名: Result URL等をPHP RFC3986と同様にエンコード — Wrong signature修正',
          '署名エラー案内の多言語(KOR/ENG/JPN/CHN/THA)'
        ],
        CH: [
          'ElementPay initPayment 签名：Result URL 等按 PHP RFC3986 编码 — 修复 Wrong signature',
          '签名错误提示多语言(KOR/ENG/JPN/CHN/THA)'
        ],
        TH: [
          'ลายเซ็น ElementPay initPayment: เข้ารหัส Result URL แบบ PHP RFC3986 — แก้ Wrong signature',
          'ข้อความผิดพลาดลายเซ็นหลายภาษา (KOR/ENG/JPN/CHN/THA)'
        ]
      }
    },
    {
      version: '3.5',
      kind: 'minor',
      date: '2026-08-13',
      items: {
        KO: [
          'ElementPay URL결제: PromptPay/수단 선택 제거 — 신용카드 INLINE(카드번호·유효기간·CVV) 폼으로 JPAY와 동일 구성',
          '다국어(KOR/ENG/JPN/CHN/THA) · 결제는 CARD 전용'
        ],
        EN: [
          'ElementPay URL checkout: removed PromptPay/method picker — credit-card INLINE form (PAN/expiry/CVV) aligned with JPAY',
          'i18n (KOR/ENG/JPN/CHN/THA) · CARD only'
        ],
        JP: [
          'ElementPay URL決済: PromptPay/手段選択を削除 — クレジットカードINLINE(番号・有効期限・CVV)をJPAYと同構成',
          '多言語(KOR/ENG/JPN/CHN/THA) · CARD専用'
        ],
        CH: [
          'ElementPay URL 支付：移除 PromptPay/方式选择 — 信用卡 INLINE（卡号/有效期/CVV）与 JPAY 同布局',
          '多语言(KOR/ENG/JPN/CHN/THA) · 仅 CARD'
        ],
        TH: [
          'ElementPay URL checkout: เอา PromptPay/ตัวเลือกวิธีชำระออก — ฟอร์มบัตร INLINE (เลขบัตร/หมดอายุ/CVV) แบบ JPAY',
          'หลายภาษา (KOR/ENG/JPN/CHN/THA) · เฉพาะ CARD'
        ]
      }
    },
    {
      version: '3.4',
      kind: 'minor',
      date: '2026-08-13',
      items: {
        KO: [
          'ElementPay URL결제(/checkout): 본사 로고·부제·가맹점명·표시옵션을 JPAY/Eximbay와 동일 셸로 적용',
          '브라우저 언어 초기값·다국어(KOR/ENG/JPN/CHN/THA) 헤더·안내문 정비'
        ],
        EN: [
          'ElementPay URL checkout (/checkout): apply HQ logo, subtitle, merchant name, display options via shared shell (same as JPAY/Eximbay)',
          'Browser language init and i18n (KOR/ENG/JPN/CHN/THA) header/help text'
        ],
        JP: [
          'ElementPay URL決済(/checkout): 本社ロゴ・副題・加盟店名・表示オプションをJPAY/Eximbayと同じシェルで適用',
          'ブラウザ言語初期値・多言語(KOR/ENG/JPN/CHN/THA)ヘッダ・案内を整備'
        ],
        CH: [
          'ElementPay URL 支付(/checkout)：通过与 JPAY/Eximbay 相同的壳层应用总部 Logo、副标题、商户名与显示选项',
          '浏览器语言初始值与多语言(KOR/ENG/JPN/CHN/THA)页头/说明整理'
        ],
        TH: [
          'ElementPay URL checkout (/checkout): ใช้โลโก้/คำบรรยาย/ชื่อร้าน/ตัวเลือกแสดงผลผ่าน shell เดียวกับ JPAY/Eximbay',
          'ภาษาเริ่มต้นเบราว์เซอร์และ i18n (KOR/ENG/JPN/CHN/THA)'
        ]
      }
    },
    {
      version: '3.3',
      kind: 'minor',
      date: '2026-08-13',
      items: {
        KO: [
          '본사 노티 구성: 전산 대상 목록 조회 실패 사유 표시(미설정·404·인증) · 목록은 참고용 안내',
          'Provision API 설정 위치·구동 안내 및 [목록 다시 불러오기] · 다국어'
        ],
        EN: [
          'HQ notify config: show why internal-target list failed (not configured / 404 / auth) · list is optional',
          'Provision API location/how-to and [Reload list] · i18n'
        ],
        JP: [
          '本社ノティ構成: 全算対象一覧失敗理由の表示（未設定・404・認証）・一覧は参考用',
          'Provision API設定場所・動線案内と［一覧再読込］·多言語'
        ],
        CH: [
          '总部通知配置：显示账务目标列表失败原因（未配置/404/认证）· 列表为参考',
          'Provision API 位置与用法说明及［重新加载］· 多语言'
        ],
        TH: [
          'ตั้งค่า NOTI HQ: แสดงเหตุผลโหลดรายการเป้าหมายไม่สำเร็จ (ยังไม่ตั้ง/404/auth) · รายการเป็นอ้างอิง',
          'ตำแหน่ง/วิธีใช้ Provision API และ [โหลดอีกครั้ง] · หลายภาษา'
        ]
      }
    },
    {
      version: '3.2',
      kind: 'minor',
      date: '2026-08-13',
      items: {
        KO: [
          '노티생성 전산 대상: THB(ElementPay) 매핑·자동 제안 추가 (본사설정 JPY/USD/THB)',
          '기준화폐 THB 가맹에 JPY 대상이 잘못 제안되던 문제 수정 · 다국어'
        ],
        EN: [
          'NOTI provision ledger targets: added THB (ElementPay) mapping and auto-suggest (HQ JPY/USD/THB)',
          'Fixed wrong JPY target suggestion for THB merchants · i18n'
        ],
        JP: [
          'ノティ作成の全算対象: THB(ElementPay)マッピング・自動提案を追加（本社設定 JPY/USD/THB）',
          '基準通貨THB加盟にJPY対象が誤提案される問題を修正 · 多言語'
        ],
        CH: [
          '通知创建账务目标：新增 THB（ElementPay）映射与自动建议（总部 JPY/USD/THB）',
          '修复 THB 商户被误建议 JPY 目标 · 多语言'
        ],
        TH: [
          'เป้าหมายบัญชีสร้าง NOTI: เพิ่มแมป THB (ElementPay) และแนะนำอัตโนมัติ (HQ JPY/USD/THB)',
          'แก้การแนะนำเป้าหมาย JPY ผิดสำหรับร้าน THB · หลายภาษา'
        ]
      }
    },
    {
      version: '3.1',
      kind: 'minor',
      date: '2026-08-13',
      items: {
        KO: [
          '운영관리 노티생성: 「JPAY PG 노티 슬롯」→「PG 노티 슬롯」등 PG 중립 명칭(다국어)',
          '노티생성 버튼·Provision API 안내를 JPAY 전용 문구에서 공통 노티생성으로 정리'
        ],
        EN: [
          'Ops NOTI provision: renamed 「JPAY PG NOTI slot」 to 「PG NOTI slot」 and other PG-neutral labels (i18n)',
          'Provision button and API help text no longer JPAY-only'
        ],
        JP: [
          '運用管理ノティ作成: 「JPAY PGノティスロット」→「PGノティスロット」などPG中立表記(多言語)',
          'ノティ作成ボタン・Provision API案内をJPAY専用から共通表記へ'
        ],
        CH: [
          '运营管理通知创建：「JPAY PG NOTI 槽位」改为「PG NOTI 槽位」等中性名称（多语言）',
          '通知创建按钮与 Provision API 说明不再仅限 JPAY'
        ],
        TH: [
          'Ops สร้าง NOTI: เปลี่ยนชื่อ 「JPAY PG NOTI slot」เป็น 「PG NOTI slot」 และข้อความกลาง PG (หลายภาษา)',
          'ปุ่มสร้าง NOTI และคำอธิบาย API ไม่จำกัดแค่ JPAY'
        ]
      }
    },
    {
      version: '3.0',
      kind: 'minor',
      date: '2026-08-13',
      items: {
        KO: [
          'URL결제 공개 경로 통일: /checkout/{업체코드} — ElementPay가 ChillPay pay.html에 잘못 열리던 문제 수정',
          '레거시 pay.html?m= · /pay/{코드} → /checkout 리다이렉트 · 웹결제 미사용 시 결제 폼 숨김'
        ],
        EN: [
          'Unified public URL pay path: /checkout/{merchantCode} — ElementPay no longer opens ChillPay pay.html by mistake',
          'Legacy pay.html?m= and /pay/{code} redirect to /checkout; hide form when WEB payment is off'
        ],
        JP: [
          'URL決済公開パス統一: /checkout/{加盟店コード} — ElementPayがChillPay pay.htmlを誤表示する問題を修正',
          'レガシー pay.html?m=・/pay/{コード}は/checkoutへリダイレクト・WEB決済未使用時はフォーム非表示'
        ],
        CH: [
          '统一公开 URL 支付路径：/checkout/{商户代码} — 修复 ElementPay 误开 ChillPay pay.html',
          '旧版 pay.html?m= 与 /pay/{代码} 重定向至 /checkout；WEB 支付关闭时隐藏表单'
        ],
        TH: [
          'รวมพาธ URL pay สาธารณะ: /checkout/{รหัสร้าน} — แก้ ElementPay เปิด pay.html ของ ChillPay ผิด',
          'pay.html?m= และ /pay/{รหัส} เดิม redirect ไป /checkout และซ่อนฟอร์มเมื่อปิด WEB'
        ]
      }
    },
    {
      version: '2.99',
      kind: 'minor',
      date: '2026-08-13',
      items: {
        KO: [
          'API연동설정 PG사 연동: 연동용도 복수 선택(노티+URL 등) 지원 — 용도별 엔드포인트 입력',
          '기존 복합(MULTI) 행 편집·저장 시 용도가 1개로 줄어들던 문제 해소'
        ],
        EN: [
          'API integration PG form: multi-select integration scopes (e.g. notify+URL) with per-scope endpoints',
          'Editing legacy MULTI rows no longer collapses scopes to a single purpose'
        ],
        JP: [
          'API連携設定のPG連携: 連携用途の複数選択(ノティ+URL等)と用途別エンドポイント対応',
          '従来の複合(MULTI)行の編集保存で用途が1つに縮む問題を解消'
        ],
        CH: [
          'API 联动 PG 表单：支持多选对接用途（如通知+URL），并按用途填写端点',
          '修复编辑旧版复合(MULTI)行保存后用途被收成单一项的问题'
        ],
        TH: [
          'ฟอร์มเชื่อม PG: เลือกขอบเขตหลายอย่างได้ (เช่น แจ้ง+URL) พร้อม endpoint ต่อขอบเขต',
          'แก้แถว MULTI เดิมที่บันทึกแล้วเหลือขอบเขตเดียว'
        ]
      },
      howTo: {
        KO: [{ title: '연동용도 복수 선택', steps: [
          '배포설정 → API연동설정 → PG사 연동 추가/수정',
          '연동 용도에서 필요한 항목을 체크(예: 노티+URL)',
          '용도별 엔드포인트(선택) 입력 후 저장'
        ]}],
        EN: [{ title: 'Multi-select scopes', steps: [
          'Deployment → API integration → Add/Edit PG linkage',
          'Check needed scopes (e.g. Notify + URL)',
          'Optionally fill per-scope endpoints, then Save'
        ]}],
        JP: [{ title: '連携用途の複数選択', steps: [
          'デプロイ設定→API連携設定→PG連携の追加/修正',
          '必要な用途をチェック(例: ノティ+URL)',
          '用途別エンドポイント(任意)を入力して保存'
        ]}],
        CH: [{ title: '多选对接用途', steps: [
          '部署设置 → API 联动 → 添加/修改 PG 对接',
          '勾选所需用途（如通知+URL）',
          '按需填写各用途端点后保存'
        ]}],
        TH: [{ title: 'เลือกขอบเขตหลายอย่าง', steps: [
          'ตั้งค่า deploy → เชื่อม API → เพิ่ม/แก้ PG',
          'ติ๊กขอบเขตที่ต้องการ (เช่น แจ้ง+URL)',
          'ใส่ endpoint ต่อขอบเขต(ถ้ามี) แล้วบันทึก'
        ]}]
      }
    },
    {
      version: '2.98',
      kind: 'minor',
      date: '2026-08-13',
      items: {
        KO: [
          'ElementPay Result: NOTI /noti/result/elementpay 에 order·compId·merchantId 쿼리 부여 — NOTI 가맹 매칭 안정화',
          'NOTI 매칭 순서(compId → 선택 order조회 → webhook 로그)에 맞춘 ICOPAY 연동'
        ],
        EN: [
          'ElementPay Result: append order·compId·merchantId on NOTI /noti/result/elementpay for stable merchant match',
          'Aligned with NOTI match order (compId → optional order lookup → webhook logs)'
        ],
        JP: [
          'ElementPay Result: NOTI /noti/result/elementpay に order・compId・merchantId を付与 — 加盟マッチ安定化',
          'NOTI照合順(compId→任意order照会→webhookログ)に合わせたICOPAY連携'
        ],
        CH: [
          'ElementPay Result：在 NOTI /noti/result/elementpay 附加 order·compId·merchantId — 稳定匹配商户',
          '对齐 NOTI 匹配顺序（compId → 可选 order 查询 → webhook 日志）'
        ],
        TH: [
          'ElementPay Result: ใส่ order·compId·merchantId ที่ /noti/result/elementpay เพื่อจับคู่ร้านให้เสถียร',
          'สอดคล้องลำดับจับคู่ NOTI (compId → ค้น order ทางเลือก → ล็อก webhook)'
        ]
      },
      howTo: {
        KO: [{ title: 'ElementPay Result 쿼리', steps: [
          'EP 결제 시 _successUrl 예: https://noti.icopay.net/noti/result/elementpay?order=…&compId=…&merchantId=…',
          'Cabinet Webhooks는 /noti/elementpay 고정',
          'NOTI가 compId로 가맹을 찾아 resultUrl로 브라우저 전달'
        ]}],
        EN: [{ title: 'ElementPay Result query', steps: [
          'On pay, _successUrl e.g. https://noti.icopay.net/noti/result/elementpay?order=…&compId=…&merchantId=…',
          'Cabinet Webhooks stay /noti/elementpay',
          'NOTI matches merchant by compId and forwards browser to resultUrl'
        ]}],
        JP: [{ title: 'ElementPay Resultクエリ', steps: [
          '決済時_successUrl例: https://noti.icopay.net/noti/result/elementpay?order=…&compId=…&merchantId=…',
          'Cabinet Webhooksは /noti/elementpay 固定',
          'NOTIがcompIdで加盟を特定しresultUrlへブラウザ転送'
        ]}],
        CH: [{ title: 'ElementPay Result 参数', steps: [
          '支付时 _successUrl 例：https://noti.icopay.net/noti/result/elementpay?order=…&compId=…&merchantId=…',
          'Cabinet Webhooks 仍为 /noti/elementpay',
          'NOTI 按 compId 匹配商户并浏览器转到 resultUrl'
        ]}],
        TH: [{ title: 'พารามิเตอร์ ElementPay Result', steps: [
          'ตอนจ่าย _successUrl เช่น https://noti.icopay.net/noti/result/elementpay?order=…&compId=…&merchantId=…',
          'Cabinet Webhooks คงที่ /noti/elementpay',
          'NOTI จับคู่ร้านด้วย compId แล้วส่งเบราว์เซอร์ไป resultUrl'
        ]}]
      }
    },
    {
      version: '2.97',
      kind: 'minor',
      date: '2026-08-13',
      items: {
        KO: [
          'ElementPay: 결제 시 _successUrl·_rejectUrl·_waitingUrl에 NOTI Result(/noti/result/elementpay) 사용 — 가맹 무수정·본사 PG 전환',
          'ElementPay 노티생성 시 Webhook·Result 고정 URL을 수신통보에 자동 반영',
          '운영 안내·다국어(수신통보·노티생성) 보강'
        ],
        EN: [
          'ElementPay: use NOTI Result(/noti/result/elementpay) for _successUrl·_rejectUrl·_waitingUrl — merchants unchanged when HQ switches PG',
          'ElementPay NOTI provision auto-saves fixed Webhook·Result URLs to inbound notify',
          'Ops copy & 5-locale strings updated'
        ],
        JP: [
          'ElementPay: 決済時_successUrl等にNOTI Result(/noti/result/elementpay)を使用 — 加盟無修正で本社PG切替',
          'ElementPayノティ作成でWebhook・Result固定URLを受信通知へ自動反映',
          '運用案内・5言語を補強'
        ],
        CH: [
          'ElementPay：支付时 _successUrl 等使用 NOTI Result(/noti/result/elementpay) — 商户无需改动即可切换 PG',
          'ElementPay 通知创建自动将固定 Webhook·Result 写入接收通知',
          '运营说明与五语种文案补强'
        ],
        TH: [
          'ElementPay: ใช้ NOTI Result(/noti/result/elementpay) กับ _successUrl ฯลฯ — ร้านไม่ต้องแก้เมื่อ HQ เปลี่ยน PG',
          'สร้าง NOTI ElementPay บันทึก Webhook·Result คงที่ลงรับแจ้งอัตโนมัติ',
          'อัปเดตข้อความ ops และ 5 ภาษา'
        ]
      },
      howTo: {
        KO: [
          {
            title: 'ElementPay 노티·Result',
            steps: [
              'EP Cabinet Webhooks = https://noti.icopay.net/noti/elementpay',
              '운영관리 노티생성에서 PG=ElementPay로 가맹 등록(가맹 callback/result URL 입력)',
              '수신통보에 Webhook·Result(/noti/result/elementpay)가 반영되는지 확인',
              '결제 후 브라우저가 NOTI Result → 가맹 resultUrl 로 이동하는지 확인'
            ]
          }
        ],
        EN: [
          {
            title: 'ElementPay NOTI & Result',
            steps: [
              'EP Cabinet Webhooks = https://noti.icopay.net/noti/elementpay',
              'Ops → NOTI provision with PG=ElementPay (merchant callback/result URLs)',
              'Confirm inbound notify shows Webhook·Result(/noti/result/elementpay)',
              'After pay, browser should hit NOTI Result then merchant resultUrl'
            ]
          }
        ],
        JP: [
          {
            title: 'ElementPay ノティ・Result',
            steps: [
              'EP Cabinet Webhooks = https://noti.icopay.net/noti/elementpay',
              '運用管理ノティ作成で PG=ElementPay（加盟 callback/result）',
              '受信通知に Webhook・Result(/noti/result/elementpay) を確認',
              '決済後ブラウザが NOTI Result → 加盟 resultUrl へ進むことを確認'
            ]
          }
        ],
        CH: [
          {
            title: 'ElementPay 通知与 Result',
            steps: [
              'EP Cabinet Webhooks = https://noti.icopay.net/noti/elementpay',
              '运营管理通知创建选 PG=ElementPay（填写商户 callback/result）',
              '确认接收通知含 Webhook·Result(/noti/result/elementpay)',
              '支付后浏览器经 NOTI Result 再到商户 resultUrl'
            ]
          }
        ],
        TH: [
          {
            title: 'ElementPay NOTI และ Result',
            steps: [
              'EP Cabinet Webhooks = https://noti.icopay.net/noti/elementpay',
              'สร้าง NOTI เลือก PG=ElementPay (กรอก callback/result ของร้าน)',
              'ตรวจรับแจ้งว่ามี Webhook·Result(/noti/result/elementpay)',
              'หลังจ่าย เบราว์เซอร์ไป NOTI Result แล้วไป resultUrl ของร้าน'
            ]
          }
        ]
      }
    },
    {
      version: '2.96',
      kind: 'minor',
      date: '2026-08-13',
      items: {
        KO: [
          '운영관리 노티생성: PG 선택(JPAY / ElementPay) — ElementPay는 pgKind=elementpay로 NOTI EP 목록에 등록·슬롯 미사용',
          '노티생성 이력에 PG 구분 표시(DB pg_kind)'
        ],
        EN: [
          'Ops NOTI provision: PG select (JPAY / ElementPay) — ElementPay registers with pgKind=elementpay (no slot)',
          'Provision log shows PG kind (DB pg_kind)'
        ],
        JP: [
          '運用管理ノティ作成: PG選択(JPAY/ElementPay) — ElementPayはpgKind=elementpayで登録・スロットなし',
          'ノティ作成履歴にPG区分を表示(DB pg_kind)'
        ],
        CH: [
          '运营管理 NOTI 创建：可选 PG（JPAY / ElementPay）— ElementPay 以 pgKind=elementpay 登记且无槽位',
          '创建历史显示 PG 区分（DB pg_kind）'
        ],
        TH: [
          'สร้าง NOTI ฝ่าย ops: เลือก PG (JPAY / ElementPay) — ElementPay ลงทะเบียนด้วย pgKind=elementpay ไม่ใช้สล็อต',
          'ประวัติการสร้างแสดงชนิด PG (DB pg_kind)'
        ]
      }
    },
    {
      version: '2.95',
      kind: 'minor',
      date: '2026-08-13',
      items: {
        KO: [
          '업체정보 「수신통보 URL」로 명칭 통일(구 JPAY 수신통보) — J-Pay·ElementPay 공통 안내',
          'ElementPay: 가맹 NOTI Result URL을 _successUrl·_rejectUrl·_waitingUrl에 사용(가맹 도메인 미노출)'
        ],
        EN: [
          'Merchant “Inbound notify URLs” rename (was JPAY inbound) — shared J-Pay·ElementPay help text',
          'ElementPay: use merchant NOTI Result URL for _successUrl·_rejectUrl·_waitingUrl (no merchant domain to EP)'
        ],
        JP: [
          '加盟店「受信通知URL」に名称統一（旧JPAY受信通知）— J-Pay・ElementPay共通案内',
          'ElementPay: 加盟NOTI Result URLを_successUrl・_rejectUrl・_waitingUrlに使用（加盟ドメインはEPへ非公開）'
        ],
        CH: [
          '商户「接收通知 URL」更名（原 JPAY 接收通知）— J-Pay·ElementPay 共用说明',
          'ElementPay：将商户 NOTI Result URL 用于 _successUrl·_rejectUrl·_waitingUrl（不向 EP 暴露商户域名）'
        ],
        TH: [
          'เปลี่ยนชื่อเป็น「URL รับแจ้ง」(เดิม JPAY) — คำอธิบายร่วม J-Pay·ElementPay',
          'ElementPay: ใช้ NOTI Result URL ของร้านกับ _successUrl·_rejectUrl·_waitingUrl (ไม่เปิดโดเมนร้านให้ EP)'
        ]
      }
    },
    {
      version: '2.94',
      kind: 'minor',
      date: '2026-08-11',
      items: {
        KO: [
          '가맹점 리스크 현황·필터링: 방식 선택 화살표 이중 표시 수정(1개만)',
          '가맹점 리스크 현황 본사설정 색톤을 파스텔보라로 복원'
        ],
        EN: [
          'Merchant risk status & filtering: fixed double chevron on Method select (one arrow only)',
          'Restored pastel purple for Follow HQ on merchant risk status'
        ],
        JP: [
          '加盟店リスク現状・フィルタ: 方式セレクトの二重矢印を1つに修正',
          '加盟店リスク現状の本社設定色をパステル紫に復元'
        ],
        CH: [
          '商户风险现状·过滤: 修正方式下拉双重箭头为单个',
          '商户风险现状「总部设置」恢复为淡紫'
        ],
        TH: [
          'สถานะ/กรองความเสี่ยงร้าน: แก้ลูกศรซ้ำในช่องรูปแบบให้เหลืออันเดียว',
          'คืนสีม่วงพาสเทลของโหมดตาม HQ ในสถานะความเสี่ยงร้าน'
        ]
      }
    },
    {
      version: '2.93',
      kind: 'minor',
      date: '2026-08-11',
      items: {
        KO: [
          '가맹점 리스크(트리거·사전필터): 업체정보 또는 본사 현황/필터링 표에서 별도설정 시 본사 기본값보다 우선 — 안내·다국어·매뉴얼 보강',
          '우선 적용 로직 단위 테스트 추가(별도설정·미사용이 본사 설정을 덮어씀)'
        ],
        EN: [
          'Merchant risk (trigger & presale): Custom from merchant info or HQ status/filter tables overrides HQ defaults — notices, i18n, and manual clarified',
          'Added unit tests that Custom/Disabled merchant settings override HQ'
        ],
        JP: [
          '加盟店リスク(トリガー・事前フィルタ): 加盟店情報または本社表で別途設定すると本社既定より優先 — 案内・多言語・マニュアル補強',
          '優先適用ロジックの単体テスト追加(別途設定・未使用が本社設定を上書き)'
        ],
        CH: [
          '商户风险(触发·预过滤): 商户信息或总部表单独设置优先于总部默认 — 强化说明、多语言与手册',
          '新增优先应用单元测试(单独设置/未使用覆盖总部)'
        ],
        TH: [
          'ความเสี่ยงร้าน (ทริกเกอร์·พรีฟิลเตอร์): ตั้งค่าแยกจากข้อมูลร้านหรือตาราง HQ มีลำดับเหนือค่าเริ่ม HQ — เสริมคำอธิบาย/i18n/คู่มือ',
          'เพิ่มหน่วยทดสอบลำดับความสำคัญ (โหมดแยก/ไม่ใช้ทับค่า HQ)'
        ]
      }
    },
    {
      version: '2.92',
      kind: 'minor',
      date: '2026-08-11',
      items: {
        KO: [
          '본사 리스크: 가맹점 리스크 현황·필터링 열 순서 통일(방식·저장을 앞쪽 배치)',
          '방식 색톤 통일 — 본사설정 파스텔그린·미사용 회색·별도설정 파스텔빨강',
          '가맹점 리스크 필터링에서 적용상태 열 제거(방식 색톤으로 대체)'
        ],
        EN: [
          'HQ Risk: aligned merchant risk status & filtering column order (Mode + Save near the front)',
          'Unified mode colors — Follow HQ pastel green, Disabled grey, Custom pastel red',
          'Removed Applied-status column from merchant risk filtering (mode color conveys it)'
        ],
        JP: [
          '本社リスク: 加盟店リスク現状・フィルタ表の列順を統一(方式・保存を前方へ)',
          '方式の色調統一 — 本社設定パステル緑・未使用グレー・個別設定パステル赤',
          '加盟店リスクフィルタから適用状態列を削除(方式色調で代替)'
        ],
        CH: [
          '总部风险: 统一商户风险现状与过滤表列序(方式·保存前置)',
          '方式色调统一 — 总部设置浅绿、未使用灰、单独设置浅红',
          '商户风险过滤表移除适用状态列(由方式色调表达)'
        ],
        TH: [
          'ความเสี่ยง HQ: จัดลำดับคอลัมน์สถานะ/กรองร้านให้ตรงกัน (โหมด+บันทึกไว้ด้านหน้า)',
          'สีโหมดเดียวกัน — ตาม HQ เขียวพาสเทล / ไม่ใช้ เทา / แยก แดงพาสเทล',
          'ลบคอลัมน์สถานะที่ใช้ในตารางกรอง (ใช้สีโหมดแทน)'
        ]
      }
    },
    {
      version: '2.91',
      kind: 'minor',
      date: '2026-08-11',
      items: {
        KO: [
          '업체등록·업체정보: 「리스크관리 트리거」→「리스크 위험관리트리거」명칭 변경',
          '「리스크 사전필터트리거」카드 추가(미사용·본사정책 따름·별도정책, 본사 리스크 필터링과 동일 항목)',
          '본사 수수료·리스크 → 리스크: 가맹점 리스크 필터링 표와 업체정보 사전필터 연동 안내 보강'
        ],
        EN: [
          'Merchant register/info: renamed Risk trigger to Risk danger-management trigger',
          'Added Risk presale-filter trigger card (Disabled / Follow HQ / Custom; same fields as HQ risk filtering)',
          'HQ Fees & risk → Risk: clarified merchant risk-filtering table vs merchant-info prefilter'
        ],
        JP: [
          '加盟店登録・情報: 「リスク管理トリガー」→「リスク危険管理トリガー」に名称変更',
          '「リスク事前フィルタトリガー」カード追加(未使用・本社ポリシーに従う・個別ポリシー)',
          '本社手数料・リスク → リスク: 加盟店フィルタ表と事前フィルタ連携説明を補強'
        ],
        CH: [
          '商户注册/信息: 「风险管理触发」更名为「风险危险管理触发」',
          '新增「风险预过滤触发」卡片(未使用/遵循总部/单独政策)',
          '总部手续费·风险 → 风险: 强化商户过滤表与信息页预过滤联动说明'
        ],
        TH: [
          'ลงทะเบียน/ข้อมูลร้าน: เปลี่ยนชื่อทริกเกอร์ความเสี่ยงเป็นทริกเกอร์บริหารความเสี่ยงอันตราย',
          'เพิ่มการ์ดทริกเกอร์ตัวกรองล่วงหน้า (ไม่ใช้/ตาม HQ/แยก)',
          'HQ ค่าธรรมเนียม·ความเสี่ยง → ความเสี่ยง: เสริมคำอธิบายตารางกรองกับพรีฟิลเตอร์'
        ]
      }
    },
    {
      version: '2.90',
      kind: 'minor',
      date: '2026-08-11',
      items: {
        KO: [
          '본사정책 허브(수수료·리스크 등): 상단 탭으로 다른 메뉴에 갔다가 돌아와도 마지막으로 보던 서브탭(예: 리스크)을 유지'
        ],
        EN: [
          'HQ policy hubs (Fees & risk, etc.): returning via the top tab restores the last hub sub-tab (e.g. Risk) instead of resetting to the first'
        ],
        JP: [
          '本社政策ハブ(手数料・リスク等): 上部タブで他メニューへ移動後に戻っても、最後に見ていたサブタブ(例:リスク)を維持'
        ],
        CH: [
          '总部政策枢纽(手续费·风险等): 通过顶部标签切到其他菜单再返回时，保留上次查看的子页签(如风险)，不再回到第一个'
        ],
        TH: [
          'ฮับนโยบาย HQ (ค่าธรรมเนียม·ความเสี่ยง ฯลฯ): กลับจากแท็บบนแล้วยังอยู่ที่ซับแท็บล่าสุด (เช่น ความเสี่ยง) ไม่รีเซ็ตไปแท็บแรก'
        ]
      }
    },
    {
      version: '2.89',
      kind: 'minor',
      date: '2026-08-11',
      items: {
        KO: [
          '본사 리스크설정: 가맹점 리스크 필터링 현황 카드 추가(본사설정·미사용·별도설정)',
          '가맹점 리스크 현황·필터링 테이블에서 방식·조건 인라인 저장 지원',
          '가맹점별 사전필터 오버라이드(미사용 시 해당 가맹만 사전필터 OFF) — 트리거 미사용과 분리'
        ],
        EN: [
          'HQ Risk settings: added Merchant risk filtering status card (Follow HQ / Disabled / Custom)',
          'Inline save of mode and conditions on merchant risk trigger and filtering tables',
          'Per-merchant presale filter override (Disabled turns off filters for that merchant only) — separate from trigger Disabled'
        ],
        JP: [
          '本社リスク設定: 加盟店リスクフィルタリング状況カード追加(本社設定・未使用・別途設定)',
          '加盟店リスク状況・フィルタリング表で方式・条件のインライン保存',
          '加盟店別事前フィルタ上書き(未使用で当該加盟のみOFF) — トリガー未使用と分離'
        ],
        CH: [
          '总部风险设置: 新增商户风险过滤现状卡片(总部设置/未使用/单独设置)',
          '商户风险现状与过滤表支持方式与条件行内保存',
          '按商户预过滤覆盖(未使用仅关闭该商户) — 与触发未使用分离'
        ],
        TH: [
          'ตั้งค่าความเสี่ยง HQ: เพิ่มการ์ดสถานะการกรองความเสี่ยงร้านค้า (ตาม HQ / ไม่ใช้ / แยก)',
          'บันทึกรูปแบบและเงื่อนไขแบบอินไลน์ในตารางทริกเกอร์และการกรอง',
          'ทับตัวกรองล่วงหน้าต่อร้าน (ปิดใช้ปิดเฉพาะร้าน) — แยกจากปิดทริกเกอร์'
        ]
      }
    },
    {
      version: '2.88',
      kind: 'minor',
      date: '2026-08-11',
      items: {
        KO: [
          '긴급: JPAY 사후 고위험·PY0124 FAIL 이 「사후 쿨다운 미사용」이면 위험관리(실패 쿨다운·자동 비활성) 집계에서 빠지던 오류 수정 — 위험관리 사용 시 항상 집계',
          '사후 옵션은 운영관리 리스크 현황 기록만 제어하도록 문구·다국어 정리'
        ],
        EN: [
          'Hotfix: JPAY post-sale high-risk/PY0124 FAILs were skipped from risk management (cooldown/auto inactive) when postsale toggles were off — they now always count when risk management is on',
          'Postsale toggles now only control Ops Risk status logging; UI/i18n clarified'
        ],
        JP: [
          '緊急: JPAY事後ハイリスク・PY0124 FAILが「事後クールダウン未使用」だと危険管理(失敗クールダウン・自動非活性)集計から外れていた不具合を修正 — 危険管理ON時は常に集計',
          '事後オプションは運用リスク状況の記録のみ制御するよう文言・多言語を整理'
        ],
        CH: [
          '紧急：修复「事后冷却关闭」时 JPAY 事后高风险/PY0124 失败不计入风险管理（冷却/自动停用）的问题 — 开启风险管理时始终计入',
          '事后选项仅控制运营风险现状记录；文案与多语言已整理'
        ],
        TH: [
          'ด่วน: แก้กรณี JPAY high-risk/PY0124 FAIL ไม่ถูกนับในบริหารความเสี่ยงเมื่อปิดโพสต์เซลล์ — ตอนเปิดบริหารความเสี่ยงจะนับเสมอ',
          'ตัวเลือกโพสต์เซลล์ควบคุมแค่บันทึกสถานะความเสี่ยง ปรับข้อความ/i18n'
        ]
      }
    },
    {
      version: '2.87',
      kind: 'minor',
      date: '2026-08-06',
      items: {
        KO: [
          '긴급: 가맹 API 결제창(/checkout/{업체코드})에서 CSS·JS 상대경로가 깨져 가맹점명·상품명이 URL결제와 달리 노출되던 문제 수정(루트 절대경로로 통일)'
        ],
        EN: [
          'Hotfix: merchant API checkout (/checkout/{merchantCode}) broke relative CSS/JS paths so merchant/product name showed unlike URL pay; assets now use root-absolute paths'
        ],
        JP: [
          '緊急: 加盟店API決済画面(/checkout/{加盟店コード})で相対CSS・JSが壊れ、URL決済と異なり加盟店名・商品名が表示されていた問題を修正（ルート絶対パスに統一）'
        ],
        CH: [
          '紧急：修复商户 API 支付页(/checkout/{商户代码})相对 CSS/JS 路径失效导致商户名/商品名与 URL 支付不一致的问题（统一为站点根绝对路径）'
        ],
        TH: [
          'ด่วน: แก้หน้าชำระ API (/checkout/{รหัสร้าน}) ที่โหลด CSS/JS ผิดพาธ ทำให้ชื่อร้าน/สินค้าโผล่ต่างจาก URL pay — ใช้พาธ absolute จาก root'
        ]
      }
    },
    {
      version: '2.86',
      kind: 'minor',
      date: '2026-08-06',
      items: {
        KO: [
          '긴급: 수수료 OTP 수정 중 발생한 app.js 문법 오류로 메뉴 클릭이 안 되던 문제 수정'
        ],
        EN: [
          'Hotfix: restored menu navigation broken by an app.js syntax error in the commission OTP change'
        ],
        JP: [
          '緊急: 手数料OTP修正時のapp.js構文エラーでメニュークリック不可だった問題を修正'
        ],
        CH: [
          '紧急：修复手续费 OTP 改动中 app.js 语法错误导致菜单无法点击的问题'
        ],
        TH: [
          'ด่วน: แก้เมนูคลิกไม่ได้จาก syntax error ใน app.js ช่วงแก้ OTP ค่าธรรมเนียม'
        ]
      }
    },
    {
      version: '2.85',
      kind: 'minor',
      date: '2026-08-06',
      items: {
        KO: [
          '수수료 저장 Google OTP: 6자리 입력 즉시 적용(확인 버튼 불필요)',
          'OTP 입력 UI 단순화 및 다국어 안내'
        ],
        EN: [
          'Commission save Google OTP: applies as soon as 6 digits are entered (no OK click)',
          'Simplified OTP UI with multilingual hints'
        ],
        JP: [
          '手数料保存Google OTP: 6桁入力ですぐ適用(OK不要)',
          'OTP入力UIを簡素化し多言語案内を追加'
        ],
        CH: [
          '手续费保存 Google OTP：输入满 6 位即应用（无需点确定）',
          '简化 OTP 界面并补充多语言提示'
        ],
        TH: [
          'บันทึกค่าธรรมเนียม Google OTP: กรอกครบ 6 หลักแล้วใช้ทันที (ไม่ต้องกดตกลง)',
          'ปรับ UI OTP ให้เรียบง่ายและเพิ่มคำแนะนำหลายภาษา'
        ]
      }
    },
    {
      version: '2.84',
      kind: 'minor',
      date: '2026-08-06',
      items: {
        KO: [
          '중요: 업체정보 저장 시 본사정책 따름 템플릿이 수수료관리 배분(본사 요율% 등)을 덮어쓰던 문제 수정',
          '가맹 6000000044 본사 요율 1.7% 복구(V240). 수수료 그리드 빈칸→0 강제 저장 방지'
        ],
        EN: [
          'Critical: saving merchant profile no longer overwrites commission-grid distribution with HQ template rates',
          'Restored merchant 6000000044 regional rate 1.7% (V240). Empty commission grid cells no longer force 0 on save'
        ],
        JP: [
          '重要: 加盟店情報保存時に本社ポリシーテンプレートが手数料配分(本社料率%等)を上書きしていた問題を修正',
          '加盟店6000000044の本社料率1.7%を復元(V240)。手数料グリッドの空欄→0強制保存を防止'
        ],
        CH: [
          '重要：保存商户资料时不再用总部模板覆盖手续费管理中的分成（如本部费率%）',
          '已恢复商户 6000000044 本部费率 1.7%（V240）。手续费网格空单元格保存时不再强制为 0'
        ],
        TH: [
          'สำคัญ: บันทึกข้อมูลร้านจะไม่ทับอัตราค่าธรรมเนียมในตารางด้วยเทมเพลต HQ อีกต่อไป',
          'กู้คืนอัตราภูมิภาค 1.7% ของร้าน 6000000044 (V240) และป้องกันการบังคับเป็น 0 เมื่อช่องว่าง'
        ]
      }
    },
    {
      version: '2.83',
      kind: 'minor',
      date: '2026-08-01',
      items: {
        KO: [
          '가맹점 업체정보 JPAY 수신통보 URL: 노티관리에서 생성한 Notify/Callback URL이 비어 보이던 문제 수정',
          '총본사·본사·총판(및 ADMIN) 조회 시 노티생성 이력·DB 값을 상세에 안정적으로 표시'
        ],
        EN: [
          'Merchant profile JPAY notify URLs: fixed empty Notify/Callback after NOTI provision',
          'Root HQ / HQ / master distributor (and ADMIN) now see provisioned URLs reliably on detail'
        ],
        JP: [
          '加盟店のJPAY受信通知URL: ノティ作成後に Notify/Callback が空表示になる問題を修正',
          '総本社・本社・総販(およびADMIN)で作成履歴・DB値を詳細に安定表示'
        ],
        CH: [
          '商户资料 JPAY 接收通知 URL：修复在通知管理创建后 Notify/Callback 显示为空的问题',
          '总总部/总部/总代（及 ADMIN）在详情中稳定显示已生成的 URL'
        ],
        TH: [
          'URL แจ้งเตือน JPAY ในข้อมูลร้าน: แก้กรณี Notify/Callback ว่างหลังสร้าง NOTI',
          'HQ / ตัวแทนหลัก (และ ADMIN) เห็น URL ที่สร้างแล้วในหน้ารายละเอียดอย่างเสถียร'
        ]
      }
    },
    {
      version: '2.82',
      kind: 'minor',
      date: '2026-08-01',
      items: {
        KO: [
          '가맹점 업체정보: 총본사·본사·총판 전용 「운영기록」 카드 추가(첨부파일 아래)',
          '운영기록 저장 시 작성자(로그인ID)가 업체변경이력에 기록'
        ],
        EN: [
          'Merchant profile: Operation record card for root HQ / HQ / master distributor (below attachments)',
          'Saving the record logs the author (login ID) in company change history'
        ],
        JP: [
          '加盟店業者情報: 総本社・本社・総販専用「運営記録」カードを追加(添付ファイル下)',
          '運営記録保存時に作成者(ログインID)が業者変更履歴に記録'
        ],
        CH: [
          '商户资料：总总部/总部/总代专用「运营记录」卡片（附件下方）',
          '保存运营记录时将作者(登录ID)记入商户变更历史'
        ],
        TH: [
          'ข้อมูลร้าน: บัตรบันทึกการดำเนินงานสำหรับ HQ / ตัวแทนหลัก (ใต้ไฟล์แนบ)',
          'เมื่อบันทึก บันทึกผู้เขียน (login ID) ในประวัติการเปลี่ยนบริษัท'
        ]
      }
    },
    {
      version: '2.81',
      kind: 'minor',
      date: '2026-07-27',
      items: {
        KO: [
          '결제내역: 당월 등 소량 조회 시 COUNT(*)·상태바/금액요약 이중 스캔으로 HTTP 504 나던 문제 추가 완화',
          '한 페이지에 다 들어오면 COUNT 생략, 메타는 최대 1회만 읽어 목록이 먼저 뜨도록 개선'
        ],
        EN: [
          'Payment list: further mitigated HTTP 504 on small month searches (COUNT + double meta scan)',
          'Skip COUNT when all rows fit one page; load status/financial meta at most once'
        ],
        JP: [
          '決済一覧: 当月など少数件での COUNT(*)・状態バー/金額要約の二重スキャンによる HTTP 504 を追加緩和',
          '1ページに収まる場合は COUNT 省略、メタは最大1回のみ読み取り'
        ],
        CH: [
          '支付列表：进一步缓解当月等少量查询因 COUNT(*) 与状态栏/金额汇总双重扫描导致的 HTTP 504',
          '一页装下时跳过 COUNT；状态/金额元数据最多只读一次'
        ],
        TH: [
          'รายการชำระ: ลด HTTP 504 เพิ่มเมื่อค้นหาเดือนปัจจุบันจำนวนน้อย (COUNT + สแกนเมตาซ้ำ)',
          'ข้าม COUNT เมื่อข้อมูลพอในหนึ่งหน้า และโหลดเมตาสถานะ/ยอดเงินได้ไม่เกินครั้งเดียว'
        ]
      }
    },
    {
      version: '2.80',
      kind: 'minor',
      date: '2026-07-27',
      items: {
        KO: [
          '운영관리 리스크 현황: 「내용」·필터구분 라벨을 UI 언어(KO/EN/JP/CH/TH)로 표시',
          '비정상 전화·이메일, 구매자 불일치, 속도제한, JPAY 사후 위험 등 모든 필터 코드 다국어',
          '언어 전환·엑셀 다운로드에도 동일 번역 적용'
        ],
        EN: [
          'Ops Risk dashboard: Description and filter labels follow UI language (KO/EN/JP/CH/TH)',
          'All filter codes multilingual (invalid phone/email, buyer mismatch, velocity, JPAY post-sale, …)',
          'Same translations on language switch and Excel export'
        ],
        JP: [
          '運用管理リスク状況: 「内容」・フィルター区分ラベルをUI言語(KO/EN/JP/CH/TH)で表示',
          '異常電話・メール、購入者不一致、速度制限、JPAY事後リスクなど全フィルターコード多言語',
          '言語切替・Excel出力にも同一翻訳を適用'
        ],
        CH: [
          '运营管理风险看板：「内容」与筛选分类按界面语言(KO/EN/JP/CH/TH)显示',
          '异常电话/邮箱、买家不一致、速度限制、JPAY事后风险等全部筛选码多语言',
          '切换语言与Excel导出使用相同译文'
        ],
        TH: [
          'ภาพรวมความเสี่ยง: คอลัมน์เนื้อหาและประเภทตัวกรองตามภาษา UI (KO/EN/JP/CH/TH)',
          'แปลรหัสตัวกรองทั้งหมด (โทร/อีเมลผิดปกติ, ผู้ซื้อไม่ตรง, ความถี่, JPAY หลังขาย ฯลฯ)',
          'ใช้คำแปลเดียวกันเมื่อเปลี่ยนภาษาและส่งออก Excel'
        ]
      }
    },
    {
      version: '2.79',
      kind: 'minor',
      date: '2026-07-27',
      items: {
        KO: [
          '결제내역 당월 등 소량 조회 시 HTTP 504(게이트웨이 시간 초과) 완화',
          '기간 조건을 COALESCE→paid_at/created_at OR 로 바꿔 인덱스 사용, 소량 건은 상태바·금액요약 재스캔 생략',
          'paid_at·created_at 목록용 인덱스(V238) 추가'
        ],
        EN: [
          'Payment list: mitigated HTTP 504 on small month searches',
          'Date filter uses paid_at/created_at OR (index-friendly); reuse loaded rows for status/summary when few hits',
          'Added list indexes on paid_at/created_at (V238)'
        ],
        JP: [
          '決済一覧: 当月など少数件検索での HTTP 504(ゲートウェイタイムアウト)を緩和',
          '期間条件を COALESCE→paid_at/created_at OR に変更してインデックス利用、少数件は状態バー・金額要約の再スキャン省略',
          'paid_at・created_at 一覧用インデックス(V238)追加'
        ],
        CH: [
          '支付列表：缓解当月等少量查询的 HTTP 504（网关超时）',
          '日期条件改为 paid_at/created_at OR 以利用索引；少量命中时复用已加载行做状态栏/金额汇总',
          '新增 paid_at/created_at 列表索引(V238)'
        ],
        TH: [
          'รายการชำระ: ลด HTTP 504 เมื่อค้นหาเดือนปัจจุบันที่จำนวนน้อย',
          'เงื่อนไขวันที่ใช้ paid_at/created_at OR ให้ใช้ดัชนีได้ และข้ามสแกนซ้ำเมื่อจำนวนน้อย',
          'เพิ่มดัชนีรายการ paid_at/created_at (V238)'
        ]
      }
    },
    {
      version: '2.78',
      kind: 'minor',
      date: '2026-07-24',
      items: {
        KO: [
          '분할 진행관리: 이벤트일시에서 취소일시/납부일시 라벨 제거(날짜·시각 2줄만)',
          '회차상태=취소, 계약상태=파기 로 구분 표시 · 상태값 다국어(data-pg-ui-t)',
          '회차·총회차·진행률·통화 컬럼 축소, 취소사유 컬럼 확대'
        ],
        EN: [
          'Split Progress: removed Paid at/Cancelled at labels from Event time (date/time two lines only)',
          'Installment status=Cancelled, contract status=Voided; status labels multilingual (data-pg-ui-t)',
          'Narrowed installment/total/progress/currency columns; widened cancel reason'
        ],
        JP: [
          '分割進行管理: イベント日時から取消日時/納付日時ラベルを削除(日付・時刻の2行のみ)',
          '回次状態=取消、契約状態=破棄で区分表示 · 状態の多言語(data-pg-ui-t)',
          '回次・総回次・進捗率・通貨列を縮小、取消理由列を拡大'
        ],
        CH: [
          '分期进度：事件时间去掉已付/取消时间标签（仅日期·时间两行）',
          '期次状态=取消、合同状态=作废 · 状态多语言(data-pg-ui-t)',
          '缩小期次/总期/进度/币种列，加宽取消原因列'
        ],
        TH: [
          'ความคืบหน้าแบ่งจ่าย: เอาป้ายเวลาชำระ/ยกเลิกออกจากเวลากิจกรรม (เหลือวันที่/เวลา 2 บรรทัด)',
          'สถานะงวด=ยกเลิก สถานะสัญญา=ยกเลิกแล้ว · แปลสถานะ (data-pg-ui-t)',
          'ย่อคอลัมน์งวด/ทั้งหมด/ความคืบหน้า/สกุลเงิน กว้างเหตุผลยกเลิก'
        ]
      }
    },
    {
      version: '2.77',
      kind: 'minor',
      date: '2026-07-24',
      items: {
        KO: [
          '분할 진행관리: 이벤트일시·취소사유·이메일 컬럼 겹침/깨짐 수정',
          '이벤트일시를 구분(납부/취소)+날짜/시각 2줄로 표시, 시각은 초 단위(소수초 제거)',
          '계약취소는 기존 계약·진행 관리 화면에서 계속 처리(별도 취소관리 메뉴 없음)'
        ],
        EN: [
          'Split Progress: fixed overlapping Event time / Cancel reason / Email columns',
          'Event time shows kind (paid/cancel) + date/time on two lines; seconds only (no fractions)',
          'Contract cancel stays on Contract/Progress screens (no separate cancel menu)'
        ],
        JP: [
          '分割進行管理: イベント日時・取消理由・メール列の重なり/崩れを修正',
          'イベント日時は区分(納付/取消)+日付/時刻の2行表示、秒まで(小数秒なし)',
          '契約取消は従来どおり契約・進行管理画面で処理(別メニューなし)'
        ],
        CH: [
          '分期进度：修复事件时间/取消原因/邮箱列重叠错位',
          '事件时间按类型(已付/取消)+日期/时间两行显示，精确到秒(无小数秒)',
          '合同取消仍在合同/进度管理中处理(无单独取消菜单)'
        ],
        TH: [
          'ความคืบหน้าแบ่งจ่าย: แก้คอลัมน์เวลากิจกรรม/เหตุผลยกเลิก/อีเมลทับกัน',
          'เวลากิจกรรมแสดงประเภท(ชำระ/ยกเลิก)+วันที่/เวลา 2 บรรทัด (ถึงวินาที ไม่มีเศษวินาที)',
          'ยกเลิกสัญญายังทำในหน้าสัญญา/ความคืบหน้า (ไม่มีเมนูยกเลิกแยก)'
        ]
      }
    },
    {
      version: '2.76',
      kind: 'minor',
      date: '2026-07-24',
      items: {
        KO: [
          '총본사·본사·총판 운영 메뉴얼 PDF 표지에 문서 버전(V2.76) 표기',
          '분할 진행관리: 이벤트일시(납부/취소)·취소사유 컬럼 추가, VIEW SETTING 기본 표시',
          '이벤트일시는 납부완료 시 납부일시·회차 취소 시 계약취소일시를 표시'
        ],
        EN: [
          'Stamp document version (V2.76) on Super HQ / HQ / Distributor ops manual PDF covers',
          'Split Progress: Event time (paid/cancel) + cancel reason columns; default on in VIEW SETTING',
          'Event time shows payment time when paid, contract cancel time when cancelled'
        ],
        JP: [
          '総本部・本社・総代理 運営マニュアルPDF表紙に文書版(V2.76)を表示',
          '分割進行管理: イベント日時(納付/取消)・取消理由列を追加、VIEW SETTING既定表示',
          'イベント日時は納付時は納付日時、取消時は契約取消日時'
        ],
        CH: [
          '总本部/总部/总代理运营手册 PDF 封面标注文档版本(V2.76)',
          '分期进度：事件时间(已付/取消)+取消原因列，VIEW SETTING 默认显示',
          '事件时间：已付为付款时间，取消为合同取消时间'
        ],
        TH: [
          'ประทับเวอร์ชันเอกสาร (V2.76) บนปก PDF คู่มือ HQ สูงสุด/HQ/ตัวแทน',
          'ความคืบหน้าแบ่งจ่าย: คอลัมน์เวลากิจกรรม(ชำระ/ยกเลิก)+เหตุผลยกเลิก แสดงใน VIEW SETTING โดยค่าเริ่มต้น',
          'เวลากิจกรรม: ชำระแล้ว=เวลาชำระ ยกเลิก=เวลายกเลิกสัญญา'
        ]
      }
    },
    {
      version: '2.75',
      kind: 'minor',
      date: '2026-07-24',
      items: {
        KO: [
          '분할관리 계약취소: 계약관리·진행관리 행에 [계약취소] 버튼이 나오지 않던 오류 수정',
          '취소 시 사유(선택) 입력·이중 확인 후 미납 회차 중단·기납부 인정',
          '가맹점 계약취소 기본 부여를 사용(Y)으로 맞춤 — 총본사는 항상 취소 가능'
        ],
        EN: [
          'Split-pay contract cancel: fixed missing [Cancel contract] button on Contract/Progress lists',
          'Optional cancel reason + double confirm; unpaid installments stop; paid amounts kept',
          'Merchant cancel default grant set to ON (Y); HQ can always cancel'
        ],
        JP: [
          '分割契約取消: 契約管理・進行管理の行に[契約取消]が出ない不具合を修正',
          '取消時に理由(任意)入力・二重確認後、未納回次停止・納付済みは認定',
          '加盟の契約取消デフォルト付与を使用(Y)に変更 — 総本社は常に取消可能'
        ],
        CH: [
          '分期合同取消：修复合同/进度列表行未显示[取消合同]按钮',
          '取消时可填原因(可选)并二次确认；未付期次停止、已付保留',
          '商户取消默认授予改为启用(Y) — 总部始终可取消'
        ],
        TH: [
          'ยกเลิกสัญญาแบ่งจ่าย: แก้ปุ่ม[ยกเลิกสัญญา]ไม่ขึ้นในรายการสัญญา/ความคืบหน้า',
          'ใส่เหตุผล(ไม่บังคับ)+ยืนยันสองครั้ง งวดค้างหยุด งวดที่ชำระแล้วยังนับ',
          'สิทธิ์ยกเลิกเริ่มต้นร้านเป็นเปิด(Y) — HQ ยกเลิกได้เสมอ'
        ]
      }
    },
    {
      version: '2.74',
      kind: 'minor',
      date: '2026-07-24',
      items: {
        KO: [
          '운영 메뉴얼 갱신: 분할결제 사용자·가맹점 운영·본사/총판 분할·신규가맹 추가 — 상위 직권 저장·DB 즉시 반영 안내',
          '메뉴얼 문서 버전 V2.74 (KO/EN/JA/ZH/TH) PDF·HTML 재생성',
          '가맹은 내 업체정보에서 분할결제 사용여부를 직접 변경할 수 없음을 명시'
        ],
        EN: [
          'Ops manuals updated: split-pay user, merchant ops, HQ/dist split, new-merchant add — HQ force-save persists to DB',
          'Manual doc version V2.74 (KO/EN/JA/ZH/TH) PDF/HTML regenerated',
          'Clarify merchants cannot toggle split-pay enable on My Company Info'
        ],
        JP: [
          '運営マニュアル更新: 分割払いユーザー・加盟運営・本社/総販分割・新規加盟 — 上位の直権保存がDB即反映',
          'マニュアル文書版 V2.74 (KO/EN/JA/ZH/TH) PDF/HTML再生成',
          '加盟は自社情報で分割払い使用可否を変更不可と明記'
        ],
        CH: [
          '运营手册更新：分期用户、商户运营、总部/总代分期、新商户添加 — 上级直权保存立即写入数据库',
          '手册文档版本 V2.74（KO/EN/JA/ZH/TH）重新生成 PDF/HTML',
          '明确商户无法在「我的企业信息」自行更改分期启用'
        ],
        TH: [
          'อัปเดตคู่มือ: ผู้ใช้แบ่งงวด ปฏิบัติการร้าน HQ/ตัวแทน และเพิ่มร้านใหม่ — การบันทึกจากต้นสังกัดลง DB ทันที',
          'เวอร์ชันเอกสารคู่มือ V2.74 (KO/EN/JA/ZH/TH) สร้าง PDF/HTML ใหม่',
          'ระบุว่าร้านเปลี่ยนสถานะเปิดใช้แบ่งงวดเองในข้อมูลร้านไม่ได้'
        ]
      }
    },
    {
      version: '2.73',
      kind: 'minor',
      date: '2026-07-24',
      items: {
        KO: [
          '근본 원인: 관리자 정적 JS(icopay.co.kr/site)가 구버전이라 분할결제 저장 수정이 브라우저에 미반영',
          '가맹 URL 분할결제 전용 저장 API(/api/comp/updateMerchantSplitPay) 추가 — 대용량 업체수정과 분리',
          '업체 저장 직후 분할결제 설정을 전용 API로 재저장하고, 관리자 정적 파일을 함께 배포'
        ],
        EN: [
          'Root cause: admin static JS on icopay.co.kr/site was stale so split-pay save fixes never reached the browser',
          'Added dedicated merchant URL split-pay save API (/api/comp/updateMerchantSplitPay), separate from bulk company update',
          'After company save, re-persist split-pay via dedicated API; deploy admin static files with the JAR'
        ],
        JP: [
          '根本原因: 管理画面の静的JS(icopay.co.kr/site)が旧版のため分割払い保存修正がブラウザに未反映',
          '加盟URL分割払い専用保存API(/api/comp/updateMerchantSplitPay)を追加 — 大容量の業者更新と分離',
          '業者保存直後に分割払い設定を専用APIで再保存し、管理静的ファイルも合わせて配布'
        ],
        CH: [
          '根本原因：管理端静态 JS（icopay.co.kr/site）为旧版，分期保存修复未到达浏览器',
          '新增商户 URL 分期专用保存 API（/api/comp/updateMerchantSplitPay），与大型公司更新分离',
          '公司保存后通过专用 API 再写入分期设置，并同步部署管理端静态文件'
        ],
        TH: [
          'สาเหตุหลัก: JS คงที่ของแอดมินบน icopay.co.kr/site เป็นเวอร์ชันเก่า จึงไม่ได้รับแพตช์บันทึกแบ่งงวด',
          'เพิ่ม API บันทึกแบ่งงวด URL แยก (/api/comp/updateMerchantSplitPay) จากอัปเดตบริษัทขนาดใหญ่',
          'หลังบันทึกบริษัท จะบันทึกแบ่งงวดซ้ำผ่าน API เฉพาะ และ배포ไฟล์ static ของแอดมินพร้อมกัน'
        ]
      }
    },
    {
      version: '2.72',
      kind: 'minor',
      date: '2026-07-24',
      items: {
        KO: [
          '총본사·상위 조직이 가맹 「URL 분할결제」사용여부·계약취소를 저장해도 DB에 반영되지 않던 오류 수정',
          '분할결제 필드는 카드 숨김 여부와 무관하게 저장 요청에 포함(압축 JSON 백업 포함)',
          '업체정보 조회 시 분할결제 회차 UI를 DB 값과 동기화'
        ],
        EN: [
          'Fixed HQ/parent save of merchant URL split-pay enable and contract-cancel not persisting to DB',
          'Split-pay fields are always included on save regardless of card visibility (with compact JSON backup)',
          'Merchant detail load syncs split-pay installment UI with stored values'
        ],
        JP: [
          '総本社・上位組織が加盟の「URL分割払い」使用可否・契約取消を保存してもDBに反映されない不具合を修正',
          'カード非表示でも分割払い項目を保存リクエストに含める(圧縮JSONバックアップ付き)',
          '加盟詳細表示時に分割払い回数UIをDB値と同期'
        ],
        CH: [
          '修复总总部/上级组织保存商户「URL 分期」启用与合同取消后未写入数据库的问题',
          '分期字段无论卡片是否隐藏均纳入保存请求（含压缩 JSON 备份）',
          '商户详情加载时将分期期数 UI 与数据库值同步'
        ],
        TH: [
          'แก้บั๊ก HQ/องค์กรบนบันทึกเปิดใช้แบ่งงวด URL และยกเลิกสัญญาของร้านแล้วไม่ถูกบันทึกใน DB',
          'ฟิลด์แบ่งงวดถูกรวมในคำขอบันทึกเสมอแม้การ์ดถูกซ่อน (พร้อม JSON สำรอง)',
          'โหลดรายละเอียดร้านให้ UI งวดแบ่งจ่ายตรงกับค่าใน DB'
        ]
      }
    },
    {
      version: '2.71',
      kind: 'minor',
      date: '2026-07-24',
      items: {
        KO: [
          '가맹 분할결제 사용 ON 시 분할결제내역·분할관리 메뉴가 본사권한 NONE이어도 표시되도록 보정',
          '가맹점등록 저장 시 URL 분할결제 사용여부·계약취소 필드 누락 방지',
          '가맹 기능 스위치 ON이면 클라이언트·서버 모두 메뉴 권한 최소 DELETE 확보'
        ],
        EN: [
          'When merchant split-pay is ON, Split history/ops menus show even if HQ ACL is NONE',
          'Merchant save always includes URL split-pay enable and contract-cancel fields',
          'Feature switch ON raises menu permission floor to DELETE on client and server'
        ],
        JP: [
          '加盟の分割払いON時、本社権限がNONEでも分割履歴・分割管理メニューを表示',
          '加盟登録保存時にURL分割払いの使用可否・契約取消フィールド欠落を防止',
          '機能スイッチON時はクライアント・サーバ双方でメニュー権限を最低DELETEに確保'
        ],
        CH: [
          '商户分期开启时，即使总部权限为 NONE 也显示分期明细/分期管理菜单',
          '商户登记保存时避免遗漏 URL 分期启用与合同取消字段',
          '功能开关开启时客户端与服务器均将菜单权限提升至至少 DELETE'
        ],
        TH: [
          'เมื่อเปิดแบ่งงวดของร้านค้า เมนูประวัติ/จัดการแบ่งงวดจะแสดงแม้สิทธิ์ HQ เป็น NONE',
          'บันทึกทะเบียนร้านค้าไม่ให้ตกหล่นฟิลด์เปิดใช้แบ่งงวดและยกเลิกสัญญา',
          'เมื่อสวิตช์ฟีเจอร์เปิด ฝั่งไคลเอนต์และเซิร์ฟเวอร์ยกสิทธิ์เมนูอย่างน้อย DELETE'
        ]
      }
    },
    {
      version: '2.70',
      kind: 'minor',
      date: '2026-07-24',
      items: {
        KO: [
          '분할 계약취소: 총본사는 항상 취소 가능(권한 플래그 누락 보정), 본사·총판은 결제 라우팅「본사·총판 권한」사용 시',
          '본사정책 위치 안내: 결제·URL → 결제 라우팅 → URL 분할결제 계약취소',
          '가맹 메뉴 게이트: URL/챗봇/분할/구독 결제내역은 가맹점등록 기능 미사용이면 접근권한과 무관하게 숨김'
        ],
        EN: [
          'Split contract cancel: headquarters always can cancel; regional/distributor when routing policy org permission is ON',
          'HQ policy location: Payments & URL → Payment routing → URL split-pay contract cancel',
          'Merchant menu gate: URL/chatbot/split/subscription history hidden if merchant registration feature is OFF (ignores page ACL)'
        ],
        JP: [
          '分割契約取消: 総本社は常に取消可、本社・総販は決済ルーティングの権限ON時',
          '本社ポリシー位置: 決済・URL → 決済ルーティング → URL分割払い契約取消',
          '加盟メニュー制御: URL/チャットボット/分割/定期履歴は加盟登録が未使用なら権限と無関係に非表示'
        ],
        CH: [
          '分期合同取消：总总部始终可取消；总部/总代在支付路由权限开启时可用',
          '总部政策位置：支付与 URL → 支付路由 → URL 分期合同取消',
          '商户菜单门控：URL/聊天机器人/分期/订阅明细在商户登记功能关闭时隐藏（无视页面权限）'
        ],
        TH: [
          'ยกเลิกสัญญาแบ่งจ่าย: HQ สูงสุดยกเลิกได้เสมอ; ภูมิภาค/ตัวแทนเมื่อเปิดสิทธิ์ใน Payment routing',
          'ตำแหน่งนโยบาย HQ: ชำระเงินและ URL → Payment routing → ยกเลิกสัญญาแบ่งจ่าย URL',
          'เกตเมนูร้าน: ประวัติ URL/แชทบอท/แบ่งงวด/สมาชิกซ่อนเมื่อฟีเจอร์ในลงทะเบียนร้านปิด (ไม่สน ACL)'
        ]
      }
    },
    {
      version: '2.69',
      kind: 'minor',
      date: '2026-07-24',
      items: {
        KO: [
          '분할결제 계약취소: 미납 회차 중단·기납부 인정(환불 없음)·결제내역 처리사유 기록',
          '본사정책 URL결제: 가맹 기본 부여·본사·총판 권한 / 가맹점등록 URL 분할결제: 본사설정 따름·사용·미사용',
          '취소 UI: 분할관리 계약관리·진행관리 (총본사 항상, 본사·총판·가맹은 권한 설정)'
        ],
        EN: [
          'Split-pay contract cancel: stop unpaid installments; keep paid as success (no auto-refund); annotate payment outcome reason',
          'HQ URL policy: merchant default grant + HQ/distributor permission; merchant registration FOLLOW_HQ/Y/N',
          'Cancel UI: Split mgmt Contract/Progress (HQ always; regional/dist/merchant by policy)'
        ],
        JP: [
          '分割払い契約取消: 未納停止・納付済みは成功金額として認定(自動返金なし)・決済明細に処理事由を記録',
          '本社URL決済: 加盟デフォルト付与・本社・総販権限 / 加盟登録: 本社設定に従う・使用・未使用',
          '取消UI: 分割管理の契約管理・進行管理（総本社は常時、本社・総販・加盟は権限設定）'
        ],
        CH: [
          '分期合同取消：停止未付期次、已付按成功金额保留（无自动退款）、支付明细写入处理事由',
          '总部 URL 政策：商户默认授予 + 总部/总代权限；商户登记 FOLLOW_HQ/使用/未使用',
          '取消界面：分期管理-合同管理/进度管理（总总部始终可用；总部/总代/商户按权限）'
        ],
        TH: [
          'ยกเลิกสัญญาแบ่งจ่าย: หยุดงวดค้างชำระ ยอดที่ชำระแล้วยังถือสำเร็จ (ไม่คืนเงินอัตโนมัติ) บันทึกเหตุผลในรายการชำระ',
          'นโยบาย HQ URL: สิทธิ์เริ่มต้นร้าน + สิทธิ์ HQ/ตัวแทน; ลงทะเบียนร้าน FOLLOW_HQ/ใช้/ไม่ใช้',
          'UI ยกเลิก: จัดการแบ่งงวด จัดการสัญญา/ความคืบหน้า (HQ สูงสุดใช้ได้เสมอ ตามสิทธิ์)'
        ]
      }
    },
    {
      version: '2.68',
      kind: 'minor',
      date: '2026-07-23',
      items: {
        KO: [
          '리스크 트리거 발동 소개 안내: 5개 언어 PDF가 동일(일본어) 파일이던 오류 수정 — KO/EN/JP/CH/TH 정식 문서로 교체',
          '운영 메뉴얼 목록 V배지: 플랫폼 라이브 일괄 표시 → 각 PDF 문서 버전과 동일하게 노출(URL·분할·구독=V2.66 등)'
        ],
        EN: [
          'Risk Trigger Introduction: fixed all five language PDFs being the same (Japanese) file — replaced with proper KO/EN/JP/CH/TH docs',
          'Ops manuals list V badge: no longer one live version for all — each row shows that PDF’s document version (URL/Split/Subscribe=V2.66, etc.)'
        ],
        JP: [
          'リスクトリガー発火案内: 5言語PDFが同一(日本語)だった不具合を修正 — 正式KO/EN/JP/CH/THに差し替え',
          '運営マニュアル一覧のV: ライブ一括表示をやめ、各PDFの文書版を表示(URL・分割・定期=V2.66等)'
        ],
        CH: [
          '风险触发介绍：修复五语 PDF 实为同一日文文件 — 已替换为正式 KO/EN/JP/CH/TH',
          '运营手册列表 V 标记：不再统一显示线上版本 — 与各 PDF 文档版本一致（URL/分期/订阅=V2.66 等）'
        ],
        TH: [
          'แนะนำทริกเกอร์ความเสี่ยง: แก้ PDF 5 ภาษาเป็นไฟล์เดียว (ญี่ปุ่น) — เปลี่ยนเป็นเอกสารจริง KO/EN/JP/CH/TH',
          'ป้าย V ในรายการคู่มือ: ไม่ใช้ไลฟ์เดียวกันทั้งรายการ — แสดงเวอร์ชันใน PDF (URL/แบ่งจ่าย/สมาชิก=V2.66 เป็นต้น)'
        ]
      }
    },
    {
      version: '2.67',
      kind: 'minor',
      date: '2026-07-23',
      items: {
        KO: [
          '가맹점 운영 메뉴얼: PDF가 V2.53에 고착되어 라이브와 어긋나던 문제 수정 → 플랫폼 라이브 버전(V2.67) 동기화',
          '챗봇결제 가맹점 메뉴얼과 동일 디자인(커버·권한표·STEP·FAQ)·5개국어 HTML/PDF 재생성'
        ],
        EN: [
          'Merchant Ops manual: fixed PDF stuck at V2.53 (out of sync with live) → now tracks platform live V2.67',
          'Same design as Chatbot Merchant Manual (cover, permission table, STEPs, FAQ) · 5-language HTML/PDF rebuilt'
        ],
        JP: [
          '加盟店運営マニュアル: PDFがV2.53のままライブと不一致だった問題を修正 → ライブV2.67に同期',
          'チャットボット加盟店マニュアルと同一デザイン・5言語HTML/PDF再生成'
        ],
        CH: [
          '商户运营手册：修复 PDF 停在 V2.53 与线上不一致 → 同步平台线上 V2.67',
          '与聊天机器人支付商户手册同一设计 · 五语 HTML/PDF 重建'
        ],
        TH: [
          'คู่มือปฏิบัติการร้าน: แก้ PDF ค้างที่ V2.53 ไม่ตรงไลฟ์ → ซิงก์ไลฟ์ V2.67',
          'ดีไซน์เดียวกับคู่มือร้านแชทบอท · สร้าง HTML/PDF 5 ภาษาใหม่'
        ]
      }
    },
    {
      version: '2.66',
      kind: 'minor',
      date: '2026-07-23',
      items: {
        KO: [
          '가맹점 사용자 메뉴얼(URL·분할·구독): 챗봇결제 가맹점 메뉴얼과 동일 디자인 패턴으로 전면 재작성(커버·권한표·STEP·FAQ)',
          '권한 요약 배지·흐름도·안내박스·5개국어 HTML/PDF — 이후 가맹점 사용자 메뉴얼 기본 디자인으로 고정'
        ],
        EN: [
          'Merchant user manuals (URL/Split/Subscription): fully rebuilt to match Chatbot Merchant Manual design (cover, permission table, STEPs, FAQ)',
          'Permission badges, flows, callout boxes · 5-language HTML/PDF — fixed as the default merchant-user manual pattern'
        ],
        JP: [
          '加盟店ユーザーマニュアル(URL・分割・定期): チャットボット決済加盟店マニュアルと同一デザインに全面再作成',
          '権限サマリー・STEP・FAQ・5言語HTML/PDF — 以降の標準デザインとして固定'
        ],
        CH: [
          '商户用户手册（URL/分期/订阅）：按聊天机器人支付商户手册同一设计全面重做（封面、权限表、STEP、FAQ）',
          '权限徽章·流程·提示框 · 五语 HTML/PDF — 固定为后续默认设计'
        ],
        TH: [
          'คู่มือผู้ใช้ร้าน (URL/แบ่งจ่าย/สมาชิก): สร้างใหม่ให้ตรงดีไซน์คู่มือร้านแชทบอท (ปก ตารางสิทธิ์ STEP FAQ)',
          'แบดจ์สิทธิ์ โฟลว์ กล่องคำแนะนำ · HTML/PDF 5 ภาษา — ใช้เป็นแพทเทิร์นมาตรฐานต่อไป'
        ]
      }
    },
    {
      version: '2.65',
      kind: 'minor',
      date: '2026-07-23',
      items: {
        KO: [
          '브라우저 탭 파비콘: URL 결제창·운영 매뉴얼(blob) 창이 총본사 브랜드 「파비콘 이미지」와 자동 연동',
          '총본사 파비콘이 없을 때만 URL결제 폼 전용 업로드를 폴백으로 사용 · 안내 문구 5개국어'
        ],
        EN: [
          'Browser tab favicon: URL payment and ops manual (blob) windows auto-link to headquarters brand Favicon',
          'URL-pay form upload is fallback only when HQ favicon is empty · 5-language help copy'
        ],
        JP: [
          'ブラウザタブのファビコン: URL決済・運営マニュアル(blob)画面が総本社ブランドのファビコンと自動連動',
          '総本社ファビコンが無い場合のみURL決済フォーム用アップロードをフォールバック · 案内文5言語'
        ],
        CH: [
          '浏览器标签图标：URL 支付与运营手册（blob）窗口自动连动总公司品牌网站图标',
          '仅当总公司图标为空时使用 URL 支付表单上传作为回退 · 五语说明'
        ],
        TH: [
          'ไอคอนแท็บเบราว์เซอร์: หน้าต่างชำระ URL และคู่มือปฏิบัติการ (blob) เชื่อมกับ Favicon แบรนด์สำนักงานใหญ่โดยอัตโนมัติ',
          'อัปโหลดฟอร์ม URL เป็นทางสำรองเมื่อไม่มีไอคอน HQ · คำอธิบาย 5 ภาษา'
        ]
      }
    },
    {
      version: '2.64',
      kind: 'minor',
      date: '2026-07-23',
      items: {
        KO: [
          '가맹점 사용자 메뉴얼(URL·분할·구독): 가맹점 운영 메뉴얼과 동일 표지·폰트·목차·본문 구성으로 재작성',
          '메뉴 경로·절차·주의·체크리스트 등 운영 메뉴얼과 같은 안내 톤·5개국어 PDF/HTML'
        ],
        EN: [
          'Merchant user manuals (URL/Split/Subscription): rebuilt to match Merchant Ops manual cover, fonts, TOC, body layout',
          'Same guidance tone (menu path / steps / notes / checklist) · 5-language PDF/HTML'
        ],
        JP: [
          '加盟店ユーザーマニュアル(URL・分割・定期): 加盟店運営マニュアルと同一の表紙・フォント・目次・本文構成に再作成',
          'メニュー経路・手順・注意・チェックリスト等、同トーンの5言語PDF/HTML'
        ],
        CH: [
          '商户用户手册（URL/分期/订阅）：按商户运营手册同一封面、字体、目录、正文结构重做',
          '菜单路径/步骤/注意/清单等同语气 · 五语 PDF/HTML'
        ],
        TH: [
          'คู่มือผู้ใช้ร้าน (URL/แบ่งจ่าย/สมาชิก): สร้างใหม่ให้ตรงปก ฟอนต์ สารบัญ เนื้อหากับคู่มือปฏิบัติการร้าน',
          'โทนเดียวกัน (เส้นทางเมนู/ขั้นตอน/ข้อควรระวัง/เช็คลิสต์) · PDF/HTML 5 ภาษา'
        ]
      }
    },
    {
      version: '2.63',
      kind: 'minor',
      date: '2026-07-23',
      items: {
        KO: [
          '가맹점 사용자 메뉴얼 PDF: 한글·일·중·태 글자가 ??로 깨지던 문제 수정(CJK 폰트 임베딩)',
          'URL결제·분할결제·구독결제 사용자 메뉴얼 5개국어 PDF 재생성'
        ],
        EN: [
          'Merchant user manual PDFs: fixed KO/JA/ZH/TH showing as ?? (proper CJK font embedding)',
          'Regenerated URL / Split / Subscription user manuals in 5 languages'
        ],
        JP: [
          '加盟店ユーザーマニュアルPDF: 韓日中タイ文字が??になる問題を修正(CJKフォント埋め込み)',
          'URL・分割・定期決済ユーザーマニュアルを5言語で再生成'
        ],
        CH: [
          '商户用户手册 PDF：修复韩/日/中/泰文显示为 ??（正确嵌入 CJK 字体）',
          '重新生成 URL/分期/订阅支付用户手册五语 PDF'
        ],
        TH: [
          'PDF คู่มือผู้ใช้ร้าน: แก้ตัวอักษร KO/JA/ZH/TH เป็น ?? (ฝังฟอนต์ CJK)',
          'สร้างใหม่คู่มือผู้ใช้ชำระ URL/แบ่งจ่าย/สมาชิก 5 ภาษา'
        ]
      }
    },
    {
      version: '2.62',
      kind: 'minor',
      date: '2026-07-23',
      items: {
        KO: [
          '가맹 API 출시 탭명: ①②③ 숫자 제거(공통설정·가맹 등록·키·문서)',
          '운영 메뉴얼(가맹점용): URL결제·분할결제·구독결제 사용자 메뉴얼 추가(연동 스펙 아님, 직원용 이용 안내)'
        ],
        EN: [
          'Merchant API launch tabs: removed ①②③ prefixes (Common / Register / Keys & docs)',
          'Ops manuals (merchant): added URL / Split / Subscription user manuals (staff how-to, not API specs)'
        ],
        JP: [
          '加盟店API公開タブ: ①②③番号を削除(共通設定・加盟店登録・キー・文書)',
          '運営マニュアル(加盟店向け): URL・分割・定期決済のユーザーマニュアルを追加(連携仕様ではなく利用案内)'
        ],
        CH: [
          '商户 API 发布标签：去掉 ①②③ 编号（通用设置·注册商户·密钥与文档）',
          '运营手册（商户）：新增 URL/分期/订阅支付用户手册（员工使用说明，非对接规格）'
        ],
        TH: [
          'แท็บเปิดใช้ Merchant API: ตัดเลข ①②③ (ตั้งค่าทั่วไป·ลงทะเบียนร้าน·คีย์และเอกสาร)',
          'คู่มือปฏิบัติการ (ร้าน): เพิ่มคู่มือผู้ใช้ชำระ URL/แบ่งจ่าย/สมาชิก (วิธีใช้ ไม่ใช่สเปก API)'
        ]
      }
    },
    {
      version: '2.61',
      kind: 'minor',
      date: '2026-07-23',
      items: {
        KO: [
          '노티관리: 가맹·전산·개발 노티 사용 체크 라벨이 테마(흰글자 상속)로 안 보이던 문제 수정',
          '본문(content-inner)은 흰 배경이므로 DARK 등 테마에서도 본문 글자색을 어둡게 고정'
        ],
        EN: [
          'NOTI management: fixed invisible merchant/ledger/dev NOTI checkbox labels under org themes',
          'Force dark body text on white content-inner even when DARK theme inherits white text'
        ],
        JP: [
          'ノティ管理: テーマにより加盟・電算・開発ノティ使用ラベルが見えない問題を修正',
          '白いcontent-innerではDARK等でも本文文字色を暗色に固定'
        ],
        CH: [
          'NOTI 管理：修复主题下商户/账务/开发 NOTI 勾选标签不可见',
          '白色正文区域在 DARK 等主题下强制深色文字'
        ],
        TH: [
          'จัดการ NOTI: แก้ป้ายกาช่องใช้ NOTI ร้าน/บัญชี/dev หายในธีม',
          'บังคับตัวอักษรเข้มบนพื้นขาวแม้ธีม DARK สืบทอดสีขาว'
        ]
      }
    },
    {
      version: '2.60',
      kind: 'minor',
      date: '2026-07-23',
      items: {
        KO: [
          '노티관리: SUPERVISOR 전용 접근 복원(조직 권한과 무관, SUPERVISOR·총본사 ADMIN만 사용)',
          '접근·권한·사용자 매트릭스: 권한값별 칸/행 색상(본사권한과 동일 팔레트)',
          'SUPERVISOR 전용 메뉴는 삭제(SUPERVISOR) 표기·보라색으로 구분'
        ],
        EN: [
          'NOTI management: restored SUPERVISOR-only access (org grant alone is not enough)',
          'Access/user matrices: cell/row colors by permission (same palette as HQ rights)',
          'SUPERVISOR-only menus show Delete (SUPERVISOR) with purple styling'
        ],
        JP: [
          'ノティ管理: SUPERVISOR専用アクセスを復元(組織権限だけでは不可)',
          'アクセス・ユーザーマトリクス: 権限値ごとのセル/行色(本社権限と同パレット)',
          'SUPERVISOR専用メニューは削除(SUPERVISOR)表示・紫色で区別'
        ],
        CH: [
          'NOTI 管理：恢复仅 SUPERVISOR 可访问（仅有组织权限不足）',
          '访问/用户矩阵：按权限值着色（与总部权限同色板）',
          'SUPERVISOR 专用菜单显示删除(SUPERVISOR)并用紫色区分'
        ],
        TH: [
          'จัดการ NOTI: คืนสิทธิ์เฉพาะ SUPERVISOR (สิทธิ์องค์กรอย่างเดียวไม่พอ)',
          'เมทริกซ์สิทธิ์/ผู้ใช้: แถบสีตามค่าสิทธิ์ (ชุดสีเดียวกับสิทธิ์ HQ)',
          'เมนูเฉพาะ SUPERVISOR แสดง ลบ(SUPERVISOR) และสีม่วง'
        ]
      }
    },
    {
      version: '2.59',
      kind: 'minor',
      date: '2026-07-23',
      items: {
        KO: [
          '노티관리: SUPERVISOR 전용 강제 해제 — 본사 접근·권한(삭제/수정 등)에 따라 총판·본사도 활성화',
          '출시 가이드: 가이드 권한만 있어도 본문·서브패널 표시(V2.58)'
        ],
        EN: [
          'NOTI management: removed SUPERVISOR-only override — follows HQ access rights (e.g. Master Dist DELETE)',
          'Launch Guide: parent permission opens guide body and sub-panels (V2.58)'
        ],
        JP: [
          'ノティ管理: SUPERVISOR専用強制を解除 — 本社アクセス権限に従い総代理店等も有効化',
          '公開ガイド: ガイド権限のみでも本文・サブパネル表示(V2.58)'
        ],
        CH: [
          'NOTI 管理：取消仅 SUPERVISOR 可用的强制限制 — 按总部访问权限对总代理等生效',
          '发布指南：仅有指南权限也可打开正文与子面板（V2.58）'
        ],
        TH: [
          'จัดการ NOTI: ยกเลิกบังคับเฉพาะ SUPERVISOR — ใช้ตามสิทธิ์ HQ (เช่น ตัวแทนใหญ่ DELETE)',
          'คู่มือเปิดตัว: มีสิทธิ์คู่มืออย่างเดียวก็เปิดเนื้อหา/แผงย่อยได้ (V2.58)'
        ]
      }
    },
    {
      version: '2.58',
      kind: 'minor',
      date: '2026-07-23',
      items: {
        KO: [
          '출시 가이드 권한만 부여해도 가이드 본문·내부 서브패널이 열리도록 수정(빈 “탭 없음” 메시지 해소)'
        ],
        EN: [
          'Launch Guide permission alone opens guide body and inner sub-panels (fixes empty “no tabs” message)'
        ],
        JP: [
          '公開ガイド権限のみでもガイド本文・内部サブパネルが開くよう修正(空の「タブなし」表示を解消)'
        ],
        CH: [
          '仅授予发布指南权限即可打开指南正文与内部子面板（修复空白“无标签”提示）'
        ],
        TH: [
          'ให้สิทธิ์คู่มือเปิดตัวอย่างเดียวก็เปิดเนื้อหา/แผงย่อยได้ (แก้ข้อความว่าง “ไม่มีแท็บ”)'
        ]
      }
    },
    {
      version: '2.57',
      kind: 'minor',
      date: '2026-07-23',
      items: {
        KO: [
          '접근·권한: 허브(가맹 API 출시 등) 탭을 조직별 권한에 맞게만 노출·전환',
          '형제 메뉴 URL끼리 권한이 섞이던 별칭 로직 제거(접근불가 누수 수정)',
          '출시 가이드 내부 서브패널(체크리스트·진행안 등)도 동일하게 권한 필터'
        ],
        EN: [
          'Access rights: hub tabs (Merchant API release, etc.) show/switch only by org page permission',
          'Removed sibling-menu permission alias bleed (NONE no longer inherits DELETE)',
          'Launch guide sub-panels (checklist, plans, etc.) filtered by the same rights'
        ],
        JP: [
          'アクセス権限: ハブ(加盟API公開など)のタブを組織権限どおりのみ表示・切替',
          '兄弟メニュー間の権限エイリアス混入を除去(アクセス不可の漏れ修正)',
          '公開ガイド内サブパネル(チェックリスト等)も同一権限でフィルタ'
        ],
        CH: [
          '访问权限：枢纽标签（商户 API 发布等）仅按组织权限显示/切换',
          '移除兄弟菜单权限别名串扰（不可访问不再继承删除权限）',
          '发布指南内子面板（检查清单等）同样按权限过滤'
        ],
        TH: [
          'สิทธิ์เข้าถึง: แท็บฮับ (เปิดตัว API ร้านค้า ฯลฯ) แสดง/สลับตามสิทธิ์องค์กรเท่านั้น',
          'ลบการปนสิทธิ์ระหว่างเมนูพี่น้อง (NONE ไม่รับ DELETE อีกต่อไป)',
          'แผงย่อยในคู่มือเปิดตัว (เช็คลิสต์ ฯลฯ) กรองด้วยสิทธิ์เดียวกัน'
        ]
      }
    },
    {
      version: '2.56',
      kind: 'minor',
      date: '2026-07-23',
      items: {
        KO: [
          '분할결제 안내 메일 제목: 템플릿 미설정 시 SAMPLE-CONTRACT 대신 실제 계약번호·회차({{contractNo}}·{{installmentNo}}) 사용'
        ],
        EN: [
          'Split-pay reminder subject: use real {{contractNo}}·{{installmentNo}} when phase subject template is empty (no SAMPLE-CONTRACT)'
        ],
        JP: [
          '分割払い案内メール件名: テンプレ未設定時も SAMPLE-CONTRACT ではなく実契約番号・回数を使用'
        ],
        CH: [
          '分期付款提醒邮件标题：未配置模板时使用真实合同号·期数，不再出现 SAMPLE-CONTRACT'
        ],
        TH: [
          'หัวข้ออีเมลแจ้งแบ่งงวด: ใช้เลขสัญญา/งวดจริงเมื่อไม่มีเทมเพลต (ไม่ใช้ SAMPLE-CONTRACT)'
        ]
      }
    },
    {
      version: '2.55',
      kind: 'minor',
      date: '2026-07-23',
      items: {
        KO: [
          '업체등록·업체정보: 「기타」→「영업정보 / 기타」(온라인·오프라인·기타 드롭다운, 온라인/오프라인 상세 필수)',
          '업체전화·이메일 필수 입력',
          '고객 거래명세서 이메일: 가맹점명 아래 「국가번호·전화 / 이메일」 표시'
        ],
        EN: [
          'Company reg/info: “Other” → “Sales info / Other” (Online/Offline/Other; detail required for Online/Offline)',
          'Company phone and email required',
          'Customer receipt email: show dial·phone / email under merchant name'
        ],
        JP: [
          '業者登録・業者情報:「その他」→「営業情報 / その他」(オンライン・オフライン・その他、詳細はオン/オフ必須)',
          '店舗電話・メール必須',
          '顧客取引明細メール: 加盟店名の下に「国番号・電話 / メール」表示'
        ],
        CH: [
          '商户注册/信息：「其他」→「营业信息 / 其他」（线上/线下/其他；线上线下须填明细）',
          '公司电话与邮箱必填',
          '客户交易明细邮件：商户名下方显示「国家区号·电话 / 邮箱」'
        ],
        TH: [
          'ลงทะเบียน/ข้อมูลร้าน: 「อื่นๆ」→「ข้อมูลธุรกิจ / อื่นๆ」 (ออนไลน์/ออฟไลน์/อื่นๆ รายละเอียดบังคับเมื่อออนไลน์/ออฟไลน์)',
          'โทรศัพท์ร้านและอีเมลเป็นค่าบังคับ',
          'อีเมลใบเสร็จลูกค้า: แสดง รหัสประเทศ·โทร / อีเมล ใต้ชื่อร้าน'
        ]
      }
    },
    {
      version: '2.54',
      kind: 'minor',
      date: '2026-07-22',
      items: {
        KO: [
          '운영 메뉴얼 문서언어 선택 순서·표기를 관리자 UI와 동일하게 통일(JP → KR → EN → CH → TH)'
        ],
        EN: [
          'Ops manuals document-language chips match admin UI order/labels (JP → KR → EN → CH → TH)'
        ],
        JP: [
          '運営マニュアルの文書言語選択を管理UIと同じ順・表記に統一(JP → KR → EN → CH → TH)'
        ],
        CH: [
          '运营手册文档语言选择顺序与标签与管理端 UI 一致（JP → KR → EN → CH → TH）'
        ],
        TH: [
          'ลำดับ/ป้ายภาษาเอกสารคู่มือให้ตรงกับ UI แอดมิน (JP → KR → EN → CH → TH)'
        ]
      }
    },
    {
      version: '2.53',
      kind: 'minor',
      date: '2026-07-22',
      items: {
        KO: [
          '운영 메뉴얼: 메뉴명 통일(운영매뉴얼 → 운영 메뉴얼), 목록·브레드크럼·다국어 동기화',
          '모든 매뉴얼 PDF 통일(가맹점 운영 메뉴얼 HTML → PDF, KO/EN/JP/CH/TH)',
          '새 창 헤더 로고: PDF 표지와 동일한 「on the line」 PNG(흰 바탕)만 사용'
        ],
        EN: [
          'Ops manuals: unify menu name (Ops manuals), sync list/breadcrumb/i18n',
          'All manuals as PDF (merchant ops HTML → PDF, KO/EN/JP/CH/TH)',
          'New-window header logo: same PDF-cover “on the line” PNG (white plate)'
        ],
        JP: [
          '運営マニュアル: メニュー名統一、一覧・パンくず・多言語同期',
          '全マニュアルをPDFに統一(加盟店運営HTML→PDF、KO/EN/JP/CH/TH)',
          '新窓ヘッダーロゴ: PDF表紙と同じ「on the line」PNG(白プレート)のみ'
        ],
        CH: [
          '运营手册：菜单名统一、列表/面包屑/多语言同步',
          '全部手册统一为 PDF（商户运营 HTML→PDF，KO/EN/JP/CH/TH）',
          '新窗口页眉 Logo：仅使用与 PDF 封面相同的「on the line」PNG（白底）'
        ],
        TH: [
          'คู่มือปฏิบัติการ: ชื่อเมนูให้ตรงกัน ซิงก์รายการ/breadcrumb/หลายภาษา',
          'คู่มือทั้งหมดเป็น PDF (คู่มือร้าน HTML→PDF, KO/EN/JP/CH/TH)',
          'โลโก้หัวหน้าต่างใหม่: PNG 「on the line」เดียวกับปก PDF (พื้นขาว)'
        ]
      }
    },
    {
      version: '2.52',
      kind: 'minor',
      date: '2026-07-22',
      items: {
        KO: [
          '운영매뉴얼 화면: JS 문법 오류로 「운영매뉴얼을 불러올 수 없습니다」만 나오던 문제 수정(목록·다국어·가맹점 운영 매뉴얼 정상 표시)'
        ],
        EN: [
          'Ops manuals screen: fix JS syntax error that showed only “Could not load ops manuals” (list, i18n, merchant ops manual restored)'
        ],
        JP: [
          '運営マニュアル画面: JS構文エラーで「読み込めません」のみ表示されていた不具合を修正(一覧・多言語・加盟店マニュアル復旧)'
        ],
        CH: [
          '运营手册画面：修复导致仅显示“无法加载运营手册”的 JS 语法错误（列表、多语言、商户手册恢复）'
        ],
        TH: [
          'หน้าคู่มือ: แก้ข้อผิดพลาด syntax JS ที่ทำให้ขึ้นข้อความโหลดไม่ได้เท่านั้น (รายการ หลายภาษา คู่มือร้านค้ากลับมา)'
        ]
      }
    },
    {
      version: '2.51',
      kind: 'minor',
      date: '2026-07-22',
      items: {
        KO: [
          '가맹점 운영 매뉴얼 추가(KO/EN/JP/CH/TH): 권한 화면 기준 — 업체정보·결제 URL 복사, 결제내역, 수수료·정산, API·챗봇, 일상 체크리스트',
          '운영매뉴얼 목록에서 가맹점용 HTML 매뉴얼을 새 창으로 열람·인쇄/PDF 저장'
        ],
        EN: [
          'Added Merchant Operations Manual (KO/EN/JP/CH/TH): permission screens — company info & payment URL copy, payment list, fees/settlement, API/chatbot, daily checklist',
          'Open the merchant HTML manual from Ops manuals in a new window (print / Save as PDF)'
        ],
        JP: [
          '加盟店運営マニュアル追加(KO/EN/JP/CH/TH): 権限画面 — 業者情報・決済URLコピー、決済一覧、手数料・精算、API・ボット、日常チェック',
          '運営マニュアル一覧から加盟向けHTMLを新窓で閲覧・印刷/PDF保存'
        ],
        CH: [
          '新增商户运营手册(KO/EN/JP/CH/TH)：按权限画面 — 企业信息与支付 URL 复制、支付列表、手续费/结算、API/机器人、日常清单',
          '运营手册列表中可新窗口打开商户 HTML 手册（打印/另存 PDF）'
        ],
        TH: [
          'เพิ่มคู่มือปฏิบัติการร้านค้า (KO/EN/JP/CH/TH): ตามหน้าจอสิทธิ์ — ข้อมูลบริษัทและคัดลอก URL ชำระ รายการชำระ ค่าธรรมเนียม/ชำระผล API/แชทบอท เช็คลิสต์',
          'เปิดคู่มือ HTML ของร้านจากเมนูคู่มือในหน้าต่างใหม่ (พิมพ์/บันทึก PDF)'
        ]
      }
    },
    {
      version: '2.50',
      kind: 'minor',
      date: '2026-07-22',
      items: {
        KO: [
          '운영매뉴얼 새 창 로고: 사이드바용 작은 아이콘 대신 PDF 표지와 동일한 「on the line」형 전체 브랜드 마크 표시',
          '로고 이미지에 브랜드명이 포함되면 상호명(OTL HQ 등) 중복 표기 제거'
        ],
        EN: [
          'Ops manual window logo: show full PDF-cover brand mark (not the small sidebar icon)',
          'When the logo image includes the brand name, omit duplicate company-name text'
        ],
        JP: [
          '運営マニュアル新窓ロゴ: サイドバー用の小さいアイコンではなくPDF表紙と同じフルブランドマークを表示',
          'ロゴ画像にブランド名が含まれる場合は社名の重複表示をやめる'
        ],
        CH: [
          '运营手册窗口 Logo：改用与 PDF 封面相同的完整品牌标识，而非侧栏小图标',
          'Logo 图已含品牌名时不再重复显示公司名'
        ],
        TH: [
          'โลโก้หน้าต่างคู่มือ: ใช้เครื่องหมายแบรนด์แบบปก PDF ไม่ใช่ไอคอนแถบข้างขนาดเล็ก',
          'ถ้าโลโก้มีชื่อแบรนด์แล้ว จะไม่ซ้ำชื่อบริษัท'
        ]
      }
    },
    {
      version: '2.49',
      kind: 'minor',
      date: '2026-07-22',
      items: {
        KO: [
          '운영매뉴얼: 한 장짜리 HTML 스텁 제거 → 정식 V3 PDF(총본사·본사·총판·리스크·챗봇가맹) 연동',
          '새 창 좌측 상단에 총본사 로고·업체정보 표시(예제 매뉴얼과 동일 레이아웃) · 언어별 PDF'
        ],
        EN: [
          'Ops manuals: replace one-page HTML stubs with formal V3 PDFs (MHQ, HQ, Distributor, Risk, Chatbot merchant)',
          'New window shows HQ logo and company info top-left (same layout as sample manuals) · per-language PDF'
        ],
        JP: [
          '運営マニュアル: 1枚HTMLスタブを廃止し正式V3 PDF(総本部・本社・総代理・リスク・チャットボット加盟)を連携',
          '新窓の左上に総本部ロゴ・会社情報を表示(サンプルと同じレイアウト) · 言語別PDF'
        ],
        CH: [
          '运营手册：移除单页 HTML 草稿，接入正式 V3 PDF（总本部、总部、总代理、风险、聊天机器人商户）',
          '新窗口左上显示总本部 Logo 与公司信息（与示例手册相同）· 按语言 PDF'
        ],
        TH: [
          'คู่มือปฏิบัติการ: เลิกใช้ HTML หน้าเดียว — เชื่อม PDF V3 จริง (MHQ, HQ, ตัวแทน, ความเสี่ยง, chatbot ร้านค้า)',
          'หน้าต่างใหม่แสดงโลโก้/ข้อมูลสำนักงานใหญ่ซ้ายบน (แบบตัวอย่าง) · PDF ตามภาษา'
        ]
      }
    },
    {
      version: '2.48',
      kind: 'minor',
      date: '2026-07-22',
      items: {
        KO: [
          '운영매뉴얼 새 창: 정적 경로 SPA(대시보드) 오인 수정 — API로 HTML 본문 수신 후 Blob으로 표시'
        ],
        EN: [
          'Ops manuals new window: fix SPA/dashboard mistaken load — fetch HTML via API and open as Blob'
        ],
        JP: [
          '運営マニュアル新窓: 静的パスがSPA(ダッシュボード)になる誤りを修正 — APIでHTML取得しBlob表示'
        ],
        CH: [
          '运营手册新窗口：修复静态路径误开 SPA/仪表盘 — 经 API 取 HTML 并以 Blob 打开'
        ],
        TH: [
          'คู่มือหน้าต่างใหม่: แก้กรณีเส้นทางสแตติกเปิด SPA/แดชบอร์ด — ดึง HTML ผ่าน API แล้วเปิดด้วย Blob'
        ]
      }
    },
    {
      version: '2.47',
      kind: 'minor',
      date: '2026-07-22',
      items: {
        KO: [
          '운영매뉴얼: 사이트 내 미리보기 대신 클릭 시 새 창에서 HTML 열기(브라우저 인쇄·PDF 저장)',
          '언어(KO/EN/JP/CH/TH) 선택 후 해당 HTML 문서 오픈 · 조직 단계 노출 필터 유지'
        ],
        EN: [
          'Ops manuals: open HTML in a new window on click (browser print / Save as PDF) instead of in-page preview',
          'Language KO/EN/JP/CH/TH selects the HTML document; org-tier filter unchanged'
        ],
        JP: [
          '運営マニュアル: 画面内プレビューではなくクリックで新しい窓にHTMLを開く(ブラウザ印刷・PDF保存)',
          '言語(KO/EN/JP/CH/TH)選択で該当HTMLを表示 · 組織段階フィルタは維持'
        ],
        CH: [
          '运营手册：点击后在新窗口打开 HTML（浏览器打印/另存 PDF），不再站内预览',
          '按语言(KO/EN/JP/CH/TH)打开对应 HTML；组织层级过滤不变'
        ],
        TH: [
          'คู่มือปฏิบัติการ: คลิกแล้วเปิด HTML ในหน้าต่างใหม่ (พิมพ์/บันทึก PDF จากเบราว์เซอร์) แทนพรีวิวในหน้า',
          'เลือกภาษา KO/EN/JP/CH/TH เพื่อเปิดเอกสาร HTML · กรองระดับองค์กรเหมือนเดิม'
        ]
      }
    },
    {
      version: '2.46',
      kind: 'minor',
      date: '2026-07-22',
      items: {
        KO: [
          '운영매뉴얼 메뉴 위치: 본사정책·플랫폼 → 운영관리(통합리포트 아래)로 이동',
          '로그인 조직 단계 이하 매뉴얼만 노출(총본사=전체, 본사·총판=본사/총판·가맹, 지사~가맹=가맹점용) · 5개국어'
        ],
        EN: [
          'Ops manuals menu moved: HQ Policy · Platform → Operations (below Integrated report)',
          'Show manuals for login org tier and below only (Super HQ=all; HQ/Distributor=hqdist+merchant; Branch~Merchant=merchant) · 5 languages'
        ],
        JP: [
          '運営マニュアルメニューを本社政策・プラットフォーム→運用管理(統合レポート下)へ移動',
          'ログイン組織段階以下のマニュアルのみ表示(総本部=全体、本社・総代理=hqdist+加盟、支社〜加盟=加盟向け) · 5言語'
        ],
        CH: [
          '运营手册菜单位置：总部策略·平台 → 运营管理（综合报表下方）',
          '仅显示登录组织层级及以下手册（总本部=全部；总部/总代理=hqdist+商户；支店~商户=商户）· 5 语'
        ],
        TH: [
          'ย้ายเมนูคู่มือปฏิบัติการ: นโยบาย HQ·แพลตฟอร์ม → การปฏิบัติการ (ใต้รายงานรวม)',
          'แสดงเฉพาะคู่มือระดับองค์กรที่ล็อกอินและต่ำกว่า (สำนักงานใหญ่สูงสุด=ทั้งหมด; HQ/ตัวแทน=hqdist+ร้าน; สาขา~ร้าน=ร้าน) · 5 ภาษา'
        ]
      }
    },
    {
      version: '2.45',
      kind: 'minor',
      date: '2026-07-22',
      items: {
        KO: [
          '접근·권한(본사 권한·사용자·업체 접근) 메뉴명·순서를 왼쪽 사이드바 허브·탭과 동일하게 맞춤(예: 수수료·리스크 → 결제·URL …)',
          '권한 목록 표시: 「허브 › 탭」 형식, 5개국어(KOR/ENG/JPN/CHN/THA)'
        ],
        EN: [
          'Access & permissions screens: menu names/order match left sidebar hubs & tabs (e.g. Fees & risk → Payments & URL …)',
          'Permission list labels use “Hub › Tab”; 5 languages (KO/EN/JP/CH/TH)'
        ],
        JP: [
          'アクセス・権限画面のメニュー名・順序を左サイドバーのハブ・タブと同一に(例: 手数料・リスク → 決済・URL …)',
          '権限一覧は「ハブ › タブ」表記、5言語対応'
        ],
        CH: [
          '访问与权限画面的菜单名称/顺序与左侧边栏枢纽·页签一致（例：手续费与风险 → 支付与 URL …）',
          '权限列表显示为「枢纽 › 页签」，支持 5 语'
        ],
        TH: [
          'หน้าจอสิทธิ์การเข้าถึง: ชื่อเมนูและลำดับตรงกับฮับ/แท็บแถบซ้าย (เช่น ค่าธรรมเนียมและความเสี่ยง → ชำระเงินและ URL …)',
          'รายการสิทธิ์แสดงแบบ “ฮับ › แท็บ” รองรับ 5 ภาษา'
        ]
      }
    },
    {
      version: '2.44',
      kind: 'minor',
      date: '2026-07-22',
      items: {
        KO: [
          '본사정책 → 플랫폼 → 운영매뉴얼 탭 추가(HTML·인쇄/PDF, 총본사 브랜드 연동, 라이브 버전 동기)',
          '역할별 매뉴얼 10종×5개국어: 총본사 3 · 본사/총판 6 · 가맹 1'
        ],
        EN: [
          'HQ Policy → Platform → Ops manuals tab (HTML, print/PDF, Super HQ branding, live version sync)',
          '10 manuals × 5 languages: Super HQ 3 · HQ/Distributor 6 · Merchant 1'
        ],
        JP: [
          '本社政策→プラットフォーム→運営マニュアルタブ追加(HTML・印刷/PDF、総本部ブランド、ライブ版同期)',
          '役割別10種×5言語: 総本部3・本社/総代理6・加盟1'
        ],
        CH: [
          '总部策略→平台→运营手册页签（HTML、打印/PDF、总本部品牌、与线上版本同步）',
          '分角色手册 10 种×5 语：总本部 3 · 总部/总代理 6 · 商户 1'
        ],
        TH: [
          'เพิ่มแท็บคู่มือปฏิบัติการในแพลตฟอร์ม (HTML พิมพ์/PDF แบรนด์สำนักงานใหญ่ สอดคล้องเวอร์ชันสด)',
          'คู่มือ 10 รายการ×5 ภาษา: สำนักงานใหญ่ 3 · HQ/ตัวแทน 6 · ร้านค้า 1'
        ]
      }
    },
    {
      version: '2.43',
      kind: 'minor',
      date: '2026-07-22',
      items: {
        KO: [
          '총판용 리스크 트리거 설명안(HTML·PDF) 추가 — 리스크설정·리스크 필터링 기본값 기준 발동 안내 (KO/EN/JP/CH/TH)'
        ],
        EN: [
          'Add Distributor Risk Trigger Guide (HTML/PDF): Risk Settings & Filtering defaults and when triggers fire (KO/EN/JP/CH/TH)'
        ],
        JP: [
          '総代理店向けリスクトリガー説明(HTML・PDF)追加 — リスク設定・フィルタ既定値の発火案内 (KO/EN/JP/CH/TH)'
        ],
        CH: [
          '新增总代理风险触发说明(HTML/PDF) — 基于风险设置与风险过滤默认值的触发说明 (KO/EN/JP/CH/TH)'
        ],
        TH: [
          'เพิ่มคู่มือทริกเกอร์ความเสี่ยงสำหรับตัวแทนจำหน่าย (HTML/PDF) — ค่าเริ่มต้นการตั้งค่า/ตัวกรองและความหมายเมื่อทำงาน (KO/EN/JP/CH/TH)'
        ]
      }
    },
    {
      version: '2.42',
      kind: 'minor',
      date: '2026-07-22',
      items: {
        KO: [
          '노티관리 생성 이력: 관리 열 Callback·Result·수정·삭제 버튼 크기 축소'
        ],
        EN: [
          'NOTI provision history: smaller Callback/Result/Edit/Delete action buttons'
        ],
        JP: [
          'ノティ管理の作成履歴: 管理列 Callback・Result・修正・削除ボタンを縮小'
        ],
        CH: [
          'NOTI 管理创建历史：管理列 Callback/Result/修改/删除按钮缩小'
        ],
        TH: [
          'ประวัติสร้าง NOTI: ย่อปุ่ม Callback/Result/แก้ไข/ลบ ในคอลัมน์จัดการ'
        ]
      }
    },
    {
      version: '2.41',
      kind: 'minor',
      date: '2026-07-22',
      items: {
        KO: [
          '리스크 필터링: 카드·이메일·IP 속도제한 창/횟수 분리 설정(기본 카드10/3·이메일30/5·IP15/10, 수정 가능)'
        ],
        EN: [
          'Risk filtering: separate card/email/IP velocity window and attempts (defaults 10/3, 30/5, 15/10; editable)'
        ],
        JP: [
          'リスクフィルタ: カード・メール・IP速度制限の窓/回数を分離(既定 カード10/3・メール30/5・IP15/10、変更可)'
        ],
        CH: [
          '风险过滤：卡/邮箱/IP 速度限制窗口与次数分开设置（默认 10/3、30/5、15/10，可改）'
        ],
        TH: [
          'ตัวกรองความเสี่ยง: แยกช่วง/ครั้งของบัตร·อีเมล·IP (ค่าเริ่ม 10/3, 30/5, 15/10 แก้ได้)'
        ]
      }
    },
    {
      version: '2.40',
      kind: 'minor',
      date: '2026-07-22',
      items: {
        KO: [
          '리스크 필터링 트리거 운영 매뉴얼(HTML·PDF) 추가 — 항목별 사용 동작·사전필터 검사순서 (KO/EN/JP/CH/TH)'
        ],
        EN: [
          'Add Risk Filtering Trigger Ops Manual (HTML/PDF): per-item Enabled behavior and presale check order (KO/EN/JP/CH/TH)'
        ],
        JP: [
          'リスクフィルタリングトリガー運用マニュアル(HTML・PDF)追加 — 項目別使用動作・事前フィルタ検査順 (KO/EN/JP/CH/TH)'
        ],
        CH: [
          '新增风险过滤触发运营手册(HTML/PDF) — 各项启用行为与预检顺序 (KO/EN/JP/CH/TH)'
        ],
        TH: [
          'เพิ่มคู่มือทริกเกอร์ตัวกรองความเสี่ยง (HTML/PDF) — พฤติกรรมเมื่อเปิดใช้และลำดับตรวจก่อนส่ง (KO/EN/JP/CH/TH)'
        ]
      }
    },
    {
      version: '2.39',
      kind: 'minor',
      date: '2026-07-22',
      items: {
        KO: [
          '상단 언어 전환 시 열린 탭 목록이 비는 오류 수정(노티관리 생성이력 등 커스텀 바인드 화면 재조회)',
          '언어 전환·탭 재진입 공통: 1회 바인드 플래그 초기화로 다국어 화면 공백 방지'
        ],
        EN: [
          'Fix empty lists on language switch for open tabs (NOTI provision history and other custom-bound screens reload)',
          'Locale switch and tab revisit: reset one-time bind flags so multilingual screens stay populated'
        ],
        JP: [
          '上部言語切替で開いているタブ一覧が空になる不具合を修正(ノティ管理の作成履歴などカスタムバインド画面を再読込)',
          '言語切替・タブ再入場共通: 1回バインドフラグ初期化で多言語画面の空白を防止'
        ],
        CH: [
          '修复切换顶部语言后已打开标签列表变空的问题（NOTI 管理创建记录等自定义绑定画面会重新加载）',
          '语言切换与标签重进：统一重置一次性绑定标志，避免多语言画面空白'
        ],
        TH: [
          'แก้รายการในแท็บที่เปิดอยู่หายเมื่อสลับภาษา (โหลดประวัติสร้าง NOTI และหน้า bind พิเศษใหม่)',
          'สลับภาษา/เปิดแท็บซ้ำ: รีเซ็ตแฟล็ก bind ครั้งเดียว เพื่อไม่ให้หน้าหลายภาษาว่าง'
        ]
      }
    },
    {
      version: '2.38',
      kind: 'minor',
      date: '2026-07-22',
      items: {
        KO: [
          'JPAY 노티 생성: 연동방식 「URL 하이브리드」 추가 — URL 대체송부(개발) + 가맹점 노티 callback/result URL 송부',
          '노티 생성·이력 수정 UI·안내·오류 문구 다국어(EN/JP/CH/TH)'
        ],
        EN: [
          'JPAY NOTI provision: add URL hybrid mode — URL alt-dev send plus merchant callback/result URLs',
          'NOTI create/edit UI, hints, and errors localized (EN/JP/CH/TH)'
        ],
        JP: [
          'JPAYノティ作成: 連携方式「URLハイブリッド」追加 — URL代替送付(開発)+加盟店callback/result URL送付',
          'ノティ作成・履歴修正UI・案内・エラーの多言語(EN/JP/CH/TH)'
        ],
        CH: [
          'JPAY NOTI 创建：新增对接方式「URL 混合」— URL 替代开发发送 + 商户 callback/result URL',
          'NOTI 创建/编辑界面、提示与错误多语言(EN/JP/CH/TH)'
        ],
        TH: [
          'สร้าง NOTI JPAY: เพิ่มโหมด URL ไฮบริด — ส่งสำรองแบบ URL(dev) + ส่ง callback/result ของร้าน',
          'UI/คำแนะนำ/ข้อผิดพลาดหน้าสร้าง·แก้ไข NOTI รองรับหลายภาษา'
        ]
      }
    },
    {
      version: '2.37',
      kind: 'minor',
      date: '2026-07-22',
      items: {
        KO: [
          '수수료관리 편집 행 색: 결제내역 「성공」파스텔(#d1fae5)과 동일'
        ],
        EN: [
          'Commission editing row uses Payment list Success pastel (#d1fae5)'
        ],
        JP: [
          '手数料管理の編集行色を決済一覧「成功」パステル(#d1fae5)に統一'
        ],
        CH: [
          '手续费管理编辑行颜色与支付列表「成功」淡绿(#d1fae5)一致'
        ],
        TH: [
          'สีแถวแก้ไขค่าธรรมเนียมให้ตรงกับพาสเทล「สำเร็จ」(#d1fae5)'
        ]
      }
    },
    {
      version: '2.36',
      kind: 'minor',
      date: '2026-07-22',
      items: {
        KO: [
          '수수료관리 고정 열폭 조정(No3·업체코드7·관리7·적용시작일7)'
        ],
        EN: [
          'Commission list fixed widths: No. 3, company code 7, manage 7, start date 7'
        ],
        JP: [
          '手数料管理の固定列幅調整(No3・加盟店コード7・管理7・適用開始日7)'
        ],
        CH: [
          '手续费管理固定列宽调整（No.3、商户代码7、管理7、适用开始日7）'
        ],
        TH: [
          'ปรับความกว้างคอลัมน์คงที่ (No.3 / รหัสร้าน7 / จัดการ7 / วันเริ่ม7)'
        ]
      }
    },
    {
      version: '2.35',
      kind: 'minor',
      date: '2026-07-22',
      items: {
        KO: [
          '수수료관리 고정 열폭 조정(체크2·No4·가맹12·코드8·통화4·관리6·적용일8)',
          '수수료관리: 금일 수정 행 하이라이트 제거, 현재 편집 행만 파스텔 연두 표시'
        ],
        EN: [
          'Commission list fixed column widths adjusted (Check2/No4/Merchant12/Code8/Cur4/Manage6/Start8)',
          'Commission list: remove today-changed highlight; editing row only in pastel lime'
        ],
        JP: [
          '手数料管理の固定列幅調整(チェック2・No4・加盟12・コード8・通貨4・管理6・適用日8)',
          '手数料管理: 本日変更ハイライト削除、編集中行のみパステル黄緑'
        ],
        CH: [
          '手续费管理固定列宽调整（勾选2/No4/商户12/代码8/货币4/管理6/开始日8）',
          '手续费管理：取消今日修改高亮，仅当前编辑行为淡绿黄'
        ],
        TH: [
          'ปรับความกว้างคอลัมน์คงที่ค่าธรรมเนียม (เช็ค2/No4/ร้าน12/รหัส8/สกุล4/จัดการ6/วันเริ่ม8)',
          'จัดการค่าธรรมเนียม: เลิกไฮไลต์แก้วันนี้ เหลือเฉพาะแถวที่กำลังแก้เป็นเขียวอ่อน'
        ]
      }
    },
    {
      version: '2.34',
      kind: 'minor',
      date: '2026-07-22',
      items: {
        KO: [
          '수수료관리: 체크·No·가맹점·업체코드·통화·관리·적용시작일 열폭 고정, 나머지·헬로 추가 열은 잔여 폭 균등 분배',
          '수수료관리: 금일 수정·현재 편집 행 하이라이트를 파스텔 회색 톤으로 변경'
        ],
        EN: [
          'Commission list: fixed widths for Check/No/Merchant/Code/Currency/Manage/Start date; leftover shared by other & Hello columns',
          'Commission list: today-changed and editing row highlights use pastel gray'
        ],
        JP: [
          '手数料管理: チェック・No・加盟・コード・通貨・管理・適用開始日は固定幅、残り・ハロー追加列は残余均等',
          '手数料管理: 本日変更・編集中行のハイライトをパステルグレーに変更'
        ],
        CH: [
          '手续费管理：勾选/No/商户/代码/货币/管理/开始日列宽固定，其余及 Hello 追加列均分剩余宽度',
          '手续费管理：今日修改与编辑中行高亮改为淡灰'
        ],
        TH: [
          'จัดการค่าธรรมเนียม: ตรึงความกว้าง เช็ค/No/ร้าน/รหัส/สกุล/จัดการ/วันเริ่ม ส่วนอื่นและคอลัมน์ Hello แบ่งที่เหลือ',
          'จัดการค่าธรรมเนียม: ไฮไลต์แถวแก้วันนี้/กำลังแก้เป็นเทาพาสเทล'
        ]
      }
    },
    {
      version: '2.33',
      kind: 'minor',
      date: '2026-07-22',
      items: {
        KO: [
          '수수료관리: 셀 클릭 수정 시 열 너비 고정(과확장 방지)',
          '수수료관리: 금일 수정 행 파스텔 녹색 · 현재 편집 행 진한 파스텔 연두 표시'
        ],
        EN: [
          'Commission list: keep column width when editing a cell (no expand)',
          'Commission list: pastel green for rows changed today; darker pastel lime for the row being edited'
        ],
        JP: [
          '手数料管理: セル編集時に列幅を固定(過拡張防止)',
          '手数料管理: 本日変更行はパステル緑・編集中行は濃いパステル黄緑'
        ],
        CH: [
          '手续费管理：点击单元格编辑时固定列宽（防撑开）',
          '手续费管理：今日修改行为淡绿；正在编辑行为较深的淡黄绿'
        ],
        TH: [
          'จัดการค่าธรรมเนียม: ล็อกความกว้างคอลัมน์ตอนแก้ไขเซลล์ (ไม่ขยาย)',
          'จัดการค่าธรรมเนียม: แถวที่แก้วันนี้เขียวพาสเทล · แถวที่กำลังแก้เขียวอ่อนเข้มกว่า'
        ]
      }
    },
    {
      version: '2.32',
      kind: 'minor',
      date: '2026-07-22',
      items: {
        KO: [
          '수수료관리 합계(요율%·건당료) 숫자를 빨간색으로 강조 표시'
        ],
        EN: [
          'Commission list total amounts (rate % / per-txn) highlighted in red'
        ],
        JP: [
          '手数料管理の合計(料率%・件当)を赤色で強調表示'
        ],
        CH: [
          '手续费管理合计（费率%/按笔）以红色突出显示'
        ],
        TH: [
          'เน้นยอดรวมค่าธรรมเนียม (%/ต่อรายการ) ด้วยสีแดง'
        ]
      }
    },
    {
      version: '2.31',
      kind: 'minor',
      date: '2026-07-22',
      items: {
        KO: [
          '수수료관리 합계(요율%·건당료) 읽기 전용 — 상위 조직 합산 표시만, 클릭 수정 불가'
        ],
        EN: [
          'Commission list totals (rate % / per-txn) read-only — display sum only, no click-to-edit'
        ],
        JP: [
          '手数料管理の合計(料率%・件当)は読取専用 — 上位組織合算表示のみ、クリック編集不可'
        ],
        CH: [
          '手续费管理合计（费率%/按笔）只读 — 仅显示上级汇总，不可点击修改'
        ],
        TH: [
          'ยอดรวมค่าธรรมเนียม (%/ต่อรายการ) อ่านอย่างเดียว — แสดงผลรวมเท่านั้น แก้ด้วยคลิกไม่ได้'
        ]
      }
    },
    {
      version: '2.30',
      kind: 'minor',
      date: '2026-07-22',
      items: {
        KO: [
          '수수료관리 저장 OTP: 1회 인증 후 10분 유지·수수료 관련 작업 시 슬라이딩 연장(무활동 시 재요청)'
        ],
        EN: [
          'Commission save OTP: valid 10 minutes after one verify; sliding extend on fee-related activity; re-prompt after idle'
        ],
        JP: [
          '手数料管理保存OTP: 1回認証後10分維持・関連操作でスライディング延長(無操作時は再要求)'
        ],
        CH: [
          '手续费保存 OTP：验证一次后 10 分钟有效；相关操作滑动延长；无操作则再次要求'
        ],
        TH: [
          'OTP บันทึกค่าธรรมเนียม: ใช้ได้ 10 นาทีหลังยืนยันครั้งหนึ่ง ขยายเมื่อมีกิจกรรม ขอใหม่เมื่อว่าง'
        ]
      }
    },
    {
      version: '2.29',
      kind: 'minor',
      date: '2026-07-22',
      items: {
        KO: [
          '수수료관리: 본사정책 따름이어도 가맹 저장·변경이력 배분을 우선 표시(목록만 기본값으로 보이던 오류 수정)',
          '수수료관리 저장 시 Google OTP 필수 — 실수 저장·초기화 방지'
        ],
        EN: [
          'Commission list: prefer merchant-saved / history distribution even when Follow HQ (fix list showing defaults)',
          'Google OTP required to save commission fees — prevent accidental overwrite'
        ],
        JP: [
          '手数料管理: 本社ポリシー準拠でも加盟保存・変更履歴の配分を優先表示(一覧のみ既定値になる不具合修正)',
          '手数料保存時にGoogle OTP必須 — 誤保存・初期化防止'
        ],
        CH: [
          '手续费管理：即使跟随总部政策也优先显示商户已存/变更履历分成（修复列表显示默认值）',
          '保存手续费须 Google OTP — 防止误存与重置'
        ],
        TH: [
          'จัดการค่าธรรมเนียม: แม้ตามนโยบาย HQ ก็แสดงการแบ่งที่ร้านบันทึก/ประวัติก่อน (แก้รายการโชว์ค่าเริ่มต้น)',
          'บันทึกค่าธรรมเนียมต้อง Google OTP — กันบันทึกผิด/รีเซ็ต'
        ]
      }
    },
    {
      version: '2.28',
      kind: 'minor',
      date: '2026-07-22',
      items: {
        KO: [
          '본사정책 수수료·리스크 매뉴얼 HTML·PDF 출력(통합·필터 상세) — gen.mjs risk'
        ],
        EN: [
          'HQ Fees & risk manuals as HTML/PDF (integrated + filter detail) via gen.mjs risk'
        ],
        JP: [
          '本社ポリシー 手数料・リスク マニュアル HTML・PDF（統合・フィルタ詳細）— gen.mjs risk'
        ],
        CH: [
          '总部政策 手续费与风险手册 HTML/PDF（整合+过滤详情）— gen.mjs risk'
        ],
        TH: [
          'คู่มือค่าธรรมเนียม·ความเสี่ยง HQ เป็น HTML/PDF (รวม+รายละเอียดตัวกรอง) — gen.mjs risk'
        ]
      }
    },
    {
      version: '2.27',
      kind: 'minor',
      date: '2026-07-22',
      items: {
        KO: [
          '모든로그인제한: 조직 단계→검색·드롭다운으로 업체 선택 후 사용/미사용/일시중지(상위 조직은 하위 포함, 가맹은 해당만)'
        ],
        EN: [
          'Login restriction: pick org level → search/dropdown company, then Allow/Deny/Pause (parent orgs include subtree; merchants alone)'
        ],
        JP: [
          '全ログイン制限: 組織段階→検索・ドロップダウンで業者選択後に使用/未使用/一時停止(上位は下位含む、加盟は当該のみ)'
        ],
        CH: [
          '全部登录限制：选组织层级→搜索/下拉选商户后使用/停用/暂停（上级含下级，商户仅自身）'
        ],
        TH: [
          'จำกัดล็อกอินทั้งหมด: เลือกระดับ→ค้นหา/รายการเลือกร้าน แล้วใช้/ไม่ใช้/หยุดชั่วคราว (ระดับสูงรวมลูก ร้านเฉพาะร้าน)'
        ]
      }
    },
    {
      version: '2.26',
      kind: 'minor',
      date: '2026-07-22',
      items: {
        KO: [
          '본사정책 수수료·리스크 — 리스크설정·리스크필터링 운영 매뉴얼 정리(동작·항목·가맹 적용·FAQ)'
        ],
        EN: [
          'HQ Fees & risk: operator manuals for Risk settings and Risk filtering (behavior, fields, merchant override, FAQ)'
        ],
        JP: [
          '本社ポリシー 手数料・リスク — リスク設定・フィルタリング運用マニュアル整備'
        ],
        CH: [
          '总部政策 手续费与风险 — 风险设置/过滤运营手册整理'
        ],
        TH: [
          'นโยบาย HQ ค่าธรรมเนียม·ความเสี่ยง — คู่มือตั้งค่า/กรองความเสี่ยง'
        ]
      }
    },
    {
      version: '2.25',
      kind: 'minor',
      date: '2026-07-21',
      items: {
        KO: [
          '노티 JPAY 자동 생성 시 icopayMeta.compName(업체명) 전달 — NOTI 가맹점 목록에 업체코드+업체명 동시 표시'
        ],
        EN: [
          'JPAY NOTI provision sends icopayMeta.compName so the middleware merchant list shows company code + name'
        ],
        JP: [
          'JPAYノティ自動作成で icopayMeta.compName（業者名）を送信 — NOTI加盟一覧に業者コード+業者名を表示'
        ],
        CH: [
          'JPAY 通知自动创建时传递 icopayMeta.compName（商户名）— NOTI 商户列表同时显示商户代码与名称'
        ],
        TH: [
          'สร้าง JPAY NOTI อัตโนมัติส่ง icopayMeta.compName — รายการร้านในมิดเดิลแวร์แสดงรหัส+ชื่อร้าน'
        ]
      }
    },
    {
      version: '2.24',
      kind: 'minor',
      date: '2026-07-21',
      items: {
        KO: [
          '노티관리 JPAY URL 방식: 대체송부=개발(가공)·개발노티 전용사용·가맹 URL 비움·DEALMAI 웹훅 ON으로 NOTI 미들웨어 설정',
          'ICOPAY 노티 이력 삭제 시 NOTI 미들웨어 가맹도 삭제(PUT/DELETE API 연동)'
        ],
        EN: [
          'NOTI mgmt JPAY URL mode: alt-send=dev processed, exclusive dev NOTI, empty merchant URLs, DEALMAI webhook ON in middleware',
          'Deleting ICOPAY NOTI history also deletes the NOTI middleware merchant (PUT/DELETE API)'
        ],
        JP: [
          'ノティ管理 JPAY URL方式: 代替送付=開発(加工)・開発ノティ専用・加盟URL空・DEALMAI Webhook ON をミドルウェアに設定',
          'ICOPAYノティ履歴削除時にNOTIミドルウェア加盟も削除(PUT/DELETE API)'
        ],
        CH: [
          '通知管理 JPAY URL 方式：替代发送=开发(加工)、专用开发通知、商户 URL 留空、DEALMAI Webhook ON 写入中间件',
          'ICOPAY 删除通知履历时同步删除 NOTI 中间件商户（PUT/DELETE API）'
        ],
        TH: [
          'จัดการ NOTI โหมด JPAY URL: ส่งแทน=dev ประมวลผล·ใช้ NOTI dev เท่านั้น·ว่าง URL ร้าน·เปิด DEALMAI webhook ในมิดเดิลแวร์',
          'ลบประวัติ NOTI ใน ICOPAY แล้วลบร้านในมิดเดิลแวร์ด้วย (PUT/DELETE API)'
        ]
      }
    },
    {
      version: '2.23',
      kind: 'minor',
      date: '2026-07-21',
      items: {
        KO: [
          '가맹 「본사정책 따름」 수수료정책 변경 시 수수료관리 총본사·배분이 선택한 HQ 템플릿 값으로 즉시 반영(이전 이력 6.9 잔존 수정)'
        ],
        EN: [
          'When merchant Follow HQ fee policy changes, commission mgmt HQ rates update from the selected template (fix stale history overlay)'
        ],
        JP: [
          '加盟「本社ポリシーに従う」手数料政策変更時、手数料管理の総本部・配分が選択テンプレート値に即反映（旧履歴残存を修正）'
        ],
        CH: [
          '商户「跟随总部」手续费政策变更时，手续费管理总总部/分成立即按所选总部模板更新（修复旧履历覆盖）'
        ],
        TH: [
          'เมื่อร้านตามนโยบาย HQ เปลี่ยนนโยบายค่าธรรมเนียม หน้าจัดการค่าธรรมเนียมอัปเดตตามเทมเพลต HQ ทันที (แก้ประวัติเก่าค้าง)'
        ]
      }
    },
    {
      version: '2.22',
      kind: 'minor',
      date: '2026-07-21',
      items: {
        KO: [
          '가맹 「본사설정 따름」 경고메세지·로고: FOLLOW_HQ가 DEFAULT로 저장되던 버그 수정 → 본사 결제창 표시 기본값 그대로 노출'
        ],
        EN: [
          'Merchant Follow HQ warning/logo: fix FOLLOW_HQ saved as DEFAULT so HQ checkout display defaults apply'
        ],
        JP: [
          '加盟「本社設定に従う」警告・ロゴ: FOLLOW_HQがDEFAULT保存される不具合を修正→本社決済画面表示既定をそのまま表示'
        ],
        CH: [
          '商户「跟随总部」警告/Logo：修复 FOLLOW_HQ 被存成 DEFAULT，使总部支付窗显示默认生效'
        ],
        TH: [
          'ร้านตาม HQ ข้อความเตือน/โลโก้: แก้บั๊ก FOLLOW_HQ ถูกบันทึกเป็น DEFAULT ให้ค่าเริ่มต้น HQ แสดงตามจริง'
        ]
      }
    },
    {
      version: '2.21',
      kind: 'minor',
      date: '2026-07-21',
      items: {
        KO: [
          '결제창 표시 기본값: 상품명 사용「활성(직접입력)」시 본사 기본 상품(명·코드·금액·설명) 입력',
          '가맹 「본사설정 따름」이면 본사 기본 상품 노출, 가맹 직접 설정 시 가맹 값 우선',
          '리스크 필터링「자동기억 기본값」제거·결제창 표시 기본값으로 일원화(다국어)'
        ],
        EN: [
          'Checkout display defaults: when Product name is Active (custom), enter HQ default product (name/code/amount/desc)',
          'Merchants on Follow HQ see HQ default product; merchant override takes priority',
          'Removed Auto-remember from Risk filtering; unified under checkout display defaults (i18n)'
        ],
        JP: [
          '決済画面表示既定: 商品名「有効（直接入力）」時に本社基本商品（名・コード・金額・説明）入力',
          '加盟店「本社設定に従う」なら本社基本商品を表示、直接設定時は加盟店優先',
          'リスクフィルタの自動記憶既定を削除し決済画面表示既定に一元化（多言語）'
        ],
        CH: [
          '支付窗显示默认：商品名「启用（自定义）」时可填写总部默认商品（名称/代码/金额/说明）',
          '商户「跟随总部设置」时显示总部默认商品；商户自设优先',
          '风险过滤移除自动记忆默认值，统一到支付窗显示默认（多语言）'
        ],
        TH: [
          'ค่าเริ่มต้นการแสดงหน้าชำระ: เมื่อชื่อสินค้าเป็นเปิดใช้ (พิมพ์เอง) กรอกสินค้าเริ่มต้น HQ (ชื่อ/รหัส/ยอด/คำอธิบาย)',
          'ร้านตาม HQ แสดงสินค้าเริ่มต้น HQ ห้าร้านตั้งเองจะเหนือกว่า',
          'ลบจำอัตโนมัติออกจากกรองความเสี่ยง รวมที่ค่าเริ่มต้นการแสดง (หลายภาษา)'
        ]
      }
    },
    {
      version: '2.20',
      kind: 'minor',
      date: '2026-07-21',
      items: {
        KO: [
          '리스크설정 → 리스크 필터링: 「자동기억 기본값」 제거(본사정책 결제창 표시 기본값으로 일원화)'
        ],
        EN: [
          'Risk settings → Risk filtering: remove Auto-remember default (unified under HQ checkout display defaults)'
        ],
        JP: [
          'リスク設定→リスクフィルタ: 「自動記憶デフォルト」削除（本社決済画面表示既定に一元化）'
        ],
        CH: [
          '风险设置 → 风险过滤：移除「自动记忆默认值」（统一到总部支付窗显示默认）'
        ],
        TH: [
          'ตั้งค่าความเสี่ยง → กรองความเสี่ยง: ลบค่าเริ่มต้นจำอัตโนมัติ (รวมไว้ที่ค่าเริ่มต้นการแสดงหน้าชำระ HQ)'
        ]
      }
    },
    {
      version: '2.19',
      kind: 'minor',
      date: '2026-07-21',
      items: {
        KO: [
          '본사정책 결제 URL: 결제창 표시 기본값 카드(가맹점명·다국어·자동기억·로고·경고·배송주소·상품명)',
          '가맹 웹결제: 위 7항목에 「본사설정 따름」 기본·가맹 직접 설정 시 본사보다 우선'
        ],
        EN: [
          'HQ Payment URL: Checkout display defaults card (merchant name, language, remember, logo, warning, shipping, product name)',
          'Merchant web pay: 7 items default to Follow HQ; merchant override takes priority'
        ],
        JP: [
          '本社ポリシー決済URL: 決済画面表示既定カード（加盟店名・多言語・自動記憶・ロゴ・警告・配送・商品名）',
          '加盟店ウェブ決済: 上記7項目は「本社設定に従う」既定、直接設定時は本社より優先'
        ],
        CH: [
          '总部政策支付 URL：支付窗显示默认卡片（商户名·多语言·自动记忆·Logo·警告·配送·商品名）',
          '商户网页支付：上述 7 项默认跟随总部；商户自选优先于总部'
        ],
        TH: [
          'นโยบาย HQ URL ชำระ: การ์ดค่าเริ่มต้นการแสดง (ชื่อร้าน·ภาษา·จำ·โลโก้·เตือน·จัดส่ง·ชื่อสินค้า)',
          'ชำระเว็บร้าน: 7 รายการเริ่มต้นตาม HQ ห้าร้านเลือกเองจะเหนือกว่า HQ'
        ]
      }
    },
    {
      version: '2.18',
      kind: 'minor',
      date: '2026-07-21',
      items: {
        KO: [
          '노티 생성 이력 수정: OTP 라벨, API↔URL 전환 저장(PUT·동일 슬롯 교체)로 NOTI 양방향 유지',
          '노티 생성 이력 테이블: NOTI ID와 슬롯 사이에 방식(API/URL) 컬럼 추가'
        ],
        EN: [
          'NOTI history edit: OTP label; API↔URL save via PUT/same-slot replace keeps NOTI bi-directional sync',
          'NOTI history table: Method (API/URL) column between NOTI ID and Slot'
        ],
        JP: [
          'ノティ作成履歴修正: OTPラベル、API↔URL切替保存(PUT・同一スロット入替)でNOTI双方向維持',
          'ノティ作成履歴表: NOTI IDとスロットの間に方式(API/URL)列を追加'
        ],
        CH: [
          'NOTI 创建历史修改：OTP 标签；API↔URL 保存（PUT/同槽替换）保持与 NOTI 双向同步',
          'NOTI 创建历史表：在 NOTI ID 与槽位之间增加方式（API/URL）列'
        ],
        TH: [
          'แก้ไขประวัติ NOTI: ป้าย OTP; บันทึกสลับ API↔URL (PUT/แทนที่สล็อตเดิม) ให้ซิงก์สองทางกับ NOTI',
          'ตารางประวัติ NOTI: เพิ่มคอลัมน์วิธี (API/URL) ระหว่าง NOTI ID กับ Slot'
        ]
      }
    },
    {
      version: '2.17',
      kind: 'minor',
      date: '2026-07-21',
      items: {
        KO: [
          '노티 생성 이력: Notify URL→Callback, Callback URL→Result, 관리 복사 버튼 N복사→Callback·C복사→Result',
          'JPAY 노티 생성: DEALMAI Partner 코드 입력창을 OTP보다 약 10% 넓은 폭으로 축소'
        ],
        EN: [
          'NOTI history: Notify URL→Callback, Callback URL→Result; action copy buttons N→Callback, C→Result',
          'JPAY NOTI create: shrink DEALMAI Partner field to ~10% wider than OTP'
        ],
        JP: [
          'ノティ作成履歴: Notify URL→Callback、Callback URL→Result、管理コピー N→Callback・C→Result',
          'JPAYノティ作成: DEALMAI Partnerコード入力をOTPより約10%広い幅に縮小'
        ],
        CH: [
          'NOTI 创建历史：Notify URL→Callback，Callback URL→Result；管理复制按钮 N→Callback、C→Result',
          'JPAY NOTI 创建：DEALMAI Partner 代码输入框缩至比 OTP 宽约 10%'
        ],
        TH: [
          'ประวัติ NOTI: Notify URL→Callback, Callback URL→Result; ปุ่มคัดลอก N→Callback, C→Result',
          'สร้าง JPAY NOTI: ย่อช่อง DEALMAI Partner ให้กว้างกว่า OTP ประมาณ 10%'
        ]
      }
    },
    {
      version: '2.16',
      kind: 'minor',
      date: '2026-07-21',
      items: {
        KO: [
          'JPAY 노티 생성 UI: 입력 행 여백 통일, OTP 라벨·좁은 입력칸, 안내문을 OTP 아래·버튼 위 여백 정리'
        ],
        EN: [
          'JPAY NOTI create UI: even field spacing, OTP label + compact input, hint under OTP with space before actions'
        ],
        JP: [
          'JPAYノティ作成UI: 入力行余白統一、OTPラベル・狭い入力、案内をOTP下・ボタン前余白整理'
        ],
        CH: [
          'JPAY NOTI 创建 UI：统一输入行间距，OTP 标签与窄输入框，说明置于 OTP 下方并与按钮留白'
        ],
        TH: [
          'UI สร้าง JPAY NOTI: ระยะห่างช่องกรอกสม่ำเสมอ ป้าย OTP + ช่องแคบ คำอธิบายใต้ OTP และเว้นก่อนปุ่ม'
        ]
      }
    },
    {
      version: '2.15',
      kind: 'minor',
      date: '2026-07-21',
      items: {
        KO: [
          '노티 생성 이력: 업체코드·조회·삭제를 한 줄로 배치, 행 선택·일괄삭제(OTP)',
          'Notify/Callback URL 컬럼명(JPAY 제거), URL 셀 복사 링크 제거 → 관리에 N복사·C복사',
          '이력 테이블 컬럼 단축: NOTI ID, 슬롯, DEALMAI'
        ],
        EN: [
          'NOTI history: one-line company code / Search / Delete; row select + bulk delete (OTP)',
          'Notify/Callback URL headers (drop JPAY); remove in-cell Copy → N Copy / C Copy in Actions',
          'History table shorter headers: NOTI ID, Slot, DEALMAI'
        ],
        JP: [
          'ノティ作成履歴: 業者コード・照会・削除を1行配置、行選択・一括削除(OTP)',
          'Notify/Callback URL列名(JPAY削除)、セル内コピー除去→管理にNコピー・Cコピー',
          '履歴テーブル列短縮: NOTI ID、スロット、DEALMAI'
        ],
        CH: [
          'NOTI 创建历史：商户代码/查询/删除同一行；行选择与批量删除(OTP)',
          'Notify/Callback URL 列名（去掉 JPAY）；单元格内复制改为管理栏 N复制/C复制',
          '历史表列名缩短：NOTI ID、槽位、DEALMAI'
        ],
        TH: [
          'ประวัติ NOTI: รหัสร้าน/ค้นหา/ลบในบรรทัดเดียว; เลือกแถว+ลบหลายรายการ (OTP)',
          'หัวคอลัมน์ Notify/Callback (ตัด JPAY); เอา Copy ในเซลล์ออก → Nคัดลอก/Cคัดลอก ที่จัดการ',
          'ย่อหัวตารางประวัติ: NOTI ID, สล็อต, DEALMAI'
        ]
      }
    },
    {
      version: '2.14',
      kind: 'minor',
      date: '2026-07-21',
      items: {
        KO: [
          '노티 생성 이력 수정: 동일 가맹에서 연동방식 API↔URL 전환 저장 허용(설정 충돌 시 동일 슬롯 재등록)',
          'JPAY 노티 생성·수정: 연동방식 아래 안내 문구 배치, 가맹·전산·개발 노티를 카드로 노출',
          'JPAY 연동방식·노티 카드·OTP·Partner 잠금 관련 UI·오류 문구 다국어(EN/JP/CH/TH)',
          '노티 생성 이력 수정 OTP 입력창 표시·다국어 — Google OTP(노티관리) 안내'
        ],
        EN: [
          'NOTI log edit: allow same merchant API↔URL integration mode switch (re-register same slot on settings conflict)',
          'JPAY NOTI create/edit: place mode hint under Integration mode; show merchant/internal/dev notify as cards',
          'i18n (EN/JP/CH/TH) for JPAY integration mode, NOTI cards, OTP, and Partner lock UI/errors',
          'NOTI log edit OTP field visibility and i18n — Google OTP (NOTI management) prompts'
        ],
        JP: [
          'ノティ生成履歴修正: 同一加盟店で連携方式API↔URL切替保存を許可（設定衝突時は同一スロット再登録）',
          'JPAYノティ作成・修正: 連携方式の下に説明文、加盟店・電算・開発ノティをカード表示',
          'JPAY連携方式・ノティカード・OTP・Partnerロック関連UI・エラーの多言語(EN/JP/CH/TH)',
          'ノティ生成履歴修正のOTP入力表示・多言語 — Google OTP（ノティ管理）案内'
        ],
        CH: [
          'NOTI 生成履历修改：同一商户允许 API↔URL 对接方式切换保存（设置冲突时同槽位重新注册）',
          'JPAY NOTI 创建/修改：对接方式下方显示说明，商户/系统/开发 NOTI 以卡片展示',
          'JPAY 对接方式、NOTI 卡片、OTP、Partner 锁定相关 UI/错误的多语言(EN/JP/CH/TH)',
          'NOTI 履历修改 OTP 输入显示与多语言 — Google OTP（NOTI 管理）提示'
        ],
        TH: [
          'แก้ไขประวัติ NOTI: อนุญาตสลับโหมด API↔URL ของร้านเดิม (ลงทะเบียนสล็อตเดิมใหม่เมื่อตั้งค่าชนกัน)',
          'สร้าง/แก้ไข JPAY NOTI: วางคำอธิบายใต้โหมดเชื่อมต่อ และแสดง NOTI ร้าน/ระบบ/dev เป็นการ์ด',
          'i18n (EN/JP/CH/TH) สำหรับโหมดเชื่อมต่อ JPAY การ์ด NOTI OTP และล็อก Partner',
          'แสดงช่อง OTP และ i18n ในแก้ไขประวัติ — คำแนะนำ Google OTP (จัดการ NOTI)'
        ]
      }
    },
    {
      version: '2.13',
      kind: 'minor',
      date: '2026-07-21',
      items: {
        KO: [
          '노티구성설정: 기본 DEALMAI Partner 코드 잠금·[수정]/[저장] — 전체 저장으로 값이 비워지지 않도록 보강'
        ],
        EN: [
          'Notify config: lock default DEALMAI Partner code with Edit/Save — page Save no longer clears it'
        ],
        JP: [
          'ノティ構成: 既定DEALMAI Partnerコードをロック・[修正]/[保存] — 画面全体保存で空にならないよう補強'
        ],
        CH: [
          '通知环境：默认 DEALMAI Partner 代码锁定及[修改]/[保存] — 整页保存不会再清空'
        ],
        TH: [
          'ตั้งค่าแจ้งเตือน: ล็อกรหัส DEALMAI Partner เริ่มต้น + แก้ไข/บันทึก — บันทึกทั้งหน้าจะไม่ล้างค่า'
        ]
      }
    },
    {
      version: '2.12',
      kind: 'minor',
      date: '2026-07-21',
      items: {
        KO: [
          'JPAY 노티 생성: 연동방식(API/URL) 추가 — URL이면 가맹·전산·개발 노티 UI 잠금, 가맹 포워딩 끔·개발 대체 URL·RESULT AUTO·RouteNo=슬롯 자동'
        ],
        EN: [
          'JPAY NOTI provision: add integration mode (API/URL) — URL locks merchant/ledger/dev NOTI UI and auto-applies merchant-forward off, Dev alt URLs, RESULT AUTO, RouteNo=slot'
        ],
        JP: [
          'JPAYノティ作成: 連携方式(API/URL)追加 — URL時は加盟・全算・開発ノティUIをロックし、転送OFF・開発代替URL・RESULT AUTO・RouteNo=スロットを自動適用'
        ],
        CH: [
          'JPAY NOTI 创建：新增对接方式(API/URL) — URL 时锁定商户/账务/开发 NOTI UI，并自动应用关闭商户转发、开发替代 URL、RESULT AUTO、RouteNo=槽位'
        ],
        TH: [
          'สร้าง JPAY NOTI: เพิ่มโหมดเชื่อมต่อ (API/URL) — โหมด URL ล็อก UI NOTI ร้าน/บัญชี/dev และตั้ง forward ปิด, URL Dev แทน, RESULT AUTO, RouteNo=สล็อต อัตโนมัติ'
        ]
      }
    },
    {
      version: '2.11',
      kind: 'minor',
      date: '2026-07-21',
      items: {
        KO: [
          'JPAY 노티 생성: 발급 URL을 가맹 JPAY 수신통보에 강제 저장(검증)하고, 미반영 시 업체 상세 조회에서 이력으로 자동 보강'
        ],
        EN: [
          'JPAY NOTI provision: force-save issued URLs to merchant JPAY receive fields (verified); auto-backfill from provision log on merchant detail if empty'
        ],
        JP: [
          'JPAYノティ生成: 発行URLを加盟JPAY受信へ強制保存(検証)。未反映時は加盟詳細で履歴から自動補完'
        ],
        CH: [
          'JPAY 通知创建：强制将签发 URL 写入商户 JPAY 接收字段并校验；若未写入，商户详情从创建历史自动补全'
        ],
        TH: [
          'สร้าง JPAY NOTI: บังคับบันทึก URL ที่ออกไปยัง JPAY รับของร้าน (ตรวจแล้ว); ถ้ายังว่าง เติมจากประวัติเมื่อเปิดรายละเอียดร้าน'
        ]
      }
    },
    {
      version: '2.10',
      kind: 'minor',
      date: '2026-07-21',
      items: {
        KO: [
          '가맹 API 키·문서: 「강제여부 저장」옆 「발급초기화」— 시크릿 재발급·키트 조회 후 목록 초기 화면으로 복귀'
        ],
        EN: [
          'Merchant API keys: 「Reset issue」 next to Save enforce — return to merchant list after secret rotate / kit view'
        ],
        JP: [
          '加盟店APIキー: 「強制可否保存」横の「発行初期化」— シークレット再発行・キット表示後に一覧へ戻る'
        ],
        CH: [
          '商户 API 密钥：在「保存强制」旁增加「发行重置」— 重新发密钥/查看套件后回到列表初始画面'
        ],
        TH: [
          'คีย์ Merchant API: 「รีเซ็ตการออกคีย์」ข้างบันทึกบังคับ — กลับหน้ารายการหลังออก secret/ดูชุด'
        ]
      }
    },
    {
      version: '2.9',
      kind: 'minor',
      date: '2026-07-21',
      items: {
        KO: [
          '가맹 API 출시: 우측 출시 가이드 패널 제거 → 「API 문서」옆 「출시 가이드」탭으로 이동',
          '공통설정·가맹 등록·키·문서·API 문서 화면을 전폭으로 사용'
        ],
        EN: [
          'Merchant API launch: move side launch guide into a full-width 「Launch guide」 tab next to API docs',
          'Common / register / keys / API docs steps use full width'
        ],
        JP: [
          '加盟店API公開: 右側ガイドを廃止し「API文書」隣の「公開ガイド」タブへ移設',
          '共通・加盟登録・キー・API文書を全幅表示'
        ],
        CH: [
          '商户 API 发布：取消右侧发布指南，改为「API 文档」旁的「发布指南」全宽标签',
          '通用/注册/密钥/API 文档步骤使用全宽'
        ],
        TH: [
          'เปิดใช้ Merchant API: ย้ายคู่มือด้านขวาไปแท็บ「คู่มือเปิดใช้」ข้างเอกสาร API แบบเต็มความกว้าง',
          'ขั้นตอนตั้งค่า/ลงทะเบียน/คีย์/เอกสาร API ใช้พื้นที่เต็มความกว้าง'
        ]
      }
    },
    {
      version: '2.8',
      kind: 'minor',
      date: '2026-07-21',
      items: {
        KO: [
          'JPAY 노티 생성: 발급 Notify/Callback URL을 가맹점 JPAY 수신통보 URL에 다시 자동 반영(응답 필드 누락 시 슬롯 기준 조립)',
          '업체 수정: JPAY 수신통보 URL 미전달·카드 미노출 시 기존 URL이 지워지지 않도록 보존'
        ],
        EN: [
          'JPAY NOTI provision: auto-write issued Notify/Callback URLs to merchant JPAY receive URLs again (build from slot if response omits fields)',
          'Merchant update: keep existing JPAY receive URLs when params omitted or the card is hidden'
        ],
        JP: [
          'JPAYノティ生成: 発行Notify/Callback URLを加盟JPAY受信通知URLへ再自動反映（応答欠落時はスロットから組立）',
          '加盟更新: JPAY受信URL未送信・カード非表示時に既存URLを消さない'
        ],
        CH: [
          'JPAY 通知创建：再次将签发的 Notify/Callback URL 自动写入商户 JPAY 接收通知 URL（响应缺字段时按槽位组装）',
          '商户更新：未传参或卡片不可见时保留既有 JPAY 接收 URL'
        ],
        TH: [
          'สร้าง JPAY NOTI: เขียน Notify/Callback ที่ออกให้ลง URL รับแจ้ง JPAY ของร้านอีกครั้ง (ประกอบจากสล็อตถ้า response ไม่มีฟิลด์)',
          'แก้ร้าน: คง URL รับ JPAY เดิมเมื่อไม่ส่งพารามิเตอร์หรือซ่อนการ์ด'
        ]
      }
    },
    {
      version: '2.7',
      kind: 'minor',
      date: '2026-07-21',
      items: {
        KO: [
          '일괄운영(가맹점사용제한·URL결제제한): 사용·미사용·일시중지를 미사용 가맹 포함 전원에 적용',
          '일시중지 중 개별 「웹결제 사용」으로 우회 불가. 가맹 DB는 유지하며 중지해제 시 원래 사용/미사용으로 복귀'
        ],
        EN: [
          'Bulk ops (org use / URL pay): Use, Not use, and Temporary suspend apply to all merchants including previously unused',
          'No bypass via individual web-pay=Y while paused; merchant DB kept; Release restores original use/unused'
        ],
        JP: [
          '一括運用(加盟使用・URL決済): 使用・未使用・一時停止を未使用加盟含む全員に適用',
          '一時停止中の個別ウェブ決済=使用での回避不可。加盟DBは保持し、停止解除で元の使用/未使用に復帰'
        ],
        CH: [
          '批量运营(商户使用/URL支付)：使用、未使用、临时暂停适用于含原本未使用在内的全部商户',
          '暂停期间不可用单独网页支付=使用绕过；保留商户库值；解除后恢复原有使用/未使用'
        ],
        TH: [
          'ปฏิบัติการชุด (ใช้ร้าน/URL): ใช้/ไม่ใช้/ระงับชั่วคราวใช้กับร้านทั้งหมดรวมที่เดิมไม่ใช้',
          'ระหว่างระงับหลบด้วยเว็บชำระ=ใช้ไม่ได้ คงค่า DB ของร้าน เมื่อยกเลิกระงับกลับสู่ใช้/ไม่ใช้เดิม'
        ]
      }
    },
    {
      version: '2.6',
      kind: 'minor',
      date: '2026-07-20',
      items: {
        KO: [
          'PG사 연동: API Key·MD5를 앞3자+*****로 표시(등록 여부 확인), password 필드 제거로 마스킹 가시화',
          'PG사 연동: 거래명세서 Acquirer·Payment Switcher 저장 후 재진입 시 값 유지·표시 보강',
          '거래명세서 결제대행(총판): 총판 업체정보 이메일·전화(국가번호 포함) 자동 표시'
        ],
        EN: [
          'PG agency: show API Key/MD5 as first 3 + ***** (confirm registered); text fields so masks are visible',
          'PG agency: keep and redisplay Acquirer/Payment Switcher after save',
          'Receipt Payment Provider: auto-fill distributor email and phone (with country dial code)'
        ],
        JP: [
          'PG連携: API Key・MD5を先頭3+*****表示（登録確認）、マスクが見えるようtext化',
          'PG連携: 取引明細 Acquirer・Payment Switcher 保存後の再表示を補強',
          '取引明細の決済代行(総販): 総販会社情報のメール・電話(国番号含む)を自動表示'
        ],
        CH: [
          'PG对接：API Key/MD5 显示为前3+*****（确认已登记）；改为文本以便看到掩码',
          'PG对接：交易明细 Acquirer/Payment Switcher 保存后再打开仍显示',
          '交易明细支付服务商(总代)：自动显示总代公司邮箱与电话（含国家区号）'
        ],
        TH: [
          'PG agency: แสดง API Key/MD5 เป็น 3 ตัวแรก+***** (ยืนยันว่ามีคีย์); ใช้ text ให้เห็น mask',
          'PG agency: เก็บและแสดง Acquirer/Payment Switcher หลังบันทึกเมื่อเปิดใหม่',
          'ใบเสร็จ Payment Provider: ดึงอีเมลและโทรศัพท์ตัวแทน (รวมรหัสประเทศ) อัตโนมัติ'
        ]
      }
    },
    {
      version: '2.5',
      kind: 'minor',
      date: '2026-07-20',
      items: {
        KO: [
          '가맹 PG 바인딩: MID+API Key 쌍이 모두 있으면 본사(PG사) 자격보다 우선 사용',
          '하나만 있으면 본사 값 사용·IV(MD5)는 선택(가맹 있으면 가맹, 없으면 본사)',
          'PG 선택 시 MID·API Key(앞3자+*****) 자동 표시, 마스킹값은 원문으로 저장하지 않음'
        ],
        EN: [
          'Merchant PG binding: when both MID+API Key are set, they override HQ agency credentials',
          'Incomplete pair falls back to HQ; IV/MD5 is optional (merchant if set, else HQ)',
          'On PG select, auto-fill MID and masked API Key (first 3 + *****); masks are not stored as secrets'
        ],
        JP: [
          '加盟PGバインド: MID+API Keyが揃えば本部(PG)資格より優先',
          '片方のみは本部値。IV/MD5は任意（加盟があれば加盟、なければ本部）',
          'PG選択時にMID・API Key(先頭3+*****)を自動表示。マスク値は秘密として保存しない'
        ],
        CH: [
          '商户 PG 绑定：MID+API Key 同时填写时优先于总部(PG)凭证',
          '只填一项则用总部；IV/MD5 可选（有商户用商户，否则总部）',
          '选择 PG 时自动填 MID 与掩码 API Key（前3+*****）；掩码不作为密钥保存'
        ],
        TH: [
          'ผูก PG ร้านค้า: มีทั้ง MID+API Key จะใช้ก่อนค่าสำนักงานใหญ่(PG)',
          'มีอย่างเดียวใช้ค่า HQ; IV/MD5 ไม่บังคับ (มีของร้านใช้ของร้าน ไม่มีใช้ HQ)',
          'เลือก PG แล้วเติม MID และ API Key แบบปิดบัง (3 ตัวแรก+*****) อัตโนมัติ — ไม่บันทึกค่า mask เป็นความลับ'
        ]
      }
    },
    {
      version: '2.4',
      kind: 'minor',
      date: '2026-07-20',
      items: {
        KO: [
          'JPAY pay_notifyurl·pay_callbackurl — 가맹 JPAY 수신통보 URL(노티미들웨어)을 PG에 그대로 송부하도록 7/3 이전 방식 복원',
          '노티미들웨어 수신 후 ICOPAY 릴레이 구조 복구(외부 URL을 cbJpay/rsJpay로 강제 치환하지 않음)'
        ],
        EN: [
          'JPAY pay_notifyurl/pay_callbackurl — restore pre-7/3 behavior: send merchant JPAY notify-middleware URLs to PG as-is',
          'Restore MW → ICOPAY relay (no forced rewrite of external URLs to cbJpay/rsJpay)'
        ],
        JP: [
          'JPAY pay_notifyurl·pay_callbackurl — 加盟JPAY受信URL(ノティMW)をPGへそのまま送る7/3以前方式を復元',
          'ノティMW受信後ICOPAYリレーを復旧（外部URLのcbJpay/rsJpay強制置換なし）'
        ],
        CH: [
          'JPAY pay_notifyurl·pay_callbackurl — 恢复 7/3 前方式：将商户 JPAY 通知中间件 URL 原样发给 PG',
          '恢复中间件接收后转发 ICOPAY（不再强制改为 cbJpay/rsJpay）'
        ],
        TH: [
          'JPAY pay_notifyurl·pay_callbackurl — กู้คืนแบบก่อน 7/3 ส่ง URL แจ้งเตือน JPAY (middleware) ไป PG ตามเดิม',
          'กู้คืน MW รับแล้ว relay ไป ICOPAY (ไม่บังคับเปลี่ยนเป็น cbJpay/rsJpay)'
        ]
      }
    },
    {
      version: '2.3',
      kind: 'minor',
      date: '2026-07-20',
      items: {
        KO: [
          'JPAY URL·인라인 결제 — 시스템 ingress(cbJpay/rsJpay) 수신 허용 복구(가맹 노티미들웨어 외부 URL 강제 치환 후 복귀·거래 반영)',
          'rsJpay는 RESULT·cbJpay는 CALLBACK으로 처리 — 주문 기반 가맹 해석 및 노티미들웨어 리다이렉트 기존 흐름 유지'
        ],
        EN: [
          'JPAY URL/inline pay — restore system ingress (cbJpay/rsJpay) accept path after merchant notify-middleware URL rewrite',
          'rsJpay=RESULT, cbJpay=CALLBACK — keep order-based merchant resolve and redirect to notify middleware'
        ],
        JP: [
          'JPAY URL・インライン決済 — システム ingress(cbJpay/rsJpay) 受信を復旧（加盟店ノティMW外部URL置換後の復帰・取引反映）',
          'rsJpay=RESULT・cbJpay=CALLBACK — 注文による加盟店特定とノティMWリダイレクトの従来流れを維持'
        ],
        CH: [
          'JPAY URL/内嵌支付 — 恢复系统 ingress(cbJpay/rsJpay) 接收（商户通知中间件外域 URL 替换后的回跳与入账）',
          'rsJpay=RESULT、cbJpay=CALLBACK — 保持按订单解析商户并跳转通知中间件的原流程'
        ],
        TH: [
          'JPAY URL/อินไลน์ — กู้คืนการรับ ingress ระบบ (cbJpay/rsJpay) หลังแทนที่ URL แจ้งเตือนภายนอก',
          'rsJpay=RESULT, cbJpay=CALLBACK — คงการระบุร้านจากออเดอร์และ redirect ไป notify middleware'
        ]
      }
    },
    {
      version: '2.2',
      kind: 'minor',
      date: '2026-07-16',
      items: {
        KO: [
          '결제대행사(내부 PG) 연동 확장 — 카드인증(3DS/NONE)·통합 구독(정기결제) MIT 경로 (가맹·구매자 화면은 ICOPAY 중립)',
          '가맹 API 배포문서 — 해당 가맹에 활성화된 기능(정기결제·챗봇결제·분할결제) 매뉴얼만 노출',
          '운영 배포 자동화(Deploy-Prod) · 재시작 다운타임 단축(서비스 유지 중 준비 → 교체)',
          '본사·가맹 카드인증 설정(본사 기본 THREE_DS · 가맹 FOLLOW_HQ) URL·API 동일 적용',
          '버전 정책: 결제대행사 추가·신규 PG 연동 시 마이너 버전 +0.1 필수'
        ],
        EN: [
          'Expanded internal PG integration — card auth (3DS/NONE) & unified subscription MIT (merchant/buyer UI stays ICOPAY-neutral)',
          'Merchant API deploy docs — show only manuals for enabled features (subscription, chatbot pay, split pay)',
          'Production deploy automation (Deploy-Prod) & shorter restart downtime (prep while live, then switch)',
          'HQ/merchant card-auth settings (HQ default THREE_DS · merchant FOLLOW_HQ) for URL + API',
          'Version policy: adding a payment gateway / new PG integration requires minor +0.1'
        ],
        JP: [
          '決済代行(内部PG)連携拡張 — カード認証(3DS/NONE)・統合サブスク MIT（加盟店・購入者画面は ICOPAY 中立）',
          '加盟店API配布ドキュメント — 有効機能(定期課金・チャットボット決済・分割)のマニュアルのみ表示',
          '本番デプロイ自動化(Deploy-Prod)・再起動ダウンタイム短縮',
          '本社・加盟店カード認証設定（本社既定 THREE_DS · 加盟 FOLLOW_HQ）を URL・API に同一適用',
          'バージョン方針: 決済代行追加・新規PG連携時はマイナー +0.1 必須'
        ],
        CH: [
          '扩展内部 PG 对接 — 卡认证(3DS/NONE)·统一订阅 MIT（商户/买家界面保持 ICOPAY 中性）',
          '商户 API 部署文档 — 仅展示已启用功能（订阅·聊天机器人支付·分期）手册',
          '生产部署自动化(Deploy-Prod)·缩短重启停机',
          '总部/商户卡认证设置（总部默认 THREE_DS · 商户 FOLLOW_HQ）统一用于 URL 与 API',
          '版本策略：新增支付通道/PG 对接时必须次版本 +0.1'
        ],
        TH: [
          'ขยายการเชื่อม PG ภายใน — ยืนยันบัตร(3DS/NONE)·subscription MIT รวม (UI ร้าน/ผู้ซื้อเป็น ICOPAY กลาง)',
          'เอกสาร Deploy Merchant API — แสดงเฉพาะคู่มือฟีเจอร์ที่เปิด (สมัครสมาชิก·แชทบอท·แบ่งงวด)',
          'อัตโนมัติ Deploy-Prod · ลด downtime ตอนรีสตาร์ท',
          'ตั้งค่ายืนยันบัตร HQ/ร้าน (HQ ค่าเริ่ม THREE_DS · ร้าน FOLLOW_HQ) ใช้กับ URL+API',
          'นโยบายเวอร์ชัน: เพิ่มช่องทางชำระ/PG ใหม่ ต้อง minor +0.1'
        ]
      },
      howTo: {
        KO: [
          {
            title: '1) 카드인증방식 (3DS / 2DS)',
            steps: [
              '본사: 본사정책 → 결제·URL → 결제 라우팅 탭 → 「결제창·카드인증 기본값」카드의 「카드인증방식 기본값」을 3DS(권장) 또는 2DS(비인증)로 저장합니다.',
              '가맹: 업체관리 → 해당 가맹 상세 → 「카드인증방식」에서 「본사정책 따름」 또는 직접 3DS/2DS를 선택합니다. 가맹이 직접 고르면 본사보다 우선합니다.',
              '적용 범위: 공개 URL결제·API 인라인 Checkout에 같은 실효값이 적용됩니다.',
              '예외: 통합 구독(정기결제) 초회 결제는 항상 3DS이며, 카드인증방식 설정과 무관합니다. 이후 정기 청구(MIT)는 고객 창 없이 진행됩니다.',
              '가맹·구매자 화면·API 응답에는 운영 PG 이름이 나오지 않으며 항상 ICOPAY로 표시됩니다.'
            ]
          },
          {
            title: '2) 통합 구독(정기결제) API',
            steps: [
              '본사: 결제로직·API연동에서 구독 기능을 켜고, 가맹 바인딩에 구독 가능 운영 PG가 있어야 합니다.',
              '가맹: 업체 상세 → 「JPAY API 구독」사용 = Y (화면 명칭과 무관하게 ICOPAY 통합 subscription API를 씁니다).',
              '연동: 가맹점API(또는 본사 API배포문서)의 「통합 구독」엔드포인트 — prepare → embed-checkout-subscribe → status / cancel.',
              '초회: 고객 3DS 인증 후 토큰 저장 → 이후 회차는 스케줄러가 MIT로 청구합니다.',
              '가맹에 구독이 OFF이면 배포문서·체크리스트에 구독 안내가 나타나지 않습니다.'
            ]
          },
          {
            title: '3) 가맹 API 배포문서 — 활성 기능만 보기',
            steps: [
              '본사 미리보기: 연동·배포 → 가맹 API 출시 → API 문서(또는 본사정책 경로의 API배포문서)에서 가맹을 선택합니다.',
              '가맹 공식 문서: 가맹 로그인 → 업체관리 → 가맹점API.',
              '「활성화된 기능 안내」에는 그 가맹에 켜진 항목만 표시됩니다 — 정기결제 / 챗봇결제 / 분할결제.',
              '챗봇: 업체 상세 「챗봇결제 사용」= Y → 챗봇관리·챗봇결제 URL·위젯만 안내. 구독·분할 매뉴얼과 섞어 배포하지 마세요.',
              '분할: 「분할결제 사용여부」= Y → 분할관리·분할결제 URL만 안내. 일반 Checkout·구독 API와 별개입니다.',
              '미사용 기능 매뉴얼을 메일·ZIP으로 일괄 배포하면 혼란이 생기므로, 로그인 후 가맹점API 화면을 공식 문서로 사용하세요.'
            ]
          },
          {
            title: '4) 운영 배포 (자동화)',
            steps: [
              '개발 완료 후 에이전트에게 「배포해」라고 요청합니다. (자격증명: PC의 .pg-deploy/credentials.env)',
              '순서: bootJar → JAR 업로드(옛 서버 유지) → SQL(있을 때) → 재시작 → Started 확인.',
              '자동화 실패 시: JAR·SQL은 수동 FTP/적용 후 서버에서 ./restart-pg-app.sh 로 재시작하면 됩니다.',
              '다운타임은 재시작 구간만 짧습니다. 업로드 중에는 기존 프로세스가 계속 서비스합니다.'
            ]
          },
          {
            title: '5) 플랫폼 버전 (이 탭)',
            steps: [
              '라이브 버전·변경 요약·사용 방법은 본사정책 → 플랫폼 → 업데이트 내용에서 확인합니다. 탭만 바꿔도 동일 허브입니다.',
              '결제대행사(PG)를 새로 추가·연동하면 반드시 마이너 +0.1 (예: 2.2 → 2.3) 하고 이 탭에 기록합니다.'
            ]
          }
        ],
        EN: [
          {
            title: '1) Card authentication (3DS / 2DS)',
            steps: [
              'HQ: HQ Policy → Payment & URL → Payment routing → Card auth defaults card → set Card auth default to 3DS (recommended) or 2DS.',
              'Merchant: Company detail → Card auth = Follow HQ or choose 3DS/2DS (merchant choice wins).',
              'Applies to public URL pay and API inline checkout with the same effective value.',
              'Exception: subscription first charge is always 3DS; later MIT charges have no customer window.',
              'Merchant/buyer UI and APIs always show ICOPAY — never the operational PG name.'
            ]
          },
          {
            title: '2) Unified subscription API',
            steps: [
              'Enable subscription at HQ payment/API config and ensure an operational subscription-capable PG binding.',
              'Merchant: turn subscription use ON; use unified /checkout/subscription/* endpoints from Merchant API docs.',
              'Flow: prepare → embed-checkout-subscribe → status/cancel; first 3DS then scheduled MIT.',
              'If subscription is OFF for the merchant, subscription docs are hidden from the deploy kit.'
            ]
          },
          {
            title: '3) Feature-gated merchant API docs',
            steps: [
              'HQ preview: Merchant API deploy docs — select merchant. Merchant: Company → Merchant API.',
              '“Enabled features” lists only subscription / chatbot / split pay when each flag is ON.',
              'Do not hand out manuals for features the merchant does not use — use the in-app portal as the official doc.'
            ]
          },
          {
            title: '4) Production deploy',
            steps: [
              'Ask the agent “배포해”. Order: bootJar → upload JAR (old process stays up) → SQL if any → restart → Started.',
              'Fallback: upload JAR/SQL manually, then ./restart-pg-app.sh on the server.'
            ]
          },
          {
            title: '5) Platform version (this tab)',
            steps: [
              'Live version and how-to live under HQ Policy → Platform → Release notes (same hub tabs).',
              'Adding a new PG always requires minor +0.1 and a note here.'
            ]
          }
        ],
        JP: [
          {
            title: '1) カード認証（3DS / 2DS）',
            steps: [
              '本社: 本社ポリシー → 決済・URL → 決済ルーティング → 「決済画面・カード認証既定」で設定。',
              '加盟店: 業者詳細で「本社に従う」または 3DS/2DS を選択（加盟店優先）。',
              'URL決済・APIインラインに同一実効値。サブスク初回は常に3DS。',
              '画面・APIは常に ICOPAY 表記（運用PG名は非表示）。'
            ]
          },
          {
            title: '2) 統合サブスク API',
            steps: [
              '本社でサブスクON・運用PGバインド確認。加盟店でサブスク使用=Y。',
              'prepare → embed-checkout-subscribe → status/cancel。初回3DS後 MIT。',
              'OFFの加盟店にはサブスク文書を出さない。'
            ]
          },
          {
            title: '3) 機能別ドキュメント',
            steps: [
              '加盟店API画面の「有効機能」に定期・チャットボット・分割のみ表示。',
              '未使用機能マニュアルは配布しない。'
            ]
          },
          {
            title: '4) 本番デプロイ',
            steps: [
              '「배포해」で自動化。失敗時は JAR/SQL 手動後 ./restart-pg-app.sh。'
            ]
          },
          {
            title: '5) バージョン',
            steps: [
              '本タブで確認。PG追加時はマイナー +0.1 必須。'
            ]
          }
        ],
        CH: [
          {
            title: '1) 卡认证（3DS / 2DS）',
            steps: [
              '总部：总部政策 → 支付·URL → 支付路由 → 「支付窗·卡认证默认」中设置卡认证默认值。',
              '商户：商户详情选择「跟随总部」或 3DS/2DS（商户优先）。',
              '适用于 URL 支付与 API 内联；订阅首笔始终 3DS。',
              '界面与 API 恒为 ICOPAY，不显示运营 PG 名。'
            ]
          },
          {
            title: '2) 统一订阅 API',
            steps: [
              '总部开启订阅并配置可用 PG；商户开启订阅使用。',
              'prepare → embed-checkout-subscribe → status/cancel；首笔 3DS 后 MIT。',
              '未开启订阅的商户不展示订阅文档。'
            ]
          },
          {
            title: '3) 按功能展示文档',
            steps: [
              '商户 API 页「已启用功能」仅显示已打开的订阅/聊天机器人/分期。',
              '勿向未开通功能的商户发放对应手册。'
            ]
          },
          {
            title: '4) 生产部署',
            steps: [
              '对代理说「배포해」；失败则手动上传 JAR/SQL 后执行 ./restart-pg-app.sh。'
            ]
          },
          {
            title: '5) 版本',
            steps: [
              '在本页查看。新增 PG 必须次版本 +0.1。'
            ]
          }
        ],
        TH: [
          {
            title: '1) ยืนยันบัตร (3DS / 2DS)',
            steps: [
              'HQ: นโยบาย → การชำระ·URL → เส้นทางชำระเงิน → การ์ดค่าเริ่มต้นหน้าต่างชำระ/ยืนยันบัตร',
              'ร้าน: รายละเอียดร้าน เลือกตาม HQ หรือ 3DS/2DS (ร้านมาก่อน)',
              'ใช้กับ URL pay และ API inline; งวดแรกของ subscription เสมอ 3DS',
              'UI/API เป็น ICOPAY เสมอ ไม่โชว์ชื่อ PG ปฏิบัติการ'
            ]
          },
          {
            title: '2) API สมัครสมาชิกรวม',
            steps: [
              'เปิดที่ HQ + ผูก PG; ร้านเปิดใช้ subscription',
              'prepare → embed-checkout-subscribe → status/cancel แล้ว MIT',
              'ถ้าปิด จะไม่แสดงเอกสาร subscription'
            ]
          },
          {
            title: '3) เอกสารตามฟีเจอร์',
            steps: [
              'หน้า Merchant API แสดงเฉพาะฟีเจอร์ที่เปิด (สมัคร/แชทบอท/แบ่งงวด)',
              'อย่าแจกคู่มือฟีเจอร์ที่ร้านไม่ได้ใช้'
            ]
          },
          {
            title: '4) Deploy ผลิต',
            steps: [
              'สั่ง「배포해」; ถ้าล้มเหลว อัปโหลด JAR/SQL แล้ว ./restart-pg-app.sh'
            ]
          },
          {
            title: '5) เวอร์ชัน',
            steps: [
              'ดูในแท็บนี้ เมื่อเพิ่ม PG ต้อง minor +0.1'
            ]
          }
        ]
      }
    },
    {
      version: '2.0',
      kind: 'major',
      date: '2026-07',
      items: {
        KO: [
          '관리자 메뉴 허브 통합 — 본사정책·연동·배포 중심 구조 (기존 화면·API·권한 키 유지)',
          'ICOPAY 통합 checkout·가맹 API — pgVendor ICOPAY 중립 경로 (/checkout/{업체코드} 등)',
          '다중 PG 라우팅·통합 결제내역·통합정산 UI 정비',
          'JPAY·ChillPay 등 PG명은 통합 기능에서 제거 — JPAY 전용 기능만 명시적 표기',
          '운영·가맹점 매뉴얼 V2.0 및 5개 언어(i18n) 반영',
          '본사정책 대메뉴명(띄어쓰기 없음)·플랫폼 메뉴를 AI·챗봇 아래로 배치',
          '본사정책 > 플랫폼 > 업데이트 내용 탭 (버전 히스토리)'
        ],
        EN: [
          'Admin menu hub layout — HQ policy & integration/deploy (legacy screens, APIs, permissions preserved)',
          'Unified ICOPAY checkout & merchant API — neutral paths, pgVendor always ICOPAY',
          'Multi-PG routing, integrated payment & settlement UI improvements',
          'PG vendor names removed from unified flows; JPAY-only features explicitly labeled',
          'Operator & merchant manuals V2.0 with 5-language i18n',
          'HQ Policy menu label (본사정책); Platform hub placed below AI & Chatbot',
          'HQ Policy > Platform > Release notes tab'
        ],
        JP: [
          '管理メニューハブ統合 — 本社ポリシー・連携/デプロイ中心（既存画面・API・権限キー維持）',
          'ICOPAY統合checkout・加盟店API — 中立パス、pgVendorは常にICOPAY',
          'マルチPGルーティング・統合決済・統合精算UI改善',
          '統合機能からPG名を削除 — JPAY専用機能のみ明示',
          '運用・加盟店マニュアル V2.0 · 5言語i18n',
          '本社ポリシー表記・プラットフォームをAI・チャットボットの下に配置',
          '本社ポリシー > プラットフォーム > アップデート内容タブ'
        ],
        CH: [
          '管理员菜单 hub 整合 — 总部政策·联动/部署（保留原有画面·API·权限键）',
          'ICOPAY 统一 checkout 与商户 API — 中性路径，pgVendor 恒为 ICOPAY',
          '多 PG 路由·整合支付·整合结算 UI 优化',
          '统一流程去除 PG 名称 — 仅 JPAY 专用功能显式标注',
          '运营·商户手册 V2.0 · 五语 i18n',
          '总部政策菜单名·平台置于 AI 与聊天机器人下方',
          '总部政策 > 平台 > 更新内容标签页'
        ],
        TH: [
          'รวมเมนู hub — นโยบาย HQ·เชื่อมต่อ/ใช้งานจริง (คงหน้าจอ·API·สิทธิ์เดิม)',
          'ICOPAY checkout รวม·Merchant API — เส้นทางกลาง pgVendor เป็น ICOPAY',
          'Multi-PG routing·รายการชำระรวม·UI ชำระรวม',
          'เอา PG name ออกจาก flow รวม — ระบุ JPAY-only ชัดเจน',
          'คู่มือ V2.0 · i18n 5 ภาษา',
          'เมนูนโยบาย HQ (본사정책)·วางแพลตฟอร์มใต้ AI & Chatbot',
          'นโยบาย HQ > แพลตฟอร์ม > แท็บประวัติอัปเดต'
        ]
      }
    }
  ];

  function locale() {
    if (global.PG_UI_I18N && typeof global.PG_UI_I18N.getLocale === 'function') {
      return String(global.PG_UI_I18N.getLocale() || 'KO').toUpperCase();
    }
    return 'KO';
  }

  function L(key, ko, en, jp, ch, th) {
    var loc = locale();
    if (loc === 'EN') return en || ko;
    if (loc === 'JP') return jp || ko;
    if (loc === 'CH') return ch || ko;
    if (loc === 'TH') return th || ko;
    return ko;
  }

  function esc(s) {
    return String(s == null ? '' : s).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/"/g, '&quot;');
  }

  function kindLabel(kind) {
    if (kind === 'major') {
      return L('major', '메이저', 'Major', 'メジャー', '主版本', 'หลัก');
    }
    return L('minor', '마이너', 'Minor', 'マイナー', '次版本', 'ย่อย');
  }

  function renderHowTo(r, loc) {
    if (!r.howTo) return '';
    var blocks = r.howTo[loc] || r.howTo.KO || [];
    if (!blocks.length) return '';
    var h = '<div class="card-body border-top bg-light-subtle py-3">'
      + '<div class="fw-semibold text-body mb-2">' + esc(L('howto',
        '사용 방법',
        'How to use',
        '使い方',
        '使用方法',
        'วิธีใช้')) + '</div>';
    blocks.forEach(function (b) {
      h += '<div class="mb-3">'
        + '<div class="text-body fw-semibold small mb-1">' + esc(b.title || '') + '</div>'
        + '<ol class="mb-0 ps-3">';
      (b.steps || []).forEach(function (step) {
        h += '<li class="mb-1">' + esc(step) + '</li>';
      });
      h += '</ol></div>';
    });
    h += '</div>';
    return h;
  }

  function renderHtml() {
    var loc = locale();
    var h = '<div class="icopay-release-notes text-muted small">'
      + '<div class="d-flex flex-wrap align-items-center gap-2 mb-3">'
      + '<span class="badge bg-primary fs-6">ICOPAY V' + esc(CURRENT_LIVE) + '</span>'
      + '<span class="text-body">' + esc(L('live', '라이브 버전', 'Live version', 'ライブ版', '正式版', 'เวอร์ชันใช้งาน')) + '</span>'
      + '</div>'
      + '<p class="mb-2">' + esc(L('policy',
        '큰 변화는 메이저 버전(2.0, 3.0…)으로, 소소한 변경은 마이너(2.1, 2.2…)로 기록합니다.',
        'Major releases (2.0, 3.0…) for large changes; minor releases (2.1, 2.2…) for small updates.',
        '大きな変更はメジャー(2.0, 3.0…)、小さな変更はマイナー(2.1, 2.2…)で記録します。',
        '重大变更用主版本(2.0、3.0…)，小变更用次版本(2.1、2.2…)。',
        'การเปลี่ยนแปลงใหญ่เป็น major (2.0, 3.0…) การเปลี่ยนเล็กน้อยเป็น minor (2.1, 2.2…)')) + '</p>'
      + '<p class="mb-3 text-body">' + esc(L('pgBump',
        '결제대행사(PG)를 새로 추가·연동할 때는 반드시 마이너 버전을 +0.1 합니다. (예: 2.2 → 2.3). 본 탭에 릴리스 노트·사용 방법을 함께 기록합니다.',
        'When adding or integrating a new payment gateway (PG), always bump the minor version by +0.1 (e.g. 2.2 → 2.3) and record notes and how-to here.',
        '決済代行(PG)を新規追加・連携するときは必ずマイナーを +0.1（例: 2.2 → 2.3）し、本タブに記録します。',
        '新增或对接支付通道(PG)时，必须将次版本 +0.1（例: 2.2 → 2.3），并在本页记录。',
        'เมื่อเพิ่ม/เชื่อม PG ใหม่ ต้องขึ้น minor +0.1 เสมอ (เช่น 2.2 → 2.3) และบันทึกในแท็บนี้')) + '</p>';

    RELEASES.forEach(function (r) {
      var items = (r.items && r.items[loc]) || r.items.KO || [];
      h += '<div class="card mb-3 border-secondary-subtle"><div class="card-header py-2 d-flex flex-wrap align-items-center gap-2">'
        + '<strong class="text-body">V' + esc(r.version) + '</strong>'
        + '<span class="badge bg-secondary-subtle text-secondary">' + esc(kindLabel(r.kind)) + '</span>'
        + '<span class="text-muted">' + esc(r.date) + '</span></div><ul class="list-group list-group-flush">';
      items.forEach(function (line) {
        h += '<li class="list-group-item py-2 small">' + esc(line) + '</li>';
      });
      h += '</ul>' + renderHowTo(r, loc) + '</div>';
    });
    h += '</div>';
    return h;
  }

  function mount(root) {
    if (!root) return;
    root.innerHTML = renderHtml();
  }

  global.ICOPAY_PLATFORM_RELEASE = {
    currentLiveVersion: CURRENT_LIVE,
    releases: RELEASES,
    renderHtml: renderHtml,
    mount: mount
  };
}(typeof window !== 'undefined' ? window : this));
