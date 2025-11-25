package com.example.gerenciadorpagamentos;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.gerenciadorpagamentos.Cliente;
import com.example.gerenciadorpagamentos.R;
//import com.exemplo.gerenciadorpagamentos.database.DatabaseHelper;
//import com.exemplo.gerenciadorpagamentos.model.Cliente;
import com.google.android.material.textfield.TextInputEditText;
import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    private TextInputEditText editNome, editTelefone, editChavePix,
            editValor, editDataVencimento, editHoraEnvio;
    private Button btnSalvar, btnLimpar, btnVerClientes, btnEnviarInfoPix;
    private DatabaseHelper dbHelper;
    private int clienteIdEmEdicao = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicializar banco de dados
        dbHelper = new DatabaseHelper(this);

        // Inicializar componentes
        inicializarComponentes();

        // Configurar listeners
        configurarListeners();

        // Verificar se está editando um cliente
        verificarEdicao();
    }

    private void inicializarComponentes() {
        editNome = findViewById(R.id.editNome);
        editTelefone = findViewById(R.id.editTelefone);
        editChavePix = findViewById(R.id.editChavePix);
        editValor = findViewById(R.id.editValor);
        editDataVencimento = findViewById(R.id.editDataVencimento);
        editHoraEnvio = findViewById(R.id.editHoraEnvio);

        btnSalvar = findViewById(R.id.btnSalvar);
        btnLimpar = findViewById(R.id.btnLimpar);
        btnVerClientes = findViewById(R.id.btnVerClientes);
        btnEnviarInfoPix = findViewById(R.id.btnEnviarInfoPix);
    }

    private void configurarListeners() {
        // Botão Salvar
        btnSalvar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                salvarCliente();
            }
        });

        // Botão Limpar
        btnLimpar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                limparCampos();
            }
        });

        // Botão Ver Clientes
        btnVerClientes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, ListaClientesActivity.class);
                startActivity(intent);
            }
        });

        // Botão Enviar Info Pix
        btnEnviarInfoPix.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                enviarInfoPixParaTodos();
            }
        });

        // DatePicker para data de vencimento
        editDataVencimento.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mostrarDatePicker();
            }
        });

        // TimePicker para hora de envio
        editHoraEnvio.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mostrarTimePicker();
            }
        });
    }

    private void salvarCliente() {
        // Validar campos
        String nome = editNome.getText().toString().trim();
        String telefone = editTelefone.getText().toString().trim();
        String chavePix = editChavePix.getText().toString().trim();
        String valorStr = editValor.getText().toString().trim();
        String dataVencimento = editDataVencimento.getText().toString().trim();
        String horaEnvio = editHoraEnvio.getText().toString().trim();

        if (nome.isEmpty() || telefone.isEmpty() || chavePix.isEmpty() ||
                valorStr.isEmpty() || dataVencimento.isEmpty() || horaEnvio.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos!", Toast.LENGTH_SHORT).show();
            return;
        }

        double valor;
        try {
            valor = Double.parseDouble(valorStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Valor inválido!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Criar objeto Cliente
        Cliente cliente = new Cliente();
        cliente.setNome(nome);
        cliente.setTelefone(telefone);
        cliente.setChavePix(chavePix);
        cliente.setValorPagamento(valor);
        cliente.setDataVencimento(dataVencimento);
        cliente.setHoraEnvio(horaEnvio);

        // Salvar ou atualizar
        if (clienteIdEmEdicao == -1) {
            // Novo cliente
            long id = dbHelper.adicionarCliente(cliente);
            if (id > 0) {
                Toast.makeText(this, "Cliente salvo com sucesso!", Toast.LENGTH_SHORT).show();
                limparCampos();
            } else {
                Toast.makeText(this, "Erro ao salvar cliente!", Toast.LENGTH_SHORT).show();
            }
        } else {
            // Atualizar cliente existente
            cliente.setId(clienteIdEmEdicao);
            int linhas = dbHelper.atualizarCliente(cliente);
            if (linhas > 0) {
                Toast.makeText(this, "Cliente atualizado com sucesso!", Toast.LENGTH_SHORT).show();
                clienteIdEmEdicao = -1;
                btnSalvar.setText("Salvar");
                limparCampos();
                finish(); // Voltar para lista
            } else {
                Toast.makeText(this, "Erro ao atualizar cliente!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void limparCampos() {
        editNome.setText("");
        editTelefone.setText("");
        editChavePix.setText("");
        editValor.setText("");
        editDataVencimento.setText("");
        editHoraEnvio.setText("");
        clienteIdEmEdicao = -1;
        btnSalvar.setText("Salvar");
    }

    private void mostrarDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int ano = calendar.get(Calendar.YEAR);
        int mes = calendar.get(Calendar.MONTH);
        int dia = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    String data = String.format("%02d/%02d/%04d", dayOfMonth, month + 1, year);
                    editDataVencimento.setText(data);
                },
                ano, mes, dia
        );
        datePickerDialog.show();
    }

    private void mostrarTimePicker() {
        Calendar calendar = Calendar.getInstance();
        int hora = calendar.get(Calendar.HOUR_OF_DAY);
        int minuto = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    String time = String.format("%02d:%02d", hourOfDay, minute);
                    editHoraEnvio.setText(time);
                },
                hora, minuto, true
        );
        timePickerDialog.show();
    }

    private void verificarEdicao() {
        Intent intent = getIntent();
        if (intent.hasExtra("cliente_id")) {
            clienteIdEmEdicao = intent.getIntExtra("cliente_id", -1);
            Cliente cliente = dbHelper.obterCliente(clienteIdEmEdicao);

            if (cliente != null) {
                editNome.setText(cliente.getNome());
                editTelefone.setText(cliente.getTelefone());
                editChavePix.setText(cliente.getChavePix());
                editValor.setText(String.valueOf(cliente.getValorPagamento()));
                editDataVencimento.setText(cliente.getDataVencimento());
                editHoraEnvio.setText(cliente.getHoraEnvio());
                btnSalvar.setText("Atualizar");
            }
        }
    }

    private void enviarInfoPixParaTodos() {
        java.util.List<Cliente> clientes = dbHelper.obterTodosClientes();

        if (clientes.isEmpty()) {
            Toast.makeText(this, "Nenhum cliente cadastrado!", Toast.LENGTH_SHORT).show();
            return;
        }

        int enviados = 0;
        for (Cliente cliente : clientes) {
            enviarMensagemWhatsApp(cliente, "pix");
            enviados++;
        }

        Toast.makeText(this, "Informações enviadas para " + enviados + " clientes!",
                Toast.LENGTH_LONG).show();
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
                    "Chave Pix: " + cliente.getChavePix();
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