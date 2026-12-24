package tool;

import factory.PixelFactory.ToolType;
import model.Pixel;

/**
 * Базовый класс для растровых инструментов, создающих примитивы через PixelFactory.
 */
public abstract class RasterTool implements Tool {
    protected final ToolType toolType;

    protected RasterTool(ToolType toolType) {
        if (toolType == null) {
            throw new IllegalArgumentException("ToolType не может быть null");
        }
        this.toolType = toolType;
    }

    public ToolType getToolType() {
        return toolType;
    }

    @Override
    public void onMousePressed(double x, double y, boolean isSecondaryClick, int clickCount, ToolContext ctx) {
        if (isSecondaryClick) return;
        ctx.saveState();
        createAndAddPixel(x, y, ctx);
    }

    @Override
    public void onMouseDragged(double x, double y, ToolContext ctx) {
        createAndAddPixel(x, y, ctx);
    }

    private void createAndAddPixel(double x, double y, ToolContext ctx) {
        Pixel pixel = ctx.getPixelFactory().createPixel(toolType, x, y, ctx.getSettings());
        ctx.getDrawing().addObject(pixel);
        ctx.requestRedraw();
    }
}
