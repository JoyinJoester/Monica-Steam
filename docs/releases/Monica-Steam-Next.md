# Monica Steam · 未发布 / Unreleased

## 中文

- 令牌列表和账号切换器支持按分组、标签及备注搜索。可在本地持久账号的编辑窗口设置分组、标签、备注和置顶，并在令牌页按组筛选。
- 复用 MonicaPass 的扫码取景框、相册入口、账号选择面板、搜索栏、筛选菜单、多选工具栏、主密码输入框、设置开关和缩放滑块。改进小屏、大字号及减弱动画模式下的交互。
- 登录、聊天、市场和数据库表单采用新版输入框。语言选择、底部弹窗、顶栏菜单和筛选项同步更新，展开与收起会跟随减弱动画设置。令牌列表、账号切换器和扫码选账号面板支持拖动滚动条快速定位。
- 设置页采用新版分组面板和浮动搜索栏，退出搜索后回到原来的滚动位置。在导航设置中可开关触觉反馈，选择轻、强两档，调到 0 即关闭。重新打开时恢复上次使用的强度。
- 创意工坊筛选面板将“重置”和“应用”固定在底部，横屏展开筛选项时也能直接操作。宽屏导入预览将操作按钮并排显示，为列表留出更多空间。
- 创意工坊详情页先显示作品名和基本信息，缺少封面时跳过预览区域，避免横屏首屏空白。
- 修复首次启动时主密码设置页面可能因重复滚动容器而崩溃的问题。
- 修复部分以斜杠开头或结尾的 Base64 密钥导入后验证码不一致的问题。令牌卡片按周期复用验证码，移除重复计时任务。
- 选择一个账号可导出 .maFile，选择多个可导出 ZIP。写入文件前需重新验证身份。导入 ZIP 时先预览，逐个勾选要替换的账号，跳过同一压缩包内 Steam ID 重复的条目及会导致已有凭据丢失的替换。

## English

- Search tokens and the account switcher by group, tag or note. Edit groups, tags, notes and pins for saved local accounts and filter tokens by group.
- Updated the scanner, gallery access, account picker, search bar, filter menus, selection toolbar, master password field, switches and scale slider with MonicaPass components. Improved support for small screens, large text and reduced motion.
- Updated text fields in sign-in, chat, market and database forms, along with the language picker, bottom sheets, toolbar menus and filters. Expandable sections respect reduced motion. Drag the scrollbar to navigate long token lists or pick an account in the switcher or scanner.
- Settings now uses grouped panels and a floating search bar. Closing search restores your scroll position. In navigation settings, choose light or strong haptic feedback, or set the slider to 0 to turn it off. Switching it back on restores the last strength.
- Workshop filters keep Reset and Apply visible at the bottom when more options appear in landscape. Import actions sit side by side on wide screens to leave more room for the list.
- Workshop details show the title and metadata first and skip missing cover images so the page opens with visible content in landscape.
- Fixed a crash caused by nested scrolling on the first-run master password setup screen.
- Fixed incorrect codes after importing some Base64 keys with leading or trailing slashes. Token cards reuse codes within each period and no longer run a redundant timer.
- Export one selected account as a .maFile or several as a ZIP after fresh authentication. Review ZIP imports and explicitly select accounts to replace. Duplicate Steam IDs within an archive and replacements that would drop existing credentials are skipped.
