public class Espadachin extends Soldado {
    private double longitudEspada;

    public Espadachin() {
        this("Espadachin" + (Soldado.getTotalCreados() + 1));
    }

    public Espadachin(String nombre) {
        this(nombre, Soldado.aleatorio(8, 10));
    }

    protected Espadachin(String nombre, int nivelVida) {
        super(nombre, 10, 8, nivelVida);
        longitudEspada = Soldado.aleatorio(70, 100) / 100.0;
    }

    public void crearMuroEscudos() {
        if (getVive()) {
            defender();
            System.out.println(getNombre() + " crea un muro de escudos.");
        }
    }

    @Override
    public void accionEspecial() {
        crearMuroEscudos();
    }

    @Override
    public String getSigla() { return "E"; }

    public double getLongitudEspada() {
        return longitudEspada;
    }

    @Override
    public String toString() {
        return "Tipo: Espadachin, " + super.toString()
                + ", Longitud de espada: " + longitudEspada;
    }
}
