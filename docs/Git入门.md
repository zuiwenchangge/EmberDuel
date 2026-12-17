# 余烬之境 · 第一次用 Git

**先记住一件事。** 在 IDEA 按 Ctrl+S，改动写进了磁盘文件。执行一次 `git commit`，这些改动才有了可以找回的历史记录。每做完一个能单独说明的小改动，就值得提交一次。

## 1. 找到项目，看看已经有哪些版本

建议在 IDEA 用“文件 → 打开”直接打开主目录 `E:\codex\java课设\EmberDuel`。在底部打开“终端”，选 PowerShell。也可以在 Windows 里打开 PowerShell。下面的命令逐行执行，遇到报错先停下。

```powershell
Set-Location -LiteralPath 'E:\codex\java课设\EmberDuel'
git rev-parse --show-toplevel
git status
git --no-pager log --oneline --decorate -6
git tag --list
```

- 第一条进入项目。第二条打印仓库根目录，末尾应当是 `EmberDuel`。上一级“java课设”还有其他资料。
- `On branch main` 表示在主分支。看到 `working tree clean`，表示当前没有待提交的改动。被忽略的存档和打包文件仍可能存在。
- 历史从新到旧排列。每行开头的短编号能定位一次提交。HEAD 表示当前所在位置，main 会随着提交往前走，标签固定标记某个版本。

| 标签 | 这个节点保存了什么 | 来源 |
| --- | --- | --- |
| `before-3.1` | 早期课堂项目的 7 个 Java 文件 | fightinggame-before31.zip |
| `v3.1` | 秘藏寻踪 | fightinggame-before32.zip |
| `v3.2` | 万象藏馆 | fightinggame-before33.zip |
| `v3.3` | 暗潮远征 | fightinggame-before331.zip |
| `v3.3.1` | 贪婪与代价 | 建库时的开发目录 |

旧提交按源码备份顺序导入，时间代表导入时间。3.1 至 3.3 的备份没有附带依赖和演示文件，所以按脚本补入了当前 `lib` 中的四个 JAR，并补入对应 README 引用的演示资料。只有运行包的其他旧版本没有单独建立源码标签。教程在 3.3.1 之后另存为一次文档提交。

**试着读一次真实改动。** 下面两条命令只查看，不会改文件。

```powershell
git --no-pager diff v3.3 v3.3.1 -- src/App.java
git --no-pager log --oneline -- src/App.java
```

第一条里，以减号开头的旧行写着“3.3 暗潮远征”，加号开头的新行写着“3.3.1 贪婪与代价”。这次只改了一行窗口标题。第二条可以找出哪些提交动过这个文件。

## 2. 动手做一次安全练习

先执行 `git status`。只有在 main 分支且工作区干净时再练习。练习使用新的分支和文件，做完切回 main。若提示分支或文件已存在，先停下，换个未用过的名字。

```powershell
git switch -c practice/first-commit
New-Item -ItemType File -Path 'docs/git-practice.txt' -Value '我的第一次 Git 练习'
git status --short
```

看到 `?? docs/git-practice.txt`，表示 Git 发现了新文件。此时它还没有进入下一次提交。新文件在暂存前通常不会出现在普通的 `git diff` 里。

```powershell
git add -- docs/git-practice.txt
git status --short
git --no-pager diff --cached
```

现在会看到 `A`。可以把暂存区想成“这次准备保存的清单”。`add` 选中的是文件此刻的内容，之后再改，需要重新 add。想取消选择可以运行 `git restore --staged -- docs/git-practice.txt`，文件仍留在磁盘。若取消了，继续前请再 add 一次。

```powershell
git commit -m "练习：记录第一次 Git 提交"
git --no-pager log -1 --oneline
git status
```

记下第一行的短编号。确认最后看到工作区干净，再试一次撤销。**下面只在刚创建的练习分支、且最新一条确实是自己的练习提交时执行。**

```powershell
git revert --no-edit HEAD
git --no-pager log -2 --oneline
git switch main
git status
```

练习文件消失了，因为 revert 新增了一次方向相反的提交。两次记录都还在练习分支。切回 main 后，游戏源码和主分支历史都保持原样。练习分支可以留下来复习。

## 3. 以后每次改代码就走这几步

例如修改了 `src/App.java` 的窗口标题。先保存文件，运行游戏或相应测试，确认效果。下面的文件名和提交说明要换成你实际改的内容。

```powershell
git status --short
git --no-pager diff -- src/App.java
git add -- src/App.java
git --no-pager diff --cached
git commit -m "调整启动窗口标题"
git status
```

| 命令 | 看什么 |
| --- | --- |
| `git status --short` | `??` 是新文件，`M` 是修改，`D` 是删除。左列为已暂存，右列为未暂存 |
| `git diff` | 已跟踪、还没放进暂存区的改动 |
| `git add -- 文件名` | 选中要提交的文件，可用空格分隔多个路径，含空格的路径要加引号 |
| `git diff --cached` | 这次实际会提交什么。看到误选的文件就先取消暂存 |
| `git commit -m "说明"` | 给这次改动写一句能看懂的话，并保存到本地历史 |

