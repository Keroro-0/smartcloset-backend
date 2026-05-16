package com.myproject.smartcloset.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Esta clase se encarga de la configuración personalizada del entorno web de la aplicación.
 * Su objetivo es registrar y activar componentes que deben ejecutarse durante el ciclo
 * de vida de las peticiones HTTP, permitiendo que las reglas de seguridad y de
 * comportamiento que hemos definido se integren correctamente en el sistema de Spring.
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final FirebaseAuthInterceptor firebaseAuthInterceptor;

    public WebMvcConfig(FirebaseAuthInterceptor firebaseAuthInterceptor) {
        this.firebaseAuthInterceptor = firebaseAuthInterceptor;
    }

    /**
     * Define qué rutas del servidor deben ser vigiladas por el interceptor de Firebase.
     * En este caso, se configura para que todas las direcciones que empiecen por "/api/"
     * pasen obligatoriamente por el filtro de autenticación, garantizando que
     * cualquier acceso a los datos de la aplicación requiera un token válido antes
     * de ser procesado por los controladores.
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(firebaseAuthInterceptor)
                .addPathPatterns("/api/**");
    }
}