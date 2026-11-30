package br.com.velarescare.view.componentes;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Color;
import java.awt.geom.Path2D;
import javax.swing.JPanel;

/** Fundo da tela: cor clara com manchas roxas orgânicas nos cantos. */
public class PainelFundo extends JPanel {

    // Coordenadas no espaço da tela de referência (501 x 721).
    private static final double[][][] MANCHAS = {
        // topo-esquerda (o primeiro ponto é o início; os demais são suavizados)
        {{0, 0}, {33, 0}, {38, 14}, {58, 41}, {83, 29}, {133, 39}, {183, 51}, {193, 64}, {148, 94}, {108, 129}, {53, 149}, {13, 179}, {0, 204}, {0, 0}},
        // direita-meio
        {{501, 255}, {440, 245}, {395, 275}, {375, 330}, {372, 390}, {400, 450}, {445, 480}, {501, 440}, {501, 255}},
        // baixo-esquerda
        {{0, 560}, {40, 555}, {95, 560}, {120, 600}, {115, 650}, {95, 690}, {60, 721}, {0, 721}, {0, 560}},
        // baixo-direita
        {{501, 565}, {440, 560}, {380, 580}, {355, 640}, {365, 700}, {390, 721}, {501, 721}, {501, 565}},
    };

    public PainelFundo() {
        setLayout(null);
        setOpaque(true);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Tema.suavizar(g);
        g2.setColor(Tema.FUNDO);
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.setColor(new Color(Tema.ROXO_MANCHA.getRed(), Tema.ROXO_MANCHA.getGreen(), Tema.ROXO_MANCHA.getBlue(), 200));
        for (double[][] p : MANCHAS) {
            g2.fill(caminho(p));
        }
        g2.dispose();
    }

    private static Path2D caminho(double[][] p) {
        Path2D.Double path = new Path2D.Double();
        path.moveTo(p[0][0], p[0][1]);
        // pontos suavizados: curva quadrática passando por cada ponto médio
        for (int i = 1; i < p.length - 1; i++) {
            double mx = (p[i][0] + p[i + 1][0]) / 2, my = (p[i][1] + p[i + 1][1]) / 2;
            path.quadTo(p[i][0], p[i][1], mx, my);
        }
        path.closePath();
        return path;
    }
}
