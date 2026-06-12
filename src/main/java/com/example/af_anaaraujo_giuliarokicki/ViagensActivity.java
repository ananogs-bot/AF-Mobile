package com.example.af_anaaraujo_giuliarokicki;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.Manifest;
import android.content.pm.PackageManager;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.core.app.ActivityCompat;


import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.Priority;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ViagensActivity extends AppCompatActivity {

    private FirebaseFirestore db;

    private EditText nome, descricao, data;
    private TextView latitude, longitude, clima, condicao, vento, endereco;
    private Spinner categorias, tipo;
    private Button salvar;
    private RecyclerView recyclerViagens;
    private List<Viagem> listaViagens = new ArrayList<>();
    private ViagemAdapter adapter;
    private Viagem viagemEditando = null;

    private FusedLocationProviderClient fusedLocationClient;
    private static final int LOCATION_PERMISSION_CODE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_viagens);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();

        endereco = findViewById(R.id.txtEndereco);
        latitude = findViewById(R.id.txtLatitude);
        longitude = findViewById(R.id.txtLongitude);

        nome = findViewById(R.id.edtVisita);
        descricao = findViewById(R.id.edtDescricao);
        data = findViewById(R.id.edtData);

        categorias = findViewById(R.id.spCategoria);
        ArrayAdapter<CharSequence> adapterCategoria = ArrayAdapter.createFromResource(this, R.array.opcoes_spCategoria, android.R.layout.simple_spinner_item);
        categorias.setAdapter(adapterCategoria);

        tipo = findViewById(R.id.spTipo);
        ArrayAdapter<CharSequence> adapterTipo = ArrayAdapter.createFromResource(this, R.array.opcoes_spTipo, android.R.layout.simple_spinner_item);
        tipo.setAdapter(adapterTipo);

        clima = findViewById(R.id.txtClima);
        condicao = findViewById(R.id.txtCondicao);
        vento = findViewById(R.id.txtVento);

        salvar = findViewById(R.id.btnSalvar);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);


        recyclerViagens = findViewById(R.id.recyclerViagens);
        recyclerViagens.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ViagemAdapter(listaViagens);
        recyclerViagens.setAdapter(adapter);
        findViewById(R.id.btnSalvar).setOnClickListener(v -> salvarViagem());
        obterLocalizacao();
        carregarViagens();


    }

    private void carregarViagens() {

        db.collection("viagens")
                .get()
                .addOnSuccessListener(query -> {
                    listaViagens.clear();

                    for (QueryDocumentSnapshot doc : query) {
                        Viagem viagem = doc.toObject(Viagem.class);
                        viagem.setId(doc.getId());
                        listaViagens.add(viagem);
                    }

                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Erro ao carregar viagens", Toast.LENGTH_SHORT).show();
                });

        adapter.setOnItemClickListener(viagem -> {
            nome.setText(viagem.getNome());
            descricao.setText(viagem.getDescricao());

            categorias.setSelection(
                    ((ArrayAdapter) categorias.getAdapter()).getPosition(viagem.getCategoria())
            );

            tipo.setSelection(
                    ((ArrayAdapter) tipo.getAdapter()).getPosition(viagem.getTipo())
            );

            data.setText(viagem.getData());
            endereco.setText(String.valueOf(viagem.getEndereco()));
            latitude.setText(String.valueOf(viagem.getLatitude()));
            longitude.setText(String.valueOf(viagem.getLongitude()));
            clima.setText(String.valueOf(viagem.getTemperatura()));
            condicao.setText(String.valueOf(viagem.getCondicaoTempo()));
            vento.setText(String.valueOf(viagem.getVento()));

            viagemEditando = viagem;
            salvar.setText("Atualizar Viagem");
        });
    }

    private void limparCampos() {
        nome.setText("");
        descricao.setText("");
        data.setText("");

        categorias.setSelection(0);
        tipo.setSelection(0);

        endereco.setText("");
        latitude.setText("");
        longitude.setText("");
        clima.setText("");
        condicao.setText("");
        vento.setText("");

        viagemEditando = null;
        salvar.setText("Salvar Viagem");
    }


    private void salvarViagem() {
        String nomeViagem = nome.getText().toString();
        String descricaoViagem = descricao.getText().toString();
        String categoriaViagem = categorias.getSelectedItem().toString();
        String tipoViagem = tipo.getSelectedItem().toString();
        String dataViagem = data.getText().toString();

        if (nomeViagem.isEmpty() || descricaoViagem.isEmpty() || dataViagem.isEmpty()) {
            Toast.makeText(this, "Preencha nome, descrição e data", Toast.LENGTH_LONG).show();
            return;
        }

        String latTexto = latitude.getText().toString();
        String lonTexto = longitude.getText().toString();
        String climaTexto = clima.getText().toString();
        String condTexto = condicao.getText().toString();
        String ventoTexto = vento.getText().toString();
        String endTexto = endereco.getText().toString();

        if (latTexto.isEmpty() || lonTexto.isEmpty() || climaTexto.isEmpty()
                || condTexto.isEmpty() || ventoTexto.isEmpty() || endTexto.isEmpty()) {
            Toast.makeText(this, "Aguarde localização e clima carregarem", Toast.LENGTH_SHORT).show();
            return;
        }

        double lat = Double.parseDouble(latTexto);
        double lon = Double.parseDouble(lonTexto);
        double temp = Double.parseDouble(climaTexto);
        String cond = condTexto;
        double vent = Double.parseDouble(ventoTexto);
        String end = endTexto;

        if (viagemEditando == null) {

            String idGerado = db.collection("viagens").document().getId();

            Viagem viagem = new Viagem(
                    idGerado,
                    null,
                    nomeViagem,
                    descricaoViagem,
                    categoriaViagem,
                    dataViagem,
                    end,
                    lat,
                    lon,
                    temp,
                    cond,
                    vent,
                    tipoViagem
            );

            db.collection("viagens")
                    .document(idGerado)
                    .set(viagem)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Viagem salva!", Toast.LENGTH_LONG).show();
                        limparCampos();
                        obterLocalizacao();
                        carregarViagens();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Erro ao salvar viagem", Toast.LENGTH_LONG).show();
                    });

        } else {
            viagemEditando.setNome(nomeViagem);
            viagemEditando.setDescricao(descricaoViagem);
            viagemEditando.setCategoria(categoriaViagem);
            viagemEditando.setTipo(tipoViagem);
            viagemEditando.setData(dataViagem);
            viagemEditando.setEndereco(end);
            viagemEditando.setTemperatura(temp);
            viagemEditando.setCondicaoTempo(cond);
            viagemEditando.setVento(vent);

            db.collection("viagens")
                    .document(viagemEditando.getId())
                    .set(viagemEditando)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Viagem atualizada!", Toast.LENGTH_LONG).show();
                        limparCampos();
                        obterLocalizacao();
                        carregarViagens();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Erro ao atualizar viagem", Toast.LENGTH_LONG).show();
                    });
        }
    }

    private void obterLocalizacao() {

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    },
                    LOCATION_PERMISSION_CODE
            );

            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {

                    if (location != null) {
                        double lat = location.getLatitude();
                        double lon = location.getLongitude();

                        latitude.setText(String.valueOf(lat));
                        longitude.setText(String.valueOf(lon));
                        buscarClima(lat, lon);
                        buscarEndereco(lat, lon);


                        Toast.makeText(this, "Localização obtida!", Toast.LENGTH_SHORT).show();

                    } else {
                        fusedLocationClient.getCurrentLocation(
                                Priority.PRIORITY_HIGH_ACCURACY,
                                null
                        ).addOnSuccessListener(currentLocation -> {

                            if (currentLocation != null) {
                                double lat = currentLocation.getLatitude();
                                double lon = currentLocation.getLongitude();

                                latitude.setText(String.valueOf(lat));
                                longitude.setText(String.valueOf(lon));
                                buscarClima(lat, lon);
                                buscarEndereco(lat, lon);

                                Toast.makeText(this, "Localização atual obtida!", Toast.LENGTH_SHORT).show();

                            } else {
                                Toast.makeText(this, "Localização veio vazia", Toast.LENGTH_LONG).show();
                            }
                        });
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Erro ao obter localização: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void buscarClima(double lat, double lon) {
        String url = "https://api.open-meteo.com/v1/forecast?latitude="
                + lat
                + "&longitude="
                + lon
                + "&current=temperature_2m,weather_code,wind_speed_10m";

        com.android.volley.RequestQueue queue =
                com.android.volley.toolbox.Volley.newRequestQueue(this);

        com.android.volley.toolbox.JsonObjectRequest request =
                new com.android.volley.toolbox.JsonObjectRequest(
                        com.android.volley.Request.Method.GET,
                        url,
                        null,
                        response -> {
                            try {
                                double temperatura = response
                                        .getJSONObject("current")
                                        .getDouble("temperature_2m");

                                int codigoCondicao = response
                                        .getJSONObject("current")
                                        .getInt("weather_code");

                                double velocidadeVento = response
                                        .getJSONObject("current")
                                        .getDouble("wind_speed_10m");

                                String descricaoClima;

                                switch (codigoCondicao) {
                                    case 0:
                                        descricaoClima = "Céu limpo";
                                        break;
                                    case 1:
                                    case 2:
                                    case 3:
                                        descricaoClima = "Parcialmente nublado";
                                        break;
                                    case 45:
                                    case 48:
                                        descricaoClima = "Neblina";
                                        break;
                                    case 51:
                                    case 53:
                                    case 55:
                                        descricaoClima = "Garoa";
                                        break;
                                    case 61:
                                    case 63:
                                    case 65:
                                        descricaoClima = "Chuva";
                                        break;
                                    default:
                                        descricaoClima = "Não identificado";
                                        break;
                                }

                                clima.setText(String.valueOf(temperatura));
                                condicao.setText(descricaoClima);
                                vento.setText(String.valueOf(velocidadeVento));

                            } catch (Exception e) {
                                Toast.makeText(this, "Erro ao ler clima", Toast.LENGTH_SHORT).show();
                            }
                        },
                        error -> {
                            Toast.makeText(this, "Erro ao buscar clima", Toast.LENGTH_SHORT).show();
                        }
                );

        queue.add(request);
    }

    private void buscarEndereco(double lat, double lon) {
        try {
            android.location.Geocoder geocoder =
                    new android.location.Geocoder(this);

            List<android.location.Address> enderecos =
                    geocoder.getFromLocation(lat, lon, 1);

            if (enderecos != null && !enderecos.isEmpty()) {
                android.location.Address address = enderecos.get(0);

                String cidade = address.getSubAdminArea();
                String estado = address.getAdminArea();

                endereco.setText(cidade + " - " + estado);
            } else {
                endereco.setText("Endereço não encontrado");
            }

        } catch (Exception e) {
            endereco.setText("Erro ao obter endereço");
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode,
                permissions,
                grantResults
        );

        if (requestCode == LOCATION_PERMISSION_CODE) {

            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                obterLocalizacao();

            } else {

                Toast.makeText(
                        this,
                        "Permissão de localização negada",
                        Toast.LENGTH_SHORT
                ).show();
            }
        }
    }


}