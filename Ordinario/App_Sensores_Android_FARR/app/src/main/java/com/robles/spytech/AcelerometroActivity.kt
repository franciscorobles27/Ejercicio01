package com.robles.spytech
import android.hardware.*
import android.os.Bundle
import android.widget.TextView
import kotlin.math.sqrt
class AcelerometroActivity:BaseActivity(),SensorEventListener {
 private lateinit var sm:SensorManager; private var sensor:Sensor?=null; private lateinit var axes:TextView; private lateinit var state:TextView
 override fun onCreate(savedInstanceState:Bundle?) { super.onCreate(savedInstanceState); heading("DETECTOR DE MOVIMIENTO","ACELERÓMETRO  /  MISIÓN 01")
 axes=value("Ejes X · Y · Z (m/s²)"); state=value("Estado del movimiento"); info("Mueve o sacude el celular. El acelerómetro mide la aceleración, incluida la gravedad.")
 sm=getSystemService(SENSOR_SERVICE) as SensorManager; sensor=sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
 if(sensor==null) state.text="Sensor no disponible en este dispositivo"
 }
 override fun onResume(){super.onResume();sensor?.let{sm.registerListener(this,it,SensorManager.SENSOR_DELAY_UI)}}
 override fun onPause(){super.onPause();sm.unregisterListener(this)}
 override fun onAccuracyChanged(sensor:Sensor?,accuracy:Int){}
 override fun onSensorChanged(event:SensorEvent){val (x,y,z)=event.values.toList(); axes.text="X: ${fmt(x)}   Y: ${fmt(y)}   Z: ${fmt(z)}"; val total=sqrt(x*x+y*y+z*z); state.text=when { total>17 -> "⚠ MOVIMIENTO FUERTE"; total>12 -> "● MOVIMIENTO DETECTADO"; else -> "✓ MOVIMIENTO SUAVE / REPOSO" } }
}
