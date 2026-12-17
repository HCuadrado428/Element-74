package com.dougg865.element74.registry;

@FunctionalInterface
public interface Registrar<T> {
    void register(String name, T value);
}
