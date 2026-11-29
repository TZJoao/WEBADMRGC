package core;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/ServicosServlet")
public class ServicosServlet extends HttpServlet {

    private static final BigDecimal MAX_VALOR = new BigDecimal("99999999.99");

    private boolean verificarLogin(HttpServletRequest request,
                                   HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("usuarioLogado") == null) {
            response.sendRedirect(request.getContextPath() + "/index.jsp");
            return false;
        }
        return true;
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {
        if (!verificarLogin(request, response)) return;

        List<Map<String, Object>> servicos = new ArrayList<>();
        String sql = """
            SELECT id_servico, nome, descricao, valor FROM tb_servicos
            ORDER BY CASE WHEN nome = 'Personalizado' THEN 0 ELSE 1 END, nome
            """;
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> servico = new LinkedHashMap<>();
                String nome = rs.getString("nome");
                servico.put("id", rs.getInt("id_servico"));
                servico.put("nome", nome);
                servico.put("descricao", rs.getString("descricao"));
                servico.put("valor", rs.getBigDecimal("valor"));
                servico.put("personalizado", "Personalizado".equalsIgnoreCase(nome));
                servicos.add(servico);
            }
        } catch (SQLException | RuntimeException e) {
            throw new ServletException("Erro ao consultar servicos", e);
        }
        request.setAttribute("servicos", servicos);
        request.getRequestDispatcher("/WEB-INF/pages/tabelaServicos.jsp")
                .forward(request, response);
    }

    private int idPositivo(HttpServletRequest request) {
        try {
            int id = Integer.parseInt(request.getParameter("id_servico"));
            return id > 0 ? id : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private boolean servicoReservado(Connection conn, int id) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(
                "SELECT nome FROM tb_servicos WHERE id_servico = ?")) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && "Personalizado".equalsIgnoreCase(rs.getString(1));
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {
        if (!verificarLogin(request, response)) return;
        request.setCharacterEncoding("UTF-8");
        String acao = request.getParameter("acao");
        if (acao == null || acao.isBlank()) acao = "incluir";

        if (!("incluir".equals(acao) || "alterar".equals(acao) ||
              "excluir".equals(acao))) {
            response.sendError(400, "Acao de servico invalida.");
            return;
        }
        int id = -1;
        if (!"incluir".equals(acao)) {
            id = idPositivo(request);
            if (id < 1) {
                response.sendError(400, "ID do servico invalido.");
                return;
            }
        }

        String nome = null, descricao = null;
        BigDecimal valor = null;
        if (!"excluir".equals(acao)) {
            nome = request.getParameter("nome");
            descricao = request.getParameter("descricao");
            if (nome == null || nome.isBlank() || nome.length() > 150 ||
                    "Personalizado".equalsIgnoreCase(nome.trim()) ||
                    (descricao != null && descricao.length() > 500)) {
                response.sendError(400, "Nome ou descricao do servico invalido.");
                return;
            }
            nome = nome.trim();
            String valorTexto = request.getParameter("valor");
            try {
                valor = new BigDecimal(valorTexto.trim().replace(',', '.'));
                if (valor.signum() < 0 || valor.scale() > 2 ||
                        valor.compareTo(MAX_VALOR) > 0) throw new NumberFormatException();
            } catch (NullPointerException | NumberFormatException e) {
                response.sendError(400, "Valor do servico invalido.");
                return;
            }
        }

        try (Connection conn = ConnectionFactory.getConnection()) {
            if (!"incluir".equals(acao) && servicoReservado(conn, id)) {
                response.sendError(403, "Personalizado e uma opcao reservada.");
                return;
            }
            if ("incluir".equals(acao)) {
                try (PreparedStatement stmt = conn.prepareStatement(
                        "INSERT INTO tb_servicos (nome, descricao, valor) VALUES (?, ?, ?)")) {
                    stmt.setString(1, nome);
                    stmt.setString(2, descricao);
                    stmt.setBigDecimal(3, valor);
                    stmt.executeUpdate();
                }
            } else if ("alterar".equals(acao)) {
                try (PreparedStatement stmt = conn.prepareStatement(
                        "UPDATE tb_servicos SET nome = ?, descricao = ?, valor = ? WHERE id_servico = ?")) {
                    stmt.setString(1, nome);
                    stmt.setString(2, descricao);
                    stmt.setBigDecimal(3, valor);
                    stmt.setInt(4, id);
                    if (stmt.executeUpdate() == 0) {
                        response.sendError(404, "Servico nao encontrado.");
                        return;
                    }
                }
            } else {
                // Um servico usado em uma OS nao pode ser excluido.
                String sqlUso = """
                    SELECT
                      (SELECT COUNT(*) FROM tb_ordem_itens WHERE id_servico = ?) +
                      (SELECT COUNT(*) FROM tb_ordens_servico WHERE id_servico = ?)
                    """;
                try (PreparedStatement stmt = conn.prepareStatement(sqlUso)) {
                    stmt.setInt(1, id);
                    stmt.setInt(2, id);
                    try (ResultSet rs = stmt.executeQuery()) {
                        if (rs.next() && rs.getLong(1) > 0) {
                            response.sendRedirect(request.getContextPath()
                                    + "/ServicosServlet?erro=emUso");
                            return;
                        }
                    }
                }
                try (PreparedStatement stmt = conn.prepareStatement(
                        "DELETE FROM tb_servicos WHERE id_servico = ?")) {
                    stmt.setInt(1, id);
                    if (stmt.executeUpdate() == 0) {
                        response.sendError(404, "Servico nao encontrado.");
                        return;
                    }
                }
            }
        } catch (SQLException e) {
            if ("excluir".equals(acao) && "23000".equals(e.getSQLState())) {
                response.sendRedirect(request.getContextPath()
                        + "/ServicosServlet?erro=emUso");
                return;
            }
            throw new ServletException("Erro ao salvar servico", e);
        } catch (RuntimeException e) {
            throw new ServletException("Erro ao conectar ao banco", e);
        }

        String resultado = "incluir".equals(acao) ? "incluido" :
                "alterar".equals(acao) ? "alterado" : "excluido";
        response.sendRedirect(request.getContextPath()
                + "/ServicosServlet?" + resultado + "=1");
    }
}
