import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;

public class VideoJuego extends JFrame {
    static final int N = 10;
    static final String[] REINOS = {"Aleatorio", "Inglaterra", "Francia", "Castilla-Aragon", "Moros", "Sacro Imperio"};
    static final Color AZUL = new Color(40, 80, 200);
    static final Color AMARILLO = new Color(240, 190, 40);
    static final Color VACIO = new Color(235, 235, 245);
    static final Color SELECCION = new Color(80, 180, 90);

    JTextField txtJ1 = new JTextField("Jugador 1", 8);
    JTextField txtJ2 = new JTextField("Jugador 2", 8);
    JComboBox<String> cmbReino1 = new JComboBox<>(REINOS);
    JComboBox<String> cmbReino2 = new JComboBox<>(REINOS);
    JComboBox<Integer> cmbEjercitos = new JComboBox<>(new Integer[]{1, 2, 3});
    JRadioButton rdoPreguntar = new JRadioButton("Preguntar", true);
    JRadioButton rdoAuto = new JRadioButton("Automatica");
    JRadioButton rdoTactico = new JRadioButton("Tactica");
    JCheckBox chkEspeciales = new JCheckBox("Unidades especiales", true);
    JButton btnIniciar = new JButton("Iniciar partida");
    JButton btnHabilidad = new JButton("Habilidad especial");
    JButton btnPasar = new JButton("Pasar turno");
    JButton btnGuardar = new JButton("Guardar partida");
    JButton btnCargar = new JButton("Cargar partida");
    JButton btnHistorial = new JButton("Ver historial");
    JButton btnEstadisticas = new JButton("Ver estadisticas");
    JLabel lblTurno = new JLabel("Configura la partida y pulsa Iniciar");
    JTextArea area = new JTextArea(10, 60);
    JButton[][] mapa = new JButton[N][N];
    JButton[][] tab = new JButton[N][N];

    Reino[] reinos = new Reino[2];
    String[] jugadores = new String[2];
    int turno;
    Ejercito seleccionado;
    boolean jugando;

    boolean tactica;
    Ejercito[] batalla = new Ejercito[2];
    ArrayList<Posicion> pos = new ArrayList<>();
    Posicion sel;
    String pendiente;
    int turnoT;

