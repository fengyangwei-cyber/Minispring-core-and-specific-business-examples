# MiniSpring Project

MiniSpring 是一个教学范围内的 Java IoC/AOP 框架。项目以显式注册、构造器依赖注入、作用域、生命周期、JDK 接口代理和访问统计为核心，并通过场地登记与图书借阅两个内存业务应用验证框架与业务的集成。

## 模块

| 模块 | 职责 |
|---|---|
| `minispring-core` | 容器、注册表、依赖注入、生命周期、JDK 代理、拦截器链和访问统计 |
| `demo-venue` | 场地登记、邮件/校园通知与接口代理示例 |
| `demo-library` | 图书借阅、三态图书、策略、模板流程、事件监听和短信适配 |
| `minispring-tests` | 框架契约、故障场景、业务规则和两套真实容器集成测试 |

依赖方向固定为业务模块和测试模块单向依赖 `minispring-core` 的公开包；core 不引用任何 demo，demo 不引用 `edu.whu.minispring.internal`。

## 环境与构建

- JDK 21（Maven 编译目标 `release 21`）
- Maven 3.9 或更高版本

在项目根目录执行：

```powershell
mvn clean verify
```

`minispring-core` 的白盒单元测试按 `U01—U04_被测内容Test` 命名；跨模块验收与业务测试集中在
`minispring-tests/src/test/java/edu/whu/minispring/tests`，每个测试编号对应一个文件，统一按
`T01—T18_内容Test`、`E01—E05_内容Test` 命名。

该命令从干净状态编译全部模块并运行全部 JUnit 5 测试。当前共有 89 个测试，0 失败、0 错误、0 跳过。

只运行跨模块测试：

```powershell
mvn -q -pl minispring-tests -am test
```

运行指定场景：

```powershell
mvn -q -pl minispring-tests -am "-Dtest=T14VenueIntegrationTest,T18LibraryIntegrationTest" "-Dsurefire.failIfNoSpecifiedTests=false" test
```

## 运行两个业务示例

先安装 reactor 模块，使两个 demo 能使用同一版本的 core：

```powershell
mvn -q -DskipTests install
```

场地登记：

```powershell
mvn -q -pl demo-venue exec:java "-Dexec.mainClass=edu.whu.minispring.venue.VenueApplication"
```

图书借阅默认使用模拟邮件：

```powershell
mvn -q -pl demo-library exec:java "-Dexec.mainClass=edu.whu.minispring.library.LibraryApplication" "-Dexec.args=email"
```

图书借阅切换为模拟短信：

```powershell
mvn -q -pl demo-library exec:java "-Dexec.mainClass=edu.whu.minispring.library.LibraryApplication" "-Dexec.args=sms"
```

也可以在 IDE 中直接运行 `VenueApplication` 和 `LibraryApplication`；图书入口参数填 `email` 或 `sms`。

## 公开 API

```java
try (MiniApplicationContext ctx = new MiniApplicationContext()) {
    ctx.register("beanName", BeanClass.class, ScopeType.SINGLETON);
    ctx.start();
    Object byName = ctx.getBean("beanName");
    BeanClass byType = ctx.getBean(BeanClass.class);
    BeanAccessStats stats = ctx.getBeanAccessStats();
}
```

- `register` 只能在 `NEW` 阶段调用，只保存 Bean 定义，不创建实例。
- `start` 将容器推进到 `RUNNING`；singleton 仍在首次获取或作为依赖解析时按需创建。
- `getBean(String)` 按名称精确匹配；`getBean(Class<T>)` 按注册实现类的可赋值关系匹配。
- `@Qualifier` 用于构造器参数，`@Init`/`@Destroy` 用于生命周期回调，`@Monitored` 启用 JDK 接口代理增强。
- `MetricsBeanFactory` 只统计应用发起的最外层 `getBean` 请求，内部递归解析不重复计数。
- `close()` 幂等；关闭时按成功初始化完成顺序的逆序销毁原始单例目标，prototype 不自动销毁。

框架异常均继承 `MiniSpringException`。冻结错误关键字包括 `missing bean: name={name}`、`ambiguous bean: type={type}, candidates={names}`、`circular dependency: {a -> b -> a}` 和 `container is {actual}, expected {expected}`。

## 业务范围与限制

- 场地登记按“保存记录 → 生成回执 → 发送通知 → 返回回执”执行；不做审批、场地冲突、数据库或真实邮件。
- 图书只包含 `AVAILABLE`、`BORROWED`、`MAINTENANCE` 三态；学生借期 14 天、教师 30 天，不做续借、逾期和罚金。
- 邮件、场地通知和短信网关均为内存模拟，不访问网络、不需要凭据。
- 通知渠道通过稳定名称 `noticeSender` 替换；短信适配器把 `LegacySmsClient.pushText` 的 `false` 映射为 `NoticeDeliveryException`，并且不回滚已经成功的借阅状态和记录。
- 容器只保证单线程语义，不提供并发控制、JAR 扫描、字段注入、Setter 注入或类代理。
- 未实现可选的 `@Component` 自动扫描和命令队列；显式注册是唯一必做 Bean 定义来源。

## 文档

- `documents/MiniSpring阶段一需求与设计_v1.2.docx`：接口冻结基线与四模型设计。
- `documents/MiniSpring项目设计报告.docx`：最终设计、实现、测试证据、设计模式与 AI 使用说明。
- `documents/MiniSpring项目设计报告.pdf`：设计报告的 PDF 版本。
