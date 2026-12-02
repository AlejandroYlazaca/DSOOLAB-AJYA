public class CaballeroMoro extends Caballero implements Evolucionable, ArmaArrojadiza {
    private int nivelEvolucion;
    private int cantidadFlechas;
    private double tamanoFlecha;

    public CaballeroMoro() {
        this("CaballeroMoro");
    }

    public CaballeroMoro(String nombre) {
        super(nombre, 13);
        nivelEvolucion = 1;
        cantidadFlechas = 1;
        tamanoFlecha = 1.0;
    }

    @Override
    public void evolucionar() {
        if (getVive() && nivelEvolucion < 4) {
            nivelEvolucion++;
            cantidadFlechas++;
            tamanoFlecha += 0.5;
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
        } else if (cantidadFlechas > 0) {
            cantidadFlechas--;
            int dano = Math.max(1, (int) Math.ceil(tamanoFlecha));
            objetivo.serAtacado(dano);
            System.out.println(getNombre() + " lanza una flecha e inflige " + dano + " de dano.");
            System.out.println("Flechas restantes: " + cantidadFlechas);
        } else {
            System.out.println(getNombre() + " se quedo sin flechas.");
        }
    }

    @Override
    public void envestir() {
        if (getVive()) {
            System.out.println(getNombre() + " realiza una embestida de mayor poder.");
            super.envestir();
            atacar();
        }
    }

    @Override
    public int getCantidadArmas() { return cantidadFlechas; }

    @Override
    public double getTamanoArma() { return tamanoFlecha; }

    @Override
    public int getNivelEvolucion() { return nivelEvolucion; }

    public int getCantidadFlechas() { return cantidadFlechas; }

    public double getTamanoFlecha() { return tamanoFlecha; }

    @Override
    public String getSigla() { return "CM"; }

    @Override
    public String toString() {
        return "Tipo: Caballero Moro, " + super.toString()
                + ", Evolucion: " + nivelEvolucion
                + ", Flechas: " + cantidadFlechas
                + ", Tamano de flecha: " + tamanoFlecha;
    }
}
