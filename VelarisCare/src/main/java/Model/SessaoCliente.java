package Model;

import Model.Cliente;

public class SessaoCliente {

    //Controla apenas os usuários autenticados utilizando o "static"
    //Não possui tabela no banco de dados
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