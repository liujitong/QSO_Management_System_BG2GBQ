#include "mainwindow.h"
#include "./ui_mainwindow.h"
// 引入其他界面文件
#include "device_mannagement.h"
#include "freq_mannagement.h"
#include "qsl_mannagement.h"
#include "db_man.h"
#include "add_new_log.h"
#include "mail_mannagement.h"
#include "rece_mannagement.h"
#include "card_management.h"
// 引入Qt库
#include <QMessageBox>
#include <QString>
#include <QFile>
#include <QTextStream>
#include <QStringList>
#include <QTimer>
#include <QJsonObject>
#include <QJsonDocument>
#include <QJsonArray>
#include <QNetworkAccessManager>
#include <QNetworkRequest>
#include <QNetworkRequest>
#include <QNetworkReply>
#include <QFileDialog>
#include <QInputDialog>
#include <qdebug.h>
#include <QAxObject>
// 引入的自定义的函数
#include "database.h" //公共数据库类

MainWindow::MainWindow(QWidget *parent)
    : QMainWindow(parent), ui(new Ui::MainWindow)
{
    ui->setupUi(this);
    // 绑定信号槽函数
    connect(ui->actionfreq, &QAction::triggered, this, &MainWindow::open_freq_mannagement);
    connect(ui->actionqsl, &QAction::triggered, this, &MainWindow::open_qsl_mannagement);
    connect(ui->actiondevice, &QAction::triggered, this, &MainWindow::open_device_mannagement);
    connect(ui->actionopen_db, &QAction::triggered, this, &MainWindow::open_datebase_mannagement);
    connect(ui->actionadd_log, &QAction::triggered, this, &MainWindow::open_add_new_log);
    connect(ui->actionsend_mannagement, &QAction::triggered, this, &MainWindow::open_send_mannagement);
    connect(ui->actionadi_sat, &QAction::triggered, this, &MainWindow::read_adi_sat);
    connect(ui->actionreceive_mannagement, &QAction::triggered, this, &MainWindow::open_receive_mannagement);
    connect(ui->actioncard_mannagement, &QAction::triggered, this, &MainWindow::open_card_mannagement);

    init_datebase();
}

void MainWindow::init_datebase()
{
    if (database_connect_file())
    {
        init_button();
        init_table();
    }
}

void MainWindow::init_button()
{
    // 检查数据库是否连接
    if (!check_connect())
    {
        return;
    }
    // 初始化grid
    QSqlQuery query;
    query.exec("select distinct QTH_other_meideng from log");
    // 添加一个无条件的选项，并且默认选中
    ui->select_grid->addItem("无条件");
    ui->select_grid->setCurrentIndex(0);
    while (query.next())
    {
        if (query.value(0).toString() != "")
            ui->select_grid->addItem(query.value(0).toString());
    }
    // 初始化device
    query.exec("select * from device");
    // 添加一个无条件的选项，并且默认选中
    ui->select_device->addItem("无条件");
    ui->select_device->setCurrentIndex(0);
    while (query.next())
    {
        ui->select_device->addItem(query.value(0).toString() + " " + query.value(1).toString());
    }

    // 初始化频率
    ui->select_freq->clear();
    query.exec("select distinct freq from log");
    // 添加一个无条件的选项，并且默认选中
    ui->select_freq->addItem("无条件");
    ui->select_freq->setCurrentIndex(0);
    while (query.next())
    {
        ui->select_freq->addItem(query.value(0).toString());
    }

    // QSL卡片筛选
    ui->select_qsl_card->clear();
    ui->select_qsl_card->addItem("无条件");
    query.exec("select distinct QSLno from log");
    while (query.next())
    {
        if (query.value(0).toString() != "")
            ui->select_qsl_card->addItem(query.value(0).toString());
    }
}

