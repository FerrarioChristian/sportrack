package it.unimib.icasiduso.sportrack;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.junit.Assert.assertEquals;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.List;

import it.unimib.icasiduso.sportrack.data.database.DietDao;
import it.unimib.icasiduso.sportrack.data.database.DietRoomDatabase;
import it.unimib.icasiduso.sportrack.data.repository.diet.IDietRepository;
import it.unimib.icasiduso.sportrack.data.source.diet.DietLocalDataSource;
import it.unimib.icasiduso.sportrack.model.diet.DietPlan;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28})
public class DietLocalDataSourceTest {

    private DietLocalDataSource dietLocalDataSource;
    private DietRoomDatabase mockDatabase;
    private DietDao mockDietDao;
    private IDietRepository.GetDietPlansCallback callback;

    @Before
    public void setUp() {
        mockDatabase = mock(DietRoomDatabase.class);
        mockDietDao = mock(DietDao.class);
        callback = mock(IDietRepository.GetDietPlansCallback.class);

        when(mockDatabase.dietPlanDao()).thenReturn(mockDietDao);
        dietLocalDataSource = new DietLocalDataSource(mockDatabase);
    }

    @Test
    public void saveDietPlan_callsDaoInsert() {
        DietPlan plan = new DietPlan("Lose weight", 2000, "{}");
        dietLocalDataSource.saveDietPlan(plan);

        verify(mockDietDao, timeout(1000)).insertDietPlan(plan);
    }

    @Test
    public void getDietPlans_callsDaoGetAllAndCallback() {
        List<DietPlan> plans = new ArrayList<>();
        plans.add(new DietPlan("Lose weight", 2000, "{}"));
        when(mockDietDao.getAllDietPlans()).thenReturn(plans);

        dietLocalDataSource.getDietPlans(callback);

        verify(mockDietDao, timeout(1000)).getAllDietPlans();
        verify(callback, timeout(1000)).onSuccess(plans);
    }

    @Test
    public void getDietPlanById_callsDaoGetById() {
        String id = "plan_123";
        DietPlan plan = new DietPlan("Gain weight", 3000, "{}");
        when(mockDietDao.getDietPlanById(id)).thenReturn(plan);

        DietPlan result = dietLocalDataSource.getDietPlanById(id);

        verify(mockDietDao).getDietPlanById(id);
        assertEquals(plan, result);
    }

    @Test
    public void deleteDietPlan_callsDaoDelete() {
        DietPlan plan = new DietPlan("Lose weight", 2000, "{}");
        dietLocalDataSource.deleteDietPlan(plan);

        verify(mockDietDao, timeout(1000)).delete(plan);
    }
}
