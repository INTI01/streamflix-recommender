package com.streamflix;

import com.streamflix.model.Genre;
import com.streamflix.model.Movie;
import com.streamflix.model.Rating;
import com.streamflix.model.User;

import java.util.Arrays;

public class Main {

    public static void main(String[] args) {
        Movie m1 = new Movie(1, "Noche Eterna", Arrays.asList(Genre.TERROR, Genre.DRAMA), 2019, 105, 0.82);
        Movie m2 = new Movie(2, "Galaxia Perdida", Arrays.asList(Genre.CIENCIA_FICCION, Genre.ACCION), 2022, 130, 0.91);
        User u1 = new User(1, "Ana", 28, "Perú");
        Rating r1 = new Rating(u1.getId(), m1.getId(), 4.5, 100);
        Rating r2 = new Rating(u1.getId(), m2.getId(), 3.0, 60);

        System.out.println(m1);
        System.out.println(m2);
        System.out.println(u1);
        System.out.println(r1);
        System.out.println(r2);

        try {
            new Rating(1, 1, 7.0, 10);
        } catch (IllegalArgumentException e) {
            System.out.println("Validación OK -> " + e.getMessage());
        }
    }
}
