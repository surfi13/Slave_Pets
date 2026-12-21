package com.example.curs.ui.pet;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.curs.R;
import com.example.curs.data.local.PetEntity;
import com.example.curs.ui.medical.MedicalCardActivity;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

/**
 * Адаптер списка питомцев.
 * <p>
 * Отображает карточки питомцев, поддерживает переход к медкарте,
 * редактирование по обычному нажатию и удаление по долгому нажатию.
 */
public class PetAdapter extends RecyclerView.Adapter<PetAdapter.PetViewHolder> {

    /** Список питомцев. */
    private List<PetEntity> pets = new ArrayList<>();

    /** Слушатель действий с питомцами. */
    private OnPetClickListener listener;

    /**
     * Колбэк действий с питомцем.
     */
    public interface OnPetClickListener {

        /**
         * Вызывается при обычном нажатии на карточку питомца.
         *
         * @param pet объект питомца
         */
        void onPetClick(PetEntity pet);

        /**
         * Вызывается при подтверждённом удалении питомца.
         *
         * @param pet объект питомца
         */
        void onPetDelete(PetEntity pet);
    }

    /**
     * Устанавливает слушатель действий с питомцами.
     *
     * @param listener слушатель
     */
    public void setListener(OnPetClickListener listener) {
        this.listener = listener;
    }

    /**
     * Устанавливает список питомцев.
     *
     * @param pets список питомцев
     */
    public void setPets(List<PetEntity> pets) {
        this.pets = pets != null ? pets : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pet, parent, false);
        return new PetViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PetViewHolder holder, int position) {
        PetEntity pet = pets.get(position);

        holder.tvName.setText(pet.name);
        holder.tvInfo.setText(pet.species + ", " + pet.breed);

        if (pet.photoUrl != null && !pet.photoUrl.isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(pet.photoUrl)
                    .circleCrop()
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .into(holder.ivPhoto);
        } else {
            holder.ivPhoto.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onPetClick(pet);
        });

        holder.btnMedCard.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), MedicalCardActivity.class);
            intent.putExtra("petId", pet.id);
            intent.putExtra("petName", pet.name);
            v.getContext().startActivity(intent);
        });

        holder.itemView.setOnLongClickListener(v -> {
            new AlertDialog.Builder(holder.itemView.getContext())
                    .setTitle("Удалить питомца?")
                    .setMessage("Вы уверены, что хотите удалить " + pet.name +
                            "? Это действие нельзя отменить.")
                    .setPositiveButton("Да, удалить", (dialog, which) -> {
                        if (listener != null) listener.onPetDelete(pet);
                    })
                    .setNegativeButton("Отмена", null)
                    .show();
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return pets.size();
    }

    /**
     * ViewHolder карточки питомца.
     */
    static class PetViewHolder extends RecyclerView.ViewHolder {

        /** Фотография питомца. */
        ImageView ivPhoto;

        /** Кличка питомца. */
        TextView tvName;

        /** Вид и порода питомца. */
        TextView tvInfo;

        /** Кнопка перехода к медкарте. */
        MaterialButton btnMedCard;

        /**
         * Создаёт ViewHolder.
         *
         * @param itemView корневое представление карточки
         */
        public PetViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPhoto = itemView.findViewById(R.id.ivPetPhoto);
            tvName = itemView.findViewById(R.id.tvPetName);
            tvInfo = itemView.findViewById(R.id.tvPetInfo);
            btnMedCard = itemView.findViewById(R.id.btnMedCard);
        }
    }
}