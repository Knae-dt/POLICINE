package TADS;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author ODG-ISC
 */
public class NodoAsiento {
    private String idAsiento;
    private NodoAsiento siguiente;

    public NodoAsiento(String idAsiento) {
        this.idAsiento = idAsiento;
        this.siguiente = null;
    }

    public String getIdAsiento() {
        return idAsiento;
    }

    public void setIdAsiento(String idAsiento) {
        this.idAsiento = idAsiento;
    }

    public NodoAsiento getSiguiente() {
        return siguiente;
    }

    public void setSiguiente(NodoAsiento siguiente) {
        this.siguiente = siguiente;
    }
    
}
