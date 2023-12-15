/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.mycompany.javafxapplication1;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Optional;
import javafx.scene.Group;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.paint.Color;
import javafx.application.Platform;

/**
 * FXML Controller class
 *
 * @author ntu-user
 */
public class ConsoleController implements Initializable {

    /**
     * Initializes the controller class.
     */
    
    @FXML
    private Button executeButton;

    @FXML
    private Button homeButton;

    @FXML
    private TextField inputTextField;

    @FXML
    private TextArea outputTextArea;
    
    @FXML
    private void executeCommand(ActionEvent event) {
        String command = inputTextField.getText();
        String [] cmd= command.split(" ");
        String firstPartOfCommand = extractFirstWord(command);
        
        if (!isValidCommand(firstPartOfCommand)) { // if statement that passes the input to isValidCOmmand function to check if the input starts with a valid command
            this.dialogue("Syntax error in entered command");
        }
        else {
            try {
            var processBuilder = new ProcessBuilder();
            
            if (command.startsWith("nano")) { // for nano run terminator -e nano 
               String fullcmd="terminator -e "+command;
               String [] cmdTmp= fullcmd.split(" ");
                       
                processBuilder.command(cmdTmp);
            } else {
                processBuilder.command(cmd);
            }
            
            var process = processBuilder.start();
            
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
            
            Platform.runLater(() -> outputTextArea.appendText("Output:\n"));
            String line;

            while ((line = reader.readLine()) != null) {
                final String outputLine = line;
                Platform.runLater(() -> outputTextArea.appendText(outputLine + "\n"));
            }

            while ((line = errorReader.readLine()) != null) {
                final String errorLine = line;
                Platform.runLater(() -> outputTextArea.appendText(errorLine + "\n"));
            }

            int exitCode = process.waitFor();
            Platform.runLater(() -> outputTextArea.appendText("Command exited with code: " + exitCode + "\n")); 
            Platform.runLater(() -> outputTextArea.appendText("\n")); 

        } catch (IOException | InterruptedException e) {
            Platform.runLater(() -> outputTextArea.appendText("An error occurred while executing the command: " + e.getMessage() + "\n")); 
        }
        
                
        }
       
    }
        
    
    @FXML
    private void returnHome(ActionEvent event) {
        Stage secondaryStage = new Stage();
        Stage primaryStage = (Stage) homeButton.getScene().getWindow();
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(getClass().getResource("primary.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root, 640, 480);
            secondaryStage.setScene(scene);
            secondaryStage.setTitle("Console Emulator");
            secondaryStage.show();
            primaryStage.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private boolean dialogue(String headerMsg) {
        Stage secondaryStage = new Stage();
        Group root = new Group();
        Scene scene = new Scene(root, 300, 300, Color.DARKGRAY);

        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle("Error");
        alert.setHeaderText(headerMsg);

        Optional<ButtonType> result = alert.showAndWait();
        if (result.get() == ButtonType.OK) {
            return true;
        } else {
            return false;
        }
    }

    private static boolean isValidCommand(String command) { // function to check if the input starts with a valid command
        String[] validCommands = {"mv", "cp", "ls", "mkdir", "ps", "whoami", "tree", "nano", "exit"}; // string array of all the valid commands
        for (String validCommand : validCommands) { // goes through the array
            if (command.equals(validCommand)) { // checks if the input starts with a valid command for each element in the array
                return true; // returns true if it does
            }
        }
        return false; // returns false if it doesnt
    }
    
    private static String extractFirstWord(String userInput) { // function extracts the first word of the user input
        String[] words = userInput.trim().split("\\s+"); // splits the user input by space and returns the first word
        if (words.length > 0) {
            return words[0];
        } else {
            return "";
        }
    }
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
    
}
