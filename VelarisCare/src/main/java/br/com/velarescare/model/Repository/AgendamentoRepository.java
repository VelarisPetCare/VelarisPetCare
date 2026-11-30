package br.com.velarescare.model.Repository;

import br.com.velarescare.model.Model.Agendamento;
import br.com.velarescare.model.Model.Cliente;
import br.com.velarescare.model.Model.Estabelecimento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.sql.Time;
import java.util.ArrayList;

public class AgendamentoRepository {

    // Cadastrar um novo agendamento
    public int cadastrarAgendamento(Agendamento agendamento,
            Connection conexao) throws SQLException {

        // Os pontos de interrogação serão trocados pelos dados do agendamento.
        // O RETURNING devolve o ID que o PostgreSQL acabou de criar.
        String sql = "INSERT INTO agendamento "
                + "(id_cliente, id_estabelecimento, data, horario, status) "
                + "VALUES (?, ?, ?, ?, ?) "
                + "RETURNING id_agendamento";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

            //No agendamento há o cliente e ID, por isso uso get nos 2
            stmt.setInt(1, agendamento.getCliente().getId());

            stmt.setInt(2, agendamento.getEstabelecimento()
                    .getIdEstabelecimento());

            stmt.setDate(3, Date.valueOf(agendamento.getData()));

            stmt.setTime(4, Time.valueOf(agendamento.getHorario()));

            // Todo agendamento novo começa como PENDENTE
            stmt.setString(5, "PENDENTE");

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt("id_agendamento");
                }
            }
        }

        throw new SQLException(
                "Não foi possível realizar o agendamento!");
    }

    // Verificar se o cliente possui um agendamento ativo
    public boolean existeAgendamentoAtivo(int idCliente,
            int idEstabelecimento,
            Connection conexao) throws SQLException {

        // PENDENTE e CONFIRMADO contam como agendamento ativo
        String sql = "SELECT 1 FROM agendamento "
                + "WHERE id_cliente = ? "
                + "AND id_estabelecimento = ? "
                + "AND status IN ('PENDENTE', 'CONFIRMADO')";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idCliente);
            stmt.setInt(2, idEstabelecimento);

            try (ResultSet rs = stmt.executeQuery()) {

                // Se encontrar algum agendamento ativo, retorna true
                if (rs.next()) {
                    return true;
                }
            }
        }

        return false;
    }

    // Lista os agendamentos de UM cliente, do mais novo para o mais antigo.
    // O INNER JOIN junta o agendamento com o estabelecimento para pegar o nome.
    public ArrayList<Agendamento> listarPorCliente(int idCliente,
            Connection conexao) throws SQLException {

        ArrayList<Agendamento> lista = new ArrayList<>();

        String sql = "SELECT a.id_agendamento, a.data, a.horario, a.status, "
                + "c.id_cliente, c.nome AS nome_cliente, c.email, c.telefone, "
                + "e.id_estabelecimento, e.nome AS nome_estabelecimento "
                + "FROM agendamento a "
                + "INNER JOIN cliente c ON a.id_cliente = c.id_cliente "
                + "INNER JOIN estabelecimento e "
                + "ON a.id_estabelecimento = e.id_estabelecimento "
                + "WHERE a.id_cliente = ? "
                + "ORDER BY a.data DESC, a.horario DESC";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idCliente);

            try (ResultSet rs = stmt.executeQuery()) {

                // Cada linha vira um objeto Agendamento na lista
                while (rs.next()) {
                    lista.add(montarAgendamento(rs));
                }
            }
        }

        return lista;
    }

    // Busca um agendamento pelo ID, com o cliente e o estabelecimento.
    // Serve para conferir no banco de quem é o agendamento e qual o status.
    public Agendamento buscarPorId(int idAgendamento,
            Connection conexao) throws SQLException {

        String sql = "SELECT a.id_agendamento, a.data, a.horario, a.status, "
                + "c.id_cliente, c.nome AS nome_cliente, c.email, c.telefone, "
                + "e.id_estabelecimento, e.nome AS nome_estabelecimento "
                + "FROM agendamento a "
                + "INNER JOIN cliente c ON a.id_cliente = c.id_cliente "
                + "INNER JOIN estabelecimento e "
                + "ON a.id_estabelecimento = e.id_estabelecimento "
                + "WHERE a.id_agendamento = ?";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idAgendamento);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return montarAgendamento(rs);
                }
            }
        }

        return null;
    }

    // Cancela o agendamento somente se ele for do cliente informado
    // e ainda estiver ativo. Retorna true se alguma linha foi alterada.
    public boolean cancelarAgendamento(int idAgendamento, int idCliente,
            Connection conexao) throws SQLException {

        // O "id_cliente = ?" impede cancelar o agendamento de outra pessoa.
        // O "status IN (...)" impede que CONCLUIDO ou CANCELADO mudem.
        String sql = "UPDATE agendamento SET status = 'CANCELADO' "
                + "WHERE id_agendamento = ? "
                + "AND id_cliente = ? "
                + "AND status IN ('PENDENTE', 'CONFIRMADO')";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idAgendamento);
            stmt.setInt(2, idCliente);

            // executeUpdate devolve quantas linhas foram alteradas
            int linhasAlteradas = stmt.executeUpdate();

            if (linhasAlteradas > 0) {
                return true;
            }
        }

        return false;
    }

    // Procura um agendamento CONCLUIDO do cliente naquele estabelecimento
    // que ainda não recebeu avaliação. Retorna 0 se não existir nenhum.
    public int buscarConcluidoSemAvaliacao(int idCliente,
            int idEstabelecimento, Connection conexao) throws SQLException {

        // O LEFT JOIN traz o agendamento mesmo sem avaliação.
        // O "av.id_avaliacao IS NULL" pega só os que não foram avaliados.
        String sql = "SELECT a.id_agendamento FROM agendamento a "
                + "LEFT JOIN avaliacao av "
                + "ON a.id_agendamento = av.id_agendamento "
                + "WHERE a.id_cliente = ? "
                + "AND a.id_estabelecimento = ? "
                + "AND a.status = 'CONCLUIDO' "
                + "AND av.id_avaliacao IS NULL "
                + "ORDER BY a.data DESC "
                + "LIMIT 1";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idCliente);
            stmt.setInt(2, idEstabelecimento);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt("id_agendamento");
                }
            }
        }

        return 0;
    }

    // Monta o objeto Agendamento com os dados da linha atual do ResultSet.
    // Fica separado porque listarPorCliente e buscarPorId usam o mesmo SELECT.
    private Agendamento montarAgendamento(ResultSet rs) throws SQLException {

        Cliente cliente = new Cliente(
                rs.getInt("id_cliente"),
                rs.getString("nome_cliente"),
                rs.getString("email"),
                rs.getString("telefone")
        );

        Estabelecimento estabelecimento = new Estabelecimento();
        estabelecimento.setIdEstabelecimento(rs.getInt("id_estabelecimento"));
        estabelecimento.setNome(rs.getString("nome_estabelecimento"));

        return new Agendamento(
                rs.getInt("id_agendamento"),
                cliente,
                estabelecimento,
                rs.getDate("data").toLocalDate(),
                rs.getTime("horario").toLocalTime(),
                rs.getString("status")
        );
    }
}
