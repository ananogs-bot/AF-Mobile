package com.example.af_anaaraujo_giuliarokicki;

import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;


import java.util.List;

public class ViagemAdapter extends RecyclerView.Adapter<ViagemAdapter.ViewHolder> {
    private List<Viagem> viagens;

    public interface OnItemClickListener {
        void onItemClick(Viagem viagem);
    }

    private OnItemClickListener listener;

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    };

    public ViagemAdapter(List<Viagem> viagens) {
        this.viagens = viagens;
    }
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_2, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int pos) {
        Viagem viagem = viagens.get(pos);
        holder.txt1.setText(viagem.getNome());
        holder.txt2.setText("|Data: " + viagem.getData() + "|Categoria: " + viagem.getCategoria() + "|Temperatura: " + viagem.getTemperatura() + "|Condição: " + viagem.getCondicaoTempo() + "|Vento: " + viagem.getVento() + "|Localização: " + viagem.getEndereco());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(viagem);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            new AlertDialog.Builder(v.getContext())
                    .setTitle("Excluir viagem")
                    .setMessage("Deseja realmente excluir esta viagem?")
                    .setPositiveButton("Sim", (dialog, which) -> {

                        deletarViagem(
                                viagem.getId(),
                                holder.getAdapterPosition(),
                                v
                        );

                    })
                    .setNegativeButton("Não", null)
                    .show();

            return true;
        });
    }

    private void deletarViagem(String idDocumento, int position, View view) {

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user != null) {
            String uid = user.getUid();

            FirebaseFirestore.getInstance().collection("viagens")
                    .document(idDocumento)
                    .delete()
                    .addOnSuccessListener(aVoid -> {
                        viagens.remove(position);
                        notifyItemRemoved(position);
                        Toast.makeText(view.getContext(), "Viagem deletada!", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(view.getContext(), "Erro ao deletar", Toast.LENGTH_SHORT).show();
                    });
        } else {
            Toast.makeText(view.getContext(), "Você precisa estar logado para realizar essa ação", Toast.LENGTH_SHORT).show();
        }
    }


    @Override
    public int getItemCount() {
        return viagens.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView txt1, txt2;
        public ViewHolder(View itemView) {
            super(itemView);
            txt1 = itemView.findViewById(android.R.id.text1);
            txt2 = itemView.findViewById(android.R.id.text2);
        }
    }

}
