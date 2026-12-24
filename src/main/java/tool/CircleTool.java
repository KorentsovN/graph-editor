package tool;

import factory.PixelFactory.ToolType;

public class CircleTool extends RasterTool {
    public CircleTool() {
        super(ToolType.CIRCLE);
    }

    @Override
    public String getName() {
        return "Круг";
    }

    @Override
    public String getTooltip() {
        return "Растровая круглая кисть";
    }
}
