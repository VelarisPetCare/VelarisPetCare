package br.com.velarescare.model.Repository;

import br.com.velarescare.model.Model.Agendamento;
import br.com.velarescare.model.Model.Avaliacao;
import br.com.velarescare.model.Model.Cliente;
import br.com.velarescare.model.Model.Estabelecimento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Repository das avaliações: aqui ficam os comandos SQL da tabela avaliacao.
 *
 * A tabela avaliacao só guarda o id_agendamento. O cliente e o
 * estabelecimento são descobertos pelo próprio agendamento (INNER JOIN).
 */
public class AvaliacaoRepository {

    // Cadastra uma nova avaliação e devolve o ID criado
    public int cadastrarAvaliacao(Avaliacao avaliacao,
            Connection conexao) throws SQLException {

        String sql = "INSERT INTO avaliacao "
                + "(id_agendamento, nota, comentario) "
                + "VALUES (?, ?, ?) "
                + "RETURNING id_avaliacao";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, avaliacao.getAgendamento().getId());
            stmt.setInt(2, avaliacao.getNota());

            // O comentário é opcional, então pode ir vazio (NULL)
            stmt.setString(3, avaliacao.getComentario());

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt("id_avaliacao");
                }
            }
        }

        throw new SQLException("Não foi possível salvar a avaliação!");
    }

    // Verifica se aquele agendamento já foi avaliado
    public boolean existeAvaliacao(int idAgendamento,
            Connection conexao) throws SQLException {

        String sql = "SELECT 1 FROM avaliacao WHERE id_agendamento = ?";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idAgendamento);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return true;
                }
            }
        }

        return false;
    }

    // Calcula a nota média do estabelecimento com o AVG do SQL.
    // Retorna 0 quando ainda não existe nenhuma avaliação.
    public double calcularMedia(int idEstabelecimento,
            Connection conexao) throws SQLException {

        // COALESCE troca o NULL (sem avaliações) por 0
        String sql = "SELECT COALESCE(AVG(av.nota), 0) AS media "
                + "FROM avaliacao av "
                + "INNER JOIN agendamento a "
                + "ON av.id_agendamento = a.id_agendamento "
                + "WHERE a.id_estabelecimento = ?";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idEstabelecimento);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return rs.getDouble("media");
                }
            }
        }

        return 0;
    }

    // Conta quantas avaliações o estabelecimento recebeu com o COUNT
    public int contarAvaliacoes(int idEstabelecimento,
            Connection conexao) throws SQLException {

        String sql = "SELECT COUNT(*) AS quantidade "
                + "FROM avaliacao av "
                + "INNER JOIN agendamento a "
                + "ON av.id_agendamento = a.id_agendamento "
                + "WHERE a.id_estabelecimento = ?";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idEstabelecimento);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt("quantidade");
                }
            }
        }

        return 0;
    }

    // Lista as avaliações do estabelecimento, da mais nova para a mais antiga,
    // junto com o nome de quem avaliou.
    public ArrayList<Avaliacao> listarPorEstabelecimento(
            int idEstabelecimento, Connection conexao) throws SQLException {

        ArrayList<Avaliacao> lista = new ArrayList<>();

        // Dois INNER JOIN: avaliacao -> agendamento -> cliente
        String sql = "SELECT av.id_avaliacao, av.nota, av.comentario, "
                + "av.data_avaliacao, "
                + "a.id_agendamento, a.data, a.horario, a.status, "
                + "c.id_cliente, c.nome "
                + "FROM avaliacao av "
                + "INNER JOIN agendamento a "
                + "ON av.id_agendamento = a.id_agendamento "
                + "INNER JOIN cliente c ON a.id_cliente = c.id_cliente "
                + "WHERE a.id_estabelecimento = ? "
                + "ORDER BY av.data_avaliacao DESC, av.id_avaliacao DESC";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idEstabelecimento);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    // Só o ID e o nome do cliente interessam aqui.
                    // E-mail e telefone não são mostrados na avaliação.
                    Cliente cliente = new Cliente(
                            rs.getInt("id_cliente"),
                            rs.getString("nome"),
                            null,
                            null
                    );

                    Estabelecimento estabelecimento = new Estabelecimento();
                    estabelecimento.setIdEstabelecimento(idEstabelecimento);

                    Agendamento agendamento = new Agendamento(
                            rs.getInt("id_agendamento"),
                            cliente,
                            estabelecimento,
                            rs.getDate("data").toLocalDate(),
                            rs.getTime("horario").toLocalTime(),
                            rs.getString("status")
                    );

                    Avaliacao avaliacao = new Avaliacao(
                            rs.getInt("id_avaliacao"),
                            agendamento,
                            rs.getInt("nota"),
                            rs.getString("comentario"),
                            rs.getDate("data_avaliacao").toLocalDate()
                    );

                    lista.add(avaliacao);
                }
            }
        }

        return lista;
    }
}
