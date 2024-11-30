#include "card_management.h"
#include "ui_card_management.h"
#include "database.h"
#include <QStringList>
#include <QMessageBox>
card_management::card_management(QWidget *parent)
    : QDialog(parent)
    , ui(new Ui::card_management)
{
    ui->setupUi(this);
    init_table();
}

card_management::~card_management()
{
    delete ui;
}

void card_management::init_table()
{
    // 删除表格中的所有行
    ui->tableWidget->setRowCount(0);
    QStringList header;
    header <<"id"<< "呼号" << "频率" << "时间" << "QSL发送状态" << "QSL接收状态";
    //获取tableWidget的指针
    QTableWidget *table = ui->tableWidget;
    QSqlQuery query;
    query.exec("select id, callsign ,freq,time,QSL_status,QSL_recieve_status  from log where QSL_status='1' OR QSL_recieve_status='0' ");
    //设置表格的行数
    table->setRowCount(query.size());
    //设置表格的列数
    table->setColumnCount(6);
    //设置表头
    table->setHorizontalHeaderLabels(header);
    // 设置表格自动根据内容调整列宽
    ui->tableWidget->horizontalHeader()->setSectionResizeMode(QHeaderView::ResizeToContents);
    int i = 0;
    //设置表头
    while (query.next())
    {
        //设置表格的每一行的内容
        table->setItem(i, 0, new QTableWidgetItem(query.value(0).toString()));
        table->setItem(i, 1, new QTableWidgetItem(query.value(1).toString()));
        table->setItem(i, 2, new QTableWidgetItem(query.value(2).toString()));
        table->setItem(i, 3, new QTableWidgetItem(query.value(3).toString()));
        //QSL卡片发送状态
        if(query.value(4).toString()=="1")
        {
            table->setItem(i, 4, new QTableWidgetItem("未发送"));
        }
        else if(query.value(4).toString()=="4")
        {
            table->setItem(i, 4, new QTableWidgetItem("先前已发送"));
        }
        else if(query.value(4).toString()=="3")
        {
            table->setItem(i, 4, new QTableWidgetItem("签收"));
        }
        else if(query.value(4).toString()=="2")
        {
            table->setItem(i, 4, new QTableWidgetItem("已发"));
        }
        else if(query.value(4).toString()=="0")
        {
            table->setItem(i, 4, new QTableWidgetItem("无需卡片"));
        }
        //QSL卡片接收状态
        if(query.value(5).toString()=="0")
        {
            table->setItem(i, 5, new QTableWidgetItem("未接收"));
        }
        else if(query.value(5).toString()=="1")
        {
            table->setItem(i, 5, new QTableWidgetItem("已接收"));
        }
        else if(query.value(5).toString()=="2")
        {
            table->setItem(i, 5, new QTableWidgetItem("先前已接收"));
        }
        i++;
    }
}
int select_row=-1;

void card_management::on_tableWidget_cellPressed(int row, int column)
{
    select_row=row;
}

void card_management::on_refresh_clicked()
{
    init_table();
}


void card_management::on_No_need_Card_clicked()
{
    //获取当前选中的呼号
    QString callsign = ui->tableWidget->item(select_row, 1)->text();
    //获取当前选中的id
    QString id = ui->tableWidget->item(select_row, 0)->text();

    QSqlQuery query;
    
    //将数据库log表中的QSL_status字段设置为0，条件为callsign=this->callsign
    if(query.exec("update log set QSL_status='0' where callsign='"+callsign+"'")) QMessageBox::information(this, "提示", "已将"+callsign+"的QSL发送状态设置为不需要发送");
    else QMessageBox::information(this, "提示", "设置失败");
    //将card表中的send字段设置为2
    if(query.exec("update card set send='2' where callsign='"+callsign+"'")) QMessageBox::information(this, "提示", "已将"+callsign+"的QSL发送状态设置为不需要发送");
    else QMessageBox::information(this, "提示", "设置失败");

    init_table();
}


