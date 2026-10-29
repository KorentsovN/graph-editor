package ui;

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
import javafx.scene.input.MouseButton;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import model.Pixel;
import model.vector.Polygon;
import model.vector.Shape;

import java.util.ArrayList;
import java.util.List;

public class GraphEditorApp extends Application {
    public enum EditorMode {
        RASTER_POINT, RASTER_CIRCLE, RASTER_SQUARE,
        VECTOR_POLYGON, SELECT_VECTOR
    }

    private final List<Pixel> pixels = new ArrayList<>();
    private final List<Shape> shapes = new ArrayList<>();
    private final PixelFactory pixelFactory = new PixelFactory();

    private final List<Double> draftX = new ArrayList<>();
    private final List<Double> draftY = new ArrayList<>();

    private EditorMode currentMode = EditorMode.RASTER_POINT;
    private Shape selectedShape = null;

    private Color primaryColor = Color.RED;
    private Color borderColor = Color.BLACK;
    private double brushSize = 10.0;
    private double borderWidth = 2.0;

    private boolean useFill = true;
    private boolean useBorder = true;
    private boolean useShadow = false;

    private Canvas canvas;
    private GraphicsContext gc;
    private Label statusLabel;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("GraphEditor — Инкремент 1 и 2 (Растровый + Векторный редактор)");

        canvas = new Canvas(920, 520);
        gc = canvas.getGraphicsContext2D();

        ToggleGroup modeGroup = new ToggleGroup();

        RadioButton rbPoint = createToolRadio("Точка", modeGroup, EditorMode.RASTER_POINT,
                "Растровый инструмент: рисование точками при движении мыши");
        rbPoint.setSelected(true);

        RadioButton rbCircle = createToolRadio("Круг", modeGroup, EditorMode.RASTER_CIRCLE,
                "Растровый инструмент: рисование круглой кистью");

        RadioButton rbSquare = createToolRadio("Квадрат", modeGroup, EditorMode.RASTER_SQUARE,
                "Растровый инструмент: рисование квадратной кистью");

        RadioButton rbPolygon = createToolRadio("Полигон", modeGroup, EditorMode.VECTOR_POLYGON,
                "Векторный инструмент: ЛКМ — добавить вершину (мин. 3), ПКМ — замкнуть полигон");

        RadioButton rbSelect = createToolRadio("Выбор фигуры", modeGroup, EditorMode.SELECT_VECTOR,
                "Кликните внутри векторного полигона для изменения его свойств или удаления");

        Slider sizeSlider = new Slider(1, 50, brushSize);
        sizeSlider.setPrefWidth(100);
        sizeSlider.setTooltip(new Tooltip("Размер растровой кисти (1-50 px)"));
        Label sizeLabel = new Label("10 px");
        sizeSlider.valueProperty().addListener((obs, oldV, newV) -> {
            brushSize = newV.doubleValue();
            sizeLabel.setText(String.format("%.0f px", brushSize));
        });

        Button btnFinishPoly = new Button("Завершить полигон");
        btnFinishPoly.setTooltip(new Tooltip("Создать векторную фигуру из отмеченных точек (не менее 3 вершин)"));
        btnFinishPoly.setOnAction(e -> finishDraftPolygon());

        Button btnDeleteShape = new Button("Удалить фигуру");
        btnDeleteShape.setTooltip(new Tooltip("Удалить выбранный векторный полигон с рабочей области"));
        btnDeleteShape.setOnAction(e -> deleteSelectedShape());

        Button btnClearAll = new Button("Очистить всё");
        btnClearAll.setTooltip(new Tooltip("Очистить холст от всех растровых и векторных элементов"));
        btnClearAll.setOnAction(e -> {
            pixels.clear();
            shapes.clear();
            draftX.clear();
            draftY.clear();
            selectedShape = null;
            redrawCanvas();
        });

        HBox topRow1 = new HBox(10,
                new Label("Инструмент:"), rbPoint, rbCircle, rbSquare,
                new Separator(), rbPolygon, btnFinishPoly,
                new Separator(), rbSelect, btnDeleteShape,
                new Separator(), btnClearAll
        );
        topRow1.setAlignment(Pos.CENTER_LEFT);
        topRow1.setPadding(new Insets(8));

