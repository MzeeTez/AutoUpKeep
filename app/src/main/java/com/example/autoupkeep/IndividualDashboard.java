package com.example.autoupkeep;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.Random;

public class IndividualDashboard extends AppCompatActivity {

    // TextViews
    private TextView tvMachineName, tvMachineId, tvStatus, tvTemperature, tvVoltage, tvCurrent, tvVibration, tvRuntime, tvDowntimeCost;

    // Charts
    private LineChart chartTemperature, chartVoltage, chartCurrent, chartDowntime;

    // Data simulation
    private Handler handler = new Handler();
    private Runnable dataUpdater;
    private int time = 0;
    private long runtimeMillis = 0;
    private Random random = new Random();

    private static final int COST_PER_HOUR = 5000; // ₹5000 per hour
    private int downtimeMinutes = 0; // Track downtime in minutes
    private float downtimeCost = 0f;

    private LineDataSet tempDataSet, voltDataSet, currentDataSet, downtimeDataSet;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_indiviualdetails);

        // Setup Toolbar with Back button
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Machine Dashboard");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // Bind TextViews
        tvMachineName = findViewById(R.id.tv_machine_name);
        tvMachineId = findViewById(R.id.tv_machine_id);
        tvStatus = findViewById(R.id.tv_status);
        tvTemperature = findViewById(R.id.tv_temperature);
        tvVoltage = findViewById(R.id.tv_voltage);
        tvCurrent = findViewById(R.id.tv_current);
        tvVibration = findViewById(R.id.tv_vibration);
        tvRuntime = findViewById(R.id.tv_runtime);
        tvDowntimeCost = findViewById(R.id.tv_downtime_cost);

        // Bind charts
        chartTemperature = findViewById(R.id.chart_temperature);
        chartVoltage = findViewById(R.id.chart_voltage);
        chartCurrent = findViewById(R.id.chart_current);
        chartDowntime = findViewById(R.id.chart_downtime); // NEW Downtime Chart

        // Get machine details from intent
        String machineName = getIntent().getStringExtra("name");
        String machineId = getIntent().getStringExtra("machineId");

        // Set machine details
        tvMachineName.setText("Machine Name: " + (machineName != null ? machineName : "N/A"));
        tvMachineId.setText("Machine ID: " + (machineId != null ? machineId : "N/A"));

        // FloatingActionButton to open Chatbot Activity
        FloatingActionButton fabChatbot = findViewById(R.id.fab_chatbot);
        fabChatbot.setOnClickListener(v -> openChatbotActivity());

        // Manual Downtime Button
        Button btnManualDowntime = findViewById(R.id.btn_manual_downtime);
        btnManualDowntime.setOnClickListener(v -> showDowntimeInputDialog());

        // Initialize charts
        setupCharts();

        // Start updating data
        startUpdatingData();
    }

    private void openChatbotActivity() {
        Intent intent = new Intent(IndividualDashboard.this, Autokeeperbot.class);
        startActivity(intent);
    }

    private void setupCharts() {
        tempDataSet = createDataSet("Temperature (°C)", Color.RED);
        voltDataSet = createDataSet("Voltage (V)", Color.BLUE);
        currentDataSet = createDataSet("Current (A)", Color.GREEN);
        downtimeDataSet = createDataSet("Downtime (min)", Color.MAGENTA); // Downtime dataset

        chartTemperature.setData(new LineData(tempDataSet));
        chartVoltage.setData(new LineData(voltDataSet));
        chartCurrent.setData(new LineData(currentDataSet));
        chartDowntime.setData(new LineData(downtimeDataSet));

        configureChart(chartTemperature);
        configureChart(chartVoltage);
        configureChart(chartCurrent);
        configureChart(chartDowntime);
    }

    private LineDataSet createDataSet(String label, int color) {
        LineDataSet dataSet = new LineDataSet(new ArrayList<>(), label);
        dataSet.setLineWidth(2f);
        dataSet.setCircleRadius(4f);
        dataSet.setValueTextSize(9f);
        dataSet.setColor(color);
        dataSet.setCircleColor(color);
        return dataSet;
    }

    private void configureChart(LineChart chart) {
        chart.getAxisRight().setEnabled(false);
        chart.getDescription().setEnabled(false);
        chart.getLegend().setTextSize(12f);
        chart.setTouchEnabled(false);
        chart.setPinchZoom(false);
        chart.animateX(500);
    }

    private void startUpdatingData() {
        runtimeMillis = System.currentTimeMillis();

        dataUpdater = new Runnable() {
            @Override
            public void run() {
                // Simulate data
                float temp = random.nextInt(80) + 20;
                float voltage = random.nextInt(120) + 200;
                float current = random.nextInt(15) + 5;
                float vibration = random.nextFloat() * 10;
                String status = random.nextBoolean() ? "Running" : "Idle";

                // Update TextViews
                tvTemperature.setText("Temperature: " + temp + "°C");
                tvVoltage.setText("Voltage: " + voltage + " V");
                tvCurrent.setText("Current: " + current + " A");
                tvVibration.setText("Vibration: " + String.format("%.2f", vibration) + " m/s²");
                tvStatus.setText("Status: " + status);
                tvStatus.setTextColor(status.equals("Running") ? Color.GREEN : Color.RED);

                long elapsedMillis = System.currentTimeMillis() - runtimeMillis;
                int hours = (int) (elapsedMillis / (1000 * 60 * 60));
                int minutes = (int) ((elapsedMillis / (1000 * 60)) % 60);
                tvRuntime.setText("Runtime: " + hours + "h " + minutes + "m");

                if (status.equals("Idle")) {
                    downtimeMinutes += 5;
                    downtimeCost = (downtimeMinutes / 60f) * COST_PER_HOUR;

                    // Add to Downtime chart
                    downtimeDataSet.addEntry(new Entry(time, downtimeMinutes));
                    chartDowntime.getData().notifyDataChanged();
                    chartDowntime.notifyDataSetChanged();
                    chartDowntime.invalidate();
                }
                tvDowntimeCost.setText("Downtime Cost: ₹" + String.format("%.2f", downtimeCost));

                // Update Charts
                tempDataSet.addEntry(new Entry(time, temp));
                voltDataSet.addEntry(new Entry(time, voltage));
                currentDataSet.addEntry(new Entry(time, current));

                chartTemperature.getData().notifyDataChanged();
                chartTemperature.notifyDataSetChanged();
                chartTemperature.invalidate();

                chartVoltage.getData().notifyDataChanged();
                chartVoltage.notifyDataSetChanged();
                chartVoltage.invalidate();

                chartCurrent.getData().notifyDataChanged();
                chartCurrent.notifyDataSetChanged();
                chartCurrent.invalidate();

                time++;
                handler.postDelayed(this, 5000); // Update every 5 seconds
            }
        };

        handler.post(dataUpdater);
    }

    private void showDowntimeInputDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Enter Downtime (minutes)");

        final EditText input = new EditText(this);
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        builder.setView(input);

        builder.setPositiveButton("OK", (dialog, which) -> {
            String enteredText = input.getText().toString();
            if (!enteredText.isEmpty()) {
                int manualDowntime = Integer.parseInt(enteredText);
                addManualDowntime(manualDowntime);
            }
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    private void addManualDowntime(int minutes) {
        downtimeMinutes += minutes;
        downtimeCost = (downtimeMinutes / 60f) * COST_PER_HOUR;
        tvDowntimeCost.setText("Downtime Cost: ₹" + String.format("%.2f", downtimeCost));

        // Add to Downtime chart
        downtimeDataSet.addEntry(new Entry(time, downtimeMinutes));
        chartDowntime.getData().notifyDataChanged();
        chartDowntime.notifyDataSetChanged();
        chartDowntime.invalidate();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(dataUpdater);
    }
}
