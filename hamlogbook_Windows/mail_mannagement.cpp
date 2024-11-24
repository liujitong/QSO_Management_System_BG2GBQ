#include "mail_mannagement.h"
#include "ui_mail_mannagement.h"

#include <QJsonObject>
#include <QJsonDocument>
#include <QJsonArray>
#include <QNetworkAccessManager>
#include <QNetworkRequest>
#include <QNetworkRequest>
#include <QNetworkReply>
#include <QUrl>
#include <QUrlQuery>
#include <QDateTime>
#include <QMessageBox>

#include "database.h"

mail_mannagement::mail_mannagement(QWidget *parent)
    : QDialog(parent), ui(new Ui::mail_mannagement)
{
    ui->setupUi(this);
    check_connect();
    init_datatable();
    init_button();
}

mail_mannagement::~mail_mannagement()
{
    delete ui;
}

void mail_mannagement::init_datatable()
{
    // 清空表格
    ui->tableWidget->setRowCount(0);
    // 检查数据库是否连接
    if (!check_connect())
    {
        this->close();
    }
    // 查询所有未发送状态的记录
    // 设置表格题头和列数
    ui->tableWidget->setHorizontalHeaderLabels(QStringList() << "ID" << "呼号" << "时间" << "QSL状态" << "QSL编号" << "邮寄状态" << "邮寄追踪");
    ui->tableWidget->setColumnCount(7);
    QSqlQuery query;
    query.exec("select id,Callsign,time,QSL_status,qslNo,QSL_mail_status,QSL_mail_track from log where QSL_status=1");
    int i = 0;
    while (query.next())
    {
        ui->tableWidget->insertRow(i);
        // ID
        ui->tableWidget->setItem(i, 0, new QTableWidgetItem(query.value(0).toString()));
        // 呼号
        ui->tableWidget->setItem(i, 1, new QTableWidgetItem(query.value(1).toString()));
        // 时间
        ui->tableWidget->setItem(i, 2, new QTableWidgetItem(query.value(2).toString()));
        // QSL状态
        ui->tableWidget->setItem(i, 3, new QTableWidgetItem("未发送"));
        // QSL编号
        ui->tableWidget->setItem(i, 4, new QTableWidgetItem(query.value(4).toString()));
        // 邮寄状态
        ui->tableWidget->setItem(i, 5, new QTableWidgetItem(query.value(5).toString()));
        // 邮寄追踪
        ui->tableWidget->setItem(i, 6, new QTableWidgetItem(query.value(6).toString()));
        i++;
    }
    // 设置表格自动根据内容调整列宽
    ui->tableWidget->horizontalHeader()->setSectionResizeMode(QHeaderView::ResizeToContents);
    // 设置表格不可编辑
    ui->tableWidget->setEditTriggers(QAbstractItemView::NoEditTriggers);
}

void mail_mannagement::init_button()
{
    // 检查数据库是否连接
    if (!check_connect())
    {
        this->close();
    }
    // 清空
    ui->qslno_sel->clear();
    // 查询qsl表中的所有卡片
    QSqlQuery query;
    query.exec("select * from qsl");
    while (query.next())
    {
        ui->qslno_sel->addItem(query.value(0).toString());
    }
}

void mail_mannagement::on_tableWidget_cellClicked(int row, int column)
{
    // 获取id/呼号填入id_show，callsign_show
    ui->id_show->setText(ui->tableWidget->item(row, 0)->text());
    ui->callsign_show->setText(ui->tableWidget->item(row, 1)->text());
}

void mail_mannagement::on_confirm_but_clicked()
{
    // 检查数据库是否连接
    if (!check_connect())
    {
        this->close();
    }
    // 首先弹出确认对话框
    if (QMessageBox::question(this, "确认", "确认邮寄该QSL卡片？") == QMessageBox::No)
    {
        return;
    }
    // 后端接口localhost:8089/card/send_a_card
    // 参数：@RequestParam("id") String id, @RequestParam("mail_way") String mail_way, @RequestParam("MailNo") String mail_no, @RequestParam("QSL_card_no") String qsl_card_no
    // 调用接口
    QNetworkAccessManager *manager = new QNetworkAccessManager(this);
    QNetworkRequest request;
    request.setUrl(QUrl("https://ham.mlxkj.xyz/api/card/send_a_card"));
    request.setHeader(QNetworkRequest::ContentTypeHeader, "application/x-www-form-urlencoded");

    QUrlQuery params;
    params.addQueryItem("id", ui->id_show->text());
    params.addQueryItem("mail_way", ui->sel_mail->currentText());
    params.addQueryItem("MailNo", ui->trackno_edit->text());
    params.addQueryItem("QSL_card_no", ui->qslno_sel->currentText());

    QNetworkReply *reply = manager->post(request, params.query(QUrl::FullyEncoded).toUtf8());
    while (!reply->isFinished())
    {
        qApp->processEvents();
    }

    // 获取返回值
    QJsonDocument doc = QJsonDocument::fromJson(reply->readAll());
    QJsonObject obj2 = doc.object();
    if (obj2.value("message").toString() == "successfully")
    {
        QMessageBox::information(this, "成功", "邮寄成功");
        //查询该呼号下所有未发送的QSL卡片
        QSqlQuery query;
        query.exec("select id,Callsign,time,freq from log where Callsign='" + ui->callsign_show->text() + "' and QSL_status=1");
        while(query.next())
        {
            //询问是否将其他卡片也标记为先前已邮寄
            if (QMessageBox::question(this, "确认", "呼号"+query.value(1).toString()+"在"+query.value(2).toString()+" "+query.value(3).toString()+" "+"的QSL卡片还寄出，是否标记为先前已发送") == QMessageBox::Yes)
            {
                query.exec("update log set QSL_status='4' where id=" + query.value(0).toString());
            }
        }
    }
    else
    {
        QMessageBox::warning(this, "失败", "邮寄失败"+obj2.value("message").toString());
    }
    on_refresh_but_clicked();
    on_refresh_but_clicked();
}

void mail_mannagement::on_clear_but_clicked()
{
    // 清空id_show和callsign_show
    ui->id_show->clear();
    ui->callsign_show->clear();
    // 清空QSL编号选择框
    init_button();
    // 清空邮寄追踪号
    ui->trackno_edit->clear();
    // 清空邮寄方式选择框
    ui->sel_mail->setCurrentIndex(0);
    // 初始化表格
    init_datatable();
}

void mail_mannagement::on_refresh_but_clicked()
{
    // 只要刷新就重新初始化表格
    init_datatable();
    // 初始化按钮
    init_button();
}

void mail_mannagement::on_sel_mail_currentTextChanged(const QString &arg1)
{
    // 如果arg是中国邮政平信或者卡片局，不允许填写邮寄追踪号
    if (arg1 == "中国邮政平信" || arg1 == "卡片局")
    {
        ui->trackno_edit->setEnabled(false);
    }
    else
    {
        ui->trackno_edit->setEnabled(true);
    }
}
