import java.util.Scanner;

public class main {
    static Scanner insertar = new Scanner(System.in);


    static final int MAX_LIBROS = 100;
    static final int MAX_LECTORES = 100;
    static final int MAX_PRESTAMOS = 200;
    static final int MAX_ESPERA = 3;
    static final int MAX_EJEMPLARES = 20;
    static final int MAX_LIBROS_POR_LECTOR = 3;
    static final int DIAS_PRESTAMO = 14;
    static final int MULTA_POR_DIA = 5;


    static String[] clavesLibro = new String[MAX_LIBROS];
    static String[] titulosLibro = new String[MAX_LIBROS];
    static String[] autoresLibro = new String[MAX_LIBROS];
    static int[] ejemplaresLibro = new int[MAX_LIBROS];
    static int totalLibros = 0;


    static String[][] listaEspera = new String[MAX_LIBROS][MAX_ESPERA];
    static int[] contadorEspera = new int[MAX_LIBROS];


    static String[] nombresLector = new String[MAX_LECTORES];
    static int totalLectores = 0;

    static int[] foliosPrestamo = new int[MAX_PRESTAMOS];
    static String[] lectoresPrestamo = new String[MAX_PRESTAMOS];
    static String[] clavesPrestamo = new String[MAX_PRESTAMOS];
    static int[] diasPrestados = new int[MAX_PRESTAMOS];
    static boolean[] devueltoPrestamo = new boolean[MAX_PRESTAMOS];
    static int totalPrestamos = 0;
    static int siguienteFolio = 1001;


    static int totalPrestamosHistoricos = 0;
    static int totalDevolucionesHistoricas = 0;
    static int totalMultasCobradas = 0;

    public static void main(String[] args) {
        if (comprobarInicioSesion()) {
            inicioSesionCorrecto();
            ejecutarMenuPrincipal();
        } else {
            System.err.println("Se agotaron los 3 intentos. Acceso denegado.");
        }
    }

    public static boolean comprobarInicioSesion() {
        final int INTENTOSMAX = 3;
        int intentosUser = 0;

        while (intentosUser < INTENTOSMAX) {
            System.out.print("Usuario: ");
            String nameUser = insertar.nextLine();

            System.out.print("Contraseña: ");
            int passwordUser = leerEnteroSeguro();

            if (nameUser.equalsIgnoreCase("Admin") && passwordUser == 1234) {
                return true;
            } else {
                System.out.println("\nUsuario o contraseña incorrecto\n");
                intentosUser++;
            }
        }
        return false;
    }

    public static void inicioSesionCorrecto() {
        System.out.println(
                " ___  ___  ___  _     ___   ___   _____  ___   ___    _     __  __    _    ___   ___   ___   _    \n" +
                        "| _ )|_ _|| _ )| |   |_ _| / _ \\ |_   _|| __| / __|  /_\\   |  \\/  |  /_\\  |_ _| / __| / _ \\ | |   \n" +
                        "| _ \\ | | | _ \\| |__  | | | (_) |  | |  | _| | (__  / _ \\  | |\\/| | / _ \\  | | | (__ | (_) || |__ \n" +
                        "|___/|___||___/|____||___| \\___/   |_|  |___| \\___|/_/ \\_\\ |_|  |_|/_/ \\_\\|___| \\___| \\___/ |____|"
        );
    }

    public static void mostrarMenu() {
        System.out.println(
                "\n1. Altas" +
                        "\n2. Baja" +
                        "\n3. Buscar" +
                        "\n4. Consultar" +
                        "\n5. Prestacion / Devolucion" +
                        "\n6. Salir"
        );
        System.out.print("Elige una opción: ");
    }

    public static void ejecutarMenuPrincipal() {
        boolean salir = false;

        while (!salir) {
            mostrarMenu();
            int opcion = leerEnteroSeguro();

            switch (opcion) {
                case 1:
                    menuAltas();
                    break;
                case 2:
                    bajaLibroDanado();
                    break;
                case 3:
                    buscarLibro();
                    break;
                case 4:
                    menuConsultar();
                    break;
                case 5:
                    menuPrestacion();
                    break;
                case 6:
                    salir = confirmarSalida();
                    break;
                default:
                    System.err.println("Opción no válida.");
                    break;
            }
        }
        System.out.println("Sistema cerrado.");
    }

