package com.example.autoupkeep;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Random;

public class dashboard extends AppCompatActivity {

    private LinearLayout machineContainer;
    private Button btnAddMachine;
    private SharedPreferences prefs;
    private static final String PREFS_NAME = "user_prefs";
    private static final String MACHINES_KEY = "machines";

    private Handler handler = new Handler();
    private Runnable refreshTask;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        machineContainer = findViewById(R.id.machine_container);
        btnAddMachine = findViewById(R.id.btn_add_machine);


        prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        // Open AddMachineActivity when button clicked
        btnAddMachine.setOnClickListener(v -> {
            Intent intent = new Intent(dashboard.this, addmachineactivity.class);
            startActivity(intent);
        });

        fetchMachines();

        // Auto-refresh live data every 10 seconds
        refreshTask = new Runnable() {
            @Override
            public void run() {
                simulateLiveDataUpdates();
                fetchMachines();
                handler.postDelayed(this, 10000); // every 10 sec
            }
        };
        handler.post(refreshTask);
    }

    private void fetchMachines() {
        machineContainer.removeAllViews();

        try {
            String machinesJson = prefs.getString(MACHINES_KEY, "[]");
            JSONArray machinesArray = new JSONArray(machinesJson);

            if (machinesArray.length() == 0) {
                Toast.makeText(this, "No machines added yet", Toast.LENGTH_SHORT).show();
                return;
            }

            for (int i = 0; i < machinesArray.length(); i++) {
                JSONObject machineObj = machinesArray.getJSONObject(i);
                String name = machineObj.getString("name");
                String id = machineObj.getString("id");
                int temperature = machineObj.optInt("temperature", getRandomNumber(20, 100));
                int rpm = machineObj.optInt("rpm", getRandomNumber(500, 2000));
                double vibration = machineObj.optDouble("vibration", getRandomFloat(0, 10));
                String status = machineObj.optString("status", "Idle");

                // Inflate machine card layout
                View machineCard = LayoutInflater.from(this)
                        .inflate(R.layout.machine_card, machineContainer, false);

                // Set dynamic data
                ((TextView) machineCard.findViewById(R.id.tv_machine_name))
                        .setText(name);
                ((TextView) machineCard.findViewById(R.id.tv_machine_id))
                        .setText("ID: " + id);
                ((TextView) machineCard.findViewById(R.id.tv_machine_data))
                        .setText("Temp: " + temperature + "°C | RPM: " + rpm + " | Vib: " + String.format("%.2f", vibration) + " m/s²");

                TextView statusView = machineCard.findViewById(R.id.tv_machine_status);
                statusView.setText("Status: " + status);
                if ("Running".equalsIgnoreCase(status)) {
                    statusView.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                } else {
                    statusView.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                }

                // Handle Remove Button
                Button btnDelete = machineCard.findViewById(R.id.btn_delete_machine);
                btnDelete.setOnClickListener(v -> {
                    removeMachine(id); // Call function to delete machine
                });

                // Open individual dashboard on card click
                machineCard.setOnClickListener(v -> {
                    Intent intent = new Intent(dashboard.this, IndividualDashboard.class);
                    intent.putExtra("machineId", id);
                    intent.putExtra("name", name);
                    startActivity(intent);
                });

                machineContainer.addView(machineCard);
            }

        } catch (JSONException e) {
            Toast.makeText(this, "Error loading machines", Toast.LENGTH_SHORT).show();
        }
    }

    private void removeMachine(String machineId) {
        try {
            String machinesJson = prefs.getString(MACHINES_KEY, "[]");
            JSONArray machinesArray = new JSONArray(machinesJson);
            JSONArray updatedArray = new JSONArray();

            for (int i = 0; i < machinesArray.length(); i++) {
                JSONObject machine = machinesArray.getJSONObject(i);
                if (!machine.getString("id").equals(machineId)) {
                    updatedArray.put(machine); // keep all except the one to remove
                }
            }

            prefs.edit().putString(MACHINES_KEY, updatedArray.toString()).apply();
            Toast.makeText(this, "Machine removed", Toast.LENGTH_SHORT).show();
            fetchMachines(); // refresh dashboard
        } catch (JSONException e) {
            Toast.makeText(this, "Error removing machine", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }


    private void simulateLiveDataUpdates() {
        try {
            String machinesJson = prefs.getString(MACHINES_KEY, "[]");
            JSONArray machinesArray = new JSONArray(machinesJson);

            for (int i = 0; i < machinesArray.length(); i++) {
                JSONObject machine = machinesArray.getJSONObject(i);

                // Simulate random changes
                machine.put("temperature", getRandomNumber(20, 100));
                machine.put("rpm", getRandomNumber(500, 2000));
                machine.put("vibration", getRandomFloat(0, 10));
                machine.put("status", new Random().nextBoolean() ? "Running" : "Idle");
            }

            prefs.edit().putString(MACHINES_KEY, machinesArray.toString()).apply();

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private int getRandomNumber(int min, int max) {
        return new Random().nextInt((max - min) + 1) + min;
    }

    private float getRandomFloat(float min, float max) {
        return min + new Random().nextFloat() * (max - min);
    }

    @Override
    protected void onResume() {
        super.onResume();
        fetchMachines(); // Refresh list after returning from addmachineactivity
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(refreshTask); // Stop updates
    }
}
