package tool;

import factory.PixelFactory.ToolType;

public class PointTool extends RasterTool {
    public PointTool() {
        super(ToolType.POINT);
    }

    @Override
    public String getName() {
        return "Точка";
    }

    @Override
    public String getTooltip() {
        return "Растровый карандаш: рисование точками";
    }
}
