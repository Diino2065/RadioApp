package com.example.radioapp;

import android.app.AlertDialog;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;

public class MainActivity extends AppCompatActivity {

    private Spinner stationsSpinner;
    private TextView currentStationView;
    private Button playStopButton;
    private ImageView qrImageView;
    private boolean isPlaying = false;

    private static final String QR_TARGET_URL =
            "https://tunein.com/radio/Bosnia-and-Herzegovina-r101217/"; //streamovi radia u Bosni

    private static final String[] BIH_STATIONS = new String[]{
            "BH Radio 1",
            "Radio Sarajevo",
            "Nes Radio",
            "Kalman Radio",
            "Big Radio 1",
            "Radio M",
            "Radio Q",
            "RSG Radio",
            "Antena Sarajevo",
            "Radio BIR"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        View root = findViewById(R.id.main);
        if (root != null) {
            ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        setupUi();
    }

    private void setupUi() {
        stationsSpinner = findViewById(R.id.spStations);
        currentStationView = findViewById(R.id.tvCurrentStation);
        playStopButton = findViewById(R.id.btnPlayStop);
        Button openQrButton = findViewById(R.id.btnOpenQr);
        qrImageView = findViewById(R.id.ivQrCode);

        if (stationsSpinner == null || currentStationView == null || playStopButton == null
                || openQrButton == null || qrImageView == null) {
            Toast.makeText(this, "Layout is missing required views", Toast.LENGTH_SHORT).show();
            return;
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                BIH_STATIONS
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        stationsSpinner.setAdapter(adapter);

        updateSelectedStation();

        stationsSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateSelectedStation();
                if (isPlaying) {
                    Toast.makeText(MainActivity.this, "Switched station", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // No-op callback funkcija ne radi nista
            }
        });

        playStopButton.setOnClickListener(v -> {
            isPlaying = !isPlaying;
            playStopButton.setText(isPlaying ? "Stop" : "Play");
            String station = getSelectedStation();
            String status = isPlaying ? "Playing: " + station : "Stopped";
            Toast.makeText(MainActivity.this, status, Toast.LENGTH_SHORT).show();
        });

        openQrButton.setOnClickListener(v -> showQrCode());
    }

    private void updateSelectedStation() {
        currentStationView.setText(getSelectedStationText(getSelectedStation()));
    }

    private String getSelectedStation() {
        Object selected = stationsSpinner.getSelectedItem();
        return selected == null ? "--" : selected.toString();
    }

    private String getSelectedStationText(String stationName) {
        return "Selected: " + stationName;
    }

    private void showQrCode() {
        try {
            Bitmap bitmap = createQrCodeBitmap(QR_TARGET_URL, 600);
            qrImageView.setImageBitmap(bitmap);

            new AlertDialog.Builder(this)
                    .setTitle("QR Code")
                    .setMessage("Scan this code to open the Bosnia and Herzegovina radio directory.")
                    .setPositiveButton("OK", null)
                    .show();

            Toast.makeText(this, "QR code displayed", Toast.LENGTH_SHORT).show();
        } catch (WriterException e) {
            Toast.makeText(this, "Could not generate QR code", Toast.LENGTH_SHORT).show();
        }
    }

    private Bitmap createQrCodeBitmap(String content, int size) throws WriterException {
        BitMatrix bitMatrix = new MultiFormatWriter().encode(
                content,
                BarcodeFormat.QR_CODE,
                size,
                size
        );

        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                bitmap.setPixel(x, y, bitMatrix.get(x, y) ? Color.BLACK : Color.WHITE);
            }
        }
        return bitmap;
    }
}
