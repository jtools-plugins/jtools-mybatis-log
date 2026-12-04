# 插件使用教程
`https://blog.csdn.net/qq_42413011/article/details/144071858`
# IntelliJ IDEA 插件界面与使用效果

以下截图来自 IntelliJ IDEA 2025.3.3 中的独立插件 `Jtools-Mybatis-Log 1.1.4`，无需安装 JTools 宿主。

## 已安装的插件

打开 **Settings → Plugins → Installed**，搜索 `Jtools-Mybatis-Log`。条目右侧的勾选表示插件已启用。

![IDEA 已安装插件列表中的 Jtools-Mybatis-Log 1.1.4](./images/idea-plugins.png)

## 插件设置

在 **Settings → JToolsMybatisLog** 中可以配置 SQL 日志、格式化、过滤和 Mapper 导航。Mapper 导航按项目保存，默认开启。

![IDEA 中的 JToolsMybatisLog 设置页](./images/idea-settings.png)

## 在控制台查看完整 SQL

直接在 IDEA 中运行 MyBatis 项目，无需设置 `logImpl` 或开启 `STDOUT_LOGGING`。下图是未指定 `logImpl` 的 MyBatis + H2 示例：控制台没有 MyBatis 原生的 `Preparing` / `Parameters` 输出，插件打印了 Mapper 方法、回填参数后的 SQL 和执行耗时，程序以退出码 `0` 正常结束。

插件通过 MyBatis 的日志后端以 `WARN` 级别输出。项目若另外开启了 MyBatis 的 SQL 调试日志，原生日志仍会显示。

![IDEA 控制台中的完整 SQL、执行耗时和正常退出信息](./images/idea-sql-console.png)

## Mapper 双向跳转

Java Mapper 方法和 XML SQL 语句唯一对应时，两侧行号栏都会显示跳转图标。点击图标即可跳到对应声明。

**Java Mapper → XML SQL**

![Java Mapper 方法左侧的跳转图标](./images/idea-mapper-java.png)

**XML SQL → Java Mapper**

![XML SQL 语句左侧的跳转图标](./images/idea-mapper-xml.png)

# Spring Boot 项目 Debug 启动失败且没有日志

如果安装插件后，使用 IDEA 的 **Spring Boot** 运行配置启动 **Debug** 失败，且控制台没有任何日志，可以尝试关闭该配置的启动优化。**正常启动时无需修改，这是排查步骤，不是插件的必需设置。**

1. 打开 **Run → Edit Configurations…**，选择出现问题的 **Spring Boot** 运行配置。
2. 点击 **Modify options → Disable launch optimization**。下方出现同名标签，表示已关闭启动优化。
3. 点击 **OK** 保存，再用同一配置重新启动 **Debug**。如果没有改善，可以移除该选项并继续排查其他启动问题。

![IDEA 2025.3.3 中 Spring Boot 运行配置的 Disable launch optimization 选项](./images/disable-launch-optimization.png)

# 更新日志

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
- feat: 支持 Java Mapper 接口方法与 XML SQL 语句通过行号栏图标双向跳转，仅在唯一匹配时显示图标
- feat: 新增按项目保存的 Mapper 导航开关，默认开启，应用设置后立即刷新图标
- fix: 将设置面板改用标准 Swing 布局，移除对 `org.jdesktop`（SwingX）的依赖，避免新版 IDEA 因缺少该库而无法加载设置页
