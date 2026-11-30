package persistencia;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 * Abre a conexão com o PostgreSQL.
 *
 * O endereço, o usuário e a senha ficam no arquivo db.properties
 * (pasta VelarisCare), que NÃO vai para o GitHub. Cada integrante cria
 * o seu copiando o db.properties.exemplo.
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

                  // Lê os dados do banco do arquivo db.properties
                  Properties config = new Properties();

                  try (FileInputStream arquivo = new FileInputStream("db.properties")) {
                      config.load(arquivo);
                  } catch (IOException e) {
                      throw new Exception("Arquivo db.properties não encontrado. "
                              + "Copie o db.properties.exemplo e coloque a sua senha.");
                  }

                  String url = config.getProperty("url");
                  String user = config.getProperty("usuario");
                  String password = config.getProperty("senha");
                  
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
