
package com.evaluacion.clima;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private static final String API_URL =
            "https://api.open-meteo.com/v1/forecast"
                    + "?latitude=4.711"
                    + "&longitude=-74.0721"
                    + "&current=temperature_2m,"
                    + "relative_humidity_2m,"
                    + "apparent_temperature,"
                    + "weather_code,"
                    + "wind_speed_10m"
                    + "&timezone=America%2FBogota";

    private TextView txtTemperatura;
    private TextView txtEstado;
    private TextView txtHumedad;
    private TextView txtViento;
    private TextView txtSensacion;
    private TextView txtActualizacion;

    private Button btnConsultar;
    private ProgressBar progreso;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_main);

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

        inicializarComponentes();

        btnConsultar.setOnClickListener(v ->
                consultarClima());
    }

    private void inicializarComponentes() {

        txtTemperatura = findViewById(R.id.txtTemperatura);
        txtEstado = findViewById(R.id.txtEstado);
        txtHumedad = findViewById(R.id.txtHumedad);
        txtViento = findViewById(R.id.txtViento);
        txtSensacion = findViewById(R.id.txtSensacion);
        txtActualizacion = findViewById(R.id.txtActualizacion);

        btnConsultar = findViewById(R.id.btnConsultar);
        progreso = findViewById(R.id.progreso);
    }

    private void consultarClima() {

        btnConsultar.setEnabled(false);

        progreso.setVisibility(View.VISIBLE);

        txtActualizacion.setText("Consultando servicio REST...");

        executor.execute(() -> {

            HttpURLConnection conexion = null;

            try {

                URL url = new URL(API_URL);

                conexion = (HttpURLConnection)
                        url.openConnection();

                conexion.setRequestMethod("GET");

                conexion.setConnectTimeout(15000);
                conexion.setReadTimeout(15000);

                conexion.setRequestProperty(
                        "Accept", "application/json");

                int codigo = conexion.getResponseCode();

                if (codigo != HttpURLConnection.HTTP_OK) {

                    throw new IOException(
                            "Error HTTP: " + codigo);
                }

                StringBuilder respuesta =
                        new StringBuilder();

                try (BufferedReader reader =
                             new BufferedReader(
                                     new InputStreamReader(
                                             conexion.getInputStream(),
                                             StandardCharsets.UTF_8))) {

                    String linea;

                    while ((linea = reader.readLine()) != null) {
                        respuesta.append(linea);
                    }
                }

                JSONObject json =
                        new JSONObject(respuesta.toString());

                JSONObject current =
                        json.getJSONObject("current");

                double temperatura =
                        current.getDouble("temperature_2m");

                int humedad =
                        current.getInt("relative_humidity_2m");

                double sensacion =
                        current.getDouble("apparent_temperature");

                double viento =
                        current.getDouble("wind_speed_10m");

                int estado =
                        current.getInt("weather_code");

                String fecha =
                        current.getString("time");

                runOnUiThread(() -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    txtTemperatura.setText(
                            temperatura + " °C");

                    txtHumedad.setText(
                            "Humedad: " + humedad + " %");

                    txtSensacion.setText(
                            "Sensación térmica: "
                                    + sensacion + " °C");

                    txtViento.setText(
                            "Viento: " + viento + " km/h");

                    txtEstado.setText(
                            obtenerEstadoClima(estado));

                    txtActualizacion.setText(
                            "Actualización: "
                                    + fecha.replace("T", " "));

                    finalizarConsulta();
                });

            } catch (Exception e) {

                runOnUiThread(() -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    txtActualizacion.setText(
                            "No se pudo consultar el clima");

                    Toast.makeText(
                            MainActivity.this,
                            "Error: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();

                    finalizarConsulta();
                });

            } finally {

                if (conexion != null) {
                    conexion.disconnect();
                }
            }
        });
    }

    private void finalizarConsulta() {

        progreso.setVisibility(View.GONE);

        btnConsultar.setEnabled(true);
    }

    private String obtenerEstadoClima(int codigo) {

        switch (codigo) {

            case 0:
                return "Cielo despejado";

            case 1:
                return "Mayormente despejado";

            case 2:
                return "Parcialmente nublado";

            case 3:
                return "Nublado";

            case 45:
            case 48:
                return "Niebla";

            case 51:
            case 53:
            case 55:
            case 56:
            case 57:
                return "Llovizna";

            case 61:
            case 63:
            case 65:
            case 66:
            case 67:
                return "Lluvia";

            case 71:
            case 73:
            case 75:
            case 77:
            case 85:
            case 86:
                return "Nevadas";

            case 80:
            case 81:
            case 82:
                return "Chubascos";

            case 95:
            case 96:
            case 99:
                return "Tormenta eléctrica";

            default:
                return "Estado desconocido";
        }
    }

    @Override
    protected void onDestroy() {

        executor.shutdownNow();

        super.onDestroy();
    }
}
