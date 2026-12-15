# 实现方案｜现场录制与翻译
引用 intent/spec/tasks；中央《轻量开发总规范》V1.5-R2及《任务状态与证据闭环规范》V1.4-R1。
## 基线与继承
正式 VERSION.md 0.9.67/vc135，登记构建e4329c1、SHA196d1de2…；第一批回执HEAD eb9768f1364875f9b91959a1cb0c3802f249e177；gradle候选0.9.68/136，构建未验证。先核实际dirty/untracked及并发，不覆盖。
原证据 docs/review/ALW001-现场录制链路故障诊断报告-2026-12-15.md、docs/review/ALW001-第一批整改回执-2026-12-15.md、.local/diag-1214/、.local/fix-1215/evidence/。72=页面30+Java40+中继新增2；中继56已含新增2，不合计128独立项。final-run.txt辅助类TimelineLegacy无main误调用清理执行脚本，不重造测试。历史证据只属当次源码。
继承AsrDiag、TimelineClock、SyncState、OutboxPlan、smDual*、阅读锚点、LocalServer及原有预算/配对。已查008《2026-11-22-可复用模块清单》M35 ASR桥接服务套件（ALW-001，B来源证据，原位适配），M10分层隔离测试骨架仅借鉴；006资产见spec。开工定向核最新版模块卡、原路径、版本/依赖，不搬整仓、不建公共包；未跨项目移植则复用反馈N/A，实际移植按008六字段回填。
## 执行顺序
T001预检→T002/003/004/005依赖内连续整改→T006定向回归→T007独立审查及集中候选构建→T008集中授权后真机。已接线日志先核计数语义/持久性，缺项补，不另开仅日志阶段。完成一项证据落盘、tasks即时回填、简报后继续。
1. AsrActivity.stream/rolloverClients/reconnectTrack/flushBuffered/bufferFrame/stopStreaming/onAsrEvent，AsrClient/TencentAsrClient：现有轮换在采集线程同步等建连，失败仅日志；重连先加client再flush，20帧约2秒缓存静默丢，腾讯上游错误只emit。解耦采集与连接管理，单飞及代次/session隔离、按采样帧序号有界发送队列，ready后原子交接，历史补发先于实时帧；按上游实际速率恢复，溢出记录缺失区间；已有20秒探活优先验证，勿因正常静默盲重连；无有效轨明确恢复或停录；尾部final有界等待归正确轮。诊断区分采集/入队/实际发送/失败/上游/显示/归档，不把入队当发送。缓存容量按实测决定，不保证长断网全部恢复。
2. TimelineClock保留，校验首个实际发送采样帧的偏移含补发、轮换ready、暂停与计费；应用层sessionId+generation+stable eventId+capture span。LocalServer.publishAsr/streamSse明确cursor/replay/过期游标缺口；handleLiveAsrEvent保留start/end并稳定按采集顺序插入，维持阅读锚点；不因250条清空去重，测试>256缓存、>250定稿、刷新、迟到、跨轮重放。不改历史原文与时间。
3. chatEnRun/chatEnBubble/vsTranslateMessage/smDualMaybeTranslate/smDualPump/smDualRun/smDualSetOn：手动自动共享会话/事件/方向幂等，关闭/暂停/结束/撤回同意清理待发，过期同意不请求，旧轮回调隔离，手动优先。核对DirectCloud/LocalServer与Mac gateway契约，区分本机随机token及归档配对令牌，N08翻译归档不可冒充现场调用。预算不变。
4. SessionArchive.flushAsync/drainOutbox/TokenProvider/effectiveToken/OutboxPlan/SyncState及AsrActivity配对：现有paired默认true、方法引用未体现真实配对；按文件名去重及dest.delete风险。真实状态与恢复，沿用Tailscale私有通道；ID+revision+hash、有效持久ACK才完成，冲突保留，不delete既有exported/原始文件，不误跳过新修订；测试超时、401刷新、重复、部分失败、重启、非空升级。32份真实备份仅只读比对，不再次补传真实队列。
## 隔离、回归、构建及回滚
DEV/QA只用隔离工作副本、临时端口、测试数据/凭据/配对/缓存/目录及假端点；不触真实SQLite/Key，不重启生产。新增独立DEV applicationId等标识需明确另批，正式 app.socialmate.dualmic及签名不改；本轮不装机。隔离不足记BLOCKED，集中授权。RC实际Gradle 0.9.68/vc136在独立输出路径构建，不覆盖PROD产物；记录实际命令退出码、build-record、源码commit+dirty/untracked指纹、签名、SHA256、内嵌HTML和新增类回读、目标设备。javac依赖桩不是Gradle。候选不改VERSION.md或登记正式版；内部CHANGELOG候选区，不伪造发布日；旧APK缺失则说明可核回滚来源未证实，不安装正式机。
回归继承72/56，只跑受影响真实实现及核心最小业务（非仅模型）；页面状态门禁九项、语音自测五项、媒体门禁仅实际触及连续播放；AFF逐按钮逐状态/尺寸/持久化失败反例。独立非主开发者定向审查并修复复验，按当前中央模型/Medium实际回读，不伪造；无独立渠道明确阻塞。中央check-sdd.mjs（可--git-risk只读）收尾，结构不等于产品PASS。
真机清单：优先Note12 Pro，正式OPPO PLG110不覆盖；列设备/包指纹、预算/真实ASR/AI、Tailscale/配对权限、数据保全及恢复、5/15/30分钟真人及断网/静默/暂停场景、预计影响。批准后才操作，覆盖安装守卫签名/版本/Key与库核对，禁止uninstall/pm clear；非空旧数据升级/回退在隔离副本与授权设备，失败不伤原数据，RC变更重新冻指纹与定向复验。用户签收不得代办。已批准桌面可执行项连续做，不每步等待审批。
回滚仅依据本轮改前字节/差异回退自有修改，保留并发改动；禁止整文件checkout、reset/clean、删历史或回写原会话。丢帧不可恢复则明确缺失区间。
## 源码及测试入口
android-poc/app/src/main/java/app/socialmate/dualmic/；android-poc/asr-bridge/src/server.js；socialmate-v1.2/index.html；socialmate-prototype/ai-gateway/server.mjs（仅必要契约，保护既有修改）。
.local/fix-1215/tests/dual-translate.test.mjs、reading-order.test.mjs、probe.mjs、tests/java/{DiagTests,OutboxPlanTest,LinkSimTest}.java；TimelineLegacy仅辅助类；android-poc/asr-bridge node --test；android-poc既有Gradle入口。新增受影响证据存本目录evidence/，tasks唯一状态。socialmate-web/及学习资料不动。
