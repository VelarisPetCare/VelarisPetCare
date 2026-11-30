package br.com.velarescare.model;

import br.com.velarescare.view.cliente.TelaLogin;

public class Main {

    public static void main(String[] args) {

        // O sistema começa pelo login. Depois do login vem a tela de Início,
        // de onde o cliente vai para a busca, os agendamentos ou o cadastro.
        // Tudo roda no mesmo programa, então a SessaoCliente é compartilhada.
        java.awt.EventQueue.invokeLater(() -> {

            TelaLogin tela = new TelaLogin();

            tela.setVisible(true);
        });
    }
}