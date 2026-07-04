module com.jyotish {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.jyotish to javafx.fxml;
    opens com.jyotish.engine to javafx.fxml;
    opens com.jyotish.db to javafx.fxml;
    opens com.jyotish.ui to javafx.fxml;

    exports com.jyotish;
    exports com.jyotish.engine;
    exports com.jyotish.db;
    exports com.jyotish.ui;
}