    public VideoJuego() {
        super("Videojuego de estrategia");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        ButtonGroup grupo = new ButtonGroup();
        grupo.add(rdoPreguntar);
        grupo.add(rdoAuto);
        grupo.add(rdoTactico);
        cmbEjercitos.setSelectedItem(2);

        JPanel config = new JPanel(new FlowLayout(FlowLayout.LEFT));
        config.add(new JLabel("Jugador 1:"));
        config.add(txtJ1);
        config.add(cmbReino1);
        config.add(new JLabel("Jugador 2:"));
        config.add(txtJ2);
        config.add(cmbReino2);
        config.add(new JLabel("Ejercitos:"));
        config.add(cmbEjercitos);
        config.add(new JLabel("Combate:"));
        config.add(rdoPreguntar);
        config.add(rdoAuto);
        config.add(rdoTactico);
        config.add(chkEspeciales);
        config.add(btnIniciar);

        JPanel centro = new JPanel(new GridLayout(1, 2, 8, 8));
        centro.add(crearGrilla(mapa, "Ejercitos (soldados-vida)", true));
        centro.add(crearGrilla(tab, "Soldados", false));

        area.setEditable(false);
        JPanel sur = new JPanel(new BorderLayout());
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botones.add(lblTurno);
        botones.add(btnHabilidad);
        botones.add(btnPasar);
        sur.add(botones, BorderLayout.NORTH);
        sur.add(new JScrollPane(area), BorderLayout.CENTER);

        JPanel archivos = new JPanel(new FlowLayout(FlowLayout.LEFT));
        archivos.setBorder(BorderFactory.createTitledBorder("Archivos"));
        archivos.add(btnGuardar);
        archivos.add(btnCargar);
        archivos.add(btnHistorial);
        archivos.add(btnEstadisticas);
        JPanel norte = new JPanel(new BorderLayout());
        norte.add(config, BorderLayout.NORTH);
        norte.add(archivos, BorderLayout.CENTER);

        add(norte, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
        add(sur, BorderLayout.SOUTH);

        btnIniciar.addActionListener(e -> iniciar());
        btnHabilidad.addActionListener(e -> usarHabilidad());
        btnGuardar.addActionListener(e -> guardarPartida());
        btnCargar.addActionListener(e -> cargarPartida());
        btnHistorial.addActionListener(e -> verHistorial());
        btnEstadisticas.addActionListener(e -> verEstadisticas());
        btnPasar.addActionListener(e -> {
            if (!jugando) return;
            if (tactica) {
                sel = null;
                pendiente = null;
                turnoT = 1 - turnoT;
            } else {
                seleccionado = null;
                turno = 1 - turno;
            }
            dibujar();
        });

        System.setOut(new PrintStream(new OutputStream() {
            public void write(int b) {
                area.append(String.valueOf((char) b));
                area.setCaretPosition(area.getDocument().getLength());
            }
        }, true));

        pack();
        setLocationRelativeTo(null);
    }

    JPanel crearGrilla(JButton[][] botones, String titulo, boolean estrategico) {
        JPanel p = new JPanel(new GridLayout(N, N, 2, 2));
        p.setBorder(BorderFactory.createTitledBorder(titulo));
        for (int f = 0; f < N; f++) {
            for (int c = 0; c < N; c++) {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(52, 38));
                b.setMargin(new Insets(0, 0, 0, 0));
                b.setFont(new Font("SansSerif", Font.BOLD, 11));
                b.setOpaque(true);
                b.setBackground(VACIO);
                b.addActionListener(new Celda(f, c, estrategico));
                botones[f][c] = b;
                p.add(b);
            }
        }
        return p;
    }

    class Celda implements ActionListener {
        int f, c;
        boolean estrategico;

        Celda(int f, int c, boolean estrategico) {
            this.f = f;
            this.c = c;
            this.estrategico = estrategico;
        }

        public void actionPerformed(ActionEvent e) {
            if (!jugando) return;
            if (estrategico && !tactica) clicMapa(f, c);
            else if (!estrategico && tactica) clicTablero(f, c);
        }
    }

