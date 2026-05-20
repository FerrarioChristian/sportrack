package it.unimib.icasiduso.sportrack.model.food;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class GoogleSearchImageResponse {
    @SerializedName("items")
    private List<SearchItem> items;

    public List<SearchItem> getItems() {
        return items;
    }

    public void setItems(List<SearchItem> items) {
        this.items = items;
    }

    public static class SearchItem {
        @SerializedName("link")
        private String link;

        public String getLink() {
            return link;
        }

        public void setLink(String link) {
            this.link = link;
        }
    }
}
