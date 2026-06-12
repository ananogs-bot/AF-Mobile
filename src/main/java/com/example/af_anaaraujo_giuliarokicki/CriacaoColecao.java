package com.example.af_anaaraujo_giuliarokicki;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.HashMap;
import java.util.Map;
import com.google.firebase.firestore.FirebaseFirestore;

public class CriacaoColecao extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_criacao_colecao);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button btnCriar = findViewById(R.id.btnCriar);

        btnCriar.setOnClickListener(v -> {

            FirebaseFirestore db = FirebaseFirestore.getInstance();

            Map<String, Object> viagem = new HashMap<>();
            viagem.put("titulo", "Teste");
            viagem.put("descricao", "Primeira viagem");
            viagem.put("categoria", "Lazer");
            viagem.put("temperatura", 25);
            viagem.put("latitude", -23.5);
            viagem.put("longitude", -46.6);
            viagem.put("favorito", false);

            db.collection("viagens")
                    .add(viagem)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(this,
                                "Documento criado!",
                                Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this,
                                "Erro: " + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    });
        });

    }
}