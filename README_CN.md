# Timeout

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Java](https://img.shields.io/badge/Java-8+-blue.svg)](https://openjdk.org/)

[English](README.md)

**Timeout** 是一个轻量级、高性能的 Java 超时任务调度框架。借鉴 Nginx 的超时处理机制，以最小的资源消耗提供高效的定时任务管理。

## 应用场景

- **流程提醒** - 任务到期前发送提醒（如到期前 5 小时、2 小时、30 分钟提醒）
- **订单管理** - 未付款订单超时自动关闭（如下单后 2 小时未付款）
- **会话管理** - 高效处理会话超时
- **延时任务** - 精准定时执行任务

## 为什么选择 Timeout？

### 传统方案的局限性

| 方案 | 问题 |
|------|------|
| 数据库定时扫描 | 低效、被动、时间准确度难以控制 |
| 每个任务一个定时器 | 10 万订单 = 10 万线程（不可接受） |
| 系统重启恢复 | 消耗大量资源 |

### Timeout 的 Nginx 式解决方案

```
┌─────────────────────────────────────────────────────┐
│              有序任务队列 (TreeSet)                   │
├─────────────────────────────────────────────────────┤
│  任务A (10:00)  →  任务B (10:05)  →  任务C (10:30)   │
└─────────────────────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────┐
│                 单守护线程                           │
│  • 休眠至下一个任务执行时间                          │
│  • 唤醒 → 执行任务 → 继续休眠                       │
│  • CPU 占用最小化                                   │
└─────────────────────────────────────────────────────┘
```

### 核心优势

- **有序队列** - 任务按执行时间排序，最近执行的在最前面
- **智能休眠** - 线程休眠至下一个任务，减少 CPU 占用
- **单线程** - 只需一个线程处理所有超时事件
- **时间精准** - 超时处理时间准确度可控

---

## 架构

```
┌─────────────────────────────────────────────────────┐
│                  TimeoutService                      │
├─────────────────────────────────────────────────────┤
│  ┌─────────────────┐    ┌─────────────────────────┐ │
│  │   TreeSet       │    │    命令注册表            │ │
│  │  (有序任务队列)  │    │  (事件类型 → 处理器)    │ │
│  └─────────────────┘    └─────────────────────────┘ │
├─────────────────────────────────────────────────────┤
│                    TaskCheck                         │
│                  (单守护线程)                        │
└─────────────────────────────────────────────────────┘
```

---

## 快速开始

### 1. 添加依赖

```xml
<dependency>
    <groupId>guda.grape</groupId>
    <artifactId>timeout</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

### 2. 创建命令处理器

```java
public class OrderTimeoutCommand implements Command {

    @Override
    public void exec(TaskEvent taskEvent, TaskFuture taskFuture) {
        // 业务逻辑
        String orderId = taskEvent.getBizId();
        System.out.println("订单 " + orderId + " 已超时！");

        // 关闭未付款订单
        // orderService.closeOrder(orderId);

        // 必须调用 finish() 以处理下一个任务
        taskFuture.finish();
    }

    @Override
    public String getEventType() {
        return "ORDER_TIMEOUT";
    }
}
```

### 3. 注册使用

```java
// 创建超时服务
TimeoutService timeoutService = new TimeoutService();

// 注册命令处理器
Map<String, Command> commandMap = new HashMap<>();
commandMap.put("ORDER_TIMEOUT", new OrderTimeoutCommand());
timeoutService.setCommandMap(commandMap);

// 创建超时任务
TaskEvent task = new TaskEvent();
task.setEventId(1L);
task.setBizId("ORDER_123456");
task.setEventType("ORDER_TIMEOUT");
task.setExecuteTime(System.currentTimeMillis() + 2 * 60 * 60 * 1000); // 2小时后

// 注册任务
timeoutService.register(task);

// 取消任务
timeoutService.unRegister(task);
```

---

## 核心组件

### TaskEvent

超时任务实体，包含以下属性：

| 属性 | 类型 | 描述 |
|------|------|------|
| `eventId` | Long | 任务唯一标识 |
| `bizId` | String | 业务 ID（如订单号） |
| `eventType` | String | 事件类型，用于路由到处理器 |
| `executeTime` | long | 执行时间戳（毫秒） |

### Command

任务处理器接口：

```java
public interface Command {
    void exec(TaskEvent taskEvent, TaskFuture taskFuture);
    String getEventType();
}
```

### TimeoutService

主服务，提供以下方法：

| 方法 | 描述 |
|------|------|
| `register(TaskEvent)` | 注册超时任务 |
| `unRegister(TaskEvent)` | 取消已注册的任务 |
| `stop(TaskEvent)` | 停止正在运行的任务 |
| `setCommandMap(Map)` | 设置命令处理器 |

---

## 项目结构

```
timeout/
├── src/main/java/guda/grape/
│   ├── TimeoutService.java    # 核心服务
│   ├── TaskEvent.java         # 任务实体
│   ├── Command.java           # 处理器接口
│   ├── TaskFuture.java        # 回调接口
│   └── EventTypeEnum.java     # 事件类型定义
└── src/test/java/guda/grape/
    └── TimeOutTest.java       # 单元测试
```

---

## 后续优化方向

- [ ] 集群环境多节点支持
- [ ] 超时任务逻辑分组
- [ ] 任务持久化，应用重启后恢复

---

## 许可证

本项目采用 MIT 许可证 - 详见 [LICENSE](LICENSE) 文件。

---

## 贡献

欢迎贡献！请随时提交 Pull Request。

1. Fork 仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送分支 (`git push origin feature/AmazingFeature`)
5. 提交 Pull Request
