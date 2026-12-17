# 余烬之境 3.3.1 · 贪婪与代价

**开始游戏**　解压 [Windows x64 完整包](release-3.3.1/余烬之境-3.3.1-Windows-x64.zip)，双击 [余烬之境.exe](release-3.3.1/余烬之境/余烬之境.exe)。在源码目录也可以用 JDK 17 或更高版本运行 [run.bat](run.bat)。

登录后进入[主菜单](evidence/city-home.png)。按 **1** 进入经典爬塔，按 **2** 或 **E** 进入卡牌远征。「继续旅途」恢复当前模式，左上角显示模式和楼层。切换到另一模式前需要确认放弃，按 **Esc** 可取消。旧版若同时保存了两种进度，点击要继续的模式，确认后再结算另一局。

左上角可放弃本局。经典爬塔也可以按 **Esc** 打开[游戏菜单](evidence/journey-pause.png)，选择「放弃旅途」。放弃爬塔只清除本次自动进度，保留独立手动档、战绩和图鉴。放弃远征按阵亡结算，保留保险箱物品及投保装备。

按 **I** 打开[收藏品](evidence/collections.png)，按 **L** 打开[牌库](evidence/library.png)，按 **G** 查图鉴，按 **R** 看战绩。远征期间仅可查看留在营地的物品，远征结束后可继续整理。

牌库可同时筛选[职业和等级](evidence/library-filtered.png)，也可按 D → S 或 S → D 排序。封印牌可在「未鉴定」中查看，按等级排序时排在最后。收藏品支持按宝物、装备、药水、卷轴、钥匙、遗物分类，并可按品质筛选和排序。选择「默认」恢复原有顺序。

点选牌库中的整张卡牌，打开[放大详情](evidence/library-detail.png)。加入牌组后可在战斗中抽到，放入背包或保险箱则只随身携带。再点已选卡牌可取消携带。按 **Esc** 关闭详情，保留筛选条件和页码。

远征中点击顶部书本或「牌组」数字，也可按 **D** 打开[本局牌组](evidence/deck-battle.png)。所有入组的牌会逐张展示。点击任意卡牌看[完整效果](evidence/deck-detail.png)，用左右键或滚轮切换。**Esc** 逐层返回，**D** 直接关闭。查看不会出牌或结束回合。

战斗中，点击左下角的抽牌堆或右下角的弃牌堆即可查看其中的牌。抽牌堆按费用排列，隐藏下一张牌的顺序。弃牌堆优先展示最近弃掉的牌。开局、换回合和额外抽牌时，卡牌从抽牌堆翻入手中，开启「减弱动画」可跳过。

顶栏下方展示职业天赋和已激活的遗物。将鼠标移到图标上即可查看效果。不死鸟之羽触发后会变暗，移入背包或保险箱的遗物不再出现在这一行。

[远征战斗](evidence/raid-hand.png)中，敌人头顶显示下次行动，双方脚下显示生命、护盾和状态。悬停手牌可[预览效果](evidence/raid-hand-hover.png)，点击或按数字键出牌。能量显示在左下方，点击右下方的「结束回合」或按 **空格** 结束回合。

普通模式和卡牌远征共用[三职业攻防动作](evidence/flow-sequence.png)。战士踏步突刺、法师在浮椅上施放星芒各用 14 个攻击姿势，刺客甩牌用 13 个。完全格挡时角色架起防御，受伤时先后仰，再俯身回稳。命中时更新血量，击倒后先播放倒地和消散，再展示战利品或结算。远征动作期间不能重复出牌。主菜单「设置」中的「战斗速度」和「减弱动画」对两种模式均生效。

两种模式中的 [12 种敌人](evidence/monster-sequence.png) 各有 9 个姿势，涵盖待机、蓄力、出手、收招与受击。刺客快速挥击，重甲敌人发出贴地冲击波，首领使用各自的法术。受击后会后仰再回稳，致命一击会从后仰接入倒地。

### 职业卡图

[GPT 战士](evidence/cards-gpt.png) · [Claude 刺客](evidence/cards-claude.png) · [Gemini 法师](evidence/cards-gemini.png)

「打击」和「防御」随当前角色显示。职业牌即使由其他角色携带，仍显示原职业的角色。强化和闪卡沿用原卡插画。上面的预览使用测试牌组，实际收藏取决于远征收获。

## 3.3.1 贪婪与代价

### 第一次带回遗物

1. 按 **E** 进入远征，在[路线图](evidence/kit-map.png)按 **K** 打开[开局三选一](evidence/kit-relics.png)。喜欢多搜可选幸运银币，经常打架可选嗜血獠牙，想带着金币继续深入可选贪婪魔戒。流浪者也能免费选。
2. 选嗜血獠牙，战斗获胜时恢复 5 生命。到第 5 层营地先留出 1 格背包，点击「拾取封印石」，再按 **K** 选择「封印为实体」。第 10 层营地也有一枚。商店可购买，区域教堂可搜到。
3. 选择安全撤离后，实体遗物归仓。继续冒险时，生效中的遗物和背包里的遗物都会在阵亡时掉落。按 **K** 放入保险箱可保留原件，效果随即暂停。未封印的遗物会在结算时消失。
4. 下次常规远征在「收藏品 → 遗物」选择激活、装包或入箱，三种合计最多带入 2 件。也可出售换金。每局最多同时激活 6 件，同名效果不叠加。只有紫色及以上可封印。

| 遗物 | 效果 |
| --- | --- |
| 幸运银币 | 搜索有 10% 概率多获得一件藏品。蓝色，仅限当局 |
| 嗜血獠牙 | 战斗获胜后恢复 5 生命 |
| 贪婪魔戒 | 每携带 1000 金，开战获得 2 护盾，最多 10 |
| 剧毒核心 | 中毒上限提高至 30 层 |
| 不死鸟之羽 | 首次受到致命伤害时恢复 30% 生命，每局一次 |
| 镜像水晶 | 每回合免费重复第一张符合条件的 1 费伤害或护盾牌，不含基础牌和能力牌 |
| 深渊契约 | 直接伤害提高 40%，生命上限降低 25%，卸下不回血 |
| 命运之轮 | 开战随机获得 12 护盾、2 能量或恢复 12 生命 |

### 探索与撤离

按 **X** 进入区域，按 **P** 打开[探索牌](evidence/kit-skills.png)。洞察揭开两个未知地点，疾行免去下一步移动的回合消耗，寻宝以金色菱形标出[物资估值最高的地点](evidence/kit-zone.png)。进入四段区域依次获得隐匿、空间扩展、时光回溯、空间传送。书架与精英战可补充探索牌。时光回溯只回退区域时钟，不返还物资或撤销伤害。

