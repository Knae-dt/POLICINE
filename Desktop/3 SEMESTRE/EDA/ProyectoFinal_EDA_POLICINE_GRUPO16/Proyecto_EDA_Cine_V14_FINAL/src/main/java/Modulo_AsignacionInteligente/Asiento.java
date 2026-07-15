package Modulo_AsignacionInteligente;

public class Asiento {

    public enum Estado { LIBRE, BLOQUEADO, OCUPADO }

    private String idAsiento;
    private Estado estado;
    private String emailOcupante;

    public Asiento(String idAsiento) {
        this.idAsiento     = idAsiento;
        this.estado        = Estado.LIBRE;
        this.emailOcupante = null;
    }

    public boolean bloquear(String email) {
        if (estado != Estado.LIBRE) return false;
        this.estado        = Estado.BLOQUEADO;
        this.emailOcupante = email;
        return true;
    }

    public boolean confirmar() {
        if (estado != Estado.BLOQUEADO) return false;
        this.estado = Estado.OCUPADO;
        return true;
    }

    public void liberar() {
        this.estado        = Estado.LIBRE;
        this.emailOcupante = null;
    }

    public boolean reservar(String email) {
        if (estado != Estado.LIBRE) return false;
        this.estado        = Estado.OCUPADO;
        this.emailOcupante = email;
        return true;
    }

    public String  getIdAsiento()    { return idAsiento;              }
    public Estado  getEstado()       { return estado;                 }
    public boolean isDisponible()    { return estado == Estado.LIBRE; }
    public boolean isBloqueado()     { return estado == Estado.BLOQUEADO; }
    public String  getEmailOcupante(){ return emailOcupante;          }

    @Override
    public String toString() {
        return idAsiento + " [" + estado + (emailOcupante != null ? " - " + emailOcupante : "") + "]";
    }
}
