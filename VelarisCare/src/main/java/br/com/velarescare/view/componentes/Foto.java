package br.com.velarescare.view.componentes;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.JPanel;

/**
 * Fotografia de /imagens com cantos arredondados (raio negativo = círculo).
 */
public class Foto extends JPanel {

    private String imagem = "";
    private Image figura;
    private int raio = 10;

    public Foto() {
        setOpaque(false);
        getAccessibleContext().setAccessibleName("Foto do petshop");
    }

    public String getImagem() {
        return imagem;
    }

    /**
     * Nome do arquivo dentro de src/main/resources/imagens.
     */
    public void setImagem(String imagem) {
        this.imagem = imagem;
        figura = null;
        if (!imagem.isEmpty()) {
            try (var in = Foto.class.getResourceAsStream("/imagens/" + imagem)) {
                figura = ImageIO.read(in);
            } catch (IOException | IllegalArgumentException e) {
                System.err.println("Imagem não encontrada: " + imagem);
            }
        }
        repaint();
    }
    // Receber uma fotografia selecionada pelo usuário

    public void setFigura(Image figura) {
        this.imagem = "";
        this.figura = figura;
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
        int w = getWidth(), h = getHeight();
        if (raio >= 0) { // sombra leve
            g2.setColor(new Color(40, 20, 70, 25));
            g2.fill(new RoundRectangle2D.Double(1, 2, w - 2, h - 2, raio, raio));
        }
        g2.setClip(raio < 0 ? new Ellipse2D.Double(0, 0, w, h) : new RoundRectangle2D.Double(0, 0, w - 2, h - 2, raio, raio));
        if (figura != null) {
            g2.drawImage(figura, 0, 0, raio < 0 ? w : w - 2, raio < 0 ? h : h - 2, null);
        }
        g2.dispose();
    }
}