        ColorPicker fillPicker = new ColorPicker(primaryColor);
        fillPicker.setTooltip(new Tooltip("Основной цвет кисти и заливки полигона (FillDecorator)"));
        fillPicker.setOnAction(e -> {
            primaryColor = fillPicker.getValue();
            updateSelectedShapeDecorators();
        });

        CheckBox cbFill = new CheckBox("Заливка");
        cbFill.setSelected(useFill);
        cbFill.setTooltip(new Tooltip("Применить декоратор заливки (FillDecorator) к полигону"));
        cbFill.setOnAction(e -> {
            useFill = cbFill.isSelected();
            updateSelectedShapeDecorators();
        });

        CheckBox cbBorder = new CheckBox("Контур");
        cbBorder.setSelected(useBorder);
        cbBorder.setTooltip(new Tooltip("Применить декоратор границы (BorderDecorator) к полигону"));
        cbBorder.setOnAction(e -> {
            useBorder = cbBorder.isSelected();
            updateSelectedShapeDecorators();
        });

        ColorPicker borderPicker = new ColorPicker(borderColor);
        borderPicker.setTooltip(new Tooltip("Цвет контура векторной фигуры"));
        borderPicker.setOnAction(e -> {
            borderColor = borderPicker.getValue();
            updateSelectedShapeDecorators();
        });

        Slider borderSlider = new Slider(1, 15, borderWidth);
        borderSlider.setPrefWidth(80);
        borderSlider.setTooltip(new Tooltip("Толщина линии контура полигона"));
        borderSlider.valueProperty().addListener((obs, oldV, newV) -> {
            borderWidth = newV.doubleValue();
            updateSelectedShapeDecorators();
        });

        CheckBox cbShadow = new CheckBox("Тень");
        cbShadow.setSelected(useShadow);
        cbShadow.setTooltip(new Tooltip("Применить декоратор падающей тени (ShadowDecorator)"));
        cbShadow.setOnAction(e -> {
            useShadow = cbShadow.isSelected();
            updateSelectedShapeDecorators();
        });

        HBox topRow2 = new HBox(12,
                new Label("Цвет/Заливка:"), fillPicker,
                new Label("Кисть:"), sizeSlider, sizeLabel,
                new Separator(),
                new Label("Декораторы полигона:"), cbFill, cbBorder, borderPicker,
                new Label("Толщина:"), borderSlider, cbShadow
        );
        topRow2.setAlignment(Pos.CENTER_LEFT);
        topRow2.setPadding(new Insets(4, 8, 8, 8));

        statusLabel = new Label("Готов к работе. Выберите инструмент.");
        statusLabel.setPadding(new Insets(5, 10, 5, 10));

        setupCanvasMouseHandlers();

        VBox topContainer = new VBox(topRow1, new Separator(), topRow2, new Separator());
        BorderPane root = new BorderPane();
        root.setTop(topContainer);
        root.setCenter(canvas);
        root.setBottom(statusLabel);

        redrawCanvas();

        Scene scene = new Scene(root, 960, 640);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private RadioButton createToolRadio(String text, ToggleGroup group, EditorMode mode, String tooltipText) {
        RadioButton rb = new RadioButton(text);
        rb.setToggleGroup(group);
        rb.setTooltip(new Tooltip(tooltipText));
        rb.setOnAction(e -> {
            currentMode = mode;
            draftX.clear();
            draftY.clear();
            if (mode != EditorMode.SELECT_VECTOR) {
                selectedShape = null;
            }
            redrawCanvas();
            statusLabel.setText("Режим: " + text);
        });
        return rb;
    }

