package controllers;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

import modelo.Celular;
import services.Dataservice;
import security.OpenSSLUtil;

public class FindCelularController extends HttpServlet {
    private final Dataservice<Celular> service = new Dataservice<>();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");

        try {
            String imeiParam = request.getParameter("imei");
            if (imeiParam == null || imeiParam.isEmpty()) {
                throw new IllegalArgumentException("El parámetro IMEI es requerido");
            }

            Long imei = Long.parseLong(imeiParam);
            Celular celular = service.findByParams(
                "SELECT imei, nombre, marca, anoLanzamiento FROM celular WHERE imei = ?",
                Celular.class, imei);

            if (celular != null) {
                // Descifrar los campos cifrados
                celular.setNombre(OpenSSLUtil.decrypt(celular.getNombre()));
                celular.setMarca(OpenSSLUtil.decrypt(celular.getMarca()));
            }

            request.setAttribute("celular", celular);
            RequestDispatcher rd = request.getRequestDispatcher("/update.jsp");
            rd.forward(request, response);

        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, 
                "El IMEI debe ser un número válido");
        } catch (IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Ocurrió un error en el servidor al buscar el celular");
        }
    }
}
