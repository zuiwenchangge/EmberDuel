<h1 align="center">余烬之境 · EmberDuel</h1>

<p align="center">
  <strong>一款用 Java Swing 和 Java2D 制作的单机卡牌冒险游戏</strong><br>
  3.3.2 百变构筑　·　Windows x64　·　JDK 17+　·　SQLite / MySQL
</p>

<p align="center">
  <a href="#快速开始">快速开始</a>　·　
  <a href="docs/gameplay.md">远征手册</a>　·　
  <a href="docs/classic.md">经典爬塔</a>　·　
  <a href="docs/development.md">开发与测试</a>
</p>

![训练场实机画面，法师在落日下迎战蚀月魔龙](evidence/forms-arena.png)

**第 10 层，背包里多了一件稀有遗物。现在撤离，还是再走五层？**

在卡牌远征中，战士可以蓄势一击，刺客靠连续出牌打出多段伤害，法师则能积攒电荷击穿护盾。赢下一场战斗后，你还得决定带走什么。保险箱空间有限，留在背包里的战利品可能随下一次失手丢失。

## 快速开始

安装 **JDK 17 或更高版本**，设置 `JAVA_HOME` 或将 JDK 的 `bin` 目录加入 `PATH`。在 Windows PowerShell 中用 Git 下载并运行游戏。已经下载源码的玩家可以直接在项目根目录执行最后两行。

```powershell
git clone https://github.com/zuiwenchangge/EmberDuel.git
Set-Location .\EmberDuel
.\build.ps1
.\run.bat
```

首次启动使用 **SQLite 本地模式**，无需安装 MySQL。注册独立的游戏账号，手机号栏可用以 1 开头的 11 位模拟数字。请使用试玩专用密码。

> **第一局推荐**　登录后按 **T** 进入训练场，选「刺客 → 连击」，套用预设，按 **Enter** 开始。当手里集齐这三张牌时，依次打出「掠风」「双燕」「千袭」，观察攻击段数的变化。点「重来」可以按同样的顺序发牌，练习不会消耗远征物资。

## 三种玩法

| 主菜单 | 怎么玩 |
| :--- | :--- |
| **1　经典爬塔** | 分配 20 点属性，沿分岔路线挑战每章的守关首领。每赢三场，在增强属性和恢复生命之间做一次选择。 |
| **2 / E　卡牌远征** | 远征共有 60 种卡牌。沿途搜集物资，在第 5、10 层可以免费撤离。击败第 15 层首领后，可以带走收获，也可以继续挑战五层深渊。 |
| **T　训练场** | 试用 12 套流派预设，自由搭配 5～20 张牌。选一座不反击的石像测伤害，或挑战 12 种实战对手。 |

| 选择远征路线 | 试配职业牌组 |
| :---: | :---: |
| ![卷轴地图上的战斗、物资点与分岔路线](evidence/raid-map.png) | ![训练场中的战士狂怒流派及练习牌组](evidence/forms-practice.png) |
| **搜索物资，管理威胁** | **回到营地，整理收藏** |
| ![搜索书架、药箱和贵族柜](evidence/salvage-room.png) | ![按职业和等级筛选收藏卡牌](evidence/library.png) |

战斗中按数字键出牌，按 **空格** 结束回合。按 **D** 查看本局牌组，按 **Esc** 返回。第一次出发可以参考 [第一次远征](docs/gameplay.md#第一次远征)。

## 读代码

| 从这里开始 | 可以看到什么 |
| --- | --- |
| [应用入口](src/App.java) · [游戏面板](src/com/it/zuiwen/ui/GamePanel.java) | Swing 窗口、输入事件与 Java2D 画面如何衔接 |
| [战斗结算](src/com/it/zuiwen/ui/RaidFight.java) · [流派](src/com/it/zuiwen/ui/Forms.java) | 卡牌如何消耗能量、触发连击和结算状态 |
| [远征存档](src/com/it/zuiwen/ui/RaidCodec.java) · [数据访问](src/com/it/zuiwen/db) | 如何保存一局远征，以及 SQLite 和 MySQL 如何共用数据接口 |
| [音效合成](src/com/it/zuiwen/ui/Sound.java) · [演示录制](tests/Movie.java) | 如何用同一套混音逻辑生成游戏声音和演示视频 |

[构建、测试与打包](docs/development.md) · [版本标签](https://github.com/zuiwenchangge/EmberDuel/tags) · [Git 入门](docs/Git入门.md) · [同步更新](docs/GitHub同步.md)

## 素材与致谢

部分美术由 AI 辅助生成，制作过程见 [美术记录](docs/development.md#版本与美术记录)。刺客的部分姿势与技能插画参考了米浴的 [Claude 大小姐](https://steamcommunity.com/sharedfiles/filedetails/?id=3841341540)，角色原案为 ZipZipPipe（胖次狐），礼服设计为 Ninon，平涂风格参考魔芋板栗。详见 [原始说明](docs/classic.md#经典模式图集)。
