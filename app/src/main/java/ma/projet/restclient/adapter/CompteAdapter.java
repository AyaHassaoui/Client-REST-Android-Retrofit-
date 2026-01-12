package ma.projet.restclient.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

import ma.projet.restclient.R;
import ma.projet.restclient.entities.Compte;

public class CompteAdapter extends RecyclerView.Adapter<CompteAdapter.CompteViewHolder> {

    public interface OnDeleteClickListener { void onDeleteClick(Compte compte); }
    public interface OnUpdateClickListener { void onUpdateClick(Compte compte); }

    private final List<Compte> comptes = new ArrayList<>();
    private final OnDeleteClickListener onDeleteClickListener;
    private final OnUpdateClickListener onUpdateClickListener;

    public CompteAdapter(OnDeleteClickListener deleteListener, OnUpdateClickListener updateListener) {
        this.onDeleteClickListener = deleteListener;
        this.onUpdateClickListener = updateListener;
    }

    @NonNull
    @Override
    public CompteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_compte, parent, false);
        return new CompteViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull CompteViewHolder holder, int position) {
        holder.bind(comptes.get(position));
    }

    @Override
    public int getItemCount() { return comptes.size(); }

    public void updateData(List<Compte> newComptes) {
        comptes.clear();
        if (newComptes != null) comptes.addAll(newComptes);
        notifyDataSetChanged();
    }

    class CompteViewHolder extends RecyclerView.ViewHolder {
        TextView tvId, tvSolde, tvType, tvDate;
        MaterialButton btnDelete, btnEdit;

        CompteViewHolder(@NonNull View itemView) {
            super(itemView);
            tvId = itemView.findViewById(R.id.tvId);
            tvSolde = itemView.findViewById(R.id.tvSolde);
            tvType = itemView.findViewById(R.id.tvType);
            tvDate = itemView.findViewById(R.id.tvDate);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnEdit = itemView.findViewById(R.id.btnEdit);
        }

        void bind(Compte c) {
            tvId.setText("ID: " + c.getId());
            tvSolde.setText(String.format("Solde: %.2f", c.getSolde()));
            tvType.setText("Type: " + c.getType());
            tvDate.setText("Date: " + c.getDateCreation());

            btnDelete.setOnClickListener(v -> {
                if (onDeleteClickListener != null) onDeleteClickListener.onDeleteClick(c);
            });
            btnEdit.setOnClickListener(v -> {
                if (onUpdateClickListener != null) onUpdateClickListener.onUpdateClick(c);
            });
        }
    }
}