void MainWindow::init_table()
{
    // 检查数据库是否连接
    if (!check_connect())
    {
        return;
    }
    // 删除表格中的所有行
    ui->tableWidget->setRowCount(0);
    // 设置表格的标头
    QStringList header;
    header << "ID" << "呼号" << "频率" << "模式" << "设备" << "己方天馈系统" << "UTC时间" << "北京时间" << "己方信号报告" << "对方信号报告" << "自身功率" << "对方功率" << "对方设备、天馈" << "对方QTH" << "对方所处网格" << "QSL发送状态" << "QSL接收状态" << "QSL邮寄状态" << "QSL卡片编号";
    ui->tableWidget->setColumnCount(19);
    ui->tableWidget->setHorizontalHeaderLabels(header);
    // 设置表格自动根据内容调整列宽
    ui->tableWidget->horizontalHeader()->setSectionResizeMode(QHeaderView::ResizeToContents);
    // 查询log表中的数据并初始化到表格中
    QSqlQuery query;
    query.exec("select id,Callsign,freq,mode,device_self_id,ant_self,time_utc,time,RST_self,RST_othe,wat_self,wat_othe,device_ant_other,QTH_other_jingwei,QTH_other_meideng,QSL_status,QSL_recieve_status,QSL_mail_status,qslNo from log");
    int i = 0;
    while (query.next())
    {
        ui->tableWidget->insertRow(i);
        // ID
        ui->tableWidget->setItem(i, 0, new QTableWidgetItem(query.value(0).toString()));
        // 呼号
        ui->tableWidget->setItem(i, 1, new QTableWidgetItem(query.value(1).toString()));
        // 频率
        ui->tableWidget->setItem(i, 2, new QTableWidgetItem(query.value(2).toString()));
        // 模式
        ui->tableWidget->setItem(i, 3, new QTableWidgetItem(query.value(3).toString()));
        // 设备从设备表中查询
        QSqlQuery query_device;
        query_device.exec("select * from device where dno=" + query.value(4).toString());
        if (query_device.next())
        {
            ui->tableWidget->setItem(i, 4, new QTableWidgetItem(query_device.value(0).toString() + " " + query_device.value(1).toString()));
        }
        else
        {
            ui->tableWidget->setItem(i, 4, new QTableWidgetItem("N/A"));
        }
        // 己方天馈系统
        ui->tableWidget->setItem(i, 5, new QTableWidgetItem(query.value(5).toString()));
        // UTC时间
        ui->tableWidget->setItem(i, 6, new QTableWidgetItem(query.value(6).toString()));
        // 北京时间
        ui->tableWidget->setItem(i, 7, new QTableWidgetItem(query.value(7).toString()));
        // 己方信号报告
        ui->tableWidget->setItem(i, 8, new QTableWidgetItem(query.value(8).toString()));
        // 对方信号报告
        ui->tableWidget->setItem(i, 9, new QTableWidgetItem(query.value(9).toString()));
        // 自身功率
        ui->tableWidget->setItem(i, 10, new QTableWidgetItem(query.value(10).toString()));
        // 对方功率
        ui->tableWidget->setItem(i, 11, new QTableWidgetItem(query.value(11).toString()));
        // 对方设备、天馈
        ui->tableWidget->setItem(i, 12, new QTableWidgetItem(query.value(12).toString()));
        // 对方QTH
        ui->tableWidget->setItem(i, 13, new QTableWidgetItem(query.value(13).toString()));
        // 对方所处网格
        ui->tableWidget->setItem(i, 14, new QTableWidgetItem(query.value(14).toString()));
        // QSL发送状态，（0无需卡片，1未发，2已发，3签收）
        if (query.value(15).toInt() == 0)
        {
            ui->tableWidget->setItem(i, 15, new QTableWidgetItem("无需卡片"));
        }
        else if (query.value(15).toInt() == 1)
        {
            ui->tableWidget->setItem(i, 15, new QTableWidgetItem("未发"));
        }
        else if (query.value(15).toInt() == 2)
        {
            ui->tableWidget->setItem(i, 15, new QTableWidgetItem("已发"));
        }
        else if (query.value(15).toInt() == 3)
        {
            ui->tableWidget->setItem(i, 15, new QTableWidgetItem("签收"));
        }
        else if (query.value(15).toInt() == 4)
        {
            ui->tableWidget->setItem(i, 15, new QTableWidgetItem("先前已发"));
        }
        // QSL接收状态（0未收到，1已收到）
        if (query.value(16).toInt() == 0)
        {
            ui->tableWidget->setItem(i, 16, new QTableWidgetItem("未收到"));
        }
        else if (query.value(16).toInt() == 1)
        {
            ui->tableWidget->setItem(i, 16, new QTableWidgetItem("已收到"));
        }
        else if (query.value(16).toInt() == 2)
        {
            ui->tableWidget->setItem(i, 16, new QTableWidgetItem("先前已收"));
        }
        // 邮寄状态
        ui->tableWidget->setItem(i, 17, new QTableWidgetItem(query.value(17).toString()));
        // QSL卡片寄出编号
        ui->tableWidget->setItem(i, 18, new QTableWidgetItem(query.value(18).toString()));
        i++;
    }
}

