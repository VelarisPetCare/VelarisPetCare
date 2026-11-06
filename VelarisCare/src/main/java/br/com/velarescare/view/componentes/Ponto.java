package br.com.velarescare.view.componentes;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import javax.swing.JPanel;

/** Bolinha colorida (indicador "Aberto Agora"). */
public class Ponto extends JPanel {

    private Color cor = Tema.VERDE;

    public Ponto() {
        setOpaque(false);
    }

    public Color getCor() {
        return cor;
    }

    public void setCor(Color cor) {
        this.cor = cor;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suavizar(g);
        g2.setColor(cor);
        g2.fill(new Ellipse2D.Double(0, 0, getWidth() - 1, getHeight() - 1));
        g2.dispose();
    }
}
