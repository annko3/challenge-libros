package com.alura.literatura.principal;

import com.alura.literatura.model.Datos;
import com.alura.literatura.model.DatosAutor;
import com.alura.literatura.model.DatosLibros;
import com.alura.literatura.service.ConsumoAPI;
import com.alura.literatura.service.ConvierteDatos;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import java.util.stream.Collectors;

public class Principal {
    private static final String URL_BASE = "https://gutendex.com/books/";
    private ConsumoAPI consumoAPI = new ConsumoAPI();
    private ConvierteDatos conversor = new ConvierteDatos();
    private Scanner teclado = new Scanner(System.in);

    private String obtenerNombreIdioma(String codigoIdioma) {
        Map<String, String> idiomas = new HashMap<>();
        idiomas.put("es", "español");
        idiomas.put("en", "inglés");
        idiomas.put("fr", "francés");
        idiomas.put("de", "alemán");
        idiomas.put("pt", "portugués");
        idiomas.put("it", "italiano");
        idiomas.put("el", "griego");
        idiomas.put("ru", "ruso");
        idiomas.put("ja", "japonés");
        idiomas.put("zh", "chino");
        idiomas.put("ar", "árabe");
        idiomas.put("la", "latín");
        idiomas.put("he", "hebreo");

        return idiomas.getOrDefault(codigoIdioma, codigoIdioma);
    }