    void iniciar() {
        String r1 = (String) cmbReino1.getSelectedItem();
        String r2 = (String) cmbReino2.getSelectedItem();
        if (!r1.equals("Aleatorio") && r1.equals(r2)) {
            JOptionPane.showMessageDialog(this, "Los dos jugadores no pueden tener el mismo reino.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        ArrayList<String> libres = new ArrayList<>();
        for (int i = 1; i < REINOS.length; i++) libres.add(REINOS[i]);
        libres.remove(r1);
        libres.remove(r2);
        if (r1.equals("Aleatorio")) r1 = libres.remove(Soldado.aleatorio(0, libres.size() - 1));
        if (r2.equals("Aleatorio")) r2 = libres.remove(Soldado.aleatorio(0, libres.size() - 1));

        int cantidad = (Integer) cmbEjercitos.getSelectedItem();
        reinos[0] = new Reino(r1, cantidad, chkEspeciales.isSelected());
        reinos[1] = new Reino(r2, cantidad, chkEspeciales.isSelected());
        jugadores[0] = txtJ1.getText();
        jugadores[1] = txtJ2.getText();

        for (Reino r : reinos) {
            for (Ejercito e : r.getEjercitos()) {
                int f, c;
                do {
                    f = Soldado.aleatorio(0, N - 1);
                    c = Soldado.aleatorio(0, N - 1);
                } while (ejercitoEn(f, c) != null);
                e.setPosicion(f, c);
            }
        }
        turno = 0;
        seleccionado = null;
        tactica = false;
        jugando = true;
        area.setText("");
        for (int i = 0; i < 2; i++) {
            for (Ejercito e : reinos[i].getEjercitos()) System.out.println(resumen(e));
        }
        dibujar();
    }

    String resumen(Ejercito e) {
        return "Ejercito " + e.getNombre() + ": " + e.getReino().getNombre()
                + "\nCantidad total de soldados creados: " + e.getCantidadSoldados()
                + "\nEspadachines: " + e.getEspadachines().size()
                + "\nArqueros: " + e.getArqueros().size()
                + "\nCaballeros: " + e.getCaballeros().size()
                + "\nLanceros: " + e.getLanceros().size() + "\n";
    }

    Ejercito ejercitoEn(int f, int c) {
        for (Reino r : reinos) {
            if (r == null) continue;
            for (Ejercito e : r.getEjercitos()) {
                if (e.getFila() == f && e.getColumna() == c) return e;
            }
        }
        return null;
    }

    Posicion soldadoEn(int f, int c) {
        for (Posicion p : pos) {
            if (p.getFila() == f && p.getColumna() == c) return p;
        }
        return null;
    }

    // ---------------- nivel estrategico

    void clicMapa(int f, int c) {
        Ejercito e = ejercitoEn(f, c);
        if (e != null && e.getReino() == reinos[turno]) {
            seleccionado = e;
            dibujar();
            return;
        }
        if (seleccionado == null) {
            System.out.println("Selecciona primero uno de tus ejercitos.");
            return;
        }
        if (Math.max(Math.abs(seleccionado.getFila() - f), Math.abs(seleccionado.getColumna() - c)) != 1) {
            System.out.println("Solo puedes moverte a una casilla contigua.");
            return;
        }
        if (e == null) {
            seleccionado.setPosicion(f, c);
            seleccionado = null;
            turno = 1 - turno;
            dibujar();
        } else {
            combate(seleccionado, e);
        }
    }

    void combate(Ejercito atacante, Ejercito defensor) {
        int modo;
        if (rdoAuto.isSelected()) modo = 0;
        else if (rdoTactico.isSelected()) modo = 1;
        else {
            Object[] op = {"Batalla automatica", "Batalla tactica", "Cancelar"};
            modo = JOptionPane.showOptionDialog(this, atacante.getNombre() + " ataca a " + defensor.getNombre()
                    + ".\nComo se resuelve el combate?", "Combate", JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE, null, op, op[0]);
            if (modo != 0 && modo != 1) return;
        }
        if (modo == 0) {
            finBatalla(atacante, defensor, automatica(atacante, defensor));
        } else {
            iniciarTactica(atacante, defensor);
        }
    }

    Ejercito automatica(Ejercito a, Ejercito d) {
        int v1 = a.calcularVidaTotal();
        int v2 = d.calcularVidaTotal();
        int total = v1 + v2;
        double p1 = v1 * 100.0 / total;
        double p2 = v2 * 100.0 / total;
        int azar = Soldado.aleatorio(1, total);
        Ejercito ganador = azar <= v1 ? a : d;
        System.out.println("\n" + resumen(a) + "\n" + resumen(d));
        System.out.printf("Ejercito %s: %d  %.2f%% de probabilidad de victoria%n", a.getNombre(), v1, p1);
        System.out.printf("Ejercito %s: %d  %.2f%% de probabilidad de victoria%n", d.getNombre(), v2, p2);
        System.out.println("El ganador es el ejercito " + ganador.getNombre() + " de: " + ganador.getReino().getNombre()
                + ". Ya que al generar los porcentajes de probabilidad de victoria basada en los niveles de vida de sus"
                + " soldados y aplicando un experimento aleatorio salio vencedor. (Aleatorio generado: " + azar + ")");
        for (Soldado s : ganador.getSoldados()) s.aumentarVidaActual(1);
        return ganador;
    }

    void finBatalla(Ejercito atacante, Ejercito defensor, Ejercito ganador) {
        int f = defensor.getFila();
        int c = defensor.getColumna();
        Ejercito perdedor = ganador == atacante ? defensor : atacante;
        registrarBatalla(atacante, defensor, ganador, tactica ? "tactica" : "automatica");
        perdedor.getReino().eliminarEjercito(perdedor);
        perdedor.setPosicion(-1, -1);
        if (ganador == atacante) atacante.setPosicion(f, c);
        seleccionado = null;
        tactica = false;
        pos.clear();
        for (int i = 0; i < 2; i++) {
            if (reinos[i].getEjercitos().isEmpty()) {
                dibujar();
                registrarFinPartida(reinos[1 - i], jugadores[1 - i]);
                int r = JOptionPane.showConfirmDialog(this, "Ha ganado " + reinos[1 - i].getNombre() + " ("
                        + jugadores[1 - i] + ").\nQuieres jugar otra partida?", "Fin de la partida", JOptionPane.YES_NO_OPTION);
                jugando = false;
                if (r == JOptionPane.YES_OPTION) {
                    for (int a = 0; a < N; a++) {
                        for (int b = 0; b < N; b++) {
                            mapa[a][b].setText("");
                            mapa[a][b].setBackground(VACIO);
                            tab[a][b].setText("");
                            tab[a][b].setBackground(VACIO);
                        }
                    }
                    lblTurno.setText("Configura la partida y pulsa Iniciar");
                } else {
                    System.exit(0);
                }
                return;
            }
        }
        turno = 1 - turno;
        dibujar();
    }

    // ---------------- nivel tactico

    void iniciarTactica(Ejercito a, Ejercito d) {
        tactica = true;
        batalla[0] = a;
        batalla[1] = d;
        turnoT = 0;
        sel = null;
        pendiente = null;
        pos.clear();
        for (Ejercito e : batalla) {
            for (Soldado s : e.getSoldados()) {
                int f, c;
                do {
                    f = Soldado.aleatorio(0, N - 1);
                    c = Soldado.aleatorio(0, N - 1);
                } while (soldadoEn(f, c) != null);
                pos.add(new Posicion(s, e, f, c));
            }
        }
        System.out.println("\nBATALLA TACTICA: " + a.getNombre() + " vs " + d.getNombre());
        dibujar();
    }

    void clicTablero(int f, int c) {
        Posicion p = soldadoEn(f, c);
        if (p != null && p.getEjercito() == batalla[turnoT]) {
            sel = p;
            pendiente = null;
            dibujar();
            return;
        }
        if (sel == null) {
            System.out.println("Selecciona primero uno de tus soldados.");
            return;
        }
        boolean hecho;
        if (pendiente != null) {
            hecho = ejecutar(sel, pendiente, p);
            if (hecho) pendiente = null;
        } else {
            hecho = mover(sel, f, c);
        }
        if (hecho) terminarAccion();
    }

    boolean mover(Posicion s, int f, int c) {
        if (f < 0 || f >= N || c < 0 || c >= N) return false;
        if (Math.max(Math.abs(s.getFila() - f), Math.abs(s.getColumna() - c)) != 1) {
            System.out.println("Solo puedes moverte a una casilla contigua.");
            return false;
        }
        Posicion d = soldadoEn(f, c);
        if (d == null) {
            s.setFila(f);
            s.setColumna(c);
            s.getSoldado().avanzar();
            return true;
        }
        int v1 = s.getSoldado().getVidaActual();
        int v2 = d.getSoldado().getVidaActual();
        int azar = Soldado.aleatorio(1, v1 + v2);
        Posicion ganador = azar <= v1 ? s : d;
        Posicion perdedor = ganador == s ? d : s;
        System.out.printf("%s (%.2f%%) vs %s (%.2f%%). Resultado aleatorio: %d. Gana %s%n",
                s.getSoldado().getNombre(), v1 * 100.0 / (v1 + v2), d.getSoldado().getNombre(),
                v2 * 100.0 / (v1 + v2), azar, ganador.getSoldado().getNombre());
        ganador.getSoldado().aumentarVidaActual(1);
        ganador.setFila(d.getFila());
        ganador.setColumna(d.getColumna());
        eliminar(perdedor);
        return true;
    }

    void eliminar(Posicion p) {
        p.getSoldado().morir();
        p.getEjercito().eliminarSoldado(p.getSoldado());
        pos.remove(p);
        System.out.println("El soldado " + p.getSoldado().getNombre() + " ha sido eliminado.");
    }

    String[] opciones(Soldado s) {
        ArrayList<String> l = new ArrayList<>();
        if (s instanceof Caballero) {
            l.add(((Caballero) s).getMontado() ? "Desmontar" : "Montar");
            l.add("Embestir (objetivo)");
        } else if (s instanceof Arquero) {
            l.add("Disparar (objetivo)");
        } else {
            l.add("Habilidad principal");
        }
        if (s instanceof ArmaArrojadiza) l.add("Lanzar arma (objetivo)");
        if (s instanceof Evolucionable) l.add("Evolucionar");
        return l.toArray(new String[0]);
    }

    void usarHabilidad() {
        if (!jugando || !tactica) {
            JOptionPane.showMessageDialog(this, "Las habilidades se usan en la batalla tactica.");
            return;
        }
        if (sel == null) {
            JOptionPane.showMessageDialog(this, "Selecciona primero uno de tus soldados.");
            return;
        }
        String[] op = opciones(sel.getSoldado());
        Object r = JOptionPane.showInputDialog(this, "Habilidades de " + sel.getSoldado().getNombre(),
                "Habilidad especial", JOptionPane.QUESTION_MESSAGE, null, op, op[0]);
        if (r == null) return;
        String elegida = (String) r;
        if (elegida.contains("objetivo")) {
            pendiente = elegida;
            System.out.println("Haz clic en el soldado enemigo objetivo.");
        } else if (ejecutar(sel, elegida, null)) {
            terminarAccion();
        }
    }

    boolean ejecutar(Posicion p, String op, Posicion obj) {
        Soldado s = p.getSoldado();
        if (op.contains("objetivo")) {
            if (obj == null) {
                System.out.println("Ahi no hay ningun soldado.");
                return false;
            }
            if (obj.getEjercito() == p.getEjercito()) {
                System.out.println("No puedes atacar a un aliado.");
                return false;
            }
        }
        if (op.equals("Montar")) {
            ((Caballero) s).montar();
        } else if (op.equals("Desmontar")) {
            ((Caballero) s).desmontar();
        } else if (op.equals("Evolucionar")) {
            ((Evolucionable) s).evolucionar();
        } else if (op.equals("Habilidad principal")) {
            s.accionEspecial();
            if (s instanceof Espadachin) {
                for (Posicion a : pos) {
                    if (a != p && a.getEjercito() == p.getEjercito()
                            && Math.abs(a.getFila() - p.getFila()) <= 1 && Math.abs(a.getColumna() - p.getColumna()) <= 1) {
                        a.getSoldado().setProtegido(true);
                    }
                }
            }
        } else if (op.startsWith("Lanzar")) {
            ArmaArrojadiza arma = (ArmaArrojadiza) s;
            if (arma.getCantidadArmas() <= 0) {
                System.out.println("No quedan armas disponibles.");
                return false;
            }
            arma.lanzarArma(obj.getSoldado());
        } else if (op.startsWith("Disparar")) {
            Arquero ar = (Arquero) s;
            if (ar.getFlechas() <= 0) {
                System.out.println("El arquero no tiene flechas.");
                return false;
            }
            ar.disparar();
            obj.getSoldado().serAtacado(ar.getNivelAtaque());
            System.out.println(s.getNombre() + " dispara a " + obj.getSoldado().getNombre());
        } else if (op.startsWith("Embestir")) {
            Caballero cab = (Caballero) s;
            int ataques = cab.getMontado() ? 3 : 2;
            int dano = cab.getNivelAtaque() + (cab instanceof CaballeroMoro ? 2 : 0);
            cab.envestir();
            for (int i = 0; i < ataques && obj.getSoldado().getVive(); i++) obj.getSoldado().serAtacado(dano);
        }
        if (obj != null && !obj.getSoldado().getVive()) eliminar(obj);
        return true;
    }

    void terminarAccion() {
        sel = null;
        pendiente = null;
        for (int i = 0; i < 2; i++) {
            if (batalla[i].getCantidadSoldados() == 0) {
                Ejercito ganador = batalla[1 - i];
                JOptionPane.showMessageDialog(this, "Gana el ejercito " + ganador.getNombre() + " de " + ganador.getReino().getNombre());
                finBatalla(batalla[0], batalla[1], ganador);
                return;
            }
        }
        turnoT = 1 - turnoT;
        dibujar();
    }

    // ---------------- archivos
    // Texto: historial.txt (historial de batallas y partidas)
    // Binario: estadisticas.dat (contadores por reino)
    // Objetos: partida.ser (guardar y cargar la partida)

    static final String ARCHIVO_TEXTO = "historial.txt";
    static final String ARCHIVO_BINARIO = "estadisticas.dat";
    static final String ARCHIVO_OBJETOS = "partida.ser";

    static void escribirHistorial(String linea) {
        try (PrintWriter salida = new PrintWriter(new FileWriter(ARCHIVO_TEXTO, true))) {
            salida.println(new java.util.Date() + " - " + linea);
        } catch (IOException e) {
            System.out.println("No se pudo escribir el historial.");
        }
    }

    static String leerHistorial() {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader entrada = new BufferedReader(new FileReader(ARCHIVO_TEXTO))) {
            String linea;
            while ((linea = entrada.readLine()) != null) sb.append(linea).append("\n");
        } catch (IOException e) {
            return "";
        }
        return sb.toString();
    }

    // datos[0] = partidas, datos[1] = batallas,
    // datos[2 + 2k] = batallas ganadas del reino k, datos[3 + 2k] = partidas ganadas del reino k
    static int[] leerEstadisticas() {
        int[] datos = new int[2 + 2 * (REINOS.length - 1)];
        try (DataInputStream entrada = new DataInputStream(new FileInputStream(ARCHIVO_BINARIO))) {
            for (int i = 0; i < datos.length; i++) datos[i] = entrada.readInt();
        } catch (IOException e) {
        }
        return datos;
    }

    static void guardarEstadisticas(int[] datos) {
        try (DataOutputStream salida = new DataOutputStream(new FileOutputStream(ARCHIVO_BINARIO))) {
            for (int d : datos) salida.writeInt(d);
        } catch (IOException e) {
            System.out.println("No se pudieron guardar las estadisticas.");
        }
    }

    static int indiceReino(Reino r) {
        for (int i = 1; i < REINOS.length; i++) {
            if (REINOS[i].equals(r.getNombre())) return i - 1;
        }
        return 0;
    }

    static void registrarBatalla(Ejercito a, Ejercito d, Ejercito ganador, String modo) {
        escribirHistorial("Batalla " + modo + ": " + a.getNombre() + " (" + a.getReino().getNombre() + ") vs "
                + d.getNombre() + " (" + d.getReino().getNombre() + "). Gana " + ganador.getNombre()
                + " de " + ganador.getReino().getNombre());
        int[] datos = leerEstadisticas();
        datos[1]++;
        datos[2 + 2 * indiceReino(ganador.getReino())]++;
        guardarEstadisticas(datos);
    }

    static void registrarFinPartida(Reino ganador, String jugador) {
        escribirHistorial("FIN DE PARTIDA: gana " + ganador.getNombre() + " (" + jugador + ")");
        int[] datos = leerEstadisticas();
        datos[0]++;
        datos[3 + 2 * indiceReino(ganador)]++;
        guardarEstadisticas(datos);
    }

    void verHistorial() {
        String texto = leerHistorial();
        if (texto.isEmpty()) texto = "Todavia no hay batallas registradas.";
        JTextArea historial = new JTextArea(texto, 15, 70);
        historial.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(historial), "Historial de batallas", JOptionPane.PLAIN_MESSAGE);
    }

