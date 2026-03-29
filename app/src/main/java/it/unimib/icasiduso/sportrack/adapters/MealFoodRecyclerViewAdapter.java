package it.unimib.icasiduso.sportrack.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import org.checkerframework.checker.nullness.qual.NonNull;

import java.util.List;

import it.unimib.icasiduso.sportrack.App;
import it.unimib.icasiduso.sportrack.R;
import it.unimib.icasiduso.sportrack.data.database.MealFoodWithFood;
import it.unimib.icasiduso.sportrack.model.food.Food;

public class MealFoodRecyclerViewAdapter extends RecyclerView.Adapter<MealFoodRecyclerViewAdapter.MealFoodViewHolder> {
    private List<MealFoodWithFood> mealFoods;

    public void setMealFoods(List<MealFoodWithFood> mealFoods) {
        this.mealFoods = mealFoods;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MealFoodViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.food_item, parent, false);
        return new MealFoodViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MealFoodViewHolder holder, int position) {
        holder.bind(mealFoods.get(position));
    }

    @Override
    public int getItemCount() {
        if (mealFoods == null) return 0;
        return mealFoods.size();
    }

    public class MealFoodViewHolder extends RecyclerView.ViewHolder {
        private final TextView textViewName;
        private final TextView textViewCalories;
        private final TextView textViewMacros;
        private final ImageView imageView;

        public MealFoodViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewName = itemView.findViewById(R.id.textViewFoodName);
            textViewCalories = itemView.findViewById(R.id.textViewFoodCalories);
            textViewMacros = itemView.findViewById(R.id.textViewFoodMacros);
            imageView = itemView.findViewById(R.id.imageViewFood);
        }

        public void bind(MealFoodWithFood item) {
            Food food = item.getFood();
            if (food != null) {
                textViewName.setText(String.format("%s (%.1f)", food.getLabel(), item.getMealFood().getQuantity()));
                textViewCalories.setText(String.format("%.0f kcal", food.getCalories() * item.getMealFood().getQuantity() / 100.0)); // Edamam usually gives per 100g if generic
                textViewMacros.setText(String.format("P: %.1fg | F: %.1fg | C: %.1fg",
                        food.getProtein() * item.getMealFood().getQuantity() / 100.0,
                        food.getFat() * item.getMealFood().getQuantity() / 100.0,
                        food.getCarbs() * item.getMealFood().getQuantity() / 100.0));

                if (food.getImage() != null && !food.getImage().isEmpty()) {
                    Glide.with(itemView.getContext())
                            .load(food.getImage())
                            .placeholder(R.drawable.rounded_fitness_center_24)
                            .into(imageView);
                } else {
                    imageView.setImageResource(R.drawable.rounded_fitness_center_24);
                }
            }
        }
    }
}
