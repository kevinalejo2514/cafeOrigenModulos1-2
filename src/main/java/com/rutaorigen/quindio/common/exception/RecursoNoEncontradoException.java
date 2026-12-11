package com.rutaorigen.quindio.common.exception;

// Se lanza cuando un registro consultado no existe en la base de datos
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
