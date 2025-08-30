package com.example.autoupkeep;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class addmachineactivity extends AppCompatActivity {

    private EditText etMachineName, etMachineId;
    private Button btnComplete;
    private SharedPreferences prefs;
    private static final String PREFS_NAME = "user_prefs";
    private static final String MACHINES_KEY = "machines";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_addmachineactivity);

        // Link XML views
        etMachineName = findViewById(R.id.editTextText); // machine name EditText
        etMachineId = findViewById(R.id.editTextText2);  // machine ID EditText
        btnComplete = findViewById(R.id.button3);        // Complete button

        prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        btnComplete.setOnClickListener(v -> saveMachine());
    }

    private void saveMachine() {
        String machineName = etMachineName.getText().toString().trim();
        String machineId = etMachineId.getText().toString().trim();

        if (machineName.isEmpty() || machineId.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            // Load existing machines
            String machinesJson = prefs.getString(MACHINES_KEY, "[]");
            JSONArray machinesArray = new JSONArray(machinesJson);

            // Create new machine object
            JSONObject newMachine = new JSONObject();
            newMachine.put("id", machineId); // Use entered machine ID
            newMachine.put("name", machineName);

            // Add to array
            machinesArray.put(newMachine);

            // Save back to SharedPreferences
            prefs.edit().putString(MACHINES_KEY, machinesArray.toString()).apply();

            Toast.makeText(this, "Machine added successfully", Toast.LENGTH_SHORT).show();
            finish(); // Go back to previous screen

        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to save machine", Toast.LENGTH_SHORT).show();
        }
    }
}
