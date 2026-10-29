package ui;

import factory.PixelFactory;
import factory.PixelFactory.ToolType;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import model.Pixel;

import java.util.ArrayList;
import java.util.List;

public class GraphEditorApp extends Application {
    private final List<Pixel> pixels = new ArrayList<>();
    private final PixelFactory pixelFactory = new PixelFactory();

    private ToolType currentTool = ToolType.POINT;
    private Color currentColor = Color.RED;
    private double currentBrushSize = 10.0;

    private Canvas canvas;
    private GraphicsContext gc;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("GraphEditor — Инкремент 1");

        canvas = new Canvas(850, 520);
        gc = canvas.getGraphicsContext2D();
        clearCanvas();

        // 1. Выбор цвета
        ColorPicker colorPicker = new ColorPicker(Color.RED);
        colorPicker.setTooltip(new Tooltip("Выбор цвета кисти"));
        colorPicker.setOnAction(e -> currentColor = colorPicker.getValue());

        // 2. Выбор инструмента
        ToggleGroup toolGroup = new ToggleGroup();
        RadioButton rbPoint = new RadioButton("Точка");
        rbPoint.setToggleGroup(toolGroup);
        rbPoint.setSelected(true);
        rbPoint.setTooltip(new Tooltip("Инструмент: точечный карандаш"));
        rbPoint.setOnAction(e -> currentTool = ToolType.POINT);

        RadioButton rbCircle = new RadioButton("Круг");
        rbCircle.setToggleGroup(toolGroup);
        rbCircle.setTooltip(new Tooltip("Инструмент: круглая кисть"));
        rbCircle.setOnAction(e -> currentTool = ToolType.CIRCLE);

        RadioButton rbSquare = new RadioButton("Квадрат");
        rbSquare.setToggleGroup(toolGroup);
        rbSquare.setTooltip(new Tooltip("Инструмент: квадратная кисть"));
        rbSquare.setOnAction(e -> currentTool = ToolType.SQUARE);

        // 3. Выбор размера кисти (Slider)
        Slider sizeSlider = new Slider(1, 60, currentBrushSize);
        sizeSlider.setPrefWidth(120);
        sizeSlider.setTooltip(new Tooltip("Регулировка размера кисти (1-60 px)"));

        Label sizeValueLabel = new Label(String.format("%.0f px", currentBrushSize));
        sizeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            currentBrushSize = newVal.doubleValue();
            sizeValueLabel.setText(String.format("%.0f px", currentBrushSize));
        });

        // 4. Очистка холста
        Button btnClear = new Button("Очистить");
        btnClear.setTooltip(new Tooltip("Удалить все нарисованные элементы"));
        btnClear.setOnAction(e -> {
            pixels.clear();
            clearCanvas();
        });

        // 5. Рисование мышью
        canvas.setOnMousePressed(e -> addPixelAt(e.getX(), e.getY()));
        canvas.setOnMouseDragged(e -> addPixelAt(e.getX(), e.getY()));

        // Панель инструментов
        HBox toolbar = new HBox(10,
                new Label("Цвет:"), colorPicker,
                new Separator(),
                new Label("Инструмент:"), rbPoint, rbCircle, rbSquare,
                new Separator(),
                new Label("Размер:"), sizeSlider, sizeValueLabel,
                new Separator(),
                btnClear
        );
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(10));

        BorderPane root = new BorderPane();
        root.setTop(toolbar);
        root.setCenter(canvas);

        Scene scene = new Scene(root, 900, 600);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void addPixelAt(double x, double y) {
        Pixel p = pixelFactory.createPixel(currentTool, x, y, currentColor, currentBrushSize);
        pixels.add(p);
        p.draw(gc);
    }

    private void clearCanvas() {
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
    }
}