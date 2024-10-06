#include "freq_mannagement.h"
#include "ui_freq_mannagement.h"
#include <QMessageBox>
#include "database.h"

freq_mannagement::freq_mannagement(QWidget *parent)
    : QWidget(parent)
    , ui(new Ui::freq_mannagement)
{
    ui->setupUi(this);
    init_freq();
}

freq_mannagement::~freq_mannagement()
{
    delete ui;
}

void freq_mannagement::init_freq()
{
    //新增框清空
    ui->newFreq_name->clear();
    //发送频率设置为438.500
    ui->newFreq_send->setValue(438.500);
    //接收频率设置为438.500
    ui->newFreq_recieve->setValue(438.500);
    //参数清空
    ui->para_new->clear();
    //备注清空
    ui->Remark_new->clear();
    //编辑框清空
    ui->edit_name->clear();
    // 从数据库中读取频率信息
    QSqlQuery qsl;
    qsl.exec("SELECT * FROM freq");
    while (qsl.next())
    {
        ui->edit_name->addItem(qsl.value(0).toString());
    }
}

void freq_mannagement::on_new_confirm_clicked()
{
    // 新增频率
    QSqlQuery qsl;
    //弹出确认对话框
    QMessageBox *msgBox = new QMessageBox(QMessageBox::Question, tr("确认"), tr("确定要新增频率吗？"), QMessageBox::Yes | QMessageBox::No);
    //将原本显示“Yes”的按钮改为显示“是”
    msgBox->button(QMessageBox::Yes)->setText("是");
    //弹出对话框
    if (msgBox->exec() == QMessageBox::Yes)
    {
        //校验频率名称是否为空
        if (ui->newFreq_name->text().isEmpty())
        {
            QMessageBox::warning(this, tr("错误"), tr("频率名称不能为空！"));
            return;
        }
        //确认新增按钮
        QString queryStr = QString("INSERT INTO freq (name, freq_s, freq_r, fr_Mode, Note) VALUES (?, ?, ?, ?, ?)");
        qsl.prepare(queryStr);
        qsl.addBindValue(ui->newFreq_name->text());
        qsl.addBindValue(ui->newFreq_send->text());
        qsl.addBindValue(ui->newFreq_recieve->text());
        qsl.addBindValue(ui->para_new->text());
        qsl.addBindValue(ui->Remark_new->toPlainText());
        if (qsl.exec())
        {
            QMessageBox::information(this, tr("成功"), tr("新增成功！"));
        }
        else
        {
            QMessageBox::warning(this, tr("错误"), tr("新增失败！"));
        }
        //刷新频率列表
        init_freq();
    }
}


void freq_mannagement::on_edit_name_currentTextChanged(const QString &arg1)
{
    //首先把其他的清空
    ui->editFreq_send->clear();
    ui->editFreq_recieve->clear();
    ui->para_edit->clear();
    ui->Remark_edit->clear();
    
    //读取频率信息
    QSqlQuery qsl;
    if (arg1 == nullptr)
        return;
    qsl.exec(QString("SELECT * FROM freq WHERE name = '%1';").arg(arg1));
    qsl.next();
    ui->editFreq_send->setValue(qsl.value(1).toDouble());
    ui->editFreq_recieve->setValue(qsl.value(2).toDouble());
    ui->para_edit->setText(qsl.value(3).toString());
    ui->Remark_edit->setPlainText((qsl.value(4).toString()));
}


void freq_mannagement::on_edit_confirm_clicked()
{
    //修改频率
    QSqlQuery qsl;
    //弹出确认对话框
    QMessageBox *msgBox = new QMessageBox(QMessageBox::Question, tr("确认"), tr("确定要修改频率吗？"), QMessageBox::Yes | QMessageBox::No);
    //将原本显示“Yes”的按钮改为显示“是”
    msgBox->button(QMessageBox::Yes)->setText("是");
    //弹出对话框
    if (msgBox->exec() == QMessageBox::Yes)
    {
        //校验频率名称是否为空
        if (ui->edit_name->currentText().isEmpty())
        {
            QMessageBox::warning(this, tr("错误"), tr("频率名称不能为空！"));
            return;
        }
        //确认修改按钮
        QString queryStr = QString("UPDATE freq SET freq_s = ?, freq_r = ?, fr_Mode = ?, Note = ? WHERE name = ?");
        qsl.prepare(queryStr);
        qsl.addBindValue(ui->editFreq_send->text());
        qsl.addBindValue(ui->editFreq_recieve->text());
        qsl.addBindValue(ui->para_edit->text());
        qsl.addBindValue(ui->Remark_edit->toPlainText());
        qsl.addBindValue(ui->edit_name->currentText());
        if (qsl.exec())
        {
            QMessageBox::information(this, tr("成功"), tr("修改成功！"));
        }
        else
        {
            QMessageBox::warning(this, tr("错误"), tr("修改失败！"));
        }
        //刷新频率列表
        init_freq();
    }
}


void freq_mannagement::on_refresh_clicked()
{
    //刷新频率列表
    init_freq();
}


void freq_mannagement::on_del_confirm_clicked()
{
    //删除频率
    QSqlQuery qsl;
    //弹出确认对话框
    QMessageBox *msgBox = new QMessageBox(QMessageBox::Question, tr("确认"), tr("确定要删除频率吗？"), QMessageBox::Yes | QMessageBox::No);
    //将原本显示“Yes”的按钮改为显示“是”
    msgBox->button(QMessageBox::Yes)->setText("是");
    //弹出对话框
    if (msgBox->exec() == QMessageBox::Yes)
    {
        //校验频率名称是否为空
        if (ui->edit_name->currentText().isEmpty())
        {
            QMessageBox::warning(this, tr("错误"), tr("频率名称不能为空！"));
            return;
        }
        //确认删除按钮
        QString queryStr = QString("DELETE FROM freq WHERE name = ?");
        qsl.prepare(queryStr);
        qsl.addBindValue(ui->edit_name->currentText());
        if (qsl.exec())
        {
            QMessageBox::information(this, tr("成功"), tr("删除成功！"));
        }
        else
        {
            QMessageBox::warning(this, tr("错误"), tr("删除失败！"));
        }
        //刷新频率列表
        init_freq();
    }

}

