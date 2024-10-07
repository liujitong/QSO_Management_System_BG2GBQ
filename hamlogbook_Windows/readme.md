# 基于Qt6的桌面端说明

## 模块说明

`device_mannagement`管理设备信息，设备信息包括：设备id，出厂ID，设备型号等。

`freq_manngament`管理频率信息，频率包括，频率名称，上下行频率，参数情况，备注等

## 构建说明

首先本代码使用Qt6.5.3构建，Cmake构建，MinGW64编译器，构建前请确保已经安装Qt6.5.3，Cmake，MinGW64编译器。

在开始之前，由于我们的是Mysql8+的数据库，还需要进行插件包的配置，对于此我已在我的博客中写出 [Qt6 Cmake编译MySql驱动、连接Mysql数据库教程](https://www.mlxkj.xyz/index.php/archives/133/)

Release版本可能需要你把sqldriver下的内容复制到.exe目录下plugins中
