package tool;

import factory.PixelFactory.ToolType;

public class SquareTool extends RasterTool {
    public SquareTool() {
        super(ToolType.SQUARE);
    }

    @Override
    public String getName() {
        return "Квадрат";
    }

    @Override
    public String getTooltip() {
        return "Растровая квадратная кисть";
    }
}
