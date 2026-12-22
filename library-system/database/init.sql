-- 高校图书馆借阅管理系统 数据库初始化脚本
-- 执行方式：mysql -u root -p < init.sql
-- 应用启用 spring.jpa.hibernate.ddl-auto=update 时会自动建表，此脚本用于准备库与账号。

CREATE DATABASE IF NOT EXISTS library_db
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'library_user'@'localhost' IDENTIFIED BY 'library_pwd_2026';
GRANT ALL PRIVILEGES ON library_db.* TO 'library_user'@'localhost';
FLUSH PRIVILEGES;

USE library_db;

-- 以下为逻辑表结构说明（实际由 JPA 自动创建/更新），供核对字段与关系：
-- sys_user(id PK, username UQ, password_hash, role, enabled, created_at)
-- reader(id PK, reader_no UQ, name, phone, email, status, user_id UQ FK->sys_user)
-- book_category(id PK, category_name UQ, description)
-- book(id PK, isbn, title, author, publisher, publish_date, description, active, category_id FK)
-- book_copy(id PK, copy_no UQ, book_id FK, status, location)
-- borrow_record(id PK, reader_id FK, copy_id FK, borrowed_at, due_at, returned_at, status, operator_id FK)
-- reservation(id PK, reader_id FK, book_id FK, reserved_at, status, expires_at)
-- renewal_record(id PK, borrow_record_id FK, renewed_at, old_due_at, new_due_at)
