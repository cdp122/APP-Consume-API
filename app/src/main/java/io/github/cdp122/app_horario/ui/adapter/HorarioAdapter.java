package io.github.cdp122.app_horario.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import io.github.cdp122.app_horario.databinding.ItemHorarioBinding;
import io.github.cdp122.app_horario.domain.model.Horarios;
import java.util.ArrayList;
import java.util.List;

public class HorarioAdapter extends RecyclerView.Adapter<HorarioAdapter.HorarioViewHolder> {

    private List<Horarios> horarios = new ArrayList<>();
    private final OnHorarioClickListener listener;

    public interface OnHorarioClickListener {
        void onHorarioClick(Horarios horario);
        void onEditClick(Horarios horario);
        void onDeleteClick(Horarios horario);
    }

    public HorarioAdapter(OnHorarioClickListener listener) {
        this.listener = listener;
    }

    public void setHorarios(List<Horarios> horarios) {
        this.horarios = horarios;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public HorarioViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemHorarioBinding binding = ItemHorarioBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new HorarioViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull HorarioViewHolder holder, int position) {
        holder.bind(horarios.get(position));
    }

    @Override
    public int getItemCount() {
        return horarios.size();
    }

    class HorarioViewHolder extends RecyclerView.ViewHolder {
        private final ItemHorarioBinding binding;

        public HorarioViewHolder(ItemHorarioBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Horarios horario) {
            binding.tvNombreHorario.setText(horario.getNombreHorario());
            
            // Sync status icon logic
            int syncStatus = horario.getIdSync();
            if (syncStatus == 1) { // SYNCED
                binding.ivSyncStatus.setImageResource(io.github.cdp122.app_horario.R.drawable.ic_cloud_done);
                binding.ivSyncStatus.setColorFilter(androidx.core.content.ContextCompat.getColor(itemView.getContext(), io.github.cdp122.app_horario.R.color.sync_success));
            } else if (syncStatus == 5) { // ERROR
                binding.ivSyncStatus.setImageResource(io.github.cdp122.app_horario.R.drawable.ic_cloud_off);
                binding.ivSyncStatus.setColorFilter(androidx.core.content.ContextCompat.getColor(itemView.getContext(), io.github.cdp122.app_horario.R.color.error_state));
            } else { // PENDING
                binding.ivSyncStatus.setImageResource(io.github.cdp122.app_horario.R.drawable.ic_cloud_off);
                binding.ivSyncStatus.setColorFilter(androidx.core.content.ContextCompat.getColor(itemView.getContext(), io.github.cdp122.app_horario.R.color.sync_pending));
            }

            itemView.setOnClickListener(v -> listener.onHorarioClick(horario));
            binding.btnEditHorario.setOnClickListener(v -> listener.onEditClick(horario));
            binding.btnDeleteHorario.setOnClickListener(v -> listener.onDeleteClick(horario));
        }
    }
}
