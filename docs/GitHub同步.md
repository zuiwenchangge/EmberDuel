# 余烬之境 · 从本机同步到 GitHub

[打开私有仓库 zuiwenchangge/EmberDuel](https://github.com/zuiwenchangge/EmberDuel) · [查看 main 的提交历史](https://github.com/zuiwenchangge/EmberDuel/commits/main/) · [查看版本标签](https://github.com/zuiwenchangge/EmberDuel/tags)

记住这个顺序就够了。**开工前先拉取，改完后先提交，再推送，最后去网页核对。** 保存文件只改变本机文件，commit 把选中的改动记入本地历史，push 才把提交送到 GitHub。

## 第一步　选一个目录

在 IDEA 底部打开“终端”，选择 PowerShell。两个目录任选一个。建议平时固定用同一个，换目录时再同步。

| 你正在使用的项目 | PowerShell 命令 |
| --- | --- |
| EmberDuel 主目录 | `Set-Location -LiteralPath 'E:\codex\java课设\EmberDuel'` |
| IDEA 副本 | `Set-Location -LiteralPath 'E:\IJ IDEA\project1\fightinggame'` |

两边都已经配置了 `origin`，它是 GitHub 仓库地址的简称。`main` 是主分支。IDEA 副本还保留了原来的本机地址 `local-main`，日常使用 `origin` 即可。两个文件夹里的文件不会自动跟着另一边变化。

```powershell
git remote get-url origin
git status -sb
```

第一行应返回 `https://github.com/zuiwenchangge/EmberDuel.git`。第二行应显示 `## main...origin/main`。如果下面还列出了文件，说明已经有尚未提交的修改，先按第三步检查和提交自己的修改。若当前分支不是 main，先确认自己是否在做分支练习。

## 第二步　开始改代码前拉取

在工作区干净的 main 分支执行下面的命令。它会把另一台电脑或另一个目录已经推送的版本带回来。

```powershell
git pull --ff-only --tags origin main
```

看到 `Already up to date.` 表示已经是最新。看到 `Fast-forward` 表示拉到了新提交。若出现错误，先看文末的处理办法。

## 第三步　把改动保存为本地提交

假设刚修改了游戏窗口标题，文件为 `src/App.java`。先在 IDEA 中保存并检查运行效果，然后逐行执行。实际操作时把文件名、说明换成本次修改内容。

```powershell
git status --short
git --no-pager diff -- src/App.java
git add -- src/App.java
git --no-pager diff --cached --stat
git --no-pager diff --cached
git commit -m "调整游戏窗口标题"
```

- `M` 表示修改，`??` 表示新文件，`D` 表示删除。还没加入暂存区的新文件不会出现在普通 diff 里。
- 改了多个文件，可以用 `git add -- src/App.java README.md` 一起选择。新建的源码和测试也需要 add。
- 提交前检查暂存区。如果误选了 README，运行 `git restore --staged -- README.md` 取消选择，文件本身仍保留。
- 如果没有实际改动，Git 会提示 `nothing to commit`，跳过提交即可。

## 第四步　上传到 GitHub

```powershell
git push origin main
```

看到 `main -> main` 说明推送成功。`Everything up-to-date` 表示没有新的提交可推送。如果网页上仍没有你刚写的代码，检查是否忘记了 add 或 commit，或者改的是另一个目录。

## 第五步　核对有没有传上去

```powershell
git fetch origin
git status -sb
git --no-pager log -1 --oneline
git rev-parse HEAD origin/main
```

最后两行长编号相同，表示当前提交和刚取回的远程 main 一致。再打开上面的“提交历史”链接，核对最新说明和短编号。若状态仍列出文件，这些工作区改动还没进入该提交。

**换到另一个项目目录时，重新执行第一、二步。** 比如上午在 IDEA 副本里改完并推送，晚上打开 EmberDuel 主目录，只要工作区干净，直接拉取就能接着写。

## 也可以全程在 IDEA 操作

1. 先确认打开的是上表中的项目，在 Git 菜单里选择 Pull，确认来源为 `origin`、分支为 `main`。
2. 写完代码后按 Ctrl+K 打开提交窗口。勾选要上传的文件，双击查看差异，输入提交说明。
3. 点击 Commit。完成后按 Ctrl+Shift+K 打开 Push 窗口，核对目标为 `origin/main`，再点 Push。也可以选择 Commit and Push 一次完成两步。
4. 打开 Git 工具窗口的 Log，或到 GitHub 网页检查最新提交。若快捷键和你的键位设置不同，使用 Git 菜单里的同名操作。

## 准备发布新版本时

日常更新只需提交并推送。等真的完成下一个版本、更新版本号并测试通过后，才需要给对应提交加标签。以下用未来的 3.3.3 举例，当前无需执行。

```powershell
git --no-pager log -1 --oneline
git tag -a v3.3.3 -m "余烬之境 3.3.3"
git push origin main
git push origin v3.3.3
```

标签记录源码位置。安装包需要另外构建。不要重复使用已有标签名。

## 常见问题

| 看到的提示 | 处理方法 |
| --- | --- |
| `ahead 1` | 本地多了一个提交，运行 `git push origin main` |
| `behind 1` | 远端多了一个提交，工作区干净时执行第二步 |
| `non-fast-forward`、`rejected` 或两边各有新提交 | 先提交本地工作，在干净的 main 上运行 `git fetch origin` 和 `git log --oneline --left-right main...origin/main` 看双方改动。如果这些本地提交还没分享过，可执行 `git rebase origin/main`，成功后再推送。遇到冲突拿不准时用 `git rebase --abort` 回到操作前，保留双方记录，不要强推 |
| `Repository not found` | 私有仓库要用有权访问的账号。先用浏览器登录 zuiwenchangge 打开仓库，再核对 `git remote get-url origin` |
| `not a git repository` | 当前目录不对，返回第一步 |
| 刚下载的项目没有游戏 JAR | 使用 JDK 17 或更高版本，在根目录运行 `.\build.ps1`，成功后运行 `.\run.bat` |

本机两个仓库都已设置新提交作者 `zuiwenchangge` 和 GitHub 隐私邮箱。旧提交保留原署名。换电脑时，在空目录的上一级运行 `git clone https://github.com/zuiwenchangge/EmberDuel.git`，进入新项目后配置该电脑的提交身份。

```powershell
Set-Location -LiteralPath '.\EmberDuel'
git config --local user.name zuiwenchangge
git config --local user.email '246085909+zuiwenchangge@users.noreply.github.com'
```

**隐私提醒**　个人存档、数据库配置、构建目录和安装包都已忽略。不要把密码或访问令牌写进源码、提交说明或远程地址。需要保留本地存档时，请退出游戏后单独备份 `.local`。
