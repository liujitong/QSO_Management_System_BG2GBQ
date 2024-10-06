#ifndef DEVICE_MANNAGEMENT_H
#define DEVICE_MANNAGEMENT_H

#include <QWidget>

namespace Ui {
class device_mannagement;
}

class device_mannagement : public QWidget
{
    Q_OBJECT

public:
    explicit device_mannagement(QWidget *parent = nullptr);
    ~device_mannagement();

private slots:
    void on_new_true_clicked();

    void on_update_true_clicked();

    void on_update_refresh_clicked();

    void on_update_no_currentTextChanged(const QString &arg1);

    void init_device();

    void on_del_confirm_clicked();

private:
    Ui::device_mannagement *ui;
};

#endif // DEVICE_MANNAGEMENT_H
