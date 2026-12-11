package com.rutaorigen.quindio.common.exception;

// Se lanza cuando una operacion incumple una regla del negocio (ej. correo repetido)
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
