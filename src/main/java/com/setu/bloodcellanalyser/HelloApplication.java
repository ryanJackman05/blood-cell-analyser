package com.setu.bloodcellanalyser;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application
{
    @Override
    public void start(Stage stage) throws IOException
    {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 600, 400);
        stage.setTitle("Hello!");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args)
    {
        launch();
    }
}

//Indicative Marking Scheme
/////////////////////////////////////////////////////////
//done• Blood sample image file selection and display = 5%
//done• Tricolour image conversion and display = 10%
//done• Union-find implementation = 10%
//done• Onscreen identification of all blood cells/clusters (using rectangles) = 10%
//done• Distinguishing red and white blood cells (using coloured rectangles) = 10%
//done• Sequential onscreen blood cell/cluster numbering = 7%
//done• Estimating/counting of total blood cells/clusters in overall image = 8%
//todo• Estimating/counting of red blood cells within individual clusters = 5%
//done• Estimating/counting of white blood cells = 5%
//done• Image noise reduction and outlier management = 10%
//done• JavaFX GUI = 5%
//todo• JUnit Testing = 5%
//todo• JMH Benchmarking of key methods = 5%
//done• General (overall completeness, structure, commenting, logic, etc.) = 5%