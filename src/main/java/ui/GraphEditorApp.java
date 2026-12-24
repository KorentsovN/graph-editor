package ui;

import decorator.BorderDecorator;
import decorator.FillDecorator;
import decorator.ShadowDecorator;
import decorator.TransparencyDecorator;
import factory.PixelFactory;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import memento.MementoHistory;
import model.Drawing;
import model.GraphicElement;
import model.Settings;
import model.vector.Shape;
import storage.DrawingStorage;
import tool.*;

import java.io.File;
import java.io.IOException;
import java.util.Locale;
import java.util.function.UnaryOperator;

public class GraphEditorApp extends Application implements ToolContext {
    private Drawing drawing = new Drawing();
    private final Settings settings = new Settings();
    private final MementoHistory history = new MementoHistory();
    private final PixelFactory pixelFactory = new PixelFactory();
    private final DrawingStorage storage = new DrawingStorage();

    private final PointTool pointTool = new PointTool();
    private final CircleTool circleTool = new CircleTool();
    private final SquareTool squareTool = new SquareTool();
    private final PolygonTool polygonTool = new PolygonTool();
    private final SelectTool selectTool = new SelectTool();
    private Tool activeTool = pointTool;

    private Canvas canvas;
    private GraphicsContext gc;
    private Label statusLabel;
    private Button btnUndo;
    private Button btnRedo;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("GraphEditor v1.0");

        canvas = new Canvas(960, 520);
        gc = canvas.getGraphicsContext2D();

        // Строка 1: Файл, Очистка, История (Memento), Фон
        Button btnNew = new Button("Новый");
        btnNew.setTooltip(new Tooltip("Создать новый пустой рисунок"));
        btnNew.setOnAction(e -> createNewDrawing());

        Button btnClear = new Button("Очистить");
        btnClear.setTooltip(new Tooltip("Очистить рабочую область (можно вернуть через Undo)"));
        btnClear.setOnAction(e -> clearCurrentDrawing());

        Button btnOpen = new Button("Открыть (.ser)...");
        btnOpen.setTooltip(new Tooltip("Открыть сохраненный рисунок из файла .ser"));
        btnOpen.setOnAction(e -> openDrawingDialog(primaryStage));

        Button btnSave = new Button("Сохранить (.ser)...");
        btnSave.setTooltip(new Tooltip("Сохранить рисунок для последующего редактирования (.ser)"));
        btnSave.setOnAction(e -> saveDrawingDialog(primaryStage));

        Button btnExportPng = new Button("Экспорт PNG...");
        btnExportPng.setTooltip(new Tooltip("Сохранить изображение холста в файл PNG"));
        btnExportPng.setOnAction(e -> exportPngDialog(primaryStage));

        btnUndo = new Button("↶ Отменить");
        btnUndo.setTooltip(new Tooltip("Отменить последнее действие (Ctrl+Z)"));
        btnUndo.setOnAction(e -> performUndo());

        btnRedo = new Button("↷ Повторить");
        btnRedo.setTooltip(new Tooltip("Повторить отмененное действие (Ctrl+Y)"));
        btnRedo.setOnAction(e -> performRedo());

        ColorPicker bgPicker = new ColorPicker(settings.getBackgroundColor());
        bgPicker.setTooltip(new Tooltip("Цвет фона холста"));
        bgPicker.setOnAction(e -> {
            settings.setBackgroundColor(bgPicker.getValue());
            redrawCanvas();
            setStatus("Фон холста обновлен.");
        });

        HBox fileBar = new HBox(8,
                btnNew, btnClear, btnOpen, btnSave, btnExportPng,
                new Separator(), btnUndo, btnRedo,
                new Separator(), new Label("Фон:"), bgPicker
        );
        fileBar.setAlignment(Pos.CENTER_LEFT);
        fileBar.setPadding(new Insets(6, 10, 4, 10));

        // Строка 2: Инструменты
        ToggleGroup modeGroup = new ToggleGroup();
        RadioButton rbPoint = createToolRadio(pointTool, modeGroup);
        rbPoint.setSelected(true);
        RadioButton rbCircle = createToolRadio(circleTool, modeGroup);
        RadioButton rbSquare = createToolRadio(squareTool, modeGroup);
        RadioButton rbPolygon = createToolRadio(polygonTool, modeGroup);
        RadioButton rbSelect = createToolRadio(selectTool, modeGroup);

