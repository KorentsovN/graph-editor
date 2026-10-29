package command;

import model.Drawing;

public class DeleteObjectCommand implements Command {
    private final Drawing drawing;
    private final Object targetObject;

    public DeleteObjectCommand(Drawing drawing, Object targetObject) {
        this.drawing = drawing;
        this.targetObject = targetObject;
    }

    @Override
    public void execute() {
        drawing.removeObject(targetObject);
    }

    @Override
    public void undo() {
        drawing.addObject(targetObject);
    }
}