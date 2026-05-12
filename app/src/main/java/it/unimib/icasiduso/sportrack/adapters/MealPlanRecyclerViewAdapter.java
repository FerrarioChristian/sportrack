package it.unimib.icasiduso.sportrack.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import org.checkerframework.checker.nullness.qual.NonNull;

import java.util.List;

import it.unimib.icasiduso.sportrack.R;
import it.unimib.icasiduso.sportrack.model.food.MealPlan;

public class MealPlanRecyclerViewAdapter extends RecyclerView.Adapter<MealPlanRecyclerViewAdapter.MealPlanViewHolder> {
    private final OnItemClickListener onItemClickListener;
    private List<MealPlan> mealPlans;

    public MealPlanRecyclerViewAdapter(OnItemClickListener onItemClickListener) {
        this.onItemClickListener = onItemClickListener;
    }

    public void setMealPlans(List<MealPlan> mealPlans) {
        this.mealPlans = mealPlans;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MealPlanViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.schedule_item, parent, false);
        return new MealPlanViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MealPlanViewHolder holder, int position) {
        holder.bind(mealPlans.get(position));
    }

    @Override
    public int getItemCount() {
        if (mealPlans == null) return 0;
        return mealPlans.size();
    }

    public interface OnItemClickListener {
        void onMealPlanClick(MealPlan mealPlan);
        default void onDeleteMealPlanClick(MealPlan mealPlan) {}
    }

    public class MealPlanViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        private final TextView textViewName;
        private final TextView textViewDetails;
        private final ImageView imageView;
        private final ImageButton btnDelete;

        public MealPlanViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewName = itemView.findViewById(R.id.textViewExerciseName);
            textViewDetails = itemView.findViewById(R.id.textViewExerciseDifficulty);
            imageView = itemView.findViewById(R.id.imageViewIcon);
            btnDelete = itemView.findViewById(R.id.btnDeleteMealPlan);

            if (imageView != null) {
                imageView.setImageResource(R.drawable.ic_baseline_restaurant_menu_24);
            }

            itemView.setOnClickListener(this);
        }

        public void bind(MealPlan mealPlan) {
            textViewName.setText(mealPlan.getName());
            textViewDetails.setVisibility(View.GONE);
            
            if (btnDelete != null) {
                btnDelete.setOnClickListener(v -> onItemClickListener.onDeleteMealPlanClick(mealPlan));
            }
        }

        @Override
        public void onClick(View v) {
            onItemClickListener.onMealPlanClick(mealPlans.get(getBindingAdapterPosition()));
        }
    }
}
