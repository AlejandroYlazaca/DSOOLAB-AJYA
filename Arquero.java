public class Arquero extends Soldado {
    private int flechas;

    public Arquero() {
        this("Arquero" + (Soldado.getTotalCreados() + 1));
    }

    public Arquero(String nombre) {
        super(nombre, 6, 3, Soldado.aleatorio(3, 5));
        flechas = 5;
    }

    public void disparar() {
        if (getVive() && flechas > 0) {
            flechas--;
            atacar();
        }
    }

    @Override
    public void accionEspecial() {
        if (getVive()) {
            System.out.println(getNombre() + " tensa su arco. Flechas disponibles: " + flechas);
        }
    }

    @Override
    public String getSigla() { return "A"; }

    public int getFlechas() {
        return flechas;
    }

    @Override
    public String toString() {
        return "Tipo: Arquero, " + super.toString() + ", Flechas: " + flechas;
    }
}
