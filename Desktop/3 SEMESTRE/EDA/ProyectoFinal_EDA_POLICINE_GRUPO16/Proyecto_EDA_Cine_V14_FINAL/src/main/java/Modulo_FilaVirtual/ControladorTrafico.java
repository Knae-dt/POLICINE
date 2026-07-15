package Modulo_FilaVirtual;

import TADS.ColaVirtual;

public class ControladorTrafico {

    private ColaVirtual cola;
    private int         capacidadMaxima;

    public ControladorTrafico(int capacidadMaxima) {
        this.cola            = new ColaVirtual();
        this.capacidadMaxima = capacidadMaxima;
    }

    public boolean agregarUsuario(Usuario usuario) {
        if (cola.ObtenerTamanioCola() >= capacidadMaxima) {
            System.out.println("Fila llena. " + usuario.getNombre() + " no puede ingresar.");
            return false;
        }
        cola.Encolar(usuario);
        System.out.println(usuario.getNombre() + " ingresó a la fila. Posición: "
                           + cola.ObtenerTamanioCola());
        return true;
    }

    public Usuario atenderSiguiente() {
        return cola.desencolar();
    }

    /*
    Gestión de abandonos: elimina al usuario de la fila por email.
    La cola avanza sin dejar espacios vacíos.
    */
    public void eliminarUsuario(String email) {
        cola.eliminarPorEmail(email);
    }

    /*
    Retorna la posición 1-based del usuario en la fila.
    */
    public int posicionEnFila(String email) {
        return cola.posicionPorEmail(email);
    }

    public boolean estaVacia()         { return cola.esVacia();            }
    public int     usuariosEnEspera()  { return cola.ObtenerTamanioCola(); }
    public int     getCapacidadMaxima(){ return capacidadMaxima;           }
}
