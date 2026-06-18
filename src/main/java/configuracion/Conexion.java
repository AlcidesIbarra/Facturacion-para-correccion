package configuracion;


import Controlador.ControladorRedH2;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {
    
    // Almacenamiento en caché RAM para evitar recrear canales y sockets de red
    private static Connection conexionUnica = null;
    private static Boolean esRedAccesibleCache = null; // Guarda el estado del servidor
    private static String ipServidorCache = null;
    
    public Connection estableceConexion() {
        try {
            // 1. Si el canal físico ya está abierto en memoria RAM, lo devolvemos en 0ms
            if (conexionUnica != null && !conexionUnica.isClosed()) {
                return conexionUnica;
            }

            // 2. Evaluamos el ping de red una única vez en la vida del software para evitar el timeout de 1000ms
            if (esRedAccesibleCache == null) {
                ipServidorCache = ControladorRedH2.obtenerIpConfigurada();
                System.out.println("[ESCÁNER RED] Analizando disponibilidad del Servidor por única vez...");
                esRedAccesibleCache = ControladorRedH2.esServidorAccesible(ipServidorCache);
            }

            String url;
            if (esRedAccesibleCache) {
                url = "jdbc:h2:tcp://" + ipServidorCache + "/./Facturacion;AUTO_SERVER=TRUE;DATABASE_TO_UPPER=TRUE;CASE_INSENSITIVE_IDENTIFIERS=TRUE";
            } else {
                url = "jdbc:h2:./Facturacion;AUTO_SERVER=TRUE;DATABASE_TO_UPPER=TRUE;CASE_INSENSITIVE_IDENTIFIERS=TRUE";
            }

            Class.forName("org.h2.Driver");
            conexionUnica = DriverManager.getConnection(url, "sa", "");
            
        } catch (Exception e) {
            System.err.println("Error crítico en los canales de arranque de H2: " + e.getMessage());
            e.printStackTrace();
        }
        return conexionUnica;
    }

    public static Connection getConexion() {
        if (conexionUnica == null) {
            new Conexion().estableceConexion();
        } else {
            try {
                if (conexionUnica.isClosed()) {
                    new Conexion().estableceConexion();
                }
            } catch (SQLException e) {
                new Conexion().estableceConexion();
            }
        }
        return conexionUnica;
    }

    // Inicializador estructural único controlado
    public static void inicializarEstructurasAlArranque() {
        System.out.println("[SISTEMA CENTRAL] Verificando integridad estructural por única vez...");
        
        if (esRedAccesibleCache == null) {
            ipServidorCache = ControladorRedH2.obtenerIpConfigurada();
            esRedAccesibleCache = ControladorRedH2.esServidorAccesible(ipServidorCache);
        }
        
        String url;
        if (esRedAccesibleCache) {
            url = "jdbc:h2:tcp://" + ipServidorCache + "/./Facturacion;AUTO_SERVER=TRUE;INIT=RUNSCRIPT FROM './script_tablas.sql'";
            System.out.println("[RED AUTODETECTADA] Sincronizando esquema con el Servidor Central: " + ipServidorCache);
        } else {
            url = "jdbc:h2:./Facturacion;AUTO_SERVER=TRUE;INIT=RUNSCRIPT FROM './script_tablas.sql'";
            System.out.println("[MODO LOCAL] Creando/Verificando tablas en almacenamiento local.");
        }
        
        try (Connection con = DriverManager.getConnection(url, "sa", "")) {
            System.out.println("[SISTEMA CENTRAL] Estructuras comerciales verificadas con éxito en el motor H2.");
        } catch (SQLException e) {
            System.err.println("Error en la inicialización única estructural H2: " + e.getMessage());
        }
    }

    public void cerrarConexion() {
        // Mantenemos el canal abierto en caliente para conservar la velocidad de producción
        System.out.println("[CONEXION] Canal optimizado en caché RAM.");
    }
}
