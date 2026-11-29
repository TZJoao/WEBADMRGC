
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

@WebServlet("/IncluirClienteServlet")
public class IncluirClienteServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        // Verifica se o usuario esta logado
        HttpSession session = request.getSession(false);

        if (session == null ||
            session.getAttribute("usuarioLogado") == null) {

            response.sendRedirect(
                request.getContextPath() + "/index.jsp"
            );
            return;
        }

        // Recebe os dados do formulario
        String nome = request.getParameter("nome");
        String email = request.getParameter("email");
        String celular = request.getParameter("celular");
        String whatssapp = request.getParameter("whatssapp");
        String comunidade = request.getParameter("comunidade");
        String complemento = request.getParameter(
            "complemento_comunidade");
        String endereco = request.getParameter("endereco");
        String bairro = request.getParameter("bairro");
        String cidade = request.getParameter("cidade");
        String estado = request.getParameter("estado");
        String pais = request.getParameter("pais");
        String cep = request.getParameter("cep");

        // Nome e obrigatorio
        if (nome == null || nome.isBlank()
                || nome.length() > 150) {

            response.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Nome do cliente invalido."
            );
            return;
        }

        // SQL para inserir o novo cliente
        String sql = """
            INSERT INTO tb_clientes (
                nome, email, celular, whatssapp,
                comunidade, complemento_comunidade,
                endereco, bairro, cidade, estado,
                pais, cep
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nome.trim());
            pstmt.setString(2, email);
            pstmt.setString(3, celular);
            pstmt.setString(4, whatssapp);
            pstmt.setString(5, comunidade);
            pstmt.setString(6, complemento);
            pstmt.setString(7, endereco);
            pstmt.setString(8, bairro);
            pstmt.setString(9, cidade);
            pstmt.setString(10, estado);
            pstmt.setString(11, pais);
            pstmt.setString(12, cep);

            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new ServletException(
                "Erro ao salvar cliente no MySQL", e);
        } catch (RuntimeException e) {
            throw new ServletException(
                "Erro ao conectar ao MySQL", e);
        }

        // Volta para a lista depois de salvar
        response.sendRedirect(
            request.getContextPath()
            + "/ListClientesServlet?incluido=1"
        );
    }
}