牌组里有「冰封」时，可在区域暂停 3 回合侵蚀，代价是下一战少一张冰封。每局一次。查看行囊、使用探索牌和管理遗物不消耗回合。

威胁达到 20 后，下一场普通战改为追猎战。40 起有概率遇到精英，60 起付费传送阵封锁，80 起追猎者额外获得生命和护盾。未满 100 时，进入追猎战会消耗 20 威胁。

威胁达到 100 后开始 5 步倒计时。主路选点、搜查容器和区域回合都会推进倒计时，耗尽后每步失去 6 生命。深渊外可以按 **K** 选择「紧急撤离」，放弃本局金币并带走已领取的实体物品。已存入金库的金币不受影响。

## 3.3 区域探索与冒险者决斗

从主菜单按 **E** 进入卡牌远征。在第 1、6、11、16 层选路前，点击卷轴左侧的[区域探索](evidence/rival-entry.png)或按 **X**。每段可进入一次，直接选主路也可以。3.2 的旧档可在下一个符合条件的入口进入。

### 第一次进区域

1. 打开[小地图](evidence/rival-zone.png)，从左下方驿站出发，点青色相邻地点移动。三个主题各有四片区域，地点数为 9、12、16、16。每片区域随机出现黄金潮汐、晨雾或商队来访中的一种事件。
2. 红签标出附近的[冒险者](evidence/rival-contact.png)。第一步可向右走试着接触对方。侦察可显示生命、物资估值和一张招牌卡。可以购买物品、交换金库和通道情报、付费劝离、发起决斗，或直接走开。
3. 移动、侦察、交易、搜索普通容器各花 1 回合，决斗和强开金库花 2 回合。强开另加 8 威胁。查看牌组、整理行囊和拾取不计时。第 11 回合起每步增加 1 威胁，第 21 回合起改为每步增加 2 威胁，第 31 回合起每步再失去 3 生命。
4. 选「返回主路」会关闭本片区域，继续原有路线。需要回城时，前往右上角的地下通道并确认撤离。深渊仍须击败第 20 层首领。Esc 可保存离开。

### 对方会出什么牌

[决斗](evidence/rival-battle.png)双方各有自己的牌组、手牌、抽牌堆、弃牌堆和职业天赋。每轮恢复 3 能量，抽 5 张牌。对方根据自己的手牌和场面选择合法组合，玩家只能看到大致意图。回合结束后可查看[实际出牌顺序](evidence/rival-history.png)。意图与牌堆会随远征保存，重进不会重抽。

对方生命降至四分之一或更低，或携带至少 3000 金物资并进入第 4 回合时，会预告撤离。冻结可以拖延。战胜后获得 100 金、25 职业经验，并可搜查[对方行囊](evidence/rival-loot.png)。对手撤离会带走物品。其他冒险者也会争夺容器、彼此决斗、带着物资离开。地图上的小箱子标出遗留行囊。

## 3.2 万象港

在主菜单按 **C** 进主城，用 **1～6** 切换页面，方向键选物品，回车确认。也可以打开「收藏品」，选中闲置藏品，再点「前往收藏馆陈列」。远征途中只能查看。主城保留整备所需的金币和保费，交易、建设和交付不消耗已预选的行装。

### 第一件藏品怎么用

以旧王银币为例，卖掉可立即获得 60 金。永久陈列后，每次探索暮钟之塔开局都能获得 10 金。也可以拿它和钟楼琉璃珠交给领航员换 350 金，或用它加 300 金建设仓库。同一件藏品只能选一种用途。

[收藏馆](evidence/city-gallery.png)收录三张地图的 21 件藏品。每件只需陈列一次，陈列后无法取回。白、绿、蓝、紫、金、红、彩分别提供初始金币、篝火额外回复、搜索加速、生命上限、商店折扣、每局免一次超额搜索威胁以及第 5 层营地事件。强开保险箱仍增加 15 威胁。只有当前地图的藏品生效。

[全套陈列](evidence/city-complete.png)会解锁动态称号和第 10 层营地的[隐藏首领挑战](evidence/city-boss.png)。可选择安全撤离，或先战斗再撤离。专属 A 级牌需要手动拾取，阵亡掉落规则与其他实体牌相同。

| 地图 | 称号 | 隐藏首领 | 专属牌 |
| --- | --- | --- | --- |
| 暮钟之塔 | 暮钟守望者 | 无声钟王 | 战士 · 鸣钟壁垒 |
| 霜镜王庭 | 霜镜执政官 | 镜后女皇 | 刺客 · 镜花毒刺 |
| 永夜圣殿 | 永夜引路人 | 噬星古龙 | 法师 · 永夜余火 |

### 主城建设与交易

[七座建筑](evidence/city-build.png)均可升到二级，升级消耗指定藏品和金币。

- 仓库每级增加 12 个独立珍藏库位置。取出后才可以带入、出售或提交。原有仓库不缩容。
- 保险库每级提高一级常规保险箱容量，上限 6 格。流浪者仍使用 1 格保险箱。
- 铁匠铺可提升装备的首击、开场护盾或篝火回复，最高锻造两级。
- 卡牌工坊可强化有固定数值的实体牌。[三卡合成](evidence/city-craft.png)消耗三张同名、未强化的非闪流派牌。一级允许 C 合 B，二级允许 B 合 A，并开放强化至 +3。
- 交易所每级增加一批商品，买入价每级降低 5%。出售按物品标价结算。
- 收藏馆每级使已陈列的白色藏品额外提供 10 初始金币。医疗室每级为所有职业增加 3 点生命上限。
- [委托板](evidence/city-orders.png)按地图提供 12 项可重复任务。奖励包括金币和随机 B、A、S 级实体牌。

旧版远征在首次读入时获得空白主城，已有仓库与局内进度保留。请勿用旧版程序回写 3.2 存档。免安装版沿用原本的本地数据目录。源码工程与免安装版各自使用独立数据目录。

## 3.1 搜索与行囊

