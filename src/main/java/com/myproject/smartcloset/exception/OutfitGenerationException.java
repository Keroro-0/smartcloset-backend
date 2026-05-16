package com.myproject.smartcloset.exception;

/**
 * Esta clase define una excepción personalizada diseñada específicamente para
 * los errores que puedan ocurrir durante el proceso de creación de conjuntos.
 */
public class OutfitGenerationException extends RuntimeException {

    /**
     * El constructor recibe un mensaje descriptivo que detalla la razón
     * exacta por la cual no se pudo generar el conjunto de ropa. Este
     * mensaje se transmite a la clase superior para que pueda ser registrado
     * en los logs del servidor o enviado como respuesta al usuario, facilitando
     * así la identificación del problema en la aplicación.
     */
    public OutfitGenerationException(String message) {
        super(message);
    }
}