# 开发与测试

[返回首页](../README.md) · [玩法说明](gameplay.md) · [经典模式](classic.md)

## 从源码运行

在 Windows 上安装完整的 JDK 17 或更高版本。将 `JAVA_HOME` 指向 JDK 根目录，或在 `PATH` 中提供 `java`、`javac`、`jar`。项目自带 [JDBC 驱动和日志依赖](../lib)，无需另外配置构建工具。

在包含 `build.ps1` 的目录打开 PowerShell，执行以下命令。

```powershell
.\build.ps1
.\run.bat
```

构建成功后根目录会生成 `EmberDuel-3.3.2.jar`。修改源码或素材后请重新构建。启动时保留旁边的 `lib` 文件夹。若只想体验命令行战斗，可运行 `.\run-console.bat`。

**使用 IntelliJ IDEA**　打开仓库，选择 JDK 17 或更高版本，将 `src` 标为 Sources Root，添加 `lib` 下的四个 JAR 为模块依赖。用仓库根目录作为工作目录，运行 [App.java](../src/App.java)。若遇到资源加载问题，先用上面的 PowerShell 命令确认构建结果。

## 存档和数据库

- 图形版首次启动默认使用 SQLite。项目运行时的存档和本机连接设置在 `.local/`，免安装版使用 `%LOCALAPPDATA%\EmberDuel`。两边进度独立，退出游戏后再备份。
- 如需 MySQL，从注册或登录页打开「数据设置」。[数据库说明](classic.md#可选的-mysql-模式) 记录了连接方式。使用单独的游戏数据库和专用账号，当前建表逻辑见 [数据库实现](../src/com/it/zuiwen/db) 和 [SQL 文件](../src/db)。
- 不要分享个人数据库、`mysql.properties` 或游戏存档。制作分享包时使用下方的打包脚本。

## 运行测试

先构建游戏，在同一 PowerShell 窗口执行以下命令。测试需要 `javac` 和 `java` 在 `PATH` 上，`-ea` 用于开启 Java 断言。排除的 `*Fixture.java` 用于生成旧版兼容性样本。

```powershell
$jar = 'EmberDuel-3.3.2.jar'
$files = (Get-ChildItem tests -Filter '*.java' | Where-Object Name -NotLike '*Fixture.java').FullName
javac --release 17 -encoding UTF-8 -cp "$jar;lib/*" -d build/test @files
if ($LASTEXITCODE -ne 0) { throw 'Test compilation failed' }
foreach ($test in 'FormsTest','RaidFightTest','RaidRouteTest','RaidStoreIT') {
    java -ea '-Djava.awt.headless=true' -cp "build/test;$jar;lib/*" "com.it.zuiwen.ui.$test"
    if ($LASTEXITCODE -ne 0) { throw "$test failed" }
}
```

这四项分别验证流派组合、战斗结算、地图路线和 SQLite 存档。`RaidStoreIT` 会在 `build/` 下创建临时数据库。

额外的 [训练场测试](../tests/PracticeIT.java) 和 [搜索测试](../tests/TreasureRoomIT.java) 会写入 `evidence/`，可能覆盖同名截图，建议在单独的工作副本运行。MySQL 集成测试需要隔离的测试库，不要使用个人数据库。

## 打包为 Windows 免安装版

先运行构建脚本。使用带 `jlink`、`jpackage` 和 `jmods` 的完整 Windows x64 JDK，在项目根目录执行以下命令。

```powershell
.\package.ps1
```

默认使用 `JAVA_HOME`，未设置时通过 `PATH` 查找 `jlink`。可通过 `-OpenJdk` 指定 JDK 根目录。默认输出在 `release-3.3.2/`，已有同名版本时请用 `-Destination release-new` 选择新目录。解压生成的 ZIP 后，保留 `app` 和 `runtime`，双击 `余烬之境.exe` 启动。

## 源码导览

| 入口 | 职责 |
| --- | --- |
| [GamePanel](../src/com/it/zuiwen/ui/GamePanel.java) | 组织画面切换、输入和游戏状态 |
| [Raid](../src/com/it/zuiwen/ui/Raid.java) · [RaidRoute](../src/com/it/zuiwen/ui/RaidRoute.java) | 远征进度、路线和节点 |
| [RaidFight](../src/com/it/zuiwen/ui/RaidFight.java) · [Forms](../src/com/it/zuiwen/ui/Forms.java) | 回合结算、卡牌效果和职业流派 |
| [Practice](../src/com/it/zuiwen/ui/Practice.java) | 训练场预设和练习对局 |
| [RaidCodec](../src/com/it/zuiwen/ui/RaidCodec.java) | 远征存档的读写与兼容 |

### 经典模式与底层模块

项目在早期课堂代码的基础上增加手机号、蓝量和背包，新增 `Consumable` 食物类，控制台入口为 `ConsoleApp`。图形版把阻塞等待键盘输入的战斗循环改成由界面分步触发，在独立的 [Duel.java](../src/com/it/zuiwen/ui/Duel.java) 中复用原有角色类、伤害计算和防御减伤。图形版修正了普通攻击和猛击漏扣血、法师技能名不匹配、坦克防御误伤自身的问题。坦克防御时不攻击，减伤 50% 只持续到玩家下一次有效行动结束。使用生命汲取或食物也会让防御到期。只打开背包、取消操作或技能不可用时不会消耗回合。如果坦克再次防御，下一回合重新获得减伤。图形版普通敌人先按原来的各 50% 概率决定攻击或技能，提前展示意图。控制台也通过同一个 Duel 类结算。

| 文件 | 作用 |
| --- | --- |
| [JdbcAccounts](../src/com/it/zuiwen/db/JdbcAccounts.java) | 两种模式共用的账号、手机号和密码逻辑 |
| [SqliteAccounts](../src/com/it/zuiwen/db/SqliteAccounts.java) | 本地数据库自动初始化与连接 |
| [MySqlAccounts](../src/com/it/zuiwen/db/MySqlAccounts.java) | MySQL 建库建表与连接 |
| [Career](../src/com/it/zuiwen/db/Career.java) | 战绩数据结构、成就条件与进度 |
| [JdbcCareer](../src/com/it/zuiwen/db/JdbcCareer.java) | 按账号去重、排行榜、逐场战绩、成就入库 |
| [CareerView](../src/com/it/zuiwen/ui/CareerView.java) | 个人概览、榜单、成就和历史翻页 |
| [JdbcSaves](../src/com/it/zuiwen/db/JdbcSaves.java) | 按登录账号读取两个档位，按版本号写入 |
| [SaveGame](../src/com/it/zuiwen/ui/SaveGame.java) | 生成、校验与还原版本化游戏快照 |
| [Journal](../src/com/it/zuiwen/ui/Journal.java) | 存档预览、读档、写入与并发保护 |
| [DbSettings](../src/com/it/zuiwen/db/DbSettings.java) | 读写连接设置和 Windows 凭据保护 |
| [GamePanel](../src/com/it/zuiwen/ui/GamePanel.java) | 输入、菜单、账号与回合计时 |
| [Arena](../src/com/it/zuiwen/ui/Arena.java) | 舞台、界面、入场和战斗特效 |
| [Art](../src/com/it/zuiwen/ui/Art.java) 与 [Ink](../src/com/it/zuiwen/ui/Ink.java) | 加载图集、字体、图标与纹饰 |
| [Skin](../src/com/it/zuiwen/ui/Skin.java) | 表单、按钮、配点刻度、菜单与飘火 |
| [Loadout](../src/com/it/zuiwen/ui/Loadout.java) | 职业、技能、装备栏、遗物与掉落顺序 |
| [HeroView](../src/com/it/zuiwen/ui/HeroView.java) | 职业选择、角色面板和[新增图集](../evidence/art-1.7.md) |
| [Tower](../src/com/it/zuiwen/ui/Tower.java) | 每座塔的路线、随机事件、战斗与胜利衔接 |
| [TowerView](../src/com/it/zuiwen/ui/TowerView.java) | [地图、事件插画与首领素材](../evidence/art-1.6.md)的配套界面 |
| [Stage](../src/com/it/zuiwen/ui/Stage.java) | 火盆、鸟群、山雾、飘烬与击败效果 |
| [Sound](../src/com/it/zuiwen/ui/Sound.java) | 合成 14 种音效、战斗音乐、实时与录制混音 |
| [动作图集](../evidence/art-1.5.md) | 1.5 角色动作素材与生成提示词 |
| [src/art](../src/art) | [战斗原画和图集](../evidence/art.md)及[开场和物品图集](../evidence/art-1.4.md) |

## 版本与美术记录

- 3.0 的 [玩法设计](superpowers/specs/2026-12-15-ember-duel-3-design.md)、[实施计划](superpowers/plans/2026-12-15-ember-3.md) 和 [验证记录](superpowers/plans/2026-12-15-ember-3-results.md) 记录了当时的开发环境。
- 早期美术记录包括 [背景](../evidence/art.md)、[物品](../evidence/art-1.4.md)、[角色动画](../evidence/art-1.5.md)、[场景](../evidence/art-1.6.md) 和 [职业](../evidence/art-1.7.md)。[刺客美术参考](classic.md#经典模式图集) 中保留了原作者和设计来源。

<details>
<summary>2.4 旧版测试与录制命令（仅供查阅）</summary>

以下命令依赖旧版 JAR，不能直接用于当前版本。

在项目目录的 PowerShell 中运行 `./build.ps1` 重新生成可执行的 `EmberDuel-2.4.jar`。如只在 IDEA 中修改和运行源码，无需重新打包。以下测试使用 JDK 17，离屏渲染游戏本身，截图输出到 evidence。截图与视频使用测试替身或隔离测试库，避免往正式库写入演示账号。账号测试见 [DatabaseIT.java](../tests/DatabaseIT.java)。跨进程存档测试依次执行 [SaveIT](../tests/SaveIT.java) 的 write、read 、[ConsoleSaveIT](../tests/ConsoleSaveIT.java) 和 [CareerIT](../tests/CareerIT.java) 的 write、read，仅用于独立的本机测试实例，需配置 EMBER_TEST_PORT 和 EMBER_TEST_SECRET，测试库为 emberdueltest。最后五条录制命令可选，需已安装 ffmpeg。

```powershell
javac -encoding UTF-8 -cp EmberDuel-2.4.jar -d build/test tests/Preview.java tests/Movie.java tests/FeedbackTest.java tests/DefenseTest.java tests/TowerTest.java tests/Climb.java tests/BuildTest.java tests/SaveTest.java tests/LocalIT.java tests/LegacyFixture.java tests/ExpeditionTest.java tests/WindowTest.java tests/Legacy21Fixture.java tests/ElementsTest.java tests/Legacy22Fixture.java tests/NightTest.java tests/CatalogIT.java
java -cp "EmberDuel-2.0.jar;build/test" com.it.zuiwen.ui.LegacyFixture
java -cp "EmberDuel-2.1.jar;build/test" com.it.zuiwen.ui.Legacy21Fixture
java -cp "EmberDuel-2.2.jar;build/test" com.it.zuiwen.ui.Legacy22Fixture
java "-Djava.awt.headless=true" -cp "EmberDuel-2.4.jar;build/test" com.it.zuiwen.ui.NightTest
java "-Djava.awt.headless=true" -cp "EmberDuel-2.4.jar;build/test" com.it.zuiwen.ui.ElementsTest
java "-Djava.awt.headless=true" -cp "EmberDuel-2.4.jar;build/test" com.it.zuiwen.ui.ExpeditionTest
java -cp "EmberDuel-2.4.jar;build/test" com.it.zuiwen.ui.WindowTest
$testHome="build/local-it-$([guid]::NewGuid().ToString('N'))"
java "-Dember.home=$testHome" "-Djava.awt.headless=true" -cp "EmberDuel-2.4.jar;build/test" com.it.zuiwen.ui.LocalIT write
java "-Dember.home=$testHome" "-Djava.awt.headless=true" -cp "EmberDuel-2.4.jar;build/test" com.it.zuiwen.ui.LocalIT read
java "-Dember.home=$testHome" "-Djava.awt.headless=true" -cp "EmberDuel-2.4.jar;build/test" com.it.zuiwen.ui.CatalogIT write
java "-Dember.home=$testHome" "-Djava.awt.headless=true" -cp "EmberDuel-2.4.jar;build/test" com.it.zuiwen.ui.CatalogIT read
java "-Djava.awt.headless=true" -cp "EmberDuel-2.4.jar;build/test" com.it.zuiwen.ui.SaveTest
java "-Djava.awt.headless=true" -cp "EmberDuel-2.4.jar;build/test" com.it.zuiwen.ui.BuildTest
java "-Djava.awt.headless=true" -cp "EmberDuel-2.4.jar;build/test" com.it.zuiwen.ui.Preview
java "-Djava.awt.headless=true" -cp "EmberDuel-2.4.jar;build/test" com.it.zuiwen.ui.FeedbackTest
java "-Djava.awt.headless=true" -cp "EmberDuel-2.4.jar;build/test" com.it.zuiwen.ui.DefenseTest
java "-Djava.awt.headless=true" -cp "EmberDuel-2.4.jar;build/test" com.it.zuiwen.ui.TowerTest
java "-Djava.awt.headless=true" -cp "EmberDuel-2.4.jar;build/test" com.it.zuiwen.ui.Climb
java "-Djava.awt.headless=true" -cp "EmberDuel-2.4.jar;build/test" com.it.zuiwen.ui.Movie night
java "-Djava.awt.headless=true" -cp "EmberDuel-2.4.jar;build/test" com.it.zuiwen.ui.Movie jobs
java "-Djava.awt.headless=true" -cp "EmberDuel-2.4.jar;build/test" com.it.zuiwen.ui.Movie tower
java "-Djava.awt.headless=true" -cp "EmberDuel-2.4.jar;build/test" com.it.zuiwen.ui.Movie battle
java "-Djava.awt.headless=true" -cp "EmberDuel-2.4.jar;build/test" com.it.zuiwen.ui.Movie
```

</details>