static bool time_condition = false; // 时间筛选条件是否开启

void MainWindow::set_select_condition_database()
{
    // 获取选择的条件
    QString grid = ui->select_grid->currentText();
    QString device = ui->select_device->currentText();
    QString time_begin = "";
    QString time_end = "";
    QString freq = ui->select_freq->currentText();
    QString qsl_send = "";
    QString qsl_receive = "";

    if (time_condition)
    {
        // 判断时间是否合法
        if (ui->select_time_begin->dateTime() > ui->select_time_end->dateTime())
        {
            QMessageBox::warning(this, "错误", "开始时间不能大于结束时间。");
            return;
        }
        time_begin = ui->select_time_begin->dateTime().toString("yyyyMMddhhmmss");
        time_end = ui->select_time_end->dateTime().toString("yyyyMMddhhmmss");
        // 选择UTC时间或者北京时间
        if (ui->rd_time_utc->isChecked())
        {
            time_begin = ui->select_time_begin->dateTime().toString("yyyyMMddhhmmss");
            time_end = ui->select_time_end->dateTime().toString("yyyyMMddhhmmss");
        }
        else
        {
            // 北京时间转UTC时间
            time_begin = ui->select_time_begin->dateTime().addSecs(-28800).toString("yyyyMMddhhmmss");
            time_end = ui->select_time_end->dateTime().addSecs(-28800).toString("yyyyMMddhhmmss");
        }
    }

    if (ui->rd_qsl_has_receive->isChecked())
    {
        qsl_send = "3";
    }
    if (ui->rd_qsl_has_sent->isChecked())
    {
        qsl_send = "2";
    }
    if (ui->rd_qsl_not_send->isChecked())
    {
        qsl_send = "1";
    }
    if (ui->rd_qsl_no_card->isChecked())
    {
        qsl_send = "0";
    }
    if(ui->rd_before_qsl_has_sent->isChecked())
    {
        qsl_send = "4";
    }
    if (ui->rd_self_has_receive->isChecked())
    {
        qsl_receive = "1";
    }
    if (ui->rd_self_not_receive->isChecked())
    {
        qsl_receive = "0";
    }
    if(ui->rd_before_self_recieve->isChecked())
    {
        qsl_receive = "2";
    }

    // 检查数据库是否连接
    if (!check_connect())
    {
        return;
    }
    // 查询使用字符串拼接的方式
    QSqlQuery query;
    QString sql = "select id,Callsign,freq,mode,device_self_id,ant_self,time_utc,time,RST_self,RST_othe,wat_self,wat_othe,device_ant_other,QTH_other_jingwei,QTH_other_meideng,QSL_status,QSL_recieve_status,QSL_mail_status,qslNo,QSL_mail_track from log where 1=1";
    if (grid != "无条件")
    {
        sql += " and QTH_other_meideng='" + grid + "'";
    }
    if (device != "无条件")
    {
        sql += " and device_self_id='" + device.split(" ")[0] + "'";
    }
    if (time_condition)
    {
        sql += " and time_utc>='" + time_begin + "' and time_utc<='" + time_end + "'";
    }

    if (freq != "无条件" && freq != "")
    {
        sql += " and freq='" + freq + "'";
    }
    if (qsl_send != "")
    {
        sql += " and QSL_status = '" + qsl_send + "'";
    }
    if (qsl_receive != "")
    {
        sql += " and QSL_recieve_status='" + qsl_receive + "'";
    }
    if (ui->select_qsl_card->currentText() != "无条件")
    {
        sql += " and QSLno='" + ui->select_qsl_card->currentText() + "'";
    }
    query.exec(sql);
    // 删除表格中的所有行
    ui->tableWidget->setRowCount(0);
    int i = 0;
    while (query.next())
    {
        ui->tableWidget->insertRow(i);
        // ID
        ui->tableWidget->setItem(i, 0, new QTableWidgetItem(query.value(0).toString()));
        // 呼号
        ui->tableWidget->setItem(i, 1, new QTableWidgetItem(query.value(1).toString()));
        // 频率
        ui->tableWidget->setItem(i, 2, new QTableWidgetItem(query.value(2).toString()));
        // 模式
        ui->tableWidget->setItem(i, 3, new QTableWidgetItem(query.value(3).toString()));
        // 设备从设备表中查询
        QSqlQuery query_device;
        query_device.exec("select * from device where dno=" + query.value(4).toString());
        if (query_device.next())
        {
            ui->tableWidget->setItem(i, 4, new QTableWidgetItem(query_device.value(0).toString() + " " + query_device.value(1).toString()));
        }
        else
        {
            ui->tableWidget->setItem(i, 4, new QTableWidgetItem("N/A"));
        }
        // 己方天馈系统
        ui->tableWidget->setItem(i, 5, new QTableWidgetItem(query.value(5).toString()));
        // UTC时间
        ui->tableWidget->setItem(i, 6, new QTableWidgetItem(query.value(6).toString()));
        // 北京时间
        ui->tableWidget->setItem(i, 7, new QTableWidgetItem(query.value(7).toString()));
        // 己方信号报告
        ui->tableWidget->setItem(i, 8, new QTableWidgetItem(query.value(8).toString()));
        // 对方信号报告
        ui->tableWidget->setItem(i, 9, new QTableWidgetItem(query.value(9).toString()));
        // 自身功率
        ui->tableWidget->setItem(i, 10, new QTableWidgetItem(query.value(10).toString()));
        // 对方功率
        ui->tableWidget->setItem(i, 11, new QTableWidgetItem(query.value(11).toString()));
        // 对方设备、天馈
        ui->tableWidget->setItem(i, 12, new QTableWidgetItem(query.value(12).toString()));
        // 对方QTH
        ui->tableWidget->setItem(i, 13, new QTableWidgetItem(query.value(13).toString()));
        // 对方所处网格
        ui->tableWidget->setItem(i, 14, new QTableWidgetItem(query.value(14).toString()));
        // QSL发送状态，（0无需卡片，1未发，2已发，3签收）
        if (query.value(15).toInt() == 0)
        {
            ui->tableWidget->setItem(i, 15, new QTableWidgetItem("无需卡片"));
        }
        else if (query.value(15).toInt() == 1)
        {
            ui->tableWidget->setItem(i, 15, new QTableWidgetItem("未发"));
        }
        else if (query.value(15).toInt() == 2)
        {
            ui->tableWidget->setItem(i, 15, new QTableWidgetItem("已发"));
        }
        else if (query.value(15).toInt() == 3)
        {
            ui->tableWidget->setItem(i, 15, new QTableWidgetItem("签收"));
        }
        else if (query.value(15).toInt() == 4)
        {
            ui->tableWidget->setItem(i, 15, new QTableWidgetItem("先前已发"));
        }
        // QSL接收状态（0未收到，1已收到）
        if (query.value(16).toInt() == 0)
        {
            ui->tableWidget->setItem(i, 16, new QTableWidgetItem("未收到"));
        }
        else if (query.value(16).toInt() == 1)
        {
            ui->tableWidget->setItem(i, 16, new QTableWidgetItem("已收到"));
        }
        else if (query.value(16).toInt() == 2)
        {
            ui->tableWidget->setItem(i, 16, new QTableWidgetItem("先前已收"));
        }
        // 发送追踪
        ui->tableWidget->setItem(i, 17, new QTableWidgetItem(query.value(17).toString()));
        // QSL卡片寄出编号
        ui->tableWidget->setItem(i, 18, new QTableWidgetItem(query.value(18).toString()));
    }
}

