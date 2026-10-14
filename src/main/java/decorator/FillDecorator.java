package decorator;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import model.vector.Shape;

public class FillDecorator extends ShapeDecorator {
    private final Color fillColor;

    public FillDecorator(Shape decoratedShape, Color fillColor) {
        super(decoratedShape);
        this.fillColor = fillColor;
    }

    @Override
    public void draw(GraphicsContext gc) {
        super.draw(gc); // Вызов следующего объекта в цепочке
        if (gc != null) {
            gc.setFill(fillColor);
            gc.fillPolygon(getXPoints(), getYPoints(), getVertexCount());
        }
    }

    public Color getFillColor() { return fillColor; }
}