用 IDEA 也能完成同样的事。打开“提交”窗口（Windows 默认快捷键 Ctrl+K），勾选相关文件，双击查看改动，输入说明，点“提交”。在 Git 工具窗口的“日志”中可以点选历史提交查看差异。若在父工程里没有识别仓库，直接打开上面的主目录，再用终端核对路径。

**大改动可以先开分支。** 在干净的 main 上运行 `git switch -c feature/menu`，照常修改、测试、提交。做好后运行 `git switch main`，再运行 `git merge --ff-only feature/menu`。如果提示不能快进合并，保留两个分支，先比较历史。

**正式发布再加标签。** 例如真正完成 3.3.2、确认提交正确并通过测试后，执行 `git tag -a v3.3.2 -m "余烬之境 3.3.2"`。标签本身不会改游戏标题、脚本或 JAR 文件名。普通修改只需要 commit。

## 4. 写错了，怎么找回

优先选能保留现有工作的操作。执行前先看 `git status`。还没提交过的内容，Git 未必能找回。

| 目的 | 操作 |
| --- | --- |
| 只查看旧文件 | `git --no-pager show v3.3:src/App.java` |
| 不小心 add 多了 | `git restore --staged -- src/App.java`，保留磁盘上的修改 |
| 想恢复某个旧文件 | 先提交手上的修改，再运行 `git restore --source=v3.3 -- src/App.java`。它会覆盖该文件，之后检查 diff、测试，再决定是否提交 |
| 想撤销最近一次普通提交 | 先确认工作区干净，用 `git log -1` 看清要撤销的提交，然后运行 `git revert --no-edit HEAD`。如果冲突且不想继续，用 `git revert --abort` |

想完整看看 3.3 的样子，建议另建一个目录。下面的命令从主目录执行，目标目录必须尚不存在。

```powershell
git worktree add --detach '..\EmberDuel-v3.3-preview' v3.3
Set-Location -LiteralPath '..\EmberDuel-v3.3-preview'
.\build.ps1
.\run.bat
```

这里需要 JDK 17 或更高版本。先构建再启动，因为根目录的游戏 JAR 没有收进 Git。预览目录可独立运行，避免让旧程序读写新存档。若想在预览里继续开发，先用 `git switch -c fix/old-version` 建分支。回到主目录用第一节的 Set-Location 命令。

## 5. 两个目录如何配合

- **默认在 EmberDuel 改和提交。** 它的 main 是日常使用的主线。
- `E:\IJ IDEA\project1\fightinggame` 是另一份独立仓库。它的 origin 指向本机 EmberDuel，文件不会自动同步。不要把两个窗口里的同名文件当作同一个文件。

在主目录完成提交后，想让 IDEA 副本跟上，先在副本中确认当前位于 main、没有本地改动，再运行以下命令。只会拉取已提交的内容。

```powershell
Set-Location -LiteralPath 'E:\IJ IDEA\project1\fightinggame'
git status
git pull --ff-only --tags origin main
```

如果改动已经写在 fightinggame，先在那里提交。再到 EmberDuel 的干净 main 上执行下面的命令。两边各自都有新提交时，最后一步会安全停下，此时请保留两份代码，先看差异。

```powershell
Set-Location -LiteralPath 'E:\codex\java课设\EmberDuel'
git fetch 'E:/IJ IDEA/project1/fightinggame' main
git --no-pager log --oneline --left-right main...FETCH_HEAD
git merge --ff-only FETCH_HEAD
```

## 6. 备份、隐私和 GitHub

两个仓库的提交作者都是 `zuiwen`，邮箱暂用 `zuiwen@local.invalid`，只对各自仓库生效。可以用 `git config --local user.name` 和 `git config --local user.email` 查看。若要让将来的提交关联 GitHub，复制 GitHub 邮箱设置里给你的 noreply 地址或已验证邮箱，在需要提交的目录执行 `git config --local user.email "替换成你的邮箱"`。更改只影响新提交。

目前没有上传 GitHub。两个项目都在 E 盘，同一块盘损坏可能一起丢失。上级目录的 `EmberDuel-3.3.1.bundle` 是建库时的一次离线备份，可以复制到另一块硬盘。以后有重要提交时，在主目录重新制作一个带时间的新文件。

```powershell
$file = "..\EmberDuel-$(Get-Date -Format 'yyyyMMdd-HHmmss').bundle"
git bundle create $file --all
git bundle verify $file
```

要从初始备份恢复，在“java课设”目录执行下面的命令。请选择还不存在的新目录，以便保留手头的项目。

```powershell
Set-Location -LiteralPath 'E:\codex\java课设'
git clone '.\EmberDuel-3.3.1.bundle' '.\EmberDuel-恢复'
Set-Location -LiteralPath '.\EmberDuel-恢复'
git tag --list
.\build.ps1
```

备份只包含制作时该仓库中已提交的版本。个人存档 `.local/`、MySQL 设置、IDEA 本机配置、编译目录、发布包、旧 ZIP 和未收录的测试截图都不在其中。要保留游戏进度，请退出游戏后另行私密备份存档。新截图若确实需要随 README 保存，检查没有个人信息后，可单独执行 `git add -f -- evidence/具体文件名.png`。不要对整个目录强制添加。
