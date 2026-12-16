# MiniSpring Project

本仓库是 MiniSpring 综合大作业的 Maven 多模块骨架，当前对应阶段一的接口冻结结果。

## 当前状态

- 容器基础（成员 A 范围）已实现并通过真实测试：显式注册、名称/类型查找、NEW/RUNNING/CLOSED 状态机、重复注册/歧义/关闭后获取等异常、构造器循环依赖检测。
- 配套联调最小版本（归属 B/C 的文件，注释中标注扩展点）：`DefaultBeanFactory` 创建与注入、`ConstructorResolver`、`SingletonScope`/`PrototypeScope`、`LifecycleManager`、`MetricsBeanFactory` 计数装饰器。
- 已有测试真实运行通过：T01、T05、T07、E01、E04（JUnit 5，`mvn clean verify`）。
- 其余能力（AOP 代理与增强 T09—T13、DI/生命周期完整语义 T02—T04/T06/T08、业务集成 T14—T18）尚未实现；骨架中的 `UnsupportedOperationException` 占位表示对应能力不可用，未宣称任何未运行测试通过。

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

`verify` 会编译全部模块并运行已实现的 JUnit 测试（当前为 T01/T05/T07/E01/E04）。只运行框架测试可用：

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

公开 API、注解、异常、业务接口、Bean 名称和公共规范见：`../MiniSpring阶段一需求与设计_v1.2.docx`。
