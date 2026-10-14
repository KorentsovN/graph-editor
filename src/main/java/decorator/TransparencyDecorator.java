package decorator;

import javafx.scene.canvas.GraphicsContext;
import model.vector.Shape;

public class TransparencyDecorator extends ShapeDecorator {
    private final double opacity;

    public TransparencyDecorator(Shape decoratedShape, double opacity) {
        super(decoratedShape);
        this.opacity = Math.max(0.0, Math.min(1.0, opacity));
    }

    @Override
    public void draw(GraphicsContext gc) {
        if (gc != null) {
            double prevAlpha = gc.getGlobalAlpha();
            gc.setGlobalAlpha(opacity);
            super.draw(gc);
            gc.setGlobalAlpha(prevAlpha);
        } else {
            super.draw(null);
        }
    }

    public double getOpacity() { return opacity; }
}