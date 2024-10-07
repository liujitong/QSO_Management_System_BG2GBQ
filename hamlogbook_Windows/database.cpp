#include "database.h"
#include <QSqlDatabase>
#include <QFile>
#include <QMessageBox>
QSqlDatabase db = QSqlDatabase::addDatabase("QMYSQL");
database::database() {}

bool databaseset(QString name, QString host, QString port, QString username, QString password)
{
    db.setHostName(host);
    db.setDatabaseName(name);
    db.setPort(port.toInt());
    db.setUserName(username);
    db.setPassword(password);
    // 尝试连接数据库
    if(!db.open())
    {
        //弹窗输出错误信息
        QMessageBox::warning(nullptr, "错误", "数据库连接失败，请检查数据库连接。"+db.lastError().text());
        return false;
    }
    return true;
}

// 连接数据库
bool database_connect_file()
{
    // 如果数据库文件不存在，返回false
    QFile reader("databaseinfo.data");
    if (!reader.exists())
    {
        return false;
    }
    // 获取数据库信息
    reader.open(QIODevice::ReadOnly);
    QString s = reader.readAll(); // 一次性读取全部文件
    QStringList sp = s.split("\n");
    // 连接数据库
    return databaseset(sp[0], sp[1], sp[2], sp[3], sp[4]);
}

bool check_connect()
{
    // 检查数据库是否连接
    if (db.isValid())
    {
        return true;
    }
    else
    {
        // 尝试重新连接数据库
        if (!database_connect_file())
        {
            QMessageBox::warning(nullptr, "错误", "数据库连接失败，请检查数据库连接。");
            return false;
        }
        else
        {
            return true;
        }
    }
}
