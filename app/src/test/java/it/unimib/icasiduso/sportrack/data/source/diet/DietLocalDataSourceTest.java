package it.unimib.icasiduso.sportrack.data.source.diet;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.Before;
import org.junit.Test;

import it.unimib.icasiduso.sportrack.data.database.DietDao;
import it.unimib.icasiduso.sportrack.data.database.DietRoomDatabase;
import it.unimib.icasiduso.sportrack.model.diet.DietPlan;

public class DietLocalDataSourceTest {

    private DietLocalDataSource dietLocalDataSource;
    private DietDao mockDietDao;

    @Before
    public void setUp() {
        DietRoomDatabase mockDb = mock(DietRoomDatabase.class);
        mockDietDao = mock(DietDao.class);
        when(mockDb.dietPlanDao()).thenReturn(mockDietDao);

        dietLocalDataSource = new DietLocalDataSource(mockDb);
    }

    @Test
    public void getDietPlanById_returnsCorrectPlan() {
        DietPlan plan = new DietPlan("123", "12345", "Weight Loss", 2000, "{}");
        when(mockDietDao.getDietPlanById("123")).thenReturn(plan);

        DietPlan result = dietLocalDataSource.getDietPlanById("123");

        assertNotNull(result);
        assertEquals("123", result.getId());
        verify(mockDietDao).getDietPlanById("123");
    }
}
