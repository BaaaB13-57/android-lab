package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class NameEntryActivity extends AppCompatActivity {
    private EditText fullNameInput;
    private Button submitButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_layout);

        fullNameInput = findViewById(R.id.full_name_input);
        submitButton = findViewById(R.id.submit_button);

        submitButton.setOnClickListener(v -> {
            String userName = fullNameInput.getText().toString().trim();
            if (!userName.isEmpty()) {
                Toast.makeText(getApplicationContext(), "Hello " + userName, Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(getApplicationContext(), "Field cannot be empty!", Toast.LENGTH_LONG).show();
            }
        });
    }
}
