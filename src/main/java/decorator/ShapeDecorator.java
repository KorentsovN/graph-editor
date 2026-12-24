package decorator;

import javafx.scene.canvas.GraphicsContext;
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
    public void draw(GraphicsContext gc) { decoratedShape.draw(gc); }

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

    @Override
    public void setBorderWidth(double borderWidth) { decoratedShape.setBorderWidth(borderWidth); }

    @Override
    public void setShadowOffset(double offsetX, double offsetY) { decoratedShape.setShadowOffset(offsetX, offsetY); }

    @Override
    public void setOpacity(double opacity) { decoratedShape.setOpacity(opacity); }

    public Shape getDecoratedShape() { return decoratedShape; }
}
