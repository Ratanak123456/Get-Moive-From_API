package dto;

import model.Trailer;
import java.util.List;

public class TrailerResponse {
    List<Trailer> results;

    public List<Trailer> getResults() {
        return results;
    }

    public void setResults(List<Trailer> results) {
        this.results = results;
    }
}
