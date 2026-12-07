package com.streamflix.data;

import com.streamflix.model.Genre;
import com.streamflix.model.Movie;
import com.streamflix.model.Rating;
import com.streamflix.model.User;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Genera un dataset ficticio y reproducible (misma semilla = mismos datos).
 * Patrones incrustados a propósito para que la IA tenga algo que descubrir:
 *  - Cada usuario tiene 2 géneros favoritos influidos por su grupo de edad.
 *  - Los usuarios ven y puntúan más lo que coincide con sus favoritos.
 *  - El score sube si la película coincide con sus gustos y, levemente, con su popularidad.
 *  - Mejor score => mayor porcentaje de la película visto.
 */
public class DataGenerator {

    private static final int NUM_USERS = 60;

    private static final String[] NAMES = {
        "Ana", "Luis", "Carla", "Diego", "Sofía", "Mateo", "Valeria", "Jorge", "Camila", "Andrés",
        "Lucía", "Renzo", "Daniela", "Marco", "Fiorella", "Kevin", "Paola", "Bruno", "Rosa", "Hugo"
    };
    private static final String[] COUNTRIES = {"Perú", "Chile", "Colombia", "México", "Argentina"};

    private static final Genre[] POOL_JOVEN = {Genre.ACCION, Genre.CIENCIA_FICCION, Genre.ANIMACION, Genre.TERROR, Genre.COMEDIA};
    private static final Genre[] POOL_ADULTO = {Genre.COMEDIA, Genre.DRAMA, Genre.ACCION, Genre.ROMANCE, Genre.CIENCIA_FICCION};
    private static final Genre[] POOL_MADURO = {Genre.DRAMA, Genre.DOCUMENTAL, Genre.ROMANCE, Genre.COMEDIA};

    private final Random rnd;

    public DataGenerator(long seed) {
        this.rnd = new Random(seed);
    }

    public Dataset generate() {
        List<Movie> movies = buildMovies();
        List<User> users = new ArrayList<>();
        List<Rating> ratings = new ArrayList<>();
        for (int i = 1; i <= NUM_USERS; i++) {
            User u = buildUser(i);
            users.add(u);
            ratings.addAll(buildRatings(u, movies, pickFavorites(u.getAge())));
        }
        return new Dataset(movies, users, ratings);
    }

    // ---------- Películas (catálogo fijo de 40 títulos ficticios) ----------

    private List<Movie> buildMovies() {
        List<Movie> list = new ArrayList<>();
        int[] id = {1};
        add(list, id, "Código Rojo", 2021, 118, 0.93, Genre.ACCION);
        add(list, id, "Velocidad Final", 2023, 109, 0.88, Genre.ACCION);
        add(list, id, "Operación Cóndor", 2018, 125, 0.75, Genre.ACCION, Genre.DRAMA);
        add(list, id, "Fuerza Mayor", 2020, 112, 0.70, Genre.ACCION);
        add(list, id, "El Último Disparo", 2016, 101, 0.52, Genre.ACCION);
        add(list, id, "Risas en Lima", 2022, 95, 0.84, Genre.COMEDIA);
        add(list, id, "Mi Jefe es un Alien", 2019, 99, 0.67, Genre.COMEDIA, Genre.CIENCIA_FICCION);
        add(list, id, "Boda Desastrosa", 2017, 102, 0.58, Genre.COMEDIA, Genre.ROMANCE);
        add(list, id, "Vecinos Imposibles", 2021, 93, 0.61, Genre.COMEDIA);
        add(list, id, "Domingo de Locos", 2015, 90, 0.40, Genre.COMEDIA);
        add(list, id, "Raíces", 2020, 136, 0.78, Genre.DRAMA);
        add(list, id, "La Última Carta", 2018, 128, 0.72, Genre.DRAMA, Genre.ROMANCE);
        add(list, id, "Silencio de Familia", 2022, 140, 0.66, Genre.DRAMA);
        add(list, id, "Cenizas", 2014, 122, 0.45, Genre.DRAMA);
        add(list, id, "El Juicio", 2023, 134, 0.81, Genre.DRAMA);
        add(list, id, "Noche Eterna", 2019, 105, 0.82, Genre.TERROR, Genre.DRAMA);
        add(list, id, "La Casa del Lago", 2021, 98, 0.74, Genre.TERROR);
        add(list, id, "Susurros", 2017, 92, 0.55, Genre.TERROR);
        add(list, id, "El Sótano", 2022, 96, 0.69, Genre.TERROR, Genre.CIENCIA_FICCION);
        add(list, id, "Pesadilla 13", 2015, 88, 0.38, Genre.TERROR);
        add(list, id, "Galaxia Perdida", 2022, 130, 0.91, Genre.CIENCIA_FICCION, Genre.ACCION);
        add(list, id, "Horizonte Cero", 2020, 138, 0.80, Genre.CIENCIA_FICCION);
        add(list, id, "Memoria Sintética", 2019, 124, 0.64, Genre.CIENCIA_FICCION, Genre.DRAMA);
        add(list, id, "Planeta Gris", 2016, 115, 0.50, Genre.CIENCIA_FICCION);
        add(list, id, "Viaje al Núcleo", 2023, 127, 0.77, Genre.CIENCIA_FICCION, Genre.ACCION);
        add(list, id, "Amor en Cusco", 2021, 107, 0.76, Genre.ROMANCE);
        add(list, id, "Cartas a Marina", 2019, 111, 0.63, Genre.ROMANCE, Genre.DRAMA);
        add(list, id, "Verano Eterno", 2018, 103, 0.57, Genre.ROMANCE, Genre.COMEDIA);
        add(list, id, "Corazón de Invierno", 2016, 116, 0.46, Genre.ROMANCE);
        add(list, id, "Dos Destinos", 2023, 119, 0.71, Genre.ROMANCE, Genre.DRAMA);
        add(list, id, "Aventuras de Pichi", 2022, 87, 0.90, Genre.ANIMACION);
        add(list, id, "El Bosque Mágico", 2020, 92, 0.79, Genre.ANIMACION, Genre.COMEDIA);
        add(list, id, "Robo-Amigos", 2018, 94, 0.68, Genre.ANIMACION, Genre.CIENCIA_FICCION);
        add(list, id, "Luna y el Dragón", 2021, 89, 0.73, Genre.ANIMACION);
        add(list, id, "Los Piratas del Patio", 2015, 84, 0.42, Genre.ANIMACION);
        add(list, id, "Océanos Profundos", 2021, 98, 0.65, Genre.DOCUMENTAL);
        add(list, id, "Imperio Inca: La Verdad", 2019, 110, 0.60, Genre.DOCUMENTAL);
        add(list, id, "Selva Viva", 2022, 104, 0.54, Genre.DOCUMENTAL);
        add(list, id, "Código Genético", 2020, 96, 0.48, Genre.DOCUMENTAL, Genre.CIENCIA_FICCION);
        add(list, id, "Voces del Pasado", 2017, 100, 0.35, Genre.DOCUMENTAL, Genre.DRAMA);
        return list;
    }