    void verEstadisticas() {
        int[] datos = leerEstadisticas();
        StringBuilder sb = new StringBuilder();
        sb.append("Partidas terminadas: ").append(datos[0]).append("\n");
        sb.append("Batallas jugadas: ").append(datos[1]).append("\n\n");
        for (int i = 1; i < REINOS.length; i++) {
            sb.append(REINOS[i]).append(": ").append(datos[2 * i]).append(" batallas ganadas, ")
              .append(datos[2 * i + 1]).append(" partidas ganadas\n");
        }
        JOptionPane.showMessageDialog(this, sb.toString(), "Estadisticas", JOptionPane.INFORMATION_MESSAGE);
    }

    void guardarPartida() {
        if (!jugando) {
            JOptionPane.showMessageDialog(this, "No hay una partida en curso para guardar.");
            return;
        }
        try (ObjectOutputStream salida = new ObjectOutputStream(new FileOutputStream(ARCHIVO_OBJETOS))) {
            salida.writeObject(reinos);
            salida.writeObject(jugadores);
            salida.writeInt(turno);
            salida.writeBoolean(tactica);
            if (tactica) {
                salida.writeInt(turnoT);
                salida.writeObject(batalla);
                salida.writeObject(pos);
            }
            JOptionPane.showMessageDialog(this, "Partida guardada en " + ARCHIVO_OBJETOS);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "No se pudo guardar la partida.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @SuppressWarnings("unchecked")
    void cargarPartida() {
        try (ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(ARCHIVO_OBJETOS))) {
            reinos = (Reino[]) entrada.readObject();
            jugadores = (String[]) entrada.readObject();
            turno = entrada.readInt();
            tactica = entrada.readBoolean();
            pos.clear();
            if (tactica) {
                turnoT = entrada.readInt();
                batalla = (Ejercito[]) entrada.readObject();
                pos = (ArrayList<Posicion>) entrada.readObject();
            }
        } catch (FileNotFoundException e) {
            JOptionPane.showMessageDialog(this, "No existe una partida guardada.");
            return;
        } catch (IOException | ClassNotFoundException e) {
            JOptionPane.showMessageDialog(this, "No se pudo cargar la partida.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        seleccionado = null;
        sel = null;
        pendiente = null;
        jugando = true;
        txtJ1.setText(jugadores[0]);
        txtJ2.setText(jugadores[1]);
        area.setText("");
        System.out.println("Partida cargada.");
        dibujar();
    }

    // ---------------- dibujo

    void dibujar() {
        for (int f = 0; f < N; f++) {
            for (int c = 0; c < N; c++) {
                JButton b = mapa[f][c];
                Ejercito e = ejercitoEn(f, c);
                if (e == null) {
                    b.setText("");
                    b.setBackground(VACIO);
                } else {
                    b.setText(e.getCantidadSoldados() + "-" + e.calcularVidaTotal());
                    b.setToolTipText(e.getNombre() + " (" + e.getReino().getNombre() + ")");
                    pintar(b, e == seleccionado ? SELECCION : e.getReino() == reinos[0] ? AZUL : AMARILLO, e == seleccionado);
                }
                JButton t = tab[f][c];
                Posicion p = soldadoEn(f, c);
                if (p == null) {
                    t.setText("");
                    t.setBackground(VACIO);
                } else {
                    t.setText(p.getSoldado().getSigla() + p.getSoldado().getVidaActual());
                    t.setToolTipText(p.getSoldado().getNombre());
                    pintar(t, p == sel ? SELECCION : p.getEjercito().getReino() == reinos[0] ? AZUL : AMARILLO, p == sel);
                }
            }
        }
        int actual = tactica ? (batalla[turnoT].getReino() == reinos[0] ? 0 : 1) : turno;
        lblTurno.setText("Turno: " + reinos[actual].getNombre() + " (" + jugadores[actual] + ")"
                + (tactica ? " - batalla tactica" : " - mapa"));
        lblTurno.setForeground(actual == 0 ? AZUL : new Color(180, 120, 0));
    }

    void pintar(JButton b, Color fondo, boolean seleccionado) {
        b.setBackground(fondo);
        b.setForeground(fondo == AMARILLO || seleccionado ? Color.BLACK : Color.WHITE);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
        }
        SwingUtilities.invokeLater(() -> new VideoJuego().setVisible(true));
    }
}
