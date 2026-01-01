# Timeout

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Java](https://img.shields.io/badge/Java-8+-blue.svg)](https://openjdk.org/)

[中文文档](README_CN.md)

**Timeout** is a lightweight, high-performance timeout task scheduler for Java applications. Inspired by Nginx's timeout handling mechanism, it provides an efficient way to manage scheduled tasks with minimal resource consumption.

## Use Cases

- **Workflow Reminders** - Send reminders before task deadlines (e.g., 5 hours, 2 hours, 30 minutes before expiration)
- **Order Management** - Auto-close unpaid orders after a timeout period (e.g., 2 hours)
- **Session Management** - Handle session timeouts efficiently
- **Delayed Task Execution** - Execute tasks at specific times with precision

## Why Timeout?

### Traditional Approaches Have Limitations

| Approach | Problem |
|----------|---------|
| Database polling | Inefficient, passive, hard to control accuracy |
| One timer per task | 100k orders = 100k threads (unacceptable) |
| System restart recovery | Consumes massive resources |

### Timeout's Nginx-Inspired Solution

```
┌─────────────────────────────────────────────────────┐
│              Sorted Task Queue (TreeSet)             │
├─────────────────────────────────────────────────────┤
│  Task A (10:00)  →  Task B (10:05)  →  Task C (10:30) │
└─────────────────────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────┐
│              Single Daemon Thread                    │
│  • Sleeps until next task execution time            │
│  • Wakes up → Executes task → Sleeps again          │
│  • Minimal CPU usage                                 │
└─────────────────────────────────────────────────────┘
```

### Key Advantages

- **Sorted Queue** - Tasks sorted by execution time, nearest first
- **Smart Sleep** - Thread sleeps until next task, reducing CPU usage
- **Single Thread** - Only one thread handles all timeout events
- **Precise Timing** - Controllable timeout accuracy

---

## Architecture

```
┌─────────────────────────────────────────────────────┐
│                  TimeoutService                      │
├─────────────────────────────────────────────────────┤
│  ┌─────────────────┐    ┌─────────────────────────┐ │
│  │   TreeSet       │    │    Command Registry     │ │
│  │  (Sorted Tasks) │    │  (Event Type → Handler) │ │
│  └─────────────────┘    └─────────────────────────┘ │
├─────────────────────────────────────────────────────┤
│                    TaskCheck                         │
│              (Single Daemon Thread)                  │
└─────────────────────────────────────────────────────┘
```

---

## Quick Start

### 1. Add Dependency

```xml
<dependency>
    <groupId>guda.grape</groupId>
    <artifactId>timeout</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

### 2. Create a Command Handler

```java
public class OrderTimeoutCommand implements Command {

    @Override
    public void exec(TaskEvent taskEvent, TaskFuture taskFuture) {
        // Your business logic here
        String orderId = taskEvent.getBizId();
        System.out.println("Order " + orderId + " has timed out!");

        // Close the unpaid order
        // orderService.closeOrder(orderId);

        // Must call finish() to process next task
        taskFuture.finish();
    }

    @Override
    public String getEventType() {
        return "ORDER_TIMEOUT";
    }
}
```

### 3. Register and Use

```java
// Create timeout service
TimeoutService timeoutService = new TimeoutService();

// Register command handler
Map<String, Command> commandMap = new HashMap<>();
commandMap.put("ORDER_TIMEOUT", new OrderTimeoutCommand());
timeoutService.setCommandMap(commandMap);

// Create a timeout task
TaskEvent task = new TaskEvent();
task.setEventId(1L);
task.setBizId("ORDER_123456");
task.setEventType("ORDER_TIMEOUT");
task.setExecuteTime(System.currentTimeMillis() + 2 * 60 * 60 * 1000); // 2 hours later

// Register the task
timeoutService.register(task);

// To cancel a task
timeoutService.unRegister(task);
```

---

## Core Components

### TaskEvent

Represents a timeout task with the following properties:

| Property | Type | Description |
|----------|------|-------------|
| `eventId` | Long | Unique task identifier |
| `bizId` | String | Business ID (e.g., order ID) |
| `eventType` | String | Event type for routing to handler |
| `executeTime` | long | Execution timestamp (milliseconds) |

### Command

Interface for task handlers:

```java
public interface Command {
    void exec(TaskEvent taskEvent, TaskFuture taskFuture);
    String getEventType();
}
```

### TimeoutService

Main service providing:

| Method | Description |
|--------|-------------|
| `register(TaskEvent)` | Register a new timeout task |
| `unRegister(TaskEvent)` | Cancel a registered task |
| `stop(TaskEvent)` | Stop a running task |
| `setCommandMap(Map)` | Set command handlers |

---

## Project Structure

```
timeout/
├── src/main/java/guda/grape/
│   ├── TimeoutService.java    # Core service
│   ├── TaskEvent.java         # Task entity
│   ├── Command.java           # Handler interface
│   ├── TaskFuture.java        # Callback interface
│   └── EventTypeEnum.java     # Event type definitions
└── src/test/java/guda/grape/
    └── TimeOutTest.java       # Unit tests
```

---

## Future Improvements

- [ ] Cluster support for distributed environments
- [ ] Task grouping by business logic
- [ ] Task persistence for recovery after restart

---

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

## Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request
