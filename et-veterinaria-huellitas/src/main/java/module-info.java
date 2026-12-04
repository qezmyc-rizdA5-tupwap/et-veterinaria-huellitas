module cl.duoc.huellitas {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens cl.duoc.huellitas to javafx.fxml;
    exports cl.duoc.huellitas;
}