package id.polmed.spacepass.view;

import java.awt.*;
import javax.swing.JPanel;

/** Panel bergradasi marun dengan hiasan lingkaran (dibuat dengan bantuan AI). */
class Gradasi extends JPanel {
    Gradasi(LayoutManager l) {
        super(l);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setPaint(new GradientPaint(0, 0, new Color(96, 30, 52), getWidth(), getHeight(), new Color(164, 72, 98)));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.setColor(new Color(255, 255, 255, 22));
        g2.fillOval(getWidth() - 170, -90, 240, 240);
        g2.fillOval(getWidth() - 290, getHeight() - 60, 150, 150);
        g2.dispose();
    }
}
