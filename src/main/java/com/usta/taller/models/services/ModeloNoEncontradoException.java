package com.usta.taller.models.services;

public class ModeloNoEncontradoException extends RuntimeException {
    public ModeloNoEncontradoException() {
        super("El modelo solicitado no existe.");
    }
}
