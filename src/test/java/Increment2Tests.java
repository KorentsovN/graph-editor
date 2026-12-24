import decorator.*;
import factory.PixelFactory;
import factory.PixelFactory.ToolType;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import memento.MementoHistory;
import model.Circle;
import model.Drawing;
import model.Pixel;
import model.Point;
import model.Settings;
import model.Square;
import model.vector.Polygon;
import model.vector.Shape;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tool.PolygonTool;
import tool.Tool;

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
    @DisplayName("T2-03, T2-19: FR-2.3, FR-2.12 Выбор инструмента полигона и наличие подсказки")
    void testPolygonToolSelectionAndTooltip() {
        Tool polygonTool = new PolygonTool();
        assertEquals("Полигон", polygonTool.getName());
        assertNotNull(polygonTool.getTooltip());
        assertFalse(polygonTool.getTooltip().isBlank());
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
        assertEquals(Color.GRAY, shadowed.getShadowColor());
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
    @DisplayName("T2-11, T2-12: Интеграционный — создание полигона и прямое оборачивание декораторами")
    void testPolygonToolAndDirectDecoratorStacking() {
        Drawing drawing = new Drawing();
        Settings settings = new Settings();
        EditorTests.TestToolContext ctx = new EditorTests.TestToolContext(
                drawing, settings, new MementoHistory(), new PixelFactory());

        PolygonTool tool = new PolygonTool();
        tool.onMousePressed(10, 10, false, 1, ctx);
        tool.onMousePressed(90, 10, false, 1, ctx);
        tool.onMousePressed(50, 80, false, 1, ctx);
        assertEquals(3, tool.getDraftVertexCount());

        tool.onMousePressed(50, 80, true, 1, ctx);
        assertEquals(0, tool.getDraftVertexCount());
        assertEquals(1, drawing.getShapes().size());

        Shape created = drawing.getSelectedShape();
        assertInstanceOf(Polygon.class, created);

        // Прямое оборачивание несколькими декораторами (включая Заливка + Контур)
        Shape wrapped = new TransparencyDecorator(
                new ShadowDecorator(
                        new BorderDecorator(
                                new FillDecorator(created, Color.CORAL),
                                Color.NAVY, 3.0),
                        12.0, 12.0, Color.GRAY),
                0.75);
        drawing.replaceShape(created, wrapped);

        assertSame(wrapped, drawing.getSelectedShape());
        TransparencyDecorator trans = assertInstanceOf(TransparencyDecorator.class, drawing.getShapes().get(0));
        assertEquals(0.75, trans.getOpacity(), 1e-6);
        ShadowDecorator shadow = assertInstanceOf(ShadowDecorator.class, trans.getDecoratedShape());
        assertEquals(12.0, shadow.getOffsetX(), 1e-6);
        BorderDecorator border = assertInstanceOf(BorderDecorator.class, shadow.getDecoratedShape());
        assertEquals(Color.NAVY, border.getBorderColor());
        FillDecorator fill = assertInstanceOf(FillDecorator.class, border.getDecoratedShape());
        assertEquals(Color.CORAL, fill.getFillColor());
    }

    @Test
    @DisplayName("Многократное применение декоратора одного типа на один объект")
    void testStackingSameDecoratorMultipleTimes() {
        Shape base = new Polygon(new double[]{0, 60, 30}, new double[]{0, 0, 50});
        Shape doubleBorder = new BorderDecorator(
                new BorderDecorator(
                        new FillDecorator(base, Color.CRIMSON),
                        Color.BLACK, 6.0),
                Color.GOLD, 2.0);

        BorderDecorator outer = assertInstanceOf(BorderDecorator.class, doubleBorder);
        assertEquals(Color.GOLD, outer.getBorderColor());
        BorderDecorator inner = assertInstanceOf(BorderDecorator.class, outer.getDecoratedShape());
        assertEquals(Color.BLACK, inner.getBorderColor());
        FillDecorator fill = assertInstanceOf(FillDecorator.class, inner.getDecoratedShape());
        assertEquals(Color.CRIMSON, fill.getFillColor());
        assertDoesNotThrow(() -> doubleBorder.draw(null));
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

    @Test
    @DisplayName("T2-20: Приёмочный — одновременное присутствие растровых и векторных объектов в одном рисунке")
    void testMixedRasterAndVectorInSameDrawing() {
        Drawing drawing = new Drawing();
        drawing.addObject(new Point(5, 5, Color.RED, 3));
        drawing.addObject(new Circle(20, 20, Color.GREEN, 10));
        drawing.addObject(new FillDecorator(new Polygon(new double[]{30, 70, 50}, new double[]{30, 30, 80}), Color.BLUE));

        assertEquals(2, drawing.getPixels().size());
        assertEquals(1, drawing.getShapes().size());
        assertEquals(3, drawing.getTotalObjectCount());
        assertDoesNotThrow(() -> drawing.draw(null));
    }

    @Test
    @DisplayName("Двустороннее изменение толщины контура, смещения тени и прозрачности через ползунки")
    void testBidirectionalDecoratorParameterUpdates() {
        Shape base = new Polygon(new double[]{0, 80, 40}, new double[]{0, 0, 70});
        FillDecorator fill = new FillDecorator(base, Color.RED);
        BorderDecorator border = new BorderDecorator(fill, Color.BLACK, 2.0);
        ShadowDecorator shadow = new ShadowDecorator(border, 8.0, 8.0, Color.GRAY);
        TransparencyDecorator trans = new TransparencyDecorator(shadow, 0.7);

        // Увеличиваем и уменьшаем толщину контура
        trans.setBorderWidth(12.0);
        assertEquals(12.0, border.getBorderWidth(), 1e-6);
        trans.setBorderWidth(1.5);
        assertEquals(1.5, border.getBorderWidth(), 1e-6);

        // Увеличиваем и уменьшаем смещение тени
        trans.setShadowOffset(20.0, 20.0);
        assertEquals(20.0, shadow.getOffsetX(), 1e-6);
        assertEquals(20.0, shadow.getOffsetY(), 1e-6);
        trans.setShadowOffset(3.0, 3.0);
        assertEquals(3.0, shadow.getOffsetX(), 1e-6);

        // Уменьшаем и увеличиваем непрозрачность
        trans.setOpacity(0.2);
        assertEquals(0.2, trans.getOpacity(), 1e-6);
        trans.setOpacity(0.95);
        assertEquals(0.95, trans.getOpacity(), 1e-6);

        // При двух вложенных BorderDecorator обновляется внешний слой
        BorderDecorator outerBorder = new BorderDecorator(border, Color.BLUE, 4.0);
        outerBorder.setBorderWidth(9.0);
        assertEquals(9.0, outerBorder.getBorderWidth(), 1e-6);
        assertEquals(1.5, border.getBorderWidth(), 1e-6);
    }
}
