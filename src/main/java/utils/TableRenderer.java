package utils;

import dto.CasterResponse;
import dto.MovieDetailResponse;
import dto.MovieResponse;
import model.Cast;
import model.Genre;
import model.Movie;
import model.ProductionCompany;
import org.nocrala.tools.texttablefmt.BorderStyle;
import org.nocrala.tools.texttablefmt.CellStyle;
import org.nocrala.tools.texttablefmt.ShownBorders;
import org.nocrala.tools.texttablefmt.Table;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.StringJoiner;

public class TableRenderer {
    private static final int MENU_WIDTH = 42;
    private static final int PROMPT_WIDTH = 54;
    private static final int GENRE_PANEL_WIDTH = 64;
    private static final int PANEL_WIDTH = 106;
    private static final int DETAIL_LABEL_WIDTH = 22;
    private static final int DETAIL_VALUE_WIDTH = 79;
    private static final int ID_WIDTH = 6;
    private static final int TITLE_WIDTH = 41;
    private static final int RELEASE_WIDTH = 12;
    private static final int RATING_WIDTH = 8;
    private static final int TRAILER_WIDTH = 12;
    private static final int GENRE_INDEX_WIDTH = 6;
    private static final int GENRE_NAME_WIDTH = 43;
    private static final int CAST_NAME_WIDTH = 28;
    private static final int CAST_GENDER_WIDTH = 10;
    private static final int CAST_CHARACTER_WIDTH = 50;

    private static final CellStyle CENTER = new CellStyle(CellStyle.HorizontalAlign.CENTER);
    private static final CellStyle LEFT = new CellStyle(CellStyle.HorizontalAlign.LEFT);
    private static final CellStyle LEFT_CROP = new CellStyle(CellStyle.HorizontalAlign.LEFT, CellStyle.AbbreviationStyle.DOTS);
    private static final CellStyle CENTER_CROP = new CellStyle(CellStyle.HorizontalAlign.CENTER, CellStyle.AbbreviationStyle.DOTS);

    public static void displayMainMenu() {
        System.out.println(buildStackedPanel(
                MENU_WIDTH,
                BorderStyle.UNICODE_DOUBLE_BOX,
                CENTER,
                "",
                "🎬  MovieHeal",
                "Your Movie Discovery Hub",
                "",
                "[1] 🔍  Search Movies by Title",
                "[2] 🔥  Popular Movies",
                "[3] 🎭  Browse by Genres",
                "",
                "[E] ❌  Exit",
                ""
        ));
    }

    public static void displayInputScreen(String title, String instruction) {
        System.out.println();
        System.out.println(buildStackedPanel(
                PROMPT_WIDTH,
                BorderStyle.UNICODE_DOUBLE_BOX,
                CENTER,
                title,
                "",
                instruction
        ));
    }

    public static void displayMessage(String title, String message) {
        System.out.println();
        System.out.println(buildStackedPanel(
                PROMPT_WIDTH,
                BorderStyle.UNICODE_BOX,
                CENTER,
                title,
                "",
                message
        ));
    }

    public static void displayGenreSelectionScreen(List<Genre> genres) {
        System.out.println(buildStackedPanel(
                GENRE_PANEL_WIDTH,
                BorderStyle.UNICODE_DOUBLE_BOX,
                CENTER,
                "🎭  Browse by Genres",
                "",
                "Choose a genre number to explore matching movies."
        ));
        System.out.println(buildGenreTable(genres));
        System.out.println(buildSingleLinePanel(
                GENRE_PANEL_WIDTH,
                "[number] Select Genre  |  [B] Back to Menu  |  [E] Exit"
        ));
    }

    public static void displayMovieListScreen(String screenTitle, String contextLabel, String contextValue, MovieResponse movieResponse) {
        int currentPage = movieResponse != null && movieResponse.getPage() != null ? movieResponse.getPage() : 0;
        int totalPages = movieResponse != null && movieResponse.getTotal_pages() != null ? movieResponse.getTotal_pages() : 0;
        int totalResults = movieResponse != null && movieResponse.getTotal_results() != null ? movieResponse.getTotal_results() : 0;
        String summaryLine = buildSummaryLine(
                contextLabel + ": " + contextValue,
                String.format("Page %d of %d  |  %,d total results", currentPage, totalPages, totalResults)
        );

        System.out.println(buildSingleLinePanel(PANEL_WIDTH, "🎬 MovieHeal  →  " + screenTitle, true));
        System.out.println(buildSingleLinePanel(PANEL_WIDTH, summaryLine));
        System.out.println(buildMovieResultsTable(movieResponse));
        System.out.println(buildSingleLinePanel(
                PANEL_WIDTH,
                "[N] Next  |  [P] Previous  |  [G] Go to Page  |  [M] Movie Detail  |  [B] Back to Menu  |  [E] Exit"
        ));
    }