        Button btnFinishPoly = new Button("Замкнуть полигон");
        btnFinishPoly.setTooltip(new Tooltip("Завершить построение полигона"));
        btnFinishPoly.setOnAction(e -> {
            polygonTool.finishPolygon(this);
            updateHistoryButtons();
        });

        Button btnMove = new Button("Сдвинуть (+20, +20)");
        btnMove.setTooltip(new Tooltip("Сдвинуть выбранный объект"));
        btnMove.setOnAction(e -> moveSelectedObject(20, 20));

        Button btnDelete = new Button("Удалить");
        btnDelete.setTooltip(new Tooltip("Удалить выбранный объект (Delete)"));
        btnDelete.setOnAction(e -> deleteSelectedObject());

        HBox toolBar = new HBox(8,
                new Label("Инструмент:"), rbPoint, rbCircle, rbSquare,
                new Separator(), rbPolygon, btnFinishPoly,
                new Separator(), rbSelect, btnMove, btnDelete
        );
        toolBar.setAlignment(Pos.CENTER_LEFT);
        toolBar.setPadding(new Insets(4, 10, 4, 10));

        // Строка 3: Параметры кисти и примитивов
        ColorPicker fillPicker = new ColorPicker(settings.getPrimaryColor());
        fillPicker.setTooltip(new Tooltip("Цвет растровой кисти и заливки"));
        fillPicker.setOnAction(e -> settings.setPrimaryColor(fillPicker.getValue()));

        Slider sizeSlider = new Slider(1, 50, settings.getDefaultBrushSize());
        sizeSlider.setPrefWidth(80);
        sizeSlider.setTooltip(new Tooltip("Размер кисти (1-50 px)"));
        Label sizeLabel = new Label(String.format("%.0f px", settings.getDefaultBrushSize()));
        sizeSlider.valueProperty().addListener((obs, oldV, newV) -> {
            double val = newV.doubleValue();
            settings.setDefaultBrushSize(val);
            sizeLabel.setText(String.format("%.0f px", val));
        });

        Slider circleLineSlider = new Slider(0, 10, settings.getCircleLineWidth());
        circleLineSlider.setPrefWidth(70);
        circleLineSlider.setTooltip(new Tooltip("Толщина контура круга"));
        Label circleLineLabel = new Label(String.format(Locale.US, "%.1f", settings.getCircleLineWidth()));
        circleLineSlider.valueProperty().addListener((obs, oldV, newV) -> {
            double val = newV.doubleValue();
            settings.setCircleLineWidth(val);
            circleLineLabel.setText(String.format(Locale.US, "%.1f", val));
        });

        Slider squareArcSlider = new Slider(0, 25, settings.getSquareArcSize());
        squareArcSlider.setPrefWidth(70);
        squareArcSlider.setTooltip(new Tooltip("Скругление углов квадрата"));
        Label squareArcLabel = new Label(String.format("%.0f", settings.getSquareArcSize()));
        squareArcSlider.valueProperty().addListener((obs, oldV, newV) -> {
            double val = newV.doubleValue();
            settings.setSquareArcSize(val);
            squareArcLabel.setText(String.format("%.0f", val));
        });

        Slider squareRotSlider = new Slider(0, 360, settings.getSquareRotationAngle());
        squareRotSlider.setPrefWidth(70);
        squareRotSlider.setTooltip(new Tooltip("Угол поворота квадрата"));
        Label squareRotLabel = new Label(String.format("%.0f°", settings.getSquareRotationAngle()));
        squareRotSlider.valueProperty().addListener((obs, oldV, newV) -> {
            double val = newV.doubleValue();
            settings.setSquareRotationAngle(val);
            squareRotLabel.setText(String.format("%.0f°", val));
        });

        HBox brushBar = new HBox(8,
                new Label("Цвет:"), fillPicker,
                new Label("Кисть:"), sizeSlider, sizeLabel,
                new Separator(),
                new Label("Контур круга:"), circleLineSlider, circleLineLabel,
                new Label("Скругление кв.:"), squareArcSlider, squareArcLabel,
                new Label("Поворот кв.:"), squareRotSlider, squareRotLabel
        );
        brushBar.setAlignment(Pos.CENTER_LEFT);
        brushBar.setPadding(new Insets(4, 10, 4, 10));

