package model;

public class Movie {
    private String id;
    private String title;
    private Double popularity;
    private String release_date;
    private Double vote_average;
    private Trailer trailer;

    public Movie(String id, String title, Double popularity, String release_date, Double vote_average, Trailer trailer) {
        this.id = id;
        this.title = title;
        this.popularity = popularity;
        this.release_date = release_date;
        this.vote_average = vote_average;
        this.trailer = trailer;
    }

    public Movie() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Double getPopularity() {
        return popularity;
    }

    public void setPopularity(Double popularity) {
        this.popularity = popularity;
    }

    public String getRelease_date() {
        return release_date;
    }

    public void setRelease_date(String release_date) {
        this.release_date = release_date;
    }

    public Double getVote_average() {
        return vote_average;
    }

    public void setVote_average(Double vote_average) {
        this.vote_average = vote_average;
    }

    public Trailer getTrailer() {
        return trailer;
    }

    public void setTrailer(Trailer trailer) {
        this.trailer = trailer;
    }

    @Override
    public String toString() {
        return "Movie{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", popularity=" + popularity +
                ", release_date='" + release_date + '\'' +
                ", vote_average=" + vote_average +
                ", trailer=" + trailer +
                '}';
    }
}