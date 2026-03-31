package it.unimib.icasiduso.sportrack.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

import it.unimib.icasiduso.sportrack.R;
import it.unimib.icasiduso.sportrack.model.food.MealDBCategoryResponse;

public class CategoryRecyclerViewAdapter extends RecyclerView.Adapter<CategoryRecyclerViewAdapter.CategoryViewHolder> {

    public interface OnItemClickListener {
        void onCategoryClick(MealDBCategoryResponse.Category category);
    }

    private List<MealDBCategoryResponse.Category> categories;
    private final OnItemClickListener listener;

    public CategoryRecyclerViewAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setCategories(List<MealDBCategoryResponse.Category> categories) {
        this.categories = categories;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.muscle_card, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        holder.bind(categories.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return categories != null ? categories.size() : 0;
    }

    public static class CategoryViewHolder extends RecyclerView.ViewHolder {
        private final TextView textViewName;
        private final ImageView imageView;

        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewName = itemView.findViewById(R.id.textView);
            imageView = itemView.findViewById(R.id.imageView);
        }

        public void bind(final MealDBCategoryResponse.Category category, final OnItemClickListener listener) {
            textViewName.setText(category.getStrCategory());
            Glide.with(itemView.getContext())
                    .load(category.getStrCategoryThumb())
                    .placeholder(R.drawable.ic_baseline_restaurant_menu_24)
                    .into(imageView);
            
            itemView.setOnClickListener(v -> listener.onCategoryClick(category));
        }
    }
}
