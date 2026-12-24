package decorator;

import javafx.scene.canvas.GraphicsContext;
import model.vector.Shape;

public class TransparencyDecorator extends ShapeDecorator {
    private static final long serialVersionUID = 1L;

    private double opacity;

    public TransparencyDecorator(Shape decoratedShape, double opacity) {
        super(decoratedShape);
        this.opacity = Math.max(0.0, Math.min(1.0, opacity));
    }

    @Override
    public void draw(GraphicsContext gc) {
        if (gc == null) {
            super.draw(null);
            return;
        }
        double prevAlpha = gc.getGlobalAlpha();
        gc.setGlobalAlpha(prevAlpha * opacity);
        super.draw(gc);
        gc.setGlobalAlpha(prevAlpha);
    }

    @Override
    public void setOpacity(double opacity) {
        this.opacity = Math.max(0.0, Math.min(1.0, opacity));
    }

    public double getOpacity() { return opacity; }
}
