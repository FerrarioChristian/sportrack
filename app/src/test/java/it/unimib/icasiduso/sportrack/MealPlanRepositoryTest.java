package it.unimib.icasiduso.sportrack;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.Before;
import org.junit.Test;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.util.ArrayList;
import java.util.List;

import it.unimib.icasiduso.sportrack.data.repository.food.IMealPlanRepository;
import it.unimib.icasiduso.sportrack.data.repository.food.MealPlanRepository;
import it.unimib.icasiduso.sportrack.data.source.food.IMealPlanDataSource;
import it.unimib.icasiduso.sportrack.model.food.MealPlan;

public class MealPlanRepositoryTest {

    private MealPlanRepository mealPlanRepository;
    private IMealPlanDataSource.Local localDataSource;
    private IMealPlanDataSource.Remote remoteDataSource;
    private IMealPlanRepository.GetMealPlansCallback callback;

    @Before
    public void setUp() {
        localDataSource = mock(IMealPlanDataSource.Local.class);
        remoteDataSource = mock(IMealPlanDataSource.Remote.class);
        callback = mock(IMealPlanRepository.GetMealPlansCallback.class);
        mealPlanRepository = new MealPlanRepository(localDataSource, remoteDataSource);
    }

    @Test
    public void getMealPlans_localAvailable_fetchesRemoteAndSyncs() {
        String userId = "user123";
        List<MealPlan> localPlans = new ArrayList<>();
        localPlans.add(new MealPlan());

        // Mock local data source to return data
        doAnswer(invocation -> {
            IMealPlanRepository.GetMealPlansCallback cb = invocation.getArgument(1);
            cb.onMealPlansLoaded(localPlans);
            return null;
        }).when(localDataSource).getMealPlans(eq(userId), any());

        // Mock remote data source to return data
        List<MealPlan> remotePlans = new ArrayList<>();
        remotePlans.add(new MealPlan());
        doAnswer(invocation -> {
            IMealPlanRepository.GetMealPlansCallback cb = invocation.getArgument(1);
            cb.onMealPlansLoaded(remotePlans);
            return null;
        }).when(remoteDataSource).getMealPlans(eq(userId), any());

        mealPlanRepository.getMealPlans(userId, callback);

        // Verify local was called first
        verify(localDataSource, atLeastOnce()).getMealPlans(eq(userId), any());
        // Verify remote was called to sync
        verify(remoteDataSource).getMealPlans(eq(userId), any());
        // Verify local sync update
        verify(localDataSource).updateMealPlans(eq(remotePlans));
    }

    @Test
    public void newMealPlan_savesToLocalThenRemote() {
        MealPlan plan = new MealPlan();
        
        // Mock local success
        doAnswer(invocation -> {
            IMealPlanRepository.SaveMealPlanCallback cb = invocation.getArgument(1);
            cb.onSuccess();
            return null;
        }).when(localDataSource).newMealPlan(eq(plan), any());

        mealPlanRepository.newMealPlan(plan, mock(IMealPlanRepository.SaveMealPlanCallback.class));

        verify(localDataSource).newMealPlan(eq(plan), any());
        verify(remoteDataSource).newMealPlan(eq(plan), any());
    }
}
