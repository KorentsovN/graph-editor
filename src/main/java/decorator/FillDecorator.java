package decorator;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import model.SerializableColor;
import model.vector.Shape;

public class FillDecorator extends ShapeDecorator {
    private static final long serialVersionUID = 1L;

    private final SerializableColor fillColor;

    public FillDecorator(Shape decoratedShape, Color fillColor) {
        super(decoratedShape);
        this.fillColor = SerializableColor.fromFx(fillColor);
    }

    @Override
    public void draw(GraphicsContext gc) {
        super.draw(gc);
        if (gc == null) return;
        gc.setFill(fillColor.toFx());
        gc.fillPolygon(getXPoints(), getYPoints(), getVertexCount());
    }

    public Color getFillColor() { return fillColor.toFx(); }
}
