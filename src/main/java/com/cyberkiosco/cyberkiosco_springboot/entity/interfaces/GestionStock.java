package com.cyberkiosco.cyberkiosco_springboot.entity.interfaces;

import com.cyberkiosco.cyberkiosco_springboot.entity.auxiliar.AccionAritmetica;
import com.cyberkiosco.cyberkiosco_springboot.entity.exceptions.StockInsuficienteException;

public interface GestionStock {

    int getStock();

    void setStock(int stock);

    
    default void agregarStock(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a sumar al stock debe ser mayor a cero.");
        }
        this.setStock(this.getStock() + cantidad);
    }

    
    default void restarStock(int cantidad) {
        int stockRestante;

        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a restar al stock debe ser mayor a cero.");
        } else {
            stockRestante = this.getStock() - cantidad;

            if (stockRestante < 0) {
                throw new StockInsuficienteException("No se puede restar una cantidad mayor al stock de la que este tiene.");
            }
        }

        this.setStock(stockRestante);
    }

    
    default void ejecutarAccionStock(AccionAritmetica accionStock, Integer cantidad) {
        if (accionStock == null) {
            throw new IllegalArgumentException("La accion de stock es null.");
        }
        if (cantidad == null) {
            throw new IllegalArgumentException("El stock a " + accionStock.name() + " es null.");
        }

        switch (accionStock) {
            case AccionAritmetica.SUMAR -> this.agregarStock(cantidad);
            case AccionAritmetica.RESTAR -> this.restarStock(cantidad);
            default -> throw new IllegalArgumentException("Esa accion no existe.");
        }
    }
    
    
}
