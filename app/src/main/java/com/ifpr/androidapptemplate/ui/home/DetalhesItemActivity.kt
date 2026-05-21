package com.ifpr.androidapptemplate.ui.home

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.ifpr.androidapptemplate.R

class DetalhesItemActivity : AppCompatActivity() {

    private lateinit var tituloTextView: TextView
    private lateinit var descricaoTextView: TextView
    private lateinit var dataTextView: TextView
    private lateinit var prioridadeTextView: TextView
    private lateinit var statusTextView: TextView
    private lateinit var motivacaoTextView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_detalhes_item2)

        // COMPONENTES
        tituloTextView = findViewById(R.id.textViewTituloDetalhe)
        descricaoTextView = findViewById(R.id.textViewDescricaoDetalhe)
        dataTextView = findViewById(R.id.textViewDataDetalhe)
        prioridadeTextView = findViewById(R.id.textViewPrioridadeDetalhe)
        statusTextView = findViewById(R.id.textViewStatusDetalhe)
        motivacaoTextView = findViewById(R.id.textViewMotivacao)

        // RECEBER DADOS
        val titulo = intent.getStringExtra("titulo")
        val descricao = intent.getStringExtra("descricao")
        val data = intent.getStringExtra("data")
        val prioridade = intent.getStringExtra("prioridade")

        // EXIBIR
        tituloTextView.text = titulo ?: "Meta sem título"

        descricaoTextView.text =
            "📝 ${descricao ?: "Sem descrição cadastrada"}"

        dataTextView.text =
            "📅 Data: ${data ?: "Não informada"}"

        prioridadeTextView.text =
            "🔥 Prioridade: ${prioridade ?: "Normal"}"

        statusTextView.text = "✅ Em andamento"

        motivacaoTextView.text =
            "Continue focado na sua meta 🚀"
    }
}