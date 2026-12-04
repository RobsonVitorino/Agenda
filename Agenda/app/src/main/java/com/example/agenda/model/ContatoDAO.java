package com.example.agenda.model;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

// DAO (Data Access Object): concentra todo o SQL da entidade Contato
public class ContatoDAO {

    private SQLiteDatabase database;
    private final DatabaseHelper databaseHelper;

    public ContatoDAO(Context context) {
        databaseHelper = new DatabaseHelper(context);
    }

    public void open() {
        database = databaseHelper.getWritableDatabase();
    }

    public void close() {
        databaseHelper.close();
    }

    private ContentValues toValues(Contato contato) {
        ContentValues values = new ContentValues();
        values.put("nome", contato.getNome());
        values.put("email", contato.getEmail());
        values.put("telefone", contato.getTelefone());
        values.put("foto", contato.getFoto());
        return values;
    }

    private Contato fromCursor(Cursor cursor) {
        Contato contato = new Contato();
        contato.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
        contato.setNome(cursor.getString(cursor.getColumnIndexOrThrow("nome")));
        contato.setEmail(cursor.getString(cursor.getColumnIndexOrThrow("email")));
        contato.setTelefone(cursor.getString(cursor.getColumnIndexOrThrow("telefone")));
        contato.setFoto(cursor.getString(cursor.getColumnIndexOrThrow("foto")));
        return contato;
    }

    // CREATE
    public long adicionarContato(Contato contato) {
        return database.insert("contato", null, toValues(contato));
    }

    // READ - todos, em ordem alfabética
    public List<Contato> listarContatos() {
        List<Contato> contatos = new ArrayList<>();
        Cursor cursor = database.query("contato", null, null, null, null, null, "nome ASC");
        if (cursor.moveToFirst()) {
            do {
                contatos.add(fromCursor(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return contatos;
    }

    // READ - um contato pelo id
    public Contato buscarContatoPorId(int id) {
        Cursor cursor = database.query("contato", null, "id=?",
                new String[]{String.valueOf(id)}, null, null, null);
        Contato contato = null;
        if (cursor.moveToFirst()) {
            contato = fromCursor(cursor);
        }
        cursor.close();
        return contato;
    }

    // UPDATE - o "?" é um parâmetro: evita SQL injection
    public int atualizarContato(Contato contato) {
        return database.update("contato", toValues(contato), "id=?",
                new String[]{String.valueOf(contato.getId())});
    }

    // DELETE
    public void apagarContato(int id) {
        database.delete("contato", "id=?", new String[]{String.valueOf(id)});
    }
}
