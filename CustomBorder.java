package ATM_GUI;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.LineBorder;
import java.awt.*;

public class CustomBorder {
    public static Border createCompoundBorder() {
        Border emptyBorder = BorderFactory.createEmptyBorder(20, 20, 20, 20);
        Border lineBorder = BorderFactory.createLineBorder(Color.DARK_GRAY, 2);
        return BorderFactory.createCompoundBorder(lineBorder, emptyBorder);
    }

    public static Border createCustomBorder(int top, int left, int bottom, int right, int thickness) {
        Border emptyBorder = BorderFactory.createEmptyBorder(top, left, bottom, right);
        Border lineBorder = BorderFactory.createLineBorder(Color.DARK_GRAY, thickness);
        return BorderFactory.createCompoundBorder(lineBorder, emptyBorder);
    }
}