    public static void displayMovieDetailScreen(MovieDetailResponse movieDetailResponse, CasterResponse casterResponse) {
        System.out.println(buildSingleLinePanel(PANEL_WIDTH, "🎬 MovieHeal  →  🎞 Movie Details", true));
        System.out.println(buildSingleLinePanel(
                PANEL_WIDTH,
                buildSummaryLine(
                        "Movie: " + formatValue(movieDetailResponse.getTitle(), "Untitled"),
                        "ID: " + formatValue(movieDetailResponse.getId(), "N/A")
                )
        ));
        System.out.println(buildMovieDetailTable(movieDetailResponse));
        System.out.println(buildCastTable(casterResponse));
        System.out.println(buildSingleLinePanel(PANEL_WIDTH, "[B] Back to Results  |  [E] Exit"));
    }

    private static String buildGenreTable(List<Genre> genres) {
        Table table = new Table(2, BorderStyle.UNICODE_BOX, ShownBorders.SURROUND_HEADER_AND_COLUMNS);
        table.setColumnWidth(0, GENRE_INDEX_WIDTH, GENRE_INDEX_WIDTH);
        table.setColumnWidth(1, GENRE_NAME_WIDTH, GENRE_NAME_WIDTH);
        table.addCell("No.", CENTER);
        table.addCell("Genre", CENTER);

        for (int i = 0; i < genres.size(); i++) {
            table.addCell(String.valueOf(i + 1), CENTER);
            table.addCell(formatValue(genres.get(i).getName(), "Unknown"), LEFT_CROP);
        }

        return sanitize(table.render());
    }

    private static String buildMovieResultsTable(MovieResponse movieResponse) {
        Table table = new Table(5, BorderStyle.UNICODE_BOX, ShownBorders.SURROUND_HEADER_AND_COLUMNS);
        table.setColumnWidth(0, ID_WIDTH, ID_WIDTH);
        table.setColumnWidth(1, TITLE_WIDTH, TITLE_WIDTH);
        table.setColumnWidth(2, RELEASE_WIDTH, RELEASE_WIDTH);
        table.setColumnWidth(3, RATING_WIDTH, RATING_WIDTH);
        table.setColumnWidth(4, TRAILER_WIDTH, TRAILER_WIDTH);

        table.addCell("ID", CENTER);
        table.addCell("TITLE", CENTER);
        table.addCell("Released", CENTER);
        table.addCell("Rating", CENTER);
        table.addCell("Trailer", CENTER);

        List<Movie> movies = movieResponse != null ? movieResponse.getResults() : null;
        if (movies == null || movies.isEmpty()) {
            table.addCell("—", CENTER);
            table.addCell("No movies found", LEFT);
            table.addCell("—", CENTER);
            table.addCell("—", CENTER);
            table.addCell("N/A", CENTER);
        } else {
            for (Movie movie : movies) {
                table.addCell(formatValue(movie.getId(), "N/A"), CENTER);
                table.addCell(formatValue(movie.getTitle(), "Untitled"), LEFT_CROP);
                table.addCell(formatValue(movie.getRelease_date(), "—"), CENTER);
                table.addCell(formatRating(movie.getVote_average()), CENTER);
                table.addCell(movie.getTrailer() != null ? "🎥 Watch" : "N/A", CENTER);
            }
        }
        return sanitize(table.render());
    }

    private static String buildMovieDetailTable(MovieDetailResponse movieDetailResponse) {
        Table table = new Table(2, BorderStyle.UNICODE_BOX, ShownBorders.SURROUND_HEADER_AND_COLUMNS);
        table.setColumnWidth(0, DETAIL_LABEL_WIDTH, DETAIL_LABEL_WIDTH);
        table.setColumnWidth(1, DETAIL_VALUE_WIDTH, DETAIL_VALUE_WIDTH);

        table.addCell("Field", CENTER);
        table.addCell("Value", CENTER);

        addDetailRow(table, "Title", formatValue(movieDetailResponse.getTitle(), "Untitled"));
        addDetailRow(table, "Release Date", formatValue(movieDetailResponse.getRelease_date(), "—"));
        addDetailRow(table, "Budget", formatBudget(movieDetailResponse.getBudget()));
        addDetailRow(table, "Runtime", formatRuntime(movieDetailResponse.getRuntime()));
        addDetailRow(table, "Vote Average", formatRating(movieDetailResponse.getVote_average()));
        addDetailRow(table, "Genres", joinGenres(movieDetailResponse.getGenres()));
        addDetailRow(table, "Origin Country", joinStrings(movieDetailResponse.getOrigin_country()));
        addDetailRow(table, "Production Companies", joinProductionCompanies(movieDetailResponse.getProduction_companies()));
        addDetailRow(table, "Overview", formatValue(movieDetailResponse.getOverview(), "No overview available."));

        return sanitize(table.render());
    }

