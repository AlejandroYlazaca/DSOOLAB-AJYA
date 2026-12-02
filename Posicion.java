import java.io.Serializable;

public class Posicion implements Serializable {
    private Soldado soldado;
    private Ejercito ejercito;
    private int fila;
    private int columna;

    public Posicion(Soldado soldado, Ejercito ejercito, int fila, int columna) {
        this.soldado = soldado;
        this.ejercito = ejercito;
        this.fila = fila;
        this.columna = columna;
    }

    public Soldado getSoldado() { return soldado; }
    public Ejercito getEjercito() { return ejercito; }
    public int getFila() { return fila; }
    public int getColumna() { return columna; }
    public void setSoldado(Soldado soldado) { this.soldado = soldado; }
    public void setEjercito(Ejercito ejercito) { this.ejercito = ejercito; }
    public void setFila(int fila) { this.fila = fila; }
    public void setColumna(int columna) { this.columna = columna; }

    @Override
    public String toString() {
        return soldado.getNombre() + " (" + ejercito.getNombre() + ") en ["
                + fila + "," + columna + "]";
    }
}