    // ==================== 1. ALTAS ====================

    public static void menuAltas() {
        System.out.println("\n--- ALTAS ---");
        System.out.println("1. Registrar lector");
        System.out.println("2. Registrar libro");
        System.out.print("Selecciona una opción: ");
        int op = leerEnteroSeguro();

        if (op == 1) {
            registrarLector();
        } else if (op == 2) {
            registrarLibro();
        } else {
            System.err.println("Opción inválida.");
        }
    }

    public static void registrarLector() {
        if (totalLectores >= MAX_LECTORES) {
            System.err.println("Límite de lectores alcanzado.");
            return;
        }
        System.out.print("Nombre completo del lector: ");
        String nombre = insertar.nextLine().trim();

        if (nombre.isEmpty()) {
            System.err.println("El nombre no puede estar vacío.");
            return;
        }
        if (buscarIndiceLector(nombre) != -1) {
            System.err.println("Ese lector ya está registrado.");
            return;
        }

        nombresLector[totalLectores] = nombre;
        totalLectores++;
        System.out.println("Lector registrado correctamente.");
    }

    public static void registrarLibro() {
        if (totalLibros >= MAX_LIBROS) {
            System.err.println("Catálogo lleno.");
            return;
        }

        System.out.print("Clave del libro (sin repetir): ");
        String clave = insertar.nextLine().trim();

        if (clave.isEmpty()) {
            System.err.println("La clave no puede estar vacía.");
            return;
        }
        if (buscarIndiceLibroPorClave(clave) != -1) {
            System.err.println("ERROR: Ya existe un libro con esa clave. No se permiten claves repetidas.");
            return;
        }

        System.out.print("Título: ");
        String titulo = insertar.nextLine().trim();

        System.out.print("Autor: ");
        String autor = insertar.nextLine().trim();

        System.out.print("Número de ejemplares (máx. " + MAX_EJEMPLARES + "): ");
        int ejemplares = leerEnteroSeguro();

        if (ejemplares < 1 || ejemplares > MAX_EJEMPLARES) {
            System.err.println("Los ejemplares deben estar entre 1 y " + MAX_EJEMPLARES + ".");
            return;
        }

        clavesLibro[totalLibros] = clave;
        titulosLibro[totalLibros] = titulo;
        autoresLibro[totalLibros] = autor;
        ejemplaresLibro[totalLibros] = ejemplares;
        totalLibros++;

        System.out.println("Libro registrado con éxito.");
    }

    // ==================== 2. BAJA ====================

    public static void bajaLibroDanado() {
        System.out.println("\n--- BAJA DE LIBROS DAÑADOS ---");
        System.out.print("Ingresa la clave del libro: ");
        String clave = insertar.nextLine().trim();

        int idx = buscarIndiceLibroPorClave(clave);
        if (idx == -1) {
            System.err.println("No se encontró ningún libro con la clave '" + clave + "'.");
            return;
        }

        System.out.println("Libro: " + titulosLibro[idx] + " | Ejemplares disponibles: " + ejemplaresLibro[idx]);
        System.out.print("¿Cuántos ejemplares dañados deseas retirar?: ");
        int retirar = leerEnteroSeguro();

        if (retirar <= 0 || retirar > ejemplaresLibro[idx]) {
            System.err.println("Cantidad inválida.");
            return;
        }

        ejemplaresLibro[idx] -= retirar;
        System.out.println("Se retiraron " + retirar + " ejemplar(es) dañado(s). Restantes: " + ejemplaresLibro[idx]);
    }

    // ==================== 3. BUSCAR ====================

