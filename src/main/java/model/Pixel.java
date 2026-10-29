package model;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public abstract class Pixel {
    protected double x;
    protected double y;
    protected Color color;

    public Pixel(double x, double y, Color color) {
        this.x = x;
        this.y = y;
        this.color = color;
    }

    public abstract void draw(GraphicsContext gc);

    public double getX() { return x; }
    public double getY() { return y; }
    public Color getColor() { return color; }
}