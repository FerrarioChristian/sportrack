package it.unimib.icasiduso.sportrack.ai;

import com.google.firebase.ai.FirebaseAI;
import com.google.firebase.ai.GenerativeModel;
import com.google.firebase.ai.type.GenerativeBackend;
import com.google.firebase.ai.java.GenerativeModelFutures;
import com.google.firebase.ai.type.GenerateContentResponse;
import com.google.firebase.ai.type.Content; // <-- Il nuovo import fondamentale
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public class GeminiManager {

    private GenerativeModelFutures modelFutures;

    public GeminiManager() {
        GenerativeModel generativeModel = FirebaseAI.getInstance(GenerativeBackend.googleAI())
                .generativeModel("gemini-2.5-flash-lite");

        this.modelFutures = GenerativeModelFutures.from(generativeModel);
    }

    public void generaPiano(String prompt, GeminiCallback callback) {
        Content content = new Content.Builder()
                .addText(prompt)
                .build();

        Publisher<GenerateContentResponse> streamingResponse = modelFutures.generateContentStream(content);

        streamingResponse.subscribe(new Subscriber<GenerateContentResponse>() {
            @Override
            public void onSubscribe(Subscription s) {
                s.request(Long.MAX_VALUE);
            }

            @Override
            public void onNext(GenerateContentResponse chunk) {
                // Log per vedere i pezzi di testo che arrivano
                android.util.Log.d("GEMINI_DEBUG", "Ricevuto chunk: " + chunk.getText());
                callback.onProgress(chunk.getText());
            }

            @Override
            public void onError(Throwable t) {
                // IL LOG PIÙ IMPORTANTE: ci dirà perché è bloccato (es. AppCheck, API Key, etc.)
                android.util.Log.e("GEMINI_DEBUG", "ERRORE RILEVATO: " + t.getMessage(), t);
                callback.onError(t.getMessage());
            }

            @Override
            public void onComplete() {
                callback.onComplete();
            }

        });
    }
}