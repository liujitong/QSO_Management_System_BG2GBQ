#ifndef ADD_NEW_LOG_H
#define ADD_NEW_LOG_H

#include <QDialog>

namespace Ui {
class add_new_log;
}

class add_new_log : public QDialog
{
    Q_OBJECT

public:
    explicit add_new_log(QWidget *parent = nullptr);
    ~add_new_log();

private slots:
    void on_freq_sel_currentTextChanged(const QString &arg1);

    void on_confirm_button_clicked();

    void on_del_button_clicked();


private:
    Ui::add_new_log *ui;
    void init_button();
};

#endif // ADD_NEW_LOG_H
