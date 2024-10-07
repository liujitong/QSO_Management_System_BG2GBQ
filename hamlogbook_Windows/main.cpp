#include "mainwindow.h"

#include <QApplication>


int main(int argc, char *argv[])
{
    QApplication *a= new QApplication(argc, argv);
    MainWindow *w=new MainWindow;
    QApplication::setWindowIcon(QIcon(":/res/anti.ico"));
    QApplication::addLibraryPath("./plugins");
    w->show();
    return a->exec();
}