MainWindow::~MainWindow()
{
    delete ui;
}

void MainWindow::open_freq_mannagement()
{
    freq_mannagement *frq = new freq_mannagement;
    frq->show();
}

void MainWindow::open_qsl_mannagement()
{
    qsl_mannagement *qsl = new qsl_mannagement;
    qsl->show();
}

void MainWindow::open_device_mannagement()
{
    device_mannagement *device = new device_mannagement;
    device->show();
}

void MainWindow::open_datebase_mannagement()
{
    db_man *NewWindow = new db_man;
    NewWindow->show();
}

void MainWindow::open_add_new_log()
{
    add_new_log *NewWindow = new add_new_log;
    NewWindow->show();
}

void MainWindow::open_send_mannagement()
{
    mail_mannagement *NewWindow = new mail_mannagement;
    NewWindow->show();
}

void MainWindow::open_receive_mannagement()
{
    rece_mannagement *NewWindow = new rece_mannagement;
    NewWindow->show();
}

void MainWindow::open_card_mannagement()
{
    card_management *NewWindow = new card_management;
    NewWindow->show();
}

void MainWindow::read_adi_sat()
{
    // 弹出设备/功率/天馈的输入选择框，放在一起
    QSqlQuery query;
    query.exec("select * from device");
    QStringList device_list;
    while (query.next())
    {
        device_list.append(query.value(0).toString() + " " + query.value(1).toString());
    }
    bool ok;
    QString device = QInputDialog::getItem(this, "选择设备", "请选择设备", device_list, 0, false, &ok);
    if (!ok)
    {
        return;
    }
    QString watt = QInputDialog::getText(this, "输入功率", "请输入功率", QLineEdit::Normal, "", &ok);
    if (!ok)
    {
        return;
    }
    QString ant = QInputDialog::getText(this, "输入天馈", "请输入天馈", QLineEdit::Normal, "", &ok);
    if (!ok)
    {
        return;
    }

    // 弹出文件对话框读取adi文件
    QString fileName = QFileDialog::getOpenFileName(this, tr("打开adi文件"), "", tr("adi文件(*.adi)"));
    if (fileName == "")
    {
        return;
    }
    QFile file(fileName);
    if (!file.open(QIODevice::ReadOnly | QIODevice::Text))
    {
        QMessageBox::warning(this, "错误", "打开文件失败");
        return;
    }
    QTextStream in(&file);
    QString line = in.readLine();
    while (!line.isNull())
    {
        if (line.startsWith("<CALL:"))
        {
            QString callsign = line.mid(line.indexOf(">") + 1).trimmed();
            line = in.readLine();
            QString band = line.mid(line.indexOf(">") + 1).trimmed();
            line = in.readLine();
            QString mode = line.mid(line.indexOf(">") + 1).trimmed();
            line = in.readLine();
            QString qso_date = line.mid(line.indexOf(">") + 1).trimmed();
            line = in.readLine();
            QString time_on = line.mid(line.indexOf(">") + 1).trimmed();
            line = in.readLine();
            QString freq = line.mid(line.indexOf(">") + 1).trimmed();
            line = in.readLine();
            QString band_rx = line.mid(line.indexOf(">") + 1).trimmed();
            line = in.readLine();
            QString freq_rx = line.mid(line.indexOf(">") + 1).trimmed();
            line = in.readLine();
            QString prop_mode = line.mid(line.indexOf(">") + 1).trimmed();
            line = in.readLine();
            QString sat_name = line.mid(line.indexOf(">") + 1).trimmed();
            // 弹窗确认信息
            QMessageBox::StandardButton reply;
            reply = QMessageBox::question(this, "确认", "呼号：" + callsign + "\n频率：" + freq + "\n模式：" + mode + "\n时间：" + qso_date + time_on + "\n卫星：" + sat_name + "\n是否确认插入？", QMessageBox::Yes | QMessageBox::No);
            if (reply == QMessageBox::No)
            {
                continue;
            }
            // 检查数据库是否连接
            check_connect();
            // 判定数据库freq表中是否存在此卫星名称
            query.exec("select * from freq where name='" + sat_name + "'");
            if (!query.next())
            {
                // 不存在则插入
                query.exec("insert into freq(name,freq_s,freq_r,Note) values('" + sat_name + "','" + freq + "','" + freq_rx + "','卫星')");
                // 重新查询
                query.exec("select * from freq where name='" + sat_name + "'");
                query.next();
            }
            check_connect();
            // 写入数据库前判定是否已经存在同一呼号/模式/时间/卫星名称的记录
            query.exec("select * from log where Callsign='" + callsign + "' and mode='" + mode + "' and time_utc='" + qso_date + time_on + "' and freq='" + sat_name + "'");
            if (query.next())
            {
                QMessageBox::warning(this, "错误", "已经存在相同记录，不再插入");
                continue;
            }
            // 插入数据库
            // UTC时间转换成北京时间
            QDateTime time = QDateTime::fromString(qso_date + time_on, "yyyyMMddhhmmss");
            time = time.addSecs(28800);
            QSqlQuery qsl;
            check_connect();
            qsl.prepare("INSERT INTO log (Callsign, freq, mode, device_self_id, ant_self, time_utc, time, RST_self, wat_self, Note) VALUES (:callsign, :freq, :mode, :device, :ant, :time_utc, :time, :rst, :watt, :remark);");
            qsl.bindValue(":callsign", callsign);
            qsl.bindValue(":freq", sat_name);
            qsl.bindValue(":mode", mode);
            qsl.bindValue(":device", device.split(" ")[0]); // Extract device ID
            qsl.bindValue(":ant", ant);
            qsl.bindValue(":time_utc", qso_date + time_on);
            qsl.bindValue(":time", time.toString("yyyyMMddhhmmss")); // Convert QDateTime to string
            qsl.bindValue(":rst", "59");
            qsl.bindValue(":watt", watt);
            qsl.bindValue(":remark", "卫星通信");
            if (qsl.exec())
            {
                QMessageBox::information(this, tr("添加成功"), tr("添加成功"));
            }
            else
            {
                QMessageBox::warning(this, tr("添加失败"), tr("添加失败"));
            }
        }

        line = in.readLine();
    }
}

