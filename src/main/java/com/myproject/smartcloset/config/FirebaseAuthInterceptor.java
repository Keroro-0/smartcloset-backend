package com.myproject.smartcloset.config;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseToken;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Esta clase se encarga de interceptar las peticiones HTTP entrantes para validar
 * la autenticación del usuario. Su función es verificar que cada solicitud
 * incluya un token de Firebase válido antes de que la petición llegue a los
 * controladores de la aplicación, asegurando así que solo los usuarios
 * identificados puedan acceder a los recursos.
 */
@Component
public class FirebaseAuthInterceptor implements HandlerInterceptor {

    /**
     * Este método procesa la cabecera de autorización de la petición.
     * Omite la validación en peticiones de tipo OPTIONS y, en las demás, extrae el
     * token que viene tras la palabra 'Bearer'. Utiliza el SDK de Firebase para
     * comprobar que el token es legítimo y no ha caducado; si la validación es correcta,
     * guarda el identificador único del usuario (Uid) dentro de los atributos de la
     * propia petición para que esté disponible en los siguientes pasos del backend.
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (request.getMethod().equals("OPTIONS")) return true;

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("No autorizado: Falta el token de Firebase.");
            return false;
        }

        String token = authHeader.substring(7);

        try {

            FirebaseToken decodedToken = FirebaseAuth.getInstance().verifyIdToken(token);

            request.setAttribute("usuarioUid", decodedToken.getUid());
            return true;
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("No autorizado: Token invalido o expirado.");
            return false;
        }
    }
}