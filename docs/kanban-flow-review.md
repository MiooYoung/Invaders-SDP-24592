# Kanban 流动与质量实践复盘 / Kanban Flow and Quality Review (KAN-21)

> **状态 / Status：中期版本 / Interim.** 数据截至 2026-12-04 02:00（Asia/Seoul）。KAN-21 依赖 KAN-19（集成候选版本的构建与回归），KAN-19 仍为"待办"，因此集成回归部分待 KAN-19 完成后补充。
> Data as of 2026-12-04 02:00 (Asia/Seoul). KAN-21 depends on KAN-19 (integration build and regression run), which is still To Do, so the integration-regression section must be refreshed once KAN-19 is done.
>
> 来源 / Sources: Jira project KAN (38 work items, status changelog, time-tracking fields, comments) and the pull requests, reviews and comments of `clover0409/Invaders-SDP-24592` (#1–#22).
> 样本很小（22 个 PR、7 名成员、约 10 周），下列数字只描述本项目发生了什么，不能当作因果证明。
> The sample is small (22 PRs, 7 people, about 10 weeks). The numbers describe what happened in this project; they are not causal proof.

## 1. 估算与实际工时 / Estimates and actual effort

| 项目 / Item | 数值 / Value |
| --- | --- |
| 带初始估算的任务 / Tasks with an original estimate (in the description) | 25 of 30 tasks + 1 subtask |
| 估算合计 / Sum of estimates | 98 active person-hours |
| 填写了 Jira 时间跟踪字段的工作项 / Items with Jira time-tracking fields filled in | **0 of 38** |
| 工作日志 / Work logs | **0** |
| 记录的等待或阻塞时间 / Recorded waiting or blocking time | **0**（没有 Flagged 记录 / no item was ever flagged） |

**缺少数据 / Missing data:** 实际工时、等待时间、阻塞原因都没有记录，所以**无法计算估算偏差**。估算只写在描述正文里，没有填入 Original Estimate 字段。
Actual effort, waiting time and blocker causes were never recorded, so **estimate variance cannot be calculated**. Estimates exist only in description text, not in the Original Estimate field.

## 2. 看板流动 / Board flow

- **计划日期 / Planned targets:** 25 个任务的目标日期在 2026-11-04 到 2026-12-08 之间。截至 12-04，有 24 个已过目标日期，其中 0 个完成；之后截止日期被统一改为 12-06 至 12-08。
  25 tasks had target dates from 2026-11-04 to 2026-12-08. By 12-04, 24 were past their target and none of those was done; due dates were later reset in bulk to 12-06 – 12-08.
- **状态长期不动 / Statuses did not move:** 看板 11-03 建立后，到 11-25 之前没有任何状态变化，而同期 GitHub 上有 PR #14、#15、#16 在开发和评审。Jira 落后于实际工作。
  After the board was set up on 11-03, no status changed until 11-25, while PRs #14, #15 and #16 were being built and reviewed on GitHub. Jira lagged the real work.
- **事后补录 / Recorded after the fact:** KAN-31–38 都在 12-03 20:40 前后创建；KAN-32、33、34 在同一分钟内创建并关闭，而对应的 PR #14、#15 早在 11-23、11-26 就已合并。
  KAN-31–38 were all created around 12-03 20:40. KAN-32, 33 and 34 were created and closed in the same minute, although their PRs (#14, #15) had merged on 11-23 and 11-26.
- **反复打开 / Reopened:** KAN-3（Done → To Do）、KAN-8（In Progress → Done → To Do，1 分钟内）、KAN-30（To Do → Done → To Do）。看起来是误操作或"完成"标准不清楚。
  KAN-3, KAN-8 (within one minute) and KAN-30 moved to Done and back. These look like misclicks or an unclear definition of done.
- **在制品 / Work in progress:** 截至 12-04 有 13 项"正在进行"，团队 7 人，平均每人约 2 项同时进行。没有设置 WIP 上限。
  13 items are In Progress for 7 people (about 2 each). There is no WIP limit.
- **完成情况 / Done:** 38 项中 4 项完成（KAN-31–34），13 项进行中，21 项待办。
  4 of 38 items are done, 13 in progress, 21 to do.

## 3. PR 流动 / Pull request flow

| PR 类型 / Kind | PR | 从创建到合并 / Created → merged | 首次他人反馈 / First non-author feedback |
| --- | --- | --- | --- |
| 文档 / Docs | #1, #2, #4, #13 | 0.1 – 0.5 h | 仅 #4 有（0.3 h）/ only #4 (0.3 h) |
| 3.1–3.7 基线 / Baseline | #5 – #11 | 74 h（同时合并 / merged together） | 41 – 71 h |
| 功能 / Features | #14, #15, #16 | 278 h, 182 h, 158 h | 278 h, 120 h, 144 h |
| 仍开放 / Still open | #17 – #22 | — | 124 – 138 h（#21: 4 h；#22: 尚无 / none yet） |

- 功能 PR 平均要等 **5 – 6 天** 才收到第一条他人反馈；收到反馈后通常很快就合并或修改。等待评审是周期时间里最长的部分。
  Feature PRs waited **5 – 6 days** for the first non-author feedback; once feedback arrived, merging or fixing followed quickly. Waiting for review was the longest part of the cycle time.
- 没有他人反馈就合并的：#1、#2、#3、#12、#13（文档、同步、回滚）。#2 合并后 24 分钟就被 #3 回滚。所有代码 PR（#5–#11、#14–#16）合并前都至少有一位非作者评审。
  Merged without non-author feedback: #1, #2, #3, #12, #13 (docs, sync, revert). #2 was reverted by #3 24 minutes after merging. Every code PR (#5–#11, #14–#16) had at least one non-author reviewer before merging.

## 4. 评审发现与缺陷 / Review findings and defects

| 来源 / Where | 发现 / Finding | 类型 / Kind | 结果 / Outcome |
| --- | --- | --- | --- |
| #19 评审 / review (wrxtzk) | 档案读到未知成就 ID 时抛异常，整个档案被当成损坏，违反需求 3.9 / Unknown achievement IDs made the whole profile count as corrupt, against requirement 3.9 | 真实缺陷 / Real defect | 已修复：未知 ID 被保留 / Fixed: unknown IDs are kept (2026-12-04) |
| #20 评审 / review (wrxtzk) | 为通过测试削弱了原有断言 / Existing test assertions were weakened to fit the change | 测试质量 / Test quality | 已修复：恢复原断言，另写装饰测试 / Fixed: original assertions restored, separate cosmetic tests |
| #20 评审 / review | 装备后无法卸下 / Cosmetics could not be unequipped | 体验 / UX | 已修复：机库按 1、2 切换 / Fixed: keys 1 and 2 in the Hangar |
| #18、#19 | 分支里带着已合并 #15 的重复提交，与 main 冲突 / Branches carried duplicate commits of already-merged #15 and conflicted with main | 流程 / Process | 已 rebase / Rebased |
| #16 与 #19 / with #19 | 两个 PR 改了同一个枚举和 `achievement.count` 默认值 / Both changed the same enum and `achievement.count` fallback | 合并协调 / Coordination | 已在 #19 中统一 / Reconciled in #19 |
| #15 | 合并前补了一次修复（生存模式 Esc 残留与截止帧）/ A fix was added before merge (survival Escape carryover and deadline frame) | 合并前发现 / Found before merge | 已合并 / Merged |
| #19 说明 / description | 关机压力测试在 Windows 上偶发超时（80 个快照只写出 75–77 个），在未改动的 #15 上也能复现 / The shutdown stress test intermittently times out on Windows (75–77 of 80 snapshots written), also on unmodified #15 | 不稳定测试 / Flaky test | **未处理，没有工作项 / Open, no work item** |

**缺少数据 / Missing data:** Jira 里没有缺陷类型的工作项，合并后发现的**回归缺陷数量无法统计**。上表只包含 PR 评论里能看到的问题。
There is no bug issue type in Jira, so **regression defects found after merging cannot be counted**. The table lists only what is visible in PR comments.

## 5. 建议 / Recommendations

每条建议都写了依据和适用范围。 / Each recommendation states its evidence and limits.

1. **记录实际工时 / Log actual time.** 依据：38 项中 0 项有工时，估算偏差无法计算（第 1 节）。做法：完成卡片时在 Jira 填 Time spent，并用 Flag 标记阻塞。适用范围：只在团队愿意每次花约 1 分钟填写时有效。
   Evidence: 0 of 38 items have time logged (section 1). Fill in Time spent when closing a card and flag blockers. Only useful if the team spends about a minute per card on it.
2. **PR 和卡片一起移动 / Move the card with the PR.** 依据：看板三周没有变化，而 PR 在推进；完成的卡片是事后补录的（第 2 节）。做法：开 PR 时把卡片移到"进行中"，合并时移到"已完成"，并在 PR 标题里写卡片编号（#21、#22 已经这样做）。
   Evidence: the board did not move for three weeks while PRs progressed, and done cards were recorded afterwards (section 2). Move the card when the PR opens and merges, and put the key in the PR title, as #21 and #22 already do.
3. **评审设定 48 小时目标 / Aim for first review within 48 hours.** 依据：功能 PR 首次反馈要 5–6 天，而 #21 在 4 小时内就得到反馈（第 3 节）。限制：只有 8 个功能 PR，而且期中、考试周可能是主要原因，不一定是流程问题。
   Evidence: feature PRs waited 5–6 days for the first feedback, while #21 got it in 4 hours (section 3). Limit: only 8 feature PRs, and exam weeks may explain much of the delay.
4. **合并后从 main 重新建分支 / Branch from main after a merge.** 依据：#18、#19 带着 #15 的重复提交，产生了冲突（第 4 节）。做法：依赖的 PR 合并后，先 `git rebase` 到最新 `main`，再继续。
   Evidence: #18 and #19 carried duplicate #15 commits and conflicted (section 4). After the PR you depend on merges, rebase onto the latest `main` before continuing.
5. **保留"非作者评审后才合并" / Keep non-author review before merging.** 依据：评审发现了真实缺陷（#19 档案兼容）和被削弱的测试（#20）；唯一未经评审的回滚发生在无评审的 #2 上（第 3、4 节）。限制：样本中评审发现的问题都比较小。
   Evidence: reviews caught a real defect (#19 profile compatibility) and weakened tests (#20); the only revert followed the unreviewed #2 (sections 3, 4). Limit: the issues found were all small.
6. **设置 WIP 上限 / Set a WIP limit.** 依据：13 项同时进行，24 项超过目标日期（第 2 节）。建议每人最多 2 项"进行中"。限制：没有工时数据，无法证明 WIP 是延期的原因。
   Evidence: 13 items in progress at once and 24 past target (section 2). Suggest at most 2 in progress per person. Limit: without effort data we cannot show WIP caused the delays.
7. **为不稳定测试开一张卡 / Open a card for the flaky test.** 依据：关机压力测试在 Windows 上偶发失败，目前没有工作项跟踪（第 4 节）。
   Evidence: the shutdown stress test intermittently fails on Windows and no work item tracks it (section 4).

## 6. 待 KAN-19 完成后补充 / To add after KAN-19

- 集成候选版本的提交 ID、构建与回归结果、整局验证结果 / Integration candidate commit, build and regression results, full-run checks.
- 届时重新统计第 2、3 节的数字 / Recount sections 2 and 3 at that point.
