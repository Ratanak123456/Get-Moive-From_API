package dto;

import model.Cast;

import java.util.List;

public class CasterResponse {

    private String id;
    private List<Cast> cast;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public List<Cast> getCast() {
        return cast;
    }

    public void setCast(List<Cast> cast) {
        this.cast = cast;
    }
}