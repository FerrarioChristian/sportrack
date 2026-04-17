package it.unimib.icasiduso.sportrack.data.source.diet;

import java.util.List;

import it.unimib.icasiduso.sportrack.data.database.DietDao;
import it.unimib.icasiduso.sportrack.data.database.DietRoomDatabase;
import it.unimib.icasiduso.sportrack.data.repository.diet.IDietRepository;
import it.unimib.icasiduso.sportrack.model.diet.DietPlan;

public class DietLocalDataSource implements IDietDataSource.Local {

    private final DietDao dietDao;

    public DietLocalDataSource(DietRoomDatabase dietRoomDatabase) {
        this.dietDao = dietRoomDatabase.dietPlanDao();
    }

    @Override
    public void saveDietPlan(DietPlan dietPlan) {
        DietRoomDatabase.databaseWriteExecutor.execute(() -> {
            dietDao.insertDietPlan(dietPlan);
        });
    }

    @Override
    public void getDietPlans(IDietRepository.GetDietPlansCallback callback) {
        DietRoomDatabase.databaseWriteExecutor.execute(() -> {
            List<DietPlan> plans = dietDao.getAllDietPlans();
            callback.onSuccess(plans);
        });
    }

    @Override
    public DietPlan getDietPlanById(String id) {
        return dietDao.getDietPlanById(id);
    }

    @Override
    public void deleteDietPlan(DietPlan dietPlan) {
        DietRoomDatabase.databaseWriteExecutor.execute(() -> {
            dietDao.delete(dietPlan);
        });
    }
}
