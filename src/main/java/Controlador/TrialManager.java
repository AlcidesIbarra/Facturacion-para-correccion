/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

/**
 *
 * @author ALCIDES
 */
import java.util.prefs.Preferences;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class TrialManager {

    // Nodo para identificar tu aplicación de forma única
    private static final String NODE_NAME = "com.miempresa.miapp.trial";
    private static final String START_DATE_KEY = "fecha_instalacion";
    private static final int TRIAL_DAYS = 10; // Duración del trial

    public static void main(String[] args) {
        if (checkTrialStatus()) {
            System.out.println("¡Bienvenido! Iniciando aplicación...");
            // Aquí lanzas tu ventana principal (JFrame, etc.)
        } else {
            System.out.println("El periodo de prueba ha expirado. Por favor, compra la versión completa.");
            System.exit(0); // Cierra la app
        }
    }

    public static boolean checkTrialStatus() {
        Preferences prefs = Preferences.userRoot().node(NODE_NAME);
        String installedDateStr = prefs.get(START_DATE_KEY, null);

        LocalDate today = LocalDate.now();

        if (installedDateStr == null) {
            // Primera vez que se abre la app: Guardamos la fecha actual
            prefs.put(START_DATE_KEY, today.toString());
            System.out.println("Primer inicio. Tienes " + TRIAL_DAYS + " días de prueba.");
            return true;
        } else {
            // Ya se ha abierto antes: Calculamos los días restantes
            LocalDate installedDate = LocalDate.parse(installedDateStr);
            long daysElapsed = ChronoUnit.DAYS.between(installedDate, today);

            if (daysElapsed >= TRIAL_DAYS) {
                return false; // Trial expirado
            } else {
                long daysLeft = TRIAL_DAYS - daysElapsed;
                System.out.println("Días restantes de prueba: " + daysLeft);
                return true;
            }
        }
    }
}