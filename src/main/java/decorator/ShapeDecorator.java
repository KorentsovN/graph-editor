package decorator;

import javafx.scene.canvas.GraphicsContext;
import model.vector.Polygon;
import model.vector.Shape;

public abstract class ShapeDecorator implements Shape {
    private static final long serialVersionUID = 1L;

    protected final Shape decoratedShape;

    public ShapeDecorator(Shape decoratedShape) {
        if (decoratedShape == null) {
            throw new IllegalArgumentException("Декорируемая фигура не может быть null");
        }
        this.decoratedShape = decoratedShape;
    }

    @Override
    public void draw(GraphicsContext gc) {
        decoratedShape.draw(gc);
    }

    @Override
    public double[] getXPoints() { return decoratedShape.getXPoints(); }

    @Override
    public double[] getYPoints() { return decoratedShape.getYPoints(); }

    @Override
    public int getVertexCount() { return decoratedShape.getVertexCount(); }

    @Override
    public boolean contains(double x, double y) { return decoratedShape.contains(x, y); }

    @Override
    public void move(double dx, double dy) { decoratedShape.move(dx, dy); }

    public Shape getDecoratedShape() { return decoratedShape; }

    public static Polygon extractBasePolygon(Shape shape) {
        Shape current = shape;
        while (current instanceof ShapeDecorator decorator) {
            current = decorator.getDecoratedShape();
        }
        return (Polygon) current;
    }
}