# Monica Steam · 未发布 / Unreleased

## 中文

- 令牌列表和账号切换器支持按分组、标签及备注搜索。可在本地持久账号的编辑窗口设置分组、标签、备注和置顶，并在令牌页按组筛选。
- 复用 MonicaPass 的扫码取景框、相册入口、账号选择面板、搜索栏、筛选菜单、多选工具栏、主密码输入框、设置开关和缩放滑块。改进小屏、大字号及减弱动画模式下的交互。
- 修复部分以斜杠开头或结尾的 Base64 密钥导入后验证码不一致的问题。令牌卡片按周期复用验证码，移除重复计时任务。
- 选择一个账号可导出 .maFile，选择多个可导出 ZIP。写入文件前需重新验证身份。导入 ZIP 时先预览，逐个勾选要替换的账号，跳过同一压缩包内 Steam ID 重复的条目及会导致已有凭据丢失的替换。

## English

- Search tokens and the account switcher by group, tag or note. Edit groups, tags, notes and pins for saved local accounts and filter tokens by group.
- Updated the scanner, gallery access, account picker, search bar, filter menus, selection toolbar, master password field, switches and scale slider with MonicaPass components. Improved support for small screens, large text and reduced motion.
- Fixed incorrect codes after importing some Base64 keys with leading or trailing slashes. Token cards reuse codes within each period and no longer run a redundant timer.
- Export one selected account as a .maFile or several as a ZIP after fresh authentication. Review ZIP imports and explicitly select accounts to replace. Duplicate Steam IDs within an archive and replacements that would drop existing credentials are skipped.