        // Строка 4: Прямое наложение декораторов (можно применять многократно)
        Button btnFill = new Button("Заливка");
        btnFill.setTooltip(new Tooltip("Обернуть выбранную фигуру в FillDecorator"));
        btnFill.setOnAction(e -> applyDecorator(
                s -> new FillDecorator(s, settings.getPrimaryColor()),
                "Наложена заливка (FillDecorator)."
        ));

        Button btnBorder = new Button("Контур");
        btnBorder.setTooltip(new Tooltip("Обернуть выбранную фигуру в BorderDecorator"));
        btnBorder.setOnAction(e -> applyDecorator(
                s -> new BorderDecorator(s, settings.getBorderColor(), settings.getBorderWidth()),
                "Наложен контур (BorderDecorator)."
        ));

        Button btnFillAndBorder = new Button("Заливка + Контур");
        btnFillAndBorder.setTooltip(new Tooltip("Обернуть выбранную фигуру в FillDecorator и BorderDecorator"));
        btnFillAndBorder.setOnAction(e -> applyDecorator(
                s -> new BorderDecorator(
                        new FillDecorator(s, settings.getPrimaryColor()),
                        settings.getBorderColor(),
                        settings.getBorderWidth()),
                "Наложены заливка и контур."
        ));

        ColorPicker borderPicker = new ColorPicker(settings.getBorderColor());
        borderPicker.setTooltip(new Tooltip("Цвет контура"));
        borderPicker.setOnAction(e -> settings.setBorderColor(borderPicker.getValue()));

        Slider borderSlider = new Slider(1, 15, settings.getBorderWidth());
        borderSlider.setPrefWidth(70);
        borderSlider.setTooltip(new Tooltip("Толщина контура (меняется в обе стороны)"));
        Label borderLabel = new Label(String.format("%.0f px", settings.getBorderWidth()));
        borderSlider.setOnMousePressed(e -> saveStateIfShapeSelected());
        borderSlider.valueProperty().addListener((obs, oldV, newV) -> {
            double val = newV.doubleValue();
            settings.setBorderWidth(val);
            borderLabel.setText(String.format("%.0f px", val));
            Shape selected = drawing.getSelectedShape();
            if (selected == null) return;
            selected.setBorderWidth(val);
            redrawCanvas();
        });

        Button btnShadow = new Button("Тень");
        btnShadow.setTooltip(new Tooltip("Обернуть выбранную фигуру в ShadowDecorator"));
        btnShadow.setOnAction(e -> applyDecorator(
                s -> new ShadowDecorator(s, settings.getShadowOffsetX(), settings.getShadowOffsetY(), settings.getShadowColor()),
                "Наложена тень (ShadowDecorator)."
        ));

        ColorPicker shadowPicker = new ColorPicker(settings.getShadowColor());
        shadowPicker.setTooltip(new Tooltip("Цвет тени"));
        shadowPicker.setOnAction(e -> settings.setShadowColor(shadowPicker.getValue()));

        Slider shadowSlider = new Slider(0, 30, settings.getShadowOffsetX());
        shadowSlider.setPrefWidth(65);
        shadowSlider.setTooltip(new Tooltip("Смещение тени (px)"));
        Label shadowLabel = new Label(String.format("%.0f px", settings.getShadowOffsetX()));
        shadowSlider.setOnMousePressed(e -> saveStateIfShapeSelected());
        shadowSlider.valueProperty().addListener((obs, oldV, newV) -> {
            double val = newV.doubleValue();
            settings.setShadowOffsetX(val);
            settings.setShadowOffsetY(val);
            shadowLabel.setText(String.format("%.0f px", val));
            Shape selected = drawing.getSelectedShape();
            if (selected == null) return;
            selected.setShadowOffset(val, val);
            redrawCanvas();
        });

        Button btnOpacity = new Button("Прозрачность");
        btnOpacity.setTooltip(new Tooltip("Обернуть выбранную фигуру в TransparencyDecorator"));
        btnOpacity.setOnAction(e -> applyDecorator(
                s -> new TransparencyDecorator(s, settings.getOpacity()),
                "Наложена прозрачность (TransparencyDecorator)."
        ));