void MainWindow::on_tableWidget_cellClicked(int row, int column)
{
    // 检查数据库是否连接
    if (!check_connect())
    {
        return;
    }
    // 查询所在行的第一列的ID
    QString id = ui->tableWidget->item(row, 0)->text();
    // 查询在log表中的Note数据
    QSqlQuery query;
    query.exec("select Note from log where id=" + id);
    QString remark;
    if (query.next())
    {
        ui->Note_show->setPlainText(query.value(0).toString());
        remark = query.value(0).toString();
    }
    else
    {
        ui->Note_show->setPlainText("无备注");
    }
    // 对id计算Base64编码
    QByteArray id_base64 = id.toUtf8().toBase64();
    // 输出到sign_adrress上
    ui->sign_address->setPlainText("https://ham.mlxkj.xyz/sign/" + id_base64);
    // 管理QSO的窗口
    ui->ID_edit->setText(id);
    ui->callsign_edit->setText(ui->tableWidget->item(row, 1)->text());
    ui->freq_edit->setText(ui->tableWidget->item(row, 2)->text());
    ui->mode_edit->setText(ui->tableWidget->item(row, 3)->text());
    // 将设备置于首位并且选中
    ui->device_edit->clear();
    ui->device_edit->addItem(ui->tableWidget->item(row, 4)->text());
    // 查询表中除了首位的设备的信息
    query.exec("select * from device");
    while (query.next())
    {
        if (query.value(0).toString() != ui->tableWidget->item(row, 4)->text().split(" ")[0])
        {
            ui->device_edit->addItem(query.value(0).toString() + " " + query.value(1).toString());
        }
    }
    ui->ant_edit->setText(ui->tableWidget->item(row, 5)->text());
    ui->time_edit->setDateTime(QDateTime::fromString(ui->tableWidget->item(row, 7)->text(), "yyyy-MM-ddThh:mm:ss.zzz"));
    ui->rst_edit->setText(ui->tableWidget->item(row, 8)->text());
    ui->watt_edit->setText(ui->tableWidget->item(row, 10)->text());
    ui->remark_edit->setPlainText(remark);
    // 卡片状态
    if (ui->tableWidget->item(row, 15)->text() == "无需卡片")
    {
        ui->rd_qsl_no_card_mana->setChecked(true);
    }
    if (ui->tableWidget->item(row, 15)->text() == "未发")
    {
        ui->rd_qsl_not_send_mana->setChecked(true);
    }
    if (ui->tableWidget->item(row, 15)->text() == "已发")
    {
        ui->rd_qsl_has_sent_mana->setChecked(true);
    }
    if (ui->tableWidget->item(row, 15)->text() == "签收")
    {
        ui->rd_qsl_has_receive_mana->setChecked(true);
    }
    if (ui->tableWidget->item(row, 15)->text() == "先前已发")
    {
        ui->rd_qsl_before_has_sent_mana->setChecked(true);
    }
    
    //  追踪
    if (ui->tableWidget->item(row, 15)->text() == "无需卡片" || ui->tableWidget->item(row, 15)->text() == "未发")
    {
        ui->mail_trace->setPlainText("无需卡片或未发，无需追踪");
        return;
    }
    if (ui->tableWidget->item(row, 15)->text() == "签收")
    {
        query.exec("select QSL_mail_track from log where id=" + id);
        if (query.next())
        {
            ui->mail_trace->setPlainText(query.value(0).toString().replace("\\n", "\n"));
        }
        return;
    }
    if (ui->tableWidget->item(row, 15)->text() == "已发")
    {
        // 如果此栏是中国邮政平信，输出平信无法查询
        if (ui->tableWidget->item(row, 17)->text().split(" ")[0] == "中国邮政平信" || ui->tableWidget->item(row, 17)->text().split(" ")[0] == "卡片局")
        {
            query.exec("select QSL_mail_track from log where id=" + id);
            if (query.next())
            {
                ui->mail_trace->setPlainText("【系统生成】\n" + query.value(0).toString().replace("\\n", "\n") + "\n 平信/卡片局不提供实时查询");
            }
            return;
        }
        // 分离出开头Mailno
        QString mailNo = ui->tableWidget->item(row, 17)->text().split(" ")[1];
        QString cpcode = ui->tableWidget->item(row, 17)->text().split(" ")[0];
        if (cpcode == "中国邮政国际挂号信")
            cpcode = "EMS";
        if (cpcode == "中国邮政国内挂号信")
            cpcode = "EMS";
        // 请求https://eolink.o.apispace.com/wlgj1/paidtobuy_api/trace_search的api
        // 请求头部为X-APISpace-Token和Content-Type
        QNetworkAccessManager *manager = new QNetworkAccessManager(this);
        QNetworkRequest request;
        request.setUrl(QUrl("https://eolink.o.apispace.com/wlgj1/paidtobuy_api/trace_search"));
        request.setHeader(QNetworkRequest::ContentTypeHeader, "application/json");
        request.setRawHeader("X-APISpace-Token", "truto4n01l117j28g70bk70na76qlina");
        // 请求体为json格式
        QJsonObject json;
        json.insert("mailNo", mailNo);
        json.insert("cpCode", cpcode);
        QJsonDocument document;
        document.setObject(json);
        QByteArray data = document.toJson(QJsonDocument::Compact);
        // 发送请求
        QNetworkReply *reply = manager->post(request, data);
        // 等待请求完成
        while (!reply->isFinished())
        {
            qApp->processEvents();
        }
        // 根据示例返回(备注：mail_trace存储的是API内容，mail_track存储的是数据库中系统生成的内容)
        QString mail_trace = "";
        QJsonDocument doc = QJsonDocument::fromJson(reply->readAll());
        QJsonObject obj = doc.object();
        QJsonObject logisticsTrace = obj.value("logisticsTrace").toObject();
        QJsonArray logisticsTraceDetailList = logisticsTrace.value("logisticsTraceDetailList").toArray();
        for (int i = 0; i < logisticsTraceDetailList.size(); i++)
        {
            QJsonObject item = logisticsTraceDetailList.at(i).toObject();
            mail_trace += "【" + item.value("areaName").toString() + "】 " + item.value("desc").toString() + "\n";
        }
        query.exec("select QSL_mail_track from log where id=" + id);
        QString mail_track = "";
        if (query.next())
        {
            mail_track = query.value(0).toString().replace("\\n", "\n");
        }

        ui->mail_trace->setPlainText("【系统生成】\n" + mail_track + "\n" + "【实时追踪】\n" + mail_trace);
    }
}

