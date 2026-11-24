package com.usta.taller.models.services;

public class ModeloDuplicadoException extends RuntimeException {
    public ModeloDuplicadoException() {
        super("Ya existe un modelo con ese nombre y esa marca.");
    }
}
