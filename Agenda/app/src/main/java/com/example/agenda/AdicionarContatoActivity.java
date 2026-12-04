package com.example.agenda;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.agenda.controller.ContatoController;
import com.example.agenda.model.Contato;

// Formulário usado tanto para INSERIR (vazio) quanto para ALTERAR (preenchido)
public class AdicionarContatoActivity extends AppCompatActivity {

    private EditText editNome, editEmail, editTelefone;
    private ImageView imageViewFoto;
    private ContatoController contatoController;

    private Contato contatoEmEdicao; // null = novo contato
    private String fotoUri = "";

    // abre a galeria/arquivos para escolher uma imagem
    private final ActivityResultLauncher<String[]> escolherFoto =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) {
                    // mantém a permissão de leitura mesmo depois de reiniciar o app
                    getContentResolver().takePersistableUriPermission(uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    fotoUri = uri.toString();
                    imageViewFoto.setImageURI(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_adicionar_contato);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        contatoController = new ContatoController(this);
        inicializarViews();
        carregarContatoParaEdicao();
    }

    private void inicializarViews() {
        Toolbar toolbar = findViewById(R.id.toolbar2);
        editNome = findViewById(R.id.editTextNome);
        editEmail = findViewById(R.id.editTextEmail);
        editTelefone = findViewById(R.id.editTextTelefone);
        imageViewFoto = findViewById(R.id.imageView);
        Button btnSalvar = findViewById(R.id.btnSalvar);
        Button btnSelecionarFoto = findViewById(R.id.btnSelecionarFoto);

        toolbar.setNavigationOnClickListener(v -> finish());
        btnSalvar.setOnClickListener(v -> salvarContato());
        btnSelecionarFoto.setOnClickListener(v -> escolherFoto.launch(new String[]{"image/*"}));
    }

    // se veio um contato pela Intent, preenche o formulário (modo alteração)
    private void carregarContatoParaEdicao() {
        contatoEmEdicao = (Contato) getIntent().getSerializableExtra("contato");
        if (contatoEmEdicao != null) {
            editNome.setText(contatoEmEdicao.getNome());
            editEmail.setText(contatoEmEdicao.getEmail());
            editTelefone.setText(contatoEmEdicao.getTelefone());
            if (contatoEmEdicao.getFoto() != null && !contatoEmEdicao.getFoto().isEmpty()) {
                fotoUri = contatoEmEdicao.getFoto();
                imageViewFoto.setImageURI(Uri.parse(fotoUri));
            }
        }
    }

    private void salvarContato() {
        String nome = editNome.getText().toString().trim();
        String email = editEmail.getText().toString().trim();
        String telefone = editTelefone.getText().toString().trim();

        // validação: nome e telefone são obrigatórios (NOT NULL no banco)
        if (nome.isEmpty() || telefone.isEmpty()) {
            Toast.makeText(this, "Nome e telefone são obrigatórios", Toast.LENGTH_SHORT).show();
            return;
        }

        if (contatoEmEdicao == null) {
            contatoController.adicionarContato(nome, email, telefone, fotoUri);
            Toast.makeText(this, "Contato adicionado com sucesso", Toast.LENGTH_SHORT).show();
        } else {
            contatoController.atualizarContato(contatoEmEdicao.getId(), nome, email, telefone, fotoUri);
            Toast.makeText(this, "Contato atualizado com sucesso", Toast.LENGTH_SHORT).show();
        }
        finish(); // volta para a lista (onResume recarrega)
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        contatoController.close();
    }
}
