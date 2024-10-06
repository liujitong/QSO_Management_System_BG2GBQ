#include "qsl_mannagement.h"
#include "ui_qsl_mannagement.h"

qsl_mannagement::qsl_mannagement(QWidget *parent)
    : QWidget(parent)
    , ui(new Ui::qsl_mannagement)
{
    ui->setupUi(this);
}

qsl_mannagement::~qsl_mannagement()
{
    delete ui;
}
