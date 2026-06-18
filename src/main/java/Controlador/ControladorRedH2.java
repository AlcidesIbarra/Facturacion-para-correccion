/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import org.h2.tools.Server;
import java.io.*;
import java.net.InetAddress;
import java.net.Socket;
import java.util.Properties;

public class ControladorRedH2 {
    private static Server tcpServer;
    private static final String ARCHIVO_CONFIG = "./red_config.properties";
    private static final int PUERTO_H2 = 9092;

    // 1. OBTENER LA ÚLTIMA IP GUARDADA
    public static String obtenerIpConfigurada() {
        File file = new File(ARCHIVO_CONFIG);
        if (!file.exists()) return "localhost";
        
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(file)) {
            props.load(fis);
            return props.getProperty("ip_servidor", "localhost");
        } catch (Exception e) {
            return "localhost";
        }
    }

    // 2. GUARDAR NUEVA IP (Solo necesario la primera vez)
    public static void guardarIpConfigurada(String ip) {
        Properties props = new Properties();
        props.setProperty("ip_servidor", ip);
        try (FileOutputStream fos = new FileOutputStream(ARCHIVO_CONFIG)) {
            props.store(fos, "Configuracion de Red - Sistema Comercial");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 3. CONTROLADOR DEL SERVIDOR: Iniciar el puerto 9092 en la PC Host
    public static String activarModoHost() {
        try {
     if (tcpServer == null || !tcpServer.isRunning(false)) {
                tcpServer = Server.createTcpServer("-tcp", "-tcpAllowOthers", "-ifNotExists").start();
            }
            return InetAddress.getLocalHost().getHostAddress(); // Retorna la IP real del comercio
        } catch (Exception e) {
            e.printStackTrace();
            return "ERROR";
        }
    }

    // Apagar el servidor TCP
    public static void desactivarModoHost() {
if (tcpServer != null && tcpServer.isRunning(false)) {
            tcpServer.stop();
        }
    }

    // 4. ESCÁNER INTELIGENTE: Verifica en 1 segundo si el Servidor está encendido en la red
    public static boolean esServidorAccesible(String ip) {
        if (ip == null || ip.equals("localhost") || ip.equals("127.0.0.1")) {
            return false;
        }
        try (Socket socket = new Socket()) {
            socket.connect(new java.net.InetSocketAddress(ip, PUERTO_H2), 1000); // 1 segundo de timeout
            return true; 
        } catch (IOException e) {
            return false; 
        }
    }
}
