module kg.ecla.astra {
    requires javafx.controls;
    requires org.fxmisc.richtext;
    requires org.fxmisc.flowless;
    requires org.fxmisc.undo;
    requires reactfx;
    requires wellbehavedfx;
    requires javafx.fxml;
    requires java.sql;
    requires java.desktop;
    requires jakarta.mail;
    requires org.eclipse.angus.mail;
    requires com.sun.jna.platform;
    requires org.xerial.sqlitejdbc;
    exports kg.ecla.astra;
    opens kg.ecla.astra.controller to javafx.fxml;
    opens kg.ecla.astra.model to javafx.base;
}
