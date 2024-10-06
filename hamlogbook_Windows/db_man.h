#ifndef DB_MAN_H
#define DB_MAN_H

#include <QDialog>

namespace Ui {
class db_man;
}

class db_man : public QDialog
{
    Q_OBJECT

public:
    explicit db_man(QWidget *parent = nullptr);
    ~db_man();

private slots:
    void on_buttonBox_accepted();

private:
    Ui::db_man *ui;
    void setupButton();
};

#endif // DB_MAN_H
