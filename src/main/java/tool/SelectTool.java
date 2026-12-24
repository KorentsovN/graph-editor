package tool;

import model.GraphicElement;

/**
 * Инструмент выбора и перетаскивания объектов мышью с сохранением снимка в MementoHistory.
 */
public class SelectTool implements Tool {
    private boolean dragging = false;
    private boolean movedDuringDrag = false;
    private GraphicElement dragTarget = null;
    private double lastDragX;
    private double lastDragY;

    @Override
    public String getName() {
        return "Выбор";
    }

    @Override
    public String getTooltip() {
        return "Клик по объекту для выбора, перетаскивания мышью, оформления декораторами или удаления";
    }

    @Override
    public void onMousePressed(double x, double y, boolean isSecondaryClick, int clickCount, ToolContext ctx) {
        if (isSecondaryClick) return;

        GraphicElement selected = ctx.getDrawing().selectObjectAt(x, y);
        if (selected == null) {
            ctx.setStatus("В точке клика объектов нет.");
            resetDrag();
            ctx.requestRedraw();
            return;
        }
        ctx.setStatus("Объект выбран: " + selected.getClass().getSimpleName());
        dragging = true;
        movedDuringDrag = false;
        dragTarget = selected;
        lastDragX = x;
        lastDragY = y;
        ctx.requestRedraw();
    }

    @Override
    public void onMouseDragged(double x, double y, ToolContext ctx) {
        if (!dragging || dragTarget == null) return;
        double stepX = x - lastDragX;
        double stepY = y - lastDragY;
        if (Math.abs(stepX) <= 1e-6 && Math.abs(stepY) <= 1e-6) return;

        if (!movedDuringDrag) {
            ctx.saveState();
            movedDuringDrag = true;
        }
        dragTarget.move(stepX, stepY);
        lastDragX = x;
        lastDragY = y;
        ctx.requestRedraw();
    }

    @Override
    public void onMouseReleased(double x, double y, ToolContext ctx) {
        resetDrag();
        ctx.requestRedraw();
    }

    @Override
    public void onDeactivate(ToolContext ctx) {
        resetDrag();
        ctx.getDrawing().setSelectedObject(null);
    }

    private void resetDrag() {
        dragging = false;
        movedDuringDrag = false;
        dragTarget = null;
    }
}
