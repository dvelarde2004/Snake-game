package com.example.sakeclassic.game.ui.screens;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import com.example.sakeclassic.R;
import com.example.sakeclassic.game.model.data.PreferenceManager;
import com.example.sakeclassic.game.ui.controllers.SnakeGameActivity;

import java.io.IOException;

public class SnakeSettingsActivity extends Activity {

    private static final int PICK_IMAGE_REQUEST = 1;

    private EditText edtUsername;
    private Button btnSave;
    private Button btnColor1;
    private Button btnColor2;
    private Button btnSnakeColor; // Nuevo botón para color de serpiente
    private Button btnSelectHead;
    private ImageView imgHeadPreview;
    private SeekBar seekSpeed;
    private TextView txtSpeedValue;
    private PreferenceManager prefManager;

    private int selectedColor1;
    private int selectedColor2;
    private int selectedSnakeColor; // Nuevo color para serpiente
    private Bitmap customHeadBitmap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.snake_activity_settings);

        prefManager = new PreferenceManager(this);

        initViews();
        loadSavedSettings();
        setupListeners();
    }

    private void initViews() {
        edtUsername = findViewById(R.id.edtUsername);
        btnSave = findViewById(R.id.btnSave);
        btnColor1 = findViewById(R.id.btnColor1);
        btnColor2 = findViewById(R.id.btnColor2);
        btnSnakeColor = findViewById(R.id.btnSnakeColor); // Inicializar nuevo botón
        btnSelectHead = findViewById(R.id.btnSelectHead);
        imgHeadPreview = findViewById(R.id.imgHeadPreview);
        seekSpeed = findViewById(R.id.seekSpeed);
        txtSpeedValue = findViewById(R.id.txtSpeedValue);
    }

    private void loadSavedSettings() {
        // Username
        String savedUsername = prefManager.getUsername();
        edtUsername.setText(savedUsername);

        // Colores del tablero
        selectedColor1 = prefManager.getBoardColor1();
        selectedColor2 = prefManager.getBoardColor2();
        updateColorButtons();

        // Color de la serpiente
        selectedSnakeColor = prefManager.getSnakeColor();
        btnSnakeColor.setBackgroundColor(selectedSnakeColor);

        // Velocidad
        int speed = prefManager.getGameSpeed();
        int seekProgress = 0;
        if (speed == 200) seekProgress = 0;
        else if (speed == 150) seekProgress = 1;
        else if (speed == 100) seekProgress = 2;

        seekSpeed.setProgress(seekProgress);
        updateSpeedText(speed);

        // Cabeza personalizada
        if (prefManager.hasCustomHead()) {
            customHeadBitmap = prefManager.getCustomHead();
            imgHeadPreview.setImageBitmap(customHeadBitmap);
        }
    }

    private void setupListeners() {
        btnSave.setOnClickListener(v -> saveSettings());

        btnColor1.setOnClickListener(v -> {
            showColorPicker(1);
        });

        btnColor2.setOnClickListener(v -> {
            showColorPicker(2);
        });

        btnSnakeColor.setOnClickListener(v -> {
            showColorPicker(3); // 3 para color de serpiente
        });

        btnSelectHead.setOnClickListener(v -> {
            openImagePicker();
        });

        seekSpeed.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int speed = 150;
                if (progress == 0) speed = 200;
                else if (progress == 1) speed = 150;
                else if (progress == 2) speed = 100;

                updateSpeedText(speed);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    private void updateSpeedText(int speed) {
        String speedText = "Lenta";
        if (speed == 150) speedText = "Normal";
        else if (speed == 100) speedText = "Rápida";

        txtSpeedValue.setText("Velocidad: " + speedText + " (" + speed + "ms)");
    }

    private void showColorPicker(int colorNumber) {
        // Array de colores predefinidos
        int[] colors = {
                Color.rgb(173, 216, 230), // Azul claro
                Color.rgb(135, 206, 235), // Azul cielo
                Color.rgb(100, 149, 237), // Azul aciano
                Color.rgb(70, 130, 180),  // Azul acero
                Color.rgb(176, 224, 230), // Azul polvo
                Color.rgb(175, 238, 238), // Turquesa pálido
                Color.rgb(102, 204, 102), // Verde claro (por defecto)
                Color.rgb(255, 99, 71),   // Rojo tomate
                Color.rgb(255, 215, 0),   // Dorado
                Color.rgb(255, 182, 193), // Rosa claro
                Color.rgb(147, 112, 219), // Púrpura
                Color.rgb(255, 140, 0),   // Naranja oscuro
        };

        // Para simplificar, mostramos un diálogo simple con opciones
        String[] colorNames = {
                "Azul claro", "Azul cielo", "Azul aciano", "Azul acero",
                "Azul polvo", "Turquesa", "Verde", "Rojo", "Dorado",
                "Rosa", "Púrpura", "Naranja"
        };

        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Selecciona un color");

        builder.setItems(colorNames, (dialog, which) -> {
            if (colorNumber == 1) {
                selectedColor1 = colors[which];
            } else if (colorNumber == 2) {
                selectedColor2 = colors[which];
            } else if (colorNumber == 3) {
                selectedSnakeColor = colors[which];
            }
            updateColorButtons();
        });

        builder.show();
    }

    private void updateColorButtons() {
        btnColor1.setBackgroundColor(selectedColor1);
        btnColor2.setBackgroundColor(selectedColor2);
        btnSnakeColor.setBackgroundColor(selectedSnakeColor); // Actualizar color de serpiente
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            try {
                customHeadBitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri);
                // Escalar la imagen a un tamaño razonable
                customHeadBitmap = Bitmap.createScaledBitmap(customHeadBitmap, 100, 100, false);
                imgHeadPreview.setImageBitmap(customHeadBitmap);
            } catch (IOException e) {
                Toast.makeText(this, "Error al cargar la imagen", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void saveSettings() {
        // Guardar username
        String username = edtUsername.getText().toString().trim();
        if (username.isEmpty()) {
            Toast.makeText(this, "Please enter a username", Toast.LENGTH_SHORT).show();
            return;
        }
        prefManager.setUsername(username);

        // Guardar colores del tablero
        prefManager.setBoardColors(selectedColor1, selectedColor2);

        // Guardar color de la serpiente
        prefManager.setSnakeColor(selectedSnakeColor);

        // Guardar velocidad
        int speed = 150;
        int progress = seekSpeed.getProgress();
        if (progress == 0) speed = 200;
        else if (progress == 1) speed = 150;
        else if (progress == 2) speed = 100;
        prefManager.setGameSpeed(speed);

        // Guardar cabeza personalizada
        prefManager.setCustomHead(customHeadBitmap);

        Toast.makeText(this, "Settings saved!", Toast.LENGTH_SHORT).show();
        finish();
    }
}