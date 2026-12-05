# 最后一次发布：老版本归档

这是 `QSO_Management_System_BG2GBQ` 的最终版本。

## 它完成了什么

这个项目从 2023 年底开始写，陪我走了将近两年：

- 管理了日常的 QSO、台站、设备、频率和 QSL 卡片；
- 用二维码完成了多次寄卡/收卡确认；
- 陪我完成了东华理工大学的毕业设计；
- 和我一起拿到了中国大学生计算机设计大赛江西省二等奖。

它不完美，但一直很稳定。谢谢它。

## 新版本在哪

老版本不再维护。请使用重写后的 **GBQlog**：

- GitHub：https://github.com/liujitong/GBQlog
- Gitee：https://gitee.com/liujitong/gbqlog

新版本支持 Docker 部署、Flyway 自动建表、LoTW、DXCC/POTA/卫星数据更新、QSL 图片库、多语言等。

## 如何迁移

1. 备份老库；
2. 部署 GBQlog；
3. 在安装向导或「系统管理 → 数据迁移」导入老版本 SQL；
4. 核对 QSO、台站、QSL 卡片和图片。

详见新仓库的 `docs/维护/迁移指南.md`。

## 下载

- GitHub Release：https://github.com/liujitong/QSO_Management_System_BG2GBQ/releases/tag/v1.0.0-final
- Gitee 标签：https://gitee.com/liujitong/QSO_Management_System_BG2GBQ/tags

## 归档包内容

- `hamlogbook_server/`：老版本后端源码；
- `logbook_vue/`：老版本前端源码；
- `呼号分析器/`：DXCC/呼号解析参考代码；
- `readme.md`：老版本说明与迁移引导；
- `LICENSE`：原许可证。

不含 `.git`、IDE 配置、`node_modules`、构建产物和任何数据库数据。

## 最后

谢谢每一个打开过这个仓库的人。

老版本到这里就结束了，新的日志软件继续在 GBQlog 里写下去。

73！

BG2GBQ