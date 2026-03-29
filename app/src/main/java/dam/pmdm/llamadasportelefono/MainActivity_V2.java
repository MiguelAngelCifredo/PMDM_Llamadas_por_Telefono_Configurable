package dam.pmdm.llamadasportelefono;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.gridlayout.widget.GridLayout;

public class MainActivity_V2 extends AppCompatActivity {

    private static final int REQUEST_CALL_PERMISSION = 1;
    private final String[] TELEFONOS = {"123456789", "456789123", "789123456", "147258369", "258369147", "369258147"};

    // Variable para recordar a quién queríamos llamar si el permiso se acepta "a mitad"
    private int contactoPendiente = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        GridLayout gridLayout = findViewById(R.id.main);

        // Configuración de la rejilla según orientación
        boolean esLandscape = getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
        gridLayout.setColumnCount(esLandscape ? 3 : 2);
        gridLayout.setRowCount(esLandscape ? 2 : 3);

        // CONFIGURACIÓN DE CLIC CORTO (LLAMADAS)
        prepararTel(R.id.contacto0, 0);
        prepararTel(R.id.contacto1, 1);
        prepararTel(R.id.contacto2, 2);
        prepararTel(R.id.contacto3, 3);
        prepararTel(R.id.contacto4, 4);
        prepararTel(R.id.contacto5, 5);

        // CLIC LARGO: ENVIAR SMS
        prepararSms(R.id.contacto0, 0);
        prepararSms(R.id.contacto1, 1);
        prepararSms(R.id.contacto2, 2);
        prepararSms(R.id.contacto3, 3);
        prepararSms(R.id.contacto4, 4);
        prepararSms(R.id.contacto5, 5);
    }

    // Asignar el Click normal a un botón.
    private void prepararTel(int idBoton, int indiceTelefono) {
        findViewById(idBoton).setOnClickListener(v -> llamarA(indiceTelefono));
    }

    // Asignar el LongClickListener a un botón.
    // Retornamos 'true' para indicar que el evento ha sido consumido y no dispare el clic normal.
    private void prepararSms(int idBoton, int indiceTelefono) {
        findViewById(idBoton).setOnLongClickListener(v -> {
            enviarSms(TELEFONOS[indiceTelefono]);
            return true;
        });
    }

    private void enviarSms(String numero) {
        // Intent implícito para SMS. Usamos smsto: para asegurar que abra apps de mensajería.
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("smsto:" + numero));
        // intent.putExtra("sms_body", "Hola, ¿cómo estás?");
        startActivity(intent);
    }

    private void llamarA(int i) {
        contactoPendiente = i; // Guardamos quién es el contacto seleccionado

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
            // SI TENEMOS PERMISO: Lanzamos la llamada directamente
            ejecutarLlamada(TELEFONOS[i]);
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
                // El usuario aceptó: ejecutamos la llamada que se quedó "en espera"
                if (contactoPendiente != -1) {
                    ejecutarLlamada(TELEFONOS[contactoPendiente]);
                }
            }
        }
    }
}