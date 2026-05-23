package it.unimib.icasiduso.sportrack.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import org.checkerframework.checker.nullness.qual.NonNull;

import java.util.List;

import it.unimib.icasiduso.sportrack.R;
import it.unimib.icasiduso.sportrack.model.food.Food;
import it.unimib.icasiduso.sportrack.utils.FoodIconMapper;

public class FoodRecyclerViewAdapter extends RecyclerView.Adapter<FoodRecyclerViewAdapter.FoodViewHolder> {
    private final OnItemClickListener onItemClickListener;
    private List<Food> foods;

    public FoodRecyclerViewAdapter(OnItemClickListener onItemClickListener) {
        this.onItemClickListener = onItemClickListener;
    }

    public void setFoods(List<Food> foods) {
        this.foods = foods;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FoodViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.food_item, parent, false);
        return new FoodViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FoodViewHolder holder, int position) {
        holder.bind(foods.get(position));
    }

    @Override
    public int getItemCount() {
        if (foods == null) return 0;
        return foods.size();
    }

    public interface OnItemClickListener {
        void onFoodClick(Food food);
        default void onDeleteFoodClick(Food food) {}
    }

    public class FoodViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        private final TextView textViewFoodName;
        private final TextView textViewFoodCalories;
        private final TextView textViewFoodMacros;
        private final ImageView imageViewFood;
        private final ImageButton btnDelete;

        public FoodViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewFoodName = itemView.findViewById(R.id.textViewFoodName);
            textViewFoodCalories = itemView.findViewById(R.id.textViewFoodCalories);
            textViewFoodMacros = itemView.findViewById(R.id.textViewFoodMacros);
            imageViewFood = itemView.findViewById(R.id.imageViewFood);
            btnDelete = itemView.findViewById(R.id.btnDeleteFood);
            itemView.setOnClickListener(this);
        }

        public void bind(Food food) {
            textViewFoodName.setText(food.getLabel());
            textViewFoodCalories.setText(String.format("%.0f kcal", food.getCalories()));
            textViewFoodMacros.setText(String.format("P: %.1fg | F: %.1fg | C: %.1fg",
                    food.getProtein(), food.getFat(), food.getCarbs()));

            // Prioritize loading real food images via Glide
            if (food.getImage() != null && !food.getImage().isEmpty() && !food.getImage().equalsIgnoreCase("URL")) {
                androidx.core.widget.ImageViewCompat.setImageTintList(imageViewFood, null);
                Glide.with(itemView.getContext())
                        .load(food.getImage())
                        .placeholder(R.drawable.ic_baseline_restaurant_menu_24)
                        .error(R.drawable.ic_baseline_restaurant_menu_24)
                        .into(imageViewFood);
            } else if (food.getCategory() != null) {
                FoodIconMapper.setColoredIcon(imageViewFood, food.getCategory());
            } else {
                FoodIconMapper.setColoredIconFromName(imageViewFood, food.getLabel());
            }

            btnDelete.setOnClickListener(v -> onItemClickListener.onDeleteFoodClick(food));
        }

        @Override
        public void onClick(View v) {
            onItemClickListener.onFoodClick(foods.get(getBindingAdapterPosition()));
        }
    }
}
