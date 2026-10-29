package model;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Circle extends Pixel {
    private final double radius;

    public Circle(double x, double y, Color color, double radius) {
        super(x, y, color);
        this.radius = Math.max(0.5, radius);
    }

    public Circle(double x, double y, Color color) {
        this(x, y, color, 5.0);
    }

    @Override
    public void draw(GraphicsContext gc) {
        if (gc == null) return;
        gc.setFill(color);
        gc.fillOval(x - radius, y - radius, radius * 2, radius * 2);
    }

    public double getRadius() { return radius; }
}