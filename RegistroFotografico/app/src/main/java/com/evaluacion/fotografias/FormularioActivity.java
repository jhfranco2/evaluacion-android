
package com.evaluacion.fotografias;

import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.File;

public class FormularioActivity extends AppCompatActivity {

    private ImageView imgFotografia;
    private EditText edtNombre;
    private EditText edtDescripcion;

    private Button btnCancelar;
    private Button btnGuardar;

    private String rutaFotografia;

    private boolean fotografiaGuardada = false;

    private FotografiaDBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_formulario);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets barras = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                                    | WindowInsetsCompat.Type.ime());

                    v.setPadding(
                            barras.left,
                            barras.top,
                            barras.right,
                            barras.bottom);

                    return insets;
                });

        dbHelper = new FotografiaDBHelper(this);

        inicializarComponentes();

        rutaFotografia = getIntent()
                .getStringExtra("rutaFotografia");

        if (rutaFotografia == null
                || !new File(rutaFotografia).isFile()) {

            mostrarMensaje("No se encontró la fotografía");
            finish();
            return;
        }

        imgFotografia.setImageURI(
                Uri.fromFile(new File(rutaFotografia)));

        configurarEventos();
    }

    private void inicializarComponentes() {

        imgFotografia = findViewById(R.id.imgFotografia);
        edtNombre = findViewById(R.id.edtNombre);
        edtDescripcion = findViewById(R.id.edtDescripcion);

        btnCancelar = findViewById(R.id.btnCancelar);
        btnGuardar = findViewById(R.id.btnGuardar);
    }

    private void configurarEventos() {

        btnCancelar.setOnClickListener(v -> finish());

        btnGuardar.setOnClickListener(v ->
                guardarFotografia());
    }

    private void guardarFotografia() {

        String nombre = edtNombre.getText()
                .toString().trim();

        String descripcion = edtDescripcion.getText()
                .toString().trim();

        if (nombre.isEmpty()) {
            edtNombre.setError("El nombre es obligatorio");
            edtNombre.requestFocus();
            return;
        }

        if (descripcion.isEmpty()) {
            edtDescripcion.setError(
                    "La descripción es obligatoria");
            edtDescripcion.requestFocus();
            return;
        }

        try {

            long id = dbHelper.guardarFotografia(
                    nombre,
                    descripcion,
                    rutaFotografia);

            if (id > 0) {

                fotografiaGuardada = true;

                mostrarMensaje(
                        "Fotografía guardada correctamente");

                finish();

            } else {
                mostrarMensaje("No se pudo guardar");
            }

        } catch (Exception e) {

            mostrarMensaje("Error: " + e.getMessage());
        }
    }

    private void mostrarMensaje(String mensaje) {

        Toast.makeText(
                this,
                mensaje,
                Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {

        if (isFinishing()
                && !fotografiaGuardada
                && rutaFotografia != null) {

            new File(rutaFotografia).delete();
        }

        if (dbHelper != null) {
            dbHelper.close();
        }

        super.onDestroy();
    }
}
