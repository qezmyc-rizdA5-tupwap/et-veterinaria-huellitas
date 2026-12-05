module cl.duoc.huellitas {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.huellitas to javafx.fxml;
    opens cl.duoc.huellitas.controller to javafx.fxml;
    opens cl.duoc.huellitas.model to javafx.base, javafx.fxml;

    exports cl.duoc.huellitas;
}