#include "db_man.h"
#include "ui_db_man.h"
#include "database.h"
#include "QFile"
#include "QMessageBox"
#include "QPushButton"

db_man::db_man(QWidget *parent)
    : QDialog(parent)
    , ui(new Ui::db_man)
{
    ui->setupUi(this);
    setupButton();
}

db_man::~db_man()
{
    delete ui;
}
//初始化（包括按钮、文本框、读取输入输出）
void db_man::setupButton()
{
    //给ButtonBox的按钮文字设置
    ui->buttonBox->button(QDialogButtonBox::Ok)->setText("连接");
    ui->buttonBox->button(QDialogButtonBox::Cancel)->setText("取消");
    // 如果数据库文件不存在，返回false
    QFile reader("databaseinfo.data");
    if (!reader.exists())
    {
        return ;
    }
    reader.open(QIODevice::ReadOnly);
    QString s = reader.readAll();//一次性读取全部文件
    QStringList sp=s.split("\n");
    ui->name_edit->setText(sp[0]);
    ui->host_edit->setText(sp[1]);
    ui->port_edit->setText(sp[2]);
    ui->username_edit->setText(sp[3]);
    ui->password_edit->setText(sp[4]);
}

void db_man::on_buttonBox_accepted()
{
    if(databaseset(ui->name_edit->text(),ui->host_edit->text(),ui->port_edit->text(),ui->username_edit->text(),ui->password_edit->text()))
    {
        // 创建一个question弹出对话框，添加两个按钮：Yes和No
        QMessageBox *msgBox = new QMessageBox(QMessageBox::Question, tr("数据库连接"), tr("数据库已成功连接到%1").arg(ui->host_edit->text()), QMessageBox::Yes );
        // 将原本显示“Yes”的按钮改为显示“是”
        msgBox->button(QMessageBox::Yes)->setText("好的");
        // 弹出对话框
        msgBox->exec();
    }
    else
    {
        // 创建一个question弹出对话框，添加两个按钮：Yes和No
        QMessageBox *msgBox = new QMessageBox(QMessageBox::Question, tr("数据库连接"), tr("数据库连接失败，请检查"), QMessageBox::Yes );
        // 将原本显示“Yes”的按钮改为显示“是”
        msgBox->button(QMessageBox::Yes)->setText("好的");
        // 弹出对话框
        msgBox->exec();
    }
    //保存到本地文件
    QFile saver("databaseinfo.data");
    saver.open(QIODevice::WriteOnly | QIODevice::Truncate);
    QTextStream out(&saver);
    out<<(ui->name_edit->text()+"\n"+ui->host_edit->text()+"\n"+ui->port_edit->text()+"\n"+ui->username_edit->text()+"\n"+ui->password_edit->text());
    saver.close();
}

