package br.com.velarescare.view.componentes;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JPanel;

/** Painel de cantos arredondados com sombra suave, usado nos cards. */
public class Cartao extends JPanel {

    private Color cor = Tema.CARTAO;
    private int raio = 12;

    public Cartao() {
        setOpaque(false);
        setLayout(null);
    }

    public Color getCor() {
        return cor;
    }

    public void setCor(Color cor) {
        this.cor = cor;
        repaint();
    }

    public int getRaio() {
        return raio;
    }

    public void setRaio(int raio) {
        this.raio = raio;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suavizar(g);
        int w = getWidth() - 3, h = getHeight() - 3;
        for (int i = 3; i >= 1; i--) { // sombra
            g2.setColor(new Color(40, 20, 70, 14));
            g2.fill(new RoundRectangle2D.Double(i - 1, i, w, h, raio, raio));
        }
        g2.setColor(cor);
        g2.fill(new RoundRectangle2D.Double(0, 0, w, h, raio, raio));
        g2.dispose();
    }
}
