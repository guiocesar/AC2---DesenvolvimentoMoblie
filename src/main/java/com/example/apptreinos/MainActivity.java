package com.example.apptreinos;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ArrayAdapter;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.FirebaseApp;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText edtNomeTreino, edtData, edtDuracao;
    private Spinner spinnerTipo, spinnerIntensidade, spinnerFiltro;
    private CheckBox checkBoxConcluido;
    private Button btnSalvar, btnLimpar, btnFiltrar, btnConcluidos, btnTodos, btnTempoTotal;
    private TextView tvTempoTotal;
    private RecyclerView recyclerViewTreinos;

    private TreinoAdapter adapter;
    private List<Treino> listaTreinos = new ArrayList<>();

    private FirebaseHelper firebaseHelper;

    private Treino treinoEditando = null;
    private Calendar calendar;
    private SimpleDateFormat dateFormat;

    private String[] tiposAtividade = {"Musculação", "Corrida", "Caminhada", "Ciclismo", "Funcional"};
    private String[] intensidades = {"Leve", "Moderada", "Intensa"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inicializarViews();
        firebaseHelper = new FirebaseHelper();
        inicializarRecyclerView();
        configurarSpinners();
        configurarListenersBotoes();
        carregarTreinos();

        FirebaseApp.initializeApp(this);

        calendar = Calendar.getInstance();
        dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    }

    private void inicializarViews() {
        edtNomeTreino = findViewById(R.id.edtNomeTreino);
        edtData = findViewById(R.id.edtData);
        edtDuracao = findViewById(R.id.edtDuracao);
        spinnerTipo = findViewById(R.id.spinnerTipo);
        spinnerIntensidade = findViewById(R.id.spinnerIntensidade);
        spinnerFiltro = findViewById(R.id.spinnerFiltro);
        checkBoxConcluido = findViewById(R.id.checkBoxConcluido);
        btnSalvar = findViewById(R.id.btnSalvar);
        btnLimpar = findViewById(R.id.btnLimpar);
        btnFiltrar = findViewById(R.id.btnFiltrar);
        btnConcluidos = findViewById(R.id.btnConcluidos);
        btnTodos = findViewById(R.id.btnTodos);
        btnTempoTotal = findViewById(R.id.btnTempoTotal);
        tvTempoTotal = findViewById(R.id.tvTempoTotal);
        recyclerViewTreinos = findViewById(R.id.recyclerViewTreinos);

        edtData.setOnClickListener(v -> abrirDatePicker());
    }

    private void inicializarRecyclerView() {
        recyclerViewTreinos.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TreinoAdapter(listaTreinos, this);
        recyclerViewTreinos.setAdapter(adapter);

        adapter.setOnItemClickListener((treino, position) -> {
            carregarTreinoParaEdicao(treino);
        });

        adapter.setOnItemLongClickListener((treino, position) -> {
            exibirDialogoConfirmacaoDelecao(treino);
        });
    }

    private void configurarSpinners() {
        ArrayAdapter<String> adapterTipo = new ArrayAdapter<>(this, 
            android.R.layout.simple_spinner_item, tiposAtividade);
        adapterTipo.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTipo.setAdapter(adapterTipo);

        ArrayAdapter<String> adapterIntensidade = new ArrayAdapter<>(this, 
            android.R.layout.simple_spinner_item, intensidades);
        adapterIntensidade.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerIntensidade.setAdapter(adapterIntensidade);

        String[] filtros = new String[]{"Todos", "Musculação", "Corrida", "Caminhada", "Ciclismo", "Funcional"};
        ArrayAdapter<String> adapterFiltro = new ArrayAdapter<>(this, 
            android.R.layout.simple_spinner_item, filtros);
        adapterFiltro.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFiltro.setAdapter(adapterFiltro);
    }

    private void configurarListenersBotoes() {
        btnSalvar.setOnClickListener(v -> salvarTreino());
        btnLimpar.setOnClickListener(v -> limparFormulario());
        btnFiltrar.setOnClickListener(v -> filtrarPorTipo());
        btnConcluidos.setOnClickListener(v -> carregarTreinosConcluidos());
        btnTodos.setOnClickListener(v -> carregarTreinos());
        btnTempoTotal.setOnClickListener(v -> calcularTempoTotal());
    }

    private void abrirDatePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
            (view, year, month, dayOfMonth) -> {
                calendar.set(year, month, dayOfMonth);
                edtData.setText(dateFormat.format(calendar.getTime()));
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }

    private void salvarTreino() {
        if (!validarFormulario()) {
            return;
        }

        String nome = edtNomeTreino.getText().toString().trim();
        String tipoAtividade = spinnerTipo.getSelectedItem().toString();
        String data = edtData.getText().toString().trim();
        int duracao = Integer.parseInt(edtDuracao.getText().toString().trim());
        String intensidade = spinnerIntensidade.getSelectedItem().toString();
        boolean concluido = checkBoxConcluido.isChecked();

        Treino treino = new Treino(nome, tipoAtividade, data, duracao, intensidade, concluido);

        if (treinoEditando == null) {
            firebaseHelper.salvarTreino(treino, new FirebaseHelper.OnOperationListener() {
                @Override
                public void onSuccess(String message) {
                    Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show();
                    limparFormulario();
                    carregarTreinos();
                }

                @Override
                public void onError(String error) {
                    Toast.makeText(MainActivity.this, error, Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            treino.setId(treinoEditando.getId());
            treino.setTimestamp(treinoEditando.getTimestamp());
            firebaseHelper.atualizarTreino(treino, new FirebaseHelper.OnOperationListener() {
                @Override
                public void onSuccess(String message) {
                    Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show();
                    limparFormulario();
                    carregarTreinos();
                }

                @Override
                public void onError(String error) {
                    Toast.makeText(MainActivity.this, error, Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private boolean validarFormulario() {
        String nome = edtNomeTreino.getText().toString().trim();
        String data = edtData.getText().toString().trim();
        String duracao = edtDuracao.getText().toString().trim();

        if (nome.isEmpty()) {
            Toast.makeText(this, "Nome do treino não pode estar vazio", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (data.isEmpty()) {
            Toast.makeText(this, "Data do treino não pode estar vazia", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (duracao.isEmpty()) {
            Toast.makeText(this, "Duração não pode estar vazia", Toast.LENGTH_SHORT).show();
            return false;
        }

        try {
            int duraçaoInt = Integer.parseInt(duracao);
            if (duraçaoInt <= 0) {
                Toast.makeText(this, "Duração deve ser maior que zero", Toast.LENGTH_SHORT).show();
                return false;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Duração deve ser um número válido", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private void limparFormulario() {
        edtNomeTreino.setText("");
        edtData.setText("");
        edtDuracao.setText("");
        spinnerTipo.setSelection(0);
        spinnerIntensidade.setSelection(0);
        checkBoxConcluido.setChecked(false);
        treinoEditando = null;
        btnSalvar.setText("Salvar");
    }

    private void carregarTreinoParaEdicao(Treino treino) {
        edtNomeTreino.setText(treino.getNome());
        edtData.setText(treino.getData());
        edtDuracao.setText(String.valueOf(treino.getDuracao()));
        checkBoxConcluido.setChecked(treino.isConcluido());

        for (int i = 0; i < tiposAtividade.length; i++) {
            if (tiposAtividade[i].equals(treino.getTipoAtividade())) {
                spinnerTipo.setSelection(i);
                break;
            }
        }

        for (int i = 0; i < intensidades.length; i++) {
            if (intensidades[i].equals(treino.getIntensidade())) {
                spinnerIntensidade.setSelection(i);
                break;
            }
        }

        treinoEditando = treino;
        btnSalvar.setText("Atualizar");
    }

    private void exibirDialogoConfirmacaoDelecao(Treino treino) {
        new AlertDialog.Builder(this)
            .setTitle("Confirmar Exclusão")
            .setMessage("Deseja realmente deletar o treino \"" + treino.getNome() + "\"?")
            .setPositiveButton("Sim", (dialog, which) -> deletarTreino(treino))
            .setNegativeButton("Não", null)
            .show();
    }

    private void deletarTreino(Treino treino) {
        firebaseHelper.deletarTreino(treino.getId(), new FirebaseHelper.OnOperationListener() {
            @Override
            public void onSuccess(String message) {
                Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show();
                carregarTreinos();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(MainActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void carregarTreinos() {
        firebaseHelper.carregarTodosTreinos(new FirebaseHelper.OnTreinosLoadedListener() {
            @Override
            public void onTreinosLoaded(List<Treino> treinos) {
                listaTreinos.clear();
                listaTreinos.addAll(treinos);
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(MainActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filtrarPorTipo() {
        String tipoSelecionado = spinnerFiltro.getSelectedItem().toString();

        if (tipoSelecionado.equals("Todos")) {
            carregarTreinos();
        } else {
            firebaseHelper.carregarTreinosPorTipo(tipoSelecionado, 
                new FirebaseHelper.OnTreinosLoadedListener() {
                    @Override
                    public void onTreinosLoaded(List<Treino> treinos) {
                        listaTreinos.clear();
                        listaTreinos.addAll(treinos);
                        adapter.notifyDataSetChanged();
                        Toast.makeText(MainActivity.this, 
                            "Filtrado: " + treinos.size() + " treino(s)", 
                            Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onError(String error) {
                        Toast.makeText(MainActivity.this, error, Toast.LENGTH_SHORT).show();
                    }
                });
        }
    }

    private void carregarTreinosConcluidos() {
        firebaseHelper.carregarTreinosConcluidos(new FirebaseHelper.OnTreinosLoadedListener() {
            @Override
            public void onTreinosLoaded(List<Treino> treinos) {
                listaTreinos.clear();
                listaTreinos.addAll(treinos);
                adapter.notifyDataSetChanged();
                Toast.makeText(MainActivity.this, 
                    "Treinos concluídos: " + treinos.size(), 
                    Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(MainActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void calcularTempoTotal() {
        int totalMinutos = 0;
        for (Treino treino : listaTreinos) {
            totalMinutos += treino.getDuracao();
        }

        int horas = totalMinutos / 60;
        int minutos = totalMinutos % 60;

        String mensagem = "Total: " + horas + "h " + minutos + "min";
        tvTempoTotal.setText(mensagem);
        Toast.makeText(this, mensagem, Toast.LENGTH_SHORT).show();
    }
}
