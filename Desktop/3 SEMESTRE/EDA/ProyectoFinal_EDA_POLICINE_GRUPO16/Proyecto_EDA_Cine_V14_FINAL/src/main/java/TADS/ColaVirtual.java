package TADS;

import Modulo_FilaVirtual.Usuario;

public class ColaVirtual {

    private NodoUsuario head;
    private NodoUsuario tail;
    private int         tamanioCola;

    public boolean esVacia() { return head == null; }

    public void Encolar(Usuario usuario) {
        NodoUsuario nuevo = new NodoUsuario(usuario);
        if (esVacia()) { head = nuevo; tail = nuevo; }
        else           { tail.setSiguiente(nuevo); tail = nuevo; }
        tamanioCola++;
    }

    public Usuario desencolar() {
        if (esVacia()) return null;
        Usuario u = head.getUsuario();
        if (head == tail) { head = null; tail = null; }
        else              { head = head.getSiguiente(); }
        tamanioCola--;
        return u;
    }

    /*
    Elimina el usuario con el email dado (gestión de abandonos).
    La fila avanza sin dejar espacios vacíos — O(n).
    */
    public void eliminarPorEmail(String email) {
        if (esVacia()) return;
        if (head.getUsuario().getEmail().equals(email)) { desencolar(); return; }
        NodoUsuario prev = head;
        NodoUsuario cur  = head.getSiguiente();
        while (cur != null) {
            if (cur.getUsuario().getEmail().equals(email)) {
                if (cur == tail) tail = prev;
                prev.setSiguiente(cur.getSiguiente());
                tamanioCola--;
                return;
            }
            prev = cur;
            cur  = cur.getSiguiente();
        }
    }

    /*
    Retorna la posición 1-based del usuario, -1 si no está.
    */
    public int posicionPorEmail(String email) {
        NodoUsuario cur = head;
        int pos = 1;
        while (cur != null) {
            if (cur.getUsuario().getEmail().equals(email)) return pos;
            cur = cur.getSiguiente();
            pos++;
        }
        return -1;
    }

    public int ObtenerTamanioCola() { return tamanioCola; }
}
