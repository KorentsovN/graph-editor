package decorator;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import model.vector.Shape;

public class BorderDecorator extends ShapeDecorator {
    private final Color borderColor;
    private final double borderWidth;

    public BorderDecorator(Shape decoratedShape, Color borderColor, double borderWidth) {
        super(decoratedShape);
        this.borderColor = borderColor;
        this.borderWidth = borderWidth;
    }

    @Override
    public void draw(GraphicsContext gc) {
        super.draw(gc);
        if (gc != null) {
            gc.setStroke(borderColor);
            gc.setLineWidth(borderWidth);
            gc.strokePolygon(getXPoints(), getYPoints(), getVertexCount());
        }
    }

    public Color getBorderColor() { return borderColor; }
    public double getBorderWidth() { return borderWidth; }
}