        Slider opacitySlider = new Slider(0.1, 1.0, settings.getOpacity());
        opacitySlider.setPrefWidth(65);
        opacitySlider.setTooltip(new Tooltip("Коэффициент непрозрачности (меняется в обе стороны)"));
        Label opacityLabel = new Label(String.format("%.0f%%", settings.getOpacity() * 100));
        opacitySlider.setOnMousePressed(e -> saveStateIfShapeSelected());
        opacitySlider.valueProperty().addListener((obs, oldV, newV) -> {
            double val = newV.doubleValue();
            settings.setOpacity(val);
            opacityLabel.setText(String.format("%.0f%%", val * 100));
            Shape selected = drawing.getSelectedShape();
            if (selected == null) return;
            selected.setOpacity(val);
            redrawCanvas();
        });

        HBox decoratorBar = new HBox(8,
                new Label("Декораторы:"), btnFill, btnBorder, btnFillAndBorder,
                borderPicker, borderSlider, borderLabel,
                new Separator(), btnShadow, shadowPicker, shadowSlider, shadowLabel,
                new Separator(), btnOpacity, opacitySlider, opacityLabel
        );
        decoratorBar.setAlignment(Pos.CENTER_LEFT);
        decoratorBar.setPadding(new Insets(4, 10, 6, 10));

        statusLabel = new Label("Готов к работе.");
        statusLabel.setPadding(new Insets(5, 10, 5, 10));

        setupCanvasMouseHandlers();

        VBox topPanel = new VBox(
                fileBar, new Separator(),
                toolBar, new Separator(),
                brushBar, new Separator(),
                decoratorBar, new Separator()
        );

        BorderPane root = new BorderPane();
        root.setTop(topPanel);
        root.setCenter(canvas);
        root.setBottom(statusLabel);

        Scene scene = new Scene(root, 1080, 720);
        setupKeyboardShortcuts(scene);

        updateHistoryButtons();
        redrawCanvas();

        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private RadioButton createToolRadio(Tool tool, ToggleGroup group) {
        RadioButton rb = new RadioButton(tool.getName());
        rb.setToggleGroup(group);
        rb.setTooltip(new Tooltip(tool.getTooltip()));
        rb.setOnAction(e -> {
            if (activeTool != null && activeTool != tool) {
                activeTool.onDeactivate(this);
            }
            activeTool = tool;
            redrawCanvas();
            setStatus("Активный инструмент: " + tool.getName());
        });
        return rb;
    }