void card_management::on_serach_card_condition_send_clicked()
{
    // 如果选中的发送状态为已发送或签收，不执行任何操作
    QString sendStatus = ui->tableWidget->item(select_row, 4)->text();
    if (sendStatus == "已发" || sendStatus == "签收" || sendStatus == "先前已发送") {
        QMessageBox::information(this, "提示", "不支持的操作: 当前状态为" + sendStatus);
        return;
    }
    //获取当前选中的呼号
    QString callsign = ui->tableWidget->item(select_row, 1)->text();
    //获取当前选中的id
    QString id = ui->tableWidget->item(select_row, 0)->text();

    QSqlQuery query;

    //查询该呼号的QSL发送状态
    if(query.exec("select send from card where callsign='"+callsign+"'"))
    {
        if (!query.next()) {
            QMessageBox::information(this, "提示", "未找到该呼号的QSL发送状态");
            return;
        }
        if(query.value(0).toString()=="1")
        {
            QMessageBox::StandardButton reply;
            reply = QMessageBox::question(this, "提示", "该呼号的QSL发送状态为已发送, 是否需要标记为先前已发?", QMessageBox::Yes|QMessageBox::No);
            if (reply == QMessageBox::Yes) {
                if(query.exec("update log set QSL_status='4' where callsign='"+callsign+"' AND QSL_status='1'")) {
                    QMessageBox::information(this, "提示", "已将"+callsign+"的QSL发送状态设置为先前已发送");
                } else {
                    QMessageBox::information(this, "提示", "设置失败");
                }
            }
        }
        else if(query.value(0).toString()=="2")
        {
            QMessageBox::StandardButton reply;
            reply = QMessageBox::question(this, "提示", "该呼号的QSL发送状态为无需卡片, 是否需要标记？", QMessageBox::Yes|QMessageBox::No);
            if (reply == QMessageBox::Yes) {
                if(query.exec("update log set QSL_status='0' where callsign='"+callsign+"' AND QSL_status='1'")) {
                    QMessageBox::information(this, "提示", "已将"+callsign+"的QSL发送状态设置为无需卡片");
                } else {
                    QMessageBox::information(this, "提示", "设置失败");
                }
            }
            
        }
        else
        {
            //弹窗查询结果不支持下一步操作
            QMessageBox::information(this, "提示", "该呼号的QSL发送状态不支持下一步操作");
        }
    }
    else
    {
        QMessageBox::information(this, "提示", "查询失败");
    }
    init_table();

}


void card_management::on_serach_card_condition_rec_clicked()
{
    // 如果选中的接收状态为已接收或先前已接收，不执行任何操作
    QString receiveStatus = ui->tableWidget->item(select_row, 5)->text();
    if (receiveStatus == "已接收" || receiveStatus == "先前已接收") {
        QMessageBox::information(this, "提示", "不支持的操作: 当前状态为" + receiveStatus);
        return;
    }
    //获取当前选中的呼号
    QString callsign = ui->tableWidget->item(select_row, 1)->text();
    //获取当前选中的id
    QString id = ui->tableWidget->item(select_row, 0)->text();

    QSqlQuery query;

    //查询该呼号的QSL接收状态
    if(query.exec("select receive from card where callsign='"+callsign+"'"))
    {
        if (!query.next()) {
            QMessageBox::information(this, "提示", "未找到该呼号的QSL接收状态");
            return;
        }
        if(query.value(0).toString()=="1")
        {
            QMessageBox::StandardButton reply;
            reply = QMessageBox::question(this, "提示", "该呼号的QSL接收状态为已接收, 是否需要标记为先前已接收?", QMessageBox::Yes|QMessageBox::No);
            if (reply == QMessageBox::Yes) {
                if(query.exec("update log set QSL_recieve_status='2' where callsign='"+callsign+"'")) {
                    QMessageBox::information(this, "提示", "已将"+callsign+"的QSL接收状态设置为先前已接收");
                } else {
                    QMessageBox::information(this, "提示", "设置失败");
                }
            }
        }else{
            //弹窗查询结果不支持下一步操作
            QMessageBox::information(this, "提示", "该呼号的QSL接收状态不支持下一步操作");
        }
    }
    else
    {
        QMessageBox::information(this, "提示", "查询失败");
    }
    init_table();
}

