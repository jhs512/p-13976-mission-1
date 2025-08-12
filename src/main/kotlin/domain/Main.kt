package com.domain

import appController.AppController
import global.init.InitData


fun main() {
    val appController = AppController();
    val initData = InitData();

    println("== 명언 앱 ==")
    initData.initFactory();

    appController.run()
}
