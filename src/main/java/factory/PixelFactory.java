package factory;

import javafx.scene.paint.Color;
import model.Circle;
import model.Pixel;
import model.Point;
import model.Settings;
import model.Square;

public class PixelFactory {
    public enum ToolType {
        POINT,
        CIRCLE,
        SQUARE
    }

    public static final double DEFAULT_SIZE = 10.0;

    // Создание элемента с явным указанием размера кисти
    public Pixel createPixel(ToolType tool, double x, double y, Color color, double size) {
        if (tool == null) {
            throw new IllegalArgumentException("Инструмент не может быть null");
        }
        return switch (tool) {
            case POINT -> new Point(x, y, color, size);
            case CIRCLE -> new Circle(x, y, color, size / 2.0);
            case SQUARE -> new Square(x, y, color, size);
        };
    }

    public Pixel createPixel(ToolType tool, double x, double y, Color color) {
        return createPixel(tool, x, y, color, DEFAULT_SIZE);
    }

    // Создание элемента на основе пользовательских настроек
    public Pixel createPixel(ToolType tool, double x, double y, Settings settings) {
        if (tool == null) {
            throw new IllegalArgumentException("Инструмент не может быть null");
        }
        if (settings == null) {
            throw new IllegalArgumentException("Настройки не могут быть null");
        }
        return switch (tool) {
            case POINT -> new Point(x, y, settings.getPrimaryColor(), settings.getDefaultBrushSize());
            case CIRCLE -> new Circle(
                    x,
                    y,
                    settings.getPrimaryColor(),
                    settings.getDefaultBrushSize() / 2.0,
                    settings.getCircleLineWidth()
            );
            case SQUARE -> new Square(
                    x,
                    y,
                    settings.getPrimaryColor(),
                    settings.getDefaultBrushSize(),
                    settings.getSquareArcSize(),
                    settings.getSquareRotationAngle()
            );
        };
    }
}
