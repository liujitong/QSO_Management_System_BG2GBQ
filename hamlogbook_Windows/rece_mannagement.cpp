#include "rece_mannagement.h"
#include "ui_rece_mannagement.h"
#include "database.h"

#include <QMessageBox>
#include <QJsonObject>
#include <QJsonDocument>
#include <QJsonArray>
#include <QNetworkAccessManager>
#include <QNetworkRequest>
#include <QNetworkRequest>
#include <QNetworkReply>
#include <QUrl>
#include <QUrlQuery>

rece_mannagement::rece_mannagement(QWidget *parent)
    : QDialog(parent)
    , ui(new Ui::rece_mannagement)
{
    ui->setupUi(this);
    init_datatable();
}

rece_mannagement::~rece_mannagement()
{
    delete ui;
}

void rece_mannagement::on_confirm_but_clicked()
{
    //检查数据库是否连接
    if(!check_connect())
    {
        this->close();
    }
    //弹窗确认
    if(QMessageBox::question(this,"确认","确认已收到"+ ui->callsign_show->text()+"的卡片？",QMessageBox::Yes|QMessageBox::No)==QMessageBox::No)
    {
        return;
    }
    //后端接口localhost:8089/card/receive_a_card
    //参数：@RequestParam("id") String id
    //调用接口
    QNetworkAccessManager *manager = new QNetworkAccessManager(this);
    QNetworkRequest request;
    request.setUrl(QUrl("https://ham.mlxkj.xyz/api/card/receive_a_card"));
    request.setHeader(QNetworkRequest::ContentTypeHeader,"application/x-www-form-urlencoded");

    QUrlQuery params;
    params.addQueryItem("id",ui->id_show->text());

    QNetworkReply *reply = manager->post(request,params.query(QUrl::FullyEncoded).toUtf8());

    while(!reply->isFinished())
    {
        qApp->processEvents();
    }

    //获取返回值
    QJsonDocument doc = QJsonDocument::fromJson(reply->readAll());
    QJsonObject obj2 = doc.object();
    if(obj2.value("message").toString()=="successfully")
    {
        QMessageBox::information(this,"成功","确认成功");
        receive_all_other_qsl(ui->callsign_show->text());
    }
    else
    {
        QMessageBox::warning(this,"失败","确认失败"+obj2.value("message").toString());
    }
    //更新表格
    init_datatable();
    //清空callsign_show和id_show
    ui->callsign_show->clear();
    ui->id_show->clear();
}

void rece_mannagement::receive_all_other_qsl(QString callsign){
    //检查数据库是否连接
    if(!check_connect())
    {
        this->close();
    }
    //查询该呼号下所有未收到的QSL卡片
    QSqlQuery query;
    query.exec("select id,Callsign,time,freq from log where Callsign='"+callsign+"' and QSL_recieve_status=0");
    while (query.next())
    {
        //弹窗提示（ID、呼号、时间、频率）
        int select = QMessageBox::question(this,"提示","呼号"+query.value(1).toString()+"在"+query.value(2).toString()+" "+query.value(3).toString()+" "+"的QSL卡片还未收到，是否一并收到？",QMessageBox::Yes|QMessageBox::No);
        //确认收到
        if(select==QMessageBox::Yes)
        {
            //将该id下的QSL收到状态改为2
            QSqlQuery query2;
            query2.exec("update log set QSL_recieve_status=2 where id="+query.value(0).toString());
            //判断是否成功
            if(query2.numRowsAffected()==1)
            {
                QMessageBox::information(this,"成功","确认成功");
            }
            else
            {
                QMessageBox::warning(this,"失败","确认失败");
            }
        }
    }
    
}

void rece_mannagement::on_refresh_but_clicked()
{
    //更新表格
    init_datatable();

}

void rece_mannagement::init_datatable()
{
    //清空表格
    ui->tableWidget->setRowCount(0);
    //检查数据库是否连接
    if(!check_connect())
    {
        this->close();
    }
    //查询所有未发送状态的记录
    //设置表格题头和列数
    ui->tableWidget->setHorizontalHeaderLabels(QStringList()<<"ID"<<"呼号"<<"时间"<<"QSL状态"<<"QSL编号"<<" QSL接收状态");
    ui->tableWidget->setColumnCount(7);
    QSqlQuery query;
    query.exec("select id,Callsign,time,QSL_status,qslNo,QSL_recieve_status from log where QSL_recieve_status=0");
    int i=0;
    while(query.next())
    {
        ui->tableWidget->insertRow(i);
        //ID
        ui->tableWidget->setItem(i,0,new QTableWidgetItem(query.value(0).toString()));
        //呼号
        ui->tableWidget->setItem(i,1,new QTableWidgetItem(query.value(1).toString()));
        //时间
        ui->tableWidget->setItem(i,2,new QTableWidgetItem(query.value(2).toString()));
        //QSL状态
        ui->tableWidget->setItem(i,3,new QTableWidgetItem("未发送"));
        // QSL发送状态，（0无需卡片，1未发，2已发，3签收）
        if (query.value(3).toInt() == 0)
        {
            ui->tableWidget->setItem(i, 3, new QTableWidgetItem("无需卡片"));
        }
        else if (query.value(3).toInt() == 1)
        {
            ui->tableWidget->setItem(i, 3, new QTableWidgetItem("未发"));
        }
        else if (query.value(3).toInt() == 2)
        {
            ui->tableWidget->setItem(i, 3, new QTableWidgetItem("已发"));
        }
        else if (query.value(3).toInt() == 3)
        {
            ui->tableWidget->setItem(i, 3, new QTableWidgetItem("签收"));
        }
        //QSL编号
        ui->tableWidget->setItem(i,4,new QTableWidgetItem(query.value(4).toString()));
        // QSL接收状态（0未收到，1已收到）
        if (query.value(5).toInt() == 0)
        {
            ui->tableWidget->setItem(i, 5, new QTableWidgetItem("未收到"));
        }
        else if (query.value(5).toInt() == 1)
        {
            ui->tableWidget->setItem(i, 5, new QTableWidgetItem("已收到"));
        }
    }
    //设置表格自动根据内容调整列宽
    ui->tableWidget->horizontalHeader()->setSectionResizeMode(QHeaderView::ResizeToContents);
    //设置表格不可编辑
    ui->tableWidget->setEditTriggers(QAbstractItemView::NoEditTriggers);
}

void rece_mannagement::on_tableWidget_cellClicked(int row, int column)
{
    //给callsign_show和id_show赋值
    ui->callsign_show->setText(ui->tableWidget->item(row,1)->text());
    ui->id_show->setText(ui->tableWidget->item(row,0)->text());
}

