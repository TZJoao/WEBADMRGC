
package core;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/EditarClienteServlet")
public class EditarClienteServlet extends HttpServlet {

    // Abre o formulario com os dados atuais
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        if (!estaLogado(request, response)) {
            return;
        }

        int id = obterId(request, response);
        if (id < 1) return;

        String sql = "SELECT * FROM tb_clientes WHERE id_cliente = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {

                if (!rs.next()) {
                    response.sendError(404, "Cliente nao encontrado.");
                    return;
                }

                Cliente cliente = new Cliente();

                cliente.setIdCliente(rs.getInt("id_cliente"));
                cliente.setNome(rs.getString("nome"));
                cliente.setEmail(rs.getString("email"));
                cliente.setCelular(rs.getString("celular"));
                cliente.setWhatssapp(rs.getString("whatssapp"));
                cliente.setComunidade(rs.getString("comunidade"));
                cliente.setComplemento_comunidade(
                    rs.getString("complemento_comunidade"));
                cliente.setEndereco(rs.getString("endereco"));
                cliente.setBairro(rs.getString("bairro"));
                cliente.setCidade(rs.getString("cidade"));
                cliente.setEstado(rs.getString("estado"));
                cliente.setPais(rs.getString("pais"));
                cliente.setCep(rs.getString("cep"));

                request.setAttribute("cliente", cliente);

                request.getRequestDispatcher(
                    "/WEB-INF/pages/editarCliente.jsp"
                ).forward(request, response);
            }

        } catch (SQLException e) {
            throw new ServletException("Erro ao buscar cliente", e);
        }
    }

    // Salva as alteracoes no MySQL
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        if (!estaLogado(request, response)) {
            return;
        }

        request.setCharacterEncoding("UTF-8");

        int id = obterId(request, response);
        if (id < 1) return;

        String nome = request.getParameter("nome");

        if (nome == null || nome.isBlank()
                || nome.length() > 150) {
            response.sendError(400, "Nome invalido.");
            return;
        }

        String[] campos = {
            "email", "celular", "whatssapp",
            "comunidade", "complemento_comunidade",
            "endereco", "bairro", "cidade",
            "estado", "pais", "cep"
        };

        int[] limites = {
            150, 30, 30, 150, 255, 255,
            100, 100, 100, 100, 20
        };

        for (int i = 0; i < campos.length; i++) {
            String valor = request.getParameter(campos[i]);

            if (valor != null && valor.length() > limites[i]) {
                response.sendError(400,
                    "Campo muito longo: " + campos[i]);
                return;
            }
        }

        String sql = """
            UPDATE tb_clientes SET
                nome = ?, email = ?, celular = ?,
                whatssapp = ?, comunidade = ?,
                complemento_comunidade = ?,
                endereco = ?, bairro = ?, cidade = ?,
                estado = ?, pais = ?, cep = ?
            WHERE id_cliente = ?
            """;

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nome.trim());
            stmt.setString(2, request.getParameter("email"));
            stmt.setString(3, request.getParameter("celular"));
            stmt.setString(4, request.getParameter("whatssapp"));
            stmt.setString(5, request.getParameter("comunidade"));
            stmt.setString(6, request.getParameter(
                "complemento_comunidade"));
            stmt.setString(7, request.getParameter("endereco"));
            stmt.setString(8, request.getParameter("bairro"));
            stmt.setString(9, request.getParameter("cidade"));
            stmt.setString(10, request.getParameter("estado"));
            stmt.setString(11, request.getParameter("pais"));
            stmt.setString(12, request.getParameter("cep"));
            stmt.setInt(13, id);

            int alterados = stmt.executeUpdate();

            if (alterados == 0) {
                response.sendError(404, "Cliente nao encontrado.");
                return;
            }

        } catch (SQLException e) {
            throw new ServletException("Erro ao alterar cliente", e);
        }

        response.sendRedirect(
            request.getContextPath()
            + "/ListClientesServlet?alterado=1"
        );
    }

    // Impede acesso sem login
    private boolean estaLogado(HttpServletRequest request,
                               HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
                session.getAttribute("usuarioLogado") == null) {

            response.sendRedirect(
                request.getContextPath() + "/index.jsp");
            return false;
        }

        return true;
    }

    // Confere se o ID e valido
    private int obterId(HttpServletRequest request,
                        HttpServletResponse response)
            throws IOException {

        try {
            int id = Integer.parseInt(
                request.getParameter("id"));

            if (id > 0) return id;

        } catch (NumberFormatException e) {
            // ID ausente ou incorreto
        }

        response.sendError(400, "ID do cliente invalido.");
        return -1;
    }
}
