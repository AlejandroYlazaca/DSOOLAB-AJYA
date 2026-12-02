public class EspadachinReal extends Espadachin implements Evolucionable, ArmaArrojadiza {
    private int nivelEvolucion;
    private int cantidadCuchillos;
    private double tamanoCuchillo;

    public EspadachinReal() {
        this("EspadachinReal");
    }

    public EspadachinReal(String nombre) {
        super(nombre, 12);
        nivelEvolucion = 1;
        cantidadCuchillos = 1;
        tamanoCuchillo = 1.0;
    }

    @Override
    public void evolucionar() {
        if (getVive() && nivelEvolucion < 4) {
            nivelEvolucion++;
            cantidadCuchillos++;
            tamanoCuchillo += 0.5;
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
        } else if (cantidadCuchillos > 0) {
            cantidadCuchillos--;
            int dano = Math.max(1, (int) Math.ceil(tamanoCuchillo));
            objetivo.serAtacado(dano);
            System.out.println(getNombre() + " lanza un cuchillo e inflige " + dano + " de dano.");
            System.out.println("Cuchillos restantes: " + cantidadCuchillos);
        } else {
            System.out.println(getNombre() + " se quedo sin cuchillos.");
        }
    }

    @Override
    public int getCantidadArmas() { return cantidadCuchillos; }

    @Override
    public double getTamanoArma() { return tamanoCuchillo; }

    @Override
    public int getNivelEvolucion() { return nivelEvolucion; }

    public int getCantidadCuchillos() { return cantidadCuchillos; }

    public double getTamanoCuchillo() { return tamanoCuchillo; }

    @Override
    public String getSigla() { return "ER"; }

    @Override
    public String toString() {
        return "Tipo: Espadachin Real, " + super.toString()
                + ", Evolucion: " + nivelEvolucion
                + ", Cuchillos: " + cantidadCuchillos
                + ", Tamano del cuchillo: " + tamanoCuchillo;
    }
}