    private void add(List<Movie> list, int[] id, String title, int year, int minutes,
                     double popularity, Genre... genres) {
        list.add(new Movie(id[0]++, title, Arrays.asList(genres), year, minutes, popularity));
    }

    // ---------- Usuarios ----------

    private User buildUser(int id) {
        int idx = id - 1;
        String name = NAMES[idx % NAMES.length] + (idx >= NAMES.length ? " " + (idx / NAMES.length + 1) : "");
        int age = 16 + rnd.nextInt(45); // 16 - 60
        String country = COUNTRIES[rnd.nextInt(COUNTRIES.length)];
        return new User(id, name, age, country);
    }

    private Set<Genre> pickFavorites(int age) {
        Genre[] pool = age < 25 ? POOL_JOVEN : (age < 40 ? POOL_ADULTO : POOL_MADURO);
        Genre[] all = Genre.values();
        Set<Genre> favs = EnumSet.noneOf(Genre.class);
        while (favs.size() < 2) {
            favs.add(rnd.nextDouble() < 0.75 ? pool[rnd.nextInt(pool.length)] : all[rnd.nextInt(all.length)]);
        }
        return favs;
    }

    // ---------- Ratings ----------

    private List<Rating> buildRatings(User user, List<Movie> movies, Set<Genre> favs) {
        int target = 15 + rnd.nextInt(11); // 15 - 25 películas vistas por usuario
        Set<Integer> seen = new HashSet<>();
        List<Rating> result = new ArrayList<>();
        List<Movie> shuffled = new ArrayList<>(movies);

        while (result.size() < target) {
            Collections.shuffle(shuffled, rnd);
            for (Movie m : shuffled) {
                if (result.size() >= target) break;
                if (seen.contains(m.getId())) continue;
                double watchProb = matches(m, favs) ? 0.75 : 0.25;
                if (rnd.nextDouble() < watchProb) {
                    seen.add(m.getId());
                    result.add(buildRating(user, m, favs));
                }
            }
        }
        return result;
    }

    private Rating buildRating(User user, Movie m, Set<Genre> favs) {
        double raw = 2.6 + (matches(m, favs) ? 1.4 : 0.0) + 0.6 * m.getPopularity() + rnd.nextGaussian() * 0.5;
        double score = Math.round(Math.max(1.0, Math.min(5.0, raw)) * 2) / 2.0; // pasos de 0.5
        double fraction = 0.2 + (score - 1.0) / 4.0 * 0.8 + rnd.nextGaussian() * 0.05;
        fraction = Math.max(0.05, Math.min(1.0, fraction));
        int watched = (int) Math.round(m.getDurationMinutes() * fraction);
        return new Rating(user.getId(), m.getId(), score, watched);
    }

    private boolean matches(Movie m, Set<Genre> favs) {
        for (Genre g : m.getGenres()) {
            if (favs.contains(g)) return true;
        }
        return false;
    }
}
