package dam.pmdm.llamadastelefonoconfigurable;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.gridlayout.widget.GridLayout;

import com.google.android.material.appbar.MaterialToolbar;

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_CALL_PERMISSION = 1;

    public static final String PREFS_NAME = "ConfiguracionLlamadas";
    private SharedPreferences prefs;

    // IDs de los botones en el layout asumiendo que coinciden con los que usamos en SettingsActivity
    private final int[] idBotones = {R.id.contacto0, R.id.contacto1, R.id.contacto2, R.id.contacto3, R.id.contacto4, R.id.contacto5};

    // Variable para recordar a quién queríamos llamar si el permiso se acepta "a mitad"
    private int contactoPendiente = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        EdgeToEdge.enable(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbarMain);
        setSupportActionBar(toolbar);

        configurarGiroPantalla();

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // Asignar los clics mediante un bucle para ahorrar líneas
        for (int i = 0; i < idBotones.length; i++) {
            final int index = i;
            findViewById(idBotones[i]).setOnClickListener(v -> llamarA(index));
        }
    }

    // Se ejecuta al volver de SettingsActivity
    @Override
    protected void onResume() {
        super.onResume();
        cargarConfiguracion();
    }

    private void cargarConfiguracion() {
        for (int i = 0; i < 6; i++) {
            String uriString = prefs.getString("uri_" + i, "");
            ImageView iv = findViewById(idBotones[i]); // El botón es el ImageView

            if (!uriString.isEmpty()) {
                iv.setImageURI(Uri.parse(uriString));
            } else {
                iv.setImageResource(R.drawable.ic_person); // Imagen por defecto
            }
        }
    }

    private void configurarGiroPantalla() {
        boolean esLandscape = getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
        GridLayout gridLayout = findViewById(R.id.gridLayout);
        gridLayout.setColumnCount(esLandscape ? 3 : 2);
        gridLayout.setRowCount(esLandscape ? 2 : 3);
    }

    private void llamarA(int i) {
        contactoPendiente = i; // Guardamos quién es el contacto seleccionado

        // Leemos el teléfono actual de SharedPreferences
        String numero = prefs.getString("tel_" + i, "");

        if (numero.isEmpty()) return; // Si no hay número, no hacemos nada

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
            // SI TENEMOS PERMISO: Lanzamos la llamada directamente
            ejecutarLlamada(numero);
        } else {
            // NO TENEMOS PERMISO: Lo solicitamos al sistema
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CALL_PHONE}, REQUEST_CALL_PERMISSION);
        }
    }

    private void ejecutarLlamada(String numero) {
        Intent intent = new Intent(Intent.ACTION_CALL);
        intent.setData(Uri.parse("tel:" + numero));
        startActivity(intent);
    }

    // Gestión de la respuesta del usuario al diálogo de permisos.
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_CALL_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // El usuario aceptó: ejecutamos la llamada que se quedó "en espera" de confirmar el permiso
                if (contactoPendiente != -1) {
                    ejecutarLlamada(prefs.getString("tel_" + contactoPendiente, ""));                }
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.mnu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.opc_settings) {
            Intent intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

}