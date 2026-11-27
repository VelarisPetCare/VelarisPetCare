package br.com.velarescare.model.Repository;

import br.com.velarescare.model.Model.Cliente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ClienteRepository {

    // Cadastrar um novo cliente
    public int cadastrarCliente(Cliente cliente,
            String senhaHash, Connection conexao) throws SQLException {

        String sql = "INSERT INTO cliente "
                + "(nome, email, telefone, senha_hash) "
                + "VALUES (?, ?, ?, ?) "
                + "RETURNING id_cliente";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, cliente.getNome());
            stmt.setString(2, cliente.getEmail());
            stmt.setString(3, cliente.getTelefone());
            stmt.setString(4, senhaHash);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt("id_cliente");
                }
            }
        }

        throw new SQLException("Não foi possível cadastrar o cliente!");
    }

    // Buscar um cliente pelo e-mail
    public Cliente buscarPorEmail(String email,
            Connection conexao) throws SQLException {

        String sql = "SELECT id_cliente, nome, email, telefone "
                + "FROM cliente "
                + "WHERE LOWER(TRIM(email)) = LOWER(TRIM(?))";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, email);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {

                    Cliente cliente = new Cliente(
                            rs.getInt("id_cliente"),
                            rs.getString("nome"),
                            rs.getString("email"),
                            rs.getString("telefone")
                    );

                    return cliente;
                }
            }
        }

        return null;
    }

    // Buscar um cliente pelo ID
    public Cliente buscarPorId(int idCliente,
            Connection conexao) throws SQLException {

        String sql = "SELECT id_cliente, nome, email, telefone "
                + "FROM cliente WHERE id_cliente = ?";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idCliente);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {

                    Cliente cliente = new Cliente(
                            rs.getInt("id_cliente"),
                            rs.getString("nome"),
                            rs.getString("email"),
                            rs.getString("telefone")
                    );

                    return cliente;
                }
            }
        }

        return null;
    }

    // Recuperar o hash da senha para autenticação
    //Ajuda com IA
    public String buscarSenhaHashPorId(int idCliente,
            Connection conexao) throws SQLException {

        String sql = "SELECT senha_hash FROM cliente "
                + "WHERE id_cliente = ?";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idCliente);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return rs.getString("senha_hash");
                }
            }
        }

        return null;
    }
}