void MainWindow::on_clear_select_condition_clicked()
{
    // 将所有的选择条件清空
    ui->rd_qsl_has_receive->setAutoExclusive(false);
    ui->rd_qsl_has_sent->setAutoExclusive(false);
    ui->rd_qsl_not_send->setAutoExclusive(false);
    ui->rd_qsl_no_card->setAutoExclusive(false);
    ui->rd_self_has_receive->setAutoExclusive(false);
    ui->rd_self_not_receive->setAutoExclusive(false);
    ui->rd_before_qsl_has_sent->setAutoExclusive(false);
    ui->rd_before_self_recieve->setAutoExclusive(false);

    ui->rd_qsl_has_receive->setChecked(false);
    ui->rd_qsl_has_sent->setChecked(false);
    ui->rd_qsl_not_send->setChecked(false);
    ui->rd_qsl_no_card->setChecked(false);
    ui->rd_self_has_receive->setChecked(false);
    ui->rd_self_not_receive->setChecked(false);
    ui->rd_time_utc->setChecked(false);
    ui->rd_time_bjt->setChecked(false);
    ui->rd_before_qsl_has_sent->setChecked(false);
    ui->rd_before_self_recieve->setChecked(false);

    ui->rd_qsl_has_receive->setAutoExclusive(true);
    ui->rd_qsl_has_sent->setAutoExclusive(true);
    ui->rd_qsl_not_send->setAutoExclusive(true);
    ui->rd_qsl_no_card->setAutoExclusive(true);
    ui->rd_self_has_receive->setAutoExclusive(true);
    ui->rd_self_not_receive->setAutoExclusive(true);
    ui->rd_time_utc->setAutoExclusive(true);
    ui->rd_time_bjt->setAutoExclusive(true);
    ui->rd_before_qsl_has_sent->setAutoExclusive(true);
    ui->rd_before_self_recieve->setAutoExclusive(true);

    ui->select_grid->clear();
    ui->select_device->clear();
    // 重新初始化表格
    init_table();
    // 初始化按钮
    init_button();
}

