package model;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public abstract class Pixel implements GraphicElement {
    private static final long serialVersionUID = 1L;

    protected double x;
    protected double y;
    protected SerializableColor color;

    public Pixel(double x, double y, Color color) {
        this.x = x;
        this.y = y;
        this.color = SerializableColor.fromFx(color);
    }

    @Override
    public abstract void draw(GraphicsContext gc);

    @Override
    public void move(double dx, double dy) {
        this.x += dx;
        this.y += dy;
    }

    @Override
    public boolean contains(double px, double py) {
        return Math.hypot(px - x, py - y) <= 10.0;
    }

    @Override
    public void addTo(Drawing drawing) {
        drawing.addPixel(this);
    }

    @Override
    public boolean removeFrom(Drawing drawing) {
        return drawing.removePixel(this);
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public Color getColor() { return color.toFx(); }
    public void setColor(Color color) { this.color = SerializableColor.fromFx(color); }
}
