package core;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionFactory {

    // Configurações do seu banco de dados
    private static final String URL = "jdbc:mysql://localhost:3306/regischaves_luthier";
    private static final String USER = "webadmrgc";
    private static final String PASSWORD = "root";
  
    // Método estático para obter a conexão
    public static Connection getConnection() {
        try {
            // Garante o carregamento do driver em projetos WEB legados
            Class.forName("com.mysql.cj.jdbc.Driver"); 
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException("Erro ao conectar ao banco de dados", e);
        }
    }
}

