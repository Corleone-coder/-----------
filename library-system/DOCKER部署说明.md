# Docker 部署说明

通过 Docker Compose 一键启动应用 + MySQL 8，对方电脑只需安装 Docker Desktop，无需装 Java 和 MySQL。

## 一、对方电脑准备

1. 安装 Docker Desktop（Windows / macOS 均可），安装后启动它（右下角托盘图标显示运行中）。
2. 把整个 `library-system` 文件夹复制到对方电脑任意位置。

## 二、一键启动

双击 `docker-deploy.bat`。它会：
- 构建应用镜像（首次约几分钟，需联网下载基础镜像和 Maven 依赖）
- 启动 MySQL 8 和应用两个容器
- 自动建库、自动建表、自动灌入演示数据

启动完成后浏览器访问：**http://localhost:8081**

## 三、演示账号

| 角色 | 账号 | 密码 |
|---|---|---|
| 普通读者 | reader1 | reader123 |
| 图书管理员 | lib | lib123 |
| 系统管理员 | admin | admin123 |

## 四、常用命令

在 `library-system` 目录下：

- 查看状态：`docker compose ps`
- 查看应用日志：`docker compose logs -f app`
- 重启：`docker compose restart`
- 停止：`docker-stop.bat`（或 `docker compose down`，数据卷保留，下次启动数据还在）
- 彻底清空数据（含演示数据）：`docker compose down -v`

## 五、端口与数据

- 应用：宿主机 `8081` → 容器 `8081`
- MySQL：宿主机 `3307` → 容器 `3306`（用 3307 避免和本机 MySQL 冲突）
  - 可用数据库工具连接 `localhost:3307`，账号 `library_user`，密码以 `docker-compose.yml` 中的 `MYSQL_PASSWORD` 为准
- 数据库文件存在 Docker 数据卷 `mysql-data` 中，`docker compose down` 不会删除

## 六、说明

- 数据库密码只存在于 `docker-compose.yml` 的环境变量中，不写进镜像；改密码时需同时改 `MYSQL_PASSWORD` 和 `SPRING_DATASOURCE_PASSWORD` 两处（两者必须一致）。
- 演示账号密码由应用首次启动时的 `DataInitializer` 写入，与数据库口令无关。
- 首次启动会自动执行 `DataInitializer` 灌入演示数据；已有数据时不会重复灌入。
- 脚本里用 `C:\libsysdocker` 英文路径链接规避中文路径下 Docker 构建上下文的编码问题，链接会自动创建，不影响项目本身。
- 若 8081 或 3307 端口被占用，修改 `docker-compose.yml` 里 `ports` 的宿主端口即可。
