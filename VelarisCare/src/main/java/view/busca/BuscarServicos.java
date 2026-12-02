/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package view.busca;

import Controller.ServicoController;
import Model.Estabelecimento;
import view.descricaopetshop.TelaDescricaoPetshop;
import persistencia.ConexaoDB;
import java.sql.Connection;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import javax.swing.JFrame;

/**
 *
 * @author Isabel
 */
public class BuscarServicos extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(BuscarServicos.class.getName());

    /**
     * Creates new form BuscarServicos
     */
    // Guarda os estabelecimentos que estão aparecendo na tabela,
    // na mesma ordem das linhas. Assim sabemos qual foi clicado.
    // Guarda a referência da tela Início que abriu a busca.
    private JFrame telaAnterior;

    private ArrayList<Estabelecimento> servicosExibidos = new ArrayList<>();
    private final ServicoController controller;
    // Indica se a tela terminou de carregar seus componentes.
    private boolean telaInicializada = false;

    public BuscarServicos() {
        initComponents();

        controller = new ServicoController();

        // Centraliza a janela na tela.
        setLocationRelativeTo(null);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // Adiciona a opção para buscar em todos os bairros.
        cmbBairro.insertItemAt("Todos os bairros", 0);
        cmbBairro.setSelectedIndex(0);

        // Deixa todas as categorias selecionadas inicialmente.
        cmbCategoria.setSelectedIndex(0);

        // Impede que o cliente altere os dados diretamente na tabela.
        tblServicos.setDefaultEditor(Object.class, null);

        // Agora a tela está pronta para executar os eventos.
        telaInicializada = true;

        // Mostra todos os estabelecimentos ao abrir a tela.
        buscarPorCategoria(cmbCategoria.getSelectedItem().toString());
    }

    public BuscarServicos(JFrame telaAnterior) {

        // Executa o construtor original para carregar os componentes,
        // o Controller, os filtros e os estabelecimentos.
        this();

        // Guarda a referência da tela Início.
        this.telaAnterior = telaAnterior;
    }

    private void voltarInicio() {

        // Verifica se existe uma janela anterior.
        if (telaAnterior != null) {

            // Mostra novamente a tela Início.
            telaAnterior.setVisible(true);
        }

        // Fecha somente a janela de busca.
        this.dispose();
    }

    private void preencherTabela(ArrayList<Estabelecimento> lista) {
        servicosExibidos = new ArrayList<>(lista);

        DefaultTableModel modelo = (DefaultTableModel) tblServicos.getModel();

        modelo.setRowCount(0);

        for (Estabelecimento servico : servicosExibidos) {
            Object[] linha = {
                servico.getNome(), servico.getCategoria(), servico.getBairro()
            };

            modelo.addRow(linha);
        }

        iblResultados.setText("Serviços encontrados: " + servicosExibidos.size());
    }

    private void buscarPorCategoria(String categoria) {

        // Padroniza a opção de buscar em todas as categorias.
        if ("Todas as categorias".equalsIgnoreCase(categoria)) {
            categoria = "Todas as categorias";
        }

        // Abre a conexão somente durante a consulta.
        try (Connection conexao = ConexaoDB.getConexao()) {

            // Pega o bairro selecionado no ComboBox.
            String bairro = cmbBairro.getSelectedItem().toString();

            // Pega o nome digitado no campo de busca.
            String nome = txtBuscarServicos.getText();

            // Envia os três filtros para o Controller.
            ArrayList<Estabelecimento> resultados
                    = controller.buscar(nome, bairro, categoria, conexao);

            // Atualiza a tabela com os estabelecimentos encontrados.
            preencherTabela(resultados);

        } catch (Exception erro) {

            // Exibe uma mensagem caso aconteça algum erro na consulta.
            JOptionPane.showMessageDialog(
                    this,
                    "Erro ao buscar serviços: " + erro.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void selecionarCategoria(String categoria) {

        // Verifica se a categoria já está selecionada.
        if (categoria.equals(cmbCategoria.getSelectedItem())) {

            // Se já estiver selecionada, realiza a busca novamente.
            buscarPorCategoria(categoria);

        } else {

            // Atualiza o ComboBox.
            // O evento do ComboBox realizará a busca automaticamente.
            cmbCategoria.setSelectedItem(categoria);
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        pnlPrincipal = new javax.swing.JPanel();
        lblBuscarServico = new javax.swing.JLabel();
        txtBuscarServicos = new javax.swing.JTextField();
        pnlFiltros = new javax.swing.JPanel();
        lblBairro = new javax.swing.JLabel();
        cmbBairro = new javax.swing.JComboBox<>();
        lblCategoria = new javax.swing.JLabel();
        cmbCategoria = new javax.swing.JComboBox<>();
        pnlFiltroRapido = new javax.swing.JPanel();
        lblFiltroRapido = new javax.swing.JLabel();
        btnBanhoTosa = new javax.swing.JButton();
        btnClinicaVeterinaria = new javax.swing.JButton();
        btnHotelPet = new javax.swing.JButton();
        btnTaxiDog = new javax.swing.JButton();
        btnVacinacao = new javax.swing.JButton();
        btnProdutosPet = new javax.swing.JButton();
        iblResultados = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblServicos = new javax.swing.JTable();
        btnVerDetalhes = new javax.swing.JButton();
        btnVoltar = new javax.swing.JButton();

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(248, 247, 255));
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent evt) {
                formWindowClosing(evt);
            }
        });

        pnlPrincipal.setBackground(new java.awt.Color(248, 247, 255));
        pnlPrincipal.setForeground(new java.awt.Color(248, 247, 255));

        lblBuscarServico.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblBuscarServico.setForeground(new java.awt.Color(149, 97, 203));
        lblBuscarServico.setText("Buscar Serviços");

        txtBuscarServicos.setBackground(new java.awt.Color(232, 228, 242));
        txtBuscarServicos.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        txtBuscarServicos.addActionListener(this::txtBuscarServicosActionPerformed);

        pnlFiltros.setBackground(new java.awt.Color(248, 247, 255));
        pnlFiltros.setForeground(new java.awt.Color(204, 0, 255));

        lblBairro.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblBairro.setForeground(new java.awt.Color(149, 97, 203));
        lblBairro.setText("Bairro");

        cmbBairro.setBackground(new java.awt.Color(232, 228, 242));
        cmbBairro.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Setor Bueno", "Setor Oeste", "Setor Marista", "Jardim America", "Setor Pedro Ludovico", "Setor Leste Universitario", "Setor Campinas", "Jardim Goiás" }));
        cmbBairro.addActionListener(this::cmbBairroActionPerformed);

        lblCategoria.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblCategoria.setForeground(new java.awt.Color(149, 97, 203));
        lblCategoria.setText("Categoria");

        cmbCategoria.setBackground(new java.awt.Color(232, 228, 242));
        cmbCategoria.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Todas as Categorias", "Banho e Tosa", "Clínica Veterinária", "Hotel Pet", "Taxi Dog", "Vacinação", "Produtos Pet" }));
        cmbCategoria.addActionListener(this::cmbCategoriaActionPerformed);

        pnlFiltroRapido.setBackground(new java.awt.Color(232, 228, 242));

        lblFiltroRapido.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblFiltroRapido.setForeground(new java.awt.Color(149, 97, 203));
        lblFiltroRapido.setText("Filtros Rápidos");

        btnBanhoTosa.setBackground(new java.awt.Color(232, 228, 242));
        btnBanhoTosa.setText("Banho e Tosa");
        btnBanhoTosa.addActionListener(this::btnBanhoTosaActionPerformed);

        btnClinicaVeterinaria.setBackground(new java.awt.Color(232, 228, 242));
        btnClinicaVeterinaria.setText("Clinica Veterinaria");
        btnClinicaVeterinaria.addActionListener(this::btnClinicaVeterinariaActionPerformed);

        btnHotelPet.setBackground(new java.awt.Color(232, 228, 242));
        btnHotelPet.setText("Hotel Pet");
        btnHotelPet.addActionListener(this::btnHotelPetActionPerformed);

        btnTaxiDog.setBackground(new java.awt.Color(232, 228, 242));
        btnTaxiDog.setText("Taxi Dog");
        btnTaxiDog.addActionListener(this::btnTaxiDogActionPerformed);

        btnVacinacao.setBackground(new java.awt.Color(232, 228, 242));
        btnVacinacao.setText("Vacinação");
        btnVacinacao.addActionListener(this::btnVacinacaoActionPerformed);

        btnProdutosPet.setBackground(new java.awt.Color(232, 228, 242));
        btnProdutosPet.setText("Produtos Pet");
        btnProdutosPet.addActionListener(this::btnProdutosPetActionPerformed);

        javax.swing.GroupLayout pnlFiltroRapidoLayout = new javax.swing.GroupLayout(pnlFiltroRapido);
        pnlFiltroRapido.setLayout(pnlFiltroRapidoLayout);
        pnlFiltroRapidoLayout.setHorizontalGroup(
            pnlFiltroRapidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFiltroRapidoLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlFiltroRapidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlFiltroRapidoLayout.createSequentialGroup()
                        .addComponent(btnHotelPet)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnTaxiDog)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnVacinacao)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnProdutosPet))
                    .addGroup(pnlFiltroRapidoLayout.createSequentialGroup()
                        .addComponent(btnBanhoTosa)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnClinicaVeterinaria))
                    .addComponent(lblFiltroRapido))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlFiltroRapidoLayout.setVerticalGroup(
            pnlFiltroRapidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFiltroRapidoLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblFiltroRapido)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlFiltroRapidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnBanhoTosa)
                    .addComponent(btnClinicaVeterinaria))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlFiltroRapidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnHotelPet)
                    .addComponent(btnTaxiDog)
                    .addComponent(btnVacinacao)
                    .addComponent(btnProdutosPet))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        iblResultados.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        iblResultados.setForeground(new java.awt.Color(149, 97, 203));
        iblResultados.setText("Serviços encontrados");

        tblServicos.setBackground(new java.awt.Color(232, 228, 242));
        tblServicos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "Nome", "Categoria", "Bairro"
            }
        ));
        jScrollPane2.setViewportView(tblServicos);

        btnVerDetalhes.setBackground(new java.awt.Color(232, 228, 242));
        btnVerDetalhes.setText("Ver Detalhes");
        btnVerDetalhes.addActionListener(this::btnVerDetalhesActionPerformed);

        javax.swing.GroupLayout pnlFiltrosLayout = new javax.swing.GroupLayout(pnlFiltros);
        pnlFiltros.setLayout(pnlFiltrosLayout);
        pnlFiltrosLayout.setHorizontalGroup(
            pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFiltrosLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlFiltrosLayout.createSequentialGroup()
                        .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblBairro)
                            .addComponent(cmbBairro, javax.swing.GroupLayout.PREFERRED_SIZE, 191, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lblCategoria)
                            .addComponent(cmbCategoria, javax.swing.GroupLayout.PREFERRED_SIZE, 197, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(12, 12, 12))
                    .addGroup(pnlFiltrosLayout.createSequentialGroup()
                        .addComponent(iblResultados)
                        .addContainerGap(300, Short.MAX_VALUE))
                    .addGroup(pnlFiltrosLayout.createSequentialGroup()
                        .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(pnlFiltroRapido, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.Alignment.LEADING))
                        .addContainerGap())))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlFiltrosLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnVerDetalhes, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        pnlFiltrosLayout.setVerticalGroup(
            pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFiltrosLayout.createSequentialGroup()
                .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblBairro)
                    .addComponent(lblCategoria))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(cmbBairro)
                    .addComponent(cmbCategoria, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(42, 42, 42)
                .addComponent(pnlFiltroRapido, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(iblResultados)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 12, Short.MAX_VALUE)
                .addComponent(btnVerDetalhes, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(23, 23, 23))
        );

        btnVoltar.setBackground(new java.awt.Color(248, 247, 255));
        btnVoltar.setFont(new java.awt.Font("sansserif", 1, 13)); // NOI18N
        btnVoltar.setForeground(new java.awt.Color(149, 97, 203));
        btnVoltar.setText("← Voltar");
        btnVoltar.setBorder(null);
        btnVoltar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnVoltar.setMargin(new java.awt.Insets(0, 0, 0, 0));
        btnVoltar.addActionListener(this::btnVoltarActionPerformed);

        javax.swing.GroupLayout pnlPrincipalLayout = new javax.swing.GroupLayout(pnlPrincipal);
        pnlPrincipal.setLayout(pnlPrincipalLayout);
        pnlPrincipalLayout.setHorizontalGroup(
            pnlPrincipalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlFiltros, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(pnlPrincipalLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlPrincipalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtBuscarServicos)
                    .addGroup(pnlPrincipalLayout.createSequentialGroup()
                        .addGroup(pnlPrincipalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblBuscarServico, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnVoltar))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        pnlPrincipalLayout.setVerticalGroup(
            pnlPrincipalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPrincipalLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(btnVoltar)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblBuscarServico, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtBuscarServicos, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlFiltros, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlPrincipal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlPrincipal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents


    private void txtBuscarServicosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBuscarServicosActionPerformed
        // Quando o cliente aperta Enter no campo de busca, procura pelo nome
        // usando a categoria escolhida no combo.
        buscarPorCategoria(cmbCategoria.getSelectedItem().toString());
    }//GEN-LAST:event_txtBuscarServicosActionPerformed

    private void btnBanhoTosaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBanhoTosaActionPerformed
        // TODO add your handling code here:
        // Seleciona a categoria Banho e Tosa.
        selecionarCategoria("Banho e Tosa");
    }//GEN-LAST:event_btnBanhoTosaActionPerformed

    private void btnClinicaVeterinariaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClinicaVeterinariaActionPerformed
        // TODO add your handling code here:
        // Seleciona a categoria Clínica Veterinária.
        selecionarCategoria("Clínica Veterinária");
    }//GEN-LAST:event_btnClinicaVeterinariaActionPerformed

    private void btnHotelPetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHotelPetActionPerformed
        // TODO add your handling code here:
        // Seleciona a categoria Hotel Pet.
        selecionarCategoria("Hotel Pet");
    }//GEN-LAST:event_btnHotelPetActionPerformed

    private void btnTaxiDogActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTaxiDogActionPerformed
        // TODO add your handling code here:
        // Seleciona a categoria Taxi Dog.
        selecionarCategoria("Taxi Dog");
    }//GEN-LAST:event_btnTaxiDogActionPerformed

    private void btnVacinacaoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVacinacaoActionPerformed
        // TODO add your handling code here:
        // Seleciona a categoria Produtos Pet.
        selecionarCategoria("Produtos Pet");
    }//GEN-LAST:event_btnVacinacaoActionPerformed

    private void btnProdutosPetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProdutosPetActionPerformed
        // TODO add your handling code here:
        buscarPorCategoria("Produtos Pet");
    }//GEN-LAST:event_btnProdutosPetActionPerformed

    private void btnVerDetalhesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVerDetalhesActionPerformed
        // TODO add your handling code here:
        try {
            int linha = tblServicos.getSelectedRow();

            if (linha == -1) {
                JOptionPane.showMessageDialog(this, "Selecione um serviço na tabela.");
                return;
            }
            // Converte a linha clicada para a posição real na lista
            // (caso a tabela esteja ordenada de outro jeito).
            int indice = tblServicos.convertRowIndexToModel(linha);
            Estabelecimento servico = servicosExibidos.get(indice);

            // Abre a tela de descrição passando o ID do estabelecimento.
            // A busca no banco já terminou aqui, então a nova tela pode
            // usar a conexão sem atrapalhar esta.
            TelaDescricaoPetshop tela = new TelaDescricaoPetshop(servico.getIdEstabelecimento());

            // Se deu erro ao carregar, a própria tela já se fechou.
            if (tela.isDisplayable()) {
                tela.setVisible(true);
            }
        } catch (Exception erro) {
            JOptionPane.showMessageDialog(this, "Erro ao abrir detalhes: " + erro.getMessage());
        }

    }//GEN-LAST:event_btnVerDetalhesActionPerformed

    private void cmbCategoriaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbCategoriaActionPerformed
        // TODO add your handling code here:
        // Evita realizar a busca antes de inicializar a tela.
        if (!telaInicializada) {
            return;
        }

        // Pega a categoria selecionada pelo cliente.
        String categoria = cmbCategoria.getSelectedItem().toString();

        // Atualiza a tabela de acordo com a categoria escolhida.
        buscarPorCategoria(categoria);
    }//GEN-LAST:event_cmbCategoriaActionPerformed

    private void cmbBairroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbBairroActionPerformed
        // TODO add your handling code here:

        // Evita buscas enquanto a tela ainda está carregando.
        if (!telaInicializada) {
            return;
        }

        // Mantém a categoria que o cliente já selecionou.
        String categoria = cmbCategoria.getSelectedItem().toString();

        // Atualiza a busca utilizando o novo bairro.
        buscarPorCategoria(categoria);
    }//GEN-LAST:event_cmbBairroActionPerformed

    private void btnVoltarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVoltarActionPerformed
        // TODO add your handling code here:
        // Retorna ao menu principal sem encerrar a sessão.
        voltarInicio();
    }//GEN-LAST:event_btnVoltarActionPerformed

    private void formWindowClosing(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowClosing
        // TODO add your handling code here:
    }//GEN-LAST:event_formWindowClosing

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
        java.awt.EventQueue.invokeLater(() -> new BuscarServicos().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBanhoTosa;
    private javax.swing.JButton btnClinicaVeterinaria;
    private javax.swing.JButton btnHotelPet;
    private javax.swing.JButton btnProdutosPet;
    private javax.swing.JButton btnTaxiDog;
    private javax.swing.JButton btnVacinacao;
    private javax.swing.JButton btnVerDetalhes;
    private javax.swing.JButton btnVoltar;
    private javax.swing.JComboBox<String> cmbBairro;
    private javax.swing.JComboBox<String> cmbCategoria;
    private javax.swing.JLabel iblResultados;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    private javax.swing.JLabel lblBairro;
    private javax.swing.JLabel lblBuscarServico;
    private javax.swing.JLabel lblCategoria;
    private javax.swing.JLabel lblFiltroRapido;
    private javax.swing.JPanel pnlFiltroRapido;
    private javax.swing.JPanel pnlFiltros;
    private javax.swing.JPanel pnlPrincipal;
    private javax.swing.JTable tblServicos;
    private javax.swing.JTextField txtBuscarServicos;
    // End of variables declaration//GEN-END:variables
}
