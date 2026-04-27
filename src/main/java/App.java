import dto.MovieResponse;
import model.Genre;
import service.MovieService;
import service.MovieServiceImpl;
import utils.TableRenderer;

import java.util.List;
import java.util.Scanner;
import java.util.function.Function;

public class App {
    private static final int POPULAR_MOVIES_MAX_PAGE = 500;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        MovieService movieService = new MovieServiceImpl();

        while (true) {
            TableRenderer.displayMainMenu();
            String option = readInput(scanner, "Enter your choice").toLowerCase();

            switch (option) {
                case "1" -> searchMoviesByTitle(scanner, movieService);
                case "2" -> browsePopularMovies(scanner, movieService);
                case "3" -> browseByGenre(scanner, movieService);
                case "e" -> System.exit(0);
                default -> TableRenderer.displayMessage("Invalid Option", "Choose 1, 2, 3, or E.");
            }
        }
    }

    private static void searchMoviesByTitle(Scanner scanner, MovieService movieService) {
        TableRenderer.displayInputScreen("🔍 Search Movies by Title", "Enter a movie title to search.");
        String title = readInput(scanner, "Movie title");

        if (title.isBlank()) {
            TableRenderer.displayMessage("Missing Title", "Please enter a movie title before searching.");
            return;
        }

        browseMovieCollection(
                scanner,
                movieService,
                "🔍 Search Results",
                "Query",
                "\"" + title + "\"",
                page -> movieService.getMoviesByTitleFromServer(page, title),
                Integer.MAX_VALUE
        );
    }

    private static void browsePopularMovies(Scanner scanner, MovieService movieService) {
        TableRenderer.displayInputScreen("🔥 Popular Movies", "Browse the current popular titles.");
        browseMovieCollection(
                scanner,
                movieService,
                "🔥 Popular Movies",
                "Collection",
                "\"Popular Movies\"",
                movieService::getPopularMovies,
                POPULAR_MOVIES_MAX_PAGE
        );
    }

    private static void browseByGenre(Scanner scanner, MovieService movieService) {
        List<Genre> genres;
        try {
            genres = movieService.getGenres();
        } catch (RuntimeException e) {
            TableRenderer.displayMessage("Unable to Load Genres", fallbackMessage(e.getMessage(), "Please try again later."));
            return;
        }

        Genre selectedGenre = chooseGenre(scanner, genres);
        if (selectedGenre == null) {
            return;
        }

        String genreId = String.valueOf(selectedGenre.getId());
        browseMovieCollection(
                scanner,
                movieService,
                "🎭 Genre Results",
                "Genre",
                "\"" + selectedGenre.getName() + "\"",
                page -> movieService.getMoviesByGenre(page, genreId),
                Integer.MAX_VALUE
        );
    }

    private static Genre chooseGenre(Scanner scanner, List<Genre> genres) {
        while (true) {
            TableRenderer.displayGenreSelectionScreen(genres);
            String input = readInput(scanner, "Choose genre").toLowerCase();

            switch (input) {
                case "b" -> {
                    return null;
                }
                case "e" -> System.exit(0);
                default -> {
                    try {
                        int choice = Integer.parseInt(input);
                        if (choice < 1 || choice > genres.size()) {
                            TableRenderer.displayMessage("Invalid Genre", "Select a number between 1 and " + genres.size() + ".");
                            continue;
                        }
                        return genres.get(choice - 1);
                    } catch (NumberFormatException e) {
                        TableRenderer.displayMessage("Invalid Input", "Enter a genre number, B, or E.");
                    }
                }
            }
        }
    }

    private static void browseMovieCollection(
            Scanner scanner,
            MovieService movieService,
            String screenTitle,
            String contextLabel,
            String contextValue,
            Function<Integer, MovieResponse> pageFetcher,
            int maxPage
    ) {
        int currentPage = 1;
        boolean browsing = true;

        while (browsing) {
            try {
                MovieResponse movieResponse = pageFetcher.apply(currentPage);
                if (movieResponse == null) {
                    TableRenderer.displayMessage("No Results", "No movies are available for that page.");
                    return;
                }

                TableRenderer.displayMovieListScreen(screenTitle, contextLabel, contextValue, movieResponse);
                String action = readInput(scanner, "Choose an option").toLowerCase();

                switch (action) {
                    case "n" -> currentPage = updatePageNumber(movieResponse, currentPage + 1, maxPage);
                    case "p" -> currentPage = updatePageNumber(movieResponse, currentPage - 1, maxPage);
                    case "g" -> {
                        Integer requestedPage = promptForPageNumber(scanner, maxPage);
                        if (requestedPage != null) {
                            currentPage = updatePageNumber(movieResponse, requestedPage, maxPage);
                        }
                    }
                    case "m" -> showMovieDetails(scanner, movieService);
                    case "b" -> browsing = false;
                    case "e" -> System.exit(0);
                    default -> TableRenderer.displayMessage("Invalid Option", "Choose N, P, G, M, B, or E.");
                }
            } catch (RuntimeException e) {
                TableRenderer.displayMessage("Request Failed", fallbackMessage(e.getMessage(), "Unable to load movies."));
                browsing = false;
            }
        }
    }

    private static Integer promptForPageNumber(Scanner scanner, int maxPage) {
        String maxPageText = maxPage == Integer.MAX_VALUE ? "the available range" : "1 to " + maxPage;
        TableRenderer.displayInputScreen("📄 Go to Page", "Enter a page number from " + maxPageText + ".");
        String input = readInput(scanner, "Page number");

        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            TableRenderer.displayMessage("Invalid Page", "Please enter a valid page number.");
            return null;
        }
    }

    private static void showMovieDetails(Scanner scanner, MovieService movieService) {
        TableRenderer.displayInputScreen("🎞 Movie Details", "Enter a movie ID from the current results.");
        String movieId = readInput(scanner, "Movie ID");

        if (movieId.isBlank()) {
            TableRenderer.displayMessage("Missing Movie ID", "Please enter a movie ID.");
            return;
        }

        try {
            boolean viewingDetails = true;
            while (viewingDetails) {
                TableRenderer.displayMovieDetailScreen(
                        movieService.getMovieDetailsByTitleFromServer(movieId),
                        movieService.getMovieCaster(movieId)
                );

                String action = readInput(scanner, "Choose an option").toLowerCase();
                switch (action) {
                    case "b" -> viewingDetails = false;
                    case "e" -> System.exit(0);
                    default -> TableRenderer.displayMessage("Invalid Option", "Choose B or E.");
                }
            }
        } catch (RuntimeException e) {
            TableRenderer.displayMessage("Movie Not Found", fallbackMessage(e.getMessage(), "The movie ID is invalid."));
        }
    }

    private static int updatePageNumber(MovieResponse movieResponse, int requestedPage, int maxPage) {
        int totalPages = movieResponse != null && movieResponse.getTotal_pages() != null
                ? movieResponse.getTotal_pages()
                : 1;
        int upperBound = Math.max(1, Math.min(totalPages, maxPage));

        if (requestedPage < 1) {
            return 1;
        }
        if (requestedPage > upperBound) {
            return upperBound;
        }
        return requestedPage;
    }

    private static String readInput(Scanner scanner, String promptLabel) {
        System.out.print("  ➤ " + promptLabel + ": ");
        return scanner.nextLine().trim();
    }

    private static String fallbackMessage(String message, String fallback) {
        return message == null || message.isBlank() ? fallback : message;
    }
}
