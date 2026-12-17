# MiniSpring Project

本仓库是 MiniSpring 综合大作业的 Maven 多模块工程，当前对应阶段一的接口冻结结果。

## 当前状态

- 成员 A 的容器基础已合入：显式注册、名称/类型查找、NEW/RUNNING/CLOSED 状态机、重复注册/歧义/关闭后获取等异常，以及唯一计数装饰器的装配。
- 成员 B 的依赖注入与生命周期已合入：唯一 public 构造器、按类型和 `@Qualifier` 注入、singleton/prototype、完整循环路径、`@Init`/`@Destroy`、逆序关闭和失败恢复。
- 当前 `integration/core-di` 共运行 52 个 JUnit 用例，覆盖 A 的 T01/T05/T07/E01/E04、B 的创建/作用域/生命周期测试，以及 A+B 经 `MiniApplicationContext` 的公共入口联调测试。
- 成员 C 的完整 AOP 分支尚未出现在远端；`ProxyFactory`、`LoggingInterceptor`、`TimingInterceptor` 与调用链仍是占位。当前只有 A 为装配 Context 提供的最小访问统计装饰器，因此 T09—T13/E05 和依赖代理的业务集成尚不能宣称完成。
- 成员 D、E 的业务实现也未合入当前联调分支，T14—T18 不属于本轮 A+B 已验收范围。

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
