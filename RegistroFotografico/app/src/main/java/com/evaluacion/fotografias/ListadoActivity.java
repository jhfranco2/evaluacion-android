
package com.evaluacion.fotografias;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.List;

public class ListadoActivity extends AppCompatActivity {

    private ListView lstFotografias;

    private FotografiaDBHelper dbHelper;

    private List<FotografiaDBHelper.Fotografia> fotografias;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_listado);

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

        dbHelper = new FotografiaDBHelper(this);

        lstFotografias = findViewById(R.id.lstFotografias);

        lstFotografias.setEmptyView(
                findViewById(R.id.txtVacio));

        Button btnAceptar = findViewById(R.id.btnAceptar);

        btnAceptar.setOnClickListener(v -> finish());

        lstFotografias.setOnItemClickListener(
                (parent, view, position, id) -> {

                    FotografiaDBHelper.Fotografia fotografia =
                            fotografias.get(position);

                    Intent intent = new Intent(
                            ListadoActivity.this,
                            DetalleActivity.class);

                    intent.putExtra("nombre", fotografia.nombre);
                    intent.putExtra("descripcion", fotografia.descripcion);
                    intent.putExtra("rutaFotografia", fotografia.ruta);

                    startActivity(intent);
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarFotografias();
    }

    private void cargarFotografias() {

        try {

            fotografias = dbHelper.listarFotografias();

            ArrayAdapter<FotografiaDBHelper.Fotografia> adapter =
                    new ArrayAdapter<>(
                            this,
                            android.R.layout.simple_list_item_1,
                            fotografias);

            lstFotografias.setAdapter(adapter);

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Error al consultar: " + e.getMessage(),
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {

        if (dbHelper != null) {
            dbHelper.close();
        }

        super.onDestroy();
    }
}
