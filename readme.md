# 通联日志管理系统（By BG2GBQ）· 终章

> **这个仓库已经完成它的使命，进入归档状态。**
>
> 从第一次提交到现在，它陪我跑了将近两年。那些深夜补日志、等卡片、查 DXCC 的日子，很多都留在了这个项目里。现在，新的 **GBQlog** 已经接过了它的工作，老版本不再继续开发，也不再修新功能。
>
> 如果你是从搜索结果、旧文章或者别人发的链接点进来的，请直接去新项目：
>
> - **GitHub**：https://github.com/liujitong/GBQlog
> - **Gitee**：https://gitee.com/liujitong/gbqlog
> - 新项目文档：新仓库的 `README.md` 和 `docs/`
>
> 这个仓库会保留，作为一段记录；但请不要再把它部署到新的环境里。

## 谢谢它，也谢谢你

这个项目最初只是我想给自己做一个比表格顺手的日志本。

后来它慢慢长成了能管呼号、台站、设备、频率、QSL 卡片、邮寄记录和扫码签收的系统。它陪我完成了很多次收发卡片的确认，让我不用再对着一摞卡片一张张翻；它也陪我完成了东华理工大学的毕业设计，并和我一起拿到了中国大学生计算机设计大赛江西省二等奖。

那段时间里，它不是一个“项目”，更像一个一起熬夜的搭档。每次修完一个 bug、加完一个功能，我都会觉得离“像一个真正的日志软件”又近了一点。

它当然不完美：部署麻烦、没有自动化测试、前端有些页面写得很急、表结构也带着毕业设计时期的仓促。但它确实认真地跑过，稳定地存下过每一通 QSO，也在很多个晚上替我守住了那些不想丢掉的记录。

谢谢它近两年的稳定运行。

也谢谢每一个曾经打开过这个仓库、提过 issue、给过建议、或者只是点了一个 star 的人。

## 为什么有了新版本

老版本是毕业设计时期一点点长出来的，技术栈和结构都带着当时的限制。继续在它上面改，成本越来越高，也很难再保证数据安全和升级体验。

所以后来我重写了 **GBQlog**：

| | 老版本（本仓库） | 新版本 GBQlog |
| --- | --- | --- |
| 技术栈 | Spring Boot 2.7 + Vue CLI 5 | Spring Boot 3.3 + Vite + Vue 3 |
| 部署 | 手动装 MySQL/Redis、手动建表 | Docker 一键部署，Flyway 自动建表 |
| 日志簿 | 单库、功能较散 | 按执照呼号一本，台站/操作员清晰 |
| QSL | 卡片与扫码签收 | 图片库、寄卡/收卡流程、状态与确认 |
| LoTW | 无 | 上传、下载、增量确认、运行日志 |
| 数据更新 | 无 | DXCC / POTA / 业余卫星在线更新 |
| 多语言 | 中英文案 | 简中、港繁、澳繁、英、日、西 |
| 维护 | 已归档 | 持续维护 |

新版本不是“把老代码换个皮”，而是把这两年踩过的坑重新梳理了一遍。

## 从老版本迁移到 GBQlog

老版本的数据不用丢。推荐顺序：

1. **先备份老库**
   ```bash
   mysqldump -uroot -p --single-transaction --default-character-set=utf8mb4 老库名 > hamlogbook-backup.sql
   ```
2. **部署 GBQlog**
   按新仓库 README 的 Docker 方式启动，首次打开会进入安装向导。
3. **导入老数据**
   - 安装向导里可以直接选择老版本导出的 `.sql`；
   - 已经初始化过的实例，在「系统管理 → 数据迁移」里导入；
   - 新版本会自动识别老库的 `log / station / card / mail / confirm` 等表。
4. **核对**
   导入后检查 QSO 数、台站数、QSL 卡片数和图片；新版本会保留老卡片图片的编号关系。
