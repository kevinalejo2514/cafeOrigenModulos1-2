package com.rutaorigen.quindio.common.exception;

// Se lanza cuando una cuenta esta bloqueada temporalmente por intentos fallidos
public class CuentaBloqueadaException extends RuntimeException {

    public CuentaBloqueadaException(String mensaje) {
        super(mensaje);
    }
}
