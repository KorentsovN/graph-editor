package model;

import javafx.scene.paint.Color;

import java.io.Serializable;

/**
 * Сериализуемое представление цвета JavaFX (для сохранения в .ser и Memento).
 */
public class SerializableColor implements Serializable {
    private static final long serialVersionUID = 1L;

    private final double r;
    private final double g;
    private final double b;
    private final double a;

    public SerializableColor(double r, double g, double b, double a) {
        this.r = r;
        this.g = g;
        this.b = b;
        this.a = a;
    }

    public static SerializableColor fromFx(Color c) {
        if (c == null) {
            return new SerializableColor(0, 0, 0, 1);
        }
        return new SerializableColor(c.getRed(), c.getGreen(), c.getBlue(), c.getOpacity());
    }

    public Color toFx() {
        return new Color(r, g, b, a);
    }
}