    public static void buscarLibro() {
        System.out.println("\n--- BUSCADOR DE LIBROS ---");
        System.out.println("1. Buscar por clave");
        System.out.println("2. Buscar por título");
        System.out.print("Elige criterio: ");
        int op = leerEnteroSeguro();

        if (op == 1) {
            System.out.print("Clave: ");
            String clave = insertar.nextLine().trim();
            int idx = buscarIndiceLibroPorClave(clave);
            if (idx != -1) {
                imprimirDetalleLibro(idx);
            } else {
                System.err.println("No se encontró el libro con esa clave.");
            }
        } else if (op == 2) {
            System.out.print("Título (o parte del título): ");
            String tituloBuscado = insertar.nextLine().trim().toLowerCase();
            boolean encontrado = false;

            for (int i = 0; i < totalLibros; i++) {
                if (titulosLibro[i].toLowerCase().contains(tituloBuscado)) {
                    imprimirDetalleLibro(i);
                    encontrado = true;
                }
            }
            if (!encontrado) {
                System.err.println("No se encontraron libros con ese título.");
            }
        } else {
            System.err.println("Opción inválida.");
        }
    }

    public static void imprimirDetalleLibro(int idx) {
        System.out.println("----------------------------------------");
        System.out.println("Clave      : " + clavesLibro[idx]);
        System.out.println("Título     : " + titulosLibro[idx]);
        System.out.println("Autor      : " + autoresLibro[idx]);
        System.out.println("Ejemplares : " + ejemplaresLibro[idx]);
        System.out.println("En espera  : " + contadorEspera[idx] + "/" + MAX_ESPERA);
        System.out.println("----------------------------------------");
    }

    // ==================== 4. CONSULTAR ====================

    public static void menuConsultar() {
        System.out.println("\n--- CONSULTAR ---");
        System.out.println("1. Catálogo completo de libros");
        System.out.println("2. Lectores registrados");
        System.out.println("3. Préstamos activos");
        System.out.println("4. Lista de espera por libro");
        System.out.println("5. Estadísticas");
        System.out.print("Elige una opción: ");
        int op = leerEnteroSeguro();

        switch (op) {
            case 1:
                consultarCatalogo();
                break;
            case 2:
                consultarLectores();
                break;
            case 3:
                consultarPrestamosActivos();
                break;
            case 4:
                consultarListaEspera();
                break;
            case 5:
                mostrarEstadisticas();
                break;
            default:
                System.err.println("Opción inválida.");
                break;
        }
    }

    public static void consultarCatalogo() {
        if (totalLibros == 0) {
            System.out.println("No hay libros registrados.");
            return;
        }
        System.out.println("\n=== CATÁLOGO DE LIBROS ===");
        for (int i = 0; i < totalLibros; i++) {
            imprimirDetalleLibro(i);
        }
    }

    public static void consultarLectores() {
        if (totalLectores == 0) {
            System.out.println("No hay lectores registrados.");
            return;
        }
        System.out.println("\n=== LECTORES REGISTRADOS ===");
        for (int i = 0; i < totalLectores; i++) {
            int activos = contarLibrosActivosLector(nombresLector[i]);
            System.out.println((i + 1) + ". " + nombresLector[i] + " (Libros prestados: " + activos + "/" + MAX_LIBROS_POR_LECTOR + ")");
        }
    }

    public static void consultarPrestamosActivos() {
        boolean hayActivos = false;
        System.out.println("\n=== PRÉSTAMOS ACTIVOS ===");
        for (int i = 0; i < totalPrestamos; i++) {
            if (!devueltoPrestamo[i]) {
                int idxLibro = buscarIndiceLibroPorClave(clavesPrestamo[i]);
                String titulo = (idxLibro != -1) ? titulosLibro[idxLibro] : "Desconocido";
                System.out.println("Folio: " + foliosPrestamo[i] +
                        " | Lector: " + lectoresPrestamo[i] +
                        " | Libro: " + titulo + " (" + clavesPrestamo[i] + ")" +
                        " | Plazo: " + DIAS_PRESTAMO + " días");
                hayActivos = true;
            }
        }
        if (!hayActivos) {
            System.out.println("No hay préstamos activos.");
        }
    }

    public static void consultarListaEspera() {
        System.out.print("Ingresa la clave del libro: ");
        String clave = insertar.nextLine().trim();
        int idx = buscarIndiceLibroPorClave(clave);

        if (idx == -1) {
            System.err.println("Libro no encontrado.");
            return;
        }

        System.out.println("Lista de espera para '" + titulosLibro[idx] + "' (" + contadorEspera[idx] + "/" + MAX_ESPERA + "):");
        if (contadorEspera[idx] == 0) {
            System.out.println("  (Vacía)");
        } else {
            for (int i = 0; i < contadorEspera[idx]; i++) {
                System.out.println("  " + (i + 1) + ". " + listaEspera[idx][i]);
            }
        }
    }

