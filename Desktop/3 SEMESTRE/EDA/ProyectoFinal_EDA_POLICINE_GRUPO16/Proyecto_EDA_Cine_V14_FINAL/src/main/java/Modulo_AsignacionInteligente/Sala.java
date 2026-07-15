package Modulo_AsignacionInteligente;

import TADS.ListaAsientos;

/*
Representa una sala de cine.
Almacena su identificador, capacidad máxima y los ids de sus asiento
usando el TAD ListaAsientos
*/
public class Sala {

    private String        idSala;
    private int           capacidad;
    private ListaAsientos asientos;   // TAD lista enlazada de ids

    /*
    Crea una sala y genera automáticamente los ids de asientos (A1…An).
    
    Sala    identificador de la sala, ej. "Sala-1"
    filas     número de filas (letras A, B, C…)
    columnas  número de columnas por fila
    */
    
    public Sala(String idSala, int filas, int columnas) {
        this.idSala    = idSala;
        this.capacidad = filas * columnas;
        this.asientos  = new ListaAsientos();

        for (int f = 0; f < filas; f++) {
            char fila = (char) ('A' + f);
            for (int c = 1; c <= columnas; c++) {
                asientos.insertarAlFinal(fila + String.valueOf(c));
            }
        }
    }

    // Consultas 

    /*
    Indica si la sala tiene al menos un asiento disponible.
    */
    public boolean tieneLugares() {
        return !asientos.esVacia();
    }

    //Getters / setters

    public String        getIdSala()   { return idSala;    }
    public int           getCapacidad(){ return capacidad; }
    public ListaAsientos getAsientos() { return asientos;  }

    @Override
    public String toString() {
        return idSala + " | capacidad: " + capacidad
               + " | asientos registrados: " + asientos.obtenerTamanioLista();
    }
}
