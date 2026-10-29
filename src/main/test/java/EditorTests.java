import factory.PixelFactory;
import factory.PixelFactory.ToolType;
import javafx.scene.paint.Color;
import model.Circle;
import model.Pixel;
import model.Point;
import model.Square;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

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
    @DisplayName("T2: Unit Circle — создать круг, параметры корректны")
    void testCircleCreation() {
        Circle c = new Circle(10, 20, Color.BLUE, 5.0);
        assertEquals(10, c.getX());
        assertEquals(20, c.getY());
        assertEquals(5.0, c.getRadius());
    }

    @Test
    @DisplayName("T3: Unit Square — создать квадрат, параметры корректны")
    void testSquareCreation() {
        Square s = new Square(30, 40, Color.GREEN, 8.0);
        assertEquals(30, s.getX());
        assertEquals(40, s.getY());
        assertEquals(8.0, s.getSize());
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
        assertInstanceOf(Point.class, factory.createPixel(ToolType.POINT, 1, 1, Color.RED)); // T5
        assertInstanceOf(Circle.class, factory.createPixel(ToolType.CIRCLE, 2, 2, Color.RED)); // T6
        assertInstanceOf(Square.class, factory.createPixel(ToolType.SQUARE, 3, 3, Color.RED)); // T7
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
        assertTrue(storage.contains(p1)); // T9

        storage.add(p2);
        assertEquals(2, storage.size()); // T10

        storage.clear();
        assertTrue(storage.isEmpty()); // T11
    }

    @Test
    @DisplayName("T12-T14: Unit координаты — (0,0), отрицательные, предельные значения")
    void testCoordinatesEdgeCases() {
        Pixel pZero = factory.createPixel(ToolType.POINT, 0.0, 0.0, Color.BLACK);
        assertEquals(0.0, pZero.getX()); // T12
        assertEquals(0.0, pZero.getY());

        Pixel pNegative = factory.createPixel(ToolType.POINT, -100.5, -250.0, Color.BLACK);
        assertEquals(-100.5, pNegative.getX()); // T13
        assertEquals(-250.0, pNegative.getY());

        Pixel pMax = factory.createPixel(ToolType.POINT, Double.MAX_VALUE, Double.MAX_VALUE, Color.BLACK);
        assertEquals(Double.MAX_VALUE, pMax.getX()); // T14
    }

    @Test
    @DisplayName("T15: Integration — редактор + Factory (инструмент создает объект в модели)")
    void testEditorIntegration() {
        ToolType selected = ToolType.CIRCLE;
        Pixel created = factory.createPixel(selected, 150, 150, Color.GREEN);
        storage.add(created);

        assertEquals(1, storage.size());
        assertInstanceOf(Circle.class, storage.get(0));
    }
}