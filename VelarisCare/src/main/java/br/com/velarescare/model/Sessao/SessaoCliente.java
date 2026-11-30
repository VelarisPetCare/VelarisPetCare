package br.com.velarescare.model.Sessao;

import br.com.velarescare.model.Model.Cliente;

public class SessaoCliente {

    private static Cliente clienteLogado;

    // Armazenar o cliente autenticado
    public static void iniciarSessao(Cliente cliente) {
        clienteLogado = cliente;
    }

    // Recuperar o cliente autenticado
    public static Cliente getCliente() {
        return clienteLogado;
    }

    // Verificar se existe um cliente autenticado
    public static boolean estaLogado() {
        return clienteLogado != null;
    }

    // Encerrar a sessão do cliente
    public static void encerrarSessao() {
        clienteLogado = null;
    }
}