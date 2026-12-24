import factory.PixelFactory;
import factory.PixelFactory.ToolType;
import javafx.scene.paint.Color;
import memento.MementoHistory;
import model.Circle;
import model.Drawing;
import model.Pixel;
import model.Point;
import model.Settings;
import model.Square;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tool.CircleTool;
import tool.PointTool;
import tool.SquareTool;
import tool.ToolContext;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class EditorTests {
    private PixelFactory factory;
    private List<Pixel> storage;

    @BeforeEach
    void setUp() {
        factory = new PixelFactory();
        storage = new ArrayList<>();
    }

    @Test
    @DisplayName("T1: Unit Point — создать точку, координаты корректны")
    void testPointCreation() {
        Point p = new Point(12.5, 24.5, Color.RED);
        assertEquals(12.5, p.getX());
        assertEquals(24.5, p.getY());
        assertEquals(Color.RED, p.getColor());
    }

    @Test
    @DisplayName("T2: Unit Circle — создать круг, параметры (включая lineWidth) корректны")
    void testCircleCreation() {
        Circle c = new Circle(10, 20, Color.BLUE, 5.0);
        assertEquals(10, c.getX());
        assertEquals(20, c.getY());
        assertEquals(5.0, c.getRadius());
        assertEquals(2.0, c.getLineWidth());

        Circle cCustom = new Circle(15, 25, Color.GREEN, 8.0, 0.0);
        assertEquals(8.0, cCustom.getRadius());
        assertEquals(0.0, cCustom.getLineWidth());
    }

    @Test
    @DisplayName("T3: Unit Square — создать квадрат, параметры (включая arcSize и rotationAngle) корректны")
    void testSquareCreation() {
        Square s = new Square(30, 40, Color.GREEN, 8.0);
        assertEquals(30, s.getX());
        assertEquals(40, s.getY());
        assertEquals(8.0, s.getSize());
        assertEquals(3.0, s.getArcSize());
        assertEquals(0.0, s.getRotationAngle());

        Square sCustom = new Square(50, 60, Color.ORANGE, 20.0, 6.0, 45.0);
        assertEquals(20.0, sCustom.getSize());
        assertEquals(6.0, sCustom.getArcSize());
        assertEquals(45.0, sCustom.getRotationAngle());
    }

    @Test
    @DisplayName("T4: Unit полиморфизм — обработать List<Pixel> через общий тип")
    void testPolymorphism() {
        storage.add(new Point(0, 0, Color.BLACK));
        storage.add(new Circle(10, 10, Color.RED));
        storage.add(new Square(20, 20, Color.BLUE));

        for (Pixel pixel : storage) {
            assertNotNull(pixel);
            assertNotNull(pixel.getColor());
        }
        assertEquals(3, storage.size());
    }

    @Test
    @DisplayName("T5-T7: Unit Factory — запросить POINT, CIRCLE, SQUARE")
    void testFactoryCreation() {
        assertInstanceOf(Point.class, factory.createPixel(ToolType.POINT, 1, 1, Color.RED));
        assertInstanceOf(Circle.class, factory.createPixel(ToolType.CIRCLE, 2, 2, Color.RED));
        assertInstanceOf(Square.class, factory.createPixel(ToolType.SQUARE, 3, 3, Color.RED));
    }

    @Test
    @DisplayName("T8: Unit Factory — неизвестный тип (null) вызывает исключение")
    void testFactoryUnknownType() {
        assertThrows(IllegalArgumentException.class, () ->
                factory.createPixel(null, 0, 0, Color.RED));
    }

    @Test
    @DisplayName("T9-T11: Unit коллекция — добавление, размер, очистка")
    void testCollectionManagement() {
        Pixel p1 = factory.createPixel(ToolType.POINT, 10, 10, Color.BLACK);
        Pixel p2 = factory.createPixel(ToolType.CIRCLE, 20, 20, Color.BLACK);

        storage.add(p1);
        assertTrue(storage.contains(p1));

        storage.add(p2);
        assertEquals(2, storage.size());

        storage.clear();
        assertTrue(storage.isEmpty());
    }

    @Test
    @DisplayName("T12-T14: Unit координаты — (0,0), отрицательные, предельные значения")
    void testCoordinatesEdgeCases() {
        Pixel pZero = factory.createPixel(ToolType.POINT, 0.0, 0.0, Color.BLACK);
        assertEquals(0.0, pZero.getX());
        assertEquals(0.0, pZero.getY());

        Pixel pNegative = factory.createPixel(ToolType.POINT, -100.5, -250.0, Color.BLACK);
        assertEquals(-100.5, pNegative.getX());
        assertEquals(-250.0, pNegative.getY());

        Pixel pMax = factory.createPixel(ToolType.POINT, Double.MAX_VALUE, Double.MAX_VALUE, Color.BLACK);
        assertEquals(Double.MAX_VALUE, pMax.getX());
    }

    @Test
    @DisplayName("T15: Integration — редактор + Factory + Tool (инструмент создает объект в модели)")
    void testEditorIntegrationAndTools() {
        Drawing drawing = new Drawing();
        Settings settings = new Settings();
        settings.setPrimaryColor(Color.GREEN);
        settings.setDefaultBrushSize(24.0);
        settings.setCircleLineWidth(3.5);
        settings.setSquareArcSize(8.0);
        settings.setSquareRotationAngle(30.0);

        MementoHistory history = new MementoHistory();
        ToolContext ctx = new TestToolContext(drawing, settings, history, factory);

        new PointTool().onMousePressed(10, 10, false, 1, ctx);
        new CircleTool().onMousePressed(50, 50, false, 1, ctx);
        new SquareTool().onMousePressed(100, 100, false, 1, ctx);

        assertEquals(3, drawing.getTotalObjectCount());
        assertEquals(3, history.getUndoSize());
        assertInstanceOf(Point.class, drawing.getPixels().get(0));
        Circle c = assertInstanceOf(Circle.class, drawing.getPixels().get(1));
        assertEquals(12.0, c.getRadius());
        assertEquals(3.5, c.getLineWidth());

        Square sq = assertInstanceOf(Square.class, drawing.getPixels().get(2));
        assertEquals(24.0, sq.getSize());
        assertEquals(8.0, sq.getArcSize());
        assertEquals(30.0, sq.getRotationAngle());
    }

    @Test
    @DisplayName("Геометрический hit-testing (contains) для Point, Circle и повернутого Square")
    void testRasterHitTesting() {
        Point pt = new Point(100, 100, Color.BLACK, 20.0);
        assertTrue(pt.contains(108, 108));
        assertFalse(pt.contains(115, 115));

        Circle circle = new Circle(200, 200, Color.RED, 25.0, 4.0);
        assertTrue(circle.contains(220, 200));
        assertFalse(circle.contains(240, 200));

        Square rotated = new Square(300, 300, Color.BLUE, 20.0, 0.0, 45.0);
        assertTrue(rotated.contains(312, 300));
        assertFalse(rotated.contains(310, 310));
    }

    static class TestToolContext implements ToolContext {
        private final Drawing drawing;
        private final Settings settings;
        private final MementoHistory history;
        private final PixelFactory factory;

        TestToolContext(Drawing drawing, Settings settings, MementoHistory history, PixelFactory factory) {
            this.drawing = drawing;
            this.settings = settings;
            this.history = history;
            this.factory = factory;
        }

        @Override public Drawing getDrawing() { return drawing; }
        @Override public Settings getSettings() { return settings; }
        @Override public PixelFactory getPixelFactory() { return factory; }
        @Override public void saveState() { history.saveState(drawing); }
        @Override public void requestRedraw() {}
        @Override public void setStatus(String message) {}
    }
}