    private void setupCanvasMouseHandlers() {
        canvas.setOnMousePressed(e -> {
            if (currentMode == EditorMode.RASTER_POINT ||
                    currentMode == EditorMode.RASTER_CIRCLE ||
                    currentMode == EditorMode.RASTER_SQUARE) {
                addRasterPixel(e.getX(), e.getY());
            } else if (currentMode == EditorMode.VECTOR_POLYGON) {
                if (e.getButton() == MouseButton.SECONDARY || e.getClickCount() == 2) {
                    finishDraftPolygon();
                } else if (e.getButton() == MouseButton.PRIMARY) {
                    draftX.add(e.getX());
                    draftY.add(e.getY());
                    statusLabel.setText("Добавлена вершина " + draftX.size() + " (ПКМ или кнопка 'Завершить полигон' для создания)");
                    redrawCanvas();
                }
            } else if (currentMode == EditorMode.SELECT_VECTOR) {
                selectShapeAt(e.getX(), e.getY());
            }
        });

        canvas.setOnMouseDragged(e -> {
            if (currentMode == EditorMode.RASTER_POINT ||
                    currentMode == EditorMode.RASTER_CIRCLE ||
                    currentMode == EditorMode.RASTER_SQUARE) {
                addRasterPixel(e.getX(), e.getY());
            }
        });
    }

    private void addRasterPixel(double x, double y) {
        ToolType tool = switch (currentMode) {
            case RASTER_POINT -> ToolType.POINT;
            case RASTER_CIRCLE -> ToolType.CIRCLE;
            case RASTER_SQUARE -> ToolType.SQUARE;
            default -> ToolType.POINT;
        };
        Pixel p = pixelFactory.createPixel(tool, x, y, primaryColor, brushSize);
        pixels.add(p);
        p.draw(gc);
    }

    private void finishDraftPolygon() {
        if (draftX.size() < 3) {
            statusLabel.setText("Ошибка: Для полигона нужно отметить не менее 3 вершин!");
            return;
        }
        double[] xs = draftX.stream().mapToDouble(Double::doubleValue).toArray();
        double[] ys = draftY.stream().mapToDouble(Double::doubleValue).toArray();

        Shape poly = new Polygon(xs, ys);
        poly = applyConfiguredDecorators(poly);

        shapes.add(poly);
        selectedShape = poly;
        draftX.clear();
        draftY.clear();
        statusLabel.setText("Полигон создан (" + xs.length + " вершин).");
        redrawCanvas();
    }

    public Shape applyConfiguredDecorators(Shape basePolygon) {
        Shape decorated = basePolygon;
        if (useFill) {
            decorated = new FillDecorator(decorated, primaryColor);
        }
        if (useBorder) {
            decorated = new BorderDecorator(decorated, borderColor, borderWidth);
        }
        if (useShadow) {
            decorated = new ShadowDecorator(decorated);
        }
        return decorated;
    }

    private void selectShapeAt(double x, double y) {
        selectedShape = null;
        for (int i = shapes.size() - 1; i >= 0; i--) {
            if (shapes.get(i).contains(x, y)) {
                selectedShape = shapes.get(i);
                break;
            }
        }
        if (selectedShape != null) {
            statusLabel.setText("Фигура выбрана. Вы можете изменить её декораторы на панели или удалить.");
        } else {
            statusLabel.setText("Фигура в точке клика не найдена.");
        }
        redrawCanvas();
    }

    private void updateSelectedShapeDecorators() {
        if (selectedShape != null && shapes.contains(selectedShape)) {
            int idx = shapes.indexOf(selectedShape);
            Polygon base = ShapeDecorator.extractBasePolygon(selectedShape);
            Shape updated = applyConfiguredDecorators(base);
            shapes.set(idx, updated);
            selectedShape = updated;
            redrawCanvas();
            statusLabel.setText("Свойства выбранной фигуры обновлены.");
        }
    }

    private void deleteSelectedShape() {
        if (selectedShape != null && shapes.remove(selectedShape)) {
            selectedShape = null;
            redrawCanvas();
            statusLabel.setText("Выбранная векторная фигура удалена.");
        } else {
            statusLabel.setText("Сначала выберите фигуру инструментом 'Выбор фигуры'!");
        }
    }

    private void redrawCanvas() {
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        for (Pixel p : pixels) {
            p.draw(gc);
        }

        for (Shape s : shapes) {
            s.draw(gc);
            if (s == selectedShape) {
                highlightSelectedShape(s);
            }
        }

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

    private void highlightSelectedShape(Shape s) {
        double[] xs = s.getXPoints();
        double[] ys = s.getYPoints();
        gc.setFill(Color.DODGERBLUE);
        for (int i = 0; i < s.getVertexCount(); i++) {
            gc.fillRect(xs[i] - 4, ys[i] - 4, 8, 8);
        }
    }
}