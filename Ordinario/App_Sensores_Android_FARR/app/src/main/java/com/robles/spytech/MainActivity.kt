package com.robles.spytech
import android.content.Intent
import android.os.Bundle
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
class MainActivity:BaseActivity() {
 override fun onCreate(savedInstanceState:Bundle?) { installSplashScreen(); super.onCreate(savedInstanceState)
 heading("AGENTE, BIENVENIDO", "CENTRO DE CONTROL  •  SISTEMA ACTIVO")
 info("MISIÓN 01  /  EXPLORAR SENSORES\n\nUtiliza las herramientas del equipo para analizar movimientos, giros, posición y campos magnéticos.")
 action("◉   DETECTOR DE MOVIMIENTO") { startActivity(Intent(this,AcelerometroActivity::class.java)) }
 action("⟳   DETECTOR DE GIROS") { startActivity(Intent(this,GiroscopioActivity::class.java)) }
 action("⌖   LOCALIZADOR GPS") { startActivity(Intent(this,GpsActivity::class.java)) }
 action("◇   ESCÁNER MAGNÉTICO") { startActivity(Intent(this,MagnetometroActivity::class.java)) }
 info("TIP DE AGENTE\nAbre el menú ☰ para navegar entre las cuatro actividades. Prueba en un teléfono físico para usar sensores reales.")
 }
}
