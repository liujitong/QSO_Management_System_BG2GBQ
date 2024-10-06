#ifndef QSL_MANNAGEMENT_H
#define QSL_MANNAGEMENT_H

#include <QWidget>

namespace Ui {
class qsl_mannagement;
}

class qsl_mannagement : public QWidget
{
    Q_OBJECT

public:
    explicit qsl_mannagement(QWidget *parent = nullptr);
    ~qsl_mannagement();

private:
    Ui::qsl_mannagement *ui;
};

#endif // QSL_MANNAGEMENT_H
