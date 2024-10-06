#ifndef DATABASE_H
#define DATABASE_H
#include <QtSql/QSqlDatabase>
#include <QtSql/QSqlQuery>
#include <QtSql/QSqlRecord>
#include <QtSql/QSqlError>
#include <QString>
extern QSqlDatabase db;
class database
{
public:
    database();
};
bool databaseset(QString name,QString host,QString port,QString username,QString password);
bool database_connect_file();
bool check_connect();
#endif // DATABASE_H
