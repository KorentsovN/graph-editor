import decorator.*;
import factory.PixelFactory;
import factory.PixelFactory.ToolType;
import javafx.scene.paint.Color;
import memento.MementoHistory;
import model.*;
import model.vector.Polygon;
import model.vector.Shape;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import storage.DrawingStorage;
import tool.SelectTool;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class Increment3Tests {
    private Drawing drawing;
    private MementoHistory history;
    private DrawingStorage storage;
    private PixelFactory pixelFactory;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        drawing = new Drawing();
        history = new MementoHistory();
        storage = new DrawingStorage();
        pixelFactory = new PixelFactory();
    }

    @Test
    @DisplayName("T3-01 – T3-03, T3-14: Работа с составом Drawing (добавление, удаление, смешанные объекты)")
    void testDrawingCompositionAndRemoval() {
        Point pt = new Point(10, 10, Color.RED, 4);
        Shape poly = new Polygon(new double[]{0, 40, 20}, new double[]{0, 0, 40});

        drawing.addObject(pt);
        drawing.addObject(poly);
        assertEquals(2, drawing.getTotalObjectCount());
        assertEquals(1, drawing.getPixels().size());
        assertEquals(1, drawing.getShapes().size());

        assertTrue(drawing.removeObject(pt));
        assertEquals(1, drawing.getTotalObjectCount());
        assertFalse(drawing.getPixels().contains(pt));
    }

    @Test
    @DisplayName("T3-04: Выбор объекта и перетаскивание мышью через SelectTool с Undo через MementoHistory")
    void testSelectAndDragObjectWithMementoUndo() {
        Shape poly = new FillDecorator(
                new Polygon(new double[]{10, 60, 35}, new double[]{10, 10, 60}),
                Color.BLUE);
        drawing.addObject(poly);

        Settings settings = new Settings();
        EditorTests.TestToolContext ctx = new EditorTests.TestToolContext(drawing, settings, history, pixelFactory);
        SelectTool selectTool = new SelectTool();

        selectTool.onMousePressed(35, 25, false, 1, ctx);
        assertSame(poly, drawing.getSelectedObject());
        assertSame(poly, drawing.getSelectedShape());

        selectTool.onMouseDragged(50, 45, ctx);
        selectTool.onMouseDragged(65, 65, ctx);
        selectTool.onMouseReleased(65, 65, ctx);

        assertArrayEquals(new double[]{40, 90, 65}, drawing.getShapes().get(0).getXPoints(), 1e-6);
        assertArrayEquals(new double[]{50, 50, 100}, drawing.getShapes().get(0).getYPoints(), 1e-6);
        assertEquals(1, history.getUndoSize());

        drawing = history.undo(drawing);
        assertNotNull(drawing);
        assertArrayEquals(new double[]{10, 60, 35}, drawing.getShapes().get(0).getXPoints(), 1e-6);
        assertArrayEquals(new double[]{10, 10, 60}, drawing.getShapes().get(0).getYPoints(), 1e-6);
    }

    @Test
    @DisplayName("T3-05, T3-06, T3-21 – T3-25: Полный жизненный цикл Undo / Redo через MementoHistory")
    void testMementoUndoRedoLifecycle() {
        Point p1 = new Point(10, 10, Color.RED);
        Circle p2 = new Circle(30, 30, Color.GREEN, 8.0);

        history.saveState(drawing);
        drawing.addObject(p1);

        history.saveState(drawing);
        drawing.addObject(p2);
        assertEquals(2, drawing.getTotalObjectCount());

        // T3-23: отменяется только последнее действие
        drawing = history.undo(drawing);
        assertEquals(1, drawing.getTotalObjectCount());
        assertEquals(10.0, drawing.getPixels().get(0).getX(), 1e-6);

        // T3-22: Redo восстанавливает объект
        drawing = history.redo(drawing);
        assertEquals(2, drawing.getTotalObjectCount());

        // T3-24: Наложение декоратора -> Undo восстанавливает предыдущее состояние
        Shape poly = new Polygon(new double[]{0, 40, 20}, new double[]{0, 0, 40});
        history.saveState(drawing);
        drawing.addObject(poly);

        history.saveState(drawing);
        drawing.replaceShape(poly, new FillDecorator(poly, Color.YELLOW));
        assertInstanceOf(FillDecorator.class, drawing.getShapes().get(0));

        drawing = history.undo(drawing);
        assertInstanceOf(Polygon.class, drawing.getShapes().get(0));

        // T3-25: Undo -> новое действие очищает стек Redo
        assertTrue(history.canRedo());
        history.saveState(drawing);
        drawing.clear();
        assertFalse(history.canRedo());
    }

    @Test
    @DisplayName("T3-07: Settings — валидация и применение параметров фабрикой")
    void testSettingsValidationAndUsage() {
        Settings settings = new Settings();
        settings.setBackgroundColor(Color.LIGHTGRAY);
        settings.setPrimaryColor(Color.MAGENTA);
        settings.setBorderColor(Color.DARKBLUE);
        settings.setBorderWidth(4.0);
        settings.setDefaultBrushSize(16.0);
        settings.setCircleLineWidth(5.0);
        settings.setSquareArcSize(6.0);
        settings.setSquareRotationAngle(25.0);
        settings.setOpacity(0.8);

        Pixel created = pixelFactory.createPixel(ToolType.CIRCLE, 10, 20, settings);
        Circle circle = assertInstanceOf(Circle.class, created);
        assertEquals(Color.MAGENTA, circle.getColor());
        assertEquals(8.0, circle.getRadius(), 1e-6);
        assertEquals(5.0, circle.getLineWidth(), 1e-6);

        assertThrows(IllegalArgumentException.class, () -> settings.setBackgroundColor(null));
        assertThrows(IllegalArgumentException.class, () -> settings.setBorderWidth(0));
        assertThrows(IllegalArgumentException.class, () -> settings.setOpacity(1.5));
    }

    @Test
    @DisplayName("T3-08: Очистка рисунка и восстановление через Undo")
    void testClearDrawingAndUndo() {
        drawing.addObject(new Point(1, 2, Color.RED));
        drawing.addObject(new Polygon(new double[]{0, 10, 5}, new double[]{0, 0, 10}));

        history.saveState(drawing);
        drawing.clear();
        assertEquals(0, drawing.getTotalObjectCount());

        drawing = history.undo(drawing);
        assertEquals(2, drawing.getTotalObjectCount());
    }

    @Test
    @DisplayName("T3-09 – T3-12, T3-15 – T3-20: Сохранение и загрузка (.ser) со всеми свойствами и многослойными декораторами")
    void testSaveAndLoadSerializationWithFullProperties() throws IOException {
        Point savedPoint = new Point(15.5, 25.5, Color.CRIMSON, 4.0);
        Circle savedCircle = new Circle(45.0, 55.0, Color.DARKCYAN, 11.0, 3.5);
        Square savedSquare = new Square(85.0, 95.0, Color.GOLD, 16.0, 6.0, 45.0);

        double[] xs = {10.0, 60.0, 35.0};
        double[] ys = {10.0, 10.0, 70.0};
        Shape decoratedPoly = new TransparencyDecorator(
                new ShadowDecorator(
                        new BorderDecorator(
                                new BorderDecorator(
                                        new FillDecorator(new Polygon(xs, ys), Color.CORNFLOWERBLUE),
                                        Color.DARKGREEN, 5.0),
                                Color.BLACK, 2.0),
                        7.0, 9.0, Color.GRAY),
                0.75);

        drawing.addObject(savedPoint);
        drawing.addObject(savedCircle);
        drawing.addObject(savedSquare);
        drawing.addObject(decoratedPoly);

        File file = tempDir.resolve("test_drawing.ser").toFile();
        storage.save(drawing, file);
        assertTrue(file.exists() && file.length() > 0);

        Drawing restored = storage.load(file);
        assertEquals(4, restored.getTotalObjectCount());

        Point rp = assertInstanceOf(Point.class, restored.getPixels().get(0));
        assertEquals(15.5, rp.getX(), 1e-2);
        assertEquals(25.5, rp.getY(), 1e-2);
        assertEquals(4.0, rp.getSize(), 1e-2);
        assertColorClose(Color.CRIMSON, rp.getColor());

        Circle rc = assertInstanceOf(Circle.class, restored.getPixels().get(1));
        assertEquals(11.0, rc.getRadius(), 1e-2);
        assertEquals(3.5, rc.getLineWidth(), 1e-2);
        assertColorClose(Color.DARKCYAN, rc.getColor());

        Square rsq = assertInstanceOf(Square.class, restored.getPixels().get(2));
        assertEquals(16.0, rsq.getSize(), 1e-2);
        assertEquals(6.0, rsq.getArcSize(), 1e-2);
        assertEquals(45.0, rsq.getRotationAngle(), 1e-2);

        Shape rs = restored.getShapes().get(0);
        assertArrayEquals(xs, rs.getXPoints(), 1e-2);
        assertArrayEquals(ys, rs.getYPoints(), 1e-2);

        TransparencyDecorator rt = assertInstanceOf(TransparencyDecorator.class, rs);
        assertEquals(0.75, rt.getOpacity(), 1e-2);

        ShadowDecorator rsh = assertInstanceOf(ShadowDecorator.class, rt.getDecoratedShape());
        assertEquals(7.0, rsh.getOffsetX(), 1e-2);
        assertEquals(9.0, rsh.getOffsetY(), 1e-2);
        assertColorClose(Color.GRAY, rsh.getShadowColor());

        BorderDecorator rbOuter = assertInstanceOf(BorderDecorator.class, rsh.getDecoratedShape());
        assertEquals(2.0, rbOuter.getBorderWidth(), 1e-2);
        assertColorClose(Color.BLACK, rbOuter.getBorderColor());

        BorderDecorator rbInner = assertInstanceOf(BorderDecorator.class, rbOuter.getDecoratedShape());
        assertEquals(5.0, rbInner.getBorderWidth(), 1e-2);
        assertColorClose(Color.DARKGREEN, rbInner.getBorderColor());

        FillDecorator rf = assertInstanceOf(FillDecorator.class, rbInner.getDecoratedShape());
        assertColorClose(Color.CORNFLOWERBLUE, rf.getFillColor());
    }

    @Test
    @DisplayName("T3-13 / AT3-09: Ошибка при открытии поврежденного или отсутствующего файла")
    void testCorruptedAndMissingFileThrowsIOException() throws IOException {
        Path badFile = tempDir.resolve("corrupted.ser");
        Files.writeString(badFile, "NOT_A_SERIALIZED_DRAWING");
        assertThrows(IOException.class, () -> storage.load(badFile.toFile()));

        File missingFile = tempDir.resolve("missing.ser").toFile();
        assertThrows(IOException.class, () -> storage.load(missingFile));
    }

    @Test
    @DisplayName("R3-01 – R3-09: Регрессионный тест растровых и векторных функций")
    void testRegressionIncrement1And2() {
        assertInstanceOf(Point.class, pixelFactory.createPixel(ToolType.POINT, 1, 1, Color.RED));
        assertInstanceOf(Circle.class, pixelFactory.createPixel(ToolType.CIRCLE, 2, 2, Color.GREEN));
        assertInstanceOf(Square.class, pixelFactory.createPixel(ToolType.SQUARE, 3, 3, Color.BLUE));

        Shape poly = new ShadowDecorator(
                new BorderDecorator(
                        new FillDecorator(new Polygon(new double[]{0, 10, 5}, new double[]{0, 0, 10}), Color.RED),
                        Color.BLACK, 2.0));
        assertEquals(3, poly.getVertexCount());
        assertDoesNotThrow(() -> poly.draw(null));
    }

    private static void assertColorClose(Color expected, Color actual) {
        assertNotNull(actual);
        assertEquals(expected.getRed(), actual.getRed(), 1e-2);
        assertEquals(expected.getGreen(), actual.getGreen(), 1e-2);
        assertEquals(expected.getBlue(), actual.getBlue(), 1e-2);
        assertEquals(expected.getOpacity(), actual.getOpacity(), 1e-2);
    }
}
