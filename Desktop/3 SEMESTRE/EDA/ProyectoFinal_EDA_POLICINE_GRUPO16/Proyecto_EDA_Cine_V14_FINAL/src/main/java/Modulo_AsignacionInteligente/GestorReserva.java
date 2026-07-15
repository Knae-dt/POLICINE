package Modulo_AsignacionInteligente;

import Modulo_FilaVirtual.Usuario;

public class GestorReserva {

    private Sala     sala;
    private Asiento[] asientos;
    private int       totalAsientos;
    private int       asientosOcupados;

    public GestorReserva(Sala sala) {
        this.sala             = sala;
        this.totalAsientos    = sala.getCapacidad();
        this.asientosOcupados = 0;
        this.asientos         = new Asiento[totalAsientos];

        TADS.NodoAsiento nodo = sala.getAsientos().getInicio();
        int idx = 0;
        while (nodo != null && idx < totalAsientos) {
            asientos[idx] = new Asiento(nodo.getIdAsiento());
            nodo = nodo.getSiguiente();
            idx++;
        }
    }

    /*
    Busca un bloque de N asientos CONTIGUOS y los bloquea temporalmente.
    Retorna array con los ids bloqueados, o null si no hay bloque disponible.
    */
    public String[] bloquearContiguos(int cantidad, String email) {
        for (int i = 0; i <= totalAsientos - cantidad; i++) {
            boolean todosLibres = true;
            for (int j = i; j < i + cantidad; j++) {
                if (!asientos[j].isDisponible()) {
                    todosLibres = false;
                    break;
                }
            }
            if (todosLibres) {
                String[] ids = new String[cantidad];
                for (int j = i; j < i + cantidad; j++) {
                    asientos[j].bloquear(email);
                    ids[j - i] = asientos[j].getIdAsiento();
                }
                return ids;
            }
        }
        return null; // no hay bloque contiguo disponible
    }

    /*
    Confirma los asientos bloqueados para el email dado → OCUPADO.
    */
    public void confirmarBloqueados(String email) {
        for (Asiento a : asientos) {
            if (a.isBloqueado() && email.equals(a.getEmailOcupante())) {
                a.confirmar();
                asientosOcupados++;
            }
        }
    }

    /*
    Libera los asientos bloqueados para el email dado → LIBRE.
    */
    public void liberarBloqueados(String email) {
        for (Asiento a : asientos) {
            if (a.isBloqueado() && email.equals(a.getEmailOcupante())) {
                a.liberar();
            }
        }
    }

    public void cancelarReserva(String idAsiento) {
        Asiento a = buscarAsiento(idAsiento);
        if (a != null && !a.isDisponible()) {
            if (a.getEstado() == Asiento.Estado.OCUPADO) asientosOcupados--;
            a.liberar();
        }
    }

    public String reservarAsiento(Usuario usuario) {
        for (int i = 0; i < totalAsientos; i++) {
            if (asientos[i].isDisponible()) {
                asientos[i].reservar(usuario.getEmail());
                asientosOcupados++;
                return asientos[i].getIdAsiento();
            }
        }
        return null;
    }

    public Asiento[] getAsientos()       { return asientos;                          }
    public boolean   salaDisponible()    { return asientosOcupados < totalAsientos;  }
    public int       getAsientosLibres() { return totalAsientos - asientosOcupados;  }
    public int       getTotalAsientos()  { return totalAsientos;                     }
    public Sala      getSala()           { return sala;                              }

    private Asiento buscarAsiento(String id) {
        for (Asiento a : asientos)
            if (a.getIdAsiento().equals(id)) return a;
        return null;
    }
}
