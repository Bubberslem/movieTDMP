package services;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import dtos.MovieDTO;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

public class MovieServices {

    String apiKey = System.getenv("api_key");

    public MovieDTO getMovieById(String id) {
        MovieDTO movieDTO = null;
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());


        HttpClient httpClient = HttpClient.newHttpClient();


        try {
            // Create a request
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(new URI("https://api.themoviedb.org/3/movie/" + id + "?api_key=" + apiKey))
                    .GET()
                    .build();

            // Send request (get movie data)
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            // Check if the request went well
            if (response.statusCode() == 200) {
                String json = response.body();
                movieDTO = objectMapper.readValue(json, MovieDTO.class);
                // Print out JSON result
                //System.out.println(json);
            } else {
                System.out.println("Fejl ved læsning af Movie-API");
                System.out.println("Fejl: " + response.statusCode());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return movieDTO;
    }

    public List<MovieDTO> getMovieByRating(double min, double max) {
        List<MovieDTO> movies = new ArrayList<>();
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        HttpClient httpClient = HttpClient.newHttpClient();

        try {
            String url = "https://api.themoviedb.org/3/discover/movie?api_key="
                    + apiKey
                    + "&include_adult=false&include_video=false&language=en-US&page=1&sort_by=vote_count.desc"
                    + "&vote_average.gte=" + min
                    + "&vote_average.lte=" + max
                    + "&vote_count.gte=50";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(new URI(url))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                String json = response.body();

                // 👇 Extract "results" array
                JsonNode root = objectMapper.readTree(json);
                JsonNode results = root.get("results");
                if (results != null && results.isArray()) {
                    movies = objectMapper.readValue(
                            results.toString(),
                            objectMapper.getTypeFactory().constructCollectionType(List.class, MovieDTO.class)
                    );
                }
            } else {
                System.out.println("Fejl ved læsning af Movie-API");
                System.out.println("Fejl: " + response.statusCode());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return movies;
    }

}
