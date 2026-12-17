# MiniSpring Project

本仓库是 MiniSpring 综合大作业的 Maven 多模块工程，当前对应阶段一的接口冻结结果。

## 当前状态

- 成员 A 的容器基础已合入：显式注册、名称/类型查找、NEW/RUNNING/CLOSED 状态机、重复注册/歧义/关闭后获取等异常，以及唯一计数装饰器的装配。
- 成员 B 的依赖注入与生命周期已合入：唯一 public 构造器、按类型和 `@Qualifier` 注入、singleton/prototype、完整循环路径、`@Init`/`@Destroy`、逆序关闭和失败恢复。
- 成员 C 的 AOP 与访问统计已合入：`ProxyFactory` 使用 JDK 接口代理，日志与计时拦截器组成固定责任链，每次调用新建上下文，异常保留原对象并执行 `finally` 轨迹，统计装饰器只计最外层获取。
- 联调时补齐了 `DefaultBeanFactory` 的代理接线：目标完成构造、注入与 `@Init` 后自动生成代理；singleton 缓存最终代理、记录原始目标供关闭时销毁，prototype 每次创建新目标和代理。
- 当前分支共运行 62 个 JUnit 用例，覆盖 A/B 的框架测试、C 的 T12、A+B+C 公共入口联调，以及代理正常/异常轨迹、作用域、类型限制、销毁和统计边界。
- 成员 D、E 的业务分支尚未合入；T14—T18 的完整业务联调不属于当前核心分支已验收范围。

## 模块

| 模块 | 职责 |
|---|---|
| `minispring-core` | 容器、依赖注入、生命周期、JDK 接口代理和访问统计 |
| `demo-venue` | 场地登记应用 |
| `demo-library` | 图书借阅与短信适配应用 |
| `minispring-tests` | 框架、业务和集成测试 |

## 环境

- JDK 21（或更高，编译目标 release 21）
- Maven 3.9+

## 构建

```powershell
mvn clean verify
```

`verify` 会编译全部模块并运行已实现的 JUnit 测试。只运行跨模块的框架测试可用：

```powershell
mvn -pl minispring-tests surefire:test
```

## 公开 API（冻结基线 v1.1）

应用只允许使用以下五个公开包：`edu.whu.minispring.context`、`annotation`、`scope`、`metrics`、`exception`；`edu.whu.minispring.internal` 是核心实现细节，demo 与 tests 禁止导入。

```java
try (MiniApplicationContext ctx = new MiniApplicationContext()) { // AutoCloseable
    ctx.register("beanName", BeanClass.class, ScopeType.SINGLETON); // 仅 NEW 状态，只保存定义
    ctx.start();                                                    // NEW -> RUNNING
    Object byName = ctx.getBean("beanName");                        // 仅 RUNNING
    BeanClass byType = ctx.getBean(BeanClass.class);                // 可赋值匹配，0 缺失 / 多歧义
    BeanAccessStats stats = ctx.getBeanAccessStats();               // 只读快照，不计入统计
}                                                                   // close() 幂等，逆序销毁单例
```

异常均为 `MiniSpringException` 子类；错误消息遵循冻结关键字模式（如 `missing bean: name={name}`、`ambiguous bean: type={type}, candidates={names}`、`circular dependency: {a -> b -> a}`、`container is {actual}, expected {expected}`），测试只断言类型与关键字。

## 依赖边界

- `demo-venue`、`demo-library` 和 `minispring-tests` 单向依赖 `minispring-core` 的五个公开包。
- `minispring-core` 不得依赖任何 demo 模块或具体业务类。
- demo 模块不得导入 `edu.whu.minispring.internal`。
- 禁止引入 Spring、Guice 等现成 IoC/AOP 容器。

## 接口冻结基线

公开 API、注解、异常、业务接口、Bean 名称和公共规范见：`documents/MiniSpring阶段一需求与设计_v1.2.docx`。

五人文件级分工、测试归属和合并顺序见：[TEAM_DIVISION.md](TEAM_DIVISION.md)。
