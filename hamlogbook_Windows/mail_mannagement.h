#ifndef MAIL_MANNAGEMENT_H
#define MAIL_MANNAGEMENT_H

#include <QDialog>

namespace Ui {
class mail_mannagement;
}

class mail_mannagement : public QDialog
{
    Q_OBJECT

public:
    explicit mail_mannagement(QWidget *parent = nullptr);
    ~mail_mannagement();

private slots:
    void on_tableWidget_cellClicked(int row, int column);

    void on_confirm_but_clicked();

    void on_refresh_but_clicked();

    void on_sel_mail_currentTextChanged(const QString &arg1);

    void on_clear_but_clicked();

private:
    Ui::mail_mannagement *ui;
    void init_datatable();
    void init_button();
};

#endif // MAIL_MANNAGEMENT_H
