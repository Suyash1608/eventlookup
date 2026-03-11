package com.eventLookup;

import javafx.animation.*;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.HashMap;
import java.util.Map;

public class CodeLookupApp extends Application {

    private final HashMap<String, String[]> data = new HashMap<>();
    private TextField codeField;
    private boolean darkMode = true;

    @Override
    public void start(Stage stage) {
        loadExcel();
        createUI(stage);
        stage.getIcons().add(new Image(getClass().getResourceAsStream("/rocket.png")));
        stage.show();
    }

    private void createUI(Stage stage) {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("root");
        root.setPrefSize(800, 650);

        // Header
        HBox header = new HBox(20);
        header.setPadding(new Insets(20));
        header.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(5);
        Label title = new Label("🔍 Event Code Lookup");
        title.setStyle("-fx-font-size:24px; -fx-font-weight:bold;");
        Label subtitle = new Label("Search your numeric event codes");
        subtitle.setStyle("-fx-font-size:13px;");
        titleBox.getChildren().addAll(title, subtitle);

        Button themeToggle = new Button("Toggle Dark/Light");
        themeToggle.setOnAction(e -> toggleTheme(root.getScene()));

        Button reloadExcel = new Button("Reload Excel");
        reloadExcel.setOnAction(e -> {
            loadExcel();
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setHeaderText("Excel Reloaded");
            alert.setContentText("✅ Loaded " + data.size() + " codes!");
            alert.showAndWait();
        });

        header.getChildren().addAll(titleBox, themeToggle, reloadExcel);
        header.setSpacing(20);
        root.setTop(header);

        // Center
        VBox centerBox = new VBox(12);
        centerBox.setPadding(new Insets(15));
        centerBox.setAlignment(Pos.TOP_CENTER);

        codeField = new TextField();
        codeField.setPromptText("Enter numeric code...");
        codeField.setPrefWidth(350);

        // numeric-only filter
        codeField.textProperty().addListener((obs, oldText, newText) -> {
            if (!newText.matches("\\d*")) {
                codeField.setText(newText.replaceAll("[^\\d]", ""));
            }
        });

        codeField.setOnAction(e -> search(centerBox));
        codeField.setOnKeyReleased(e -> search(centerBox));

        centerBox.getChildren().add(codeField);
        root.setCenter(centerBox);

        Scene scene = new Scene(root, 800, 650);
        applyCSS(scene);

        stage.setScene(scene);
        stage.setTitle("Event Code Lookup");
        stage.setResizable(false);
        
    }

    private void toggleTheme(Scene scene){
        darkMode = !darkMode;
        applyCSS(scene);
    }

    private void applyCSS(Scene scene){
        scene.getStylesheets().clear();
        if(darkMode)
            scene.getStylesheets().add(getClass().getResource("/dark.css").toExternalForm());
        else
            scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
    }

    private void loadExcel() {
        // Folder "codes" next to the exe
        File excelFile = new File("codes/codes.xlsx");

        // Ensure the folder exists
        File folder = excelFile.getParentFile();
        if (!folder.exists()) {
            folder.mkdirs(); // create "codes" folder if missing
        }

        // Optional: create a default workbook if file doesn't exist
        if (!excelFile.exists()) {
            try (Workbook wb = new XSSFWorkbook();
                 FileOutputStream fos = new FileOutputStream(excelFile)) {
                wb.createSheet("Sheet1");
                wb.write(fos);
                System.out.println("ℹ️ Created default codes.xlsx in codes/ folder");
            } catch (Exception ex) {
                System.err.println("❌ Failed to create default Excel file: " + ex.getMessage());
                return;
            }
        }

        try (FileInputStream file = new FileInputStream(excelFile);
             Workbook workbook = new XSSFWorkbook(file)) {

            data.clear();
            Sheet sheet = workbook.getSheetAt(0);

            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue;
                String code = getCellValue(row.getCell(0));
                String type = getCellValue(row.getCell(1));
                String desc = getCellValue(row.getCell(2));

                if (!code.isEmpty() && code.matches("\\d+")) {
                    data.put(code, new String[]{type, desc});
                }
            }

            System.out.println("✅ Loaded " + data.size() + " codes!");
        } catch (Exception e) {
            System.err.println("❌ Error loading Excel. Ensure codes.xlsx exists.");
            e.printStackTrace();
        }
    }

    private String getCellValue(Cell cell){
        if(cell == null) return "";
        if(cell.getCellType() == CellType.NUMERIC) return String.valueOf((int)cell.getNumericCellValue());
        if(cell.getCellType() == CellType.STRING) return cell.getStringCellValue().trim();
        return cell.toString().trim();
    }

    private void search(VBox centerBox) {
        String input = codeField.getText().trim();

        centerBox.getChildren().removeIf(node -> "resultsPane".equals(node.getId()));

        if(input.length() < 3) return; 

        VBox resultsBox = new VBox(10);
        resultsBox.setId("resultsPane");
        resultsBox.setAlignment(Pos.TOP_CENTER);

        boolean found = false;

        for(Map.Entry<String, String[]> entry: data.entrySet()){
            if(entry.getKey().startsWith(input)){
                VBox card = createCard(entry.getKey(), entry.getValue()[0], entry.getValue()[1]);
                resultsBox.getChildren().add(card);
                found = true;
            }
        }

        if(!found){
            Label noResult = new Label("❌ No results for '" + input + "'");
            noResult.setStyle("-fx-text-fill:red; -fx-font-size:14px;");
            resultsBox.getChildren().add(noResult);
        }

        ScrollPane scrollPane = new ScrollPane(resultsBox);
        scrollPane.setId("resultsPane");
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.getStyleClass().add("scroll-pane");

        // Dynamic height
        scrollPane.setMinHeight(100);
        scrollPane.setMaxHeight(400);

        centerBox.getChildren().add(scrollPane);
    }

    private VBox createCard(String code, String titleText, String descText){
        VBox card = new VBox(6);
        card.getStyleClass().add("result-card");

        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);

        Label codeBadge = new Label(code);
        codeBadge.getStyleClass().add("code-badge");

        VBox titleBox = new VBox(2);
        Label title = new Label(titleText);
        title.getStyleClass().add("title-text");

        Label subtitle = new Label("Event Type");
        subtitle.getStyleClass().add("subtitle-text");

        titleBox.getChildren().addAll(title, subtitle);
        header.getChildren().addAll(codeBadge, titleBox);

        Separator separator = new Separator();

        Label descLabel = new Label("Description");
        descLabel.getStyleClass().add("desc-title");

        Label desc = new Label(descText);
        desc.setWrapText(true);
        desc.getStyleClass().add("desc-text");

        card.getChildren().addAll(header, separator, descLabel, desc);
        animateCard(card);

        return card;
    }

    private void animateCard(Node card){
        card.setOpacity(0);
        card.setTranslateY(8);

        FadeTransition fade = new FadeTransition(Duration.millis(250), card);
        fade.setToValue(1);

        TranslateTransition slide = new TranslateTransition(Duration.millis(250), card);
        slide.setToY(0);

        new ParallelTransition(fade, slide).play();
    }

    public static void main(String[] args) {
        launch(args);
    }
}