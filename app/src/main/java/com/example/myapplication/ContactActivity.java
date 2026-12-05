package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class ContactActivity extends AppCompatActivity {
    Button saveButton, viewButton, updateButton, deleteButton;
    EditText nameField, phoneField, idField;
    TextView infoLabel;
    ListView listViewContacts;
    List<Contact> contactList;
    List<String> displayList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact);

        DatabaseHandler dbHandler = new DatabaseHandler(this);
        saveButton = findViewById(R.id.contact_save_button);
        viewButton = findViewById(R.id.contact_view_button);
        updateButton = findViewById(R.id.contact_update_button);
        deleteButton = findViewById(R.id.contact_delete_button);
        nameField = findViewById(R.id.contact_name_input);
        phoneField = findViewById(R.id.contact_phone_input);
        idField = findViewById(R.id.contact_id_input);

        nameField.requestFocus();
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        infoLabel = findViewById(R.id.contact_status_text);
        listViewContacts = findViewById(R.id.contact_list_view);

        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!nameField.getText().toString().isEmpty() && !phoneField.getText().toString().isEmpty()) {
                    dbHandler.addContact(new Contact(nameField.getText().toString(), phoneField.getText().toString()));
                    Toast.makeText(getApplicationContext(), "Insert successful", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(getApplicationContext(), "Please fill empty fields!", Toast.LENGTH_LONG).show();
                }
            }
        });

        viewButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                contactList = dbHandler.getAllContacts();
                displayList = new ArrayList<>();
                for (Contact cn : contactList) {
                    displayList.add("Id: " + cn.getID() + " ,Name: " + cn.getName() + " ,Phone: " + cn.getPhoneNumber());
                }
                ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(
                        getApplicationContext(),
                        android.R.layout.simple_list_item_1,
                        displayList);
                listViewContacts.setAdapter(arrayAdapter);
            }
        });

        updateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validateInput(nameField) || validateInput(phoneField) || validateInput(idField)) {
                    dbHandler.updatedata(idField.getText().toString(),
                            nameField.getText().toString(), phoneField.getText().toString());
                    Toast.makeText(getApplicationContext(), "Update successful", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(getApplicationContext(), "Please fill empty fields!", Toast.LENGTH_LONG).show();
                }
            }
        });

        deleteButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!idField.getText().toString().trim().isEmpty()) {
                    dbHandler.deletedata(idField.getText().toString());
                    Toast.makeText(getApplicationContext(), "Delete successful", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(getApplicationContext(), "Please fill ID field!", Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    boolean validateInput(EditText text) {
        return !text.getText().toString().trim().isEmpty();
    }
}
