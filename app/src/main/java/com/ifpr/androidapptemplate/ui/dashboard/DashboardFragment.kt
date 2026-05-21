package com.ifpr.androidapptemplate.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.ifpr.androidapptemplate.R
import com.ifpr.androidapptemplate.baseclasses.Item

class DashboardFragment : Fragment() {

    private lateinit var enderecoEditText: EditText
    private lateinit var descricaoEditText: EditText
    private lateinit var dataEditText: EditText
    private lateinit var prioridadeEditText: EditText
    private lateinit var salvarButton: Button

    private lateinit var databaseReference: DatabaseReference
    private lateinit var auth: FirebaseAuth

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(R.layout.fragment_dashboard, container, false)

        // 🔹 Campos
        enderecoEditText = view.findViewById(R.id.enderecoItemEditText)
        descricaoEditText = view.findViewById(R.id.editDescricao)
        dataEditText = view.findViewById(R.id.editData)
        prioridadeEditText = view.findViewById(R.id.editPrioridade)
        salvarButton = view.findViewById(R.id.salvarItemButton)

        auth = FirebaseAuth.getInstance()

        // 🔹 Clique do botão
        salvarButton.setOnClickListener {
            salvarItem()
        }

        return view
    }

    private fun salvarItem() {

        val titulo = enderecoEditText.text.toString().trim()
        val descricao = descricaoEditText.text.toString().trim()
        val data = dataEditText.text.toString().trim()
        val prioridade = prioridadeEditText.text.toString().trim()

        if (titulo.isEmpty() || descricao.isEmpty() || data.isEmpty() || prioridade.isEmpty()) {
            Toast.makeText(context, "Preencha todos os campos", Toast.LENGTH_SHORT).show()
            return
        }

        val itemId = databaseReference.push().key

        val item = Item(
            itemId,
            titulo,
            descricao,
            data,
            prioridade
        )

        saveItemIntoDatabase(item)
    }

    private fun saveItemIntoDatabase(item: Item) {

        databaseReference = FirebaseDatabase.getInstance().getReference("itens")

        val itemId = item.id

        if (itemId != null) {

            databaseReference
                .child(auth.uid.toString())
                .child(itemId)
                .setValue(item)

                .addOnSuccessListener {

                    Toast.makeText(
                        context,
                        "Meta cadastrada com sucesso!",
                        Toast.LENGTH_SHORT
                    ).show()

                    requireActivity().supportFragmentManager.popBackStack()
                }

                .addOnFailureListener {

                    Toast.makeText(
                        context,
                        "Erro ao salvar meta",
                        Toast.LENGTH_SHORT
                    ).show()
                }

        } else {

            Toast.makeText(
                context,
                "Erro ao gerar ID",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}