package com.robles.spytech
import android.hardware.*
import android.os.Bundle
import android.widget.TextView
import kotlin.math.sqrt
class MagnetometroActivity:BaseActivity(),SensorEventListener {
 private lateinit var sm:SensorManager; private var sensor:Sensor?=null; private lateinit var axes:TextView; private lateinit var state:TextView
 override fun onCreate(savedInstanceState:Bundle?) { super.onCreate(savedInstanceState); heading("ESCÁNER MAGNÉTICO","MAGNETÓMETRO  /  MISIÓN 04")
 axes=value("Campo X · Y · Z (µT)"); state=value("Intensidad magnética"); info("Acerca un imán pequeño o un objeto magnético al celular y observa los cambios. No todos los metales generan una alteración detectable.")
 sm=getSystemService(SENSOR_SERVICE) as SensorManager; sensor=sm.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
 if(sensor==null) state.text="Sensor no disponible en este dispositivo"
 }
 override fun onResume(){super.onResume();sensor?.let{sm.registerListener(this,it,SensorManager.SENSOR_DELAY_UI)}}
 override fun onPause(){super.onPause();sm.unregisterListener(this)}
 override fun onAccuracyChanged(sensor:Sensor?,accuracy:Int){}
 override fun onSensorChanged(event:SensorEvent){val (x,y,z)=event.values.toList();axes.text="X: ${fmt(x)}   Y: ${fmt(y)}   Z: ${fmt(z)}";val mag=sqrt(x*x+y*y+z*z);state.text="${fmt(mag)} µT  •  ${if(mag>100) "CAMPO ELEVADO" else "LECTURA ACTIVA"}" }
}
