package decorator;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import model.SerializableColor;
import model.vector.Shape;

public class BorderDecorator extends ShapeDecorator {
    private static final long serialVersionUID = 1L;

    private final SerializableColor borderColor;
    private double borderWidth;

    public BorderDecorator(Shape decoratedShape, Color borderColor, double borderWidth) {
        super(decoratedShape);
        this.borderColor = SerializableColor.fromFx(borderColor);
        this.borderWidth = Math.max(1.0, borderWidth);
    }

    @Override
    public void draw(GraphicsContext gc) {
        super.draw(gc);
        if (gc == null) return;
        gc.setStroke(borderColor.toFx());
        gc.setLineWidth(borderWidth);
        gc.setLineJoin(StrokeLineJoin.ROUND);
        gc.setLineCap(StrokeLineCap.ROUND);
        gc.strokePolygon(getXPoints(), getYPoints(), getVertexCount());
    }

    @Override
    public void setBorderWidth(double borderWidth) {
        this.borderWidth = Math.max(1.0, borderWidth);
    }

    public Color getBorderColor() { return borderColor.toFx(); }
    public double getBorderWidth() { return borderWidth; }
}
