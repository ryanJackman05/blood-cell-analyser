package com.setu.bloodcellanalyser;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Slider;
import javafx.scene.control.TabPane;
import javafx.scene.image.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.util.ArrayList;

public class HelloController
{
    PixelDisjointSet pds;
    ArrayList<PixelGroup> groups;
    FileChooser fileChooser = new FileChooser();
    PixelReader pixelReader;
    @FXML
    Pane uploadPane;
    @FXML
    Label uploadLabel, redCellInfo, whiteCellInfo;
    @FXML
    AnchorPane filterPane, scanPane, identifyPane;
    @FXML
    TabPane tabPane;
    @FXML
    Slider brightnessFilter, redThreshold, whiteThreshold, cellSize;
    @FXML
    ImageView imgView, scanView; //img view is unchangeable, can only load new image

    Image filteredImage; // holds saturation-filtered image
    int width,height;
    @FXML
    protected void openNewImage(ActionEvent e)
    {
        fileChooser.setTitle("Open a file");
        fileChooser.setInitialDirectory(new File(System.getProperty("user.home")+ "/Desktop"));
        fileChooser.getExtensionFilters().addAll(new FileChooser.ExtensionFilter("JPEG Image","*.jpg"), new FileChooser.ExtensionFilter("PNG Image", "*.png"));
        Stage stage = (Stage) imgView.getScene().getWindow();
        File selectedFile = fileChooser.showOpenDialog(stage);
        if(selectedFile != null){
            clearRectangles();
            scanPane.setDisable(true);
            identifyPane.setDisable(true);
            // setting image
            Image image = new Image("file:///"+selectedFile.getPath(), 450, 300, false, true);
            imgView.setImage(image);
            width = (int)image.getWidth();
            height = (int)image.getHeight();
            scanView.setImage(image);
            pixelReader = image.getPixelReader();
            uploadLabel.setOpacity(0);
            uploadPane.setOpacity(0);
            filterPane.setDisable(false);
        }
        else{
            System.out.println("No file has been selected");
        }
    }
    @FXML
    void filter() // saturation filter
    {
        pixelReader = imgView.getImage().getPixelReader();
        WritableImage writableImage = new WritableImage(width, height);
        double bF = brightnessFilter.getValue();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int argb = pixelReader.getArgb(x,y);
                Color c = Color.rgb((argb & 0x00FF0000)>>16, (argb & 0x0000FF00)>>8,argb & 0x000000FF);
                if(c.getSaturation() > bF){ // sat: 0-1.0
                    writableImage.getPixelWriter().setArgb(x,y,argb);
                }
                else {
                    writableImage.getPixelWriter().setArgb(x,y,0x00000000);
                }
            }
        }
        filteredImage = writableImage;
        scanView.setImage(writableImage);
        System.out.println("sat: " + bF);
        scanPane.setDisable(false);
    }

    @FXML
    protected void scanColours(ActionEvent e)
    {
        pixelReader = filteredImage.getPixelReader();
        WritableImage writableImage = new WritableImage(width, height);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int argb = pixelReader.getArgb(x,y);
                Color c = Color.rgb((argb & 0x00FF0000)>>16, (argb & 0x0000FF00)>>8,argb & 0x000000FF);
                double hue = c.getHue(); // 0-360

                if((hue < 0 + redThreshold.getValue() || hue > 360 - redThreshold.getValue()) && argb>>24 !=0){
                    writableImage.getPixelWriter().setArgb(x,y,0xFFFF0000);
                }
                if ((hue < 270 + whiteThreshold.getValue() && hue > 270 - whiteThreshold.getValue())){
                    writableImage.getPixelWriter().setArgb(x,y,0xFFFF00FF);
                }
            }
        }
        scanView.setImage(writableImage);
        identifyPane.setDisable(false);
    }

    @FXML
    void identify() // identify cells and groups
    {
        pixelReader = scanView.getImage().getPixelReader();
        pds = new PixelDisjointSet(width*height);
        groups = new ArrayList<PixelGroup>();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                // position in parents array = y*width + x
                // identify colour
                int argb = pixelReader.getArgb(x,y);
                if(argb != 0x00000000){
                    // union adjacent (right or down) and matching pixels (make parent same)
                    pixelNeighbourSearch(x,y,argb);
                }
                else pds.parents[y*width + x] = -1;
                /*byte type;
                switch (argb){
                    case 0xFFFF0000: // if red
                        type = 1;
                        reds++;
                        break;
                    case 0xFFFF00FF: // if purple
                        type = 2;
                        break;
                    default:
                        type = 0;*/
            }
        }
        fillGroups();
    }
    void pixelNeighbourSearch(int x, int y, int argb)
    {
        if(x != width-1) // if not last column
            if(pixelReader.getArgb(x+1,y) == argb)
                pds.Union(y*width + x, y*width + x+1);

        if(y != height-1) // if not last row
            if(pixelReader.getArgb(x,y+1) == argb)
                pds.Union(y*width + x, (y+1)*width + x);
    }
    void fillGroups()
    {
        clearRectangles();
        int p = 0;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if(pds.parents[p] != -1){ // if not white/empty
                    int argb = pixelReader.getArgb(x,y);
                    if(findGroupByRoot(pds.getRoot(p)) == null) // if group exists for root
                    {
                        groups.add(new PixelGroup(pds.getRoot(p), argb, width, height));// make new group with root
                    }
                    //System.out.println((findGroupByRoot(pds.getRoot(p)) != null ? "Group was found" : "No group for") + " root: "+pds.getRoot(p));
                    findGroupByRoot(pds.getRoot(p)).add(x,y,argb);// add
                }
                p++;
                System.out.print(pds.getRoot(y*width + x)+
                        ((y*width + x+1)% width == 0 ? "\n" : " ")); // printing out the pixel disjoint set as numbers in console
            }
        }

        filterGroups(); // Remove small groups

        int redCellCount = 0, redGroupCount = 0, whiteCellCount = 0;
        int rectID = 1;
        for (int i = 0; i < groups.size(); i++) { // Add Rectangles
            PixelGroup g = groups.get(i);
            g.countCells((int)cellSize.getValue()); // set cellCount by pixels
            if(g.cellCount == 0) continue; // cancel drawing group if no full cells found

            Rectangle r = new Rectangle(g.LBound + scanView.getLayoutX(), g.UBound + scanView.getLayoutY(), g.RBound-g.LBound, g.DBound-g.UBound);
            Label l = new Label(""+rectID);
            rectID++;
            l.setFont(Font.font ("System", 8));
            r.setFill(Paint.valueOf("0x00000000"));

            if(g.color == 0xFFFF0000){
                redCellCount += g.cellCount;
                if(g.cellCount > 1){
                    r.setStroke(Paint.valueOf("Green")); // group
                    redGroupCount++;
                }
                else{
                    r.setStroke(Paint.valueOf("Blue")); // single
                }
            }
            else if(g.color == 0xFFFF00FF) {
                whiteCellCount++;
                r.setStroke(Paint.valueOf("Red"));
            }
            ((AnchorPane) scanView.getParent()).getChildren().add(r);
            ((AnchorPane) scanView.getParent()).getChildren().add(l);

            l.setLayoutX(r.getX());
            l.setLayoutY(r.getY());
        }
        redCellInfo.setText("Red Cell Count: "+redCellCount + "\nRed Group Count: "+redGroupCount);
        whiteCellInfo.setText("White Cell Count: " + whiteCellCount);

    }
    void filterGroups() // eliminate groups below a certain pixel count
    {
        for (int i = 0; i < groups.size(); i++) {
            if(groups.get(i).pixelCount < cellSize.getValue()){
                groups.remove(i);
            }
        }
    }
    void clearRectangles()
    {
        System.out.println("Clearing Objects");
        ((AnchorPane) scanView.getParent()).getChildren().removeIf(c -> c instanceof Rectangle);
        ((AnchorPane) scanView.getParent()).getChildren().removeIf(c -> c instanceof Label);
    }
    @FXML
    void reset()
    {
        clearRectangles();
        scanView.setImage(imgView.getImage());
        if(scanView.getImage() == null)
            filterPane.setDisable(true);
        scanPane.setDisable(true);
        identifyPane.setDisable(true);
        redCellInfo.setText("");
        whiteCellInfo.setText("");
    }

    /// utils
    PixelGroup findGroupByRoot(int root)
    {
        for (PixelGroup group : groups) {
            if(group.root == root)
                return group;
        }
        return null;
    }
}