5. **如果导入失败**
   可以先把老日志导出成 ADIF，再在新版本里用 ADIF 导入兜底。

迁移细节以新仓库 `docs/维护/迁移指南.md` 为准。

## 最终版本

这是本仓库的最后一个版本：

- 代码停留在当前 `master`；
- 不再新增功能，不再修复非阻断问题；
- 发布一个最终归档包，包含完整源码和本 README；
- 本地副本可以删除，仓库和 Release 会保留。

最终 Release 包：

- GitHub：https://github.com/liujitong/QSO_Management_System_BG2GBQ/releases/tag/v1.0.0-final
- Gitee 标签：https://gitee.com/liujitong/QSO_Management_System_BG2GBQ/tags

如果你只是想找老版本代码，请使用最终 Release 包；如果你要长期使用，请去 **GBQlog**。

---

## 以下为老版本技术存档

下面这些内容是毕业设计时期写的，保留下来作为记录。它们描述的是老版本，不是新版本的部署方式。

## 目录

- [1. 版权](#1-版权)
- [2. 免责声明](#2-免责声明)
- [3. 仓库内容](#3-仓库内容)
- [4. 技术选型](#4-技术选型)
- [5. 运行](#5-运行)
- [6. 数据库表](#6-数据库表)
- [7. 接口](#7-接口)
- [8. 功能](#8-功能)
- [9. 前端页面和后端接口对照](#9-前端页面和后端接口对照)
- [10. 已知问题](#10-已知问题)

## 1. 版权

作者：刘纪彤（BG2GBQ）。软件已在中华人民共和国国家版权局登记，登记号 2025SR1367064。

- 学习、二次开发、非商业使用：不用申请，保留作者署名和 LICENSE 即可。
- 商业使用：不允许。确需商业使用，须先取得作者书面许可。

联系方式：bg2gbq@mlxkj.xyz 或 liumeili666@outlook.com。完整条款见 [LICENSE](LICENSE)。

## 2. 免责声明

- 部署后出现信息泄露、数据丢失、数据被勒索等问题，作者不承担责任。
- 软件按中国法律编写，但开发时可能对网络安全条款理解不到位。因部署产生的法律问题，作者不承担责任。

## 3. 仓库内容

| 路径 | 内容 |
| --- | --- |
| `hamlogbook_server/` | 后端，Maven 项目 |
| `logbook_vue/` | 前端，Vue CLI 5 项目 |
| `呼号分析器/` | 从后端摘出来的呼号解析代码：`CallsignToCountryMapper.java`、`NationResolver.java`、DXCC 前缀表 `cty.txt` |
| `readme.md` | 本文件 |
| `LICENSE` | 许可证 |

后端分层：`controller` → `service`/`service/impl` → `dao`（Mapper 接口）→ `mappers`（XML）。`model` 是实体类，`util` 放 JWT、RSA、邮件、Redis 工具，`Interceptor` 放登录拦截器，`common` 放统一返回体和呼号解析。

前端：`src/views` 放页面，按角色分 `admin/`、`user/`、`visitor/`；`src/router/index.js` 配路由；`src/utils/axios_token.js` 是带 token 的请求封装；`src/language/` 是中英文案；`src/assets/` 放世界地图和中国地图的 json。

## 4. 技术选型

### 4.1 前端

| 技术 | 版本 | 用途 |
| --- | --- | --- |
| Vue | 3.2 | 页面框架，组合式 API（部分页面仍用选项式） |
| vue-router | 4.5 | 路由，带 `requiresAuth` 守卫 |
| vuex | 4.1 | 全局状态（用户信息） |
| Element Plus | 2.9 | 组件库：表格、表单、弹窗、日期选择 |
| Axios | 1.7 | 请求后端，统一在 `utils/axios_token.js` 里带 token |
| vue-i18n | 11 | 中英文切换，文案在 `src/language/` |
| ECharts | 5.6 | 统计图表 |
| qrcode | 1.5 | 生成卡片签收二维码 |
| jsencrypt | 3.3 | 用后端公钥加密密码和验证码 |
| jwt-decode | 4.0 | 前端解析 token 拿用户信息 |
| xlsx | 0.20 | 导出 Excel |
| jspdf + html2canvas | 3.0 / 1.4 | 导出 PDF、打印卡片 |
| Vue CLI | 5 | 开发服务器和打包 |

### 4.2 后端

| 技术 | 版本 | 用途 |
| --- | --- | --- |
| Java | 8 | 编译目标 |
| Spring Boot | 2.7.6 | Web、自动配置、内嵌 Tomcat |
| MyBatis-Plus | 3.5.7 | CRUD、分页、代码生成 |
| MySQL Connector/J | 随 Boot | 连 MySQL |
| spring-boot-starter-data-redis | 随 Boot | 存邮箱验证码 |
| spring-boot-starter-mail | 随 Boot | 发注册验证码和地址邮件 |
| spring-boot-starter-freemarker | 随 Boot | 模板引擎（当前没用到页面渲染） |
| java-jwt | 4.4 | 签发和校验 JWT |
| hutool-crypto | 5.8 | RSA 加解密 |
| Lombok | 随 Boot | 生成 getter/setter |

### 4.3 数据库和中间件

- MySQL，库名 `logbook`，表字符集 UTF-8。
- Redis，默认 `localhost:6379`，只用来存邮箱验证码，5 分钟过期。

## 5. 运行

### 5.1 需要先装好

JDK 8、Maven、Node 16 以上、MySQL 8、Redis。

### 5.2 改配置

`hamlogbook_server/src/main/resources/application.yml`：

- `spring.datasource`：数据库地址、账号、密码。
- `spring.mail`：SMTP 服务器、发件邮箱、授权码。
- `spring.redis`：地址和密码。

文件里现在填的是开发时用的真实口令，换环境必须改。

JWT 签名、RSA 公钥和私钥写在 `util/KeyUtil.java` 里，是常量。对外部署前换掉，不然别人可以自己签 token。

### 5.3 建库

仓库没有建表脚本。按第 6 节的 12 张表在 `logbook` 库里建好，字段名、类型、主键照抄。

### 5.4 启动后端

```bash
cd hamlogbook_server
mvn spring-boot:run
```

端口 8089，配置文件里写死。

### 5.5 启动前端

```bash
cd logbook_vue
npm install
npm run serve
```

默认 8080。`vue.config.js` 里把 `/api` 代理到 `http://localhost:8089`，并去掉 `/api` 前缀，所以前端写 `/api/user/login`，后端收到的是 `/user/login`。

打包用 `npm run build`，产物在 `dist/`。

### 5.6 管理员账号

系统没有内置管理员。先正常注册一个账号，再到数据库把这一行的 `groupid` 改成 `0`：

```sql
UPDATE user SET groupid = '0' WHERE username = '你的用户名';
```

`groupid` 为 `0` 是管理员，`1` 是普通用户。

## 6. 数据库表

12 张表。字段名、类型按论文里的设计。

**user 用户表**

| 字段 | 类型 | 长度 | 约束 | 说明 |
| --- | --- | --- | --- | --- |
| userid | int | 11 | 主键，自增 | 用户 ID |
| username | varchar | 255 | 唯一，非空 | 用户名 |
| password | varchar | 255 | 非空 | SHA-256 后的密码 |
| nickname | varchar | 255 | 非空 | 昵称 |
| email | varchar | 255 | 唯一，非空 | 邮箱 |
| groupid | varchar | 1 | 非空，默认 '1' | 0 管理员，1 普通用户 |

**user_address 用户地址表**

| 字段 | 类型 | 长度 | 约束 | 说明 |
| --- | --- | --- | --- | --- |
| userid | int | 11 | 主键 | 用户 ID |
| address | varchar | 255 | 非空 | 通信地址 |
| telephone | varchar | 255 | 可空 | 电话 |
| name | varchar | 255 | 可空 | 收件人姓名 |
| zip_code | varchar | 255 | 可空 | 邮编 |

**callsign_apply 呼号绑定申请表**

| 字段 | 类型 | 长度 | 约束 | 说明 |
| --- | --- | --- | --- | --- |
| applyid | int | 11 | 主键，自增 | 申请 ID |
| callsign | varchar | 255 | 非空 | 申请绑定的呼号 |
| userid | int | 11 | 非空 | 申请用户 |
| update_time | datetime | - | 可空 | 更新时间 |
| apply_status | varchar | 1 | 非空，默认 '0' | 0 未审核，1 已通过，2 已拒绝 |

**callsign_bind 呼号绑定表**

| 字段 | 类型 | 长度 | 约束 | 说明 |
| --- | --- | --- | --- | --- |
| callsign | varchar | 255 | 主键 | 呼号 |
| userid | int | 11 | 可空 | 绑定的用户 |

**log 通联日志表**

| 字段 | 类型 | 长度 | 约束 | 说明 |
| --- | --- | --- | --- | --- |
| id | int | 11 | 主键，自增 | 日志 ID |
| callsign | varchar | 20 | 非空 | 对方呼号 |
| freq | varchar | 255 | 非空，索引 | 通联频率 |
| mode | varchar | 255 | 非空 | 通联模式 |
| device_id | varchar | 5 | 可空，索引 | 自己的设备编号 |
| ant | varchar | 255 | 可空 | 天馈 |
| time | datetime | - | 可空 | 通联时间 |
| rst_s | varchar | 10 | 可空 | 自己收到的信号报告 |
| rst_o | varchar | 10 | 可空 | 给对方的信号报告 |
| watt_s | varchar | 20 | 可空 | 自己功率 |
| watt_o | varchar | 20 | 可空 | 对方功率 |
| device_o | varchar | 255 | 可空 | 对方设备、天线 |
| qth_o_grid | varchar | 6 | 可空 | 对方网格 |
| qth_o_loc | varchar | 255 | 可空 | 对方经纬度或地点 |
| qsl_send | varchar | 1 | 可空，默认 '0' | 0 无需卡片，1 未发，2 已发，3 已签收，4 先前已发 |
| qsl_receive | varchar | 1 | 可空，默认 '0' | 0 未收到，1 已收到，2 先前已收 |
| note | varchar | 255 | 可空 | 备注 |
| station | int | 11 | 可空，索引 | 自己的台站 ID |

**qsl QSL 卡片表**

| 字段 | 类型 | 长度 | 约束 | 说明 |
| --- | --- | --- | --- | --- |
| qslno | char | 6 | 主键 | 卡片编号 |
| link | varchar | 255 | 可空 | 卡片图片地址 |

**card_exchange 卡片交换记录表**

| 字段 | 类型 | 长度 | 约束 | 说明 |
| --- | --- | --- | --- | --- |
| callsign | varchar | 255 | 主键 | 呼号 |
| receive | varchar | 1 | 非空，默认 '0' | 0 来卡未收，1 来卡已收 |
| send | varchar | 1 | 非空，默认 '0' | 0 未发卡，1 已发卡，2 不用我发 |
| update_time | datetime | - | 更新时间 | on update CURRENT_TIMESTAMP |
| number | int | 11 | 非空，默认 0 | 收到的卡片数量 |

**mail 邮寄记录表**

| 字段 | 类型 | 长度 | 约束 | 说明 |
| --- | --- | --- | --- | --- |
| logid | int | 11 | 主键 | 对应日志 ID |
| mail_way | varchar | 255 | 可空 | 挂号信、平信、卡片局、其他 |
| mail_no | varchar | 255 | 可空 | 挂号信单号 |
| mail_track | varchar | 255 | 可空 | 物流跟踪 |
| qslno | varchar | 6 | 可空，索引 | 寄出的卡片编号 |

**device 设备表**

| 字段 | 类型 | 长度 | 约束 | 说明 |
| --- | --- | --- | --- | --- |
| dno | varchar | 5 | 主键 | 自编号码 |
| device_name | varchar | 255 | 非空 | 设备名称 |
| device_sno | varchar | 255 | 可空 | 出厂序列号 |

**frequency 频率表**

| 字段 | 类型 | 长度 | 约束 | 说明 |
| --- | --- | --- | --- | --- |
| name | varchar | 255 | 主键 | 频率名称 |
| freq_s | varchar | 255 | 非空 | 发射频率 |
| freq_r | varchar | 255 | 非空 | 接收频率 |
| fr_mode | varchar | 255 | 可空 | 亚音、数字模式说明 |
| note | varchar | 255 | 可空 | 备注 |

**station 台站表**

| 字段 | 类型 | 长度 | 约束 | 说明 |
| --- | --- | --- | --- | --- |
| stationid | int | 11 | 主键，自增 | 台站 ID |
| stationname | varchar | 255 | 非空，索引 | 台站名称 |
| grid | varchar | 1024 | 非空 | 梅登海德网格 |
| location | varchar | 255 | 可空 | 经纬度或地点 |
| note | varchar | 255 | 可空 | 备注 |

**log_confirm 通联确认表**

| 字段 | 类型 | 长度 | 约束 | 说明 |
| --- | --- | --- | --- | --- |
| logid | int | 11 | 主键 | 对应日志 ID |
| confirm_time | datetime | - | 可空 | 对方确认时间 |
| card_need | varchar | 1 | 可空 | 0 不用卡片，1 要卡片，2 以前换过 |

## 7. 接口

统一返回 `{ code, message, data }`，成功 `code` 是字符串 `"200"`。路径没有 `/api` 前缀，前端加 `/api` 由代理去掉。

未登录能访问的只有：`/user/login`、`/user/register`、`/user/getEmailCode`、`/user/getPublicKey`、`/log/getListPublic`、`/log/getLogByCallsignAndBase64Id`、`/confirm/**`、`/card/sign`、`/qsl/getByQslno`、`/getAddressEmail`、`/device/getDeviceNameAndDno`、`/device/getById`、`/freq/getByName`、`/station/getByID`、`/station/getAllStation`。其余请求头里必须带 `token`。

### 用户

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | /user/getPublicKey | 取 RSA 公钥，前端加密密码用 |
| POST | /user/getEmailCode | 给邮箱发 6 位验证码，同一个邮箱 5 分钟内只能发一次 |
| POST | /user/register | 注册，参数 username、email、password、code、nickname，密码和验证码都是 RSA 密文 |
| POST | /user/login | 登录，参数 username、password，返回 token |
| GET | /user/getList | 用户分页列表，参数 currentPage、pageSize、userId |
| POST | /user/update | 修改用户 |
| POST | /user/delete | 删除用户 |
| POST | /user/add | 新增用户 |
| GET | /user/getAllUser | 全部用户 |
| GET | /user/getNormalUser | 普通用户列表 |

### 呼号

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | /callsignapply/getList | 绑定申请列表 |
| POST | /callsignapply/add | 提交申请 |
| POST | /callsignapply/update | 审核，改状态 |
| GET | /callsignlink/getList | 绑定关系列表 |
| GET | /callsignlink/getByUserid | 按用户查绑定 |
| POST | /callsignlink/add | 新增绑定 |
| POST | /callsignlink/update | 修改绑定 |
| POST | /callsignlink/delete | 删除绑定 |

### 通联日志

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | /log/getList_admin | 管理员分页查全部日志 |
| GET | /log/getList_user | 普通用户查自己的日志 |
| GET | /log/getListPublic | 免登录，首页公开数据 |
| POST | /log/add | 新增日志 |
| POST | /log/update | 修改日志 |
| POST | /log/delete | 删除日志 |
| GET | /log/getLogByCallsignAndBase64Id | 按呼号和 Base64 编码的 id 查一条，签收页用 |

### QSL 卡片、邮寄、确认

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | /qsl/getList | 卡片列表 |
| GET | /qsl/GetAllQslNo | 所有卡片编号 |
| GET | /qsl/getByQslno | 按编号查卡片，免登录 |
| POST | /qsl/add、/qsl/update、/qsl/delete | 卡片维护 |
| GET | /card/getList | 卡片交换记录 |
| POST | /card/send | 标记发卡 |
| POST | /card/receive | 标记收卡 |
| POST | /card/sign | 对方扫码签收 |
| POST | /card/changeCallsignCardStatus | 按呼号改卡片状态 |
| GET | /card/getAllSendCard | 所有已寄出卡片 |
| GET | /card/getAllReceiveCard | 所有已收到卡片 |
| GET | /confirm/IsConfirm | 查这条日志是否已确认 |
| POST | /confirm/log | 提交通联确认 |
| POST | /confirm/cardNeed | 对方选择要不要卡片 |
| POST | /getAddressEmail | 给填写人发作者的通信地址 |

邮寄表 `mail` 没有独立接口，在日志和卡片的服务里直接用 `MailMapper` 读写。`/mail` 这个控制器是空的。

### 设备、频率、台站

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | /device/getList | 设备列表 |
| GET | /device/getMaxId | 取下一个设备编号 |
| GET | /device/getDeviceNameAndDno | 设备名和编号，免登录 |
| GET | /device/getById | 按编号查设备，免登录 |
| POST | /device/add、/device/update、/device/delete | 设备维护 |
| GET | /freq/getList | 频率列表 |
| GET | /freq/getByName | 按名称查频率，免登录 |
| POST | /freq/add、/freq/update、/freq/delete | 频率维护 |
| GET | /station/getList | 台站列表 |
| GET | /station/getAllStation、/station/getByID | 免登录查询 |
| POST | /station/add、/station/update、/station/delete | 台站维护 |

### 地址、统计

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | /addr/getList | 地址列表 |
| GET | /addr/getAddr | 查某个用户的地址 |
| POST | /addr/add、/addr/update、/addr/delete | 地址维护 |
| GET | /statistic/getStatisticAdmin | 管理员看板数据 |
| GET | /statistic/getStatisticDataUser | 用户看板数据 |
| GET | /statistic/getStatisticMapData | 地图分布数据 |

`/application/*` 是调试用的，把请求体和请求头打印到控制台后返回空成功，正式部署可以删。

## 8. 功能

按功能列，先说做什么，再说代码里怎么做的。

### 8.1 访客（不登录）

- 首页看公开的通联记录和统计。
- 打开 `/sign/:id` 签收卡片，打开 `/confirm/:id` 确认通联。
- 填邮箱，系统回一封带作者通信地址的邮件。

这几页只走免登录接口：`/log/getListPublic`、`/qsl/getByQslno`、`/card/sign`、`/confirm/*`、`/getAddressEmail`。

### 8.2 注册和登录

- 用邮箱验证码注册，用户名和邮箱都不能重复。
- 登录成功拿到 token，24 小时有效。

注册分两步：

1. 前端调 `/user/getEmailCode`，后端随机生成 6 位数字，发邮件，同时写进 Redis，key 是邮箱，300 秒过期。同一个邮箱已经有 key 时直接返回 `Has_sent`。
2. 前端用公钥把密码和验证码一起 RSA 加密，调 `/user/register`。后端用私钥解密，和 Redis 里的验证码比对，通过后把密码做 SHA-256 存库，再删掉 Redis 里的验证码。

登录时前端同样加密密码，后端解密、SHA-256 后按用户名和密码查库。查到就把用户信息（不含密码）写进 JWT，有效期 24 小时，HMAC256 签名。前端把 token 存 localStorage，之后每个请求放在请求头 `token` 里。

密码校验用的是 `EncryptUtil.encrypt()`，SHA-256，没有加盐。

### 8.3 个人资料和通信地址

- 用户看、改自己的昵称等资料。
- 维护通信地址，管理员看全部地址，寄卡时用。
- 地址表 `user_address` 用 userid 作主键，一个用户一条地址。

### 8.4 呼号绑定

- 用户提交申请，写 `callsign_apply`，状态 0。
- 管理员审核，通过写 `callsign_bind` 并把状态改 1，拒绝改 2。
- 管理员也能直接增删改绑定关系。

`callsign_bind` 以呼号作主键，一个呼号只绑一个用户。

### 8.5 通联日志

- 增删改查，按呼号、频率、模式筛选。
- 普通用户只看自己的，管理员看全部，首页看公开部分。
- ADIF 批量导入：`views/admin/AddLogbyADIF.vue` 读 `.adi` 文件，在前端解析成数组，逐条调 `/log/add`。
- 导入时用 `呼号分析器/` 里的两个类，按呼号前缀补上对方国家。

`log` 是中心表，设备、频率、台站只存编号（`device_id`、`freq`、`station`），换设备或频率时不用改日志。

### 8.6 QSL 卡片寄送和扫码签收

1. 管理员在日志里发卡，`/card/send` 把 `log.qsl_send` 改成已发，并写 `mail` 表（邮寄方式、单号）。
2. 前端用 `qrcode` 生成二维码，内容是前端地址加 `/sign/卡片编号`。
3. 对方扫码打开 `SignView.vue`，页面免登录，调 `/qsl/getByQslno` 查卡片、`/card/sign` 提交签收。
4. 签收结果写回 `log.qsl_send` 和 `log.qsl_receive`。

寄挂号信可以把单号填进 `mail.mail_no`，平信和卡片局只记方式。

### 8.7 通联确认

对方打开 `/confirm/:id` 的 `ConfirmView.vue`，调 `/confirm/log` 写 `log_confirm`，再调 `/confirm/cardNeed` 说明要不要回卡。

签收和确认分开：签收写 `qsl_send`/`qsl_receive`，确认写 `log_confirm`，互不影响。

### 8.8 设备、频率、台站

- 设备：5 位自编号作主键，存名称和出厂号。
- 频率：名称作主键，存收发频率、亚音或数字模式说明。
- 台站：自增 ID，存名称、网格、经纬度。
- 三样都在管理端增删改查，日志里引用它们的编号。

### 8.9 统计看板

`StatisticController` 直接写 SQL 聚合：总通联数、按模式、按国家、按月份、按台站。前端用 ECharts 画图，地图数据来自 `assets/world.json` 和 `assets/中华人民共和国.json`。按国家汇总要用到呼号前缀：`common/CallsignToCountryMapper.java` 读 `cty.txt` 做最长前缀匹配，`NationResolver.java` 把前缀换成国家名。

### 8.10 导出和打印

- `ExportData.vue` 用 xlsx 把日志导出成 Excel。
- `PrintCard.vue` 用 html2canvas + jspdf 把卡片导出成 PDF 打印。

### 8.11 权限

权限写在 `Interceptor/LoginInterceptor.java`，有两张表：

- `PUBLIC_PATHS`：完全放行的路径。
- `PATH_PERMISSIONS`：前缀匹配，按顺序判断，值分 `any`、`user`、`admin`。

拦截器从 `token` 头里解析 JWT，取 `groupid`，`0` 当管理员，其他当普通用户。要注意 `PATH_PERMISSIONS` 是顺序匹配，比如 `/log/getList_user` 必须排在 `/log/` 前面，否则普通用户会被 `/log/` 的 admin 规则挡掉。

## 9. 前端页面和后端接口对照

| 前端文件 | 路由 | 用的接口 |
| --- | --- | --- |
| `LoginView.vue` | /login | /user/getPublicKey、/user/login |
| `RegisterView.vue` | /register | /user/getEmailCode、/user/register |
| `MainView.vue` | / | /log/getListPublic、/statistic/* |
| `views/visitor/SignView.vue` | /sign/:id | /qsl/getByQslno、/card/sign |
| `views/visitor/ConfirmView.vue` | /confirm/:id | /confirm/*、/log/getLogByCallsignAndBase64Id |
| `UserInfo.vue` | /admin/userInfo、用户中心 | /user/update |
| `views/user/UserAddr.vue` | 用户中心 | /addr/* |
| `views/user/UserCallsignLink.vue` | 用户中心 | /callsignlink/*、/callsignapply/add |
| `views/user/UserHomeView.vue` | 用户中心 | /statistic/getStatisticDataUser |
| `views/user/UserCardExchangeView.vue` | 用户中心 | /card/getList |
| `views/admin/AdminHomeView.vue` | /admin/ | /statistic/getStatisticAdmin、/statistic/getStatisticMapData |
| `views/admin/LogAdmin.vue` | /admin/logAdmin | /log/getList_admin、/log/add、/log/update、/log/delete |
| `views/admin/AddLogbyADIF.vue` | /admin/AddLogbyADIF | /log/add |
| `views/admin/DeviceManageView.vue` | /admin/device | /device/* |
| `views/admin/FreqManageView.vue` | /admin/freq | /freq/* |
| `views/admin/StationManageView.vue` | /admin/station | /station/* |
| `views/admin/QslCardManageView.vue` | /admin/qslcard | /qsl/* |
| `views/admin/QslCardSendView.vue` | /admin/qslCardSend | /card/getAllSendCard、/card/send |
| `views/admin/QslCardRecvView.vue` | /admin/qslCardRecv | /card/getAllReceiveCard、/card/receive |
| `views/admin/CardChangeAdminView.vue` | /admin/qslcardChange | /card/getList、/card/changeCallsignCardStatus |
| `views/admin/PrintCard.vue` | /admin/PrintCard | /qsl/getList |
| `views/admin/ExportData.vue` | /admin/export | /log/getList_admin |
| `views/admin/UserInfoManageView.vue` | /admin/userInfoManagement | /user/getList、/user/update、/user/delete、/user/add |
| `views/admin/UserCallsignLinkManageView.vue` | /admin/callsignLink | /callsignapply/*、/callsignlink/* |
| `views/admin/UserAddrManageView.vue` | /admin/userAddr | /addr/* |

## 10. 已知问题

1. 没有建表 SQL，也没有单元测试、接口测试。换机器只能照文档手动建表。
2. 管理员没有改密码入口，普通用户也没有找回密码。后端只有注册时的邮箱验证码，没有 reset 相关接口。
3. 密码是 SHA-256，无盐。相同密码在库里哈希相同。
4. `application.yml` 里的数据库口令、邮箱口令是明文，`KeyUtil.java` 里 JWT 签名和 RSA 私钥是写死的常量。仓库是公开的，部署前全部换掉。
5. 拦截器里写的是 `Access-Control-Allow-Origin: *`，加上 token 放自定义请求头，任何站点都能带 token 发请求。
6. 前端 token 存 localStorage，页面有 XSS 就能被读走。
7. 论文里写的性能指标（1000 并发、页面 3 秒、查询 1 秒）没有实测记录。
8. 论文正文里的示例代码（`AuthController` 之类）和实际代码不一致，实际实现以 `src/main/java` 为准：注册登录在 `UserServiceImpl`，日志在 `LogController`，卡片在 `CardController`。
