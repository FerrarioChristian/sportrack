package it.unimib.icasiduso.sportrack.model.food;

import com.google.gson.annotations.SerializedName;
import java.util.ArrayList;
import java.util.List;

public class RecipeSearchRequest {
    @SerializedName("q")
    private String query;

    @SerializedName("plan")
    private Plan plan;

    public RecipeSearchRequest(String query) {
        this.query = query;
        this.plan = new Plan();
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public static class Plan {
        @SerializedName("accept")
        private Accept accept = new Accept();
    }

    public static class Accept {
        @SerializedName("all")
        private List<Object> all = new ArrayList<>();
    }
}
