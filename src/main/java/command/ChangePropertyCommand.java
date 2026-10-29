package command;

import model.Drawing;
import model.Pixel;
import model.vector.Shape;
import javafx.scene.paint.Color;

public class ChangePropertyCommand implements Command {
    private final Drawing drawing;
    private final Shape oldShape;
    private final Shape newShape;

    private final Pixel targetPixel;
    private final Color oldColor;
    private final Color newColor;

    // Конструктор для смены декораторов векторной фигуры
    public ChangePropertyCommand(Drawing drawing, Shape oldShape, Shape newShape) {
        this.drawing = drawing;
        this.oldShape = oldShape;
        this.newShape = newShape;
        this.targetPixel = null;
        this.oldColor = null;
        this.newColor = null;
    }

    // Конструктор для смены цвета растрового элемента
    public ChangePropertyCommand(Pixel targetPixel, Color newColor) {
        this.drawing = null;
        this.oldShape = null;
        this.newShape = null;
        this.targetPixel = targetPixel;
        this.oldColor = targetPixel.getColor();
        this.newColor = newColor;
    }

    @Override
    public void execute() {
        if (drawing != null && oldShape != null && newShape != null) {
            drawing.replaceShape(oldShape, newShape);
        } else if (targetPixel != null) {
            targetPixel.setColor(newColor);
        }
    }

    @Override
    public void undo() {
        if (drawing != null && oldShape != null && newShape != null) {
            drawing.replaceShape(newShape, oldShape);
        } else if (targetPixel != null) {
            targetPixel.setColor(oldColor);
        }
    }
}