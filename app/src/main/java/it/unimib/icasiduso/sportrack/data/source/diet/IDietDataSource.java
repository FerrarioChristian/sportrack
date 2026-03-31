package it.unimib.icasiduso.sportrack.data.source.diet;

import java.util.List;
import it.unimib.icasiduso.sportrack.data.repository.diet.IDietRepository;
import it.unimib.icasiduso.sportrack.model.diet.DietPlan;

public interface IDietDataSource {

    interface Remote {
        void generateDietPlan(String prompt, GeminiCallback callback);
    }

    interface Local {
        void saveDietPlan(DietPlan dietPlan);

        void getDietPlans(IDietRepository.GetDietPlansCallback callback);

        DietPlan getDietPlanById(String id);

        void deleteDietPlan(DietPlan dietPlan);
    }
}
