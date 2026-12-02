public class EspadachinTeutonico extends Espadachin implements Evolucionable, ArmaArrojadiza {
    private int nivelEvolucion;
    private int cantidadJabalinas;
    private double tamanoJabalina;

    public EspadachinTeutonico() {
        this("EspadachinTeutonico");
    }

    public EspadachinTeutonico(String nombre) {
        super(nombre, 13);
        nivelEvolucion = 1;
        cantidadJabalinas = 1;
        tamanoJabalina = 1.0;
    }

    @Override
    public void evolucionar() {
        if (getVive() && nivelEvolucion < 4) {
            nivelEvolucion++;
            cantidadJabalinas++;
            tamanoJabalina += 0.5;
            System.out.println(getNombre() + " evoluciono al nivel " + nivelEvolucion + ".");
        } else {
            System.out.println(getNombre() + " no puede evolucionar mas.");
        }
    }

    public void modoTortuga() {
        if (getVive()) {
            defender();
            System.out.println(getNombre() + " activo el modo tortuga. Su defensa esta reforzada.");
        }
    }

    @Override
    public void lanzarArma(Soldado objetivo) {
        if (!getVive()) {
            System.out.println(getNombre() + " no puede atacar porque esta derrotado.");
        } else if (objetivo == null || !objetivo.getVive()) {
            System.out.println("El objetivo no es valido.");
        } else if (cantidadJabalinas > 0) {
            cantidadJabalinas--;
            int dano = Math.max(1, (int) Math.ceil(tamanoJabalina));
            objetivo.serAtacado(dano);
            System.out.println(getNombre() + " lanza una jabalina e inflige " + dano + " de dano.");
            System.out.println("Jabalinas restantes: " + cantidadJabalinas);
        } else {
            System.out.println(getNombre() + " se quedo sin jabalinas.");
        }
    }

    @Override
    public void accionEspecial() {
        modoTortuga();
    }

    @Override
    public int getCantidadArmas() { return cantidadJabalinas; }

    @Override
    public double getTamanoArma() { return tamanoJabalina; }

    @Override
    public int getNivelEvolucion() { return nivelEvolucion; }

    public int getCantidadJabalinas() { return cantidadJabalinas; }

    public double getTamanoJabalina() { return tamanoJabalina; }

    @Override
    public String getSigla() { return "ET"; }

    @Override
    public String toString() {
        return "Tipo: Espadachin Teutonico, " + super.toString()
                + ", Evolucion: " + nivelEvolucion
                + ", Jabalinas: " + cantidadJabalinas
                + ", Tamano de jabalina: " + tamanoJabalina;
    }
}
