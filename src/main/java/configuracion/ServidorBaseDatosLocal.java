/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package configuracion;

import Controlador.ControladorVenta;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;

public class ServidorBaseDatosLocal {

    public static void iniciarServidor() throws IOException {
        // Abre el puerto 8080 en la máquina local para escuchar peticiones
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        
        // Creamos una ruta web para obtener los datos de presupuestos
        server.createContext("/api/siguiente-presupuesto", new HttpHandler() {
            @Override
            
          
            public void handle(HttpExchange exchange) throws IOException {
                // Instanciamos tu controlador actual que va a la BD SQLite local
               /*
                ControladorVenta cv = new ControladorVenta();
                String proximoNumero = cv.obtenerSiguienteNumeroPresupuesto(); 

                // Enviamos la respuesta de texto de vuelta a la PC remota
                byte[] response = proximoNumero.getBytes();
                exchange.sendResponseHeaders(200, response.length);
                OutputStream os = exchange.getResponseBody();
                os.write(response);
                os.close();*/
            }

        });

        server.setExecutor(null); // Default executor
        server.start();
        System.out.println(">> Servidor de Base de Datos escuchando en el puerto 8080...");
    }
}
