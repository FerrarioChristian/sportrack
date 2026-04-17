package it.unimib.icasiduso.sportrack.model.food;

import com.google.gson.annotations.SerializedName;
import java.util.ArrayList;
import java.util.List;

public class PlanRequest {
    @SerializedName("plan")
    private Plan plan;

    public PlanRequest() {
        this.plan = new Plan();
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
