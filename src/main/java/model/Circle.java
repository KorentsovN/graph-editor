package model;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Circle extends Pixel {
    private static final long serialVersionUID = 1L;
    private final double radius;
    private final double lineWidth;

    public Circle(double x, double y, Color color, double radius, double lineWidth) {
        super(x, y, color);
        this.radius = Math.max(0.5, radius);
        this.lineWidth = Math.max(0.0, lineWidth);
    }

    public Circle(double x, double y, Color color, double radius) {
        this(x, y, color, radius, 2.0);
    }

    public Circle(double x, double y, Color color) {
        this(x, y, color, 5.0, 2.0);
    }

    @Override
    public void draw(GraphicsContext gc) {
        if (gc == null) return;
        Color fxColor = getColor();
        gc.setFill(fxColor);
        gc.fillOval(x - radius, y - radius, radius * 2, radius * 2);

        if (lineWidth > 0) {
            gc.setStroke(fxColor.darker());
            gc.setLineWidth(lineWidth);
            gc.strokeOval(x - radius, y - radius, radius * 2, radius * 2);
        }
    }

    @Override
    public boolean contains(double px, double py) {
        double hitR = Math.max(6.0, radius + lineWidth / 2.0);
        return Math.hypot(px - x, py - y) <= hitR;
    }

    @Override
    public void drawSelection(GraphicsContext gc) {
        if (gc == null) return;
        double r = radius + lineWidth / 2.0 + 4.0;
        gc.setStroke(Color.DODGERBLUE);
        gc.setLineWidth(2.0);
        gc.strokeRect(x - r, y - r, r * 2, r * 2);
    }

    public double getRadius() { return radius; }
    public double getLineWidth() { return lineWidth; }
}
