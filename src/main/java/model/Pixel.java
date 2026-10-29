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

    public void move(double dx, double dy) {
        this.x += dx;
        this.y += dy;
    }

    public boolean contains(double px, double py) {
        return Math.hypot(px - x, py - y) <= 10.0;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public Color getColor() { return color; }
    public void setColor(Color color) { this.color = color; }
}