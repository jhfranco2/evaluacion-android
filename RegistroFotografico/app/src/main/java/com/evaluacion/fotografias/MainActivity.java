
package com.evaluacion.fotografias;

import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.File;
import java.io.IOException;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    private Button btnTomarFoto;
    private Button btnListadoFotos;

    private String rutaFotografia;

    private final ActivityResultLauncher<Uri> camaraLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.TakePicture(),
                    resultado -> {

                        if (resultado && rutaFotografia != null
                                && new File(rutaFotografia).length() > 0) {

                            Intent intent = new Intent(
                                    MainActivity.this,
                                    VistaPreviaActivity.class);

                            intent.putExtra("rutaFotografia", rutaFotografia);

                            startActivity(intent);

                            rutaFotografia = null;

                        } else {
                            eliminarFotoTemporal();
                            mostrarMensaje("Captura cancelada");
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        if (savedInstanceState != null) {
            rutaFotografia =
                    savedInstanceState.getString("rutaFotografia");
        }

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom);

                    return insets;
                });

        inicializarComponentes();
        configurarEventos();
    }

    private void inicializarComponentes() {
        btnTomarFoto = findViewById(R.id.btnTomarFoto);
        btnListadoFotos = findViewById(R.id.btnListadoFotos);
    }

    private void configurarEventos() {

        btnTomarFoto.setOnClickListener(v -> abrirCamara());

        btnListadoFotos.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    ListadoActivity.class);

            startActivity(intent);
        });
    }

    private void abrirCamara() {

        try {
            File directorio = new File(
                    getFilesDir(), "fotografias");

            if (!directorio.exists() && !directorio.mkdirs()) {
                throw new IOException("No se pudo crear el directorio");
            }

            eliminarFotoTemporal();

            File fotografia = File.createTempFile(
                    "FOTO_", ".jpg", directorio);

            rutaFotografia = fotografia.getAbsolutePath();

            Uri uri = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".fileprovider",
                    fotografia);

            camaraLauncher.launch(uri);

        } catch (Exception e) {
            eliminarFotoTemporal();
            mostrarMensaje("Error al abrir la cámara: "
                    + e.getMessage());
        }
    }

    private void eliminarFotoTemporal() {
        if (rutaFotografia != null) {
            new File(rutaFotografia).delete();
            rutaFotografia = null;
        }
    }

    private void mostrarMensaje(String mensaje) {
        Toast.makeText(this, mensaje,
                Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("rutaFotografia", rutaFotografia);
    }
}
