package it.unimib.icasiduso.sportrack.data.source.diet;

public interface GeminiCallback {
    void onProgress(String chunk);
    void onError(String error);
    void onComplete();
    void onComplete(String fullResult);
}
