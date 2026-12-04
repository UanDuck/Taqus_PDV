module com.orlando.taqus {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.desktop;
    requires com.github.librepdf.openpdf;

    opens com.orlando.taqus to javafx.fxml, javafx.base;
    exports com.orlando.taqus;
}