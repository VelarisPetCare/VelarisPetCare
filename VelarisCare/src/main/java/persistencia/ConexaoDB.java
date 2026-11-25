package persistencia;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author arthur
 */
public class ConexaoDB {
        private static Connection conexao = null;
    public static Connection getConexao() throws Exception{
          try{
//            "conexao.isClosed()" -> para evitar 
//             problema em cadastrar um segundo estabelecimento após o primeiro
              if(conexao == null || conexao.isClosed()){
                  String driver = "org.postgresql.Driver";
                  String url = "jdbc:postgresql://localhost:5432/velariscare";
                  String user = "postgres";
                  String password = "projetoPIturma01";
                  
                  Class.forName(driver);
                  conexao = DriverManager.getConnection(url, user, password);
              }
          }catch(ClassNotFoundException e){
              throw new Exception("Erro no Drive do Banco: " + e.getMessage());
          }
          catch(SQLException e){
              throw new Exception("Erro de Dados do Banco: " + e.getMessage());
          }
          return conexao;
      }  
}