void MainWindow::on_del_button_clicked()
{
    // 删除一个QSO
    QString id = ui->ID_edit->text();
    QSqlQuery query;
    // 弹窗确认
    QMessageBox::StandardButton reply;
    reply = QMessageBox::question(this, "确认", "是否确认删除ID为" + id + "的QSO？", QMessageBox::Yes | QMessageBox::No);
    query.exec("delete from log where id=" + id);
    if (query.numRowsAffected() > 0)
    {
        QMessageBox::information(this, "删除成功", "删除成功");
        set_select_condition_database();
    }
    else
    {
        QMessageBox::warning(this, "删除失败", "删除失败");
    }
    set_select_condition_database();
}

void MainWindow::on_Export_excel_clicked()
{
    // 导出table到excel
    QString fileName = QFileDialog::getSaveFileName(this, tr("保存文件"), "", tr("Excel文件(*.xlsx)"));
    if (fileName == "")
    {
        return;
    }
    // 创建一个excel文件
    QAxObject *excel = new QAxObject("Excel.Application");
    excel->dynamicCall("SetVisible(bool)", false);
    excel->setProperty("DisplayAlerts", false);
    QAxObject *workbooks = excel->querySubObject("WorkBooks");
    workbooks->dynamicCall("Add");
    QAxObject *workbook = excel->querySubObject("ActiveWorkBook");
    QAxObject *worksheet = workbook->querySubObject("Worksheets(int)", 1);
    // 设置表头
    for (int i = 0; i < ui->tableWidget->columnCount(); i++)
    {
        QAxObject *cell = worksheet->querySubObject("Cells(int,int)", 1, i + 1);
        cell->dynamicCall("SetValue(const QString&)", ui->tableWidget->horizontalHeaderItem(i)->text());
    }
    // 设置表格内容
    for (int i = 0; i < ui->tableWidget->rowCount(); i++)
    {
        for (int j = 0; j < ui->tableWidget->columnCount(); j++)
        {
            QAxObject *cell = worksheet->querySubObject("Cells(int,int)", i + 2, j + 1);
            cell->dynamicCall("SetValue(const QString&)", ui->tableWidget->item(i, j)->text());
        }
    }
    // 保存文件
    workbook->dynamicCall("SaveAs(const QString&)", QDir::toNativeSeparators(fileName));
    workbook->dynamicCall("Close()");
    excel->dynamicCall("Quit()");
    delete excel;
    QMessageBox::information(this, "导出成功", "导出成功");

}

