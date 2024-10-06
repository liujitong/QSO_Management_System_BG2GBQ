#include "device_mannagement.h"
#include "ui_device_mannagement.h"

#include "database.h"
#include <QRegularExpression>
#include <QRegularExpressionMatch>
#include <QRegularExpressionValidator>
#include <QMessageBox>

device_mannagement::device_mannagement(QWidget *parent)
    : QWidget(parent), ui(new Ui::device_mannagement)
{
    ui->setupUi(this);
    QRegularExpression regExp("\\d{5}");
    ui->new_no->setValidator(new QRegularExpressionValidator(regExp));
    init_device();
}

device_mannagement::~device_mannagement()
{
    delete ui;
}

void device_mannagement::on_new_true_clicked()
{
    static QRegularExpression regExp("\\d{5}");
    if (regExp.match(ui->new_no->text()).hasMatch() == false)
    {
        QMessageBox *msgBox = new QMessageBox(QMessageBox::Warning, tr("格式错误"), tr("请输入一个5位编号"), QMessageBox::Yes);
        // 将原本显示“Yes”的按钮改为显示“是”
        msgBox->button(QMessageBox::Yes)->setText("好的");
        // 弹出对话框
        msgBox->exec();
    }
    else
    {
        if (!db.isOpen())
        {
            QMessageBox *msgBox = new QMessageBox(QMessageBox::Warning, tr("数据库连接失败"), tr("请保存连接数据库"), QMessageBox::Yes);
            // 将原本显示“Yes”的按钮改为显示“是”
            msgBox->button(QMessageBox::Yes)->setText("好的");
            // 弹出对话框
            msgBox->exec();
        }
        else
        {
            QSqlQuery qsl;
            if (!qsl.exec(QString("INSERT INTO device (dno,device_name,device_sno) VALUES ('%1','%2','%3');").arg(ui->new_no->text()).arg(ui->new_name->text()).arg(ui->new_dno->text())))
            {
                QMessageBox *msgBox = new QMessageBox(QMessageBox::Warning, tr("数据库错误"), tr("写入失败，请检查数据库和连接是否正常"), QMessageBox::Yes);
                // 将原本显示“Yes”的按钮改为显示“是”
                msgBox->button(QMessageBox::Yes)->setText("好的");
                // 弹出对话框
                msgBox->exec();
            }
            else
            {
                QMessageBox *msgBox = new QMessageBox(QMessageBox::Information, tr("成功"), tr("写入成功"), QMessageBox::Yes);
                // 将原本显示“Yes”的按钮改为显示“是”
                msgBox->button(QMessageBox::Yes)->setText("好的");
                // 弹出对话框
                msgBox->exec();
            }
        }
    }
    // 刷新设备列表
    on_update_refresh_clicked();
}

void device_mannagement::on_update_true_clicked()
{
    //更新设备信息
    QSqlQuery qsl;
    if (!db.isOpen())
    {
        QMessageBox *msgBox = new QMessageBox(QMessageBox::Warning, tr("数据库连接失败"), tr("请保存连接数据库"), QMessageBox::Yes);
        // 将原本显示“Yes”的按钮改为显示“是”
        msgBox->button(QMessageBox::Yes)->setText("好的");
        // 弹出对话框
        msgBox->exec();
    }
    else
    {
        //设备信息进行校验是否符合格式
        static QRegularExpression regExp("\\d{5}");
        if (regExp.match(ui->update_dno->text()).hasMatch() == false)
        {
            QMessageBox *msgBox = new QMessageBox(QMessageBox::Warning, tr("格式错误"), tr("请输入一个5位编号"), QMessageBox::Yes);
            // 将原本显示“Yes”的按钮改为显示“是”
            msgBox->button(QMessageBox::Yes)->setText("好的");
            // 弹出对话框
            msgBox->exec();
            return;
        }
        if (!qsl.exec(QString("UPDATE device SET device_name = '%1',device_sno = '%2' WHERE dno = '%3';").arg(ui->update_name->text()).arg(ui->update_dno->text()).arg(ui->update_no->currentText())))
        {
            QMessageBox *msgBox = new QMessageBox(QMessageBox::Warning, tr("数据库错误"), tr("写入失败，请检查数据库和连接是否正常"), QMessageBox::Yes);
            // 将原本显示“Yes”的按钮改为显示“是”
            msgBox->button(QMessageBox::Yes)->setText("好的");
            // 弹出对话框
            msgBox->exec();
        }
        else
        {
            QMessageBox *msgBox = new QMessageBox(QMessageBox::Information, tr("成功"), tr("写入成功"), QMessageBox::Yes);
            // 将原本显示“Yes”的按钮改为显示“是”
            msgBox->button(QMessageBox::Yes)->setText("好的");
            // 弹出对话框
            msgBox->exec();
        }
    }
    // 刷新设备列表
    on_update_refresh_clicked();
}

//单击刷新按钮，重新获取设备列表
void device_mannagement::on_update_refresh_clicked()
{
    //首先清空update_no
    ui->update_no->clear();
    ui->new_name->clear();
    ui->new_dno->clear();
    init_device();
}

void device_mannagement::on_update_no_currentTextChanged(const QString &arg1)
{
    QSqlQuery qsl;
    if(arg1==nullptr) return;
    qsl.exec(QString("SELECT * FROM device WHERE dno = '%1';").arg(arg1));
    qsl.next();
    ui->update_name->setText(qsl.value(1).toString());
    ui->update_dno->setText(qsl.value(2).toString());
}

void device_mannagement::init_device()
{
    // 初始化设备列表
    QSqlQuery qsl;
    if (qsl.exec("SELECT * FROM device;"))
    {
        if (qsl.next())
        {
            do
            {
                ui->update_no->addItem(qsl.value(0).toString());
            } while (qsl.next());
        }
    }
    else
    {
        QMessageBox::warning(this, tr("数据库错误"), tr("无法获取设备列表，请检查数据库连接。"));
    }
    //设备列表初始化，令ui->new_no的编号为当前最大编号+1
    qsl.exec("SELECT MAX(dno) FROM device;");
    qsl.next();
    //新设备编号+1的情况下，保持5位数
    ui->new_no->setText(QString::number(qsl.value(0).toInt() + 1).rightJustified(5, '0'));
}

void device_mannagement::on_del_confirm_clicked()
{
    //确认删除按钮，弹出确认对话框
    QMessageBox *msgBox = new QMessageBox(QMessageBox::Warning, tr("确认删除"), tr("确认删除设备？"), QMessageBox::Yes | QMessageBox::No);
    // 将原本显示“Yes”的按钮改为显示“是”
    msgBox->button(QMessageBox::Yes)->setText("是");
    // 将原本显示“No”的按钮改为显示“否”
    msgBox->button(QMessageBox::No)->setText("否");
    // 弹出对话框
    msgBox->exec();
    // 如果用户点击了是
    if (msgBox->clickedButton() == msgBox->button(QMessageBox::Yes))
    {
        // 删除设备
        QSqlQuery qsl;
        qsl.exec(QString("DELETE FROM device WHERE dno = '%1';").arg(ui->update_no->currentText()));
        // 刷新设备列表
        on_update_refresh_clicked();
    }
}

