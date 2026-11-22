package com.farr.calculadorasumas;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        EditText numeroUno = findViewById(R.id.numeroUno);
        EditText numeroDos = findViewById(R.id.numeroDos);
        TextView resultado = findViewById(R.id.resultado);
        Button sumar = findViewById(R.id.botonSumar);
        Button limpiar = findViewById(R.id.botonLimpiar);

        sumar.setOnClickListener(v -> {
            String primero = numeroUno.getText().toString().trim();
            String segundo = numeroDos.getText().toString().trim();
            if (primero.isEmpty() || segundo.isEmpty()) {
                resultado.setText("Ingresa ambos números");
                return;
            }
            try {
                double suma = Double.parseDouble(primero) + Double.parseDouble(segundo);
                if (Double.isInfinite(suma) || Double.isNaN(suma)) {
                    resultado.setText("Números fuera de rango");
                } else {
                    resultado.setText("Resultado: " + (suma == Math.rint(suma) && Math.abs(suma) < 1e15 ? String.valueOf((long)suma) : String.valueOf(suma)));
                }
            } catch (NumberFormatException ex) {
                resultado.setText("Ingresa números válidos");
            }
        });
        limpiar.setOnClickListener(v -> {
            numeroUno.setText("");
            numeroDos.setText("");
            resultado.setText("Resultado: —");
        });
    }
}
