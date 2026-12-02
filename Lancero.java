public class Lancero extends Soldado {
    private double longitudLanza;

    public Lancero() {
        this("Lancero" + (Soldado.getTotalCreados() + 1));
    }

    public Lancero(String nombre) {
        super(nombre, 8, 5, Soldado.aleatorio(5, 8));
        longitudLanza = Soldado.aleatorio(15, 25) / 10.0;
    }

    public void schiltrom() {
        if (getVive()) {
            defender();
            System.out.println(getNombre() + " forma un schiltrom. Su defensa queda reforzada.");
        }
    }

    @Override
    public void accionEspecial() {
        schiltrom();
    }

    @Override
    public String getSigla() { return "L"; }

    public double getLongitudLanza() {
        return longitudLanza;
    }

    @Override
    public String toString() {
        return "Tipo: Lancero, " + super.toString() + ", Longitud de lanza: " + longitudLanza;
    }
}
