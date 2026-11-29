package core;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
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

@WebServlet("/OrdemServicoServlet")
public class OrdemServicoServlet extends HttpServlet {

    private static final int MAX_ITENS = 9;
    private static final BigDecimal MAX_VALOR = new BigDecimal("99999999.99");
    private static final DateTimeFormatter DATA_BR =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private boolean verificarLogin(HttpServletRequest request,
                                   HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("usuarioLogado") == null) {
            response.sendRedirect(request.getContextPath() + "/index.jsp");
            return false;
        }
        return true;
    }

    private Map<String, Object> itemSimples(ResultSet rs, String id, String nome)
            throws SQLException {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("id", rs.getInt(id));
        item.put("nome", rs.getString(nome));
        return item;
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {
        if (!verificarLogin(request, response)) return;

        List<Map<String, Object>> clientes = new ArrayList<>();
        List<Map<String, Object>> servicos = new ArrayList<>();
        Map<Integer, Map<String, Object>> mapaOrdens = new LinkedHashMap<>();

        try (Connection conn = ConnectionFactory.getConnection()) {
            try (PreparedStatement stmt = conn.prepareStatement(
                    "SELECT id_cliente, nome FROM tb_clientes ORDER BY nome");
                 ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) clientes.add(itemSimples(rs, "id_cliente", "nome"));
            }

            // Personalizado aparece antes dos servicos cadastrados.
            String sqlServicos = """
                SELECT id_servico, nome, valor FROM tb_servicos
                ORDER BY CASE WHEN nome = 'Personalizado' THEN 0 ELSE 1 END, nome
                """;
            try (PreparedStatement stmt = conn.prepareStatement(sqlServicos);
                 ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> servico = itemSimples(rs, "id_servico", "nome");
                    servico.put("valor", rs.getBigDecimal("valor"));
                    servico.put("personalizado", "Personalizado".equalsIgnoreCase(
                            rs.getString("nome")));
                    servicos.add(servico);
                }
            }

            String sqlOrdens = """
                SELECT o.id_ordem, o.id_cliente, o.instrumento, o.marca, o.modelo,
                       o.descricao_necessidades, o.desconto, o.prazo_estimado,
                       o.garantia, o.data_entrega, o.situacao, o.data_abertura,
                       c.nome AS cliente,
                       i.numero_item, i.id_servico, i.descricao AS descricao_item,
                       i.valor AS valor_item
                FROM tb_ordens_servico o
                JOIN tb_clientes c ON o.id_cliente = c.id_cliente
                LEFT JOIN tb_ordem_itens i ON i.id_ordem = o.id_ordem
                ORDER BY o.id_ordem DESC, i.numero_item ASC
                """;
            try (PreparedStatement stmt = conn.prepareStatement(sqlOrdens);
                 ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id_ordem");
                    Map<String, Object> ordem = mapaOrdens.get(id);
                    if (ordem == null) {
                        ordem = new LinkedHashMap<>();
                        ordem.put("id", id);
                        ordem.put("idCliente", rs.getInt("id_cliente"));
                        ordem.put("cliente", rs.getString("cliente"));
                        ordem.put("instrumento", rs.getString("instrumento"));
                        ordem.put("marca", rs.getString("marca"));
                        ordem.put("modelo", rs.getString("modelo"));
                        ordem.put("descricaoNecessidades", rs.getString("descricao_necessidades"));
                        ordem.put("prazoEstimado", rs.getString("prazo_estimado"));
                        ordem.put("garantia", rs.getString("garantia"));
                        ordem.put("dataEntrega", rs.getDate("data_entrega"));
                        ordem.put("situacao", rs.getString("situacao"));
                        Timestamp data = rs.getTimestamp("data_abertura");
                        ordem.put("data", data == null ? "" :
                                data.toLocalDateTime().format(DATA_BR));
                        BigDecimal desconto = rs.getBigDecimal("desconto");
                        ordem.put("desconto", desconto == null ? BigDecimal.ZERO : desconto);
                        ordem.put("subtotal", BigDecimal.ZERO);
                        ordem.put("itens", new ArrayList<Map<String, Object>>());
                        ordem.put("itensPorLinha", new LinkedHashMap<Integer, Map<String, Object>>());
                        mapaOrdens.put(id, ordem);
                    }

                    int numero = rs.getInt("numero_item");
                    if (!rs.wasNull()) {
                        BigDecimal valor = rs.getBigDecimal("valor_item");
                        if (valor == null) valor = BigDecimal.ZERO;
                        Map<String, Object> item = new LinkedHashMap<>();
                        item.put("numero", numero);
                        item.put("idServico", rs.getInt("id_servico"));
                        item.put("descricao", rs.getString("descricao_item"));
                        item.put("valor", valor);
                        @SuppressWarnings("unchecked")
                        List<Map<String, Object>> itens =
                                (List<Map<String, Object>>) ordem.get("itens");
                        itens.add(item);
                        @SuppressWarnings("unchecked")
                        Map<Integer, Map<String, Object>> porLinha =
                                (Map<Integer, Map<String, Object>>) ordem.get("itensPorLinha");
                        porLinha.put(numero, item);
                        BigDecimal subtotal = (BigDecimal) ordem.get("subtotal");
                        ordem.put("subtotal", subtotal.add(valor));
                    }
                }
            }
        } catch (SQLException | RuntimeException e) {
            throw new ServletException("Erro ao consultar ordens de servico", e);
        }

        for (Map<String, Object> ordem : mapaOrdens.values()) {
            BigDecimal subtotal = (BigDecimal) ordem.get("subtotal");
            BigDecimal desconto = (BigDecimal) ordem.get("desconto");
            ordem.put("total", subtotal.subtract(desconto));
        }

        // ?editar=ID abre a mesma ficha ja preenchida.
        String editarTexto = request.getParameter("editar");
        if (editarTexto != null && !editarTexto.isBlank()) {
            try {
                int idEditar = Integer.parseInt(editarTexto);
                Map<String, Object> editar = mapaOrdens.get(idEditar);
                if (editar == null) {
                    response.sendError(404, "Ordem nao encontrada.");
                    return;
                }
                request.setAttribute("editar", editar);
            } catch (NumberFormatException e) {
                response.sendError(400, "ID da ordem invalido.");
                return;
            }
        }

        request.setAttribute("clientes", clientes);
        request.setAttribute("servicos", servicos);
        request.setAttribute("ordens", new ArrayList<>(mapaOrdens.values()));
        request.getRequestDispatcher("/WEB-INF/pages/ordensServico.jsp")
                .forward(request, response);
    }

    private String campo(HttpServletRequest req, String nome, int max)
            throws ServletException {
        String valor = req.getParameter(nome);
        if (valor == null) return "";
        valor = valor.trim();
        if (valor.length() > max) {
            throw new ServletException("Campo muito longo: " + nome);
        }
        return valor;
    }

    private int idPositivo(HttpServletRequest req, String campo) {
        try {
            int id = Integer.parseInt(req.getParameter(campo));
            return id > 0 ? id : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private BigDecimal valorMoeda(String texto) {
        if (texto == null || texto.isBlank()) return null;
        try {
            BigDecimal valor = new BigDecimal(texto.trim().replace(',', '.'));
            if (valor.signum() < 0 || valor.scale() > 2 ||
                    valor.compareTo(MAX_VALOR) > 0) return null;
            return valor;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static class ItemEscolhido {
        int idServico;
        String descricao;
        BigDecimal valor;
        ItemEscolhido(int idServico, String descricao, BigDecimal valor) {
            this.idServico = idServico;
            this.descricao = descricao;
            this.valor = valor;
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
        if ("excluir".equals(acao)) {
            excluirOrdem(request, response);
            return;
        }
        if (!"incluir".equals(acao) && !"alterar".equals(acao)) {
            response.sendError(400, "Acao invalida.");
            return;
        }
        boolean alterando = "alterar".equals(acao);
        int idOrdemEditar = alterando ? idPositivo(request, "id_ordem") : -1;
        if (alterando && idOrdemEditar < 1) {
            response.sendError(400, "Ordem invalida.");
            return;
        }
        int idCliente = idPositivo(request, "id_cliente");
        if (idCliente < 1) {
            response.sendError(400, "Selecione um cliente valido.");
            return;
        }

        String instrumento, marca, modelo, descricaoNecessidades, prazo, garantia;
        try {
            instrumento = campo(request, "instrumento", 100);
            marca = campo(request, "marca", 100);
            modelo = campo(request, "modelo", 100);
            descricaoNecessidades = campo(request, "descricao_necessidades", 500);
            prazo = campo(request, "prazo_estimado", 100);
            garantia = campo(request, "garantia", 255);
        } catch (ServletException e) {
            response.sendError(400, e.getMessage());
            return;
        }
        if (instrumento.isBlank()) {
            response.sendError(400, "Informe o instrumento.");
            return;
        }

        String situacao = alterando ? request.getParameter("situacao") : "Aberta";
        if (!("Aberta".equals(situacao) || "Em andamento".equals(situacao) ||
              "Concluída".equals(situacao) || "Cancelada".equals(situacao))) {
            response.sendError(400, "Situacao invalida.");
            return;
        }

        Date dataEntrega = null;
        String dataTexto = request.getParameter("data_entrega");
        if (dataTexto != null && !dataTexto.isBlank()) {
            try {
                dataEntrega = Date.valueOf(LocalDate.parse(dataTexto));
            } catch (DateTimeParseException | IllegalArgumentException e) {
                response.sendError(400, "Data de entrega invalida.");
                return;
            }
        }

        try (Connection conn = ConnectionFactory.getConnection()) {
            Map<Integer, ItemEscolhido> catalogo = new LinkedHashMap<>();
            int idPersonalizado = -1;
            try (PreparedStatement stmt = conn.prepareStatement(
                    "SELECT id_servico, nome, valor FROM tb_servicos");
                 ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id_servico");
                    String nome = rs.getString("nome");
                    catalogo.put(id, new ItemEscolhido(id, nome, rs.getBigDecimal("valor")));
                    if ("Personalizado".equalsIgnoreCase(nome)) idPersonalizado = id;
                }
            }

            List<ItemEscolhido> itens = new ArrayList<>();
            BigDecimal subtotal = BigDecimal.ZERO;
            for (int n = 1; n <= MAX_ITENS; n++) {
                String escolha = request.getParameter("servico_" + n);
                if (escolha == null || escolha.isBlank()) continue;
                int idServico;
                try {
                    idServico = Integer.parseInt(escolha);
                } catch (NumberFormatException e) {
                    response.sendError(400, "Servico invalido no item " + n);
                    return;
                }
                ItemEscolhido catalogado = catalogo.get(idServico);
                if (catalogado == null) {
                    response.sendError(400, "Servico invalido no item " + n);
                    return;
                }
                String descricao;
                try {
                    descricao = campo(request, "descricao_" + n, 500);
                } catch (ServletException e) {
                    response.sendError(400, e.getMessage());
                    return;
                }
                boolean personalizado = idServico == idPersonalizado;
                if (personalizado && descricao.isBlank()) {
                    response.sendError(400, "Escreva a descricao do item personalizado " + n);
                    return;
                }
                if (descricao.isBlank()) descricao = catalogado.descricao;

                BigDecimal valor = valorMoeda(request.getParameter("valor_" + n));
                if (valor == null) {
                    response.sendError(400, "Informe um valor valido no item " + n);
                    return;
                }
                itens.add(new ItemEscolhido(idServico, descricao, valor));
                subtotal = subtotal.add(valor);
            }
            if (itens.isEmpty()) {
                response.sendError(400, "Selecione pelo menos um servico.");
                return;
            }

            String descontoTexto = request.getParameter("desconto");
            BigDecimal desconto = descontoTexto == null || descontoTexto.isBlank()
                    ? BigDecimal.ZERO : valorMoeda(descontoTexto);
            if (desconto == null || desconto.compareTo(subtotal) > 0) {
                response.sendError(400, "Desconto invalido.");
                return;
            }

            conn.setAutoCommit(false);
            try {
                int idOrdem;
                if (alterando) {
                    String atualizar = """
                        UPDATE tb_ordens_servico SET
                            id_cliente = ?, id_servico = ?, observacoes = ?,
                            instrumento = ?, marca = ?, modelo = ?,
                            descricao_necessidades = ?, desconto = ?,
                            prazo_estimado = ?, garantia = ?, data_entrega = ?,
                            situacao = ?
                        WHERE id_ordem = ?
                        """;
                    try (PreparedStatement stmt = conn.prepareStatement(atualizar)) {
                        preencherOrdem(stmt, idCliente, itens.get(0).idServico,
                                descricaoNecessidades, instrumento, marca, modelo,
                                desconto, prazo, garantia, dataEntrega);
                        stmt.setString(12, situacao);
                        stmt.setInt(13, idOrdemEditar);
                        if (stmt.executeUpdate() == 0) {
                            conn.rollback();
                            response.sendError(404, "Ordem nao encontrada.");
                            return;
                        }
                    }
                    idOrdem = idOrdemEditar;
                    try (PreparedStatement stmt = conn.prepareStatement(
                            "DELETE FROM tb_ordem_itens WHERE id_ordem = ?")) {
                        stmt.setInt(1, idOrdem);
                        stmt.executeUpdate();
                    }
                } else {
                    String inserir = """
                        INSERT INTO tb_ordens_servico
                            (id_cliente, id_servico, observacoes,
                             instrumento, marca, modelo, descricao_necessidades,
                             desconto, prazo_estimado, garantia, data_entrega)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                        """;
                    try (PreparedStatement stmt = conn.prepareStatement(
                            inserir, Statement.RETURN_GENERATED_KEYS)) {
                        preencherOrdem(stmt, idCliente, itens.get(0).idServico,
                                descricaoNecessidades, instrumento, marca, modelo,
                                desconto, prazo, garantia, dataEntrega);
                        stmt.executeUpdate();
                        try (ResultSet keys = stmt.getGeneratedKeys()) {
                            if (!keys.next()) throw new SQLException("ID da ordem ausente");
                            idOrdem = keys.getInt(1);
                        }
                    }
                }

                String inserirItem = """
                    INSERT INTO tb_ordem_itens
                        (id_ordem, numero_item, id_servico, descricao, valor)
                    VALUES (?, ?, ?, ?, ?)
                    """;
                try (PreparedStatement stmt = conn.prepareStatement(inserirItem)) {
                    int numero = 1;
                    for (ItemEscolhido item : itens) {
                        stmt.setInt(1, idOrdem);
                        stmt.setInt(2, numero++);
                        stmt.setInt(3, item.idServico);
                        stmt.setString(4, item.descricao);
                        stmt.setBigDecimal(5, item.valor);
                        stmt.addBatch();
                    }
                    stmt.executeBatch();
                }
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                try { conn.rollback(); } catch (SQLException rollback) { e.addSuppressed(rollback); }
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException | RuntimeException e) {
            throw new ServletException("Erro ao salvar ordem de servico", e);
        }

        response.sendRedirect(request.getContextPath() + "/OrdemServicoServlet?"
                + (alterando ? "alterado=1" : "incluido=1"));
    }

    private void preencherOrdem(PreparedStatement stmt, int idCliente, int idServico,
                               String descricao, String instrumento, String marca,
                               String modelo, BigDecimal desconto, String prazo,
                               String garantia, Date dataEntrega) throws SQLException {
        stmt.setInt(1, idCliente);
        stmt.setInt(2, idServico); // Coluna antiga mantida para compatibilidade.
        stmt.setString(3, descricao);
        stmt.setString(4, instrumento);
        stmt.setString(5, marca);
        stmt.setString(6, modelo);
        stmt.setString(7, descricao);
        stmt.setBigDecimal(8, desconto);
        stmt.setString(9, prazo);
        stmt.setString(10, garantia);
        stmt.setDate(11, dataEntrega);
    }

    private void excluirOrdem(HttpServletRequest request,
                             HttpServletResponse response)
            throws ServletException, IOException {
        int id = idPositivo(request, "id_ordem");
        if (id < 1) {
            response.sendError(400, "ID da ordem invalido.");
            return;
        }
        try (Connection conn = ConnectionFactory.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement stmt = conn.prepareStatement(
                        "DELETE FROM tb_ordem_itens WHERE id_ordem = ?")) {
                    stmt.setInt(1, id);
                    stmt.executeUpdate();
                }
                int excluidas;
                try (PreparedStatement stmt = conn.prepareStatement(
                        "DELETE FROM tb_ordens_servico WHERE id_ordem = ?")) {
                    stmt.setInt(1, id);
                    excluidas = stmt.executeUpdate();
                }
                if (excluidas == 0) {
                    conn.rollback();
                    response.sendError(404, "Ordem nao encontrada.");
                    return;
                }
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                try { conn.rollback(); } catch (SQLException rollback) { e.addSuppressed(rollback); }
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException | RuntimeException e) {
            throw new ServletException("Erro ao excluir ordem", e);
        }
        response.sendRedirect(request.getContextPath()
                + "/OrdemServicoServlet?excluido=1");
    }
}
