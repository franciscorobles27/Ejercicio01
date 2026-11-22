package com.robles.spytech
import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import android.widget.TextView
class GpsActivity:BaseActivity(),LocationListener {
 private lateinit var lm:LocationManager; private lateinit var coords:TextView; private lateinit var status:TextView
 private val requestPermission=registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { if(it.values.any{ok->ok}) startGps() else status.text="Permiso denegado. Actívalo en ajustes." }
 override fun onCreate(savedInstanceState:Bundle?) { super.onCreate(savedInstanceState); heading("LOCALIZADOR SECRETO","GPS  /  MISIÓN 03")
 coords=value("Coordenadas");status=value("Estado de ubicación"); info("Solicita tu posición actual. Es posible que tarde unos segundos y que necesites estar cerca de una ventana o al aire libre.")
 lm=getSystemService(LOCATION_SERVICE) as LocationManager
 action("⌖   OBTENER MI UBICACIÓN") { checkPermission() }
 }
 private fun checkPermission(){ if(ContextCompat.checkSelfPermission(this,Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(this,Manifest.permission.ACCESS_COARSE_LOCATION)==PackageManager.PERMISSION_GRANTED) startGps() else requestPermission.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_COARSE_LOCATION)) }
 @Suppress("MissingPermission") private fun startGps(){ try { val provider=when { lm.isProviderEnabled(LocationManager.GPS_PROVIDER)->LocationManager.GPS_PROVIDER; lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)->LocationManager.NETWORK_PROVIDER; else -> null }
 if(provider==null){status.text="Activa la ubicación del teléfono";return}
 status.text="Buscando señal...";lm.getLastKnownLocation(provider)?.let{onLocationChanged(it)};lm.requestLocationUpdates(provider,1500L,1f,this)
 }catch(e:Exception){status.text="No se pudo obtener ubicación: ${e.localizedMessage}"} }
 override fun onLocationChanged(location:Location){coords.text="LAT: ${"%.6f".format(java.util.Locale.US,location.latitude)}\nLON: ${"%.6f".format(java.util.Locale.US,location.longitude)}";status.text="Precisión aprox.: ${"%.0f".format(java.util.Locale.US,location.accuracy)} m\nProveedor: ${location.provider}"}
 override fun onPause(){super.onPause();lm.removeUpdates(this)}
}
