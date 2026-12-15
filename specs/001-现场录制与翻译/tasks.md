# 任务台账｜现场录制与翻译
唯一动态状态真源；历史证据不等于RC验收。证据先落盘，每项即时回填。2026-12-15 阶段复盘更新：版本列同步 0.9.69(137)；T008 由 BLOCKED 转「受限进行中」（仅覆盖安装 + 用户自测，未签收）。
| Task | AC | 任务 | 状态 | 验收 | 版本 | 证据 | 下一步/原因 |
|---|---|---|---|---|---|---|---|
| T001 | AC-001 | 路径、快照、基线、诊断接线核实 | IMPLEMENTED | PARTIAL | 0.9.69 | @/docs/review/ALW001-第一批整改回执-2026-12-15.md; @/specs/001-现场录制与翻译/evidence/20261215-fix1/real-data-hash.txt | 观测已装机可收；真实数据前后哈希见回执§9 |
| T002 | AC-002 | 采集建连解耦、有序补发、轮换失败、代次、尾句及缺口 | REOPENED | PARTIAL | 0.9.69 | @/specs/001-现场录制与翻译/evidence/20261215-fix1/fault-injection.txt | 模型8/8；生产阻塞、20帧丢弃、flush竞态仍在；真机分段未注入 |
| T003 | AC-003 | 采样时间轴、SSE游标/复播、迟到排序及去重 | REOPENED | PARTIAL | 0.9.69 | @/specs/001-现场录制与翻译/evidence/20261215-fix1/reading-after.txt; @/specs/001-现场录制与翻译/evidence/20261215-fix1/sugg-after.txt; @/specs/001-现场录制与翻译/evidence/20261215-fix1/java-after.txt | 12-15改「最新在最上」+建议手动刷新，页面51条全绿；真机观感/尺寸NOT_RUN；迟到定稿排序仍按到达 |
| T004 | AC-004 | 双译幂等、关闭/旧轮/重放及错误契约 | REOPENED | PARTIAL | 0.9.69 | @/specs/001-现场录制与翻译/evidence/20261215-fix1/dual-after.txt; @/specs/001-现场录制与翻译/evidence/20261215-fix1/auth-probe.txt | 20/20模拟；401/403仅在8791成立，8781/8782为404；真机逐条双译未验 |
| T005 | AC-005 | 真配对、内容级归档/ACK、重试及非空数据安全 | REOPENED | PARTIAL | 0.9.69 | @/specs/001-现场录制与翻译/evidence/20261215-fix1/outbox-plan.txt; @/docs/risks.md | 新增证据：state.json长期TOKEN_WARMING/everSynced=false，本机从未上传成功；未配对未改 |
| T006 | AC-002,AC-003,AC-004,AC-005,AC-006 | 真实实现受影响回归、核心最小回归、页面状态/尺寸及失败反例 | TODO | NOT_RUN | - | - | 页面51+Java40+中继56为隔离证据；真机尺寸/抖动/反例未跑 |
| T007 | AC-007 | 独立定向审查、整改复验、实际Gradle冻结RC、指纹、中央检查 | TODO | NOT_RUN | - | - | 0.9.68/0.9.69为DEV覆盖安装非RC；本机无check-sdd.mjs，中央检查未运行 |
| T008 | AC-008,AC-002,AC-003,AC-004,AC-005,AC-006 | 授权后真机、非空升级/失败回退、用户实战签收 | IN_PROGRESS | PARTIAL | 0.9.69 | @/docs/handoff/HANDOFF.md §1.1 | 12-15获授权覆盖安装两次并保数据；用户自测两段(7/22条定稿)；未旁站、未签收 |
