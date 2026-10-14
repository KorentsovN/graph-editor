package model;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Point extends Pixel {
    private final double size;

    public Point(double x, double y, Color color, double size) {
        super(x, y, color);
        this.size = Math.max(1.0, size);
    }

    public Point(double x, double y, Color color) {
        this(x, y, color, 2.0);
    }

    @Override
    public void draw(GraphicsContext gc) {
        if (gc == null) return;
        gc.setFill(color);
        gc.fillRect(x - size / 2, y - size / 2, size, size);
    }

    public double getSize() { return size; }
}