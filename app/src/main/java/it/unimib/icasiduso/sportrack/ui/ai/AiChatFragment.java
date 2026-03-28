package it.unimib.icasiduso.sportrack.ui.ai;


import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import it.unimib.icasiduso.sportrack.R;
import it.unimib.icasiduso.sportrack.ai.GeminiCallback;
import it.unimib.icasiduso.sportrack.ai.GeminiManager;

public class AiChatFragment extends Fragment {

    private TextView tvRisultato;
    private Button btnGeneraPiano;
    private GeminiManager geminiManager;


    public AiChatFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_ai_chat, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvRisultato = view.findViewById(R.id.tvRisultato);
        btnGeneraPiano = view.findViewById(R.id.btnGeneraPiano);
        geminiManager = new GeminiManager();

        btnGeneraPiano.setOnClickListener(v -> {
            tvRisultato.setText(getString(R.string.ai_waiting));
            btnGeneraPiano.setEnabled(false);

            String prompt = "Scrivi un piano di studio di 3 giorni per imparare Java. Sii conciso.";

            geminiManager.generaPiano(prompt, new GeminiCallback() {
                @Override
                public void onProgress(String chunk) {
                    requireActivity().runOnUiThread(() -> tvRisultato.append(chunk));
                }

                @Override
                public void onError(String error) {
                    requireActivity().runOnUiThread(() -> {
                        tvRisultato.setText(getString(R.string.ai_error, error));
                        btnGeneraPiano.setEnabled(true);
                    });
                }

                @Override
                public void onComplete() {
                    requireActivity().runOnUiThread(() -> {
                        tvRisultato.append(getString(R.string.ai_complete));
                        btnGeneraPiano.setEnabled(true);
                    });
                }
            });
        });
    }
}
