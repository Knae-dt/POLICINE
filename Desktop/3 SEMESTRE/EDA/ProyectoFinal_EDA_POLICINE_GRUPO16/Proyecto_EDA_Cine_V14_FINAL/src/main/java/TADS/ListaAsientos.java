package TADS;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author ODG-ISC
 */
public class ListaAsientos {
    private NodoAsiento inicio;
    private int tamanioLista;
    
    public boolean esVacia(){
        return inicio == null;
    }
    
    public void insertarAlFinal(String idAsiento){
        NodoAsiento nuevo = new NodoAsiento( idAsiento);
        nuevo.setIdAsiento(idAsiento);
        if (esVacia()) {
            inicio = nuevo;
        } else{
            NodoAsiento aux = inicio;
            while(aux.getSiguiente() != null){
                aux = aux.getSiguiente();
            }
            aux.setSiguiente(nuevo);
        }
        tamanioLista++;
    }
    public void eliminarUltimo (){
         if (esVacia()) {
            System.out.println("No se ha realizado ningún cambio");
            return;
        }
        if (inicio.getSiguiente() == null) {
            inicio = null;  // solo había un nodo
        } else {
            NodoAsiento aux = inicio;
            while (aux.getSiguiente().getSiguiente() != null) {
                aux = aux.getSiguiente();
            }
            aux.setSiguiente(null);
        }
    tamanioLista--;
    }
    public void vaciar(){
        inicio = null;
        tamanioLista = 0;
    }
    
    public int obtenerTamanioLista(){
        return tamanioLista;
    }
    
    public NodoAsiento getInicio(){
        return inicio;
    }
}
