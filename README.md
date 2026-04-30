# Pet Care Studio

宠物洗护系统演示项目，后端使用 `Spring Boot 3`，前端使用 `Vue 3 + Vite`。

## 目录

- `backend`：Spring Boot API，当前默认使用 `H2` 内存数据库并开启 `MySQL` 兼容模式，方便零配置演示。
- `frontend`：Vue 3 单页应用，包含客户端与后台端两组路由。

## 默认账号

- 客户：`customer / customer123`
- 员工：`staff / staff123`
- 管理员：`admin / admin123`

## 运行方式

后端：

```powershell
cd backend
mvn -gs maven-settings.xml -s maven-settings.xml "-Dmaven.repo.local=.m2" spring-boot:run
```

前端：

```powershell
cd frontend
npm.cmd install --cache .npm-cache
npm.cmd run dev -- --host 127.0.0.1
```

## 主要模块

- 认证登录：基于 `Session`
- 客户端：服务展示、宠物管理、预约、订单查询
- 后台端：工作台、预约流转、订单流转、服务项目、库存、活动、用户管理
- 数据能力：样例数据初始化、库存流水、基础经营统计

## 当前实现说明

- 为了保证开箱即跑，数据库落地为 `H2`，但表结构和业务字段按 MySQL 习惯设计。
- 文件上传接口已经预留，静态访问路径为 `/uploads/**`。
- 生产化能力如真实支付、会员充值、多门店、多租户、复杂报表尚未纳入本版。
