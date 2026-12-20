module kg.ecla.astra {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.xerial.sqlitejdbc;
    exports kg.ecla.astra;
    opens kg.ecla.astra.controller to javafx.fxml;
    opens kg.ecla.astra.model to javafx.base;
}
