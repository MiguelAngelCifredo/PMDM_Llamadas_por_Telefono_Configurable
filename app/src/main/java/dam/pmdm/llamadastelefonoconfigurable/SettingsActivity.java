package dam.pmdm.llamadastelefonoconfigurable;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

public class SettingsActivity extends AppCompatActivity {

    private SharedPreferences prefs;

    // Arrays de IDs para facilitar el manejo masivo
    private final int[] idTelefonos = {R.id.telefono0, R.id.telefono1, R.id.telefono2, R.id.telefono3, R.id.telefono4, R.id.telefono5};
    private final int[] idImagenes = {R.id.imagen0, R.id.imagen1, R.id.imagen2, R.id.imagen3, R.id.imagen4, R.id.imagen5};
    private final int[] idBotonesBorrar = {R.id.delete0, R.id.delete1, R.id.delete2, R.id.delete3, R.id.delete4, R.id.delete5};

    private final String[] urisTemporales = new String[6];
    private int indiceSeleccionado = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        MaterialToolbar toolbar = findViewById(R.id.menuSetting);
        setSupportActionBar(toolbar);

        prefs = getSharedPreferences(MainActivity.PREFS_NAME, MODE_PRIVATE);

        // Cargamos los datos guardados antes de configurar los listeners
        cargarDatos();

        // Configuramos la lógica de interacción
        configurarListeners();
    }

    private void cargarDatos() {
        SharedPreferences prefs = getSharedPreferences("ConfiguracionLlamadas", MODE_PRIVATE);
        for (int i = 0; i < 6; i++) {
            String tel = prefs.getString("tel_" + i, "");
            String uriString = prefs.getString("uri_" + i, "");

            ((EditText) findViewById(idTelefonos[i])).setText(tel);
            urisTemporales[i] = uriString;

            if (!uriString.isEmpty()) {
                ((ImageView) findViewById(idImagenes[i])).setImageURI(Uri.parse(uriString));
            }
        }
    }

    private void configurarListeners() {
        for (int i = 0; i < 6; i++) {
            final int index = i;

            // Listener para seleccionar imagen (clic en ImageView)
            findViewById(idImagenes[i]).setOnClickListener(v -> {
                indiceSeleccionado = index;
                galleryLauncher.launch("image/*");
            });

            // Listener para borrar imagen (clic en el botón rojo)
            findViewById(idBotonesBorrar[i]).setOnClickListener(v -> {
                urisTemporales[index] = "";
                ((ImageView) findViewById(idImagenes[index])).setImageResource(R.drawable.ic_person);
                Toast.makeText(this, "Imagen eliminada", Toast.LENGTH_SHORT).show();
            });
        }
    }

    // Lanzador para la galería
    private final ActivityResultLauncher<String> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null && indiceSeleccionado != -1) {
                    // PERSISTENCIA DE PERMISOS: Fundamental para que Main pueda ver la foto luego
                    try {
                        getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    } catch (SecurityException e) {
                        // Algunos proveedores de contenido no permiten persistencia, pero lo intentamos
                    }

                    urisTemporales[indiceSeleccionado] = uri.toString();
                    ((ImageView) findViewById(idImagenes[indiceSeleccionado])).setImageURI(uri);
                }
            }
    );

    private void guardarYSalir() {
        SharedPreferences.Editor editor = getSharedPreferences("ConfiguracionLlamadas", MODE_PRIVATE).edit();
        for (int i = 0; i < 6; i++) {
            String tel = ((EditText) findViewById(idTelefonos[i])).getText().toString();
            editor.putString("tel_" + i, tel);
            editor.putString("uri_" + i, urisTemporales[i]);
        }
        editor.apply();
        Toast.makeText(this, "Datos guardados correctamente", Toast.LENGTH_SHORT).show();
        finish();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_settings, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_save) {
            guardarYSalir();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}