package com.robles.spytech
import android.hardware.*
import android.os.Bundle
import android.widget.TextView
import kotlin.math.sqrt
class GiroscopioActivity:BaseActivity(),SensorEventListener {
 private lateinit var sm:SensorManager; private var sensor:Sensor?=null; private lateinit var axes:TextView; private lateinit var state:TextView
 override fun onCreate(savedInstanceState:Bundle?) { super.onCreate(savedInstanceState); heading("DETECTOR DE GIROS","GIROSCOPIO  /  MISIÓN 02")
 axes=value("Rotación X · Y · Z (rad/s)"); state=value("Estado de rotación"); info("Gira el teléfono sobre sus ejes. El giroscopio mide qué tan rápido gira, no el ángulo absoluto.")
 sm=getSystemService(SENSOR_SERVICE) as SensorManager; sensor=sm.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
 if(sensor==null) state.text="Sensor no disponible en este dispositivo"
 }
 override fun onResume(){super.onResume();sensor?.let{sm.registerListener(this,it,SensorManager.SENSOR_DELAY_UI)}}
 override fun onPause(){super.onPause();sm.unregisterListener(this)}
 override fun onAccuracyChanged(sensor:Sensor?,accuracy:Int){}
 override fun onSensorChanged(event:SensorEvent){val (x,y,z)=event.values.toList();axes.text="X: ${fmt(x)}   Y: ${fmt(y)}   Z: ${fmt(z)}"; val speed=sqrt(x*x+y*y+z*z); state.text=when {speed>2.5f -> "⚠ GIRO RÁPIDO";speed>0.25f -> "⟳ GIRO DETECTADO";else -> "✓ SIN GIRO IMPORTANTE"} }
}
