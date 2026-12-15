# P001 / ALW-001｜仅网页端推进；Android 软件端暂停（2026-12-03 最新用户指令）

status: READY
task_id: SM-ALW001-20261203-N08-WEB-FIRST-E2E-APP-FROZEN
user_approved: true
approved_at: 2026-12-03
priority: 99
target_project: ALW-001
target_project_folder: alw-001-外语社交系统
project_root: /Users/zzymima0000/Developer/coding/1.Active/alw-001-外语社交系统
project_reader_id: 001
target_app_mode: WEB_LOCAL_ONLY
android_status: ON_HOLD
android_app_build_allowed: false
android_apk_install_allowed: false
android_code_changes_allowed: false
web_e2e_approval_gate: USER_ACCEPTANCE_REQUIRED
task_relation: SUPERSEDES_APP_SCOPE_ONLY
conversation_route: SAME_CONVERSATION_PREFERRED
instruction_file: /Users/zzymima0000/Developer/coding/1.Active/alw-001-外语社交系统/docs/plan/P001-N08-WebFirst-AppFreeze-DailyWeeklyE2E-20261203.md
web_source_file: /Users/zzymima0000/Developer/coding/1.Active/alw-001-外语社交系统/socialmate-web/index.html
routing_rules: /Users/zzymima0000/Developer/coding/1.Active/alw-001-外语社交系统/docs/relay/DESKTOP_GPT_START_HERE.md
gui_dispatch_completed: false
human_gate: WEB_E2E_ONLY_ANDROID_FROZEN
development_mode: SINGLE_MAIN_DEVELOPER_CONTINUOUS

send_text: 用户最新明确要求：立即暂停安卓软件端所有进一步开发，不要改 APK。请只在现有 socialmate-web 网页端继续完成每日复盘/每日复习、每周复盘/每周复习，以及表达→查询/课程→语音题库→GPT/豆包考试→成绩回填→薄弱点继承的完整 E2E；按 docs/plan/P001-N08-WebFirst-AppFreeze-DailyWeeklyE2E-20261203.md 执行并保留网页代码和资料。

## 必须立即执行的范围限制
- **Android 软件开发、构建、出包、覆盖安装、设备验收均暂停，直到用户另外明确授权。** 当前正式登记 0.9.67/vc135 只作冻结基线。
- **网页开发不停**：复用现有 `socialmate-web/index.html`，不另建项目，不覆盖现有有效内容和他人未提交工作。
- 每日/每周：查询与收藏、课程已学、错题合并去重→三种中文提示/英文作答固定语音题库→复制 GPT/豆包→按题号回填→次日/次周继承。
- 真实网页端到端未全部验证前，不得写全部 PASS，也不得声称可以迁移 App。
- 原先 N08 `SM-ALW001-20261115-N08-EXPRESSION-COURSE-REVIEW` 开发方案仍可作网页侧参考，但其中关于 Android 增量实施的授权**已被用户新指令撤销/冻结**，旧文档保留只读。
- 当前文件仅用于告知与任务流重新定界；GUI 转发未执行；不修改正式业务代码、不构建 APK、不 Git push。
