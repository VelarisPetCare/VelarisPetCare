package br.com.velarescare.view.componentes;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.Graphics2D;
import java.util.Arrays;

/** Guia visual da aplicação: cores e fontes usadas pelos componentes da tela. */
public final class Tema {

    public static final Color FUNDO = new Color(0xF2F1F7);
    public static final Color ROXO_MANCHA = new Color(0xB79BDB);
    public static final Color ROXO_BOTAO = new Color(0xC3A8DC);
    public static final Color ROXO_ICONE = new Color(0x9B6FCB);
    public static final Color CARTAO = new Color(0xDEDDE8);
    public static final Color CHIP = new Color(0xFCFAF7);
    public static final Color TEXTO = new Color(0x1F1530);
    public static final Color BORDA = new Color(0x3A2F4D);
    public static final Color ESTRELA = new Color(0xF8BE1C);
    public static final Color VERDE = new Color(0x3DB38F);

    private static final String FAMILIA = escolherFamilia();

    private Tema() {
    }

    /** Poppins (fonte do protótipo) se instalada; senão a sem serifa mais próxima disponível. */
    private static String escolherFamilia() {
        String[] instaladas = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        var lista = Arrays.asList(instaladas);
        for (String f : new String[] {"Poppins", "Noto Sans", "Segoe UI"}) {
            if (lista.contains(f)) {
                return f;
            }
        }
        return Font.SANS_SERIF;
    }

    public static Font fonte(boolean negrito, float tamanho) {
        return new Font(FAMILIA, negrito ? Font.BOLD : Font.PLAIN, 1).deriveFont(tamanho);
    }

    public static Graphics2D suavizar(java.awt.Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        return g2;
    }
}
