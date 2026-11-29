
package core;

import java.io.IOException;


import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        String nome = request.getParameter("nomeUsuario");
        String senha = request.getParameter("senhaUsuario");

        LoginService service = new LoginService();
        int perfil = service.getPerfilLogin(nome, senha);

        if (perfil >= 0) {

            // Login bem-sucedido
            HttpSession antiga = request.getSession(false);
            if (antiga != null) {
                antiga.invalidate();
            }

            HttpSession session = request.getSession(true);
            session.setAttribute("usuarioLogado", nome);
            session.setAttribute("perfil", perfil);
            
         // Expira a sessao apos 20 minutos de inatividade
            session.setMaxInactiveInterval(20 * 60);

            response.sendRedirect(
                request.getContextPath() + "/ListClientesServlet"
            );

        } else {

            // Login incorreto
            response.sendRedirect(
                request.getContextPath() + "/index.jsp?erro=1"
            );
        }
    }
}
