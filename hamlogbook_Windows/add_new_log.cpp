#include "add_new_log.h"
#include "ui_add_new_log.h"

#include <QMessageBox>
#include <QFileDialog>
#include <QTextStream>
#include <QInputDialog>
#include <QDateTime>

#include <QDebug>
// 引入的自定义的函数
#include "database.h" //公共数据库类

add_new_log::add_new_log(QWidget *parent)
    : QDialog(parent), ui(new Ui::add_new_log)
{
    ui->setupUi(this);
    init_button();
}

add_new_log::~add_new_log()
{
    delete ui;
}

void add_new_log::on_freq_sel_currentTextChanged(const QString &arg1)
{
    // 如果选择了其他，就让频率输入框可用
    if (arg1 == "其他")
    {
        ui->freq_edit->setEnabled(true);
    }
    else
    {
        ui->freq_edit->setEnabled(false);
    }
}

void add_new_log::init_button()
{
    //检查数据库是否连接
    if(!check_connect())
    {
        this->close();
    }
    // 初始化设备按钮
    ui->device_edit->clear();
    QSqlQuery qsl;
    if (qsl.exec("SELECT * FROM device;"))
    {
        if (qsl.next())
        {
            do
            {
                ui->device_edit->addItem(qsl.value(0).toString() + ' ' + qsl.value(1).toString());
            } while (qsl.next());
        }
    }
    else
    {
        QMessageBox::warning(this, tr("数据库错误"), tr("无法获取设备列表，请检查数据库连接。"));
    }
    // 频率
    ui->freq_sel->clear();
    // 添加一个其他的选项，并且默认选中
    ui->freq_sel->addItem("其他");
    ui->freq_sel->setCurrentIndex(0);
    // 从频率表中获取频率
    qsl.exec("SELECT * FROM freq;");
    if (qsl.next())
    {
        do
        {
            ui->freq_sel->addItem(qsl.value(0).toString());
        } while (qsl.next());
    }
    else
    {
        QMessageBox::warning(this, tr("数据库错误"), tr("无法获取频率列表，请检查数据库连接。"));
    }
    // 时间置于当前时间
    ui->time_edit->setDateTime(QDateTime::currentDateTime());
}

void add_new_log::on_confirm_button_clicked()
{
    //检查数据库是否连接
    if(!check_connect())
    {
        this->close();
    }
    //弹出对话框，确认是否执行数据库写入操作
    QMessageBox msgBox;
    msgBox.setText("确认添加吗");
    msgBox.setStandardButtons(QMessageBox::Yes | QMessageBox::No);
    msgBox.setDefaultButton(QMessageBox::Yes);
    int ret = msgBox.exec();
    if (ret == QMessageBox::Yes)
    {
        //确认添加
        //获取输入的数据
        QString callsign = ui->callsign_edit->text();
        QString freq;
        if (ui->freq_sel->currentText() == "其他")
        {
            freq = ui->freq_edit->text();
        }
        else
        {
            freq = ui->freq_sel->currentText();
        }
        QString mode = ui->mode_edit->text();
        QString device = ui->device_edit->currentText().split(" ")[0];
        QString ant = ui->ant_edit->text();
        QString time = ui->time_edit->dateTime().toString("yyyy-MM-dd hh:mm:ss");
        QString utc_time = ui->time_edit->dateTime().toUTC().toString("yyyy-MM-dd hh:mm:ss");
        QString rst = ui->rst_edit->text();
        QString watt = ui->watt_edit->text();
        QString remark = ui->remark_edit->toPlainText();
        //写入数据库
        QSqlQuery qsl;
        qsl.prepare("INSERT INTO log (Callsign,freq,mode,device_self_id,ant_self,time_utc,time,RST_self,wat_self,Note) VALUES (:callsign,:freq,:mode,:device,:ant,:time_utc,:time,:rst,:watt,:remark);");
        qsl.bindValue(":callsign", callsign);
        qsl.bindValue(":freq", freq);
        qsl.bindValue(":mode", mode);
        qsl.bindValue(":device", device);
        qsl.bindValue(":ant", ant);
        qsl.bindValue(":time_utc", utc_time);
        qsl.bindValue(":time", time);
        qsl.bindValue(":rst", rst);
        qsl.bindValue(":watt", watt);
        qsl.bindValue(":remark", remark);
        if (qsl.exec())
        {
            QMessageBox::information(this, tr("添加成功"), tr("添加成功"));
        }
        else
        {
             QMessageBox::warning(this, tr("添加失败"), tr("添加失败"));
        }
    }
    else
    {
        //取消添加
        return;
    }

}

void add_new_log::on_del_button_clicked()
{
}

