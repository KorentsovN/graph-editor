package command;

import model.Drawing;

public class CreateObjectCommand implements Command {
    private final Drawing drawing;
    private final Object targetObject;

    public CreateObjectCommand(Drawing drawing, Object targetObject) {
        this.drawing = drawing;
        this.targetObject = targetObject;
    }

    @Override
    public void execute() {
        drawing.addObject(targetObject);
    }

    @Override
    public void undo() {
        drawing.removeObject(targetObject);
    }
}