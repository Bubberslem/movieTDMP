import dtos.MovieDTO;
import services.MovieServices;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("Movie API demo");
        MovieServices movieServices = new MovieServices();

        MovieDTO movieDTO = movieServices.getMovieById("139");
        System.out.println(movieDTO);

        List<MovieDTO> movies = movieServices.getMovieByRating(8.5, 10);
        movies.forEach(System.out::println);

    }
}
