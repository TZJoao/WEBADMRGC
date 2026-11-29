
package core;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/ExcluirClienteServlet")
public class ExcluirClienteServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        // Verifica se o usuario esta logado
        HttpSession session = request.getSession(false);

        if (session == null ||
                session.getAttribute("usuarioLogado") == null) {

            response.sendRedirect(
                request.getContextPath() + "/index.jsp");
            return;
        }

        // Recebe o ID do cliente
        int id;

        try {
            id = Integer.parseInt(
                request.getParameter("id"));

            if (id <= 0) {
                response.sendError(400, "ID invalido.");
                return;
            }

        } catch (NumberFormatException e) {
            response.sendError(400, "ID invalido.");
            return;
        }

        // Exclui apenas o cliente selecionado
        String sql =
            "DELETE FROM tb_clientes WHERE id_cliente = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            int linhasExcluidas = stmt.executeUpdate();

            if (linhasExcluidas == 0) {
                response.sendError(
                    404, "Cliente nao encontrado.");
                return;
            }

        } catch (SQLException e) {
            throw new ServletException(
                "Erro ao excluir cliente", e);
        }

        // Volta para Clientes
        response.sendRedirect(
            request.getContextPath()
            + "/ListClientesServlet?excluido=1"
        );
    }
}
