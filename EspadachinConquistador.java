public class EspadachinConquistador extends Espadachin implements Evolucionable, ArmaArrojadiza {
    private int nivelEvolucion;
    private int cantidadHachas;
    private double tamanoHacha;

    public EspadachinConquistador() {
        this("EspadachinConquistador");
    }

    public EspadachinConquistador(String nombre) {
        super(nombre, 14);
        nivelEvolucion = 1;
        cantidadHachas = 1;
        tamanoHacha = 1.0;
    }

    @Override
    public void evolucionar() {
        if (getVive() && nivelEvolucion < 4) {
            nivelEvolucion++;
            cantidadHachas++;
            tamanoHacha += 0.5;
            System.out.println(getNombre() + " evoluciono al nivel " + nivelEvolucion + ".");
        } else {
            System.out.println(getNombre() + " no puede evolucionar mas.");
        }
    }

    @Override
    public void lanzarArma(Soldado objetivo) {
        if (!getVive()) {
            System.out.println(getNombre() + " no puede atacar porque esta derrotado.");
        } else if (objetivo == null || !objetivo.getVive()) {
            System.out.println("El objetivo no es valido.");
        } else if (cantidadHachas > 0) {
            cantidadHachas--;
            int dano = Math.max(1, (int) Math.ceil(tamanoHacha));
            objetivo.serAtacado(dano);
            System.out.println(getNombre() + " lanza un hacha e inflige " + dano + " de dano.");
            System.out.println("Hachas restantes: " + cantidadHachas);
        } else {
            System.out.println(getNombre() + " se quedo sin hachas.");
        }
    }

    @Override
    public int getCantidadArmas() { return cantidadHachas; }

    @Override
    public double getTamanoArma() { return tamanoHacha; }

    @Override
    public int getNivelEvolucion() { return nivelEvolucion; }

    public int getCantidadHachas() { return cantidadHachas; }

    @Override
    public String getSigla() { return "EC"; }

    @Override
    public String toString() {
        return "Tipo: Espadachin Conquistador, " + super.toString()
                + ", Evolucion: " + nivelEvolucion
                + ", Hachas: " + cantidadHachas
                + ", Tamano del hacha: " + tamanoHacha;
    }
}
