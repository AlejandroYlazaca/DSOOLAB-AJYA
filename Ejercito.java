import java.io.Serializable;
import java.util.ArrayList;

public class Ejercito implements Serializable {
    public static final int MAX_SOLDADOS = 10;

    private String nombre;
    private ArrayList<Soldado> soldados;
    private int fila;
    private int columna;
    private Reino reino;

    public Ejercito(String nombre, Reino reino) {
        this.nombre = nombre;
        this.reino = reino;
        this.soldados = new ArrayList<>();
        this.fila = -1;
        this.columna = -1;
    }

    public void generarSoldados(boolean conEspeciales) {
        if (!soldados.isEmpty()) {
            return;
        }
        int cantidad = Soldado.aleatorio(1, MAX_SOLDADOS);
        for (int i = 1; i <= cantidad; i++) {
            int tipo = Soldado.aleatorio(1, conEspeciales ? 5 : 4);
            String nombreSoldado;
            switch (tipo) {
                case 1:
                    nombreSoldado = "Espadachin" + i + "X" + reino.getCodigo();
                    soldados.add(new Espadachin(nombreSoldado));
                    break;
                case 2:
                    nombreSoldado = "Arquero" + i + "X" + reino.getCodigo();
                    soldados.add(new Arquero(nombreSoldado));
                    break;
                case 3:
                    nombreSoldado = "Caballero" + i + "X" + reino.getCodigo();
                    soldados.add(new Caballero(nombreSoldado));
                    break;
                case 4:
                    nombreSoldado = "Lancero" + i + "X" + reino.getCodigo();
                    soldados.add(new Lancero(nombreSoldado));
                    break;
                default:
                    soldados.add(crearSoldadoEspecial(i));
                    break;
            }
        }
    }

    private Soldado crearSoldadoEspecial(int numero) {
        String clave = reino.getNombre().toLowerCase();
        String sufijo = numero + "X" + reino.getCodigo();
        if (clave.equals("inglaterra")) {
            return new EspadachinReal("EspadachinReal" + sufijo);
        } else if (clave.equals("francia")) {
            return new CaballeroFranco("CaballeroFranco" + sufijo);
        } else if (clave.equals("sacro imperio")) {
            return new EspadachinTeutonico("EspadachinTeutonico" + sufijo);
        } else if (clave.equals("castilla-aragon")) {
            return new EspadachinConquistador("EspadachinConquistador" + sufijo);
        } else if (clave.equals("moros")) {
            return new CaballeroMoro("CaballeroMoro" + sufijo);
        }
        return new Espadachin("Espadachin" + sufijo);
    }

    public boolean agregarSoldado(Soldado soldado) {
        if (soldado == null || soldados.size() >= MAX_SOLDADOS) return false;
        soldados.add(soldado);
        return true;
    }

    public boolean eliminarSoldado(Soldado soldado) {
        return soldado != null && soldados.remove(soldado);
    }

    public int calcularVidaTotal() {
        int total = 0;
        for (Soldado soldado : soldados) {
            if (soldado.getVive()) total += soldado.getVidaActual();
        }
        return total;
    }

    public double calcularPromedioVida() {
        int total = 0;
        int cantidadVivos = 0;
        for (Soldado soldado : soldados) {
            if (soldado.getVive()) {
                total += soldado.getVidaActual();
                cantidadVivos++;
            }
        }
        if (cantidadVivos == 0) return 0;
        return (double) total / cantidadVivos;
    }

    public Soldado obtenerSoldadoMayorVida() {
        Soldado mayor = null;
        for (Soldado soldado : soldados) {
            if (soldado.getVive() && (mayor == null
                    || soldado.getVidaActual() > mayor.getVidaActual())) {
                mayor = soldado;
            }
        }
        return mayor;
    }

