package br.com.velarescare.model.Controller;

import br.com.velarescare.model.Model.Agendamento;
import br.com.velarescare.model.Repository.AgendamentoRepository;
import br.com.velarescare.model.Sessao.SessaoCliente;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;

/**
 * Controller dos agendamentos.
 *
 * Fica no meio do caminho entre as telas e o AgendamentoRepository:
 * confere as regras (cliente logado, data no futuro, sem duplicar)
 * e só depois manda o Repository mexer no banco.
 */
public class AgendamentoController {

    private AgendamentoRepository repository
            = new AgendamentoRepository();

    // Verifica se a data e o horário ainda vão acontecer.
    // A tela usa este método para mostrar a mensagem certa,
    // e o validarAgendamento usa de novo por segurança.
    public boolean dataHorarioNoFuturo(LocalDate data, LocalTime horario) {

        if (data == null || horario == null) {
            return false;
        }

        // Junta a data e o horário em um só valor para comparar com agora
        LocalDateTime dataHoraAgendamento = LocalDateTime.of(data, horario);

        if (dataHoraAgendamento.isAfter(LocalDateTime.now())) {
            return true;
        }

        return false;
    }

    // Validar os dados do agendamento
    public boolean validarAgendamento(Agendamento agendamento) {

        if (agendamento == null) {
            return false;
        }

        // Verifica se o cliente está logado antes de agendar
        if (SessaoCliente.estaLogado() == false) {
            return false;
        }

        if (agendamento.getCliente() == null
                || agendamento.getCliente().getId() <= 0) {

            return false;
        }

        // O agendamento precisa ser do próprio cliente logado.
        // Assim ninguém agenda no nome de outra pessoa.
        if (agendamento.getCliente().getId()
                != SessaoCliente.getCliente().getId()) {

            return false;
        }

        if (agendamento.getEstabelecimento() == null
                || agendamento.getEstabelecimento()
                        .getIdEstabelecimento() <= 0) {

            return false;
        }

        // Não deixa agendar no passado
        if (dataHorarioNoFuturo(agendamento.getData(),
                agendamento.getHorario()) == false) {

            return false;
        }

        return true;
    }

    // Verificar se existe agendamento ativo
    public boolean existeAgendamentoAtivo(
            int idEstabelecimento,
            Connection conexao) throws SQLException {

        if (SessaoCliente.estaLogado() == false) {
            return false;
        }

        // Pega o ID do cliente que está usando o sistema
        int idCliente = SessaoCliente.getCliente().getId();

        return repository.existeAgendamentoAtivo(
                idCliente, idEstabelecimento, conexao);
    }

    // Cadastrar um novo agendamento.
    // Retorna o ID criado, 0 se os dados forem inválidos
    // ou -1 se já existir um agendamento ativo.
    public int cadastrarAgendamento(
            Agendamento agendamento,
            Connection conexao) throws SQLException {

        if (validarAgendamento(agendamento) == false) {
            return 0;
        }

        int idEstabelecimento = agendamento
                .getEstabelecimento()
                .getIdEstabelecimento();

        // Esta conferência é para mostrar uma mensagem amigável.
        // Quem garante mesmo é o índice único do banco.
        if (existeAgendamentoAtivo(
                idEstabelecimento, conexao)) {

            return -1;
        }

        try {

            return repository.cadastrarAgendamento(
                    agendamento, conexao);

        } catch (SQLException e) {

            // 23505 é o código do PostgreSQL para "valor duplicado".
            // Acontece se o índice uq_agendamento_ativo barrar o INSERT.
            if ("23505".equals(e.getSQLState())) {
                return -1;
            }

            // 23503 é o código de chave estrangeira inválida
            // (por exemplo, um estabelecimento que não existe).
            if ("23503".equals(e.getSQLState())) {
                return 0;
            }

            throw e;
        }
    }

    // Lista somente os agendamentos do cliente logado.
    // O ID vem da sessão, e não da tela, para ninguém ver os de outra pessoa.
    public ArrayList<Agendamento> listarMeusAgendamentos(
            Connection conexao) throws SQLException {

        if (SessaoCliente.estaLogado() == false) {
            return new ArrayList<>();
        }

        int idCliente = SessaoCliente.getCliente().getId();

        return repository.listarPorCliente(idCliente, conexao);
    }

    // Cancela um agendamento do cliente logado.
    // Retorna true se deu certo.
    public boolean cancelarAgendamento(int idAgendamento,
            Connection conexao) throws SQLException {

        if (SessaoCliente.estaLogado() == false) {
            return false;
        }

        if (idAgendamento <= 0) {
            return false;
        }

        int idCliente = SessaoCliente.getCliente().getId();

        // O próprio UPDATE confere se o agendamento é deste cliente
        // e se ele ainda está PENDENTE ou CONFIRMADO.
        return repository.cancelarAgendamento(
                idAgendamento, idCliente, conexao);
    }
}
