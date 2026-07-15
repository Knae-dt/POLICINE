package TADS;


import Modulo_CarteleraDinamica.Pelicula;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author ODG-ISC
 */
public class ArregloPeliculas {
    private Pelicula[] elementos;
    private int capacidad;
    private int cantidad;

    public ArregloPeliculas(int capacidadInicial) {
        this.capacidad = capacidadInicial;
        this.elementos = new Pelicula[capacidadInicial];
        this.cantidad = 0;
    }

    public void insertar(Pelicula pelicula) {
        if (cantidad < capacidad) {
            elementos[cantidad] = pelicula;
            cantidad++;
        } else {
            System.out.println("Arreglo lleno, no se puede insertar.");
        }
    }

    public Pelicula obtener(int indice) {
        if (indice >= 0 && indice < cantidad) {
            return elementos[indice];
        }
        System.out.println("Índice fuera de rango.");
        return null;
    }

    public void intercambiar(int i, int j) {
        if (i >= 0 && i < cantidad && j >= 0 && j < cantidad) {
            Pelicula temp = elementos[i];
            elementos[i] = elementos[j];
            elementos[j] = temp;
        }
    }

    /*
    Asigna directamente una película en una posición del arreglo,
    sin hacer swap. Necesario para algoritmos como mergeSort donde
    se escribe desde arreglos auxiliares.
    */
    public void asignar(int indice, Pelicula pelicula) {
        if (indice >= 0 && indice < cantidad) {
            elementos[indice] = pelicula;
        } else {
            System.out.println("Índice fuera de rango.");
        }
    }

    public int obtenerCantidad() {
        return cantidad;
    }

    /*
    Elimina el elemento en la posición 'indice' y recorre
    todos los elementos posteriores una posición a la izquierda
    para no dejar huecos en el arreglo.
    */
    public void eliminar(int indice) {
        if (indice >= 0 && indice < cantidad) {
            for (int i = indice; i < cantidad - 1; i++) {
                elementos[i] = elementos[i + 1];
            }
            elementos[cantidad - 1] = null;
            cantidad--;
        } else {
            System.out.println("Índice fuera de rango.");
        }
    }
}