/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package br.com.velarescare.view.descricaopetshop;

import br.com.velarescare.model.Controller.AgendamentoController;
import br.com.velarescare.model.Controller.AvaliacaoController;
import br.com.velarescare.model.Controller.DescricaoController;
import br.com.velarescare.model.Model.Agendamento;
import br.com.velarescare.model.Model.Avaliacao;
import br.com.velarescare.model.Model.Estabelecimento;
import br.com.velarescare.model.Sessao.SessaoCliente;
import br.com.velarescare.view.agendamento.TelaAgendamento;
import br.com.velarescare.view.avaliacao.TelaAvaliacao;
import br.com.velarescare.view.cliente.TelaLogin;
import br.com.velarescare.view.componentes.Foto;
import persistencia.ConexaoDB;
import java.sql.Connection;
import java.sql.SQLException;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import javax.imageio.ImageIO;
import javax.swing.JOptionPane;

/**
 *
 * @author arthur
 */
public class TelaDescricaoPetshop extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(TelaDescricaoPetshop.class.getName());

    // O estabelecimento que está sendo mostrado.
    // Fica guardado aqui para os botões Agendar e Avaliar usarem depois.
    private Estabelecimento estabelecimento;

    // As avaliações reais carregadas do banco (para o "Ver todas")
    private ArrayList<Avaliacao> avaliacoes = new ArrayList<>();

    /**
     * Creates new form TelaDescricaoPetshop
     */
    public TelaDescricaoPetshop() {
        initComponents();
    }

    // Construtor usado pela tela de busca: recebe o ID do estabelecimento
    public TelaDescricaoPetshop(int idEstabelecimento) {

        this();

        DescricaoController controller = new DescricaoController();

        // A conexão fica aberta só enquanto carregamos os dados desta tela
        try (Connection conexao = ConexaoDB.getConexao()) {

            Estabelecimento estabelecimento
                    = controller.buscarEstabelecimento(
                            idEstabelecimento, conexao);

            if (estabelecimento == null) {

                JOptionPane.showMessageDialog(this,
                        "Estabelecimento não encontrado!");

                dispose();
                return;
            }

            // Guarda o estabelecimento para os eventos dos botões
            this.estabelecimento = estabelecimento;

            // Preencher os componentes de texto
            lblNomeEstabelecimento.setText(estabelecimento.getNome());
            lblCategoria.setText(estabelecimento.getCategoria());

            lblEndereco.setText(estabelecimento.getEndereco()
                    + " - " + estabelecimento.getBairro());

            lblTelefone.setText(estabelecimento.getTelefone());
            lblHorario.setText(estabelecimento.getHorarioFuncionamento());
            //Pesquisado e feito por IA
            lblTextoSobre.setText("<html>"
                    + escaparHtml(estabelecimento.getDescricao())
                    + "</html>");

            byte[][] fotografias = estabelecimento.getFotografias();

            Foto[] componentesFotos = {
                fotoPrincipal,
                fotoMiniatura1,
                fotoMiniatura2,
                fotoMiniatura3
            };

            for (int i = 0; i < fotografias.length; i++) {

                //Verifica se existe uma fotografia naquela posição.
                if (fotografias[i] != null) {

                    try {
                        //"setFigura()" -> Exibe a imagem no componente Foto
                        componentesFotos[i].setFigura(
                                //"ImageIO.read" -> Converte os bytes em uma imagem
                                ImageIO.read(
                                        //"ByteArrayInputStream" -> Permite ler os bytes da fotografia
                                        new ByteArrayInputStream(fotografias[i])));

                    } catch (IOException e) {
                        /*"setFigura(null)" -> Remove a imagem demonstrativa 
                        quando não existe uma fotografia cadastrada*/
                        componentesFotos[i].setFigura(null);
                    }

                } else {

                    componentesFotos[i].setFigura(null);
                }
            }

            // Carrega a média, a quantidade e as avaliações reais
            carregarAvaliacoes(conexao);

            // Definir o título da janela
            setTitle(estabelecimento.getNome());

        } catch (Exception e) {

            JOptionPane.showMessageDialog(this,
                    "Erro ao consultar estabelecimento: "
                    + e.getMessage());

            dispose();
        }
    }

    // Troca os símbolos especiais do HTML para o texto aparecer certinho
    // no JLabel (e ninguém conseguir "injetar" HTML pelo cadastro).
    private String escaparHtml(String texto) {
        return texto
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\n", "<br>");
    }

    // Recarrega a média, as estrelas e os comentários.
    // É chamado quando a tela de avaliação fecha.
    private void atualizarAvaliacoes() {

        try (Connection conexao = ConexaoDB.getConexao()) {

            carregarAvaliacoes(conexao);

        } catch (Exception e) {

            JOptionPane.showMessageDialog(this,
                    "Erro ao atualizar as avaliações!");
        }
    }

    // Busca as avaliações do banco e atualiza as estrelas e o cartão.
    // Usa a mesma conexão que o construtor já abriu.
    private void carregarAvaliacoes(Connection conexao) throws SQLException {

        AvaliacaoController controller = new AvaliacaoController();

        int idEstabelecimento = estabelecimento.getIdEstabelecimento();

        int quantidade = controller.contarAvaliacoes(idEstabelecimento, conexao);

        // Sem avaliações: não mostra nota nem comentário de exemplo
        if (quantidade == 0) {

            estrelasNota.setNota(0);
            lblNotaMedia.setText("Sem avaliações");

            cartaoAvaliacao.setVisible(false);
            lblVerTodas.setVisible(false);
            return;
        }

        // A média é calculada pelo AVG do SQL, nada fica fixo na tabela
        double media = controller.calcularMedia(idEstabelecimento, conexao);

        avaliacoes = controller.listarAvaliacoes(idEstabelecimento, conexao);

        estrelasNota.setNota(media);

        // Singular ou plural, dependendo da quantidade
        if (quantidade == 1) {
            lblNotaMedia.setText(String.format("%.1f", media) + " (1 avaliação)");
        } else {
            lblNotaMedia.setText(String.format("%.1f", media)
                    + " (" + quantidade + " avaliações)");
        }

        // O cartão mostra a avaliação mais recente (a primeira da lista)
        Avaliacao maisRecente = avaliacoes.get(0);

        DateTimeFormatter formatoData = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        lblNomeAvaliador.setText(
                maisRecente.getAgendamento().getCliente().getNome());
        estrelasAvaliador.setNota(maisRecente.getNota());
        lblDataAvaliacao.setText(
                maisRecente.getDataAvaliacao().format(formatoData));

        if (maisRecente.getComentario() == null) {
            lblComentario.setText("(sem comentário)");
        } else {
            lblComentario.setText("<html>"
                    + escaparHtml(maisRecente.getComentario()) + "</html>");
        }

        // Tira a foto de exemplo do avatar
        fotoAvatar.setFigura(null);

        cartaoAvaliacao.setVisible(true);
        lblVerTodas.setVisible(true);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        srcPrincipal = new javax.swing.JScrollPane();
        pnlPrincipal = new javax.swing.JPanel();
        pnlConteudo = new javax.swing.JPanel();
        pnlSobre = new javax.swing.JPanel();
        lblTituloSobre = new javax.swing.JLabel();
        lblTextoSobre = new javax.swing.JLabel();
        pnlTopo = new javax.swing.JPanel();
        pnlGaleria = new javax.swing.JPanel();
        fotoPrincipal = new br.com.velarescare.view.componentes.Foto();
        pnlMiniaturas = new javax.swing.JPanel();
        fotoMiniatura1 = new br.com.velarescare.view.componentes.Foto();
        fotoMiniatura2 = new br.com.velarescare.view.componentes.Foto();
        fotoMiniatura3 = new br.com.velarescare.view.componentes.Foto();
        pnlInformacoes = new javax.swing.JPanel();
        lblNomeEstabelecimento = new javax.swing.JLabel();
        pnlAvaliacao = new javax.swing.JPanel();
        estrelasNota = new br.com.velarescare.view.componentes.Estrelas();
        lblNotaMedia = new javax.swing.JLabel();
        pnlCategoriaStatus = new javax.swing.JPanel();
        lblCategoria = new javax.swing.JLabel();
        linhaSuperior = new br.com.velarescare.view.componentes.Linha();
        pnlContato = new javax.swing.JPanel();
        iconeTelefone = new br.com.velarescare.view.componentes.Icone();
        iconeEndereco = new br.com.velarescare.view.componentes.Icone();
        iconeHorario = new br.com.velarescare.view.componentes.Icone();
        lblEndereco = new javax.swing.JLabel();
        lblTelefone = new javax.swing.JLabel();
        lblHorario = new javax.swing.JLabel();
        btnAgendarServico = new br.com.velarescare.view.componentes.BotaoArredondado();
        pnlAvaliacoes = new javax.swing.JPanel();
        lblTituloAvaliacoes = new javax.swing.JLabel();
        cartaoAvaliacao = new br.com.velarescare.view.componentes.Cartao();
        fotoAvatar = new br.com.velarescare.view.componentes.Foto();
        lblNomeAvaliador = new javax.swing.JLabel();
        estrelasAvaliador = new br.com.velarescare.view.componentes.Estrelas();
        lblDataAvaliacao = new javax.swing.JLabel();
        lblComentario = new javax.swing.JLabel();
        lblVerTodas = new javax.swing.JLabel();
        btnAvaliarEstabelecimento = new br.com.velarescare.view.componentes.BotaoArredondado();
        linha1 = new br.com.velarescare.view.componentes.Linha();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Descrição do Produto");
        setPreferredSize(new java.awt.Dimension(800, 660));

        pnlPrincipal.setBackground(new java.awt.Color(242, 241, 247));
        pnlPrincipal.setOpaque(false);
        pnlPrincipal.setPreferredSize(new java.awt.Dimension(760, 600));
        pnlPrincipal.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 0, 20));

        pnlConteudo.setOpaque(false);
        pnlConteudo.setPreferredSize(new java.awt.Dimension(700, 560));

        pnlSobre.setMinimumSize(new java.awt.Dimension(0, 0));
        pnlSobre.setOpaque(false);
        pnlSobre.setPreferredSize(new java.awt.Dimension(700, 80));

        lblTituloSobre.setFont(new java.awt.Font("sansserif", 1, 16)); // NOI18N
        lblTituloSobre.setForeground(new java.awt.Color(41, 29, 57));
        lblTituloSobre.setText("Sobre o serviço");
        lblTituloSobre.setPreferredSize(new java.awt.Dimension(700, 24));

        lblTextoSobre.setForeground(new java.awt.Color(41, 29, 57));
        lblTextoSobre.setText("<html> Oferecemos serviços de banho e tosa com atenção ao conforto, à higiene e ao bem-estar do seu pet. </html>");
        lblTextoSobre.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        lblTextoSobre.setPreferredSize(new java.awt.Dimension(700, 50));

        javax.swing.GroupLayout pnlSobreLayout = new javax.swing.GroupLayout(pnlSobre);
        pnlSobre.setLayout(pnlSobreLayout);
        pnlSobreLayout.setHorizontalGroup(
            pnlSobreLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlSobreLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlSobreLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTituloSobre, javax.swing.GroupLayout.DEFAULT_SIZE, 663, Short.MAX_VALUE)
                    .addComponent(lblTextoSobre, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)))
        );
        pnlSobreLayout.setVerticalGroup(
            pnlSobreLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlSobreLayout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addComponent(lblTituloSobre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblTextoSobre, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pnlTopo.setOpaque(false);
        pnlTopo.setPreferredSize(new java.awt.Dimension(700, 260));

        pnlGaleria.setOpaque(false);
        pnlGaleria.setPreferredSize(new java.awt.Dimension(300, 260));

        fotoPrincipal.setToolTipText("");
        fotoPrincipal.setImagem("petshop_principal.png");
        fotoPrincipal.setName(""); // NOI18N
        fotoPrincipal.setPreferredSize(new java.awt.Dimension(300, 190));
        fotoPrincipal.setRaio(24);

        javax.swing.GroupLayout fotoPrincipalLayout = new javax.swing.GroupLayout(fotoPrincipal);
        fotoPrincipal.setLayout(fotoPrincipalLayout);
        fotoPrincipalLayout.setHorizontalGroup(
            fotoPrincipalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );
        fotoPrincipalLayout.setVerticalGroup(
            fotoPrincipalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 190, Short.MAX_VALUE)
        );

        pnlMiniaturas.setOpaque(false);
        pnlMiniaturas.setPreferredSize(new java.awt.Dimension(300, 60));

        fotoMiniatura1.setImagem("petshop_thumb1.png");
        fotoMiniatura1.setPreferredSize(new java.awt.Dimension(90, 60));
        fotoMiniatura1.setRaio(14);

        javax.swing.GroupLayout fotoMiniatura1Layout = new javax.swing.GroupLayout(fotoMiniatura1);
        fotoMiniatura1.setLayout(fotoMiniatura1Layout);
        fotoMiniatura1Layout.setHorizontalGroup(
            fotoMiniatura1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 90, Short.MAX_VALUE)
        );
        fotoMiniatura1Layout.setVerticalGroup(
            fotoMiniatura1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 60, Short.MAX_VALUE)
        );

        fotoMiniatura2.setImagem("petshop_thumb2.png");
        fotoMiniatura2.setPreferredSize(new java.awt.Dimension(90, 60));
        fotoMiniatura2.setRaio(14);

        javax.swing.GroupLayout fotoMiniatura2Layout = new javax.swing.GroupLayout(fotoMiniatura2);
        fotoMiniatura2.setLayout(fotoMiniatura2Layout);
        fotoMiniatura2Layout.setHorizontalGroup(
            fotoMiniatura2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 90, Short.MAX_VALUE)
        );
        fotoMiniatura2Layout.setVerticalGroup(
            fotoMiniatura2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 60, Short.MAX_VALUE)
        );

        fotoMiniatura3.setImagem("petshop_thumb3.png");
        fotoMiniatura3.setPreferredSize(new java.awt.Dimension(90, 60));
        fotoMiniatura3.setRaio(14);

        javax.swing.GroupLayout fotoMiniatura3Layout = new javax.swing.GroupLayout(fotoMiniatura3);
        fotoMiniatura3.setLayout(fotoMiniatura3Layout);
        fotoMiniatura3Layout.setHorizontalGroup(
            fotoMiniatura3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 90, Short.MAX_VALUE)
        );
        fotoMiniatura3Layout.setVerticalGroup(
            fotoMiniatura3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 60, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout pnlMiniaturasLayout = new javax.swing.GroupLayout(pnlMiniaturas);
        pnlMiniaturas.setLayout(pnlMiniaturasLayout);
        pnlMiniaturasLayout.setHorizontalGroup(
            pnlMiniaturasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMiniaturasLayout.createSequentialGroup()
                .addComponent(fotoMiniatura1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(fotoMiniatura2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 15, Short.MAX_VALUE)
                .addComponent(fotoMiniatura3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        pnlMiniaturasLayout.setVerticalGroup(
            pnlMiniaturasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMiniaturasLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addGroup(pnlMiniaturasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(fotoMiniatura1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(fotoMiniatura2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(fotoMiniatura3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );

        javax.swing.GroupLayout pnlGaleriaLayout = new javax.swing.GroupLayout(pnlGaleria);
        pnlGaleria.setLayout(pnlGaleriaLayout);
        pnlGaleriaLayout.setHorizontalGroup(
            pnlGaleriaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlGaleriaLayout.createSequentialGroup()
                .addGroup(pnlGaleriaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(fotoPrincipal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(pnlMiniaturas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 0, Short.MAX_VALUE))
        );
        pnlGaleriaLayout.setVerticalGroup(
            pnlGaleriaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlGaleriaLayout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addComponent(fotoPrincipal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(pnlMiniaturas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10))
        );

        pnlInformacoes.setOpaque(false);
        pnlInformacoes.setPreferredSize(new java.awt.Dimension(376, 260));

        lblNomeEstabelecimento.setFont(new java.awt.Font("sansserif", 1, 18)); // NOI18N
        lblNomeEstabelecimento.setForeground(new java.awt.Color(41, 29, 57));
        lblNomeEstabelecimento.setText("Velaris Banho e Tosa");
        lblNomeEstabelecimento.setPreferredSize(new java.awt.Dimension(352, 30));

        pnlAvaliacao.setMinimumSize(new java.awt.Dimension(0, 0));
        pnlAvaliacao.setOpaque(false);
        pnlAvaliacao.setPreferredSize(new java.awt.Dimension(352, 22));

        estrelasNota.setNota(4.9);

        javax.swing.GroupLayout estrelasNotaLayout = new javax.swing.GroupLayout(estrelasNota);
        estrelasNota.setLayout(estrelasNotaLayout);
        estrelasNotaLayout.setHorizontalGroup(
            estrelasNotaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 63, Short.MAX_VALUE)
        );
        estrelasNotaLayout.setVerticalGroup(
            estrelasNotaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        lblNotaMedia.setFont(new java.awt.Font("sansserif", 0, 12)); // NOI18N
        lblNotaMedia.setForeground(new java.awt.Color(41, 29, 57));
        lblNotaMedia.setText("4.9 (128 avaliações)");
        lblNotaMedia.setPreferredSize(new java.awt.Dimension(180, 22));

        javax.swing.GroupLayout pnlAvaliacaoLayout = new javax.swing.GroupLayout(pnlAvaliacao);
        pnlAvaliacao.setLayout(pnlAvaliacaoLayout);
        pnlAvaliacaoLayout.setHorizontalGroup(
            pnlAvaliacaoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlAvaliacaoLayout.createSequentialGroup()
                .addGap(2, 2, 2)
                .addComponent(estrelasNota, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblNotaMedia, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        pnlAvaliacaoLayout.setVerticalGroup(
            pnlAvaliacaoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlAvaliacaoLayout.createSequentialGroup()
                .addGroup(pnlAvaliacaoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblNotaMedia, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlAvaliacaoLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(estrelasNota, javax.swing.GroupLayout.DEFAULT_SIZE, 16, Short.MAX_VALUE)))
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pnlCategoriaStatus.setMinimumSize(new java.awt.Dimension(0, 0));
        pnlCategoriaStatus.setOpaque(false);
        pnlCategoriaStatus.setPreferredSize(new java.awt.Dimension(352, 22));

        lblCategoria.setFont(new java.awt.Font("sansserif", 0, 12)); // NOI18N
        lblCategoria.setForeground(new java.awt.Color(41, 29, 57));
        lblCategoria.setText("Banho e Tosa");
        lblCategoria.setPreferredSize(new java.awt.Dimension(130, 22));

        javax.swing.GroupLayout pnlCategoriaStatusLayout = new javax.swing.GroupLayout(pnlCategoriaStatus);
        pnlCategoriaStatus.setLayout(pnlCategoriaStatusLayout);
        pnlCategoriaStatusLayout.setHorizontalGroup(
            pnlCategoriaStatusLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCategoriaStatusLayout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addComponent(lblCategoria, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlCategoriaStatusLayout.setVerticalGroup(
            pnlCategoriaStatusLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlCategoriaStatusLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(lblCategoria, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        linhaSuperior.setForeground(new java.awt.Color(198, 194, 206));
        linhaSuperior.setPreferredSize(new java.awt.Dimension(340, 2));

        javax.swing.GroupLayout linhaSuperiorLayout = new javax.swing.GroupLayout(linhaSuperior);
        linhaSuperior.setLayout(linhaSuperiorLayout);
        linhaSuperiorLayout.setHorizontalGroup(
            linhaSuperiorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        linhaSuperiorLayout.setVerticalGroup(
            linhaSuperiorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 2, Short.MAX_VALUE)
        );

        pnlContato.setMinimumSize(new java.awt.Dimension(0, 0));
        pnlContato.setOpaque(false);
        pnlContato.setPreferredSize(new java.awt.Dimension(352, 70));

        iconeTelefone.setPreferredSize(new java.awt.Dimension(20, 20));
        iconeTelefone.setTipo("telefone");

        javax.swing.GroupLayout iconeTelefoneLayout = new javax.swing.GroupLayout(iconeTelefone);
        iconeTelefone.setLayout(iconeTelefoneLayout);
        iconeTelefoneLayout.setHorizontalGroup(
            iconeTelefoneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 20, Short.MAX_VALUE)
        );
        iconeTelefoneLayout.setVerticalGroup(
            iconeTelefoneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 20, Short.MAX_VALUE)
        );

        iconeEndereco.setPreferredSize(new java.awt.Dimension(20, 20));

        javax.swing.GroupLayout iconeEnderecoLayout = new javax.swing.GroupLayout(iconeEndereco);
        iconeEndereco.setLayout(iconeEnderecoLayout);
        iconeEnderecoLayout.setHorizontalGroup(
            iconeEnderecoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 20, Short.MAX_VALUE)
        );
        iconeEnderecoLayout.setVerticalGroup(
            iconeEnderecoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 20, Short.MAX_VALUE)
        );

        iconeHorario.setPreferredSize(new java.awt.Dimension(20, 20));
        iconeHorario.setTipo("relogio");

        javax.swing.GroupLayout iconeHorarioLayout = new javax.swing.GroupLayout(iconeHorario);
        iconeHorario.setLayout(iconeHorarioLayout);
        iconeHorarioLayout.setHorizontalGroup(
            iconeHorarioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 20, Short.MAX_VALUE)
        );
        iconeHorarioLayout.setVerticalGroup(
            iconeHorarioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 20, Short.MAX_VALUE)
        );

        lblEndereco.setFont(new java.awt.Font("sansserif", 0, 12)); // NOI18N
        lblEndereco.setForeground(new java.awt.Color(41, 29, 57));
        lblEndereco.setText("Rua das Flores, 123 - Centro");

        lblTelefone.setFont(new java.awt.Font("sansserif", 0, 12)); // NOI18N
        lblTelefone.setForeground(new java.awt.Color(41, 29, 57));
        lblTelefone.setText("(62) 99999-9999");

        lblHorario.setFont(new java.awt.Font("sansserif", 0, 12)); // NOI18N
        lblHorario.setForeground(new java.awt.Color(41, 29, 57));
        lblHorario.setText("Seg a Sáb: 8h às 16h");

        javax.swing.GroupLayout pnlContatoLayout = new javax.swing.GroupLayout(pnlContato);
        pnlContato.setLayout(pnlContatoLayout);
        pnlContatoLayout.setHorizontalGroup(
            pnlContatoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlContatoLayout.createSequentialGroup()
                .addGroup(pnlContatoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlContatoLayout.createSequentialGroup()
                        .addComponent(iconeHorario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(lblHorario))
                    .addGroup(pnlContatoLayout.createSequentialGroup()
                        .addComponent(iconeTelefone, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(lblTelefone))
                    .addGroup(pnlContatoLayout.createSequentialGroup()
                        .addComponent(iconeEndereco, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(lblEndereco)))
                .addGap(158, 158, 158))
        );
        pnlContatoLayout.setVerticalGroup(
            pnlContatoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlContatoLayout.createSequentialGroup()
                .addGroup(pnlContatoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(iconeEndereco, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblEndereco))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlContatoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(iconeTelefone, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTelefone))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlContatoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(iconeHorario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblHorario))
                .addGap(6, 6, 6))
        );

        btnAgendarServico.setForeground(new java.awt.Color(41, 29, 57));
        btnAgendarServico.setText("Agendar Serviço");
        btnAgendarServico.setFont(new java.awt.Font("SansSerif", 1, 13)); // NOI18N
        btnAgendarServico.setMinimumSize(new java.awt.Dimension(0, 0));
        btnAgendarServico.setPreferredSize(new java.awt.Dimension(352, 42));
        btnAgendarServico.setRaio(16);
        btnAgendarServico.addActionListener(this::btnAgendarServicoActionPerformed);

        javax.swing.GroupLayout pnlInformacoesLayout = new javax.swing.GroupLayout(pnlInformacoes);
        pnlInformacoes.setLayout(pnlInformacoesLayout);
        pnlInformacoesLayout.setHorizontalGroup(
            pnlInformacoesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlInformacoesLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlInformacoesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(pnlContato, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlCategoriaStatus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlAvaliacao, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblNomeEstabelecimento, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(linhaSuperior, javax.swing.GroupLayout.DEFAULT_SIZE, 352, Short.MAX_VALUE)
                    .addComponent(btnAgendarServico, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(12, 12, 12))
        );
        pnlInformacoesLayout.setVerticalGroup(
            pnlInformacoesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlInformacoesLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblNomeEstabelecimento, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(pnlAvaliacao, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(pnlCategoriaStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(linhaSuperior, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(pnlContato, javax.swing.GroupLayout.PREFERRED_SIZE, 76, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(btnAgendarServico, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout pnlTopoLayout = new javax.swing.GroupLayout(pnlTopo);
        pnlTopo.setLayout(pnlTopoLayout);
        pnlTopoLayout.setHorizontalGroup(
            pnlTopoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTopoLayout.createSequentialGroup()
                .addComponent(pnlGaleria, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(pnlInformacoes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        pnlTopoLayout.setVerticalGroup(
            pnlTopoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTopoLayout.createSequentialGroup()
                .addGroup(pnlTopoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(pnlGaleria, javax.swing.GroupLayout.DEFAULT_SIZE, 270, Short.MAX_VALUE)
                    .addComponent(pnlInformacoes, javax.swing.GroupLayout.DEFAULT_SIZE, 270, Short.MAX_VALUE))
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pnlAvaliacoes.setMinimumSize(new java.awt.Dimension(0, 0));
        pnlAvaliacoes.setOpaque(false);
        pnlAvaliacoes.setPreferredSize(new java.awt.Dimension(700, 180));

        lblTituloAvaliacoes.setFont(new java.awt.Font("sansserif", 1, 16)); // NOI18N
        lblTituloAvaliacoes.setForeground(new java.awt.Color(41, 29, 57));
        lblTituloAvaliacoes.setText("Avaliações");
        lblTituloAvaliacoes.setPreferredSize(new java.awt.Dimension(250, 32));

        cartaoAvaliacao.setPreferredSize(new java.awt.Dimension(700, 100));
        cartaoAvaliacao.setRaio(18);

        fotoAvatar.setImagem("avatar_juliana.png");
        fotoAvatar.setMinimumSize(new java.awt.Dimension(0, 0));
        fotoAvatar.setPreferredSize(new java.awt.Dimension(50, 50));
        fotoAvatar.setRaio(-1);

        javax.swing.GroupLayout fotoAvatarLayout = new javax.swing.GroupLayout(fotoAvatar);
        fotoAvatar.setLayout(fotoAvatarLayout);
        fotoAvatarLayout.setHorizontalGroup(
            fotoAvatarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 60, Short.MAX_VALUE)
        );
        fotoAvatarLayout.setVerticalGroup(
            fotoAvatarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 60, Short.MAX_VALUE)
        );

        cartaoAvaliacao.add(fotoAvatar);
        fotoAvatar.setBounds(15, 15, 60, 60);

        lblNomeAvaliador.setFont(new java.awt.Font("sansserif", 1, 12)); // NOI18N
        lblNomeAvaliador.setText("Juliana S.");
        lblNomeAvaliador.setPreferredSize(new java.awt.Dimension(380, 22));
        cartaoAvaliacao.add(lblNomeAvaliador);
        lblNomeAvaliador.setBounds(80, 10, 300, 22);

        estrelasAvaliador.setNota(5.0);

        javax.swing.GroupLayout estrelasAvaliadorLayout = new javax.swing.GroupLayout(estrelasAvaliador);
        estrelasAvaliador.setLayout(estrelasAvaliadorLayout);
        estrelasAvaliadorLayout.setHorizontalGroup(
            estrelasAvaliadorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 63, Short.MAX_VALUE)
        );
        estrelasAvaliadorLayout.setVerticalGroup(
            estrelasAvaliadorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 11, Short.MAX_VALUE)
        );

        cartaoAvaliacao.add(estrelasAvaliador);
        estrelasAvaliador.setBounds(80, 34, 63, 11);

        lblDataAvaliacao.setFont(new java.awt.Font("sansserif", 0, 10)); // NOI18N
        lblDataAvaliacao.setText("Há 2 dias");
        lblDataAvaliacao.setPreferredSize(new java.awt.Dimension(70, 20));
        cartaoAvaliacao.add(lblDataAvaliacao);
        lblDataAvaliacao.setBounds(620, 10, 60, 20);

        lblComentario.setFont(new java.awt.Font("sansserif", 0, 11)); // NOI18N
        lblComentario.setText("<html>Excelente atendimento! Meu pet sempre volta cheiroso e feliz.</html>");
        lblComentario.setPreferredSize(new java.awt.Dimension(600, 35));
        cartaoAvaliacao.add(lblComentario);
        lblComentario.setBounds(80, 50, 590, 42);

        lblVerTodas.setFont(new java.awt.Font("sansserif", 0, 10)); // NOI18N
        lblVerTodas.setText("Ver todas as avaliações >");
        lblVerTodas.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lblVerTodas.setPreferredSize(new java.awt.Dimension(160, 20));
        lblVerTodas.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lblVerTodasMouseClicked(evt);
            }
        });

        btnAvaliarEstabelecimento.setForeground(new java.awt.Color(101, 71, 133));
        btnAvaliarEstabelecimento.setText("Avaliar estabelecimento");
        btnAvaliarEstabelecimento.setCor(new java.awt.Color(242, 241, 247));
        btnAvaliarEstabelecimento.setFont(new java.awt.Font("SansSerif", 0, 12)); // NOI18N
        btnAvaliarEstabelecimento.setPreferredSize(new java.awt.Dimension(180, 32));
        btnAvaliarEstabelecimento.addActionListener(this::btnAvaliarEstabelecimentoActionPerformed);

        javax.swing.GroupLayout pnlAvaliacoesLayout = new javax.swing.GroupLayout(pnlAvaliacoes);
        pnlAvaliacoes.setLayout(pnlAvaliacoesLayout);
        pnlAvaliacoesLayout.setHorizontalGroup(
            pnlAvaliacoesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlAvaliacoesLayout.createSequentialGroup()
                .addGroup(pnlAvaliacoesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(pnlAvaliacoesLayout.createSequentialGroup()
                        .addComponent(lblTituloAvaliacoes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(254, 254, 254)
                        .addComponent(btnAvaliarEstabelecimento, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lblVerTodas, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cartaoAvaliacao, javax.swing.GroupLayout.PREFERRED_SIZE, 686, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 14, Short.MAX_VALUE))
        );
        pnlAvaliacoesLayout.setVerticalGroup(
            pnlAvaliacoesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlAvaliacoesLayout.createSequentialGroup()
                .addGroup(pnlAvaliacoesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTituloAvaliacoes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAvaliarEstabelecimento, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(15, 15, 15)
                .addComponent(cartaoAvaliacao, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(lblVerTodas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        linha1.setPreferredSize(new java.awt.Dimension(340, 2));

        javax.swing.GroupLayout linha1Layout = new javax.swing.GroupLayout(linha1);
        linha1.setLayout(linha1Layout);
        linha1Layout.setHorizontalGroup(
            linha1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 685, Short.MAX_VALUE)
        );
        linha1Layout.setVerticalGroup(
            linha1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 2, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout pnlConteudoLayout = new javax.swing.GroupLayout(pnlConteudo);
        pnlConteudo.setLayout(pnlConteudoLayout);
        pnlConteudoLayout.setHorizontalGroup(
            pnlConteudoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlConteudoLayout.createSequentialGroup()
                .addGroup(pnlConteudoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(pnlAvaliacoes, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlTopo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(pnlConteudoLayout.createSequentialGroup()
                .addGroup(pnlConteudoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlConteudoLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(linha1, javax.swing.GroupLayout.PREFERRED_SIZE, 685, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlConteudoLayout.createSequentialGroup()
                        .addGap(1, 1, 1)
                        .addComponent(pnlSobre, javax.swing.GroupLayout.PREFERRED_SIZE, 669, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlConteudoLayout.setVerticalGroup(
            pnlConteudoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlConteudoLayout.createSequentialGroup()
                .addComponent(pnlTopo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24)
                .addComponent(pnlSobre, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(linha1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addComponent(pnlAvaliacoes, javax.swing.GroupLayout.DEFAULT_SIZE, 181, Short.MAX_VALUE))
        );

        pnlPrincipal.add(pnlConteudo);

        srcPrincipal.setViewportView(pnlPrincipal);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(srcPrincipal, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 800, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(srcPrincipal, javax.swing.GroupLayout.DEFAULT_SIZE, 660, Short.MAX_VALUE)
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnAgendarServicoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgendarServicoActionPerformed
        // 1. Precisa ter um estabelecimento carregado na tela
        if (estabelecimento == null) {

            JOptionPane.showMessageDialog(this,
                    "Nenhum estabelecimento selecionado!");
            return;
        }

        // 2. Verifica se o cliente está logado antes de agendar
        if (SessaoCliente.estaLogado() == false) {

            JOptionPane.showMessageDialog(this,
                    "Realize o login para agendar um serviço!");
            return;
        }

        AgendamentoController controller = new AgendamentoController();

        boolean existeAtivo;

        // 3. Pergunta ao Controller se já existe agendamento ativo.
        // A conexão fecha no fim deste bloco, ANTES de abrir a outra tela.
        try (Connection conexao = ConexaoDB.getConexao()) {

            existeAtivo = controller.existeAgendamentoAtivo(
                    estabelecimento.getIdEstabelecimento(), conexao);

        } catch (Exception e) {

            JOptionPane.showMessageDialog(this,
                    "Erro ao consultar seus agendamentos!",
                    "Erro",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 4. Se já existe, avisa e não abre a tela
        if (existeAtivo) {

            JOptionPane.showMessageDialog(this,
                    "Você já tem um agendamento ativo neste estabelecimento!",
                    "Agendamento não permitido",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 5. Abre a tela de agendamento levando o estabelecimento
        TelaAgendamento tela = new TelaAgendamento(estabelecimento);

        if (tela.isDisplayable()) {
            tela.setVisible(true);
        }
    }//GEN-LAST:event_btnAgendarServicoActionPerformed

    private void btnAvaliarEstabelecimentoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAvaliarEstabelecimentoActionPerformed
        if (estabelecimento == null) {
            return;
        }

        // Somente clientes logados podem avaliar
        if (SessaoCliente.estaLogado() == false) {

            JOptionPane.showMessageDialog(this,
                    "Realize o login para avaliar!");
            return;
        }

        AvaliacaoController controller = new AvaliacaoController();

        Agendamento agendamento;

        // Procura um atendimento concluído deste cliente que ainda não foi avaliado
        try (Connection conexao = ConexaoDB.getConexao()) {

            agendamento = controller.buscarAgendamentoParaAvaliar(
                    estabelecimento.getIdEstabelecimento(), conexao);

        } catch (Exception e) {

            JOptionPane.showMessageDialog(this,
                    "Erro ao consultar seus agendamentos!",
                    "Erro",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (agendamento == null) {

            JOptionPane.showMessageDialog(this,
                    "Você só pode avaliar depois de ter um atendimento "
                    + "CONCLUÍDO aqui.\nCada atendimento pode ser avaliado "
                    + "uma vez.");
            return;
        }

        TelaAvaliacao tela = new TelaAvaliacao(agendamento);

        if (tela.isDisplayable()) {

            // Quando a tela de avaliação fechar, busca as avaliações de novo.
            // Assim a média, as estrelas e o comentário novo já aparecem aqui.
            tela.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosed(java.awt.event.WindowEvent e) {
                    atualizarAvaliacoes();
                }
            });

            tela.setVisible(true);
        }
    }//GEN-LAST:event_btnAvaliarEstabelecimentoActionPerformed

    private void lblVerTodasMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lblVerTodasMouseClicked
        // Monta um texto com todas as avaliações e mostra em uma mensagem
        DateTimeFormatter formatoData = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        StringBuilder texto = new StringBuilder();

        for (Avaliacao avaliacao : avaliacoes) {

            texto.append(avaliacao.getAgendamento().getCliente().getNome());
            texto.append(" - nota ").append(avaliacao.getNota());
            texto.append(" - ").append(avaliacao.getDataAvaliacao().format(formatoData));
            texto.append("\n");

            if (avaliacao.getComentario() != null) {
                texto.append("\"").append(avaliacao.getComentario()).append("\"\n");
            }

            texto.append("\n");
        }

        JOptionPane.showMessageDialog(this, texto.toString(),
                "Avaliações", JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_lblVerTodasMouseClicked

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        // A descrição agora é aberta pela tela de busca (Ver Detalhes).
        // Rodar este arquivo direto começa pelo login para a sessão funcionar.
        java.awt.EventQueue.invokeLater(() -> new TelaLogin().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private br.com.velarescare.view.componentes.BotaoArredondado btnAgendarServico;
    private br.com.velarescare.view.componentes.BotaoArredondado btnAvaliarEstabelecimento;
    private br.com.velarescare.view.componentes.Cartao cartaoAvaliacao;
    private br.com.velarescare.view.componentes.Estrelas estrelasAvaliador;
    private br.com.velarescare.view.componentes.Estrelas estrelasNota;
    private br.com.velarescare.view.componentes.Foto fotoAvatar;
    private br.com.velarescare.view.componentes.Foto fotoMiniatura1;
    private br.com.velarescare.view.componentes.Foto fotoMiniatura2;
    private br.com.velarescare.view.componentes.Foto fotoMiniatura3;
    private br.com.velarescare.view.componentes.Foto fotoPrincipal;
    private br.com.velarescare.view.componentes.Icone iconeEndereco;
    private br.com.velarescare.view.componentes.Icone iconeHorario;
    private br.com.velarescare.view.componentes.Icone iconeTelefone;
    private javax.swing.JLabel lblCategoria;
    private javax.swing.JLabel lblComentario;
    private javax.swing.JLabel lblDataAvaliacao;
    private javax.swing.JLabel lblEndereco;
    private javax.swing.JLabel lblHorario;
    private javax.swing.JLabel lblNomeAvaliador;
    private javax.swing.JLabel lblNomeEstabelecimento;
    private javax.swing.JLabel lblNotaMedia;
    private javax.swing.JLabel lblTelefone;
    private javax.swing.JLabel lblTextoSobre;
    private javax.swing.JLabel lblTituloAvaliacoes;
    private javax.swing.JLabel lblTituloSobre;
    private javax.swing.JLabel lblVerTodas;
    private br.com.velarescare.view.componentes.Linha linha1;
    private br.com.velarescare.view.componentes.Linha linhaSuperior;
    private javax.swing.JPanel pnlAvaliacao;
    private javax.swing.JPanel pnlAvaliacoes;
    private javax.swing.JPanel pnlCategoriaStatus;
    private javax.swing.JPanel pnlContato;
    private javax.swing.JPanel pnlConteudo;
    private javax.swing.JPanel pnlGaleria;
    private javax.swing.JPanel pnlInformacoes;
    private javax.swing.JPanel pnlMiniaturas;
    private javax.swing.JPanel pnlPrincipal;
    private javax.swing.JPanel pnlSobre;
    private javax.swing.JPanel pnlTopo;
    private javax.swing.JScrollPane srcPrincipal;
    // End of variables declaration//GEN-END:variables
}
