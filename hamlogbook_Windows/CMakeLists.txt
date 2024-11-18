cmake_minimum_required(VERSION 3.5)

project(hamlogbook_Windows VERSION 0.1 LANGUAGES CXX)

set(CMAKE_AUTOUIC ON)
set(CMAKE_AUTOMOC ON)
set(CMAKE_AUTORCC ON)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

find_package(QT NAMES Qt6 Qt5 REQUIRED COMPONENTS Widgets Sql)
find_package(Qt${QT_VERSION_MAJOR} REQUIRED COMPONENTS Widgets Sql)
find_package(Qt6 COMPONENTS Network REQUIRED)
find_package(Qt6AxContainer REQUIRED)

set(PROJECT_SOURCES
        main.cpp
        mainwindow.cpp
        mainwindow.h
        mainwindow.ui        
        logo.rc

)

if(${QT_VERSION_MAJOR} GREATER_EQUAL 6)
    qt_add_executable(hamlogbook_Windows
        MANUAL_FINALIZATION
        ${PROJECT_SOURCES}
        database.h database.cpp
        freq_mannagement.h freq_mannagement.cpp freq_mannagement.ui
        qsl_mannagement.h qsl_mannagement.cpp qsl_mannagement.ui
        device_mannagement.h device_mannagement.cpp device_mannagement.ui
        db_man.h db_man.cpp db_man.ui
        add_new_log.h add_new_log.cpp add_new_log.ui
        mail_mannagement.h mail_mannagement.cpp mail_mannagement.ui
        res.qrc
        rece_mannagement.h rece_mannagement.cpp rece_mannagement.ui
        card_management.h card_management.cpp card_management.ui
    )
# Define target properties for Android with Qt 6 as:
#    set_property(TARGET hamlogbook_Windows APPEND PROPERTY QT_ANDROID_PACKAGE_SOURCE_DIR
#                 ${CMAKE_CURRENT_SOURCE_DIR}/android)
# For more information, see https://doc.qt.io/qt-6/qt-add-executable.html#target-creation
else()
    if(ANDROID)
        add_library(hamlogbook_Windows SHARED
            ${PROJECT_SOURCES}
        )
# Define properties for Android with Qt 5 after find_package() calls as:
#    set(ANDROID_PACKAGE_SOURCE_DIR "${CMAKE_CURRENT_SOURCE_DIR}/android")
    else()
        add_executable(hamlogbook_Windows
            ${PROJECT_SOURCES}
        )
    endif()
endif()

target_link_libraries(hamlogbook_Windows PRIVATE Qt${QT_VERSION_MAJOR}::Widgets)
target_link_libraries(hamlogbook_Windows PRIVATE Qt${QT_VERSION_MAJOR}::Sql)
target_link_libraries(hamlogbook_Windows PRIVATE Qt${QT_VERSION_MAJOR}::Network)
target_link_libraries(hamlogbook_Windows PRIVATE Qt${QT_VERSION_MAJOR}::AxContainer)



# Qt for iOS sets MACOSX_BUNDLE_GUI_IDENTIFIER automatically since Qt 6.1.
# If you are developing for iOS or macOS you should consider setting an
# explicit, fixed bundle identifier manually though.
if(${QT_VERSION} VERSION_LESS 6.1.0)
  set(BUNDLE_ID_OPTION MACOSX_BUNDLE_GUI_IDENTIFIER com.example.hamlogbook_Windows)
endif()
set_target_properties(hamlogbook_Windows PROPERTIES
    ${BUNDLE_ID_OPTION}
    MACOSX_BUNDLE_BUNDLE_VERSION ${PROJECT_VERSION}
    MACOSX_BUNDLE_SHORT_VERSION_STRING ${PROJECT_VERSION_MAJOR}.${PROJECT_VERSION_MINOR}
    MACOSX_BUNDLE TRUE
    WIN32_EXECUTABLE TRUE
)

include(GNUInstallDirs)
install(TARGETS hamlogbook_Windows
    BUNDLE DESTINATION .
    LIBRARY DESTINATION ${CMAKE_INSTALL_LIBDIR}
    RUNTIME DESTINATION ${CMAKE_INSTALL_BINDIR}
)

if(QT_VERSION_MAJOR EQUAL 6)
    qt_finalize_executable(hamlogbook_Windows)
endif()
