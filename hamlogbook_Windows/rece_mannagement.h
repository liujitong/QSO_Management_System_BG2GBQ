#ifndef RECE_MANNAGEMENT_H
#define RECE_MANNAGEMENT_H

#include <QDialog>

namespace Ui {
class rece_mannagement;
}

class rece_mannagement : public QDialog
{
    Q_OBJECT

public:
    explicit rece_mannagement(QWidget *parent = nullptr);
    ~rece_mannagement();

private slots:
    void on_confirm_but_clicked();

    void on_refresh_but_clicked();

    void on_tableWidget_cellClicked(int row, int column);

private:
    Ui::rece_mannagement *ui;
    void init_datatable();
    void receive_all_other_qsl(QString);
};

#endif // RECE_MANNAGEMENT_H
