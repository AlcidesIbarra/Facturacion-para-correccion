package configuracion;


import java.io.File;
import java.io.FileInputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import javax.swing.JOptionPane;

public class Conexion {
    private Connection conectar = null;

    // Lee la IP del archivo de texto config.properties al lado del ejecutable
    private String obtenerUrlDinamica() {
        String ip = "localhost"; 
        Properties propiedades = new Properties();
        String rutaConfig = System.getProperty("user.dir") + File.separator + "config.properties";
        
        try (FileInputStream fis = new FileInputStream(rutaConfig)) {
            propiedades.load(fis);
            ip = propiedades.getProperty("ip_servidor", "localhost");
        } catch (Exception e) {
            System.out.println("No se encontro config.properties, usando localhost.");
        }

 if (ip.equalsIgnoreCase("localhost")) {
    return "jdbc:h2:file:" + System.getProperty("user.dir") + File.separator + "Facturacion;MODE=MySQL;AUTO_SERVER=TRUE";
} else {
    return "jdbc:h2:tcp://" + ip + "/~/Facturacion;MODE=MySQL";
}

    }

    public Connection estableceConexion() {
        try {
            if (conectar == null || conectar.isClosed()) {
                Class.forName("org.h2.Driver");
                String urlDestino = obtenerUrlDinamica();
                conectar = DriverManager.getConnection(urlDestino, "sa", "");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error de conexion: " + e.getMessage());
        }
        return conectar;
    }

    public static Connection getConexion() throws SQLException {
        Conexion temp = new Conexion();
        try {
            Class.forName("org.h2.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("Driver no encontrado: " + e.getMessage());
        }
        return DriverManager.getConnection(temp.obtenerUrlDinamica(), "sa", "");
    }

    public void cerrarConexion() {
        try {
            if (conectar != null && !conectar.isClosed()) {
                conectar.close();
            }
        } catch (Exception e) {
            System.err.println("Error al cerrar: " + e.getMessage());
        }
    }
}