- 在物资点选择容器，观察[逐格搜索](evidence/salvage-scan.png)，按 **空格** 可跳过。三张地图各有 7 种专属藏品，金、红、彩品质有不同的光效和提示音。按 **M** 切换音效。
- 揭晓后点击物品，比较售价、占格和每格价值。可以先拿最值钱的，也可以优先拿小件。选择「放弃拾取」并确认会丢弃该容器剩余的所有物品。
- 战斗外按 **I** 进入[整理页](evidence/salvage-bag.png)。拖放可移动物品或交换同形物品，按 **R** 旋转长条物品。大件需要连续空格，可用「一键整理」重新布局。保险箱里的物品阵亡保留，取出后才可使用。
- 读取 3.0 远征时会自动安排旧物品的位置。如果旧行囊没有足够的连续空间，先在背包列表中移出部分物品即可。请保留原存档备份，避免用旧版程序回写新版进度。

[搜索房间](evidence/salvage-room.png) · [金色藏品](evidence/salvage-tier-4.png) · [红色藏品](evidence/salvage-tier-5.png) · [彩色藏品](evidence/salvage-tier-6.png)

## 探索路线

**卷轴地图**　经典模式分配完 20 点属性后进入十层章图。卡牌远征在确认出发后进入十五层地图，可继续挑战五层深渊。两种模式均沿虚线向上探索，滚轮翻页，空格定位，点击带编号的路标选路。深渊五层可在一屏内查看。

[经典地图](evidence/classic-scroll.png) · [入口](evidence/raid-entry.png) · [选人](evidence/raid-town.png) · [初始牌](evidence/raid-starter-1.png) · [出发准备](evidence/raid-packed.png) · [收藏品](evidence/raid-vault.png) · [牌库](evidence/library.png) · [远征地图](evidence/raid-map.png) · [卡牌战斗](evidence/raid-hand.png) · [战利品](evidence/raid-loot.png) · [设计稿](docs/superpowers/specs/2026-12-15-ember-duel-3-design.md)

## 第一次远征

1. 点头像选人，点右侧对勾或按 **Enter**。在「星鲸的赠礼」点选一张初始牌，也可以按 **1～3**。每局另送 3 张打击和 3 张防御。接着选地图与远征模式，空仓也能免费出发。第一次推荐战士、坚城和流浪者，免费借用 12 格行囊和 1 格保险箱。
2. 首层选择物资，搜索书架。免费搜索三次，强开保险箱和额外搜索会增加威胁。满 20 后下次普通战改为追猎战。实体牌入组可用，放入保险箱才能在阵亡后保留。
3. 按 **I** 整理行囊。每场战斗重新洗牌，每回合 3 能量、抽 5 张。悬停预览，点击或按 **1～9、0** 出牌，**空格**结束回合。战斗奖励的临时牌需用背包中的卷轴封印才能带走。战斗内无法改组。
4. 经过第 5、10 层可免费撤离。第 15 层击败首领后可撤离或进入五层深渊。深渊禁用撤离卷轴，敌人生命增加 25%，第 20 层掉落本职业 S 级闪卡。先取奖励再撤离。
5. 常规远征点「收藏品」或「牌库」。左边选物，右边决定用途。点「完成整备」回到「本局行装」，点已穿戴的装备可投保。出发时才转移物品和扣费。最多带入 3 张实体牌、合计 5 点，D/C/B/A/S 分别占 1/1/2/3/5 点。牌组最多混入同一个副职的两张 C～A 牌。阵亡保留保险箱里的物品和已投保装备。

战利品页的金币和经验已自动结算。点开实体物品选择去向，点临时牌奖励可三选一。按 **Esc** 退回奖励清单。「跳过剩余」会放弃所有尚未领取的奖励。

按 **H** 查看手记，**Esc** 安全离开，登录同一账号后按 **E** 继续。主动放弃按阵亡结算。每种数据库每个账号独立保存一局远征及其收藏品和牌库。远征数据不走经典 .ember 导入导出。首次进入时自动建表 ember_raid，MySQL 需有相应权限。开发版默认使用项目 .local，免安装版使用 %LOCALAPPDATA%\\EmberDuel，两者不自动同步。

## 流派与奇遇

| 主职业 | 两条构筑路线 | 可以试的混搭 |
| --- | --- | --- |
| 战士 | 破阵用裂甲斩后接追击。铁壁用坚城叠盾再打壁垒冲击 | 借霜棱、冰封控制敌人 |
| 刺客 | 毒刃用毒牙、毒素扩散、毒爆。影袭用夜鸦刻印再用夺影斩返能 | 借裂甲斩、追击放大连击伤害 |
| 法师 | 炽焰点燃再引爆。霜华施加寒冷后冰封或碎冰 | 借毒牙、毒素扩散持续扣血 |

除 29 种常规牌和 3 种隐藏首领专属牌外，旅人暮鸦的契约会给一张无法打出的厄运牌。可以改选交易、挑战或绕行。封印牌在背包或牌库鉴定，也可直接出售。闪卡有特殊标识和双倍售价，战斗能力与同名牌相同。

## 旧版记录与经典模式

**2.5 远征地图**　双击 `run.bat` 体验新版。每章十层，第一层三选一，此后按虚线向右推进，每章至少五次选路。第 2、5、8 层可选择迎战精英或绕行，第 10 层汇合挑战首领。悬停路标可预览敌人和奇遇，点击金色路标、下方路线卡或按数字键 1–3 出发。青色对勾标出走过的路线。旧存档保留本章的原路线，下一章启用新地图。旧版程序无法读取新地图存档。下方 2.4 免安装包仅供回顾旧版。

**发给同学或老师**　直接分享 [Windows x64 免安装 ZIP](release-2.4/余烬之境-2.4-Windows-x64.zip)。完整解压后双击 [余烬之境.exe](release-2.4/余烬之境/余烬之境.exe)。请保留旁边的 app 和 runtime 两个文件夹。首次启动默认为本地模式，无需管理员权限、Java、MySQL 或联网。请注册独立游戏账号，手机号可使用 1 开头的 11 位模拟数字。

[本地注册](evidence/local-register.png) · [切换数据模式](evidence/local-settings.png) · [重启读档](evidence/local-resume.png) · [本机排行](evidence/local-leaderboard.png)

**课设与开发**　双击 `run.bat` 运行项目 JAR。也可以直接用 IDEA 打开本文件夹，选择 JDK 17，运行 [src/App.java](src/App.java)。JDBC 驱动随项目放在 lib 中，请始终和 JAR 放在一起。Windows 下优先使用华文行楷、楷体和微软雅黑。建议游戏区域至少 960 × 540。

