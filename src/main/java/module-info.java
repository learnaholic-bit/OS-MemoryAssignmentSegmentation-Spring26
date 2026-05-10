module org.project.memoryassignmentsegmentation {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;

    opens org.project.memoryassignmentsegmentation to javafx.fxml;
    opens org.project.memoryassignmentsegmentation.ui to javafx.fxml;
    exports org.project.memoryassignmentsegmentation;
    exports org.project.memoryassignmentsegmentation.ui;
}