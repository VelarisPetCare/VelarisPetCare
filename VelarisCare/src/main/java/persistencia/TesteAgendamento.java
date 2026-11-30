package persistencia;

import br.com.velarescare.model.Controller.AgendamentoController;
import br.com.velarescare.model.Controller.ClienteController;
import br.com.velarescare.model.Controller.DescricaoController;

import br.com.velarescare.model.Model.Agendamento;
import br.com.velarescare.model.Model.Cliente;
import br.com.velarescare.model.Model.Estabelecimento;
import br.com.velarescare.model.Sessao.SessaoCliente;

import java.sql.Connection;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;

public class TesteAgendamento {

    public static void main(String[] args) {

        ClienteController clienteController
                = new ClienteController();

        DescricaoController descricaoController
                = new DescricaoController();

        AgendamentoController agendamentoController
                = new AgendamentoController();

        char[] senha = "VelarisCliente2026".toCharArray();

        try (Connection conexao = ConexaoDB.getConexao()) {

            // Realizar o login do cliente
            Cliente cliente = clienteController.realizarLogin(
                    "cliente@velaris.com", senha, conexao);

            if (cliente == null) {

                System.out.println("Login invalido!");
                return;
            }

            SessaoCliente.iniciarSessao(cliente);

            // Buscar o estabelecimento pelo ID
            Estabelecimento estabelecimento
                    = descricaoController.buscarEstabelecimento(
                            2, conexao);

            if (estabelecimento == null) {

                System.out.println("Estabelecimento nao encontrado!");
                return;
            }

            // Criar o agendamento
            Agendamento agendamento = new Agendamento(
                    cliente,
                    estabelecimento,
                    //Define a data do agendamento para amanhã
                    LocalDate.now().plusDays(1),
                    LocalTime.of(14, 30)
            );

            // Cadastrar o agendamento
            int resultado
                    = agendamentoController.cadastrarAgendamento(
                            agendamento, conexao);

            if (resultado > 0) {

                System.out.println("Agendamento realizado!");
                System.out.println("ID: " + resultado);
                System.out.println("Cliente: " + cliente.getNome());
                System.out.println("Estabelecimento: "
                        + estabelecimento.getNome());

                System.out.println("Data: " + agendamento.getData());
                System.out.println("Horario: " + agendamento.getHorario());
                System.out.println("Status: PENDENTE");

            } else if (resultado == -1) {

                System.out.println("Ja existe um agendamento ativo!");

            } else {

                System.out.println("Dados invalidos!");
            }

        } catch (Exception e) {

            System.out.println("Erro: " + e.getMessage());

        } finally {

            Arrays.fill(senha, '\0');
            SessaoCliente.encerrarSessao();
        }
    }
}
