module com.setu.bloodcellanalyser {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.setu.bloodcellanalyser to javafx.fxml;
    exports com.setu.bloodcellanalyser;
}