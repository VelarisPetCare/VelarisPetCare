package br.com.velarescare.view.componentes;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JButton;

/** Botão de cantos arredondados com borda escura (chips de serviço e botão principal). */
public class BotaoArredondado extends JButton {

    private Color cor = Tema.ROXO_BOTAO;
    private int raio = 12;

    public BotaoArredondado() {
        setFont(Tema.fonte(true, 11));
        setForeground(Tema.TEXTO);
        setMargin(new java.awt.Insets(0, 0, 0, 0));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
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
        int w = getWidth() - 1, h = getHeight() - 1;
        g2.setColor(getModel().isPressed() ? cor.darker() : cor);
        g2.fill(new RoundRectangle2D.Double(0, 0, w, h, raio, raio));
        g2.setColor(Tema.BORDA);
        g2.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, raio, raio));
        if (isFocusOwner()) { // foco visível (acessibilidade)
            g2.setColor(Tema.ROXO_ICONE);
            g2.draw(new RoundRectangle2D.Double(2.5, 2.5, w - 5, h - 5, raio - 3, raio - 3));
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
