package tool;

import factory.PixelFactory;
import model.Drawing;
import model.Settings;

/**
 * Контекст редактора, передаваемый инструментам рисования.
 */
public interface ToolContext {
    Drawing getDrawing();
    Settings getSettings();
    PixelFactory getPixelFactory();
    void saveState();
    void requestRedraw();
    void setStatus(String message);
}
