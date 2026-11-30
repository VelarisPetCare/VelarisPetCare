package persistencia;

import br.com.velarescare.model.Controller.ClienteController;
import br.com.velarescare.model.Model.Cliente;
import java.sql.Connection;
import java.util.Arrays;

public class TesteCliente {

    public static void main(String[] args) {

        ClienteController controller
                = new ClienteController();

        Cliente cliente = new Cliente(
                "Cliente Teste",
                "teste@email.com",
                "62999999999"
        );

        char[] senha
                = "MinhaSenhaExemplo2026".toCharArray();

        try (Connection conexao = ConexaoDB.getConexao()) {

            // Testar o cadastro
            int id = controller.cadastrarCliente(
                    cliente, senha, senha, conexao);

            if (id > 0) {
                System.out.println("Cliente cadastrado!");
                System.out.println("ID: " + id);
            } else {
                System.out.println("Dados invalidos!");
            }

            // Testar o login
            Cliente clienteLogado
                    = controller.realizarLogin(
                            "teste@email.com",
                            senha, conexao);

            if (clienteLogado != null) {

                System.out.println("Login realizado!");
                System.out.println("Usuario: "
                        + clienteLogado.getNome());

            } else {

                System.out.println("Login invalido!");

            }

        } catch (Exception e) {

            System.out.println("Erro: " + e.getMessage());

        } finally {

            Arrays.fill(senha, '\0');
        }
    }
}
