package com.example.agenda;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.agenda.controller.ContatoController;
import com.example.agenda.model.Contato;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ListView listView;
    private FloatingActionButton fabAdicionar;
    private List<Contato> contatos;
    private ContatoController controller;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        controller = new ContatoController(this);
        inicializarViews();
        configurarListeners();
    }

    private void inicializarViews() {
        listView = findViewById(R.id.listView);
        fabAdicionar = findViewById(R.id.fabAdicionar);
        listView.setEmptyView(findViewById(R.id.textVazio));

        // FAB: abre o formulário vazio (inserção)
        fabAdicionar.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AdicionarContatoActivity.class)));
    }

    private void carregarContatos() {
        contatos = controller.listarContatos();

        // ArrayAdapter: transforma a lista de Contatos em linhas da ListView (list_item.xml)
        ArrayAdapter<Contato> adapter = new ArrayAdapter<Contato>(this, R.layout.list_item, contatos) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                if (convertView == null) {
                    convertView = getLayoutInflater().inflate(R.layout.list_item, parent, false);
                }
                Contato contato = getItem(position);

                TextView textNome = convertView.findViewById(R.id.textNomeLista);
                TextView textTelefone = convertView.findViewById(R.id.textTelLista);
                ImageView imageFoto = convertView.findViewById(R.id.imageFotoLista);

                textNome.setText(contato.getNome());
                textTelefone.setText(contato.getTelefone());

                if (contato.getFoto() != null && !contato.getFoto().isEmpty()) {
                    imageFoto.setImageURI(Uri.parse(contato.getFoto()));
                } else {
                    imageFoto.setImageResource(android.R.drawable.ic_menu_myplaces);
                }
                return convertView;
            }
        };
        listView.setAdapter(adapter);
    }

    private void configurarListeners() {
        // clique curto: abre o formulário preenchido (alteração)
        listView.setOnItemClickListener((parent, view, position, id) -> {
            Contato contato = contatos.get(position);
            Intent intent = new Intent(MainActivity.this, AdicionarContatoActivity.class);
            intent.putExtra("contato", contato);
            startActivity(intent);
        });

        // clique longo: confirma e exclui
        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            Contato contato = contatos.get(position);
            new AlertDialog.Builder(this)
                    .setTitle("Confirmação de Exclusão")
                    .setMessage("Deseja realmente excluir o contato " + contato.getNome() + "?")
                    .setPositiveButton("Sim", (dialog, which) -> {
                        controller.apagarContato(contato.getId());
                        carregarContatos();
                        Toast.makeText(this, "Contato excluído", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Não", null)
                    .show();
            return true;
        });
    }

    // sempre que a tela principal volta a aparecer, recarrega a lista
    @Override
    protected void onResume() {
        super.onResume();
        carregarContatos();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        controller.close();
    }
}
