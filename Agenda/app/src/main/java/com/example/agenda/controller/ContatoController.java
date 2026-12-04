package com.example.agenda.controller;

import android.content.Context;

import com.example.agenda.model.Contato;
import com.example.agenda.model.ContatoDAO;

import java.util.List;

// Controller: intermediário entre as telas (View) e o banco (Model)
public class ContatoController {

    private final ContatoDAO contatoDAO;

    public ContatoController(Context context) {
        contatoDAO = new ContatoDAO(context);
        contatoDAO.open();
    }

    public long adicionarContato(String nome, String email, String telefone, String foto) {
        return contatoDAO.adicionarContato(new Contato(nome, email, telefone, foto));
    }

    public List<Contato> listarContatos() {
        return contatoDAO.listarContatos();
    }

    public int atualizarContato(int id, String nome, String email, String telefone, String foto) {
        return contatoDAO.atualizarContato(new Contato(id, nome, email, telefone, foto));
    }

    public void apagarContato(int id) {
        contatoDAO.apagarContato(id);
    }

    public void close() {
        contatoDAO.close();
    }
}
