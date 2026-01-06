module com.stockmanagement {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires com.zaxxer.hikari;
    requires org.slf4j;

    opens com.stockmanagement to javafx.fxml;
    opens com.stockmanagement.controller to javafx.fxml;
    opens com.stockmanagement.model to javafx.base;

    exports com.stockmanagement;
    exports com.stockmanagement.controller;
    exports com.stockmanagement.model;
    exports com.stockmanagement.service;
    exports com.stockmanagement.dao;
    exports com.stockmanagement.exception;
}
