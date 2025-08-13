package controllers;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import modelo.Celular;
import modelo.User;
import services.Dataservice;
import security.OpenSSLUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class SelectController extends HttpServlet {

    private final Dataservice<Celular> service = new Dataservice<>();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            List<Celular> celulares = service.seleccionar("SELECT * FROM celular", Celular.class);

            // Descifrar nombre y marca
            if (celulares != null) {
                for (Celular celular : celulares) {
                    celular.setNombre(OpenSSLUtil.decrypt(celular.getNombre()));
                    celular.setMarca(OpenSSLUtil.decrypt(celular.getMarca()));
                }
            }

            request.setAttribute("celulares", celulares != null ? celulares : new ArrayList<>());

            HttpSession sesion = request.getSession();
            User user = (User) sesion.getAttribute("resultado");

            if (user != null) {
                String view = switch (user.getProfile().toUpperCase()) {
                    case "USER" -> "hero.jsp";
                    case "ADMIN" -> "panel.jsp";
                    case "MODERATOR" -> "phones.jsp";
                    default -> null;
                };

                if (view != null) {
                    request.getRequestDispatcher(view).forward(request, response);
                    return;
                }
            }

            response.sendRedirect(request.getContextPath() + "/login.jsp");

        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error: " + e.getMessage());
        }
    }
}