    public ArrayList<Soldado> ordenarSoldadosPorVida() {
        ArrayList<Soldado> ordenados = new ArrayList<>();
        for (Soldado soldado : soldados) {
            if (soldado.getVive()) {
                ordenados.add(soldado);
            }
        }
        for (int i = 0; i < ordenados.size() - 1; i++) {
            for (int j = 0; j < ordenados.size() - 1 - i; j++) {
                if (ordenados.get(j).getVidaActual() < ordenados.get(j + 1).getVidaActual()) {
                    Soldado auxiliar = ordenados.get(j);
                    ordenados.set(j, ordenados.get(j + 1));
                    ordenados.set(j + 1, auxiliar);
                }
            }
        }
        return ordenados;
    }

    public String getEstadisticas() {
        StringBuilder sb = new StringBuilder();
        sb.append("========== ESTADISTICAS DEL EJERCITO ==========\n");
        sb.append("Ejercito: ").append(nombre).append("\n");
        sb.append("Reino: ").append(reino.getNombre()).append("\n");
        sb.append("Cantidad de soldados: ").append(soldados.size()).append("\n");
        sb.append("Vida total: ").append(calcularVidaTotal()).append("\n");
        sb.append(String.format("Promedio de vida: %.2f%n", calcularPromedioVida()));
        Soldado mayor = obtenerSoldadoMayorVida();
        if (mayor != null) {
            sb.append("\nSoldado con mayor vida:\n").append(mayor).append("\n");
        } else {
            sb.append("\nNo hay soldados vivos.\n");
        }
        sb.append("\nRANKING DE SOLDADOS POR VIDA:\n");
        ArrayList<Soldado> ranking = ordenarSoldadosPorVida();
        for (int i = 0; i < ranking.size(); i++) {
            Soldado s = ranking.get(i);
            sb.append((i + 1)).append(". ").append(s.getNombre())
              .append(" - Creacion: ").append(s.getNumeroCreacion())
              .append(" - Vida: ").append(s.getVidaActual()).append("\n");
        }
        return sb.toString();
    }

    public void mostrarEstadisticas() {
        System.out.println(getEstadisticas());
    }

    public void aumentarVidaSoldados(int cantidad) {
        for (Soldado soldado : soldados) {
            if (soldado.getVive()) {
                soldado.aumentarVida(cantidad);
            }
        }
    }

    public int getCantidadSoldados() { return soldados.size(); }
    public ArrayList<Soldado> getSoldados() { return soldados; }
    public String getNombre() { return nombre; }
    public Reino getReino() { return reino; }
    public int getFila() { return fila; }
    public int getColumna() { return columna; }

    public void setPosicion(int fila, int columna) {
        this.fila = fila;
        this.columna = columna;
    }

    public void mostrarSoldados() {
        System.out.println("Ejercito: " + nombre);
        for (Soldado soldado : soldados) System.out.println(soldado.toString());
    }

    public ArrayList<Espadachin> getEspadachines() {
        ArrayList<Espadachin> lista = new ArrayList<>();
        for (Soldado soldado : soldados) {
            if (soldado instanceof Espadachin) lista.add((Espadachin) soldado);
        }
        return lista;
    }

    public ArrayList<Arquero> getArqueros() {
        ArrayList<Arquero> lista = new ArrayList<>();
        for (Soldado soldado : soldados) {
            if (soldado instanceof Arquero) lista.add((Arquero) soldado);
        }
        return lista;
    }

    public ArrayList<Caballero> getCaballeros() {
        ArrayList<Caballero> lista = new ArrayList<>();
        for (Soldado soldado : soldados) {
            if (soldado instanceof Caballero) lista.add((Caballero) soldado);
        }
        return lista;
    }

    public ArrayList<Lancero> getLanceros() {
        ArrayList<Lancero> lista = new ArrayList<>();
        for (Soldado soldado : soldados) {
            if (soldado instanceof Lancero) lista.add((Lancero) soldado);
        }
        return lista;
    }

    @Override
    public String toString() {
        return nombre + " (" + getCantidadSoldados() + " soldados)";
    }
}
