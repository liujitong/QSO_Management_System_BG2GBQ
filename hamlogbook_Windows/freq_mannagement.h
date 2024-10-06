#ifndef FREQ_MANNAGEMENT_H
#define FREQ_MANNAGEMENT_H

#include <QWidget>

namespace Ui {
class freq_mannagement;
}

class freq_mannagement : public QWidget
{
    Q_OBJECT

public:
    explicit freq_mannagement(QWidget *parent = nullptr);
    ~freq_mannagement();

private slots:
    void on_new_confirm_clicked();

    void on_edit_name_currentTextChanged(const QString &arg1);

    void on_edit_confirm_clicked();

    void on_refresh_clicked();

    void on_del_confirm_clicked();

private:
    Ui::freq_mannagement *ui;
    void init_freq();
};

#endif // FREQ_MANNAGEMENT_H
