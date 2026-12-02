public class Caballero extends Soldado {
    private boolean montado;
    private String arma;

    public Caballero() {
        this("Caballero" + (Soldado.getTotalCreados() + 1));
    }

    public Caballero(String nombre) {
        this(nombre, Soldado.aleatorio(10, 12));
    }

    protected Caballero(String nombre, int nivelVida) {
        super(nombre, 13, 7, nivelVida);
        montado = false;
        arma = "Espada";
    }

    public void montar() {
        if (getVive() && !montado) {
            montado = true;
            arma = "Lanza";
            System.out.println(getNombre() + " monta y cambia a lanza.");
            envestir();
        }
    }

    public void desmontar() {
        if (getVive() && montado) {
            defender();
            montado = false;
            arma = "Espada";
            System.out.println(getNombre() + " desmonta y cambia a espada.");
        }
    }

    public void alternarArma() {
        if (getVive()) {
            if (montado) desmontar();
            else montar();
        }
    }

    public void envestir() {
        if (getVive()) {
            int ataques = montado ? 3 : 2;
            System.out.println(getNombre() + " realiza una envestida con "
                    + arma + " (" + ataques + " ataques).");
            for (int i = 0; i < ataques; i++) {
                atacar();
            }
        }
    }

    @Override
    public void accionEspecial() {
        envestir();
    }

    @Override
    public String getSigla() { return "C"; }

    public boolean getMontado() {
        return montado;
    }

    public String getArma() {
        return arma;
    }

    @Override
    public String toString() {
        return "Tipo: Caballero, " + super.toString()
                + ", Montado: " + montado + ", Arma: " + arma;
    }
}
