package com.example.gerenciadorpagamentos;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.gerenciadorpagamentos.Cliente;
import com.example.gerenciadorpagamentos.DatabaseHelper;
//import com.exemplo.gerenciadorpagamentos.database.DatabaseHelper;
//import com.exemplo.gerenciadorpagamentos.model.Cliente;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ListaClientesActivity extends AppCompatActivity {

    private ListView listViewClientes;
    private DatabaseHelper dbHelper;
    private List<Cliente> listaClientes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista_clientes);

        dbHelper = new DatabaseHelper(this);
        listViewClientes = findViewById(R.id.listViewClientes);

        carregarClientes();
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarClientes();
    }

    private void carregarClientes() {
        listaClientes = dbHelper.obterTodosClientes();

        if (listaClientes.isEmpty()) {
            Toast.makeText(this, "Nenhum cliente cadastrado", Toast.LENGTH_SHORT).show();
            return;
        }

        ArrayAdapter<Cliente> adapter = new ArrayAdapter<Cliente>(
                this,
                R.layout.list_item_cliente,
                R.id.txtNome,
                listaClientes
        ) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);

                Cliente cliente = listaClientes.get(position);

                TextView txtNome = view.findViewById(R.id.txtNome);
                TextView txtTelefone = view.findViewById(R.id.txtTelefone);
                TextView txtVencimento = view.findViewById(R.id.txtVencimento);
                Button btnEditar = view.findViewById(R.id.btnEditar);
                Button btnDeletar = view.findViewById(R.id.btnDeletar);
                Button btnWhatsApp = view.findViewById(R.id.btnWhatsApp);

                txtNome.setText(cliente.getNome());
                txtTelefone.setText("Tel: " + cliente.getTelefone());
                txtVencimento.setText("Vencimento: " + cliente.getDataVencimento() +
                        " - R$ " + String.format("%.2f", cliente.getValorPagamento()));

                if (verificarVencimentoProximo(cliente.getDataVencimento())) {
                    txtVencimento.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                }

                btnEditar.setOnClickListener(v -> {
                    Intent intent = new Intent(ListaClientesActivity.this, MainActivity.class);
                    intent.putExtra("cliente_id", cliente.getId());
                    startActivity(intent);
                });

                btnDeletar.setOnClickListener(v -> {
                    confirmarDelecao(cliente);
                });

                btnWhatsApp.setOnClickListener(v -> {
                    mostrarOpcoesWhatsApp(cliente);
                });

                return view;
            }
        };

        listViewClientes.setAdapter(adapter);
    }

    private boolean verificarVencimentoProximo(String dataVencimento) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            Date dataVenc = sdf.parse(dataVencimento);

            Calendar hoje = Calendar.getInstance();
            Calendar vencimento = Calendar.getInstance();
            vencimento.setTime(dataVenc);

            long diferenca = vencimento.getTimeInMillis() - hoje.getTimeInMillis();
            long dias = diferenca / (1000 * 60 * 60 * 24);

            return dias >= 0 && dias <= 3;

        } catch (ParseException e) {
            return false;
        }
    }

    private void confirmarDelecao(Cliente cliente) {
        new AlertDialog.Builder(this)
                .setTitle("Confirmar Exclusão")
                .setMessage("Deseja realmente excluir " + cliente.getNome() + "?")
                .setPositiveButton("Sim", (dialog, which) -> {
                    dbHelper.deletarCliente(cliente.getId());
                    Toast.makeText(this, "Cliente excluído!", Toast.LENGTH_SHORT).show();
                    carregarClientes();
                })
                .setNegativeButton("Não", null)
                .show();
    }

    private void mostrarOpcoesWhatsApp(Cliente cliente) {
        String[] opcoes = {"Enviar Info Pix", "Enviar Lembrete de Vencimento"};

        new AlertDialog.Builder(this)
                .setTitle("Escolha a mensagem")
                .setItems(opcoes, (dialog, which) -> {
                    if (which == 0) {
                        enviarMensagemWhatsApp(cliente, "pix");
                    } else {
                        enviarMensagemWhatsApp(cliente, "vencimento");
                    }
                })
                .show();
    }

    private void enviarMensagemWhatsApp(Cliente cliente, String tipo) {
        String mensagem;

        if (tipo.equals("pix")) {
            mensagem = "Olá " + cliente.getNome() + "!\n\n" +
                    "Aqui estão as informações para pagamento via Pix:\n\n" +
                    "Chave Pix: " + cliente.getChavePix() + "\n" +
                    "Valor: R$ " + String.format("%.2f", cliente.getValorPagamento()) + "\n" +
                    "Vencimento: " + cliente.getDataVencimento() + "\n\n" +
                    "Obrigado!";
        } else {
            mensagem = "Olá " + cliente.getNome() + "!\n\n" +
                    "Lembrete: Seu pagamento vence em " + cliente.getDataVencimento() + "\n" +
                    "Valor: R$ " + String.format("%.2f", cliente.getValorPagamento()) + "\n\n" +
                    "Chave Pix: " + cliente.getChavePix() + "\n\n" +
                    "Por favor, efetue o pagamento para evitar atrasos!";
        }

        String telefone = cliente.getTelefone().replaceAll("[^0-9]", "");

        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            String url = "https://api.whatsapp.com/send?phone=55" + telefone +
                    "&text=" + android.net.Uri.encode(mensagem);
            intent.setData(android.net.Uri.parse(url));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Erro ao abrir WhatsApp", Toast.LENGTH_SHORT).show();
        }
    }
}