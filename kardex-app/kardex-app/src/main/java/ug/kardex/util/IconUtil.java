package ug.kardex.util;

import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import javafx.scene.paint.Color;
public class IconUtil {

    /**
     * @param icon 
     * @param size
     * @param color
     * @return
     */
    public static FontAwesomeIconView createIcon(FontAwesomeIcon icon, String size, Color color) {
        FontAwesomeIconView iconView = new FontAwesomeIconView(icon);
        iconView.setSize(size);
        iconView.setFill(color);
        return iconView;
    }

    /**
     * @param icon
     * @param size
     * @return
     */
    public static FontAwesomeIconView createIcon(FontAwesomeIcon icon, String size) {
        return createIcon(icon, size, Color.WHITE);
    }

    /**
     * @param icon
     * @return
     */
    public static FontAwesomeIconView createIcon(FontAwesomeIcon icon) {
        return createIcon(icon, "1.2em");
    }
}