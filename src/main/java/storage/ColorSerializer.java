package storage;

import javafx.scene.paint.Color;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public final class ColorSerializer {
    private ColorSerializer() {}

    public static void writeColor(ObjectOutputStream out, Color color) throws IOException {
        if (color == null) {
            out.writeBoolean(false);
        } else {
            out.writeBoolean(true);
            out.writeDouble(color.getRed());
            out.writeDouble(color.getGreen());
            out.writeDouble(color.getBlue());
            out.writeDouble(color.getOpacity());
        }
    }

    public static Color readColor(ObjectInputStream in) throws IOException {
        boolean exists = in.readBoolean();
        if (!exists) return Color.BLACK;
        double r = in.readDouble();
        double g = in.readDouble();
        double b = in.readDouble();
        double a = in.readDouble();
        return new Color(r, g, b, a);
    }
}