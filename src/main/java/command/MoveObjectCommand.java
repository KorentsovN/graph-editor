package command;

import model.Pixel;
import model.vector.Shape;

public class MoveObjectCommand implements Command {
    private final Object targetObject;
    private final double dx;
    private final double dy;

    public MoveObjectCommand(Object targetObject, double dx, double dy) {
        this.targetObject = targetObject;
        this.dx = dx;
        this.dy = dy;
    }

    @Override
    public void execute() {
        moveBy(dx, dy);
    }

    @Override
    public void undo() {
        moveBy(-dx, -dy);
    }

    private void moveBy(double deltaX, double deltaY) {
        if (targetObject instanceof Pixel pixel) {
            pixel.move(deltaX, deltaY);
        } else if (targetObject instanceof Shape shape) {
            shape.move(deltaX, deltaY);
        }
    }
}