    private static String buildCastTable(CasterResponse casterResponse) {
        Table table = new Table(3, BorderStyle.UNICODE_BOX, ShownBorders.SURROUND_HEADER_AND_COLUMNS);
        table.setColumnWidth(0, CAST_NAME_WIDTH, CAST_NAME_WIDTH);
        table.setColumnWidth(1, CAST_GENDER_WIDTH, CAST_GENDER_WIDTH);
        table.setColumnWidth(2, CAST_CHARACTER_WIDTH, CAST_CHARACTER_WIDTH);

        table.addCell("Cast", CENTER);
        table.addCell("Gender", CENTER);
        table.addCell("Character", CENTER);

        List<Cast> castList = casterResponse != null ? casterResponse.getCast() : null;
        if (castList == null || castList.isEmpty()) {
            table.addCell("No cast data available", LEFT);
            table.addCell("—", CENTER);
            table.addCell("—", CENTER);
        } else {
            for (Cast cast : castList) {
                table.addCell(formatValue(cast.getName(), "Unknown"), LEFT_CROP);
                table.addCell(formatGender(cast.getGender()), CENTER_CROP);
                table.addCell(formatValue(cast.getCharacter(), "N/A"), LEFT_CROP);
            }
        }

        return sanitize(table.render());
    }

    private static void addDetailRow(Table table, String label, String value) {
        table.addCell(label, LEFT);
        table.addCell(formatValue(value, "N/A"), LEFT_CROP);
    }

    private static String joinGenres(List<Genre> genres) {
        if (genres == null || genres.isEmpty()) {
            return "N/A";
        }

        StringJoiner joiner = new StringJoiner(", ");
        for (Genre genre : genres) {
            joiner.add(formatValue(genre.getName(), "Unknown"));
        }
        return joiner.toString();
    }

    private static String joinProductionCompanies(List<ProductionCompany> companies) {
        if (companies == null || companies.isEmpty()) {
            return "N/A";
        }

        StringJoiner joiner = new StringJoiner(", ");
        for (ProductionCompany company : companies) {
            joiner.add(formatValue(company.getName(), "Unknown"));
        }
        return joiner.toString();
    }

    private static String joinStrings(List<String> values) {
        if (values == null || values.isEmpty()) {
            return "N/A";
        }

        StringJoiner joiner = new StringJoiner(", ");
        for (String value : values) {
            joiner.add(formatValue(value, "Unknown"));
        }
        return joiner.toString();
    }

    private static String buildSingleLinePanel(int width, String content) {
        return buildSingleLinePanel(width, content, false);
    }

    private static String buildSingleLinePanel(int width, String content, boolean doubleBorder) {
        Table panel = new Table(1, doubleBorder ? BorderStyle.UNICODE_DOUBLE_BOX : BorderStyle.UNICODE_BOX, ShownBorders.SURROUND);
        panel.setColumnWidth(0, width, width);
        panel.addCell(content, doubleBorder ? CENTER : LEFT);
        return sanitize(panel.render());
    }

    private static String buildStackedPanel(int width, BorderStyle borderStyle, CellStyle style, String... lines) {
        Table panel = new Table(1, borderStyle, ShownBorders.SURROUND);
        panel.setColumnWidth(0, width, width);
        for (String line : lines) {
            panel.addCell(line, style);
        }
        return sanitize(panel.render());
    }

    private static String buildSummaryLine(String left, String right) {
        String safeLeft = trimToWidth(left, PANEL_WIDTH);
        String safeRight = trimToWidth(right, PANEL_WIDTH);
        int spaces = PANEL_WIDTH - safeLeft.length() - safeRight.length();
        if (spaces < 2) {
            safeLeft = trimToWidth(safeLeft, Math.max(0, PANEL_WIDTH - safeRight.length() - 2));
            spaces = PANEL_WIDTH - safeLeft.length() - safeRight.length();
        }
        return safeLeft + " ".repeat(Math.max(1, spaces)) + safeRight;
    }

    private static String trimToWidth(String value, int width) {
        if (value == null) {
            return "";
        }
        if (value.length() <= width) {
            return value;
        }
        if (width <= 3) {
            return value.substring(0, width);
        }
        return value.substring(0, width - 3) + "...";
    }

    private static String formatValue(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }

    private static String formatBudget(Double budget) {
        if (budget == null) {
            return "N/A";
        }
        return String.format(Locale.US, "$%,.0f", budget);
    }

    private static String formatRuntime(Double runtime) {
        if (runtime == null) {
            return "N/A";
        }
        return String.format(Locale.US, "%.0f min", runtime);
    }

    private static String formatRating(Double rating) {
        if (rating == null) {
            return "0.0";
        }
        return String.format(Locale.US, "%.1f", rating);
    }

    private static String formatGender(String gender) {
        if ("1".equals(gender)) {
            return "Female";
        }
        if ("2".equals(gender)) {
            return "Male";
        }
        return "Unknown";
    }

    private static String sanitize(String renderedText) {
        return renderedText.replaceAll("\\u001B\\[[;\\d]*m", "");
    }
}
