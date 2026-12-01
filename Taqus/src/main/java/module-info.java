module com.orlando.taqus {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.orlando.taqus to javafx.fxml;
    exports com.orlando.taqus;
}
