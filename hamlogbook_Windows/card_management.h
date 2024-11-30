#ifndef CARD_MANAGEMENT_H
#define CARD_MANAGEMENT_H

#include <QDialog>

namespace Ui {
class card_management;
}

class card_management : public QDialog
{
    Q_OBJECT

public:
    explicit card_management(QWidget *parent = nullptr);
    ~card_management();

private slots:
    void on_tableWidget_cellPressed(int row, int column);

    void on_refresh_clicked();

    void on_No_need_Card_clicked();

    void on_serach_card_condition_send_clicked();

    void on_serach_card_condition_rec_clicked();

private:
    Ui::card_management *ui;
    void init_table();
};

#endif // CARD_MANAGEMENT_H
