/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package view.agendamento;

import Controller.AgendamentoController;
import Model.Agendamento;
import Model.SessaoCliente;
import view.avaliacao.TelaAvaliacao;

import persistencia.ConexaoDB;
import java.sql.Connection;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.awt.Font;
import javax.swing.JFrame;

/**
 * Tela onde o cliente vê os próprios agendamentos.
 *
 * Os dados vêm do AgendamentoController, que usa o ID da sessão. Por isso o
 * cliente nunca vê nem cancela agendamentos de outra pessoa.
 *
 * @author arthur
 */
public class TelaMeusAgendamentos extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(TelaMeusAgendamentos.class.getName());

    // Guarda os agendamentos na mesma ordem das linhas da tabela.
    // Assim, a linha 0 da tabela é o agendamento 0 da lista.
    private ArrayList<Agendamento> agendamentos = new ArrayList<>();

    private AgendamentoController controller = new AgendamentoController();

    /**
     * Creates new form TelaMeusAgendamentos
     */
    // Guarda a referência da tela Início.
    private JFrame telaAnterior;

    public TelaMeusAgendamentos() {
        initComponents();

        setLocationRelativeTo(null);

        // Deixa escolher só uma linha por vez
        tblAgendamentos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Aparência da tabela: linhas mais altas e cabeçalho em negrito
        tblAgendamentos.setRowHeight(28);
        tblAgendamentos.getTableHeader().setFont(new Font("sansserif", Font.BOLD, 13));
        tblAgendamentos.getTableHeader().setBackground(new Color(222, 221, 232));

        // Não deixa arrastar as colunas para outra posição
        tblAgendamentos.getTableHeader().setReorderingAllowed(false);

        // O nome do estabelecimento ganha mais espaço que as outras colunas
        tblAgendamentos.getColumnModel().getColumn(0).setPreferredWidth(260);

        // Centraliza Data, Horário e Status (colunas 1, 2 e 3)
        DefaultTableCellRenderer centralizado = new DefaultTableCellRenderer();
        centralizado.setHorizontalAlignment(SwingConstants.CENTER);

        for (int i = 1; i < 4; i++) {
            tblAgendamentos.getColumnModel().getColumn(i).setCellRenderer(centralizado);
        }

        // Sem login não tem o que mostrar
        if (SessaoCliente.estaLogado() == false) {

            JOptionPane.showMessageDialog(this,
                    "Realize o login para ver seus agendamentos!");

            dispose();
            return;
        }

        carregarAgendamentos();
    }

    public TelaMeusAgendamentos(JFrame telaAnterior) {

        // Executa o construtor original para inicializar a tela
        // e carregar os agendamentos do cliente logado.
        this();

        // Guarda a janela que abriu esta tela.
        this.telaAnterior = telaAnterior;
    }

    private void voltarInicio() {

        // Exibe novamente a janela Início.
        if (telaAnterior != null) {
            telaAnterior.setVisible(true);
        }

        // Fecha a tela de agendamentos.
        this.dispose();
    }

    // Busca os agendamentos no banco e coloca na tabela.
    // É chamado quando a tela abre e depois de um cancelamento.
    private void carregarAgendamentos() {

        DefaultTableModel modelo = (DefaultTableModel) tblAgendamentos.getModel();

        // Limpa a tabela antes de preencher de novo
        modelo.setRowCount(0);

        try (Connection conexao = ConexaoDB.getConexao()) {

            agendamentos = controller.listarMeusAgendamentos(conexao);

        } catch (Exception e) {

            JOptionPane.showMessageDialog(this,
                    "Erro ao buscar seus agendamentos!",
                    "Erro",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Formatos para mostrar a data e o horário do jeito brasileiro
        DateTimeFormatter formatoData = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter formatoHora = DateTimeFormatter.ofPattern("HH:mm");

        for (Agendamento agendamento : agendamentos) {

            Object[] linha = {
                agendamento.getEstabelecimento().getNome(),
                agendamento.getData().format(formatoData),
                agendamento.getHorario().format(formatoHora),
                agendamento.getStatus()
            };

            modelo.addRow(linha);
        }

        if (agendamentos.isEmpty()) {
            lblSubtitulo.setText("Você ainda não tem agendamentos.");
        }
    }

    // Devolve o agendamento da linha selecionada, ou null se nenhuma foi escolhida
    private Agendamento agendamentoSelecionado() {

        int linha = tblAgendamentos.getSelectedRow();

        if (linha == -1) {
            JOptionPane.showMessageDialog(this,
                    "Selecione um agendamento na tabela!");
            return null;
        }

        return agendamentos.get(tblAgendamentos.convertRowIndexToModel(linha));
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlPrincipal = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        lblSubtitulo = new javax.swing.JLabel();
        scrAgendamentos = new javax.swing.JScrollPane();
        tblAgendamentos = new javax.swing.JTable();
        btnCancelar = new view.componentes.BotaoArredondado();
        btnAvaliar = new view.componentes.BotaoArredondado();
        lblVoltar = new javax.swing.JLabel();
        btnVoltar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Meus agendamentos");
        setResizable(false);

        pnlPrincipal.setBackground(new java.awt.Color(242, 241, 247));
        pnlPrincipal.setPreferredSize(new java.awt.Dimension(640, 470));
        pnlPrincipal.setLayout(null);

        lblTitulo.setFont(new java.awt.Font("sansserif", 1, 22)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(41, 29, 57));
        lblTitulo.setText("Meus agendamentos");
        pnlPrincipal.add(lblTitulo);
        lblTitulo.setBounds(30, 30, 580, 32);

        lblSubtitulo.setForeground(new java.awt.Color(101, 71, 133));
        lblSubtitulo.setText("Selecione um agendamento na tabela para cancelar ou avaliar");
        pnlPrincipal.add(lblSubtitulo);
        lblSubtitulo.setBounds(30, 70, 580, 20);

        tblAgendamentos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Estabelecimento", "Data", "Horário", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrAgendamentos.setViewportView(tblAgendamentos);

        pnlPrincipal.add(scrAgendamentos);
        scrAgendamentos.setBounds(30, 100, 580, 260);

        btnCancelar.setText("Cancelar agendamento");
        btnCancelar.setRaio(16);
        btnCancelar.addActionListener(this::btnCancelarActionPerformed);
        pnlPrincipal.add(btnCancelar);
        btnCancelar.setBounds(30, 380, 280, 42);

        btnAvaliar.setText("Avaliar atendimento");
        btnAvaliar.setRaio(16);
        btnAvaliar.addActionListener(this::btnAvaliarActionPerformed);
        pnlPrincipal.add(btnAvaliar);
        btnAvaliar.setBounds(330, 380, 280, 42);

        lblVoltar.setForeground(new java.awt.Color(128, 84, 172));
        lblVoltar.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblVoltar.setText("Voltar");
        lblVoltar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lblVoltar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lblVoltarMouseClicked(evt);
            }
        });
        pnlPrincipal.add(lblVoltar);
        lblVoltar.setBounds(30, 440, 580, 24);

        btnVoltar.setBackground(new java.awt.Color(242, 241, 247));
        btnVoltar.setFont(new java.awt.Font("sansserif", 1, 13)); // NOI18N
        btnVoltar.setForeground(new java.awt.Color(149, 97, 203));
        btnVoltar.setText("← Voltar");
        btnVoltar.setBorder(null);
        btnVoltar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnVoltar.setMargin(new java.awt.Insets(0, 0, 0, 0));
        btnVoltar.addActionListener(this::btnVoltarActionPerformed);
        pnlPrincipal.add(btnVoltar);
        btnVoltar.setBounds(30, 10, 56, 18);

        getContentPane().add(pnlPrincipal, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarActionPerformed
        Agendamento agendamento = agendamentoSelecionado();

        if (agendamento == null) {
            return;
        }

        // Só dá para cancelar o que ainda está ativo
        if (agendamento.getStatus().equals("PENDENTE") == false
                && agendamento.getStatus().equals("CONFIRMADO") == false) {

            JOptionPane.showMessageDialog(this,
                    "Somente agendamentos PENDENTES ou CONFIRMADOS "
                    + "podem ser cancelados.");
            return;
        }

        // Pergunta antes, porque o cancelamento não pode ser desfeito
        int resposta = JOptionPane.showConfirmDialog(this,
                "Deseja mesmo cancelar o agendamento em "
                + agendamento.getEstabelecimento().getNome() + "?",
                "Cancelar agendamento",
                JOptionPane.YES_NO_OPTION);

        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }

        boolean cancelou;

        try (Connection conexao = ConexaoDB.getConexao()) {

            cancelou = controller.cancelarAgendamento(
                    agendamento.getId(), conexao);

        } catch (Exception e) {

            JOptionPane.showMessageDialog(this,
                    "Erro ao cancelar o agendamento!",
                    "Erro",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (cancelou) {
            JOptionPane.showMessageDialog(this, "Agendamento cancelado!");
        } else {
            JOptionPane.showMessageDialog(this,
                    "Não foi possível cancelar este agendamento.");
        }

        // Atualiza a tabela com o status novo
        carregarAgendamentos();
    }//GEN-LAST:event_btnCancelarActionPerformed

    private void btnAvaliarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAvaliarActionPerformed
        Agendamento agendamento = agendamentoSelecionado();

        if (agendamento == null) {
            return;
        }

        // Só pode avaliar depois que o atendimento foi concluído.
        // O AvaliacaoController confere isso de novo no banco.
        if (agendamento.getStatus().equals("CONCLUIDO") == false) {

            JOptionPane.showMessageDialog(this,
                    "Você só pode avaliar depois que o atendimento "
                    + "for CONCLUÍDO.");
            return;
        }

        TelaAvaliacao tela = new TelaAvaliacao(agendamento);

        if (tela.isDisplayable()) {
            tela.setVisible(true);
        }
    }//GEN-LAST:event_btnAvaliarActionPerformed

    private void lblVoltarMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lblVoltarMouseClicked
        // Fecha somente esta janela
        dispose();
    }//GEN-LAST:event_lblVoltarMouseClicked

    private void btnVoltarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVoltarActionPerformed
        // TODO add your handling code here:
        // Retorna ao menu principal sem encerrar a sessão.
        voltarInicio();
    }//GEN-LAST:event_btnVoltarActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private view.componentes.BotaoArredondado btnAvaliar;
    private view.componentes.BotaoArredondado btnCancelar;
    private javax.swing.JButton btnVoltar;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblVoltar;
    private javax.swing.JPanel pnlPrincipal;
    private javax.swing.JScrollPane scrAgendamentos;
    private javax.swing.JTable tblAgendamentos;
    // End of variables declaration//GEN-END:variables
}
