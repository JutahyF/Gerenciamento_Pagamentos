package com.example.gerenciadorpagamentos;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.gerenciadorpagamentos.Cliente;
//import com.exemplo.gerenciadorpagamentos.model.Cliente;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "gerenciador_pagamentos.db";
    private static final int DATABASE_VERSION = 1;

    // Nome da tabela
    private static final String TABLE_CLIENTES = "clientes";

    // Colunas da tabela
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_NOME = "nome";
    private static final String COLUMN_TELEFONE = "telefone";
    private static final String COLUMN_CHAVE_PIX = "chave_pix";
    private static final String COLUMN_DATA_VENCIMENTO = "data_vencimento";
    private static final String COLUMN_HORA_ENVIO = "hora_envio";
    private static final String COLUMN_VALOR = "valor_pagamento";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE " + TABLE_CLIENTES + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_NOME + " TEXT,"
                + COLUMN_TELEFONE + " TEXT,"
                + COLUMN_CHAVE_PIX + " TEXT,"
                + COLUMN_DATA_VENCIMENTO + " TEXT,"
                + COLUMN_HORA_ENVIO + " TEXT,"
                + COLUMN_VALOR + " REAL"
                + ")";
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CLIENTES);
        onCreate(db);
    }

    // CREATE - Adicionar cliente
    public long adicionarCliente(Cliente cliente) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_NOME, cliente.getNome());
        values.put(COLUMN_TELEFONE, cliente.getTelefone());
        values.put(COLUMN_CHAVE_PIX, cliente.getChavePix());
        values.put(COLUMN_DATA_VENCIMENTO, cliente.getDataVencimento());
        values.put(COLUMN_HORA_ENVIO, cliente.getHoraEnvio());
        values.put(COLUMN_VALOR, cliente.getValorPagamento());

        long id = db.insert(TABLE_CLIENTES, null, values);
        db.close();
        return id;
    }

    // READ - Obter todos os clientes
    public List<Cliente> obterTodosClientes() {
        List<Cliente> listaClientes = new ArrayList<>();
        String query = "SELECT * FROM " + TABLE_CLIENTES;

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                Cliente cliente = new Cliente();
                cliente.setId(cursor.getInt(0));
                cliente.setNome(cursor.getString(1));
                cliente.setTelefone(cursor.getString(2));
                cliente.setChavePix(cursor.getString(3));
                cliente.setDataVencimento(cursor.getString(4));
                cliente.setHoraEnvio(cursor.getString(5));
                cliente.setValorPagamento(cursor.getDouble(6));

                listaClientes.add(cliente);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return listaClientes;
    }

    // READ - Obter cliente por ID
    public Cliente obterCliente(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_CLIENTES, null, COLUMN_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null);

        Cliente cliente = null;
        if (cursor != null && cursor.moveToFirst()) {
            cliente = new Cliente();
            cliente.setId(cursor.getInt(0));
            cliente.setNome(cursor.getString(1));
            cliente.setTelefone(cursor.getString(2));
            cliente.setChavePix(cursor.getString(3));
            cliente.setDataVencimento(cursor.getString(4));
            cliente.setHoraEnvio(cursor.getString(5));
            cliente.setValorPagamento(cursor.getDouble(6));
            cursor.close();
        }

        db.close();
        return cliente;
    }

    // UPDATE - Atualizar cliente
    public int atualizarCliente(Cliente cliente) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_NOME, cliente.getNome());
        values.put(COLUMN_TELEFONE, cliente.getTelefone());
        values.put(COLUMN_CHAVE_PIX, cliente.getChavePix());
        values.put(COLUMN_DATA_VENCIMENTO, cliente.getDataVencimento());
        values.put(COLUMN_HORA_ENVIO, cliente.getHoraEnvio());
        values.put(COLUMN_VALOR, cliente.getValorPagamento());

        int linhasAfetadas = db.update(TABLE_CLIENTES, values, COLUMN_ID + "=?",
                new String[]{String.valueOf(cliente.getId())});
        db.close();
        return linhasAfetadas;
    }

    // DELETE - Deletar cliente
    public void deletarCliente(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_CLIENTES, COLUMN_ID + "=?",
                new String[]{String.valueOf(id)});
        db.close();
    }
}