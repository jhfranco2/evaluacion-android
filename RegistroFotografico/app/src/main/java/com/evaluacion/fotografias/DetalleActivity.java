
package com.evaluacion.fotografias;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.File;

public class DetalleActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_formulario);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets barras = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            barras.left,
                            barras.top,
                            barras.right,
                            barras.bottom);

                    return insets;
                });

        ImageView imgFotografia =
                findViewById(R.id.imgFotografia);

        EditText edtNombre =
                findViewById(R.id.edtNombre);

        EditText edtDescripcion =
                findViewById(R.id.edtDescripcion);

        Button btnGuardar =
                findViewById(R.id.btnGuardar);

        Button btnCancelar =
                findViewById(R.id.btnCancelar);

        String nombre = getIntent()
                .getStringExtra("nombre");

        String descripcion = getIntent()
                .getStringExtra("descripcion");

        String ruta = getIntent()
                .getStringExtra("rutaFotografia");

        edtNombre.setText(nombre);
        edtDescripcion.setText(descripcion);

        edtNombre.setFocusable(false);
        edtNombre.setCursorVisible(false);

        edtDescripcion.setFocusable(false);
        edtDescripcion.setCursorVisible(false);

        if (ruta != null && new File(ruta).isFile()) {

            imgFotografia.setImageURI(
                    Uri.fromFile(new File(ruta)));

        } else {

            Toast.makeText(
                    this,
                    "No se encontró el archivo de imagen",
                    Toast.LENGTH_SHORT).show();
        }

        TextView titulo = findViewById(R.id.txtTitulo);
        titulo.setText("Detalle de fotografía");

        btnCancelar.setVisibility(View.GONE);

        btnGuardar.setText("Aceptar");

        btnGuardar.setOnClickListener(v -> finish());
    }
}
