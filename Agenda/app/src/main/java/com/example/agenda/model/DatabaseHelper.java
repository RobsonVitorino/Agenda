package com.example.agenda.model;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

// Classe auxiliar: cria o banco SQLite e cuida das versões (migrations)
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "contatos.db";
    private static final int DB_VERSION = 2;

    public DatabaseHelper(@Nullable Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    // executado só na primeira vez, quando o banco ainda não existe
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE contato (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nome TEXT NOT NULL, " +
                "email TEXT, " +
                "telefone TEXT NOT NULL, " +
                "foto TEXT)");
    }

    // executado quando DB_VERSION aumenta: migra sem apagar os dados
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE contato ADD COLUMN foto TEXT");
        }
    }
}
