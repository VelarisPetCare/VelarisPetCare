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
//Guardar a lista de estabelecimentos encontrados na busca.
import java.util.ArrayList;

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

    //Filtro do Estabelecimento por ID
    public Estabelecimento buscarPorId(
            int idEstabelecimento,
            Connection conexao) throws SQLException {

        // Comando SQL para buscar os dados e fotografias
        String sql = "SELECT e.*, "
                + "f.fotografias[1] AS foto_principal, "
                + "f.fotografias[2] AS foto_2, "
                + "f.fotografias[3] AS foto_3, "
                + "f.fotografias[4] AS foto_4 "
                + "FROM estabelecimento e "
                + "LEFT JOIN fotografia_estabelecimento f "
                + "ON e.id_estabelecimento = f.id_estabelecimento "
                + "WHERE e.id_estabelecimento = ?";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

            // Informar o ID que será pesquisado
            stmt.setInt(1, idEstabelecimento);

            // Executar a consulta
            try (ResultSet rs = stmt.executeQuery()) {

                // Verificar se encontrou o estabelecimento
                if (rs.next()) {

                    // Criar um objeto vazio
                    Estabelecimento estabelecimento
                            = new Estabelecimento();

                    // Preencher os atributos do Model
                    estabelecimento.setIdEstabelecimento(
                            rs.getInt("id_estabelecimento"));

                    estabelecimento.setNome(rs.getString("nome"));
                    estabelecimento.setCategoria(rs.getString("categoria"));
                    estabelecimento.setBairro(rs.getString("bairro"));
                    estabelecimento.setEndereco(rs.getString("endereco"));
                    estabelecimento.setTelefone(rs.getString("telefone"));

                    estabelecimento.setHorarioFuncionamento(
                            rs.getString("horario_funcionamento"));

                    estabelecimento.setDescricao(
                            rs.getString("descricao"));

                    estabelecimento.setNomeSolicitante(
                            rs.getString("nome_solicitante"));

                    // Recuperar as fotografias do banco
                    byte[][] fotografias = new byte[4][];

                    fotografias[0] = rs.getBytes("foto_principal");
                    fotografias[1] = rs.getBytes("foto_2");
                    fotografias[2] = rs.getBytes("foto_3");
                    fotografias[3] = rs.getBytes("foto_4");

                    // Armazenar as fotografias no Model
                    estabelecimento.setFotografias(fotografias);

                    // Retornar o estabelecimento encontrado
                    return estabelecimento;
                }
            }
        }

        // Caso nenhum estabelecimento seja encontrado
        return null;
    }

    // Busca os estabelecimentos para a tela de busca e filtros.
    // Quando o bairro ou a categoria chegam vazios, aquele filtro é ignorado.
    public ArrayList<Estabelecimento> buscar(String nome,
            String bairro, String categoria,
            Connection conexao) throws SQLException {

        ArrayList<Estabelecimento> lista = new ArrayList<>();

        // O LIKE com % procura o texto em qualquer parte do nome.
        // O "? = ''" deixa o filtro de lado quando ele não foi escolhido.
        String sql = "SELECT id_estabelecimento, nome, categoria, bairro, "
                + "endereco, telefone, horario_funcionamento, descricao "
                + "FROM estabelecimento "
                + "WHERE LOWER(nome) LIKE LOWER(?) "
                + "AND (? = '' OR LOWER(TRIM(bairro)) = LOWER(TRIM(?))) "
                + "AND (? = '' OR categoria = ?) "
                + "ORDER BY nome";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, "%" + nome.trim() + "%");
            stmt.setString(2, bairro);
            stmt.setString(3, bairro);
            stmt.setString(4, categoria);
            stmt.setString(5, categoria);

            try (ResultSet rs = stmt.executeQuery()) {

                // Cada linha do resultado vira um objeto Estabelecimento
                while (rs.next()) {

                    Estabelecimento estabelecimento = new Estabelecimento();

                    estabelecimento.setIdEstabelecimento(
                            rs.getInt("id_estabelecimento"));
                    estabelecimento.setNome(rs.getString("nome"));
                    estabelecimento.setCategoria(rs.getString("categoria"));
                    estabelecimento.setBairro(rs.getString("bairro"));
                    estabelecimento.setEndereco(rs.getString("endereco"));
                    estabelecimento.setTelefone(rs.getString("telefone"));
                    estabelecimento.setHorarioFuncionamento(
                            rs.getString("horario_funcionamento"));
                    estabelecimento.setDescricao(rs.getString("descricao"));

                    lista.add(estabelecimento);
                }
            }
        }

        return lista;
    }
}