    public static void mostrarEstadisticas() {
        System.out.println("\n=== ESTADÍSTICAS ===");
        System.out.println("Total de libros en catálogo : " + totalLibros);
        System.out.println("Total de lectores           : " + totalLectores);
        System.out.println("Préstamos realizados (hist.) : " + totalPrestamosHistoricos);
        System.out.println("Devoluciones realizadas     : " + totalDevolucionesHistoricas);
        System.out.println("Total en multas cobradas    : $" + totalMultasCobradas + " MXN");
    }

    // ==================== 5. PRESTACIÓN Y DEVOLUCIÓN ====================

    public static void menuPrestacion() {
        System.out.println("\n--- PRESTACIÓN Y DEVOLUCIÓN ---");
        System.out.println("1. Prestar libro a lector");
        System.out.println("2. Recibir devolución de libro");
        System.out.print("Elige una opción: ");
        int op = leerEnteroSeguro();

        if (op == 1) {
            prestarLibro();
        } else if (op == 2) {
            recibirDevolucion();
        } else {
            System.err.println("Opción inválida.");
        }
    }

    public static void prestarLibro() {
        if (totalPrestamos >= MAX_PRESTAMOS) {
            System.err.println("Límite de registros de préstamo alcanzado.");
            return;
        }

        System.out.print("Nombre del lector: ");
        String lector = insertar.nextLine().trim();
        if (buscarIndiceLector(lector) == -1) {
            System.err.println("El lector no está registrado. Regístralo primero en Altas.");
            return;
        }

        int librosActivos = contarLibrosActivosLector(lector);
        if (librosActivos >= MAX_LIBROS_POR_LECTOR) {
            System.err.println("El lector ya tiene el máximo de " + MAX_LIBROS_POR_LECTOR + " libros prestados.");
            return;
        }

        System.out.print("Clave del libro a prestar: ");
        String clave = insertar.nextLine().trim();
        int idxLibro = buscarIndiceLibroPorClave(clave);
        if (idxLibro == -1) {
            System.err.println("No existe un libro con esa clave.");
            return;
        }

        // Si no hay ejemplares, pasa a lista de espera (máx 3 por libro)
        if (ejemplaresLibro[idxLibro] <= 0) {
            System.out.println("No hay ejemplares disponibles de '" + titulosLibro[idxLibro] + "'.");
            agregarAListaEspera(idxLibro, lector);
            return;
        }

        // Sí hay ejemplares se presta y genera folio
        ejemplaresLibro[idxLibro]--;
        int folio = siguienteFolio++;

        foliosPrestamo[totalPrestamos] = folio;
        lectoresPrestamo[totalPrestamos] = lector;
        clavesPrestamo[totalPrestamos] = clave;
        diasPrestados[totalPrestamos] = 0;
        devueltoPrestamo[totalPrestamos] = false;
        totalPrestamos++;
        totalPrestamosHistoricos++;

        System.out.println("\n=== PRÉSTAMO REALIZADO ===");
        System.out.println("Número de folio : " + folio);
        System.out.println("Lector          : " + lector);
        System.out.println("Libro           : " + titulosLibro[idxLibro] + " (" + clave + ")");
        System.out.println("Plazo           : " + DIAS_PRESTAMO + " días");
        System.out.println("Ejemplares rest.: " + ejemplaresLibro[idxLibro]);
    }

    public static void agregarAListaEspera(int idxLibro, String lector) {
        if (contadorEspera[idxLibro] >= MAX_ESPERA) {
            System.err.println("La lista de espera para este libro ya está llena (máx. " + MAX_ESPERA + " personas).");
            return;
        }
        listaEspera[idxLibro][contadorEspera[idxLibro]] = lector;
        contadorEspera[idxLibro]++;
        System.out.println(lector + " agregado a la lista de espera (posición " + contadorEspera[idxLibro] + "/" + MAX_ESPERA + ").");
    }

