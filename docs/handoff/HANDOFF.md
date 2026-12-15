# HANDOFF · SocialMate（ALW-001 外语社交系统）

> 2026-12-15 阶段复盘后交接 ｜ 分支 main ｜ 已装 **0.9.69(137)**（OPPO PLG110，DEV 候选覆盖安装，数据保留）
> 现役专项唯一入口：`specs/001-现场录制与翻译/` 四件套；状态只认 `tasks.md`。
> 复盘前原文：`docs/archive/handoff-20261215-pre-retro.md`；N08 课程线历史见该归档。

## 0. 常驻指针

- 架构 / 端口 / 版本 / 构建：`docs/architecture-facts.md` ｜ 风险：`docs/risks.md` ｜ 踩坑：`agent.md`
- 版本真源：项目根 `VERSION.md`（0.9.69 / vc137）｜ 历史流水：`009-软件管家/版本台账.md` §H
- SDD：`specs/001-现场录制与翻译/{intent,spec,plan,tasks}.md`；原则 `.specify/memory/constitution.md`
- 门禁 skill（项目根）：页面 `webview-page-state-guard-local-zh`｜语音 `android-voice-selftest-local-zh`｜卡片 `sm-card-regression-local-zh`｜复习卡 `n08-card-curation-guard-local-zh`｜媒体 `webview-media-control-guard-local-zh`｜覆盖安装 中央 `android-true-device-qa-orchestrator-local-zh`
- 组合服务：`bash socialmate-v1.2/service-all.sh health`（8790/8791/8781/8782）
- 真机取证：`node scripts/sm-cdp.mjs "<js>"`（adb forward + WebView DevTools，只连 127.0.0.1）；观测日志 `adb logcat -s SocialMateDiag`
- 出包：`cd android-poc && JAVA_HOME=/opt/homebrew/opt/openjdk@17 sh build-apk.sh`（产物 `app/build/outputs/apk/debug/app-debug.apk`）
- 设备：OPPO PLG110（`3B15CW00KND00000`，正式包装机机）；其余在线机不写死

## 1. 当前进展

### 1.1 本轮（2026-12-15）核心链路第一批整改 + 页面改版

- **观测（P0-1）**：新增 `AsrDiag.java` / `TimelineClock.java` / `SyncState.java` / `OutboxPlan.java`；`AsrActivity` 开录即 `setSink(Log.i SocialMateDiag)` + `setEnabled(diag_log)`，每 10 秒 `diag sum`；中继 `asr-bridge/src/server.js` 加同口径计数与 `[asr-diag] sum`（`ASR_DIAG=0` 可关）。
- **双译（P0-2）**：页面逐条自动翻译（中→英走 `draft-en`，英→中走 `translate`），稳定消息 ID 去重、并发 2、原气泡回填、8 秒超时可重试；关闭/interim/mock/重放不发请求。
- **阅读方向（P0-3 → 用户 12-15 改口径 P0-3b）**：**最新一句在最上面**（`smVisibleMessages` 降序 + `appendBubble` `afterbegin`），距顶 ≤40px 才跟随，下翻保留锚点，`回到最新 ↑` 浮层在底部。
- **接话建议**：改为**手动刷新**（`#suggRefresh` 四态：换一批 / 更新+红点 / 刷新中 / 重试），新建议只亮角标不替换内容。
- **同步提示（P0-4）**：`SyncState` 七态 + 页面 `smSyncPill`，`CONFIG` 在出网前判定。
- **时间轴（P1）**：录制时钟与计费时钟分离，轮换不再回到 300/300/300，重连保留累计偏移。
- **测试**：页面 51 条（双译 20 + 阅读 10 + 建议 21）、Java 40 条（Diag 27 + Outbox 5 + LinkSim 8）、中继新增 2 条（全量 56/56）。
- **装机**：0.9.67(135) → 0.9.69(137)，`install -r`，签名 `8e82a797…` 一致；`shared_prefs` 7 个、outbox 34 份、`socialmate_local.db` 均在。
- **用户真机自测两次**（我未旁观）：17:39 会话 7 条定稿（37 秒）、16:05 会话 22 条（81 秒）；`state.json` 已出现 `syncState=TOKEN_WARMING`。

