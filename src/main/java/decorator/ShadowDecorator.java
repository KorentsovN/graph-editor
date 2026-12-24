package decorator;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import model.SerializableColor;
import model.vector.Shape;

public class ShadowDecorator extends ShapeDecorator {
    private static final long serialVersionUID = 1L;

    private double offsetX;
    private double offsetY;
    private final SerializableColor shadowColor;

    public ShadowDecorator(Shape decoratedShape, double offsetX, double offsetY, Color shadowColor) {
        super(decoratedShape);
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.shadowColor = SerializableColor.fromFx(shadowColor);
    }

    public ShadowDecorator(Shape decoratedShape) {
        this(decoratedShape, 8.0, 8.0, Color.rgb(0, 0, 0, 0.35));
    }

    @Override
    public void draw(GraphicsContext gc) {
        if (gc != null) {
            double[] xs = getXPoints();
            double[] ys = getYPoints();
            double[] shadowXs = new double[xs.length];
            double[] shadowYs = new double[ys.length];
            for (int i = 0; i < xs.length; i++) {
                shadowXs[i] = xs[i] + offsetX;
                shadowYs[i] = ys[i] + offsetY;
            }
            gc.setFill(shadowColor.toFx());
            gc.fillPolygon(shadowXs, shadowYs, getVertexCount());
        }
        super.draw(gc);
    }

    @Override
    public void setShadowOffset(double offsetX, double offsetY) {
        this.offsetX = offsetX;
        this.offsetY = offsetY;
    }

    public double getOffsetX() { return offsetX; }
    public double getOffsetY() { return offsetY; }
    public Color getShadowColor() { return shadowColor.toFx(); }
}
