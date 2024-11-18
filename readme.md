# BG2GBQ的通联日志管理系统

## 前言

作为一个HAM，一个好的通联日志至关重要，当然也是我国法律的规定哈~，鄙人苦苦寻找，也没找到合适的，遂开新坑。希望得到支持

本系统的构想：

系统构想使用MySql作为数据库 的管理程序。在桌面端包括Windows和Linux采用Qt6框架编写，当然考虑到其特性，安卓端也会写。当然这个软件既然想可持续性的维护下去我打算是再写一个Electron框架的，这一点实现起来还是有一定的难度的。

Web端就是用Springboot2和Vue3进行编写，分展示端和服务端，外加一个QSL卡片签收系统

后期也会拓展到微信小程序 `大饼`

我的整体数据库设计遵照了《中华人民共和国业余无线电台管理办法》（2024年版本）和我自己编写的《BG2GBQ通联日志管理办法》

## 目前可能存在的问题

存在的问题就是目前的安全性不高

管他呢！一个破通联日志系统又不是什么要紧的东西是吧，我甚至服务器后端地址都告诉你了，这可是我对各位ham的信任，求求了！！！真别攻击了

其次，设备ID、QSL ID FREQ管理这个东西啊仁者见仁智者见智，这是我在我自己的《BG2GBQ通联日志管理办法》里面做出的自己的小规定，当然，如果你愿意的话，你可以修改一下。

## Q&A

他和wavelog这种有啥区别？

区别就是：这玩意写起来只是我练练自己写Springboot和vue、qt的手感，如果你觉得他不如这种成熟的产品，那确实，因为人家开发者实力雄厚，我只配当一个小小的民工

诶？我没服务器咋办？

买一个吧，不吃亏

我可以自己定制一个属于我自己的管理系统吗？

当然，只要你愿意付出一点点金钱的代价！

如果有问题可以问你吗？

当然可以，即使开源的，我也会提供一些小小的援助，当然我很希望你是有偿的！！如果写的东西有BUG，发现了一些部署上的小问题，欢迎垂询我，呼号都知道，相信各位ham的盒能力。

维护时效？

从我接触业余无线电开始，到我退坑，这个项目的任何问题，欢迎咨询，部署问题别找我，我也得查bing、csdn等

## 更新日志

[Beta0.3](beta0.3.md)

## 数据库设计

`log`

| 字段               | 类型         | 空  | 默认值 | 注释                                                                   |
| ------------------ | ------------ | --- | ------ | ---------------------------------------------------------------------- |
| id                 | int          | NO  |        | 自增id                                                                 |
| Callsign           | varchar(10)  | NO  |        | 呼号                                                                   |
| freq               | varchar(255) | NO  |        | 通联频率（可写为频率管理页面的中继or卫星）                             |
| mode               | varchar(10)  | NO  |        | 通联模式                                                               |
| device_self_id     | varchar(5)   | YES |        | 设备数据库识别id                                                       |
| ant_self           | varchar(255) | YES |        | 自身天线系统                                                           |
| time_utc           | datetime     | YES |        | 通联时间(UTC)                                                          |
| time               | datetime     | YES |        | 通联时间(BJT）                                                         |
| RST_self           | varchar(5)   | YES |        | 自身信号报告                                                           |
| RST_othe           | varchar(5)   | YES |        | 对方信号报告                                                           |
| wat_self           | varchar(5)   | YES |        | 自身功率                                                               |
| wat_othe           | varchar(5)   | YES |        | 对方功率                                                               |
| device_ant_other   | varchar(255) | YES |        | 对方设备、天馈                                                         |
| QTH_other_jingwei  | varchar(255) | YES |        | 对方QTH，可以使用经纬度                                                |
| QTH_other_meideng  | varchar(6)   | YES |        | 对方QTH，梅登海德                                                      |
| QSL_status         | varchar(1)   | YES | 1      | QSL状态（0无需卡片，1未发，2已发，3签收）                              |
| QSL_recieve_status | varchar(1)   | YES | 0      | QSL状态（0未收到，1已收到）                                            |
| QSL_mail_status    | varchar(30)  | YES |        | 邮寄状态（平信/挂号)，这里需要填写中国邮政的挂号信函追踪号码，平信不用 |
| QSLno              | varchar(6)   | YES |        | QSL卡片编号                                                            |
| QSL_mail_track     | varchar(255) | YES |        | QSL卡片挂号追踪状态                                                    |
| Note               | varchar(255) | YES |        | 备注                                                                   |

特别注意：`qsl_mail_status`字段的示例内容是:中国邮政国际挂号信 RDxxxxCN/或者中国邮政平信，如果经由卡片局转发本栏直接填写BURO

`freq`

| 字段    | 类型         | 空  | 默认值 | 注释                           |
| ------- | ------------ | --- | ------ | ------------------------------ |
| name    | varchar(255) | NO  |        | 名称                           |
| freq_s  | varchar(255) | NO  |        | 发送频率                       |
| freq_r  | varchar(255) | NO  |        | 接收频率                       |
| fr_Mode | varchar(255) | YES |        | 亚音情况或者数字模式等情况说明 |
| Note    | varchar(255) | YES |        | 补充内容                       |

`device`

| 字段        | 类型         | 空  | 默认值 | 注释         |
| ----------- | ------------ | --- | ------ | ------------ |
| dno         | varchar(5)   | NO  |        | 自编号码     |
| device_name | varchar(255) | NO  |        | 设备名称     |
| device_sno  | varchar(255) | YES |        | 设备出厂编号 |

`qsl`

| 字段  | 类型         | 空  | 默认值 | 注释 |
| ----- | ------------ | --- | ------ | ---- |
| qslno | varchar(6)   | NO  |        |      |
| Link  | varchar(255) | YES |        | 图床 |
