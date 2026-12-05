package com.example.myapplication;

import static android.content.ContentValues.TAG;

import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class ServerCommunication extends AppCompatActivity {
    private EditText name_edit;
    private EditText email_edit;
    static TextView result;
    private Button submit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.server_layout);

        name_edit = findViewById(R.id.name_edit);
        email_edit = findViewById(R.id.email_edit);
        result = findViewById(R.id.result);
        submit = findViewById(R.id.submit);

        submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = name_edit.getText().toString().trim();
                String email = email_edit.getText().toString().trim();

                if (name.isEmpty() || email.isEmpty()) {
                    Toast.makeText(ServerCommunication.this, "Please enter both name and email", Toast.LENGTH_SHORT).show();
                    return;
                }

                Toast.makeText(ServerCommunication.this, "Sending data to server...", Toast.LENGTH_SHORT).show();
                new PostDataTask().execute("register", name, email);
            }
        });
    }

    private static class PostDataTask extends AsyncTask<String, Void, String> {

        @Override
        protected String doInBackground(String... params) {
            String url_register = "https://abajifartech.com/mad/insert_data.php";
            String operation = params[0];
            String name = params[1];
            String email = params[2];
            if ("register".equals(operation)) {
                try {
                    URL url = new URL(url_register);
                    HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                    connection.setRequestMethod("POST");
                    connection.setConnectTimeout(10000);
                    connection.setReadTimeout(10000);
                    connection.setDoOutput(true);
                    connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

                    String postData = "name=" + name + "&email=" + email;

                    OutputStream outputStream = connection.getOutputStream();
                    outputStream.write(postData.getBytes());
                    outputStream.flush();
                    outputStream.close();

                    int responseCode = connection.getResponseCode();
                    if (responseCode == HttpURLConnection.HTTP_OK) {
                        BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                        StringBuilder response = new StringBuilder();
                        String line;

                        while ((line = reader.readLine()) != null) {
                            response.append(line);
                        }

                        reader.close();
                        connection.disconnect();
                        return response.toString();
                    } else {
                        return "Error: Server returned HTTP response code " + responseCode;
                    }

                } catch (Exception e) {
                    Log.e(TAG, "Error posting data", e);
                    return "Error: " + e.getMessage();
                }
            }

            return null;
        }

        @Override
        protected void onPostExecute(String serverResult) {
            super.onPostExecute(serverResult);

            if (serverResult != null) {
                if (result != null) {
                    result.setText(serverResult);
                }
                Log.d(TAG, "Server Response: " + serverResult);
            } else {
                if (result != null) {
                    result.setText("Failed to get server response");
                }
                Log.e(TAG, "Failed to get server response");
            }
        }
    }
}
