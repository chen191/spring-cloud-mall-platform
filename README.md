# Spring Cloud Mall Platform

这是一个基于 Spring Boot 的微服务商城平台，用来展示网关、服务拆分、服务间调用、Kafka 消息解耦和最终一致性。

## 服务拆分

```text
mall-gateway          统一入口，负责请求转发
mall-order-service    订单服务，负责创建订单
mall-stock-service    库存服务，负责扣减库存
mall-message-broker   Kafka 消息发布服务，负责把订单事件写入 Kafka
mall-notice-service   通知服务，通过 Kafka 异步消费订单创建事件
mall-common           公共 DTO 和响应对象
```

## 请求流程

```text
Client
  |
  v
mall-gateway
  |
  v
mall-order-service
  |
  +--> mall-stock-service
  |       扣减库存
  |
  +--> mall-message-broker
          写入 Kafka Topic: mall.order.created
            |
            v
      mall-notice-service
          通过 @KafkaListener 异步消费事件并发送通知
```

## Kafka 在项目里的作用

`mall-message-broker` 不再是内存队列模拟服务，而是真正的 Kafka 生产者入口。订单服务创建订单后，会调用 `mall-message-broker` 的 HTTP 接口，`mall-message-broker` 使用 `KafkaTemplate` 把 `OrderCreatedMessage` 写入 `mall.order.created` 主题。

`mall-notice-service` 使用 `@KafkaListener` 订阅 `mall.order.created` 主题。这样订单创建和通知发送就被 Kafka 解耦了：订单服务只负责把事件发布出去，通知服务可以独立消费、独立部署、独立失败重试。

## 启动 Kafka

先启动 Docker Desktop，然后在项目根目录执行：

```powershell
cd E:\coding-program\面试学习文件\examples\spring-cloud-mall-platform
docker compose up -d kafka
```

查看 Kafka 是否启动：

```powershell
docker ps
```

## 启动服务

建议分别打开多个终端启动：

```powershell
cd E:\coding-program\面试学习文件\examples\spring-cloud-mall-platform
mvn -pl mall-stock-service spring-boot:run
mvn -pl mall-message-broker spring-boot:run
mvn -pl mall-notice-service spring-boot:run
mvn -pl mall-order-service spring-boot:run
mvn -pl mall-gateway spring-boot:run
```

如果你的终端没有识别 `mvn`，可以使用本机 Maven 完整路径：

```powershell
E:\CodingEnv\apache-maven-3.9.5\bin\mvn.cmd -pl mall-message-broker spring-boot:run
```

## 测试创建订单

通过网关调用：

```http
POST http://localhost:8080/api/orders
Content-Type: application/json

{
  "userId": 1,
  "productId": 1001,
  "count": 2
}
```

观察日志：

```text
[order-service] created order=10001 and published ORDER_CREATED
[message-broker] publish ORDER_CREATED to Kafka topic=mall.order.created ...
[notice-service] consume ORDER_CREATED from Kafka, send notice ...
```

## 体现的微服务知识点

```text
服务拆分：按业务边界拆分订单、库存、通知等服务
统一入口：网关统一接收外部请求
服务调用：订单服务调用库存服务完成库存扣减
异步解耦：订单创建后通过 Kafka 通知下游服务
最终一致性：订单创建和通知发送不强绑定在同一个同步事务中
```

## 面试说法

我做过一个简化商城微服务项目，系统拆分为网关、订单、库存、消息和通知服务。用户请求先进入网关，再转发到订单服务；订单服务调用库存服务完成库存扣减，创建订单后把订单创建事件发送给消息服务；消息服务通过 KafkaTemplate 写入 Kafka，通知服务使用 @KafkaListener 异步消费订单事件完成通知逻辑。这个项目主要体现了微服务里的统一入口、服务拆分、服务间调用、Kafka 异步解耦和最终一致性思想。
