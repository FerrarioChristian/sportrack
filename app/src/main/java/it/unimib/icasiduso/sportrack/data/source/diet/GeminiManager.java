package it.unimib.icasiduso.sportrack.data.source.diet;

import com.google.firebase.ai.FirebaseAI;
import com.google.firebase.ai.GenerativeModel;
import com.google.firebase.ai.type.GenerativeBackend;
import com.google.firebase.ai.java.GenerativeModelFutures;
import com.google.firebase.ai.type.GenerateContentResponse;
import com.google.firebase.ai.type.Content;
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
            private StringBuilder fullResult = new StringBuilder();

            @Override
            public void onSubscribe(Subscription s) {
                s.request(Long.MAX_VALUE);
            }

            @Override
            public void onNext(GenerateContentResponse chunk) {
                String text = chunk.getText();
                fullResult.append(text);
                android.util.Log.d("GEMINI_DEBUG", "Ricevuto chunk: " + text);
                callback.onProgress(text);
            }

            @Override
            public void onError(Throwable t) {
                android.util.Log.e("GEMINI_DEBUG", "ERRORE RILEVATO: " + t.getMessage(), t);
                callback.onError(t.getMessage());
            }

            @Override
            public void onComplete() {
                callback.onComplete(fullResult.toString());
                callback.onComplete();
            }
        });
    }

    public void analizzaCibo(String query, GeminiCallback callback) {
        String prompt = "Comportati come un database nutrizionale preciso. Analizza la seguente query di cibo: \"" + query + "\". " +
                "Rispondi ESCLUSIVAMENTE con un oggetto JSON valido (senza markdown, senza ```json) con questa esatta struttura:\n" +
                "{\n" +
                "  \"label\": \"Nome normalizzato del cibo in italiano\",\n" +
                "  \"calories\": 120.0,\n" +
                "  \"protein\": 10.5,\n" +
                "  \"fat\": 4.2,\n" +
                "  \"carbs\": 15.0\n" +
                "}";

        Content content = new Content.Builder()
                .addText(prompt)
                .build();

        Publisher<GenerateContentResponse> streamingResponse = modelFutures.generateContentStream(content);

        streamingResponse.subscribe(new Subscriber<GenerateContentResponse>() {
            private StringBuilder fullResult = new StringBuilder();

            @Override
            public void onSubscribe(Subscription s) {
                s.request(Long.MAX_VALUE);
            }

            @Override
            public void onNext(GenerateContentResponse chunk) {
                String text = chunk.getText();
                fullResult.append(text);
                android.util.Log.d("GEMINI_FOOD_DEBUG", "Ricevuto chunk cibo: " + text);
                callback.onProgress(text);
            }

            @Override
            public void onError(Throwable t) {
                android.util.Log.e("GEMINI_FOOD_DEBUG", "ERRORE RILEVATO CIBO: " + t.getMessage(), t);
                callback.onError(t.getMessage());
            }

            @Override
            public void onComplete() {
                callback.onComplete(fullResult.toString());
                callback.onComplete();
            }
        });
    }
}