    public void muestraElMenu() {
        int opcion;

        var json = consumoAPI.obtenerDatos(URL_BASE);
        System.out.println(json);
        var datos = conversor.obtenerDatos(json, Datos.class);
//        System.out.println(datos);

        do {
            System.out.println("""
                     -----------------------------------------------
                     ------- Menu -------\n
                    1) Buscar libro por titulo\s
                    2) Lista de libros registrados\s
                    3) Lista de autores registrados\s
                    4) Lista de autores vivos en un determinado año\s
                    5) Lista de libros por idioma\s
                    0) Salir\n
                    Seleciona una opcion: 
                    """
            );
            opcion = teclado.nextInt();
//            teclado.nextLine();

            switch (opcion) {
                case 1:
                    System.out.println("""
                            -----------------------------------------------
                            Escriba el nombre del libro que deseas buscar:
                            """);
                    var tituloLibro = teclado.nextLine();
                    json = consumoAPI.obtenerDatos(URL_BASE + "?search=" + tituloLibro.replace(" ", "+"));
                    var datosBusqueda = conversor.obtenerDatos(json, Datos.class);

                    Optional<DatosLibros> libroBuscado = datosBusqueda.resultados().stream()
                            .filter(l -> l.titulo().toUpperCase().contains(tituloLibro.toUpperCase()))
                            .findFirst();
                    if (libroBuscado.isPresent()) {
                        System.out.println("Libro Encontrado ");
                        System.out.println(libroBuscado.get());
                    } else {
                        System.out.println("Libro no encontrado");
                    }
                    System.out.println("-----------------------------------------------");
                    break;
                case 2:
                    System.out.println("""
                            -----------------------------------------------
                            Lista de libros registrados\n
                            """);
                    datos.resultados().stream()
                            .forEach(l -> System.out.println(l));
                    System.out.println("-----------------------------------------------");
                    break;
                case 3:
                    System.out.println("""
                            -----------------------------------------------
                            Lista de autores registrados\n
                            """);
                    Map<DatosAutor, List<String>> autoresConLibros = new HashMap<>();

                    datos.resultados().forEach(libro -> {
                        libro.autor().forEach(autor -> {
                            autoresConLibros.computeIfAbsent(autor, k -> new ArrayList<>()).add(libro.titulo());
                        });
                    });
                    autoresConLibros.forEach((autor, libros) -> {
                        System.out.println(autor);
                        System.out.println("Libros:");
                        libros.forEach(libro -> System.out.println("  - " + libro));
                        System.out.println("-----------------------------------------------");
                    });
                    System.out.println("-----------------------------------------------");
                    break;
                case 4:
                    System.out.println("""
                            -----------------------------------------------
                            Escribe el año para ver la lista de autores vivos\n
                            """);
                    int year = teclado.nextInt();
                    teclado.nextLine();
                    System.out.println("-----------------------------------------------");
                    System.out.println("Lista de autores vivos en " + year);

                    List<DatosAutor> autoresVivos = datos.resultados().stream()
                            .flatMap(libro -> libro.autor().stream())
                            .filter(autor -> {
                                try {
                                    int nacimiento = autor.fechaDeNacimiento() != null && !autor.fechaDeNacimiento().equals("null") ?
                                            Integer.parseInt(autor.fechaDeNacimiento()) : 0;
                                    int fallecimiento = autor.fechaDeFallecimiento() != null && !autor.fechaDeFallecimiento().equals("null") ?
                                            Integer.parseInt(autor.fechaDeFallecimiento()) : 0;

                                    boolean nacioAntes = nacimiento <= year;
                                    boolean murioDespues = fallecimiento == 0 || fallecimiento >= year;
                                    return nacioAntes && murioDespues;
                                } catch (NumberFormatException e) {
                                    return false;
                                }
                            })
                            .distinct()
                            .collect(Collectors.toList());

                    if (autoresVivos.isEmpty()) {
                        System.out.println("No se encontraron autores vivos en el año " + year);
                    } else {
                        autoresVivos.forEach(autor -> {
                            System.out.println("\n• " + autor.nombre() +
                                    " (" + (autor.fechaDeNacimiento() != null ? autor.fechaDeNacimiento() : "?") +
                                    " - " + (autor.fechaDeFallecimiento() != null ? autor.fechaDeFallecimiento() : "Presente") + ")");

                            System.out.println("  Libros:");
                            datos.resultados().stream()
                                    .filter(libro -> libro.autor().contains(autor))
                                    .forEach(libro -> System.out.println("    - " + libro.titulo() +
                                            " (" + String.format("%,.0f", libro.numeroDeDescargas()) + " descargas)"));
                        });
                        System.out.println("\nTotal de autores vivos en " + year + ": " + autoresVivos.size());
                    }


                    System.out.println("-----------------------------------------------");
                case 5:
                    System.out.println("""
                            -----------------------------------------------
                            Lista de libros por idioma\
                            Idiomas disponibles:\s
                                - es (español)    - en (inglés)     - fr (francés)
                                - de (alemán)     - pt (portugués)   - it (italiano)
                                - el (griego)     - ru (ruso)        - ja (japonés)
                            """);
                    System.out.println("Escribe el código del idioma (ej: es, en, fr):");
                    String idioma = teclado.nextLine().toLowerCase().trim();
                    teclado.nextLine();

                    System.out.println("-----------------------------------------------");
                    List<DatosLibros> librosIdiomas = datos.resultados().stream()
                            .filter(l -> l.idiomas() != null && !l.idiomas().isEmpty() &&
                                    l.idiomas().contains(idioma))
                            .collect(Collectors.toList());

                    if (librosIdiomas.isEmpty()) {
                        System.out.println("No se encontraron libros en el idioma '" + idioma + "'");
                        System.out.println("¿Quizás quisiste decir alguno de estos?");

                        datos.resultados().stream()
                                .flatMap(l -> l.idiomas().stream())
                                .distinct()
                                .sorted()
                                .limit(10)
                                .forEach(codigo -> System.out.println("  - " + codigo + " (" + obtenerNombreIdioma(codigo) + ")"));
                    } else {
                        System.out.println("Libros disponibles en " + obtenerNombreIdioma(idioma) + ":");
                        System.out.println("===============================================");

                        librosIdiomas.forEach(libro -> {
                            System.out.println("• " + libro.titulo());
                            System.out.println("  Autor(es): " +
                                    libro.autor().stream()
                                            .map(DatosAutor::nombre)
                                            .collect(Collectors.joining(", ")));
                            System.out.println("  Descargas: " + String.format("%,.0f", libro.numeroDeDescargas()));

                            if (libro.idiomas().size() > 1) {
                                System.out.println("  También disponible en: " +
                                        libro.idiomas().stream()
                                                .filter(lang -> !lang.equals(idioma))
                                                .map(this::obtenerNombreIdioma)
                                                .collect(Collectors.joining(", ")));
                            }

                            System.out.println("ESTADÍSTICAS:");
                            System.out.println("• Total de libros: " + librosIdiomas.size());
                        });
                    }
                    System.out.println("-----------------------------------------------");
                    break;

                case 0:
                    System.out.println("""
                            -----------------------------------------------
                            Saliendo del programa...:
                            """);
                    System.out.println("-----------------------------------------------");
                    break;
                default:
                    System.out.println("Opción no válida. Intente de nuevo.");
                    break;

            }
        }while (opcion != 0) ;
        teclado.close();

    }
}