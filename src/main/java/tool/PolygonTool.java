package tool;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import model.vector.Polygon;
import model.vector.Shape;

import java.util.ArrayList;
import java.util.List;

/**
 * Векторный инструмент создания базового полигона.
 */
public class PolygonTool implements Tool {
    private final List<Double> draftX = new ArrayList<>();
    private final List<Double> draftY = new ArrayList<>();

    @Override
    public String getName() {
        return "Полигон";
    }

    @Override
    public String getTooltip() {
        return "Векторный полигон: ЛКМ — поставить вершину (мин. 3), ПКМ — замкнуть фигуру";
    }

    @Override
    public void onMousePressed(double x, double y, boolean isSecondaryClick, int clickCount, ToolContext ctx) {
        if (isSecondaryClick || clickCount == 2) {
            finishPolygon(ctx);
            return;
        }
        draftX.add(x);
        draftY.add(y);
        ctx.setStatus("Вершина " + draftX.size() + " добавлена (ПКМ — замкнуть полигон)");
        ctx.requestRedraw();
    }

    public Shape finishPolygon(ToolContext ctx) {
        if (draftX.size() < 3) {
            ctx.setStatus("Для создания полигона необходимо минимум 3 вершины!");
            return null;
        }

        double[] xs = draftX.stream().mapToDouble(Double::doubleValue).toArray();
        double[] ys = draftY.stream().mapToDouble(Double::doubleValue).toArray();

        ctx.saveState();
        Polygon poly = new Polygon(xs, ys);
        ctx.getDrawing().addObject(poly);
        ctx.getDrawing().setSelectedShape(poly);

        draftX.clear();
        draftY.clear();
        ctx.requestRedraw();
        ctx.setStatus("Создан полигон (" + xs.length + " вершин).");
        return poly;
    }

    public int getDraftVertexCount() {
        return draftX.size();
    }

    @Override
    public void onDeactivate(ToolContext ctx) {
        draftX.clear();
        draftY.clear();
    }

    @Override
    public void drawOverlay(GraphicsContext gc) {
        if (gc == null || draftX.isEmpty()) return;
        gc.setFill(Color.DARKORANGE);
        gc.setStroke(Color.DARKORANGE);
        gc.setLineWidth(1.5);
        for (int i = 0; i < draftX.size(); i++) {
            double px = draftX.get(i);
            double py = draftY.get(i);
            gc.fillOval(px - 4, py - 4, 8, 8);
            if (i > 0) {
                gc.strokeLine(draftX.get(i - 1), draftY.get(i - 1), px, py);
            }
        }
    }
}
