package service;




import dto.CasterResponse;
import dto.MovieDetailResponse;
import dto.MovieResponse;
import model.Genre;

import java.util.List;

public interface MovieService {
    MovieResponse getMoviesByTitleFromServer(Integer page,String title);

    MovieDetailResponse getMovieDetailsByTitleFromServer(String movieId);

    MovieResponse getPopularMovies(Integer page);

    List<Genre> getGenres();

    MovieResponse getMoviesByGenre(Integer page, String genreId);

    CasterResponse getMovieCaster(String movieId);
}