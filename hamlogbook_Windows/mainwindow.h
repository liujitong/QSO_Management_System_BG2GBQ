#ifndef MAINWINDOW_H
#define MAINWINDOW_H

#include <QMainWindow>

QT_BEGIN_NAMESPACE
namespace Ui {
class MainWindow;
}
QT_END_NAMESPACE

class MainWindow : public QMainWindow
{
    Q_OBJECT

public:
    MainWindow(QWidget *parent = nullptr);
    ~MainWindow();
private slots:
    void open_freq_mannagement();
    void open_qsl_mannagement();
    void open_device_mannagement();
    void open_datebase_mannagement();
    void open_add_new_log();
    void open_send_mannagement();
    void read_adi_sat();

    void on_tableWidget_cellClicked(int row, int column);

    void on_clear_select_condition_clicked();

    void on_select_grid_currentTextChanged(const QString &arg1);

    void on_select_device_currentTextChanged(const QString &arg1);

    void on_rd_qsl_not_send_clicked(bool checked);

    void on_rd_qsl_has_sent_clicked(bool checked);

    void on_rd_self_not_receive_clicked(bool checked);

    void on_rd_qsl_has_receive_clicked(bool checked);

    void on_rd_qsl_no_card_clicked(bool checked);

    void on_rd_self_has_receive_clicked(bool checked);

    void on_select_freq_currentTextChanged(const QString &arg1);

    void on_refresh_but_clicked();

    void on_select_qsl_card_currentTextChanged(const QString &arg1);

    void on_confirm_time_condition_clicked();

    void on_clear_time_condition_clicked();



    void open_receive_mannagement();
    void open_card_mannagement();
    void on_del_button_clicked();

    void on_Export_excel_clicked();

    void on_rd_before_self_recieve_clicked(bool checked);

    void on_rd_before_qsl_has_sent_clicked();

private:
    Ui::MainWindow *ui;
    void init_datebase();
    void init_button();
    void init_table();
    //设置带条件的查询，分别设置grid,device,time,freq,QSL_card_send，QSL_card_receive的条件
    void set_select_condition_database();
    
    

};
#endif // MAINWINDOW_H
