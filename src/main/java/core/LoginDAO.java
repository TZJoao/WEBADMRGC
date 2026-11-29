
package core;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginDAO {

    public int getPerfilLogin(String user, String senha) {

        String sql = "SELECT senha, perfil FROM tb_usuarios WHERE usuario = ?";

        if (user == null || user.isBlank()
                || senha == null || senha.isBlank()) {
            return -1;
        }

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, user);

            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {
                    String senhaBanco = rs.getString("senha");

                    if (senha.equals(senhaBanco)) {
                        return rs.getInt("perfil");
                    }
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Erro ao verificar login", e);
        }

        return -1;
    }
}
