import command.*;
import decorator.*;
import factory.PixelFactory;
import factory.PixelFactory.ToolType;
import javafx.scene.paint.Color;
import model.*;
import model.vector.Polygon;
import model.vector.Shape;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import storage.DrawingStorage;
import storage.DrawingStorage.Format;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class Increment3Tests {
    private Drawing drawing;
    private CommandHistory history;
    private DrawingStorage storage;
    private PixelFactory pixelFactory;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        drawing = new Drawing();
        history = new CommandHistory();
        storage = new DrawingStorage();
        pixelFactory = new PixelFactory();
    }

    @Test
    @DisplayName("T3-01, T3-02, T3-03, T3-14: Создание Drawing, добавление и удаление растровых и векторных объектов")
    void testDrawingAddRemoveAndMixedObjects() {
        Pixel point = pixelFactory.createPixel(ToolType.POINT, 10, 20, Color.RED);
        Shape poly = new Polygon(new double[]{0, 50, 25}, new double[]{0, 0, 50});

        drawing.addObject(point);
        drawing.addObject(poly);

        assertEquals(2, drawing.getTotalObjectCount()); // T3-01, T3-02, T3-14
        assertTrue(drawing.getAllObjects().contains(point));
        assertTrue(drawing.getAllObjects().contains(poly));

        drawing.removeObject(point); // T3-03
        assertEquals(1, drawing.getTotalObjectCount());
        assertFalse(drawing.getAllObjects().contains(point));
    }

    @Test
    @DisplayName("T3-04: Выбор объекта на рабочей области по координатам")
    void testSelectObjectInDrawing() {
        Shape poly = new Polygon(new double[]{10, 100, 100, 10}, new double[]{10, 10, 100, 100});
        drawing.addObject(poly);

        Object selected = drawing.selectObjectAt(50, 50);
        assertEquals(poly, selected);
        assertEquals(poly, drawing.getSelectedObject());
    }

    @Test
    @DisplayName("T3-05, T3-06, T3-21 – T3-25: Полная проверка стека Undo / Redo")
    void testUndoRedoScenarios() {
        Pixel p1 = new Point(10, 10, Color.RED);
        Pixel p2 = new Circle(30, 30, Color.BLUE, 8);

        // T3-21: Создать объект -> Undo -> Объект удален
        history.executeCommand(new CreateObjectCommand(drawing, p1));
        assertEquals(1, drawing.getTotalObjectCount());
        history.undo();
        assertEquals(0, drawing.getTotalObjectCount());

        // T3-22: Создать -> Undo -> Redo -> Объект восстановлен
        history.redo();
        assertEquals(1, drawing.getTotalObjectCount());

        // T3-23: Создать два объекта -> Undo -> Отменяется только последнее действие
        history.executeCommand(new CreateObjectCommand(drawing, p2));
        assertEquals(2, drawing.getTotalObjectCount());
        history.undo();
        assertEquals(1, drawing.getTotalObjectCount());
        assertTrue(drawing.getPixels().contains(p1));
        assertFalse(drawing.getPixels().contains(p2));

        // T3-25: Undo -> новое действие -> История Redo очищается
        assertTrue(history.canRedo());
        history.executeCommand(new CreateObjectCommand(drawing, new Square(50, 50, Color.GREEN, 10)));
        assertFalse(history.canRedo());

        // T3-24: Изменить свойство -> Undo -> Предыдущее свойство восстановлено
        history.executeCommand(new ChangePropertyCommand(p1, Color.YELLOW));
        assertEquals(Color.YELLOW, p1.getColor());
        history.undo();
        assertEquals(Color.RED, p1.getColor());
    }

    @Test
    @DisplayName("T3-07: Изменение настроек Settings")
    void testSettingsUpdate() {
        Settings settings = new Settings();
        settings.setBackgroundColor(Color.LIGHTGRAY);
        settings.setBorderColor(Color.DARKBLUE);
        settings.setBorderWidth(4.5);

        assertEquals(Color.LIGHTGRAY, settings.getBackgroundColor());
        assertEquals(Color.DARKBLUE, settings.getBorderColor());
        assertEquals(4.5, settings.getBorderWidth());
    }

    @Test
    @DisplayName("T3-08: Очистка / создание нового рисунка")
    void testNewDrawingClearsObjects() {
        drawing.addObject(new Point(1, 2, Color.BLACK));
        drawing.clear();
        assertEquals(0, drawing.getTotalObjectCount());
    }

    @Test
    @DisplayName("T3-09, T3-10, T3-11, T3-12, T3-15 – T3-20: Сохранение и загрузка со всеми свойствами и форматами")
    void testSaveAndLoadPreservesAllProperties() throws IOException {
        // T3-15: Точка
        Point savedPoint = new Point(15.5, 25.5, Color.CRIMSON, 4.0);
        // T3-16, T3-17, T3-18, T3-19: Полигон + Заливка + Контур + Тень
        double[] xs = {10.0, 60.0, 35.0};
        double[] ys = {10.0, 10.0, 70.0};
        Polygon basePoly = new Polygon(xs, ys);
        FillDecorator fill = new FillDecorator(basePoly, Color.CORNFLOWERBLUE);
        BorderDecorator border = new BorderDecorator(fill, Color.DARKGREEN, 3.5);
        ShadowDecorator shadow = new ShadowDecorator(border, 7.0, 9.0, Color.GRAY);

        drawing.addObject(savedPoint);
        drawing.addObject(shadow);

        // Проверяем оба формата (FR-3.10)
        File serFile = tempDir.resolve("test_drawing.ser").toFile();
        File gzdFile = tempDir.resolve("test_drawing.gzd").toFile();

        storage.save(drawing, serFile, Format.STANDARD_BINARY);
        storage.save(drawing, gzdFile, Format.COMPRESSED_GZIP);

        assertTrue(serFile.exists());
        assertTrue(gzdFile.exists());

        Drawing loaded = storage.load(gzdFile);
        assertEquals(2, loaded.getTotalObjectCount()); // T3-20

        // Проверка точки (T3-15)
        Pixel restoredPixel = loaded.getPixels().get(0);
        assertEquals(15.5, restoredPixel.getX(), 1e-4);
        assertEquals(25.5, restoredPixel.getY(), 1e-4);
        assertEquals(Color.CRIMSON.getRed(), restoredPixel.getColor().getRed(), 1e-4);

        // Проверка полигона и цепочки декораторов (T3-16, T3-17, T3-18, T3-19)
        Shape restoredShape = loaded.getShapes().get(0);
        assertArrayEquals(xs, restoredShape.getXPoints());
        assertArrayEquals(ys, restoredShape.getYPoints());

        assertInstanceOf(ShadowDecorator.class, restoredShape);
        ShadowDecorator restoredShadow = (ShadowDecorator) restoredShape;
        assertEquals(7.0, restoredShadow.getOffsetX());
        assertEquals(9.0, restoredShadow.getOffsetY());

        BorderDecorator restoredBorder = (BorderDecorator) restoredShadow.getDecoratedShape();
        assertEquals(3.5, restoredBorder.getBorderWidth());
        assertEquals(Color.DARKGREEN.getGreen(), restoredBorder.getBorderColor().getGreen(), 1e-4);

        FillDecorator restoredFill = (FillDecorator) restoredBorder.getDecoratedShape();
        assertEquals(Color.CORNFLOWERBLUE.getBlue(), restoredFill.getFillColor().getBlue(), 1e-4);
    }

    @Test
    @DisplayName("T3-13 (Негативный): Открытие поврежденного файла выбрасывает контролируемое IOException")
    void testCorruptedFileHandling() throws IOException {
        Path corruptedPath = tempDir.resolve("corrupted.ser");
        Files.writeString(corruptedPath, "NOT_A_VALID_BINARY_STREAM_DATA");

        IOException ex = assertThrows(IOException.class, () -> storage.load(corruptedPath.toFile()));
        assertNotNull(ex.getMessage());
    }

    @Test
    @DisplayName("R3-01 – R3-09: Регрессионные тесты всех трех инкрементов")
    void testFullRegressionSuite() {
        assertInstanceOf(Point.class, pixelFactory.createPixel(ToolType.POINT, 1, 1, Color.BLACK)); // R3-01
        assertInstanceOf(Circle.class, pixelFactory.createPixel(ToolType.CIRCLE, 2, 2, Color.BLACK)); // R3-02
        assertInstanceOf(Square.class, pixelFactory.createPixel(ToolType.SQUARE, 3, 3, Color.BLACK)); // R3-03

        Shape poly = new Polygon(new double[]{0, 10, 5}, new double[]{0, 0, 10}); // R3-05
        Shape decorated = new ShadowDecorator(
                new BorderDecorator(
                        new FillDecorator(poly, Color.RED), Color.BLACK, 2.0)); // R3-06, R3-07, R3-08, R3-09

        assertEquals(3, decorated.getVertexCount());
        assertDoesNotThrow(() -> decorated.draw(null));
    }
}