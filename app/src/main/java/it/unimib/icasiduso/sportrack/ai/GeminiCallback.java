package it.unimib.icasiduso.sportrack.ai;

public interface GeminiCallback {
    // Riceve i singoli blocchi di testo per tracciare il progresso in tempo reale
    void onProgress(String chunk);
    void onError(String error);
    void onComplete();
}
