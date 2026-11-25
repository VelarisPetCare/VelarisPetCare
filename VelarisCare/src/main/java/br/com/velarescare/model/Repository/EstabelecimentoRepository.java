/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.velarescare.model.Repository;

/**
 *
 * @author arthur
 */
import br.com.velarescare.model.Model.Estabelecimento;
//Representar a conexão com o banco de dados.
import java.sql.Connection;
//Preparar e executar comandos SQL com parâmetros.
import java.sql.PreparedStatement;
//Representar erros relacionados ao banco de dados.
import java.sql.SQLException;
//Recuperar o resultado retornado pelo banco de dados.
import java.sql.ResultSet;
//Identificar o tipo SQL de um parâmetro, inclusive quando ele é nulo.
import java.sql.Types;

public class EstabelecimentoRepository {

    //Tipo int para retornar o ID do estabelecimento cadastrado
    public int cadastrarEstabelecimento(Estabelecimento estabelecimento, Connection conexao)
            throws SQLException {
        // Comando SQL para cadastrar o estabelecimento
        String sql = "INSERT INTO estabelecimento "
                + "(nome, categoria, bairro, endereco, telefone, "
                + "horario_funcionamento, descricao, nome_solicitante) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?) "
                + "RETURNING id_estabelecimento";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, estabelecimento.getNome());
            stmt.setString(2, estabelecimento.getCategoria());
            stmt.setString(3, estabelecimento.getBairro());
            stmt.setString(4, estabelecimento.getEndereco());
            stmt.setString(5, estabelecimento.getTelefone());
            stmt.setString(6, estabelecimento.getHorarioFuncionamento());
            stmt.setString(7, estabelecimento.getDescricao());
            stmt.setString(8, estabelecimento.getNomeSolicitante());

            // Executar o INSERT e recuperar o resultado
            try (ResultSet rs = stmt.executeQuery()) {

                // Verificar se existe um resultado
                if (rs.next()) {

                    // Retornar o ID gerado pelo PostgreSQL
                    return rs.getInt("id_estabelecimento");
                }
            }
        }

        throw new SQLException("Não foi possível recuperar o ID.");
    }

    public void cadastrarFotografias(
            int idEstabelecimento,
            byte[][] fotografias,
            Connection conexao) throws SQLException {

        String sql = "INSERT INTO fotografia_estabelecimento "
                + "(id_estabelecimento, fotografias) "
                + "VALUES (?, ARRAY[?::bytea, ?::bytea, "
                + "?::bytea, ?::bytea])";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

            // Informar o ID do estabelecimento
            stmt.setInt(1, idEstabelecimento);

            // Percorrer o array de fotografias
            for (int i = 0; i < fotografias.length; i++) {

                if (fotografias[i] != null) {

                    // Enviar os bytes da fotografia
                    stmt.setBytes(i + 2, fotografias[i]);

                } else {

                    // Enviar NULL caso não exista fotografia
                    stmt.setNull(i + 2, Types.BINARY);
                }
            }

            // Executar o cadastro das fotografias
            stmt.executeUpdate();
        }
    }
}
