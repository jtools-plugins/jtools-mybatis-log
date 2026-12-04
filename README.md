# JTools MyBatis Log

在 IntelliJ IDEA 的运行 / 调试控制台查看 **回填参数后的 SQL 和执行耗时**，并通过编辑器行号栏在 **Java Mapper 方法与 XML SQL** 之间双向跳转。

[下载 v1.1.4](./releases/jtools-mybatis-log-1.1.4.jar) · [安装](#安装) · [SQL 日志](#sql-日志) · [Mapper 双向跳转](#mapper-双向跳转) · [插件设置](#插件设置) · [常见问题](#常见问题) · [更新日志](#更新日志)

## 安装

1. 在 IntelliJ IDEA 中安装并启用 [JTools](https://plugins.jetbrains.com/plugin/com.lhstack.tools)（插件要求 JTools 的 API 版本不低于 `103`）。
2. 下载 [jtools-mybatis-log-1.1.4.jar](./releases/jtools-mybatis-log-1.1.4.jar)，在 **JTools 的插件管理**中导入这个 JAR，而不是在 IDEA 的插件设置里「从磁盘安装插件」。升级时先在 JTools 中卸载旧版，再导入新版。
3. 打开 Java 项目，在 JTools 中选择 `jtools-mybatis-log` 查看当前项目的设置。通过 IDEA 的 Java 运行配置启动或调试应用，执行一条 Mapper 查询后查看控制台。

## SQL 日志

插件会在 IDEA 启动应用时自动挂载随包提供的 Agent，无需修改业务代码或额外引入 Maven 依赖。支持 MyBatis、MyBatis-Plus，也能补充受支持的 MyBatis-Plus / PageHelper 分页参数（例如 `LIMIT`、`ORDER BY`）。

每条日志包含 Mapper 语句 ID、回填参数后的 SQL 和 MyBatis 执行耗时（毫秒）。下图使用内存 H2 数据库的示例订单，参数 `42` 和 `'PAID'` 已写回 SQL。

![SQL 控制台：demo.OrderMapper.findById、含回填参数的完整查询和 48ms 执行耗时](./images/sql-console.png)

> 日志会显示实际参数值，分享前请脱敏，或在插件中排除对应语句。日志的格式化和过滤不会改变应用发给数据库的 SQL。

## Mapper 双向跳转

- **Java → XML：** 点击方法声明左侧带 `<>` 的鸟形图标，跳到对应 SQL 标签。

  ![Java Mapper：read 和 change 的方法声明左侧显示跳到 XML 的鸟形图标](./images/mapper-java.png)

- **XML → Java：** 点击 SQL 标签左侧带 `m` 的鸟形图标，跳回对应方法声明。亮色主题用深灰鸟身，暗色主题用白色鸟身。

  ![Mapper XML：read 和 change 的语句左侧显示跳到 Java 方法的鸟形图标](./images/mapper-xml.png)

**只有一一对应才显示图标。** XML 的 `namespace` 必须等于 Java Mapper 接口的全限定名（如 `smoke.Orders`），语句 `id` 必须与该接口直接声明的方法同名（如 `read`）。仅匹配 `<mapper>` 下的 `select`、`insert`、`update`、`delete`，不包括 `<sql>` 片段或注解 SQL。方法重载、同一 `namespace` 下 `id` 重复（包括不同 `databaseId`）、任一端缺失时，两侧都不显示图标。

## 插件设置

![v1.1.4 设置面板：输出、编辑器导航、格式化、过滤和排除范围](./images/settings.png)

| 设置区 | 说明 |
| --- | --- |
| 输出 | **启用日志**控制是否挂载 Agent，默认开启。**日志颜色**用于区分 SQL 正文。 |
| 编辑器导航 | **显示 Mapper 双向跳转图标**默认开启，按项目保存。关闭后 Java 和 XML 两侧都隐藏图标，不影响 SQL 日志。 |
| 格式化 | **格式化 SQL**开启时按所选方言排版；关闭时输出单行 SQL。例如 `MySql` 对应 MySQL，`PlSql` 对应 Oracle，分页日志可输出 Oracle 11g 风格的 `ROWNUM`。 |
| 过滤 | 勾选 `SELECT`、`INSERT`、`UPDATE` 或 `DELETE` 后，不打印该类型的 SQL，但语句仍照常执行。 |
| 排除范围 | 用表格的 `+` / `−` 添加或删除规则。可选择包、从类导入所在包、选择类，或添加自定义规则。例如填 `smoke.Orders.*` 排除该 Mapper 的所有语句，填 `smoke.Orders.read` 只排除这一条。 |

导航开关在 JTools 面板中切换后立即刷新编辑器。日志设置变更后，请重新运行或调试应用，让新进程读取配置。

## 常见问题

- **控制台没有 SQL：** 确认已启用日志、已从 IDEA 的 Java 运行配置重新启动、确实执行了 MyBatis 语句，并检查过滤规则。插件通过 MyBatis 日志门面按 `WARN` 级别输出；如果应用使用日志框架，也请检查日志级别。直接在终端运行、附加到已启动的 JVM，或把应用启动委托给外部构建工具时，不能依赖 IDEA 自动挂载 Agent。
- **Debug 启动后没有输出：** 在 `Run → Edit Configurations…` 中选择对应的 Java 运行配置，若有 `Disable launch optimization`（可能在 `Modify options` 菜单里），勾选后重试。
- **没有跳转图标：** 检查导航开关，等 IDEA 完成索引后，再核对 `namespace`、`id` 和接口方法是否一一对应。启用 SQL 日志不是显示导航图标的前提。
- **IDE 版本兼容性：** 本 JAR 是 JTools 子插件，须先确认当前 IDE 可运行 JTools。v1.1.4 的导航已在 IntelliJ IDEA 2025.3.3 验证，不代表所有 `263+` 构建都已实测。

## 更新日志

## v1.0.8
- fix: 修复 MyBatis-Plus 分页插件的 ORDER BY 排序参数未打印问题
- fix: 修复分页插件优化后的 count SQL 未正确显示问题
- fix: 修复 macOS/Linux 系统下配置文件路径不兼容导致的权限错误

## v1.0.9
- feat: 重构设置面板，支持表格化管理排除包
- feat: 支持通过选择类来导入库(Library)包到排除列表
- feat: 新增 SQL 格式化方言选择
- fix: 修复 Idea 2017.1 版本兼容性问题

## v1.1.0
- feat: 新增 SQL 格式化开关，关闭时将 SQL 压缩为单行输出

## v1.1.1
- fix: 修复宿主项目未引入 slf4j 时应用无法启动的问题，日志改用 MyBatis 自带的日志门面
- fix: 修复 SQL 中字符串字面量与注释内的问号被当作参数占位符，导致其后所有参数错位的问题
- fix: 修复参数值包含单引号时生成的 SQL 无法直接执行的问题
- fix: 补齐未实现的参数写入方法，避免对应参数位被错误输出为 null
- fix: 修复未引入 mybatis-plus / pagehelper 的项目每条 SQL 都触发类加载异常的问题
- fix: 修复排除包配置手工编辑后含空格导致规则失效的问题
- fix: 修复配置文件写入失败被静默忽略的问题，改为向用户提示
- fix: 修复设置面板未做改动时 Apply 按钮仍被点亮的问题
- perf: 被排除的包不再生成和格式化 SQL
- chore: 兼容版本上限提升至 265.*

## v1.1.2
- fix: 修复同一 JVM 挂载多份本 agent 时重复增强导致 ClassFormatError、应用无法启动的问题
- fix: 修复 mybatis-plus BaseMapper 分页查询的 LIMIT 与 ORDER BY 未打印的问题，分页参数改为按值识别，不再依赖参数键名

## v1.1.3
- feat: 新增按 SQL 类型排除打印，可选择不输出 SELECT、INSERT、UPDATE、DELETE
- fix: 修复 SQL 格式化类型选择 PlSql 时，分页语句仍按 MySQL 的 LIMIT 打印的问题，改为输出 Oracle 11g 的 ROWNUM 分页

## v1.1.4
- feat: 支持 Java Mapper 方法与 XML SQL 通过编辑器行号栏图标双向跳转；仅在两端一一对应时显示图标。
- feat: 新增适配亮色和暗色主题的鸟形跳转图标，`<>` 表示跳到 XML SQL，`m` 表示跳到 Java 方法。
- feat: 在「编辑器导航」中新增按项目保存的「显示 Mapper 双向跳转图标」开关，默认开启，关闭后两端均不显示图标，不影响 SQL 日志。
