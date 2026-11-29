
package core;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;





@WebFilter(urlPatterns = {
    "/ListClientesServlet",
    "/IncluirClienteServlet",
    "/EditarClienteServlet",
    "/ExcluirClienteServlet",
    "/ServicosServlet",
    "/OrdemServicoServlet"
})



public class AutenticationFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request,
                         ServletResponse response,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req =
            (HttpServletRequest) request;

        HttpServletResponse res =
            (HttpServletResponse) response;

        HttpSession session = req.getSession(false);

        boolean logado = session != null
            && session.getAttribute("usuarioLogado") != null;

        if (logado) {
            chain.doFilter(request, response);
        } else {
            res.sendRedirect(
                req.getContextPath() + "/index.jsp"
            );
        }
    }
}