**2.5 刺客战斗美术**　局内姿势与疾刺、伏影刺、饮血术插画依据提供的截图重绘，用于非商业课设。参考米浴的 [Claude 大小姐](https://steamcommunity.com/sharedfiles/filedetails/?id=3841341540)，角色原案为 ZipZipPipe（胖次狐），橘白礼服设计为 Ninon，平涂风格参考魔芋板栗。启动 `run.bat` 查看新版，旧版免安装包不含此次更新。

[1.9 排行榜](evidence/leaderboard.png) · [成就](evidence/achievements-full.png) · [历史战绩](evidence/history-full.png) · [游戏菜单](evidence/career-menu.png)

[1.8 存档界面](evidence/saves.png) · [游戏菜单](evidence/save-menu.png) · [手动覆盖](evidence/save-confirm.png) · [断线提示](evidence/save-offline.png)

[1.7 有声演示](evidence/jobs-1.7.mp4) · [职业选择](evidence/jobs.png) · [装备](evidence/gear.png) · [遗物](evidence/relics.png) · [技能](evidence/skills-full.png) · [战利品](evidence/finds.png)

[1.6 爬塔演示](evidence/climb-1.6.mp4) · [山门](evidence/tower.png) · [岔路](evidence/fork.png) · [事件](evidence/event.png) · [首领](evidence/boss.png) · [登顶](evidence/cleared.png)

[1.5 有声战斗演示](evidence/battle-1.5.mp4) · [选牌预览](evidence/aim.png) · [出牌](evidence/launch.png) · [强攻](evidence/strike.png) · [敌人反击](evidence/counter.png)

[首次启动](evidence/first-register.png) · [数据库设置](evidence/database.png) · [配点界面](evidence/stats.png) · [战斗预览](evidence/battle.png) · [完整试玩演示](evidence/gameplay.mp4)

## 2.4 旅人典藏

[地图入口](evidence/catalog-map.png) · [怪物图鉴](evidence/catalog-monsters.png) · [装备图鉴](evidence/catalog-gear.png) · [遗物](evidence/catalog-relics.png) · [数据统计](evidence/catalog-stats.png)

登录后按 **G** 查阅典藏，按 **1 / 2 / 3** 或 **Tab** 切换页面。点选条目或按方向键选取，**F** 切换分类，**F5** 刷新，**Esc** 或 **G** 回到原界面。战斗中打开会选中当前敌人，查阅不消耗回合。

| 页面 | 收录内容 | 记录规则 |
| --- | --- | --- |
| 怪物图鉴 | 4 种普通敌人、5 种精英、3 位首领的基础属性、招式、路线与赏金 | 进入战斗并保存后点亮，结算后显示个人胜负和最快取胜回合。实际属性随胜场提升。 |
| 装备图鉴 | 12 件装备和 7 件遗物，含夜市余辉印 | 获取后点亮并保留最高强化。未收录时也能查找来源。新开局仍需重新获取。 |
| 数据统计 | 已结算战斗、胜率、场均回合、最快取胜、精英击败数、分职业与分首领战绩 | 同局同层相同结果只统计一次。累计胜场按每局最高进度求和，胜率等仅统计已保存的逐场明细。 |

2.4 沿用 2.3 的存档格式。首次使用时 SQLite 与 MySQL 会新增 `ember_collection` 表，收藏跟随游戏账号和所选数据库。旧战绩中的对手和现有档位能证实的遭遇、物品与强化会补录，缺失的战斗和历史掉落不作推算。切换档位不会清空收藏。图鉴与存档在同一事务提交，写入冲突会一并回滚。

[CatalogView.java](src/com/it/zuiwen/ui/CatalogView.java) 绘制图鉴和统计页，[Journal.java](src/com/it/zuiwen/ui/Journal.java) 提取收录记录，[JdbcCareer.java](src/com/it/zuiwen/db/JdbcCareer.java) 负责保存和汇总。[CatalogIT.java](tests/CatalogIT.java) 测试跨进程读取、回档、账号隔离和界面操作。MySQL 隔离测试在 CareerIT 后依次运行 CatalogIT mysqlwrite 和 mysqlread。示例截图来自隔离的测试账号。

## 2.3 永夜降临

[52 秒游戏演示](evidence/night-2.3.mp4) · [章回录](evidence/chronicle.png) · [冰桥选路](evidence/land-1.png) · [女皇登场](evidence/arrival-1.png) · [永夜断桥](evidence/land-2.png) · [魔龙聚能](evidence/lord-2.png)

每章十层，第三章结束后从第四章起按相同顺序循环，敌人随进度增强。金币、装备、遗物、流派和胜场跨章保留。每三胜仍只能选择一次属性增强或休息恢复 30% 最大生命。第 2、5、8 层仍可选择挑战精英，每章首领奖励 80 金币。

| 章节 | 第 3、6、9 层 | 首领与应对 |
| --- | --- | --- |
| 暮钟之塔 | 沿同侧前进 | 灰烬钟王蓄力后重击，半血后进入狂怒。 |
| 霜镜王庭 | 可通过冰桥重新选路 | 霜镜女皇的霜镜会让下一回合受到的直接伤害减半。冰棱命中扣 5 点蓝，狂怒后扣 10 点。 |
| 永夜圣殿 | 断桥通向对侧 | 蚀月魔龙聚能时打出第 2 张攻击技能牌，下一回合吐息会减弱。龙噬命中时会吸血。 |

- 进入新章及首领战时播放专属过场，空格或鼠标单击跳过。地图按 **J** 进入章回录，按 **1 / 2 / 3** 连看各章序幕与首领登场，按 **Esc** 返回。回看不消耗回合，也不改变存档。开启减少动画会跳过自动演出，手动回看以静帧呈现。
- SQLite 和 MySQL 沿用原表。2.0 至 2.2 旧档保留正在挑战的旧塔和首领，下一章起按章号轮换。霜镜与聚能打断状态随回合存档。**旧版无法读取 2.3 写入的档位，如需回退请先备份。**
- 演示通过测试存档切换到不同楼层，使用游戏本身的绘制和混音代码录制。测试用例在 [NightTest.java](tests/NightTest.java)，包含旧档迁移、跨章三胜奖励、首领回合和过场交互。

## 2.2 元素觉醒

[流派选择](evidence/styles-MAGE.png) · [战斗预览](evidence/status-MAGE.png) · [中毒叠层](evidence/poison.png) · [铁壁格挡](evidence/response-WARRIOR.png)

在地图或从地图打开的角色页按 V，点选任意流派或按 1、2。两张技能牌成套更换。按 3 切回之前的常规技能，再按 Esc 返回。战斗中隐藏觉醒入口，已选流派继续生效。控制台在选路时输入 6。开局保留常规技能，第一层即可选择觉醒。

| 职业 | 流派 | 攻击 / 恢复 | 连招 |
| --- | --- | --- | --- |
| 战士 | 破阵 | 裂甲斩 / 赤血战吼 | 先破甲再追击，战意提高 8 点攻击，可以叠加 |
| 战士 | 铁壁 | 壁垒冲击 / 坚城 | 本回合护盾挡伤，成功抵挡后下回合获得战意 |
| 刺客 | 毒刃 | 毒牙 / 青蛇露 | 最多 3 层，每层每回合造成 6 点伤害，普攻每层增加 4 威力 |
| 刺客 | 影袭 | 夺影斩 / 夜鸦 | 夜鸦刻印，普攻或夺影斩引爆，追加 80% 攻击威力 |
| 法师 | 炽焰 | 炎爆 / 涅槃 | 灼烧每回合造成 12 点伤害，普攻灼烧目标回蓝 6 |
| 法师 | 霜华 | 霜棱 / 冰封 | 先寒冷减伤 30%，再冻结敌人跳过行动。首领改为本回合减伤 60% |

- 每次技能消耗 10 生命与 10 蓝量。持续伤害从施加当回合开始，在玩家行动后、敌人反击前结算，进食也会推进回合。若亡灵法师首次死亡，复生清空状态。战斗结束后清除所有临时效果，保留流派。不改变三胜奖励。
- 流派和状态随 MySQL 或 SQLite 存档保存，数据库表结构不变。2.0、2.1 旧档按原常规技能继续。2.2 存档无法降级读取，若需回退请事先备份。
- [Effects.java](src/com/it/zuiwen/ui/Effects.java) 负责状态变化、持续时间和保存。[Duel.java](src/com/it/zuiwen/ui/Duel.java) 用同一套计算处理预览和实际行动。[ElementsTest.java](tests/ElementsTest.java) 覆盖六种流派、技能、复活、首领、界面与读档。

## 2.1 深渊远征

[狐商夜市](evidence/market.png) · [精英路线](evidence/expedition-map.png) · [战斗预警](evidence/elite-5.png) · [远征装备](evidence/expedition-gear.png) · [速度与全屏](evidence/expedition-menu.png)

- 第 2、5、8 层各有一条精英路线和一条普通路线。血翼骑士吸血，符石守卫每三回合防御，幽影刺客每四回合双倍伤害，熔岩巨像半血后狂怒，亡灵法师首次倒下时复活一次。击败精英仍只算一胜。每三胜可二选一，增强属性或恢复 30% 最大生命。
- 普通战、精英战、首领战分别获得 24、60、80 金币。击败精英额外获得未集齐的远征装备。首胜后在选路前按 B 打开夜市，控制台输入 7。桃子和花酿鸡进包，蓝晶药剂即时回蓝，神秘装备从未拥有的远征装备中抽取，余辉印让进食额外回复 5 蓝量。货物每层刷新。购物不消耗回合，交易后自动存档。
- 按 C 打开角色页，按 4 切换远征装备。品质依次为普通、优秀、稀有、史诗和传说。强化当前穿戴装备每级需 50、75、100 金币，武器每级加 1 攻击，护甲每级加 1 防御，饰品每级增加 2 点恢复技能治疗。强化跟随单件装备。本局跨塔保留，重新开局清零。
- F11 切换全屏。按 Esc 后可切换 1、2、3 倍战斗速度。速度只改变动画时长。
- 可以读取 2.0 旧档。旧塔保留原路线，按已有普通胜场和首领胜场补发金币，下一座塔加入精英。2.1 写入的档位无法在 2.0 读取，如需回退请先备份。MySQL 和 SQLite 继续共用相同的存档格式，无须修改表结构。

## 2.0 本地模式与分享包

- 免安装版按 Windows 用户把数据保存到 `%LOCALAPPDATA%\EmberDuel`。SQLite 文件为 `ember.db`，模式选择为 `storage.txt`。完全退出游戏后可单独备份数据库，换电脑时放到新电脑的对应目录即可。个人数据库包含账号、手机号校验值与进度，请仅分享原始 ZIP。
- 项目 JAR 和 IDEA 默认使用工作目录中的 `.local`。旧项目已有 MySQL 配置时继续使用它。免安装版和开发版的设置目录分离。欲在免安装版使用原有 MySQL 账号，请连接同一个数据库。
- 在注册或登录页点底部「数据设置」。可连接本机 MySQL，或点击「使用本地模式」。本地与 MySQL 各自保存账号、两个档位、成就、排行榜和历史，不自动同步。SQLite 排行榜只包含同一个本地数据库里的玩家。
- 项目使用 [SQLite 建表文件](src/db/sqlite.sql)、SQLite JDBC 3.50.3.0、SLF4J 2.0.17 和 MySQL Connector/J 8.0.33。免安装包内置精简的 OpenJDK 27.0.1.1 x64 运行时。原始图标和多尺寸 ICO 位于 packaging。
- 重新发布时先运行 `./build.ps1`，再执行 `./package.ps1 -OpenJdk '本机 OpenJDK 27 目录' -Destination 'release-new'`。脚本仅收录游戏 JAR、四个依赖、启动器、运行时和玩家说明，不读取个人数据库。目标文件已存在时请使用另一个输出目录。

## 可选的 MySQL 模式

1. 启动 2.4 版，在注册页选择「数据设置」。本机地址固定为 127.0.0.1，已按 MySQL80 服务预填端口 3306，建议使用独立库 `ember_duel`。
2. 在「数据设置」窗口输入自己的 MySQL 用户名和密码。这是数据库登录信息，与游戏账号分开。点「连接 MySQL」。开启「缺库时创建」可在库不存在时建库，缺少表时会依次使用 [accounts.sql](src/db/accounts.sql)、[saves.sql](src/db/saves.sql)、[runs.sql](src/db/runs.sql)、[battles.sql](src/db/battles.sql)、[achievements.sql](src/db/achievements.sql) 和 [collection.sql](src/db/collection.sql) 建表。连接到旧版表时会自动追加可空的 `phone_hash` 列，原有账号保留。旧表首次升级需要 ALTER 权限。
3. 出现「MySQL 已连接」后再注册游戏账号。重启后在注册页点「已有账号登录」。未开启「记住密码」时，每次启动需先填 MySQL 密码。注册和登录页下方的「数据设置」可更换连接。

连接要求支持 TLS。初次建库需要 CREATE 权限，建外键时还需要对账号表和旅途表有 REFERENCES 权限。可由管理员先在目标库依次执行上面的六个建表文件，再给游戏专用 MySQL 用户授予这六张表的 SELECT、INSERT、UPDATE 权限。程序不需要系统管理权限。数据库不可用时会提示检查设置，不会退回临时账号。

MySQL 配置放在所用数据目录下的 `mysql.properties`，默认只保存端口、库名和 MySQL 用户名。可选「记住密码」使用 Windows 当前用户的 DPAPI，换电脑或用户时请重新填写。不要将 `.local` 文件夹交给他人。游戏密码用独立随机盐和 PBKDF2-HMAC-SHA256（600000 次）校验，参数参考 [OWASP 密码存储指南](https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html#pbkdf2)。账号表包含 ID、用户名、密码哈希、盐、迭代次数、启用状态及创建时间，用户名区分大小写。

可以在 Workbench 里执行以下只读查询，核对注册结果。如果使用了其他库名，请替换 `ember_duel`。

```sql
SELECT id, username, enabled, created_at
FROM ember_duel.ember_accounts
ORDER BY id DESC;
```

## 1.9 排行榜、成就和历史战绩

登录后按 **R** 打开旅人战绩。存档和战斗结算页右上角提供「战绩」入口，地图和战斗中也可以按 Esc 打开游戏菜单。按 **1 / 2 / 3** 切换榜单、成就和历史，按 Page Up 或 Page Down 翻页，按 R 或 Esc 返回原处。控制台版在选档时按 4，选路或战斗时按 8。

- **排行榜**覆盖同一游戏库中已启用且至少获胜一次的账号。每个账号显示一次，按单局最高胜场降序排列，同分并列。累计胜场取各局最高胜场之和，首领数按每局实际通过的十层塔数相加。左侧保留个人名次，点击刷新可重新获取榜单。
- **成就**永久绑定游戏账号。已解锁的成就显示日期，未解锁的成就显示进度。成就不改变属性、掉落、奖励和敌人强度。
- **历史战绩**仅显示当前登录账号的记录，按结算倒序列出时间、职业、塔和层、对手、回合、结算生命与胜负，每页 6 条。同局同层同一结果只记一次，读档后转败为胜则保留胜负各一条。
- **旧档升级**保留 1.8 的二进制存档格式。账号首次登录 1.9 时从仍存在的自动档和手动档恢复可确认的最佳进度。旧档缺失的逐场明细无法追溯。旧进度触发的成就使用首次导入日期，结算页旧档的记录时间为入库时间。
- **数据一致性**以账号 ID 和原局随机种子识别旅途，读取同局较早存档不会减少最高纪录。结算时把存档版本检查、战绩和成就放在同一事务中，旧窗口写入冲突时整体回滚。排行榜按需查询，不另存易过期的排名数字。

| 成就 | 解锁条件 |
| --- | --- |
| 初燃 | 首次胜利 |
| 三战三捷 | 单局 3 胜 |
| 融会贯通 | 单局 5 胜，解锁该职业全部技能 |
| 暮钟破晓 | 首次击败章节首领 |
| 遗物收藏家 | 单局集齐 6 件遗物 |
| 再攀高峰 | 单局 20 胜 |
| 三途旅者 | 战士、刺客、法师各至少胜一次 |
| 久经沙场 | 累计 30 胜 |
| 钟声止息 | 累计击败 3 次章节首领 |

## 1.8 存档、读档与难度

- **开始与继续**　主菜单的「继续旅途」恢复当前进行中的爬塔或远征。点左上角账号区域或按 **S** 打开经典爬塔存档页，按 1 读自动档、按 2 读手动档。爬塔中选择重新开局时，选职业和配点期间旧档仍在，确认出发后替换自动档。
- **自动保存**　确认出发、选择路线、处理事件、换装、切换技能、回合结算、选择三胜奖励、返回地图和进入下一座塔后写入当前数据库。战斗动画中点关闭会等本回合结算和写入完成。战败后自动档标为已结束，可以用手动档继续。
- **手动保存**　在地图、奇遇或战斗等待操作时按 Esc，进入「存档 / 读档」，按 S 或点「保存至手动档」。已有手动档时需再次确认覆盖。读取手动档会把该进度写入自动档，保留原手动档。控制台登录时也可以读档，选路和战斗时输入 9 手动保存并返回登录。
- **恢复范围**　职业、生命与蓝量、属性、食物、装备与空槽、遗物、已解锁及携带技能、塔号、当前路线和事件、累计胜场、敌方状态、回合、未领的三胜奖励和最近 12 条战斗记录。地图和后续掉落顺序按原种子恢复，敌人防御与首领狂怒跨读档保留。1.7 没有持久化旅途，原有账号可以直接使用。
- **异常处理**　写入失败会显示提示，可点击重试。若另一个窗口已更新同一档位，请先读最新进度。校验失败的档位不能读入，另一个档位仍可用。关闭游戏前请注意未保存提示。
- **难度**　前三场与原版数值相同。在原成长基础上，累计每 3 胜让后续敌人额外增加 2 点生命，每 6 胜额外增加 1 点攻击，首领也适用。三胜奖励、休息恢复比例和食物掉率不变。

存档表以账号 ID 和档位为联合主键，0 为自动档，1 为手动档。revision 用于避免多窗口覆盖。payload 为带格式版本及 CRC32 校验的二进制快照，不保存密码、手机号或连接信息。可在所选游戏库执行以下只读查询。

```sql
SELECT account_id, slot, job, chapter, floor_no, wins, revision, updated_at
FROM ember_saves ORDER BY updated_at DESC;
```

## 1.7 职业与角色搭配

从主菜单进入经典爬塔后，先选职业，再手动分配 20 点。每点可增加 10 生命、2 攻击或 1 防御。三个职业的基础防御均为 0。

| 职业 | 生命 / 攻击 / 蓝量 | 普攻 | 初始攻击 → 2 胜可换 | 初始恢复 → 5 胜可换 |
| --- | --- | --- | --- | --- |
| 战士 | 100 / 10 / 50 | 普通攻击 | 强力攻击 → 盾击 | 生命汲取 → 战地包扎 |
| 刺客 | 85 / 13 / 50 | 疾刺 | 伏影刺 → 残月斩 | 饮血术 → 暗影潜行 |
| 法师 | 80 / 10 / 70 | 星火 | 冰锥术 → 坠星术 | 星泉 → 月华 |

在地图或奇遇中按 **C** 打开角色页，按 **1 / 2 / 3** 切换装备、遗物、技能。点一件已获得的装备即可穿戴、替换或卸下。点已解锁的技能即可切换。按 C 或 Esc 返回。战斗中可以查看，无法换装或换技能。控制台版在选路线时输入 0。

- **装备**共 6 件。累计第 1、2、4 胜依次获得武器、护甲、饰品，第 5、7、8 胜依次获得各槽的另一件。每槽只能穿戴一件，空槽自动穿戴。
- **遗物**共 6 件。每座塔第 2、5、8、10 层胜利后随机获得一件未收集的遗物，集齐后停止掉落。持有即生效，例如风羽让普攻回复 3 蓝量，春芽让每份食物多恢复 12 生命。
- **技能**保留普攻，再选一种攻击技能和一种恢复技能。第 2 和第 5 胜解锁备选技能，当前技能保持不变。战士的盾击受防御加成，刺客的残月斩对半血及以下的敌人更强，法师的坠星术按扣费前的蓝量计算伤害。
- **三胜奖励**单独结算，仍须在属性增强与休息恢复 30% 最大生命之间二选一。换塔会保留职业、装备、遗物、技能和累计胜场，1.8 起关闭游戏可通过存档继续。

[1.7 演示](evidence/jobs-1.7.mp4)先展示刺客，再以法师重新开局。可以看到第二胜的战利品、切换坠星术、第三胜奖励以及第五胜后的角色页。视频使用测试账号，省略了部分战斗。

## 1.6 暮钟之塔

1. 每座塔十层，每层一场战斗。第一层从山门出发，第 2、5、8 层选上路或下路，之后一层沿已选路线走，第 4、7、10 层汇合。点击金色节点、下方路线按钮或按 1 / 2。可用方向键选择并按回车确认。按 Esc 进入菜单，再次返回会保留当前选择。
2. 第 2 至 9 层在战前触发一次奇遇。每次开局和进入下一座塔都会重新抽取敌人和事件。荒废熔炉、月下灵泉、林中药师、断崖残钟、守夜人和霜狼山隘各有两个选项。属性加成在本局持续有效，治疗和回蓝受上限约束。查看结果后按回车迎战。
3. **只有战斗胜利计入三胜奖励**。事件不算胜利。第 3、6、9、12……胜结算时必须二选一，跨塔连续计数。若首领战恰好是第 30 胜，也要先领奖才能前进。
4. 灰烬钟王每三回合依次蓄力、焚天钟鸣、余火。蓄力不造成伤害，重击威力为攻击力的 1.5 倍。回合结束时若钟王存活且生命不超过一半，从下一回合起攻击威力提高 20%。出牌前可查看本回合预计受到的伤害。
5. 登顶后可继续挑战下一座塔。累计胜场、属性、剩余生命、蓝量和背包保留，敌人也继续变强。重新开局会重置本局。1.8 起按账号保存地图进度。

[1.6 演示](evidence/climb-1.6.mp4)由测试面板正常分配 6 / 10 / 4 点，走完第一座塔并挑战首领，片中省略中间常规战斗。测试账号不连接真实数据库。

## 1.5 战斗表现

- 悬停或用方向键选牌即可在血条上预览生命消耗和预计伤害。斜纹仅表示预览，生命汲取的随机回血仍在出招时结算。点击或按回车出牌，键盘数字键也可以直接行动。
- 主角和敌人有单独的攻击与受击画面。命中定格只影响画面。普通模式 1 倍速下，玩家约在 0.33 秒时命中，存活的敌人约在 1.29 秒时反击。战斗菜单的「减弱动画」可跳过战斗演出。
- 按 **M** 切换战斗音效。按 **Esc** 在[菜单](evidence/menu.png)中分别开关音效和战斗音乐。两个开关默认开启，当前运行期间生效。无可用输出设备时自动静音，不改系统音量。
- [有声短片](evidence/battle-1.5.mp4)用四组测试对局展示敌人技能，后半段每个敌人单独开局。录制用同一个游戏面板和混音器。[完整演示](evidence/gameplay.mp4)包含账号页面、配点和连续战斗。

## 账号与配点界面

开场的旅人和钟塔与表单共用一幅背景，配点时三排刻度分别显示投入点数。手牌依次入场，悬停或用方向键选牌时会抬起。生命和蓝量数字在结算时立即更新，浅色部分短暂保留扣除量。按 Esc 进入菜单，可在「减弱动画」中切换为即时结算。

[注册页](evidence/register-small.png) · [普通攻击选中](evidence/small.png) · [强攻命中](evidence/strike.png) · [背包](evidence/bag.png) · [胜利奖励](evidence/reward.png)

## 账号与战斗功能

- 注册时输入 1 开头的 11 位半角数字，登录无需手机号。点「忘记密码」或按 Alt+3，依次[查用户名](evidence/find.png)、[验证号码](evidence/phone.png)、[设置新密码](evidence/reset.png)。重置后原密码失效。此功能仅核对号码，不发送短信，适用于本机课设演示，请用模拟手机号及独立密码。
- 旧版 MySQL 账号用原密码登录成功后可以补绑，也可以暂时跳过。未绑号码时无法通过手机重置。账号表用独立随机盐和校验值保存手机号，不明文保存。更早版本仅存在内存中的账号无法迁移。
- 战士与刺客初始蓝量 50，法师 70。普通攻击不消耗资源，攻击和恢复技能每次消耗 10 生命和 10 蓝量，再结算返还效果。每胜一场恢复最大蓝量的 30%，不超过上限。战败后敌人随机说一句[嘲讽台词](evidence/defeat.png)。
- 每次胜利有 30% 的概率获得一份食物，五种等概率，自动加入[背包](evidence/bag.png)。按 4 或点背包打开，点击食物或按对应数字使用。吃一份消耗一次行动，接着敌人反击。满血不浪费道具。打开空包或按 Esc 返回不会消耗回合。背包在同一局中跨场保留，重新开局清空。

| 快捷键 | 食物 | 恢复生命 |
| --- | --- | --- |
| 1 | 桃子 | 10 |
| 2 | 煎蛋 | 20 |
| 3 | 花酿鸡 | 30 |
| 4 | 黑背鲈鱼 | 40 |
| 5 | 白玉汤 | 50 |

图形版和 [控制台版](src/ConsoleApp.java) 共用账号和战斗规则。控制台双击 `run-console.bat`，使用图形版选定的数据模式。菜单选 1 登录、2 注册、3 忘记密码、0 退出。

## 试玩

- 启动先注册账号，随后用密码和验证码登录。已有账号，可选「已有账号登录」。
- 创建角色时点击职业或按 1 / 2 / 3 选择战士、刺客或法师。三项投入均为 0，可自由分配 20 点。点 + 分配，点 − 收回。分完后点「确认出发」进入爬塔地图。选择山门，对战初级战士。
- 按 1 普攻、2 攻击技能、3 恢复技能，或直接点牌。左右方向键切换高亮，回车确认。点击或按键可跳过入场。每张牌代表一次行动，无需抽牌。
- 右下角敌方血条下方显示这次反击，剑和盾分别表示攻击和防御。技能牌显示考虑敌方防御后的伤害。战士的生命汲取只回血，先扣 10 点再随机恢复 0～20 点。生命不超过 10 或蓝量不足 10 时仍可普攻和使用食物。
- 在战斗中按 Esc 可打开菜单，重新配点、注册、登录或减弱动画。重新配点也从 0 开始，确认出发才会替换当前对局。
- 游戏账号保存到当前数据库，建议使用独立的试玩密码。用户名 3～16 位，密码 3～8 位且须包含字母和数字。验证码区分大小写，点验证码可更换。密码连续输错三次，本次运行内会锁定该账号。关闭后重新登录可读取该账号的存档。
- 战后保留剩余血量，不自动回血。每胜一场，后续敌人的生命、攻击、防御基础成长分别为 10、3、2，1.8 的额外成长见上文。
- 第 3、6、9……场胜利后必须[二选一](evidence/reward.png)。选「属性增强」获得生命上限 +30、攻击 +5、防御 +3，当前生命不变。选「休息」恢复最大生命值的 30%，不超过生命上限。界面会预告实际恢复量。点击奖励或用方向键选中并按回车确认，再按回车回到地图。

## 源码说明

原项目留在原目录。本工程在原有类的副本上增加手机号、蓝量和背包，新增 `Consumable` 食物类，控制台入口为 `ConsoleApp`。图形版把阻塞等待键盘输入的战斗循环改成由界面分步触发，在独立的 [Duel.java](src/com/it/zuiwen/ui/Duel.java) 中复用原有角色类、伤害计算和防御减伤。图形版修正了普通攻击和猛击漏扣血、法师技能名不匹配、坦克防御误伤自身的问题。坦克防御时不攻击，减伤 50% 只持续到玩家下一次有效行动结束。使用生命汲取或食物也会让防御到期。只打开背包、取消操作或技能不可用时不会消耗回合。如果坦克再次防御，下一回合重新获得减伤。图形版普通敌人先按原来的各 50% 概率决定攻击或技能，提前展示意图。控制台也通过同一个 Duel 类结算。

| 文件 | 作用 |
| --- | --- |
| [JdbcAccounts](src/com/it/zuiwen/db/JdbcAccounts.java) | 两种模式共用的账号、手机号和密码逻辑 |
| [SqliteAccounts](src/com/it/zuiwen/db/SqliteAccounts.java) | 本地数据库自动初始化与连接 |
| [MySqlAccounts](src/com/it/zuiwen/db/MySqlAccounts.java) | MySQL 建库建表与连接 |
| [Career](src/com/it/zuiwen/db/Career.java) | 战绩数据结构、成就条件与进度 |
| [JdbcCareer](src/com/it/zuiwen/db/JdbcCareer.java) | 按账号去重、排行榜、逐场战绩、成就入库 |
| [CareerView](src/com/it/zuiwen/ui/CareerView.java) | 个人概览、榜单、成就和历史翻页 |
| [JdbcSaves](src/com/it/zuiwen/db/JdbcSaves.java) | 按登录账号读取两个档位，按版本号写入 |
| [SaveGame](src/com/it/zuiwen/ui/SaveGame.java) | 生成、校验与还原版本化游戏快照 |
| [Journal](src/com/it/zuiwen/ui/Journal.java) | 存档预览、读档、写入与并发保护 |
| [DbSettings](src/com/it/zuiwen/db/DbSettings.java) | 读写连接设置和 Windows 凭据保护 |
| [GamePanel](src/com/it/zuiwen/ui/GamePanel.java) | 输入、菜单、账号与回合计时 |
| [Arena](src/com/it/zuiwen/ui/Arena.java) | 舞台、界面、入场和战斗特效 |
| [Art](src/com/it/zuiwen/ui/Art.java) 与 [Ink](src/com/it/zuiwen/ui/Ink.java) | 加载图集、字体、图标与纹饰 |
| [Skin](src/com/it/zuiwen/ui/Skin.java) | 表单、按钮、配点刻度、菜单与飘火 |
| [Loadout](src/com/it/zuiwen/ui/Loadout.java) | 职业、技能、装备栏、遗物与掉落顺序 |
| [HeroView](src/com/it/zuiwen/ui/HeroView.java) | 职业选择、角色面板和[新增图集](evidence/art-1.7.md) |
| [Tower](src/com/it/zuiwen/ui/Tower.java) | 每座塔的路线、随机事件、战斗与胜利衔接 |
| [TowerView](src/com/it/zuiwen/ui/TowerView.java) | [地图、事件插画与首领素材](evidence/art-1.6.md)的配套界面 |
| [Stage](src/com/it/zuiwen/ui/Stage.java) | 火盆、鸟群、山雾、飘烬与击败效果 |
| [Sound](src/com/it/zuiwen/ui/Sound.java) | 合成 14 种音效、战斗音乐、实时与录制混音 |
| [动作图集](evidence/art-1.5.md) | 1.5 角色动作素材与生成提示词 |
| [src/art](src/art) | [战斗原画和图集](evidence/art.md)及[开场和物品图集](evidence/art-1.4.md) |

## 重新打包与检查

在项目目录的 PowerShell 中运行 `./build.ps1` 重新生成可执行的 `EmberDuel-2.4.jar`。如只在 IDEA 中修改和运行源码，无需重新打包。以下测试使用 JDK 17，离屏渲染游戏本身，截图输出到 evidence。截图与视频使用测试替身或隔离测试库，避免往正式库写入演示账号。账号测试见 [DatabaseIT.java](tests/DatabaseIT.java)。跨进程存档测试依次执行 [SaveIT](tests/SaveIT.java) 的 write、read 、[ConsoleSaveIT](tests/ConsoleSaveIT.java) 和 [CareerIT](tests/CareerIT.java) 的 write、read，仅用于独立的本机测试实例，需配置 EMBER_TEST_PORT 和 EMBER_TEST_SECRET，测试库为 emberdueltest。最后五条录制命令可选，需已安装 ffmpeg。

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

