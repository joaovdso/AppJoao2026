package com.ifpr.androidapptemplate.ui.home

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.ifpr.androidapptemplate.R
import com.ifpr.androidapptemplate.baseclasses.Item
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale


class HomeFragment : Fragment() {

    private val LAT_FOCO = -24.3374
    private val LNG_FOCO = -50.6567

    private lateinit var currentAddressTextView: TextView
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback
    private lateinit var locationRequest: LocationRequest

    private var timer: CountDownTimer? = null
    private var emZonaDeFoco = true

    companion object {
        private const val LOCATION_PERMISSION_REQUEST_CODE = 1
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(R.layout.fragment_home, container, false)

        inicializaGerenciamentoLocalizacao(view)

        val containerItens = view.findViewById<LinearLayout>(R.id.itemContainer)
        carregarItensMarketplace(containerItens)

        return view
    }

    private fun inicializaGerenciamentoLocalizacao(view: View) {
        currentAddressTextView = view.findViewById(R.id.currentAddressTextView)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())

        if (ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestLocationPermission()
        } else {
            getCurrentLocation()
        }
    }

    private fun requestLocationPermission() {
        requestPermissions(
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
            LOCATION_PERMISSION_REQUEST_CODE
        )
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getCurrentLocation()
            } else {
                Snackbar.make(requireView(), "Permissão negada", Snackbar.LENGTH_LONG).show()
            }
        }
    }

    private fun getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) return

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                locationResult.lastLocation?.let {
                    displayAddress(it)
                }
            }
        }

        locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            30000
        ).build()

        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            locationCallback,
            Looper.getMainLooper()
        )
    }

    private fun displayAddress(location: Location) {

        val geocoder = Geocoder(requireContext(), Locale.getDefault())

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)

                val endereco = addresses?.firstOrNull()?.getAddressLine(0)
                    ?: "Endereço não encontrado"

                val distancia = FloatArray(1)

                Location.distanceBetween(
                    location.latitude,
                    location.longitude,
                    LAT_FOCO,
                    LNG_FOCO,
                    distancia
                )

                val metros = distancia[0]

                val mensagemFoco = when {
                    metros < 1000 -> {
                        emZonaDeFoco = true
                        "🏠 Zona de foco ideal!"
                    }
                    metros < 5000 -> {
                        emZonaDeFoco = true
                        "📍 Próximo da zona de foco"
                    }
                    else -> {
                        // ❌ FORA DA ZONA → PARA TIMER
                        if (emZonaDeFoco) {
                            pararTimerPorFuga()
                        }
                        emZonaDeFoco = false
                        "🌍 Fora da zona de foco"
                    }
                }

                withContext(Dispatchers.Main) {
                    currentAddressTextView.text = "$endereco\n\n$mensagemFoco"
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    currentAddressTextView.text = "Erro ao obter localização"
                }
            }
        }
    }

    // 🚨 PARA O TIMER AUTOMATICAMENTE
    private fun pararTimerPorFuga() {
        timer?.cancel()
        timer = null

        requireActivity().runOnUiThread {
            Toast.makeText(
                context,
                "Você saiu da zona de foco! Timer resetado.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun carregarItensMarketplace(container: LinearLayout) {
        val databaseRef = FirebaseDatabase.getInstance().getReference("itens")

        databaseRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                container.removeAllViews()

                for (userSnapshot in snapshot.children) {
                    for (itemSnapshot in userSnapshot.children) {

                        val item = itemSnapshot.getValue(Item::class.java) ?: continue

                        val itemView = LayoutInflater.from(container.context)
                            .inflate(R.layout.item_template, container, false)

                        val enderecoView = itemView.findViewById<TextView>(R.id.item_endereco)

                        enderecoView.text = """
Meta: ${item.titulo}
Descrição: ${item.descricao}
Data: ${item.data}
Prioridade: ${item.prioridade}
                        """.trimIndent()

                        // 🔥 CLICK NA META = INICIAR FOCO
                        itemView.setOnClickListener {
                            iniciarTimerFoco(item.titulo ?: "Meta")
                        }
                        itemView.setOnClickListener {

                            val intent = Intent(
                                container.context,
                                DetalhesItemActivity::class.java
                            )

                            intent.putExtra("titulo", item.titulo)
                            intent.putExtra("descricao", item.descricao)
                            intent.putExtra("data", item.data)
                            intent.putExtra("prioridade", item.prioridade)

                            container.context.startActivity(intent)
                        }
                        container.addView(itemView)
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(container.context, "Erro ao carregar dados", Toast.LENGTH_SHORT).show()
            }
        })
    }

    // ⏱️ TIMER DE FOCO (25 MIN)
    private fun iniciarTimerFoco(nomeMeta: String) {

        if (!emZonaDeFoco) {
            Toast.makeText(context, "Você está fora da zona de foco!", Toast.LENGTH_SHORT).show()
            return
        }

        timer?.cancel()

        timer = object : CountDownTimer(1500000, 1000) { // 25 min
            override fun onTick(millisUntilFinished: Long) {
                val minutos = millisUntilFinished / 1000 / 60
                val segundos = (millisUntilFinished / 1000) % 60

                currentAddressTextView.text =
                    "Foco em: $nomeMeta\n⏱️ ${minutos}:${String.format("%02d", segundos)}"
            }

            override fun onFinish() {
                Toast.makeText(context, "Meta concluída! 🎉", Toast.LENGTH_LONG).show()
            }
        }.start()
    }
}