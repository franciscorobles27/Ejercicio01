package com.robles.spytech

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout

open class BaseActivity : AppCompatActivity() {
 protected lateinit var content: LinearLayout
 private lateinit var drawer: DrawerLayout
 private val green = Color.rgb(86,240,180)
 private val white = Color.rgb(243,248,255)
 private val muted = Color.rgb(154,176,195)
 override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState)
  setContentView(R.layout.activity_base)
  content = findViewById(R.id.content); drawer = findViewById(R.id.drawer)
  findViewById<TextView>(R.id.menuBtn).setOnClickListener { drawer.openDrawer(GravityCompat.START) }
  val menu = findViewById<LinearLayout>(R.id.drawerMenu)
  menu.addView(text("◈  SPYTECH", 26f, green, true).apply { setPadding(8,35,0,35) })
  listOf(Triple("⌂  Centro de control",MainActivity::class.java,"inicio"),Triple("◉  Movimiento",AcelerometroActivity::class.java,"acc"),Triple("⟳  Giroscopio",GiroscopioActivity::class.java,"gyro"),Triple("⌖  Localizador GPS",GpsActivity::class.java,"gps"),Triple("◇  Escáner magnético",MagnetometroActivity::class.java,"mag")).forEach { (name,cls,_) ->
   val item=text(name,17f,white,false).apply { setPadding(14,22,8,22); setOnClickListener { drawer.closeDrawers(); if (javaClass != cls) { startActivity(Intent(this@BaseActivity,cls)); finish() } } }; menu.addView(item)
  }
 }
 protected fun text(s:String,size:Float=17f,color:Int=white,bold:Boolean=false):TextView = TextView(this).apply { text=s; textSize=size; setTextColor(color); if(bold) setTypeface(null,Typeface.BOLD); setPadding(0,7,0,7) }
 protected fun heading(title:String,sub:String) { content.addView(text(title,28f,white,true)); content.addView(text(sub,14f,muted).apply { setPadding(0,3,0,22) }) }
 protected fun panel():LinearLayout { val l=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(22,22,22,22); background=GradientDrawable().apply { setColor(Color.rgb(20,36,56)); cornerRadius=22f; setStroke(2,Color.rgb(34,64,78)) } }; content.addView(l,LinearLayout.LayoutParams(-1,-2).apply { bottomMargin=18 }); return l }
 protected fun value(label:String):TextView { val p=panel(); p.addView(text(label.uppercase(),13f,muted,true)); return text("Esperando datos...",23f,green,true).also { p.addView(it) } }
 protected fun info(s:String) { panel().addView(text(s,15f,white)) }
 protected fun action(s:String, callback:()->Unit) { val t=text(s,17f,green,true).apply { gravity=Gravity.CENTER; setPadding(16,19,16,19); background=GradientDrawable().apply { setColor(Color.rgb(20,36,56)); cornerRadius=18f }; setOnClickListener { callback() } }; content.addView(t,LinearLayout.LayoutParams(-1,-2).apply { bottomMargin=14 }) }
 protected fun fmt(v:Float) = "%.2f".format(java.util.Locale.US,v)
}
