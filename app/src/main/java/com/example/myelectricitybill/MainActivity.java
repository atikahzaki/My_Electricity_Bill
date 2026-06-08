package com.example.myelectricitybill;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class MainActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText etUnits;
    SeekBar seekBarRebate;
    TextView tvRebateValue;
    Button btnCalculate, btnSave, btnClear;
    TextView tvTotalCharges, tvFinalCost;
    CardView cardResult;

    DBHelper dbHelper;
    double calculatedTotal = 0, calculatedFinal = 0;
    double rebateValue = 0;

    String[] months = {"January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setTitle("My Electricity Bill");

        Toast.makeText(this, "Enter your details and tap CALCULATE to estimate your bill!", Toast.LENGTH_LONG).show();

        dbHelper = new DBHelper(this);

        // Bind views
        spinnerMonth   = findViewById(R.id.spinnerMonth);
        etUnits        = findViewById(R.id.etUnits);
        seekBarRebate  = findViewById(R.id.seekBarRebate);
        tvRebateValue  = findViewById(R.id.tvRebateValue);
        btnCalculate   = findViewById(R.id.btnCalculate);
        btnSave        = findViewById(R.id.btnSave);
        btnClear       = findViewById(R.id.btnClear);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost    = findViewById(R.id.tvFinalCost);
        cardResult     = findViewById(R.id.cardResult);

        // Setup month spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, months);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(adapter);

        // Setup rebate seekbar
        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                rebateValue = progress / 100.0;
                tvRebateValue.setText(String.format("%.2f%%", rebateValue));
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Button listeners
        btnCalculate.setOnClickListener(v -> performCalculation());
        btnSave.setOnClickListener(v -> saveRecord());
        btnClear.setOnClickListener(v -> clearForm());
    }

    // Dropdown menu
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_history) {
            startActivity(new Intent(this, HistoryActivity.class));
            return true;
        } else if (id == R.id.action_about) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void performCalculation() {

        // Validate units
        String unitsStr = etUnits.getText().toString().trim();
        if (unitsStr.isEmpty()) {
            etUnits.setError("Please enter units used");
            etUnits.requestFocus();
            return;
        }

        double units = Double.parseDouble(unitsStr);
        if (units < 1 || units > 1000) {
            etUnits.setError("Units must be between 1 and 1000");
            etUnits.requestFocus();
            return;
        }

        // Rebate notice
        if (rebateValue == 0) {
            Toast.makeText(this, "Note: No rebate applied. Slide to add rebate.", Toast.LENGTH_SHORT).show();
        }

        // Calculate
        calculatedTotal = Math.floor(calculateTotalCharges(units));
        calculatedFinal = calculatedTotal - (calculatedTotal * rebateValue / 100);

        // Show result
        tvTotalCharges.setText(String.format("Total Charges: RM %.2f", calculatedTotal));
        tvFinalCost.setText(String.format("Final Cost (after %.2f%% rebate): RM %.2f",
                rebateValue, calculatedFinal));

        cardResult.setVisibility(View.VISIBLE);
        btnSave.setVisibility(View.VISIBLE);

        // Save reminder popup
        new AlertDialog.Builder(this)
                .setTitle("Save Record")
                .setMessage("Do you want to save this record?")
                .setPositiveButton("Save", (dialog, which) -> saveRecord())
                .setNegativeButton("Cancel", (dialog, which) ->
                        Toast.makeText(this, "You can save anytime using the SAVE button.", Toast.LENGTH_SHORT).show())
                .show();
    }

    private void saveRecord() {
        String month = spinnerMonth.getSelectedItem().toString();
        double units = Double.parseDouble(etUnits.getText().toString().trim());

        long result = dbHelper.insertBill(month, units, calculatedTotal, rebateValue, calculatedFinal);

        if (result != -1) {
            Toast.makeText(this, "Record saved successfully!", Toast.LENGTH_SHORT).show();
            clearForm();
        } else {
            Toast.makeText(this, "Failed to save record.", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearForm() {
        etUnits.setText("");
        seekBarRebate.setProgress(0);
        tvRebateValue.setText("0.00%");
        rebateValue = 0;
        spinnerMonth.setSelection(0);
        cardResult.setVisibility(View.GONE);
        btnSave.setVisibility(View.GONE);
        Toast.makeText(this, "Form cleared!", Toast.LENGTH_SHORT).show();
    }

    // Electricity tariff calculation
    public static double calculateTotalCharges(double units) {
        double total = 0;
        if (units > 600) total += (units - 600) * 0.546;
        if (units > 300) total += (Math.min(units, 600) - 300) * 0.516;
        if (units > 200) total += (Math.min(units, 300) - 200) * 0.334;
        total += Math.min(units, 200) * 0.218;
        return total;
    }
}