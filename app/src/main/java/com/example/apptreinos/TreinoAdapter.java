package com.example.apptreinos;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.CheckBox;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TreinoAdapter extends RecyclerView.Adapter<TreinoAdapter.ViewHolder> {
    private List<Treino> treinos;
    private Context context;
    private OnItemClickListener listener;
    private OnItemLongClickListener longListener;

    public interface OnItemClickListener {
        void onItemClick(Treino treino, int position);
    }

    public interface OnItemLongClickListener {
        void onItemLongClick(Treino treino, int position);
    }

    public TreinoAdapter(List<Treino> treinos, Context context) {
        this.treinos = treinos;
        this.context = context;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setOnItemLongClickListener(OnItemLongClickListener listener) {
        this.longListener = listener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_treino, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Treino treino = treinos.get(position);

        holder.tvNome.setText(treino.getNome());
        holder.tvTipo.setText("Tipo: " + treino.getTipoAtividade());
        holder.tvData.setText("Data: " + treino.getData());
        holder.tvDuracao.setText("Duração: " + treino.getDuracao() + " min");
        holder.tvIntensidade.setText("Intensidade: " + treino.getIntensidade());
        holder.checkBoxConcluido.setChecked(treino.isConcluido());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(treino, position);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (longListener != null) {
                longListener.onItemLongClick(treino, position);
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return treinos.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNome, tvTipo, tvData, tvDuracao, tvIntensidade;
        CheckBox checkBoxConcluido;

        public ViewHolder(View itemView) {
            super(itemView);
            tvNome = itemView.findViewById(R.id.tvNome);
            tvTipo = itemView.findViewById(R.id.tvTipo);
            tvData = itemView.findViewById(R.id.tvData);
            tvDuracao = itemView.findViewById(R.id.tvDuracao);
            tvIntensidade = itemView.findViewById(R.id.tvIntensidade);
            checkBoxConcluido = itemView.findViewById(R.id.checkBoxConcluido);
        }
    }
}
