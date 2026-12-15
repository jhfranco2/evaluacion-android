
package com.evaluacion.fotografias;

import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.content.Intent;
import java.io.File;

public class VistaPreviaActivity extends AppCompatActivity {

    private ImageView imgFotografia;
    private Button btnCancelar;
    private Button btnAceptar;

    private String rutaFotografia;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_vista_previa);

        int padding = Math.round(
                24 * getResources().getDisplayMetrics().density);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets barras = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            barras.left + padding,
                            barras.top + padding,
                            barras.right + padding,
                            barras.bottom + padding);

                    return insets;
                });

        inicializarComponentes();

        rutaFotografia = getIntent()
                .getStringExtra("rutaFotografia");

        if (rutaFotografia == null
                || !new File(rutaFotografia).exists()) {

            Toast.makeText(this,
                    "No se encontró la fotografía",
                    Toast.LENGTH_SHORT).show();

            finish();
            return;
        }

        mostrarFotografia();
        configurarEventos();
    }

    private void inicializarComponentes() {

        imgFotografia = findViewById(R.id.imgFotografia);
        btnCancelar = findViewById(R.id.btnCancelar);
        btnAceptar = findViewById(R.id.btnAceptar);
    }

    private void mostrarFotografia() {

        File archivo = new File(rutaFotografia);

        imgFotografia.setImageURI(Uri.fromFile(archivo));
    }

    private void configurarEventos() {

        btnCancelar.setOnClickListener(v -> finish());

        btnAceptar.setOnClickListener(v -> {

            Intent intent = new Intent(
                    VistaPreviaActivity.this,
                    FormularioActivity.class);

            intent.putExtra(
                    "rutaFotografia",
                    rutaFotografia);

            startActivity(intent);

            rutaFotografia = null;

            finish();
        });
    }

    @Override
    protected void onDestroy() {

        if (isFinishing() && rutaFotografia != null) {
            new File(rutaFotografia).delete();
        }

        super.onDestroy();
    }
}
