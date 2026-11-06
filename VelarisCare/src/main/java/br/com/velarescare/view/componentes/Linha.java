package br.com.velarescare.view.componentes;

import java.awt.Color;
import java.awt.Graphics;
import javax.swing.JPanel;

/** Divisor horizontal fino. */
public class Linha extends JPanel {

    public Linha() {
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        g.setColor(new Color(0xB9B6C4));
        g.fillRect(0, 0, getWidth(), 1);
    }
}
