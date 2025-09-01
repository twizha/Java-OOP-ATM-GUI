package ATM_GUI;

import javax.swing.*;
import java.awt.*;

public class HeaderPanel extends JPanel {
    public HeaderPanel() {
        setBorder(CustomBorder.createCompoundBorder());
        JLabel headerLabel = new JLabel("ATM", JLabel.CENTER);
        headerLabel.setFont(new Font("Bookman Old Style", Font.BOLD, 40));
        setBackground(Color.decode("#1750AB"));
        add(headerLabel);
    }
}
