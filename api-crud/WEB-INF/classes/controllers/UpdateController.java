package controllers;

import jakarta.servlet.http.*;
import jakarta.servlet.RequestDispatcher;
import modelo.Celular;
import services.Dataservice;
import security.OpenSSLUtil;

import java.io.IOException;
import java.rmi.ServerException;

public class UpdateController extends HttpServlet {

    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServerException, IOException {
        try {
            String imeiParam = request.getParameter("imei");
            String nombre = request.getParameter("nombre");
            String marca = request.getParameter("marca");
            String anoLanzamientoParam = request.getParameter("anoLanzamiento");

            if (imeiParam == null || imeiParam.isEmpty() ||
                nombre == null || nombre.isEmpty() ||
                marca == null || marca.isEmpty() ||
                anoLanzamientoParam == null || anoLanzamientoParam.isEmpty()) {
                throw new IllegalArgumentException("Todos los campos son obligatorios y no pueden estar vacíos");
            }

            // Cifrar nombre y marca antes de actualizar
            String nombreCifrado = OpenSSLUtil.encrypt(nombre);
            String marcaCifrada = OpenSSLUtil.encrypt(marca);
            
            Long imei = Long.parseLong(imeiParam);
            int anoLanzamiento = Integer.parseInt(anoLanzamientoParam);

            Dataservice<Celular> service = new Dataservice<>();
            Celular celular = new Celular(imei, nombreCifrado, marcaCifrada, anoLanzamiento);
            String[] fieldOrder = {"nombre", "marca", "anoLanzamiento", "imei"};
            service.modificar(celular, 
                "UPDATE celular SET nombre = ?, marca = ?, anoLanzamiento = ? WHERE imei = ?", 
                fieldOrder);

            response.sendRedirect(request.getContextPath() + "/SelectController");
            
        } catch (Exception e) {
            System.out.println("Ha ocurrido un error:" + e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error al actualizar: " + e.getMessage());
        }
    }
}
