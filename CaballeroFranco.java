public class CaballeroFranco extends Caballero implements Evolucionable, ArmaArrojadiza {
    private int nivelEvolucion;
    private int cantidadLanzas;
    private double tamanoLanza;

    public CaballeroFranco() {
        this("CaballeroFranco");
    }

    public CaballeroFranco(String nombre) {
        super(nombre, 15);
        nivelEvolucion = 1;
        cantidadLanzas = 1;
        tamanoLanza = 1.0;
    }

    @Override
    public void evolucionar() {
        if (getVive() && nivelEvolucion < 4) {
            nivelEvolucion++;
            cantidadLanzas++;
            tamanoLanza += 0.5;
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
        } else if (cantidadLanzas > 0) {
            cantidadLanzas--;
            int dano = Math.max(1, (int) Math.ceil(tamanoLanza));
            objetivo.serAtacado(dano);
            System.out.println(getNombre() + " lanza una lanza e inflige " + dano + " de dano.");
            System.out.println("Lanzas restantes: " + cantidadLanzas);
        } else {
            System.out.println(getNombre() + " se quedo sin lanzas.");
        }
    }

    @Override
    public int getCantidadArmas() { return cantidadLanzas; }

    @Override
    public double getTamanoArma() { return tamanoLanza; }

    @Override
    public int getNivelEvolucion() { return nivelEvolucion; }

    public int getCantidadLanzas() { return cantidadLanzas; }

    public double getTamanoLanza() { return tamanoLanza; }

    @Override
    public String getSigla() { return "CF"; }

    @Override
    public String toString() {
        return "Tipo: Caballero Franco, " + super.toString()
                + ", Evolucion: " + nivelEvolucion
                + ", Lanzas: " + cantidadLanzas
                + ", Tamano de lanza: " + tamanoLanza;
    }
}
