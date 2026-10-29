import decorator.*;
import factory.PixelFactory;
import factory.PixelFactory.ToolType;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import model.Circle;
import model.Pixel;
import model.Point;
import model.Square;
import model.vector.Polygon;
import model.vector.Shape;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class Increment2Tests {

    @Test
    @DisplayName("T2-01: FR-2.1 Создание полигона с заданными вершинами (>= 3)")
    void testPolygonCreation() {
        double[] xs = {10, 50, 30};
        double[] ys = {10, 10, 60};
        Polygon polygon = new Polygon(xs, ys);

        assertEquals(3, polygon.getVertexCount());
        assertArrayEquals(xs, polygon.getXPoints());
        assertArrayEquals(ys, polygon.getYPoints());
    }

    @Test
    @DisplayName("T2-01 (Негативный): Ошибка при создании полигона менее чем с 3 вершинами")
    void testPolygonLessThanThreeVerticesThrows() {
        assertThrows(IllegalArgumentException.class, () ->
                new Polygon(new double[]{10, 20}, new double[]{10, 20}));
    }

    @Test
    @DisplayName("T2-02: FR-2.2 Передача полигона на отрисовку без ошибок")
    void testPolygonDraw() {
        Polygon polygon = new Polygon(new double[]{0, 40, 20}, new double[]{0, 0, 40});
        assertDoesNotThrow(() -> polygon.draw(null));
    }

    @Test
    @DisplayName("T2-04: FR-2.4 Применение FillDecorator")
    void testFillDecorator() {
        Shape poly = new Polygon(new double[]{0, 10, 5}, new double[]{0, 0, 10});
        FillDecorator filled = new FillDecorator(poly, Color.RED);

        assertEquals(Color.RED, filled.getFillColor());
        assertDoesNotThrow(() -> filled.draw(null));
    }

    @Test
    @DisplayName("T2-05: FR-2.5 Применение BorderDecorator")
    void testBorderDecorator() {
        Shape poly = new Polygon(new double[]{0, 10, 5}, new double[]{0, 0, 10});
        BorderDecorator bordered = new BorderDecorator(poly, Color.BLUE, 3.5);

        assertEquals(Color.BLUE, bordered.getBorderColor());
        assertEquals(3.5, bordered.getBorderWidth());
        assertDoesNotThrow(() -> bordered.draw(null));
    }

    @Test
    @DisplayName("T2-06: FR-2.6 Применение ShadowDecorator")
    void testShadowDecorator() {
        Shape poly = new Polygon(new double[]{0, 10, 5}, new double[]{0, 0, 10});
        ShadowDecorator shadowed = new ShadowDecorator(poly, 5.0, 6.0, Color.GRAY);

        assertEquals(5.0, shadowed.getOffsetX());
        assertEquals(6.0, shadowed.getOffsetY());
        assertDoesNotThrow(() -> shadowed.draw(null));
    }

    @Test
    @DisplayName("T2-07, T2-08, T2-13: Комбинирование и изменение порядка декораторов")
    void testDecoratorCombinationsAndOrder() {
        Shape base = new Polygon(new double[]{0, 20, 20, 0}, new double[]{0, 0, 20, 20});

        Shape combo1 = new ShadowDecorator(
                new BorderDecorator(
                        new FillDecorator(base, Color.GREEN), Color.BLACK, 2.0));
        assertDoesNotThrow(() -> combo1.draw(null));
        assertEquals(4, combo1.getVertexCount());

        Shape combo2 = new FillDecorator(new ShadowDecorator(base), Color.YELLOW);
        assertDoesNotThrow(() -> combo2.draw(null));
    }

    @Test
    @DisplayName("T2-09 (Архитектурный): Проверка сквозной передачи вызова по цепочке декораторов")
    void testDecoratorCallChainPropagation() {
        List<String> callLog = new ArrayList<>();

        Shape trackedBase = new Polygon(new double[]{0, 10, 5}, new double[]{0, 0, 10}) {
            @Override
            public void draw(GraphicsContext gc) {
                super.draw(gc);
                callLog.add("Polygon");
            }
        };

        Shape fill = new FillDecorator(trackedBase, Color.RED) {
            @Override
            public void draw(GraphicsContext gc) {
                callLog.add("FillDecorator");
                super.draw(gc);
            }
        };

        Shape border = new BorderDecorator(fill, Color.BLACK, 2.0) {
            @Override
            public void draw(GraphicsContext gc) {
                callLog.add("BorderDecorator");
                super.draw(gc);
            }
        };

        Shape shadow = new ShadowDecorator(border) {
            @Override
            public void draw(GraphicsContext gc) {
                callLog.add("ShadowDecorator");
                super.draw(gc);
            }
        };

        shadow.draw(null);

        assertEquals(List.of("ShadowDecorator", "BorderDecorator", "FillDecorator", "Polygon"), callLog);
    }

    @Test
    @DisplayName("T2-10 (Архитектурный): Расширяемость — подключение TransparencyDecorator без изменения Polygon")
    void testExtensibilityWithTransparencyDecorator() {
        Shape poly = new Polygon(new double[]{0, 50, 25}, new double[]{0, 0, 50});
        Shape decorated = new TransparencyDecorator(new FillDecorator(poly, Color.PURPLE), 0.5);

        assertEquals(3, decorated.getVertexCount());
        assertDoesNotThrow(() -> decorated.draw(null));
    }

    @Test
    @DisplayName("T2-16, T2-17, T2-18 (Регрессионные): Сохранность работы фабрики и растровых фигур Инкремента 1")
    void testIncrement1Regression() {
        PixelFactory factory = new PixelFactory();
        List<Pixel> rasterElements = new ArrayList<>();

        rasterElements.add(factory.createPixel(ToolType.POINT, 5, 5, Color.RED));
        rasterElements.add(factory.createPixel(ToolType.CIRCLE, 10, 10, Color.BLUE));
        rasterElements.add(factory.createPixel(ToolType.SQUARE, 15, 15, Color.GREEN));

        assertEquals(3, rasterElements.size());
        assertInstanceOf(Point.class, rasterElements.get(0));
        assertInstanceOf(Circle.class, rasterElements.get(1));
        assertInstanceOf(Square.class, rasterElements.get(2));

        rasterElements.clear();
        assertTrue(rasterElements.isEmpty());
    }
}