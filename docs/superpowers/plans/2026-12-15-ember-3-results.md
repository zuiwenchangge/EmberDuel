# 3.0 交付记录

[实施计划](2026-12-15-ember-3.md) · [玩法设计](../specs/2026-12-15-ember-duel-3-design.md)

项目目录未初始化 Git。保留 2.5 JAR 和所有经典存档。新远征模型与界面位于 src/com/it/zuiwen/ui/Raid*.java，数据库入口位于 src/com/it/zuiwen/db/JdbcSaves.java。

| 范围 | 验证结果 |
| --- | --- |
| 战斗 | RaidFightTest 通过，覆盖六套本职和三套混搭、状态、抽弃牌、预览及洗牌 |
| 地图 | RaidRouteTest 通过，三图各 256 个种子检查连通性，另外按固定种子 37 各跑第 5、15、20 层撤离 |
| 仓库 | RaidTest 通过，含投保返还、死亡、封印、切换副职、背包满格、强化读档 |
| SQLite | RaidStoreIT 通过，隔离临时账号、失效会话、旧版本写冲突、经典档不受影响 |
| 界面 | RaidIT 与 OpeningTest 通过，含鼠标点击节点、续玩、十张手牌、读取损坏快照后返回 |
| 发布 | 从 ZIP 解压，用包内 Java 运行 RaidStoreIT、RaidRouteTest、RaidIT 和 OpeningTest 全部通过。检查 JAR 与构建结果一致，未包含个人数据库或连接配置 |

首版测试中复现并修正了地图路标被同编号按钮覆盖、投保装备未复原出发强化值、无法出发时缺少原因和读取失败时行囊页面无法返回的问题。经典单机回归覆盖原地图、存档、战斗、职业、窗口内布局、本地登录、图鉴及迁移。需要专用凭据的 MySQL 集成测试与真实桌面窗口切换未运行。

扩展采用单机事件。暮鸦会根据玩家血量和牌组选择迎战方式。契约给一张厄运和一张未鉴定牌，封印牌可在背包或仓库鉴定。深渊复用现有首领、提高敌方生命 25%，第 20 层保证 S 级闪卡。闪卡有特殊标识、售价翻倍。难度与掉率为首轮试调值。

## 复测发布版

在 EmberDuel 目录用带 JDK 17 的 PowerShell 执行。测试仅使用独立临时账号，会刷新 evidence 下的远征截图。

```powershell
.\build.ps1
$tests=(Get-ChildItem tests -Filter '*.java').FullName
javac.exe -encoding UTF-8 --release 17 -cp "EmberDuel-3.0.jar;lib/*" -d build/releasecheck @tests
foreach($name in 'RaidTest','RaidStoreIT','RaidFightTest','RaidRouteTest','RaidIT'){
    java.exe -ea '-Djava.awt.headless=true' '-Dember.home=build/local-it-release' -cp "EmberDuel-3.0.jar;build/releasecheck;lib/*" "com.it.zuiwen.ui.$name"
    if($LASTEXITCODE -ne 0){throw $name}
}
```
