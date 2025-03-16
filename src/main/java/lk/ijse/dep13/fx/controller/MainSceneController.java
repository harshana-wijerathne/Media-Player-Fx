package lk.ijse.dep13.fx.controller;

import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.util.Locale;

public class MainSceneController {
    public MediaView mdPreview;
    public ImageView btnClose;
    public ImageView btnPlay;
    public ImageView btnSetting;
    public ImageView btnStop;
    public ImageView btnVolum;
    public HBox hbxControllers;
    public AnchorPane rootController;
    public Slider sldrPlay;
    public AnchorPane root;
    public Label lblCurrentTime;
    public Label lblTotalTime;
    public Slider sldrVolume;
    public HBox hbxSound;
    public ImageView btnMaximize;
    public Label rootClose;
    public AnchorPane rootTitle;
    public Label lblVolume;
    public AnchorPane containerLogo;
    public Label lblOpenFiles;
    MediaPlayer mediaPlayer;
    boolean playing=false;
    boolean muted=false;
    Media media=null;
    public void initialize() {



    }

    public void btnPlayOnMouseClicked(MouseEvent mouseEvent) {
        if(media ==null){
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Open Video File");
            fileChooser.setInitialDirectory(new File("/home/harshana/Downloads/DEP Videos"));
            fileChooser.setSelectedExtensionFilter(new FileChooser.ExtensionFilter("Mp4", "*.mp4"));
            fileChooser.setSelectedExtensionFilter(new FileChooser.ExtensionFilter("mkv", "*.mkv"));
            File file = fileChooser.showOpenDialog(rootController.getScene().getWindow());
            //String file = "/home/harshana/Downloads/DEP Videos/1.mp4"

            if(file!=null){
                media = new Media(file.toURI().toString());
                mediaPlayer = new MediaPlayer(media);
                mdPreview.setMediaPlayer(mediaPlayer);
                mediaPlayer.play();
                playing=true;
                btnPlay.setImage(new Image("/img/pause.png"));
                currentTimeMethod();
                rootController.setVisible(false);
                sldrVolume.setMax(1.0);
                sldrVolume.setMin(0);
                sldrVolume.valueProperty().addListener((observable, oldValue, newValue) -> {
                    mediaPlayer.setVolume(newValue.doubleValue());  // Set volume based on slider value
                });

            }
            containerLogo.setVisible(false);

        }else{
            if(playing){
                btnPlay.setImage(new Image("/img/play.png"));
                mediaPlayer.pause();
                playing=false;
            }else{
                currentTimeMethod();
                mdPreview.setVisible(true);
                mediaPlayer.play();
                btnPlay.setImage(new Image("/img/pause.png"));
                playing=true;
            }
        }
        root.setOnDragOver(event -> {
            if (event.getGestureSource() != root && event.getDragboard().hasFiles()) {
                event.acceptTransferModes(TransferMode.COPY_OR_MOVE);
            }
            event.consume();
        });

        root.setOnDragDropped(event -> {
            Dragboard db = event.getDragboard();
            boolean success = false;
            if (db.hasFiles()) {
                File file = db.getFiles().get(0); // Get the first file if multiple are dropped
                if (file.getName().endsWith(".mp4") || file.getName().endsWith(".mkv")) {
                    playVideo(file); // Call your method to play the video
                    success = true;
                }
            }
            event.setDropCompleted(success);
            event.consume();
        });
    }
    double x;
    double y;
    public void rootOnMousePressed(MouseEvent mouseEvent) {
        x = mouseEvent.getSceneX();
        y = mouseEvent.getSceneY();
    }

    public void rootOnMouseDragged(MouseEvent mouseEvent) {
        Stage stage = (Stage) root.getScene().getWindow();
        stage.setX(mouseEvent.getScreenX() - x);
        stage.setY(mouseEvent.getScreenY() - y);
    }


    public void btnCloseOnMouseClicked(MouseEvent mouseEvent) {
        btnClose.requestFocus();
        Stage stage = (Stage) root.getScene().getWindow();
        stage.close();
    }

    public void btnStopOnMouseClicked(MouseEvent mouseEvent) {
        mediaPlayer.stop();
        btnPlay.setImage(new Image("/img/play.png"));
        playing=false;
        mdPreview.setVisible(false);
    }

    public void btnVolumOnMouseClicked(MouseEvent mouseEvent) {
        isMute();
    }

