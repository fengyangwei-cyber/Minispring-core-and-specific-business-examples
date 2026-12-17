# MiniSpring Project

本仓库是 MiniSpring 综合大作业的 Maven 多模块骨架，当前对应阶段一的接口冻结结果。

## 当前状态

- 已完成模块结构与公开接口骨架。
- `demo-library` 的借阅规则、三态图书、策略路由、事件监听、短信适配和两套装配配置已实现。
- T15/T16/T17 已实现并通过；T18 集成测试已写好，但容器（A/B/C 负责）尚未实现，暂时标记为 `@Disabled`。
- 容器、依赖注入、生命周期、AOP 和访问统计仍是骨架，调用会抛出 `UnsupportedOperationException`。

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

当前能编译全部模块；`demo-library` 的 T15—T17 会真实执行，T18 在容器实现后启用。

## 图书借阅演示（成员 E）

运行入口是 `edu.whu.minispring.library.LibraryApplication`，参数 `email` 或 `sms` 选择通知渠道：

```powershell
mvn -q -pl demo-library -am compile
mvn -q -pl demo-library exec:java "-Dexec.mainClass=edu.whu.minispring.library.LibraryApplication" "-Dexec.args=email"
mvn -q -pl demo-library exec:java "-Dexec.mainClass=edu.whu.minispring.library.LibraryApplication" "-Dexec.args=sms"
```

也可以直接在 IDE 里运行 `LibraryApplication`，程序参数填 `email` 或 `sms`。

业务限制说明：

- 借期为固定规则：学生 14 天、教师 30 天，不做续借、逾期和罚金。
- 图书只有 AVAILABLE / BORROWED / MAINTENANCE 三态，归还只允许 BORROWED → AVAILABLE。
- 通知是内存模拟：邮件只记录发送内容，短信通过 `LegacySmsClient` 模拟返回布尔结果，无真实网络。
- 切换邮件/短信只替换名为 `noticeSender` 的 Bean，监听器和工作流不变。
- 短信返回 `false` 会抛 `NoticeDeliveryException`，已成功的借阅状态和记录不回滚。

## 依赖边界

- `demo-venue`、`demo-library` 和 `minispring-tests` 单向依赖 `minispring-core` 的公开 API。
- `minispring-core` 不得依赖任何 demo 模块或具体业务类。
- demo 模块不得导入 `edu.whu.minispring.internal`。
- 禁止引入 Spring、Guice 等现成 IoC/AOP 容器。

## 接口冻结基线

公开 API、注解、异常、业务接口、Bean 名称和公共规范见：`../MiniSpring阶段一需求与设计_v1.2.docx`。
