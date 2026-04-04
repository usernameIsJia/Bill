# Liquibase 数据库版本管理

- **主入口**: `db.changelog-master.xml`，由 `application.yml` 中 `spring.liquibase.change-log` 指定。
- **变更集**: 放在 `changes/` 下，按顺序在 master 中 `include`，例如：
  - `001-create-sys-user.xml` — 创建用户表
  - 后续新增：`002-add-xxx.xml`，再在 `db.changelog-master.xml` 里增加一行 `<include file="db/changelog/changes/002-add-xxx.xml"/>`。

已执行过的 changeset 会记录在库表 `databasechangelog` 中，不会重复执行。首次启动会建表，默认管理员仍由 `InitAdminRunner` 在无用户时插入（密码 BCrypt，不写死在 SQL 中）。
