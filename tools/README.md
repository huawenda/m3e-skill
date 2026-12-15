# tools/ — 维护脚本

这些脚本只用于维护仓库，**不会**进入 `dist/m3e.zip`。所有脚本都可以从任意目录运行，
默认路径按仓库根与 `skills/m3e/` 推导。

| 脚本 | 用途 | 用法 |
| --- | --- | --- |
| `check_links.py` | 校验 `skills/m3e/` 内 `*.md` 的引用都能在 skill 目录内解析，拦截指向 skill 外的引用 | `python tools/check_links.py [--skill-dir PATH]` |
| `package_skill.py` | 按白名单打包 `skills/m3e/` → `dist/m3e.zip`（顶层目录 `m3e/`，POSIX 分隔符） | `python tools/package_skill.py [--source PATH] [--out DIR]` |
| `audit.py` | 自检：frontmatter、必需文件、文档口径一致性、发布包结构与内容 | `python tools/audit.py [--skill-dir PATH] [--dist ZIP]` |
| `check_upstream.py` | 查询 Google Maven 最新版本，与 `references/version-baseline.md` 记录的版本比对 | `python tools/check_upstream.py [--offline]` |
| `sync-docs/sync.py` | 拉取 m3.material.io 最新快照到 `docs/official/latest/` 并生成 `diff.md` | `python tools/sync-docs/sync.py [--dry-run] [--snapshot ID] [--with-json]` |
| `extract_rules.py` | 从官网镜像 md 中抽取 Do/Don't、要求句与表格 | `python tools/extract_rules.py <file.md>` 或 `--all <dir> <out.json>` |
| `grab_tokens.py` | 下载 AndroidX `*Tokens.kt` 并打印常量值 | `python tools/grab_tokens.py ButtonSmallTokens.kt ...` |

## 常见流程

```bash
# 提交前检查
python tools/check_links.py
python tools/package_skill.py
python tools/audit.py

# 官方文档更新
python tools/sync-docs/sync.py --dry-run
python tools/sync-docs/sync.py
# 查看 docs/official/latest/diff.md 后更新 skills/m3e/references/ 与基线日期

# 版本基线核对
python tools/check_upstream.py --offline
```
