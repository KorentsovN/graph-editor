package factory;

import javafx.scene.paint.Color;
import model.Circle;
import model.Pixel;
import model.Point;
import model.Square;

public class PixelFactory {
    public enum ToolType {
        POINT,
        CIRCLE,
        SQUARE
    }

    public static final double DEFAULT_SIZE = 10.0;

    /**
     * Создание элемента с явным указанием размера кисти
     */
    public Pixel createPixel(ToolType tool, double x, double y, Color color, double size) {
        if (tool == null) {
            throw new IllegalArgumentException("Инструмент не может быть null");
        }
        return switch (tool) {
            case POINT -> new Point(x, y, color, size);
            case CIRCLE -> new Circle(x, y, color, size / 2.0); // radius = size / 2
            case SQUARE -> new Square(x, y, color, size);
        };
    }

    public Pixel createPixel(ToolType tool, double x, double y, Color color) {
        return createPixel(tool, x, y, color, DEFAULT_SIZE);
    }
}