    public void currentTimeMethod(){
        mediaPlayer.totalDurationProperty().addListener((observable, oldValue, newValue) -> {
            int hours = (int) newValue.toHours();
            int minutes = (int) (newValue.toMinutes() % 60);
            int seconds = (int) (newValue.toSeconds() % 60);
            lblTotalTime.setText("%02d:%02d:%02d".formatted(hours, minutes, seconds));
            sldrPlay.setMax((int)newValue.toSeconds());
        });
        mediaPlayer.currentTimeProperty().addListener((observable, oldValue, newValue) -> {
            int hours = (int) newValue.toHours();
            int minutes = (int) (newValue.toMinutes() % 60);
            int seconds = (int) (newValue.toSeconds() % 60);
            lblCurrentTime.setText("%02d:%02d:%02d".formatted(hours, minutes, seconds));
            sldrPlay.setValue(newValue.toSeconds());

        });
        sldrPlay.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (sldrPlay.isValueChanging()) { // User is dragging the slider
                mediaPlayer.seek(Duration.seconds(newValue.doubleValue()));
            }
        });
    }

    public void rootOnMouseMoved(MouseEvent mouseEvent) {
        if(media !=null){
            if(mouseEvent.getSceneY()> root.getPrefHeight()-70){
                rootController.setVisible(true);
                sldrPlay.setVisible(true);
            }else {
                rootController.setVisible(false);
                sldrPlay.setVisible(false);
            }
            if(mouseEvent.getSceneY()<50){
                rootTitle.setVisible(true);
            }else rootTitle.setVisible(false);

        }
    }

    public void mdPreviewOnMouseMoved(MouseEvent mouseEvent) {

    }
    public void hbxSoundOnMouseEntered(MouseEvent mouseEvent) {
        sldrVolume.setVisible(true);
    }

    public void hbxSoundOnMouseExited(MouseEvent mouseEvent) {
        sldrVolume.setVisible(false);
    }

    public void btnMaximizeOnMouseClicked(MouseEvent mouseEvent) {
        Stage stage = (Stage) root.getScene().getWindow();
        stage.setFullScreen(true);
        stage.widthProperty().addListener((obs, oldVal, newVal) -> {
            mdPreview.setFitWidth((double) newVal);
        });
        stage.heightProperty().addListener((obs, oldVal, newVal) -> {
            mdPreview.setFitHeight((double) newVal);
        });
    }

    public void mdPreviewOnKeyPressed(KeyEvent keyEvent) {
        mdPreview.requestFocus();
        if(keyEvent.getCode()== KeyCode.M){
            isMute();
        }
        if(keyEvent.getCode()== KeyCode.RIGHT){
            mediaPlayer.seek(Duration.seconds(sldrPlay.getValue()+10));
        }
        if(keyEvent.getCode()== KeyCode.LEFT){
            mediaPlayer.seek(Duration.seconds(sldrPlay.getValue()-10));
        }
        if(keyEvent.getCode()== KeyCode.UP){
            sldrVolume.requestFocus();
            double volume = sldrVolume.getValue()+0.05;
            sldrVolume.setValue(volume);
            lblVolume.setText("%.0f".formatted((volume<0.95?volume:1)*100));
        }
        if(keyEvent.getCode()== KeyCode.DOWN){
            double volume = sldrVolume.getValue()-0.05;
            sldrVolume.setValue(volume);
            lblVolume.setText("%.0f".formatted((volume>0.05?volume:0)*100));
        }
    }

    public void isMute(){
        if(muted){
            btnVolum.setImage(new Image("/img/sound.png"));
            muted=false;
            mediaPlayer.setMute(false);
        }else{
            btnVolum.setImage(new Image("/img/mute.png"));
            muted=true;
            mediaPlayer.setMute(true);
        }
    }

    public void rootOnDragDropped(DragEvent event) {

    }
    private void playVideo(File file) {
        if (media != null) {
            mediaPlayer.stop();
        }
        media = new Media(file.toURI().toString());
        mediaPlayer = new MediaPlayer(media);
        mdPreview.setMediaPlayer(mediaPlayer);
        mediaPlayer.play();
    }

    public void lblOpenFilesOnMouseClicked(MouseEvent mouseEvent) {
        if(media ==null) {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Open Video File");
            fileChooser.setInitialDirectory(new File("/home/harshana/Downloads/DEP Videos"));
            fileChooser.setSelectedExtensionFilter(new FileChooser.ExtensionFilter("Mp4", "*.mp4"));
            fileChooser.setSelectedExtensionFilter(new FileChooser.ExtensionFilter("mkv", "*.mkv"));
            File file = fileChooser.showOpenDialog(rootController.getScene().getWindow());
            //String file = "/home/harshana/Downloads/DEP Videos/1.mp4"

            if (file != null) {
                media = new Media(file.toURI().toString());
                mediaPlayer = new MediaPlayer(media);
                mdPreview.setMediaPlayer(mediaPlayer);
                mediaPlayer.play();
                playing = true;
                btnPlay.setImage(new Image("/img/pause.png"));
                currentTimeMethod();
                rootController.setVisible(false);
                sldrVolume.setMax(1.0);
                sldrVolume.setMin(0);
                sldrVolume.valueProperty().addListener((observable, oldValue, newValue) -> {
                    mediaPlayer.setVolume(newValue.doubleValue());  // Set volume based on slider value
                });

            }
            containerLogo.setVisible(false);
        }
    }

    public void lblOpenFilesOnMouseEntered(MouseEvent mouseEvent) {
        lblOpenFiles.setUnderline(true);
    }

    public void lblOpenFilesOnMouseExited(MouseEvent mouseEvent) {
        lblOpenFiles.setUnderline(false);
    }
}
