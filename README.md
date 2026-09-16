# 商城微服务与 Kafka 消息示例

一个基于 Spring Boot 3.3.5 的教学项目，展示网关转发、服务间 HTTP 调用、库存扣减和 Kafka 异步通知。仓库名沿用 Spring Cloud Mall，但当前网关是 **Spring MVC + RestClient**，不是 Spring Cloud Gateway。

## 服务与流程

```mermaid
flowchart LR
  A[客户端] -->|POST /api/orders| G[网关 :8080]
  G --> O[订单 :8081]
  O -->|同步扣库存| S[库存 :8082]
  O -->|HTTP 发送订单事件| B[消息发布 :8083]
  B -->|KafkaTemplate| K[Kafka :9092
mall.order.created]
  K -->|KafkaListener| N[通知 :8084
打印日志]
```

| 模块 | 实际职责 |
|---|---|
| mall-common | 请求、订单事件与统一响应 DTO |
| mall-gateway | 通过 RestClient 转发订单请求 |
| mall-stock-service | 进程内库存表与同步扣减；重启恢复初始值 |
| mall-order-service | 扣库存、生成订单对象、请求消息发布 |
| mall-message-broker | 调用 KafkaTemplate 异步发送事件 |
| mall-notice-service | 消费订单事件并打印通知日志，不发送真实短信 |

## 启动

要求 JDK 17+、Maven 3.9+，Kafka 可由现有兼容环境提供。仓库 Compose 固定了示例镜像标签，其当前可拉取性未在本轮验证。

在仓库根目录执行：

```powershell
mvn -B -ntp install -DskipTests
docker compose up -d kafka
```

确认 Kafka 就绪，然后每条命令在单独终端执行：

```powershell
mvn -pl mall-stock-service org.springframework.boot:spring-boot-maven-plugin:3.3.5:run
mvn -pl mall-message-broker org.springframework.boot:spring-boot-maven-plugin:3.3.5:run
mvn -pl mall-notice-service org.springframework.boot:spring-boot-maven-plugin:3.3.5:run
mvn -pl mall-order-service org.springframework.boot:spring-boot-maven-plugin:3.3.5:run
mvn -pl mall-gateway org.springframework.boot:spring-boot-maven-plugin:3.3.5:run
```

## 运行示例

初始商品 **1 的库存为 100，商品 2 为 50**；不能使用旧文档里的商品 1001。

```powershell
$body = @{ userId = 1; productId = 1; count = 2 } | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri http://127.0.0.1:8080/api/orders -ContentType application/json -Body $body
```

源码预期：库存从 100 减至 98；订单状态 `CREATED`、金额 `198`；消息主题 `mall.order.created`；通知进程打印消费日志。订单对象没有写入数据库，ID 在订单进程重启后会重置。

## 验证与故障演示

```powershell
mvn -B -ntp test
```

2026-09-16：六模块编译和 Maven 生命周期通过，**现有项目没有自动化测试用例**。本轮没有启动 Kafka 或执行全链路联调；上面的数值是从源码推导的预期。

可手动验证：正常下单、零/负购买数量、超过库存、停止通知进程后再恢复消费。停止实验时先退出各 Java 进程，再执行 `docker compose down`。

## 不夸大能力

当前只演示异步解耦，**不保证最终一致性**：没有数据库事务、事务消息/outbox、补偿、幂等去重或可靠的失败重试闭环；发送接口也没有等待 Kafka 确认。库存扣减后消息发送失败，可能产生不一致，需要额外设计。

Kafka 配置使用 PLAINTEXT，HTTP 接口没有生产鉴权；仅适合隔离本地教学环境，不直接开放公网。仓库尚未声明开源 LICENSE。
