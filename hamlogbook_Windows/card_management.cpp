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
    query.exec("select id, callsign ,freq,time,QSL_status,QSL_recieve_status  from log where QSL_status='1' OR (QSL_status='4' AND QSL_recieve_status!='2') ");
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


void card_management::on_serach_card_condition_clicked()
{
    //获取所在行的id和呼号
    QString id = ui->tableWidget->item(select_row,0)->text();
    QString callsign = ui->tableWidget->item(select_row,1)->text();
    //查询card表中是否含有该呼号
    QSqlQuery query;
    query.exec("select callsign,receive,send from card where callsign='"+callsign+"'");
    //如果含有该呼号
    if(query.next())
    {
        //弹窗提示，含有先前通联
        QMessageBox::information(this, tr("提示"), tr("含有先前通联卡片"));
        //如果含有呼号，则判断receive是否为1
        //如果QSL_receive_status不为2的话，才需要询问是否更新
        if(ui->tableWidget->item(select_row,5)->text()!="先前已接收")
        if(query.value(1).toString()=="1")
        {
        
            //如果receive为1，询问是否将QSL_receive_status更新为2
            int ret = QMessageBox::question(this, tr("提示"), tr("是否将接收状态更新为先前已收"), QMessageBox::Yes | QMessageBox::No, QMessageBox::Yes);
            if(ret == QMessageBox::Yes)
            {
                //如果选择是，则将QSL_receive_status更新为2
                query.exec("update log set QSL_recieve_status='2' where id='"+id+"'");
                if(query.exec())
                {
                    //弹窗提示，更新成功
                    QMessageBox::information(this, tr("提示"), tr("更新成功"));    
                }
                else
                {
                    //弹窗提示，更新失败
                    QMessageBox::warning(this, tr("错误"), tr("更新失败"));
                }
            }
        }
        //如果先前已发
        if(ui->tableWidget->item(select_row,4)->text()!="先前已发送")
        if(query.value(2).toString()=="1")
        {
            //如果send为1，询问是否将QSL_status更新为4
            int ret = QMessageBox::question(this, tr("提示"), tr("是否将发送状态更新为先前已发"), QMessageBox::Yes | QMessageBox::No, QMessageBox::Yes);
            if(ret == QMessageBox::Yes)
            {
                //如果选择是，则将QSL_status更新为2
                query.exec("update log set QSL_status='4' where id='"+id+"'");
                if(query.exec())
                {
                    //弹窗提示，更新成功
                    QMessageBox::information(this, tr("提示"), tr("更新成功"));    
                }
                else
                {
                    //弹窗提示，更新失败
                    QMessageBox::warning(this, tr("错误"), tr("更新失败"));
                }
            }
            //如果选择否，则不进行任何操作
        }
    }
    else
    {
        //如果不含有该呼号，弹窗提示，无先前通联
        QMessageBox::warning(this, tr("错误"), tr("无先前通联卡片"));
    }


}


void card_management::on_refresh_clicked()
{
    init_table();
}

