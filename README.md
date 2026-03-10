# Dubbo 本地泛化调用工具

用于本地直连 Dubbo 服务（如 `ip:20880`）进行泛化调用，方便联调与排查，不依赖注册中心。

## 使用步骤

### 1. 启动本工具

```bash
cd dubbo-local-invoker
mvn spring-boot:run
```

或在 IDE 中运行主类：`local.tool.dubbo.DubboLocalInvokerApplication`。

默认端口：**18080**。

### 2. 打开前端页面

浏览器访问：

```
http://localhost:18080/
```

### 3. 填写并调用

| 项 | 说明 |
|----|------|
| **服务地址** | 直连地址，如 `127.0.0.1:20880`（或本机 Dubbo 提供方端口） |
| **接口全类名** | 如 `com.lucky.maintenance.dubbo.RepairRemoteService` |
| **方法名** | 如 `getById` |
| **参数类型** | JSON 数组，如 `["java.lang.Long"]`、`["java.lang.String","int"]`、`["com.xxx.xx.DTO"]` |
| **参数值** | JSON 数组，如 `[1]`、`["hello", 100]`，对象用 JSON 表示 |
| **版本 / 分组** | 可选，默认 version=1.0.0、group=dubbo |

点击「调用」后，下方会显示成功结果或错误信息。

### 4. 无界面时用 curl 调用

```bash
curl -X POST http://localhost:18080/api/invoke \
  -H "Content-Type: application/json" \
  -d '{
    "hostPort": "127.0.0.1:20880",
    "interfaceClass": "com.xxx.XxxService",
    "method": "getById",
    "parameterTypes": ["java.lang.Long"],
    "args": [1],
    "version": "1.0.0",
    "group": "dubbo"
  }'
```

## 注意

- 确保本机或目标机上的 Dubbo 服务已启动，且端口（如 20880）可访问。
- 泛化调用不需要在本地有接口/实现类，只需接口全类名、方法名、参数类型与参数值一致。
- 复杂参数类型可用 JSON 对象，服务端会按泛化约定解析（如 Map/Bean）。
