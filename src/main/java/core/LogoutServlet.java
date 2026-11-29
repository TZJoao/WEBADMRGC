
package core;

import java.io.IOException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/LogoutServlet")
public class LogoutServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws IOException {

        // Procura a sessao atual
        HttpSession session = request.getSession(false);

        // Encerra a sessao se existir
        if (session != null) {
            session.invalidate();
        }

        // Impede que paginas protegidas sejam armazenadas em cache
        response.setHeader("Cache-Control", "no-store");

        // Volta para a pagina de login
        response.sendRedirect(
            request.getContextPath() + "/index.jsp?logout=1"
        );
    }
}
