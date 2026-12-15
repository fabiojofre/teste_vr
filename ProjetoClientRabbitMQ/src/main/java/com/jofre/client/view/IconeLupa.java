package com.jofre.client.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.Icon;

public class IconeLupa implements Icon {

    @Override
    public void paintIcon(Component componente, Graphics grafico, int x, int y) {
        Graphics2D desenho = (Graphics2D) grafico.create();
        desenho.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        desenho.setColor(new Color(35, 35, 35));
        desenho.setStroke(new BasicStroke(1.7f));
        desenho.drawOval(x + 1, y + 1, 9, 9);
        desenho.drawLine(x + 9, y + 9, x + 14, y + 14);
        desenho.dispose();
    }

    @Override
    public int getIconWidth() {
        return 16;
    }

    @Override
    public int getIconHeight() {
        return 16;
    }
}
