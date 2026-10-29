package ui;

import command.*;
import decorator.*;
import factory.PixelFactory;
import factory.PixelFactory.ToolType;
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
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.Drawing;
import model.Pixel;
import model.Settings;
import model.vector.Polygon;
import model.vector.Shape;
import storage.DrawingStorage;
import storage.DrawingStorage.Format;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class GraphEditorApp extends Application {
    public enum EditorMode {
        RASTER_POINT, RASTER_CIRCLE, RASTER_SQUARE,
        VECTOR_POLYGON, SELECT_OBJECT
    }

    private Drawing drawing = new Drawing();
    private final Settings settings = new Settings();
    private final CommandHistory history = new CommandHistory();
    private final PixelFactory pixelFactory = new PixelFactory();
    private final DrawingStorage storage = new DrawingStorage();

    private final List<Double> draftX = new ArrayList<>();
    private final List<Double> draftY = new ArrayList<>();

    private EditorMode currentMode = EditorMode.RASTER_POINT;
    private Color primaryColor = Color.RED;
    private double brushSize = 10.0;

    private boolean useFill = true;
    private boolean useBorder = true;
    private boolean useShadow = false;

    private Canvas canvas;
    private GraphicsContext gc;
    private Label statusLabel;
    private Button btnUndo;
    private Button btnRedo;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("GraphEditor v1.0 — Полная версия (Инкременты 1, 2, 3)");

        canvas = new Canvas(960, 520);
        gc = canvas.getGraphicsContext2D();

        // --- СТРОКА 1: Файл, История (Undo/Redo), Настройки фона ---
        Button btnNew = new Button("Новый");
        btnNew.setTooltip(new Tooltip("FR-3.8: Создать новый пустой рисунок"));
        btnNew.setOnAction(e -> createNewDrawing());

        Button btnSave = new Button("Сохранить...");
        btnSave.setTooltip(new Tooltip("FR-3.9, FR-3.10: Сохранить рисунок в выбранном формате (.ser / .gzd)"));
        btnSave.setOnAction(e -> saveDrawingDialog(primaryStage));

        Button btnOpen = new Button("Открыть...");
        btnOpen.setTooltip(new Tooltip("FR-3.11: Открыть ранее сохраненный рисунок из файла"));
        btnOpen.setOnAction(e -> openDrawingDialog(primaryStage));

        btnUndo = new Button("↶ Отменить (Undo)");
        btnUndo.setTooltip(new Tooltip("FR-3.5: Отменить последнее действие (Ctrl+Z)"));
        btnUndo.setOnAction(e -> performUndo());

        btnRedo = new Button("↷ Повторить (Redo)");
        btnRedo.setTooltip(new Tooltip("FR-3.6: Повторить отмененное действие (Ctrl+Y)"));
        btnRedo.setOnAction(e -> performRedo());

        ColorPicker bgPicker = new ColorPicker(settings.getBackgroundColor());
        bgPicker.setTooltip(new Tooltip("FR-3.7: Настройка цвета фона рабочей области"));
        bgPicker.setOnAction(e -> {
            settings.setBackgroundColor(bgPicker.getValue());
            redrawCanvas();
            statusLabel.setText("Настройка фона обновлена.");
        });

        HBox fileAndHistoryBar = new HBox(10,
                btnNew, btnOpen, btnSave,
                new Separator(),
                btnUndo, btnRedo,
                new Separator(),
                new Label("Фон холста (Settings):"), bgPicker
        );
        fileAndHistoryBar.setAlignment(Pos.CENTER_LEFT);
        fileAndHistoryBar.setPadding(new Insets(8, 10, 4, 10));

        // --- СТРОКА 2: Инструменты рисования и управления объектами ---
        ToggleGroup modeGroup = new ToggleGroup();

        RadioButton rbPoint = createToolRadio("Точка", modeGroup, EditorMode.RASTER_POINT,
                "Растровый карандаш: рисование точками");
        rbPoint.setSelected(true);

        RadioButton rbCircle = createToolRadio("Круг", modeGroup, EditorMode.RASTER_CIRCLE,
                "Растровая круглая кисть");

        RadioButton rbSquare = createToolRadio("Квадрат", modeGroup, EditorMode.RASTER_SQUARE,
                "Растровая квадратная кисть");

        RadioButton rbPolygon = createToolRadio("Полигон", modeGroup, EditorMode.VECTOR_POLYGON,
                "Векторный полигон: ЛКМ — поставить вершину (мин. 3), ПКМ — замкнуть фигуру");

        RadioButton rbSelect = createToolRadio("Выбор", modeGroup, EditorMode.SELECT_OBJECT,
                "FR-3.4: Клик по объекту для выбора, изменения свойств, сдвига или удаления");

        Button btnFinishPoly = new Button("Замкнуть полигон");
        btnFinishPoly.setTooltip(new Tooltip("Завершить построение векторной фигуры"));
        btnFinishPoly.setOnAction(e -> finishDraftPolygon());

        Button btnMoveSelected = new Button("Сдвинуть (+20, +20)");
        btnMoveSelected.setTooltip(new Tooltip("Переместить выбранный объект с поддержкой Undo/Redo"));
        btnMoveSelected.setOnAction(e -> moveSelectedObject(20, 20));

        Button btnDeleteSelected = new Button("Удалить объект");
        btnDeleteSelected.setTooltip(new Tooltip("FR-3.3: Удалить выбранный объект из рисунка"));
        btnDeleteSelected.setOnAction(e -> deleteSelectedObject());

        HBox toolBar = new HBox(10,
                new Label("Инструмент:"), rbPoint, rbCircle, rbSquare,
                new Separator(), rbPolygon, btnFinishPoly,
                new Separator(), rbSelect, btnMoveSelected, btnDeleteSelected
        );
        toolBar.setAlignment(Pos.CENTER_LEFT);
        toolBar.setPadding(new Insets(4, 10, 4, 10));

        // --- СТРОКА 3: Параметры кисти и декораторов ---
        ColorPicker fillPicker = new ColorPicker(primaryColor);
        fillPicker.setTooltip(new Tooltip("Цвет растровой кисти и заливки полигона (FillDecorator)"));
        fillPicker.setOnAction(e -> {
            primaryColor = fillPicker.getValue();
            applyPropertyChangeToSelected();
        });

        Slider sizeSlider = new Slider(1, 50, brushSize);
        sizeSlider.setPrefWidth(90);
        sizeSlider.setTooltip(new Tooltip("Размер кисти (1-50 px)"));
        Label sizeLabel = new Label("10 px");
        sizeSlider.valueProperty().addListener((obs, oldV, newV) -> {
            brushSize = newV.doubleValue();
            settings.setDefaultBrushSize(brushSize);
            sizeLabel.setText(String.format("%.0f px", brushSize));
        });

        CheckBox cbFill = new CheckBox("Заливка");
        cbFill.setSelected(useFill);
        cbFill.setTooltip(new Tooltip("Добавить FillDecorator к полигону"));
        cbFill.setOnAction(e -> {
            useFill = cbFill.isSelected();
            applyPropertyChangeToSelected();
        });

        CheckBox cbBorder = new CheckBox("Контур");
        cbBorder.setSelected(useBorder);
        cbBorder.setTooltip(new Tooltip("Добавить BorderDecorator к полигону"));
        cbBorder.setOnAction(e -> {
            useBorder = cbBorder.isSelected();
            applyPropertyChangeToSelected();
        });

        ColorPicker borderPicker = new ColorPicker(settings.getBorderColor());
        borderPicker.setTooltip(new Tooltip("Цвет контура (Settings.borderColor)"));
        borderPicker.setOnAction(e -> {
            settings.setBorderColor(borderPicker.getValue());
            applyPropertyChangeToSelected();
        });

        Slider borderSlider = new Slider(1, 15, settings.getBorderWidth());
        borderSlider.setPrefWidth(80);
        borderSlider.setTooltip(new Tooltip("Толщина контура (Settings.borderWidth)"));
        borderSlider.valueProperty().addListener((obs, oldV, newV) -> {
            settings.setBorderWidth(newV.doubleValue());
            applyPropertyChangeToSelected();
        });

        CheckBox cbShadow = new CheckBox("Тень");
        cbShadow.setSelected(useShadow);
        cbShadow.setTooltip(new Tooltip("Добавить ShadowDecorator к полигону"));
        cbShadow.setOnAction(e -> {
            useShadow = cbShadow.isSelected();
            applyPropertyChangeToSelected();
        });

        HBox propBar = new HBox(10,
                new Label("Цвет:"), fillPicker,
                new Label("Кисть:"), sizeSlider, sizeLabel,
                new Separator(),
                new Label("Декораторы:"), cbFill, cbBorder, borderPicker,
                new Label("Толщина:"), borderSlider, cbShadow
        );
        propBar.setAlignment(Pos.CENTER_LEFT);
        propBar.setPadding(new Insets(4, 10, 8, 10));

        statusLabel = new Label("Готов к работе.");
        statusLabel.setPadding(new Insets(5, 10, 5, 10));

        setupCanvasMouseHandlers();

        VBox topPanel = new VBox(
                fileAndHistoryBar, new Separator(),
                toolBar, new Separator(),
                propBar, new Separator()
        );

        BorderPane root = new BorderPane();
        root.setTop(topPanel);
        root.setCenter(canvas);
        root.setBottom(statusLabel);

        Scene scene = new Scene(root, 1000, 680);
        setupKeyboardShortcuts(scene);

        updateHistoryButtons();
        redrawCanvas();

        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private RadioButton createToolRadio(String text, ToggleGroup group, EditorMode mode, String tooltip) {
        RadioButton rb = new RadioButton(text);
        rb.setToggleGroup(group);
        rb.setTooltip(new Tooltip(tooltip));
        rb.setOnAction(e -> {
            currentMode = mode;
            draftX.clear();
            draftY.clear();
            if (mode != EditorMode.SELECT_OBJECT) {
                drawing.setSelectedObject(null);
            }
            redrawCanvas();
            statusLabel.setText("Активный инструмент: " + text);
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
    }

    private void setupCanvasMouseHandlers() {
        canvas.setOnMousePressed(e -> {
            if (currentMode == EditorMode.RASTER_POINT ||
                    currentMode == EditorMode.RASTER_CIRCLE ||
                    currentMode == EditorMode.RASTER_SQUARE) {
                addRasterElement(e.getX(), e.getY());
            } else if (currentMode == EditorMode.VECTOR_POLYGON) {
                if (e.getButton() == MouseButton.SECONDARY || e.getClickCount() == 2) {
                    finishDraftPolygon();
                } else if (e.getButton() == MouseButton.PRIMARY) {
                    draftX.add(e.getX());
                    draftY.add(e.getY());
                    statusLabel.setText("Вершина " + draftX.size() + " добавлена (ПКМ — замкнуть полигон)");
                    redrawCanvas();
                }
            } else if (currentMode == EditorMode.SELECT_OBJECT) {
                Object selected = drawing.selectObjectAt(e.getX(), e.getY());
                if (selected != null) {
                    statusLabel.setText("Объект выбран: " + selected.getClass().getSimpleName());
                } else {
                    statusLabel.setText("В точке клика объектов нет.");
                }
                redrawCanvas();
            }
        });

        canvas.setOnMouseDragged(e -> {
            if (currentMode == EditorMode.RASTER_POINT ||
                    currentMode == EditorMode.RASTER_CIRCLE ||
                    currentMode == EditorMode.RASTER_SQUARE) {
                addRasterElement(e.getX(), e.getY());
            }
        });
    }

    private void addRasterElement(double x, double y) {
        ToolType tool = switch (currentMode) {
            case RASTER_POINT -> ToolType.POINT;
            case RASTER_CIRCLE -> ToolType.CIRCLE;
            case RASTER_SQUARE -> ToolType.SQUARE;
            default -> ToolType.POINT;
        };
        Pixel p = pixelFactory.createPixel(tool, x, y, primaryColor, brushSize);
        history.executeCommand(new CreateObjectCommand(drawing, p));
        updateHistoryButtons();
        redrawCanvas();
    }

    private void finishDraftPolygon() {
        if (draftX.size() < 3) {
            statusLabel.setText("Для создания полигона необходимо минимум 3 вершины!");
            return;
        }
        double[] xs = draftX.stream().mapToDouble(Double::doubleValue).toArray();
        double[] ys = draftY.stream().mapToDouble(Double::doubleValue).toArray();

        Shape poly = buildDecoratedPolygon(new Polygon(xs, ys));
        history.executeCommand(new CreateObjectCommand(drawing, poly));
        drawing.setSelectedObject(poly);

        draftX.clear();
        draftY.clear();
        updateHistoryButtons();
        redrawCanvas();
        statusLabel.setText("Создан полигон (" + xs.length + " вершин).");
    }

    private Shape buildDecoratedPolygon(Polygon base) {
        Shape result = base;
        if (useFill) {
            result = new FillDecorator(result, primaryColor);
        }
        if (useBorder) {
            result = new BorderDecorator(result, settings.getBorderColor(), settings.getBorderWidth());
        }
        if (useShadow) {
            result = new ShadowDecorator(result);
        }
        return result;
    }

    private void applyPropertyChangeToSelected() {
        Object selected = drawing.getSelectedObject();
        if (selected instanceof Shape oldShape) {
            Polygon base = ShapeDecorator.extractBasePolygon(oldShape);
            Shape newShape = buildDecoratedPolygon(base);
            history.executeCommand(new ChangePropertyCommand(drawing, oldShape, newShape));
            updateHistoryButtons();
            redrawCanvas();
            statusLabel.setText("Оформление векторной фигуры изменено.");
        } else if (selected instanceof Pixel pixel) {
            history.executeCommand(new ChangePropertyCommand(pixel, primaryColor));
            updateHistoryButtons();
            redrawCanvas();
            statusLabel.setText("Цвет растрового элемента изменен.");
        }
    }

    private void moveSelectedObject(double dx, double dy) {
        Object selected = drawing.getSelectedObject();
        if (selected == null) {
            statusLabel.setText("Сначала выберите объект инструментом 'Выбор'!");
            return;
        }
        history.executeCommand(new MoveObjectCommand(selected, dx, dy));
        updateHistoryButtons();
        redrawCanvas();
        statusLabel.setText("Объект перемещен на (" + dx + ", " + dy + ").");
    }

    private void deleteSelectedObject() {
        Object selected = drawing.getSelectedObject();
        if (selected == null) {
            statusLabel.setText("Сначала выберите объект инструментом 'Выбор'!");
            return;
        }
        history.executeCommand(new DeleteObjectCommand(drawing, selected));
        updateHistoryButtons();
        redrawCanvas();
        statusLabel.setText("Выбранный объект удален.");
    }

    private void performUndo() {
        if (history.undo()) {
            updateHistoryButtons();
            redrawCanvas();
            statusLabel.setText("Действие отменено (Undo).");
        }
    }

    private void performRedo() {
        if (history.redo()) {
            updateHistoryButtons();
            redrawCanvas();
            statusLabel.setText("Действие повторено (Redo).");
        }
    }

    private void createNewDrawing() {
        drawing = new Drawing();
        history.clear();
        draftX.clear();
        draftY.clear();
        updateHistoryButtons();
        redrawCanvas();
        statusLabel.setText("Создан новый пустой рисунок.");
    }

    private void saveDrawingDialog(Stage stage) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Сохранить рисунок");
        FileChooser.ExtensionFilter serFilter = new FileChooser.ExtensionFilter(
                Format.STANDARD_BINARY.getDescription(), "*" + Format.STANDARD_BINARY.getExtension());
        FileChooser.ExtensionFilter gzdFilter = new FileChooser.ExtensionFilter(
                Format.COMPRESSED_GZIP.getDescription(), "*" + Format.COMPRESSED_GZIP.getExtension());
        chooser.getExtensionFilters().addAll(serFilter, gzdFilter);
        chooser.setSelectedExtensionFilter(serFilter);

        File file = chooser.showSaveDialog(stage);
        if (file != null) {
            Format chosenFormat = (chooser.getSelectedExtensionFilter() == gzdFilter)
                    ? Format.COMPRESSED_GZIP
                    : Format.STANDARD_BINARY;
            try {
                storage.save(drawing, file, chosenFormat);
                statusLabel.setText("Рисунок успешно сохранен: " + file.getName());
            } catch (IOException ex) {
                showErrorAlert("Ошибка сохранения", "Не удалось сохранить файл:\n" + ex.getMessage());
            }
        }
    }

    private void openDrawingDialog(Stage stage) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Открыть рисунок");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Файлы рисунков (*.ser, *.gzd)", "*.ser", "*.gzd", "*.*")
        );

        File file = chooser.showOpenDialog(stage);
        if (file != null) {
            try {
                drawing = storage.load(file);
                history.clear();
                updateHistoryButtons();
                redrawCanvas();
                statusLabel.setText("Рисунок загружен: " + file.getName() + " (объектов: " + drawing.getTotalObjectCount() + ")");
            } catch (IOException ex) {
                // FR-3.13: Обработка некорректного файла без падения программы
                showErrorAlert("Ошибка открытия файла",
                        "Невозможно открыть выбранный файл (возможно, он поврежден или имеет неверный формат).\nДетали: " + ex.getMessage());
                statusLabel.setText("Ошибка чтения файла. Программа продолжает работу.");
            }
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

        // FR-3.4: Визуальное выделение выбранного объекта
        Object selected = drawing.getSelectedObject();
        if (selected instanceof Shape s) {
            double[] xs = s.getXPoints();
            double[] ys = s.getYPoints();
            gc.setFill(Color.DODGERBLUE);
            for (int i = 0; i < s.getVertexCount(); i++) {
                gc.fillRect(xs[i] - 4, ys[i] - 4, 8, 8);
            }
        } else if (selected instanceof Pixel p) {
            gc.setStroke(Color.DODGERBLUE);
            gc.setLineWidth(2.0);
            gc.strokeRect(p.getX() - 10, p.getY() - 10, 20, 20);
        }

        // Отрисовка черновых вершин полигона
        if (!draftX.isEmpty()) {
            gc.setFill(Color.DARKORANGE);
            gc.setStroke(Color.DARKORANGE);
            gc.setLineWidth(1.5);
            for (int i = 0; i < draftX.size(); i++) {
                double px = draftX.get(i);
                double py = draftY.get(i);
                gc.fillOval(px - 4, py - 4, 8, 8);
                if (i > 0) {
                    gc.strokeLine(draftX.get(i - 1), draftY.get(i - 1), px, py);
                }
            }
        }
    }
}