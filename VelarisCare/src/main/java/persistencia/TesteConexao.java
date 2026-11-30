/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package persistencia;

import java.sql.Connection;

public class TesteConexao {

    public static void main(String[] args) {

// Tenta estabelecer uma conexão com o PostgreSQL
        try (Connection conexao = ConexaoDB.getConexao()) {

            System.out.println("Conexão realizada com sucesso!");
// Captura a exceção e exibe a mensagem de erro no console
        } catch (Exception e) {

            System.out.println("Erro de conexão: " + e.getMessage());

        }
    }
}