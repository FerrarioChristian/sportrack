package it.unimib.icasiduso.sportrack.data.source.diet;

public class DietRemoteDataSource implements IDietDataSource.Remote {

    private final GeminiManager geminiManager;

    public DietRemoteDataSource(GeminiManager geminiManager) {
        this.geminiManager = geminiManager;
    }

    @Override
    public void generateDietPlan(String prompt, GeminiCallback callback) {
        geminiManager.generaPiano(prompt, callback);
    }
}