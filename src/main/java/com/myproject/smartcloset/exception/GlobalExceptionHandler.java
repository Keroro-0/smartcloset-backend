package com.myproject.smartcloset.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Esta clase funciona como un centro de control de errores para toda la aplicación.
 * Su objetivo es capturar cualquier fallo que ocurra en los controladores y
 * transformarlo en una respuesta estructurada y legible para el usuario o el
 * frontend. Incluye un formato estándar llamado 'ErrorResponse' que asegura que
 * todos los mensajes de error mantengan siempre la misma estructura, lo que hace
 * que la comunicación de fallos sea mucho más limpia y predecible.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    public record ErrorResponse(String error) {}

    /**
     * Estos métodos se encargan de interceptar y dar formato a diferentes tipos de
     * errores según su gravedad. El primero gestiona datos de entrada incorrectos
     * enviando un código de error de "petición errónea". El segundo se ocupa
     * específicamente de los problemas en la lógica de creación de conjuntos de ropa.
     * Finalmente, el controlador genérico actúa como una red de seguridad para
     * cualquier otro fallo inesperado del sistema, garantizando que el servidor
     * siempre envíe una respuesta controlada en lugar de un error sin procesar.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(ex.getMessage()));
    }

    @ExceptionHandler(OutfitGenerationException.class)
    public ResponseEntity<ErrorResponse> handleOutfitGenerationException(OutfitGenerationException ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("Ocurrió un error interno: " + ex.getMessage()));
    }
}