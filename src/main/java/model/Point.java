package model;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Point extends Pixel {
    private static final long serialVersionUID = 1L;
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
        gc.setFill(getColor());
        gc.fillRect(x - size / 2, y - size / 2, size, size);
    }

    @Override
    public boolean contains(double px, double py) {
        double half = Math.max(5.0, size / 2.0);
        return Math.abs(px - x) <= half && Math.abs(py - y) <= half;
    }

    @Override
    public void drawSelection(GraphicsContext gc) {
        if (gc == null) return;
        double half = Math.max(6.0, size / 2.0 + 4.0);
        gc.setStroke(Color.DODGERBLUE);
        gc.setLineWidth(2.0);
        gc.strokeRect(x - half, y - half, half * 2, half * 2);
    }

    public double getSize() { return size; }
}
