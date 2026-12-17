# MiniSpring Project

本仓库是 MiniSpring 综合大作业的 Maven 多模块骨架，当前对应阶段一的接口冻结结果。

## 当前状态

- 已完成模块结构与公开接口骨架。
- 容器、依赖注入、生命周期、AOP、访问统计和业务规则尚未实现。
- 骨架中的运行方法会抛出 `UnsupportedOperationException`，避免把未实现能力误认为可用功能。
- 本阶段没有宣称任何 T01—T18 测试通过。

## 模块

| 模块 | 职责 |
|---|---|
| `minispring-core` | 容器、依赖注入、生命周期、JDK 接口代理和访问统计 |
| `demo-venue` | 场地登记应用 |
| `demo-library` | 图书借阅与短信适配应用 |
| `minispring-tests` | 框架、业务和集成测试 |

## 环境

- JDK 21
- Maven 3.9+

## 构建骨架

```powershell
mvn clean verify
```

当前 `verify` 只验证源码和模块依赖可以编译。阶段二至阶段四完成后再补充 T01—T18 自动化测试。

## 依赖边界

- `demo-venue`、`demo-library` 和 `minispring-tests` 单向依赖 `minispring-core` 的公开 API。
- `minispring-core` 不得依赖任何 demo 模块或具体业务类。
- demo 模块不得导入 `edu.whu.minispring.internal`。
- 禁止引入 Spring、Guice 等现成 IoC/AOP 容器。

## 接口冻结基线

公开 API、注解、异常、业务接口、Bean 名称和公共规范见：`documents/MiniSpring阶段一需求与设计_v1.2.docx`。

五人文件级分工、测试归属和合并顺序见：[TEAM_DIVISION.md](TEAM_DIVISION.md)。
