package br.com.velarescare.view.componentes;

import java.awt.BasicStroke;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import javax.swing.JPanel;

/** Ícones roxos desenhados em código. Valores de {@code tipo}: "local", "telefone" ou "relogio". */
public class Icone extends JPanel {

    private String tipo = "local";

    public Icone() {
        setOpaque(false);
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
        getAccessibleContext().setAccessibleName(tipo);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suavizar(g);
        double s = Math.min(getWidth(), getHeight());
        g2.setColor(Tema.ROXO_ICONE);
        switch (tipo) {
            case "local" -> {
                Path2D.Double gota = new Path2D.Double();
                gota.moveTo(s / 2, s);
                gota.curveTo(s * 0.05, s * 0.55, s * 0.1, 0, s / 2, 0);
                gota.curveTo(s * 0.9, 0, s * 0.95, s * 0.55, s / 2, s);
                g2.fill(gota);
                g2.setColor(Tema.CARTAO);
                g2.fill(new Ellipse2D.Double(s * 0.34, s * 0.25, s * 0.32, s * 0.32));
            }
            case "telefone" -> {
                g2.setStroke(new BasicStroke((float) (s * 0.34), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                Path2D.Double fone = new Path2D.Double();
                fone.moveTo(s * 0.22, s * 0.25);
                fone.curveTo(s * 0.2, s * 0.65, s * 0.4, s * 0.85, s * 0.78, s * 0.8);
                g2.draw(fone);
            }
            case "relogio" -> {
                g2.fill(new Ellipse2D.Double(0, 0, s, s));
                g2.setColor(java.awt.Color.WHITE);
                g2.setStroke(new BasicStroke((float) (s * 0.1), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine((int) (s / 2), (int) (s * 0.22), (int) (s / 2), (int) (s / 2));
                g2.drawLine((int) (s / 2), (int) (s / 2), (int) (s * 0.72), (int) (s * 0.62));
            }
            default -> { }
        }
        g2.dispose();
    }
}
