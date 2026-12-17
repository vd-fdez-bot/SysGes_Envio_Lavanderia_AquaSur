module duoc.cl.aquasur {

    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens duoc.cl.aquasur to javafx.fxml;
    opens duoc.cl.aquasur.Controller to javafx.fxml;
    opens duoc.cl.aquasur.model to javafx.base;

    exports duoc.cl.aquasur;
}