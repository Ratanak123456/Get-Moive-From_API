package dto;

import model.Genre;
import model.ProductionCompany;

import java.util.List;

public class MovieDetailResponse {
    private String id;
    private String title;
    private Double budget;
    private String release_date;
    private Double runtime;
    private Double vote_average;
    private String overview;
    private List<Genre> genres;
    private List<String> origin_country;
    private List<ProductionCompany> production_companies;
    private List<CasterResponse> casterResponses;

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

    public Double getBudget() {
        return budget;
    }

    public void setBudget(Double budget) {
        this.budget = budget;
    }

    public String getRelease_date() {
        return release_date;
    }

    public void setRelease_date(String release_date) {
        this.release_date = release_date;
    }

    public Double getRuntime() {
        return runtime;
    }

    public void setRuntime(Double runtime) {
        this.runtime = runtime;
    }

    public Double getVote_average() {
        return vote_average;
    }

    public void setVote_average(Double vote_average) {
        this.vote_average = vote_average;
    }

    public String getOverview() {
        return overview;
    }

    public void setOverview(String overview) {
        this.overview = overview;
    }

    public List<Genre> getGenres() {
        return genres;
    }

    public void setGenres(List<Genre> genres) {
        this.genres = genres;
    }

    public List<String> getOrigin_country() {
        return origin_country;
    }

    public void setOrigin_country(List<String> origin_country) {
        this.origin_country = origin_country;
    }

    public List<ProductionCompany> getProduction_companies() {
        return production_companies;
    }

    public void setProduction_companies(List<ProductionCompany> production_companies) {
        this.production_companies = production_companies;
    }

    public List<CasterResponse> getCasterResponses() {
        return casterResponses;
    }

    public void setCasterResponses(List<CasterResponse> casterResponses) {
        this.casterResponses = casterResponses;
    }

    @Override
    public String toString() {
        return "MovieDetailResponse{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", budget=" + budget +
                ", release_date='" + release_date + '\'' +
                ", runtime=" + runtime +
                ", vote_average=" + vote_average +
                ", overview='" + overview + '\'' +
                ", genres=" + genres +
                ", origin_country=" + origin_country +
                ", production_companies=" + production_companies +
                ", casterResponses=" + casterResponses +
                '}';
    }
}
