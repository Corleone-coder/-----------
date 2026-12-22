# 高校图书馆借阅管理系统（实现代码）

依据项目前置设计文档与 UML 建模实现的 Spring Boot Web 应用。

## 技术栈
Java 25、Spring Boot 3.5、Spring MVC、Thymeleaf、
Spring Data JPA、Spring Security、MySQL 8、Maven。

## 启动步骤
1. 确认 MySQL 8 已启动，执行 `database/init.sql` 准备数据库与账号
   （本机已执行完毕）。
2. 在 VS Code 打开本目录（`library-system`），并确认已配置可用的 JDK 25（项目通过
   Maven `release=25` 编译）。
3. 在 `library-system` 目录下运行（不要在上级项目根目录运行，那里没有 pom.xml）：
   - 方式一（推荐，最简单）：双击 `run.bat`，自动构建并启动
   - 方式二（标准开发方式）：双击 `run-dev.bat`，内部通过英文路径 `C:\libsys` 链接进入后执行 `mvn spring-boot:run`，可正常热调试；手动等价做法是 `cd C:\libsys` 再执行 `mvn spring-boot:run`
   - 说明：直接在中文路径下敲 `mvn spring-boot:run` 会报 `ClassNotFoundException`，这是 Maven 插件 fork JVM 时中文路径编码问题，与代码无关
4. 浏览器访问 http://localhost:8081（8080 被本机 Steam 占用，已改用 8081）

> 注意：`pom.xml` 的 Java 版本须与本机 JDK 一致（当前为 Java 21 target / JDK 23 运行）。
> 若被改成 Java 25 会出现 `UnsupportedClassVersionError`（class 69 无法在 JDK 23 运行）。

## 演示账号
| 角色 | 账号 | 密码 |
|---|---|---|
| 普通读者 | reader1 | reader123 |
| 图书管理员 | lib | lib123 |
| 系统管理员 | admin | admin123 |

首次启动会自动写入演示数据（读者、分类、图书与馆藏副本）；已有数据时不重复写入。

## 业务规则实现位置
- 借阅事务与并发锁：`service/BorrowService.java`（悲观锁防止同一副本重复借出）
- 归还事务与预约流转：`service/ReturnService.java`
- 续借次数与天数：`service/RenewalService.java`
- 预约唯一性与到期：`service/ReservationService.java`
- 业务参数集中配置：`resources/application.properties` 的 `library.*` 项
- 逻辑删除：`CatalogService.setBookActive`、`ReaderService.setStatus`、`UserService.setEnabled`

## 数据库配置
连接信息在 `src/main/resources/application.properties`，密码为本地私有配置，
请勿提交到公共代码仓库。

## 目录结构
```
src/main/java/com/library/librarysystem/
├── config      安全配置、业务参数、初始化数据
├── controller  页面与请求入口
├── entity      JPA 实体（对应 UML 类图）
├── enums       角色/状态枚举
├── exception   业务异常与统一处理
├── repository  数据访问层
├── service     业务逻辑层
└── librarysystem 启动类
```
