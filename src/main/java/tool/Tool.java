package tool;

import javafx.scene.canvas.GraphicsContext;

/**
 * Общий интерфейс инструментов рисования и выделения (пункт 3* методички).
 */
public interface Tool {
    String getName();
    String getTooltip();

    void onMousePressed(double x, double y, boolean isSecondaryClick, int clickCount, ToolContext ctx);

    default void onMouseDragged(double x, double y, ToolContext ctx) {}

    default void onMouseReleased(double x, double y, ToolContext ctx) {}

    default void onDeactivate(ToolContext ctx) {}

    default void drawOverlay(GraphicsContext gc) {}
}
