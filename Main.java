import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Catalogo catalogo = new Catalogo("data/catalogo.json");
        catalogo.cargar(); // carga si existe, o crea con ejemplo

        Scanner sc = new Scanner(System.in);
        int opcion = -1;

        while (opcion != 0) {
            System.out.println("========================================");
            System.out.println("Elija la opción a través de su número:");
            System.out.println("1 - buscar libro por título");
            System.out.println("2 - listar libros registrados");
            System.out.println("3 - listar autores registrados");
            System.out.println("4 - listar autores vivos en un determinado año");
            System.out.println("5 - listar libros por idioma");
            System.out.println("0 - salir");
            System.out.print("> ");
            String line = sc.nextLine().trim();
            try { opcion = Integer.parseInt(line); } catch (Exception e) { opcion = -1; }

            switch (opcion) {
                case 1:
                    System.out.print("Ingrese parte del título a buscar: ");
                    String q = sc.nextLine();
                    catalogo.buscarLibroPorTitulo(q);
                    break;
                case 2:
                    catalogo.listarLibros();
                    break;
                case 3:
                    catalogo.listarAutores();
                    break;
                case 4:
                    System.out.print("Año: ");
                    try {
                        int anio = Integer.parseInt(sc.nextLine().trim());
                        catalogo.listarAutoresVivosEn(anio);
                    } catch (Exception e) {
                        System.out.println("Año inválido.");
                    }
                    break;
                case 5:
                    System.out.print("Código de idioma (es, en, pt, fr, etc.): ");
                    String idioma = sc.nextLine().trim().toLowerCase();
                    catalogo.listarLibrosPorIdioma(idioma);
                    break;
                case 0:
                    catalogo.guardar();
                    System.out.println("¡Hasta luego!");
                    break;
                default:
                    System.out.println("Opción inválida.");
            }
            System.out.println();
        }

        sc.close();
    }
}