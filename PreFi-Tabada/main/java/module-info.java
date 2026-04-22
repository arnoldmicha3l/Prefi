module com.csit228.csit228_prefinal {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.csit228.csit228_prefinal to javafx.fxml;
    opens com.csit228.csit228_prefinal.data to javafx.base;

    exports com.csit228.csit228_prefinal;
    exports com.csit228.csit228_prefinal.data;
}