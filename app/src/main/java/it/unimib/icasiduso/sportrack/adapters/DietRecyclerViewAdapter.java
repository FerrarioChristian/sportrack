package it.unimib.icasiduso.sportrack.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import it.unimib.icasiduso.sportrack.R;
import it.unimib.icasiduso.sportrack.model.diet.DietPlan;

public class DietRecyclerViewAdapter extends RecyclerView.Adapter<DietRecyclerViewAdapter.DietViewHolder> {
    private final OnItemClickListener onItemClickListener;
    private List<DietPlan> dietPlans;

    public DietRecyclerViewAdapter(OnItemClickListener onItemClickListener) {
        this.onItemClickListener = onItemClickListener;
    }

    public void setDietPlans(List<DietPlan> dietPlans) {
        this.dietPlans = dietPlans;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DietViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.diet_item, parent, false);
        return new DietViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DietViewHolder holder, int position) {
        holder.bind(dietPlans.get(position));
    }

    @Override
    public int getItemCount() {
        if (dietPlans == null) return 0;
        return dietPlans.size();
    }

    public interface OnItemClickListener {
        void onDietClick(DietPlan dietPlan);
        void onDeleteDietClick(DietPlan dietPlan);
        void onAddToFoodClick(DietPlan dietPlan);
    }

    public class DietViewHolder extends RecyclerView.ViewHolder {
        private final TextView textViewDietGoal;
        private final TextView textViewDietCalories;
        private final TextView textViewDietDate;
        private final ImageButton btnDelete;
        private final ImageButton btnAddToFood;

        public DietViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewDietGoal = itemView.findViewById(R.id.textViewDietGoal);
            textViewDietCalories = itemView.findViewById(R.id.textViewDietCalories);
            textViewDietDate = itemView.findViewById(R.id.textViewDietDate);
            btnDelete = itemView.findViewById(R.id.btn_delete_diet);
            btnAddToFood = itemView.findViewById(R.id.btn_add_to_food);
        }

        public void bind(DietPlan dietPlan) {
            textViewDietGoal.setText(dietPlan.getGoal());
            textViewDietCalories.setText(itemView.getContext().getString(R.string.ai_diet_calories_label, dietPlan.getCalories()));
            
            try {
                long timestamp = Long.parseLong(dietPlan.getDate());
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
                textViewDietDate.setText(sdf.format(new Date(timestamp)));
            } catch (Exception e) {
                textViewDietDate.setText(dietPlan.getDate());
            }

            itemView.setOnClickListener(v -> onItemClickListener.onDietClick(dietPlan));
            btnDelete.setOnClickListener(v -> onItemClickListener.onDeleteDietClick(dietPlan));
            btnAddToFood.setOnClickListener(v -> onItemClickListener.onAddToFoodClick(dietPlan));
        }
    }
}