void MainWindow::on_select_grid_currentTextChanged(const QString &arg1)
{
    set_select_condition_database();
}

void MainWindow::on_select_device_currentTextChanged(const QString &arg1)
{
    set_select_condition_database();
}

void MainWindow::on_rd_qsl_not_send_clicked(bool checked)
{
    set_select_condition_database();
}

void MainWindow::on_rd_qsl_has_sent_clicked(bool checked)
{
    set_select_condition_database();
}

void MainWindow::on_rd_self_not_receive_clicked(bool checked)
{
    set_select_condition_database();
}

void MainWindow::on_rd_qsl_has_receive_clicked(bool checked)
{
    set_select_condition_database();
}

void MainWindow::on_rd_qsl_no_card_clicked(bool checked)
{
    set_select_condition_database();
}

void MainWindow::on_rd_self_has_receive_clicked(bool checked)
{
    set_select_condition_database();
}

void MainWindow::on_rd_before_self_recieve_clicked(bool checked)
{
    set_select_condition_database();
}


void MainWindow::on_rd_before_qsl_has_sent_clicked()
{
    set_select_condition_database();
}


void MainWindow::on_select_qsl_card_currentTextChanged(const QString &arg1)
{
    set_select_condition_database();
}

void MainWindow::on_select_freq_currentTextChanged(const QString &arg1)
{
    set_select_condition_database();
}

void MainWindow::on_refresh_but_clicked()
{
    set_select_condition_database();
}

void MainWindow::on_confirm_time_condition_clicked()
{
    time_condition = true;
    set_select_condition_database();
}

void MainWindow::on_clear_time_condition_clicked()
{
    time_condition = false;
    set_select_condition_database();
}





