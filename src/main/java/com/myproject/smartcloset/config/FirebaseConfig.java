package com.myproject.smartcloset.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import org.springframework.context.annotation.Configuration;
import jakarta.annotation.PostConstruct;
import java.io.InputStream;

/**
 * Clase de configuración encargada de establecer la conexión con Firebase.
 * Su función es cargar las credenciales del proyecto y preparar el SDK de
 * Firebase Admin para que el resto de la aplicación pueda realizar tareas
 * de gestión, como la verificación de usuarios y el acceso a servicios externos.
 */
@Configuration
public class FirebaseConfig {

    /**
     * Este método se encarga de la inicialización automática del servicio.
     * Localiza el archivo JSON de la cuenta de servicio en los recursos del
     * proyecto, valida su existencia y configura las opciones de conexión
     * necesarias. Incluye una comprobación para asegurar que Firebase solo
     * se inicialice una vez durante el arranque de la aplicación, evitando
     * errores.
     */
    @PostConstruct
    public void init() {
        try {

            InputStream serviceAccount = getClass().getClassLoader().getResourceAsStream("firebase-service-account.json");

            if (serviceAccount == null) {
                System.err.println("  No se encontró el archivo firebase-service-account.json. Firebase no se inicializará.");
                return;
            }

            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                    .build();

            if (FirebaseApp.getApps().isEmpty()) {
                FirebaseApp.initializeApp(options);
                System.out.println("  Firebase Admin inicializado correctamente.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}