### 1.2 历史（压成指针）

- 0.9.40–0.9.67：N08 表达页 / 课程索引 / 原地录音 / 粘贴片段 / 复习分块 → `docs/archive/handoff-20261215-pre-retro.md`
- 0.9.68(136)：第一批整改首包 → `docs/review/ALW001-第一批整改回执-2026-12-15.md`

## 2. 下一步

1. **看现场观感**：新句插入是否还有可感知跳动、建议区高度是否够两条、`回到最新` 是否挡手（用户手持 1–2 分钟即可）。
2. **归档上传未通**：`state.json` 一直 `syncState=TOKEN_WARMING` / `everSynced=false`（`tokenSource=device-pairing`）；按 `SyncState` 七态定位是未配对还是设备令牌换不到，**不得自动配对、不得补传真实队列**。
3. **T002–T007**：`tasks.md` 里 REOPENED/PARTIAL 的生产阻塞项（20 帧丢弃、flush 竞态、默认 `paired()`、文件名去重）逐条修；T008 真机每步要授权。
4. **现场三项指标**：译文 P95 ≤3 秒、断网 30 秒恢复 15 秒内出新标记、静音 90 秒不误重连——全 `NOT_RUN`。

## 3. 未完成 / NOT_RUN

- 真机：页面 `scrollWidth` 尺寸实测、建议区像素、`回到最新` 遮挡、译文 P95、断网恢复、静音不误重连 → 全 `NOT_RUN`。
- 归档上传：本机从未成功（`everSynced=false`），32/33 份一直 pending；**没修**，也没补传。
- 「录不全」根因：四类候选（WS 半开 / 重连不上行 / 轮换丢音 / 积压冲刷）只有模型级证据，**当晚属哪一类未知**；452.044 秒历史空档**未修复**，缺失对话**未恢复**。
- `tasks.md` T006/T007 `NOT_RUN`；T008 由 `BLOCKED` 改为「受限进行中」，仅覆盖安装 + 用户自测，未签收。
- 模型/档位无法自证：任务书写 GPT-6.3 Astra / Medium，一律记「未验证」。
- 版本登记：0.9.68/0.9.69 只有本机构建，无机构 build-record → `VERSION.md` 已更新但中央台账**未登记**（如实记未登记）。

## 4. 红线

- 详见 `docs/risks.md`；密钥只在服务端/Keystore；MOCK / 合成语音 / 编译通过**不得**写成真人验收。
- 预算：腾讯 ASR 2 元、P066 3 元/月、DeepSeek 1 元/日、豆包 2 元/日；不得擅自调大。
- 禁 `adb uninstall` / `pm clear` / 删 `shared_prefs` / 改配对 / 改密钥 / 补传真实队列 / 回写历史记录。
- 同一列表一个渲染入口；跨重载状态外置带 TTL；日期禁 UTC 截取。
- 页面顺序口径以用户 2026-12-15 明确要求为准：**最新在最上**（覆盖此前的「上旧下新」）。
- 发布 / 收费调用 / 推送需用户明确指令；`socialmate-web/` 与学习资料不动。

## 5. 三日流水

- 2026-12-13：无代码；HANDOFF 仅记候选与授权待定。
- 2026-12-14：现场使用（`sess_20261214T112759_0e3a43`，189 条，最长相邻定稿间隔 452.044s，结束时间由 `recoverStaleSession` 补写）。
- 2026-12-15：两份材料冲突校正 → 第一批整改（观测/双译/阅读/同步/时间轴）→ 0.9.68 装机 → 用户报「顺序乱、建议一直跳」→ 改最新在上 + 建议手动刷新 → 0.9.69 装机 → 用户自测两段（7 条 / 22 条）。

## 6. 接续提示词

读 §0–§6：现役 0.9.69(137) 已装 OPPO，页面为「最新在最上 + 建议手动刷新」，观测用 `adb logcat -s SocialMateDiag`。下一步先解 `TOKEN_WARMING` 归档上传与 `tasks.md` T002–T005，真机与付费每步需授权。