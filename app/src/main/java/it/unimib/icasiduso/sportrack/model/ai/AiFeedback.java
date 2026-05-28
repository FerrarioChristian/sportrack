package it.unimib.icasiduso.sportrack.model.ai;

/**
 * POJO representing user feedback on an AI-generated diet plan.
 * Used to store ratings and comments in the database for future model fine-tuning or analytics.
 */
public class AiFeedback {
    private String id;
    private String prompt;
    private String response;
    private float rating;
    private String comments;
    private String userId;
    private long timestamp;

    public AiFeedback() {
        // Required empty constructor for Firebase
    }

    public AiFeedback(String prompt, String response, float rating, String comments, String userId, long timestamp) {
        this.prompt = prompt;
        this.response = response;
        this.rating = rating;
        this.comments = comments;
        this.userId = userId;
        this.timestamp = timestamp;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getPrompt() { return prompt; }
    public void setPrompt(String prompt) { this.prompt = prompt; }

    public String getResponse() { return response; }
    public void setResponse(String response) { this.response = response; }

    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }

    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