    private void setupKeyboardShortcuts(Scene scene) {
        scene.getAccelerators().put(
                new KeyCodeCombination(KeyCode.Z, KeyCombination.CONTROL_DOWN),
                this::performUndo
        );
        scene.getAccelerators().put(
                new KeyCodeCombination(KeyCode.Y, KeyCombination.CONTROL_DOWN),
                this::performRedo
        );
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.DELETE) {
                deleteSelectedObject();
            }
        });
    }

    private void setupCanvasMouseHandlers() {
        canvas.setOnMousePressed(e -> {
            boolean isSecondary = e.getButton() == MouseButton.SECONDARY;
            activeTool.onMousePressed(e.getX(), e.getY(), isSecondary, e.getClickCount(), this);
            updateHistoryButtons();
        });

        canvas.setOnMouseDragged(e -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                activeTool.onMouseDragged(e.getX(), e.getY(), this);
                updateHistoryButtons();
            }
        });

        canvas.setOnMouseReleased(e -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                activeTool.onMouseReleased(e.getX(), e.getY(), this);
                updateHistoryButtons();
            }
        });
    }

    private void saveStateIfShapeSelected() {
        if (drawing.getSelectedShape() == null) return;
        saveState();
        updateHistoryButtons();
    }

    private void applyDecorator(UnaryOperator<Shape> wrapper, String status) {
        Shape selected = drawing.getSelectedShape();
        if (selected == null) {
            setStatus("Сначала выберите векторную фигуру!");
            return;
        }
        saveState();
        Shape decorated = wrapper.apply(selected);
        drawing.replaceShape(selected, decorated);
        updateHistoryButtons();
        redrawCanvas();
        setStatus(status);
    }

    private void moveSelectedObject(double dx, double dy) {
        GraphicElement selected = drawing.getSelectedObject();
        if (selected == null) {
            setStatus("Сначала выберите объект инструментом 'Выбор'!");
            return;
        }
        saveState();
        selected.move(dx, dy);
        updateHistoryButtons();
        redrawCanvas();
        setStatus("Объект перемещен на (" + dx + ", " + dy + ").");
    }

    private void deleteSelectedObject() {
        GraphicElement selected = drawing.getSelectedObject();
        if (selected == null) {
            setStatus("Сначала выберите объект инструментом 'Выбор'!");
            return;
        }
        saveState();
        drawing.removeObject(selected);
        updateHistoryButtons();
        redrawCanvas();
        setStatus("Выбранный объект удален.");
    }

    private void clearCurrentDrawing() {
        if (drawing.getTotalObjectCount() == 0) {
            setStatus("Рабочая область уже пуста.");
            return;
        }
        saveState();
        drawing.clear();
        polygonTool.onDeactivate(this);
        updateHistoryButtons();
        redrawCanvas();
        setStatus("Рабочая область очищена (можно вернуть через Undo).");
    }

    private void performUndo() {
        Drawing restored = history.undo(drawing);
        if (restored == null) return;
        drawing = restored;
        updateHistoryButtons();
        redrawCanvas();
        setStatus("Действие отменено (Undo).");
    }

    private void performRedo() {
        Drawing restored = history.redo(drawing);
        if (restored == null) return;
        drawing = restored;
        updateHistoryButtons();
        redrawCanvas();
        setStatus("Действие повторено (Redo).");
    }

    private void createNewDrawing() {
        drawing = new Drawing();
        history.clear();
        polygonTool.onDeactivate(this);
        updateHistoryButtons();
        redrawCanvas();
        setStatus("Создан новый пустой рисунок.");
    }

    private void saveDrawingDialog(Stage stage) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Сохранить рисунок");
        chooser.setInitialFileName("drawing.ser");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Сериализованный рисунок (*.ser)", "*.ser")
        );

        File file = chooser.showSaveDialog(stage);
        if (file == null) return;
        try {
            storage.save(drawing, file);
            setStatus("Рисунок сохранен: " + file.getName());
        } catch (IOException ex) {
            showErrorAlert("Ошибка сохранения", "Не удалось сохранить файл:\n" + ex.getMessage());
        }
    }

    private void openDrawingDialog(Stage stage) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Открыть рисунок");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Сериализованный рисунок (*.ser)", "*.ser", "*.*")
        );

        File file = chooser.showOpenDialog(stage);
        if (file == null) return;
        try {
            drawing = storage.load(file);
            history.clear();
            polygonTool.onDeactivate(this);
            updateHistoryButtons();
            redrawCanvas();
            setStatus("Рисунок загружен: " + file.getName()
                    + " (объектов: " + drawing.getTotalObjectCount() + ")");
        } catch (IOException ex) {
            showErrorAlert("Ошибка открытия файла",
                    "Невозможно прочитать файл (возможно, он поврежден).\nДетали: " + ex.getMessage());
            setStatus("Ошибка чтения файла. Программа продолжает работу.");
        }
    }

    private void exportPngDialog(Stage stage) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Экспорт в PNG");
        chooser.setInitialFileName("image.png");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Изображение PNG (*.png)", "*.png")
        );

        File file = chooser.showSaveDialog(stage);
        if (file == null) return;
        try {
            storage.exportPng(canvas, file);
            setStatus("Изображение экспортировано: " + file.getName());
        } catch (IOException ex) {
            showErrorAlert("Ошибка экспорта PNG", ex.getMessage());
        }
    }

    private void showErrorAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void updateHistoryButtons() {
        btnUndo.setDisable(!history.canUndo());
        btnRedo.setDisable(!history.canRedo());
    }

    private void redrawCanvas() {
        gc.setFill(settings.getBackgroundColor());
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        drawing.draw(gc);

        GraphicElement selected = drawing.getSelectedObject();
        if (selected != null) {
            selected.drawSelection(gc);
        }

        if (activeTool != null) {
            activeTool.drawOverlay(gc);
        }
    }

    @Override
    public Drawing getDrawing() { return drawing; }

    @Override
    public Settings getSettings() { return settings; }

    @Override
    public PixelFactory getPixelFactory() { return pixelFactory; }

    @Override
    public void saveState() { history.saveState(drawing); }

    @Override
    public void requestRedraw() { redrawCanvas(); }

    @Override
    public void setStatus(String message) {
        if (statusLabel != null) {
            statusLabel.setText(message);
        }
    }
}