    public static void recibirDevolucion() {
        System.out.print("Ingresa el número de folio del préstamo: ");
        int folio = leerEnteroSeguro();

        int idxPrestamo = buscarIndicePrestamoPorFolio(folio);
        if (idxPrestamo == -1) {
            System.err.println("No se encontró ningún préstamo con el folio " + folio + ".");
            return;
        }
        if (devueltoPrestamo[idxPrestamo]) {
            System.err.println("Ese préstamo ya fue devuelto anteriormente.");
            return;
        }

        System.out.print("Ingresa los días que tuvo el libro: ");
        int diasReales = leerEnteroSeguro();
        if (diasReales < 0) {
            System.err.println("Los días no pueden ser negativos.");
            return;
        }

        int diasRetraso = Math.max(0, diasReales - DIAS_PRESTAMO);
        int multa = diasRetraso * MULTA_POR_DIA;

        diasPrestados[idxPrestamo] = diasReales;
        devueltoPrestamo[idxPrestamo] = true;
        totalDevolucionesHistoricas++;
        totalMultasCobradas += multa;

        int idxLibro = buscarIndiceLibroPorClave(clavesPrestamo[idxPrestamo]);
        if (idxLibro != -1) {
            ejemplaresLibro[idxLibro]++;
        }

        imprimirComprobanteDevolucion(idxPrestamo, idxLibro, diasReales, diasRetraso, multa);
    }

    public static void imprimirComprobanteDevolucion(int idxPrestamo, int idxLibro, int diasReales, int diasRetraso, int multa) {
        String titulo = (idxLibro != -1) ? titulosLibro[idxLibro] : "N/A";
        String autor = (idxLibro != -1) ? autoresLibro[idxLibro] : "N/A";

        System.out.println("\n================ COMPROBANTE DE DEVOLUCIÓN ================");
        System.out.println("Folio           : " + foliosPrestamo[idxPrestamo]);
        System.out.println("Lector          : " + lectoresPrestamo[idxPrestamo]);
        System.out.println("Datos del libro : Clave [" + clavesPrestamo[idxPrestamo] + "] | Título: " + titulo + " | Autor: " + autor);
        System.out.println("Días permitidos : " + DIAS_PRESTAMO);
        System.out.println("Días que lo tubo: " + diasReales);
        System.out.println("Días de retraso : " + diasRetraso);
        System.out.println("Multa a cobrar  : $" + multa + " MXN ($" + MULTA_POR_DIA + " por día de retraso)");
        System.out.println("============================================================");
    }

    // ==================== SALIDA Y UTILIDADES ====================

    public static boolean confirmarSalida() {
        System.out.print("¿Estás seguro de salir? (si/no): ");
        String resp = insertar.nextLine().trim();
        return resp.equalsIgnoreCase("s") || resp.equalsIgnoreCase("si") || resp.equalsIgnoreCase("sí");
    }

    public static int leerEnteroSeguro() {
        while (!insertar.hasNextInt()) {
            System.err.print("Ingresa un número válido: ");
            insertar.nextLine();
        }
        int valor = insertar.nextInt();
        insertar.nextLine();
        return valor;
    }

    public static int buscarIndiceLibroPorClave(String clave) {
        for (int i = 0; i < totalLibros; i++) {
            if (clavesLibro[i].equalsIgnoreCase(clave)) {
                return i;
            }
        }
        return -1;
    }

    public static int buscarIndiceLector(String nombre) {
        for (int i = 0; i < totalLectores; i++) {
            if (nombresLector[i].equalsIgnoreCase(nombre)) {
                return i;
            }
        }
        return -1;
    }

    public static int buscarIndicePrestamoPorFolio(int folio) {
        for (int i = 0; i < totalPrestamos; i++) {
            if (foliosPrestamo[i] == folio) {
                return i;
            }
        }
        return -1;
    }

    public static int contarLibrosActivosLector(String lector) {
        int contador = 0;
        for (int i = 0; i < totalPrestamos; i++) {
            if (!devueltoPrestamo[i] && lectoresPrestamo[i].equalsIgnoreCase(lector)) {
                contador++;
            }
        }
        return contador;
    }
}