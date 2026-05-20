package it.unimib.icasiduso.sportrack.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import it.unimib.icasiduso.sportrack.R;
import it.unimib.icasiduso.sportrack.data.database.MealFoodWithFood;
import it.unimib.icasiduso.sportrack.model.food.Food;
import it.unimib.icasiduso.sportrack.model.food.MealFood;
import it.unimib.icasiduso.sportrack.utils.FoodIconMapper;

public class MealFoodRecyclerViewAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int TYPE_HEADER = 0;
    private static final int TYPE_ITEM = 1;

    private List<Object> items = new ArrayList<>();
    private final OnDeleteClickListener onDeleteClickListener;

    public interface OnDeleteClickListener {
        void onDeleteClick(MealFood mealFood);
    }

    public MealFoodRecyclerViewAdapter(OnDeleteClickListener listener) {
        this.onDeleteClickListener = listener;
    }

    public void setMealFoods(List<MealFoodWithFood> mealFoods) {
        this.items = groupAndSort(mealFoods);
        notifyDataSetChanged();
    }

    private List<Object> groupAndSort(List<MealFoodWithFood> mealFoods) {
        if (mealFoods == null || mealFoods.isEmpty()) return new ArrayList<>();

        List<String> daysOrder = List.of("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday");
        List<String> mealsOrder = List.of("Breakfast", "Lunch", "Dinner", "Snack");

        Collections.sort(mealFoods, (o1, o2) -> {
            int day1 = daysOrder.indexOf(o1.getMealFood().getDayOfWeek());
            int day2 = daysOrder.indexOf(o2.getMealFood().getDayOfWeek());
            if (day1 != day2) return day1 - day2;

            int meal1 = mealsOrder.indexOf(o1.getMealFood().getMealType());
            int meal2 = mealsOrder.indexOf(o2.getMealFood().getMealType());
            return meal1 - meal2;
        });

        List<Object> groupedList = new ArrayList<>();
        String currentDay = "";
        String currentMeal = "";

        for (MealFoodWithFood item : mealFoods) {
            String day = item.getMealFood().getDayOfWeek();
            String meal = item.getMealFood().getMealType();

            if (!day.equals(currentDay)) {
                groupedList.add(new HeaderItem(day, true));
                currentDay = day;
                currentMeal = "";
            }

            if (!meal.equals(currentMeal)) {
                groupedList.add(new HeaderItem(meal, false));
                currentMeal = meal;
            }

            groupedList.add(item);
        }

        return groupedList;
    }

    @Override
    public int getItemViewType(int position) {
        return (items.get(position) instanceof HeaderItem) ? TYPE_HEADER : TYPE_ITEM;
    }

    public MealFood getMealFoodAt(int position) {
        if (position >= 0 && position < items.size() && items.get(position) instanceof MealFoodWithFood) {
            return ((MealFoodWithFood) items.get(position)).getMealFood();
        }
        return null;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_HEADER) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.meal_food_header, parent, false);
            return new HeaderViewHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.food_item, parent, false);
            return new MealFoodViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof HeaderViewHolder) {
            ((HeaderViewHolder) holder).bind((HeaderItem) items.get(position));
        } else if (holder instanceof MealFoodViewHolder) {
            ((MealFoodViewHolder) holder).bind((MealFoodWithFood) items.get(position));
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class HeaderItem {
        String title;
        boolean isDay;

        HeaderItem(String title, boolean isDay) {
            this.title = title;
            this.isDay = isDay;
        }
    }

    public static class HeaderViewHolder extends RecyclerView.ViewHolder {
        private final TextView textViewTitle;

        public HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewTitle = itemView.findViewById(R.id.textViewHeaderTitle);
        }

        public void bind(HeaderItem header) {
            textViewTitle.setText(header.title);
            if (header.isDay) {
                textViewTitle.setTextSize(22);
                textViewTitle.setPadding(0, 48, 0, 16);
                textViewTitle.setAlpha(1.0f);
            } else {
                textViewTitle.setTextSize(18);
                textViewTitle.setPadding(32, 24, 0, 8);
                textViewTitle.setAlpha(0.7f);
            }
        }
    }

    public class MealFoodViewHolder extends RecyclerView.ViewHolder {
        private final TextView textViewName;
        private final TextView textViewDetails;
        private final TextView textViewMacros;
        private final ImageView imageView;
        private final ImageButton btnDelete;

        public MealFoodViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewName = itemView.findViewById(R.id.textViewFoodName);
            textViewDetails = itemView.findViewById(R.id.textViewFoodCalories);
            textViewMacros = itemView.findViewById(R.id.textViewFoodMacros);
            imageView = itemView.findViewById(R.id.imageViewFood);
            btnDelete = itemView.findViewById(R.id.btnDeleteFood);
        }

        public void bind(MealFoodWithFood item) {
            Food food = item.getFood();
            if (food != null) {
                textViewName.setText(food.getLabel());
                textViewDetails.setText(String.format("%.0f kcal", food.getCalories()));
                textViewMacros.setVisibility(View.VISIBLE);
                textViewMacros.setText(String.format("P: %.1fg | F: %.1fg | C: %.1fg",
                        food.getProtein(), food.getFat(), food.getCarbs()));

                // Prioritize loading real food images via Glide
                if (food.getImage() != null && !food.getImage().isEmpty() && !food.getImage().equalsIgnoreCase("URL")) {
                    androidx.core.widget.ImageViewCompat.setImageTintList(imageView, null);
                    Glide.with(itemView.getContext())
                            .load(food.getImage())
                            .placeholder(R.drawable.ic_baseline_restaurant_menu_24)
                            .error(R.drawable.ic_baseline_restaurant_menu_24)
                            .into(imageView);
                } else if (food.getCategory() != null) {
                    FoodIconMapper.setColoredIcon(imageView, food.getCategory());
                } else {
                    FoodIconMapper.setColoredIconFromName(imageView, food.getLabel());
                }
            }

            if (onDeleteClickListener != null) {
                btnDelete.setVisibility(View.VISIBLE);
                btnDelete.setOnClickListener(v -> onDeleteClickListener.onDeleteClick(item.getMealFood()));
            } else {
                btnDelete.setVisibility(View.GONE);
            }
        }
    }
}
