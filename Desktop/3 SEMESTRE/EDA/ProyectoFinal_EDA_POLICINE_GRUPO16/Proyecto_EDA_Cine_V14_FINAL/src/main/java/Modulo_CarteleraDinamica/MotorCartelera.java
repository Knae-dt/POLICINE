/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modulo_CarteleraDinamica;
import TADS.ArregloPeliculas;


/**
 *
 * @author ODG-ISC
 */
public class MotorCartelera {
    private ArregloPeliculas cartelera;

    public MotorCartelera(int capacidad) {
        this.cartelera = new ArregloPeliculas(capacidad);
    }

    public void agregarPelicula(Pelicula pelicula) {
        cartelera.insertar(pelicula);
    }

    public Pelicula obtenerPelicula(int indice) {
        return cartelera.obtener(indice);
    }

    public int obtenerCantidad() {
        return cartelera.obtenerCantidad();
    }

    public void eliminarPelicula(int indice) {
        cartelera.eliminar(indice);
    }

    /** Busca el índice de una película por su id. Devuelve -1 si no existe. */
    public int obtenerIndicePorId(String idPelicula) {
        for (int i = 0; i < cartelera.obtenerCantidad(); i++) {
            if (cartelera.obtener(i).getIdPelicula().equals(idPelicula)) {
                return i;
            }
        }
        return -1;
    }

    public void ordenarPeliculasPorRating() {
        mergeSort(0, cartelera.obtenerCantidad() - 1);
    }

    private void mergeSort(int izq, int der) {
        if (izq < der) {
            int mid = (izq + der) / 2;
            mergeSort(izq, mid);
            mergeSort(mid + 1, der);
            merge(izq, mid, der);
        }
    }

    private void merge(int izq, int mid, int der) {
        int n1 = mid - izq + 1;
        int n2 = der - mid;

        Pelicula[] izqArr = new Pelicula[n1];
        Pelicula[] derArr = new Pelicula[n2];

        for (int i = 0; i < n1; i++)
            izqArr[i] = cartelera.obtener(izq + i);
        for (int j = 0; j < n2; j++)
            derArr[j] = cartelera.obtener(mid + 1 + j);

        int i = 0, j = 0, k = izq;

        // mayor rating primero
        while (i < n1 && j < n2) {
            if (izqArr[i].getRating() >= derArr[j].getRating()) {
                cartelera.asignar(k, izqArr[i]);
                i++;
            } else {
                cartelera.asignar(k, derArr[j]);
                j++;
            }
            k++;
        }

        while (i < n1) {
            cartelera.asignar(k, izqArr[i]);
            i++;
            k++;
        }

        while (j < n2) {
            cartelera.asignar(k, derArr[j]);
            j++;
            k++;
        }
    }
}