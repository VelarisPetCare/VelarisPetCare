package br.com.velarescare.view.componentes;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import javax.swing.JPanel;

/** Nota em estrelas amarelas (suporta meia estrela). */
public class Estrelas extends JPanel {

    private double nota = 4.5;
    private int tamanho = 11;

    public Estrelas() {
        setOpaque(false);
        atualizar();
    }

    public double getNota() {
        return nota;
    }

    public void setNota(double nota) {
        this.nota = nota;
        atualizar();
    }

    public int getTamanho() {
        return tamanho;
    }

    public void setTamanho(int tamanho) {
        this.tamanho = tamanho;
        atualizar();
    }

    private void atualizar() {
        setPreferredSize(new Dimension(5 * tamanho + 4 * 2, tamanho));
        getAccessibleContext().setAccessibleName("Nota " + nota + " de 5");
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suavizar(g);
        for (int i = 0; i < 5; i++) {
            double preenchido = Math.max(0, Math.min(1, nota - i));
            Graphics2D s = (Graphics2D) g2.create();
            s.translate(i * (tamanho + 2), 0);
            s.setColor(new java.awt.Color(0xE9E5EF));
            s.fill(estrela(tamanho));
            s.clipRect(0, 0, (int) Math.round(tamanho * preenchido), tamanho);
            s.setColor(Tema.ESTRELA);
            s.fill(estrela(tamanho));
            s.dispose();
        }
        g2.dispose();
    }

    private static Path2D estrela(double t) {
        Path2D.Double p = new Path2D.Double();
        double cx = t / 2, cy = t / 2 + t * 0.04, re = t / 2, ri = re * 0.5;
        for (int i = 0; i < 10; i++) {
            double ang = -Math.PI / 2 + i * Math.PI / 5, r = i % 2 == 0 ? re : ri;
            double x = cx + r * Math.cos(ang), y = cy + r * Math.sin(ang);
            if (i == 0) p.moveTo(x, y); else p.lineTo(x, y);
        }
        p.closePath();
        return p;
    }
}
