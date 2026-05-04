package io.github.cdp122.app_horario.ui.adapter;

import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import io.github.cdp122.app_horario.databinding.ItemDayHeaderBinding;
import io.github.cdp122.app_horario.databinding.ItemHoraBinding;
import io.github.cdp122.app_horario.domain.model.Horas;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class HoraAdapter extends ListAdapter<HoraAdapter.ScheduleItem, RecyclerView.ViewHolder> {

    private final OnHoraClickListener listener;
    private final Set<Integer> collapsedDays = new HashSet<>();
    private List<Horas> originalHoras = new ArrayList<>();

    public interface OnHoraClickListener {
        void onEditClick(Horas hora);
        void onDeleteClick(Horas hora);
    }

    public static abstract class ScheduleItem {
        public static final int TYPE_HEADER = 0;
        public static final int TYPE_ITEM = 1;
        public abstract int getType();
    }

    public static class DayHeader extends ScheduleItem {
        public final int dayIndex;
        public final String dayName;
        public final boolean isExpanded;

        public DayHeader(int dayIndex, String dayName, boolean isExpanded) {
            this.dayIndex = dayIndex;
            this.dayName = dayName;
            this.isExpanded = isExpanded;
        }

        @Override
        public int getType() { return TYPE_HEADER; }
    }

    public static class HoraItem extends ScheduleItem {
        public final Horas hora;

        public HoraItem(Horas hora) {
            this.hora = hora;
        }

        @Override
        public int getType() { return TYPE_ITEM; }
    }

    public HoraAdapter(OnHoraClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    public void setHoras(List<Horas> horas) {
        this.originalHoras = horas;
        updateDisplayList();
    }

    private void updateDisplayList() {
        List<ScheduleItem> displayList = new ArrayList<>();
        String[] dayNames = {"Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo"};
        
        // Agrupar por día
        Map<Integer, List<Horas>> grouped = new TreeMap<>();
        for (Horas h : originalHoras) {
            grouped.computeIfAbsent(h.getNumDia(), k -> new ArrayList<>()).add(h);
        }

        for (Map.Entry<Integer, List<Horas>> entry : grouped.entrySet()) {
            int dayIndex = entry.getKey();
            boolean expanded = !collapsedDays.contains(dayIndex);
            String dayName = (dayIndex >= 0 && dayIndex < dayNames.length) ? dayNames[dayIndex] : "Día " + dayIndex;
            
            displayList.add(new DayHeader(dayIndex, dayName, expanded));
            
            if (expanded) {
                for (Horas h : entry.getValue()) {
                    displayList.add(new HoraItem(h));
                }
            }
        }
        submitList(displayList);
    }

    private void toggleDay(int dayIndex) {
        if (collapsedDays.contains(dayIndex)) {
            collapsedDays.remove(dayIndex);
        } else {
            collapsedDays.add(dayIndex);
        }
        updateDisplayList();
    }

    @Override
    public int getItemViewType(int position) {
        return getItem(position).getType();
    }

    private static final DiffUtil.ItemCallback<ScheduleItem> DIFF_CALLBACK = new DiffUtil.ItemCallback<ScheduleItem>() {
        @Override
        public boolean areItemsTheSame(@NonNull ScheduleItem oldItem, @NonNull ScheduleItem newItem) {
            if (oldItem.getType() != newItem.getType()) return false;
            if (oldItem instanceof DayHeader) {
                return ((DayHeader) oldItem).dayIndex == ((DayHeader) newItem).dayIndex;
            } else {
                return ((HoraItem) oldItem).hora.getIdHoras().equals(((HoraItem) newItem).hora.getIdHoras());
            }
        }

        @Override
        public boolean areContentsTheSame(@NonNull ScheduleItem oldItem, @NonNull ScheduleItem newItem) {
            if (oldItem instanceof DayHeader) {
                return ((DayHeader) oldItem).isExpanded == ((DayHeader) newItem).isExpanded;
            } else {
                Horas o = ((HoraItem) oldItem).hora;
                Horas n = ((HoraItem) newItem).hora;
                return o.getIdSync() == n.getIdSync() &&
                        o.getNumDia() == n.getNumDia() &&
                        o.getAsignatura().equals(n.getAsignatura()) &&
                        o.getAula().equals(n.getAula()) &&
                        o.getHoraInicio().equals(n.getHoraInicio()) &&
                        o.getHoraFin().equals(n.getHoraFin());
            }
        }
    };

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == ScheduleItem.TYPE_HEADER) {
            ItemDayHeaderBinding binding = ItemDayHeaderBinding.inflate(android.view.LayoutInflater.from(parent.getContext()), parent, false);
            return new HeaderViewHolder(binding);
        } else {
            ItemHoraBinding binding = ItemHoraBinding.inflate(android.view.LayoutInflater.from(parent.getContext()), parent, false);
            return new HoraViewHolder(binding);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof HeaderViewHolder) {
            ((HeaderViewHolder) holder).bind((DayHeader) getItem(position));
        } else {
            ((HoraViewHolder) holder).bind(((HoraItem) getItem(position)).hora, listener);
        }
    }

    class HeaderViewHolder extends RecyclerView.ViewHolder {
        private final ItemDayHeaderBinding binding;

        public HeaderViewHolder(ItemDayHeaderBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(DayHeader header) {
            binding.tvDayName.setText(header.dayName);
            binding.ivExpand.setRotation(header.isExpanded ? 0 : 180);
            binding.getRoot().setOnClickListener(v -> toggleDay(header.dayIndex));
        }
    }

    static class HoraViewHolder extends RecyclerView.ViewHolder {
        private final ItemHoraBinding binding;

        public HoraViewHolder(ItemHoraBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Horas hora, OnHoraClickListener listener) {
            binding.tvAsignatura.setText(hora.getAsignatura());
            binding.tvAula.setText(hora.getAula());
            binding.tvHorario.setText(String.format("%s - %s", hora.getHoraInicio(), hora.getHoraFin()));
            
            // Estado de sincronización (1 = SYNCED)
            if (hora.getIdSync() == 1) {
                binding.ivSyncStatus.setImageResource(io.github.cdp122.app_horario.R.drawable.ic_cloud_done);
                binding.ivSyncStatus.setColorFilter(androidx.core.content.ContextCompat.getColor(itemView.getContext(), io.github.cdp122.app_horario.R.color.sync_success));
            } else if (hora.getIdSync() == 5) { // ERROR
                binding.ivSyncStatus.setImageResource(io.github.cdp122.app_horario.R.drawable.ic_cloud_off);
                binding.ivSyncStatus.setColorFilter(androidx.core.content.ContextCompat.getColor(itemView.getContext(), io.github.cdp122.app_horario.R.color.error_state));
            } else {
                binding.ivSyncStatus.setImageResource(io.github.cdp122.app_horario.R.drawable.ic_cloud_off);
                binding.ivSyncStatus.setColorFilter(androidx.core.content.ContextCompat.getColor(itemView.getContext(), io.github.cdp122.app_horario.R.color.sync_pending));
            }

            binding.btnEdit.setOnClickListener(v -> listener.onEditClick(hora));
            binding.btnDelete.setOnClickListener(v -> listener.onDeleteClick(hora));
        }
    }
}
