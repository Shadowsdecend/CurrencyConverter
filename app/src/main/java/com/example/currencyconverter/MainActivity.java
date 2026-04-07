package com.example.currencyconverter;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerFrom, spinnerTo;
    private EditText editTextAmount;
    private TextView textViewResult, textViewRate;
    private ImageButton buttonSwap;

    private final String[] currencies = {"INR", "USD", "JPY", "EUR"};

    // Exchange rates matrix [from][to]
    // Indices: 0=INR, 1=USD, 2=JPY, 3=EUR
    private final double[][] exchangeRates = {
        // INR,    USD,       JPY,      EUR
        { 1.0,    0.01198,   1.8018,   0.01109 }, // from INR
        { 83.50,  1.0,       150.43,   0.9257  }, // from USD
        { 0.5550, 0.006648,  1.0,      0.006154}, // from JPY
        { 90.20,  1.0804,    162.50,   1.0     }  // from EUR
    };

    private int fromIndex = 1; // USD default
    private int toIndex = 0;   // INR default
    private boolean isUpdating = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SharedPreferences prefs = getSharedPreferences("settings", MODE_PRIVATE);
        boolean isDark = prefs.getBoolean("dark_mode", false);
        AppCompatDelegate.setDefaultNightMode(
                isDark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        spinnerFrom = findViewById(R.id.spinnerFrom);
        spinnerTo = findViewById(R.id.spinnerTo);
        editTextAmount = findViewById(R.id.editTextAmount);
        textViewResult = findViewById(R.id.textViewResult);
        textViewRate = findViewById(R.id.textViewRate);
        buttonSwap = findViewById(R.id.buttonSwap);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, currencies);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spinnerFrom.setAdapter(adapter);
        spinnerTo.setAdapter(adapter);
        spinnerFrom.setSelection(fromIndex);
        spinnerTo.setSelection(toIndex);

        spinnerFrom.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                fromIndex = position;
                updateConversion();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        spinnerTo.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                toIndex = position;
                updateConversion();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        editTextAmount.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                if (!isUpdating) updateConversion();
            }
        });

        buttonSwap.setOnClickListener(v -> swapCurrencies());
        updateConversion();
    }

    private void updateConversion() {
        String amountStr = editTextAmount.getText().toString().trim();
        if (amountStr.isEmpty() || amountStr.equals(".")) {
            textViewResult.setText("0.00");
            updateRateLabel();
            return;
        }
        try {
            double amount = Double.parseDouble(amountStr);
            double rate = exchangeRates[fromIndex][toIndex];
            double result = amount * rate;
            textViewResult.setText(formatAmount(result));
            updateRateLabel();
        } catch (NumberFormatException e) {
            textViewResult.setText("—");
        }
    }

    private void updateRateLabel() {
        double rate = exchangeRates[fromIndex][toIndex];
        String from = currencies[fromIndex];
        String to = currencies[toIndex];
        textViewRate.setText("1 " + from + " = " + formatRate(rate) + " " + to);
    }

    private void swapCurrencies() {
        int temp = fromIndex;
        fromIndex = toIndex;
        toIndex = temp;
        isUpdating = true;
        spinnerFrom.setSelection(fromIndex);
        spinnerTo.setSelection(toIndex);
        isUpdating = false;
        updateConversion();
    }

    private String formatAmount(double value) {
        if (value < 0.01 && value > 0) return String.format("%.6f", value);
        return String.format("%,.2f", value);
    }

    private String formatRate(double rate) {
        if (rate < 0.01) return String.format("%.6f", rate);
        return String.format("%.4f", rate);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
