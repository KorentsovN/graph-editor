package model;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Square extends Pixel {
    private static final long serialVersionUID = 1L;
    private final double size;
    private final double arcSize;
    private final double rotationAngle;

    public Square(double x, double y, Color color, double size, double arcSize, double rotationAngle) {
        super(x, y, color);
        this.size = Math.max(1.0, size);
        this.arcSize = Math.max(0.0, arcSize);
        this.rotationAngle = rotationAngle;
    }

    public Square(double x, double y, Color color, double size) {
        this(x, y, color, size, 3.0, 0.0);
    }

    public Square(double x, double y, Color color) {
        this(x, y, color, 10.0, 3.0, 0.0);
    }

    @Override
    public void draw(GraphicsContext gc) {
        if (gc == null) return;
        gc.save();
        if (rotationAngle != 0.0) {
            gc.translate(x, y);
            gc.rotate(rotationAngle);
            gc.translate(-x, -y);
        }
        gc.setFill(getColor());
        gc.fillRoundRect(x - size / 2, y - size / 2, size, size, arcSize, arcSize);
        gc.restore();
    }

    @Override
    public boolean contains(double px, double py) {
        double rad = -Math.toRadians(rotationAngle);
        double dx = px - x;
        double dy = py - y;
        double lx = dx * Math.cos(rad) - dy * Math.sin(rad);
        double ly = dx * Math.sin(rad) + dy * Math.cos(rad);
        double half = Math.max(5.0, size / 2.0);
        return Math.abs(lx) <= half && Math.abs(ly) <= half;
    }

    @Override
    public void drawSelection(GraphicsContext gc) {
        if (gc == null) return;
        double half = size / 2.0 + 4.0;
        gc.setStroke(Color.DODGERBLUE);
        gc.setLineWidth(2.0);
        gc.strokeRect(x - half, y - half, half * 2, half * 2);
    }

    public double getSize() { return size; }
    public double getArcSize() { return arcSize; }
    public double getRotationAngle() { return rotationAngle; }
}
