package com.example.myelectricitybill;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {

    Spinner spinnerDetailMonth;
    EditText etDetailUnits, etDetailRebate;
    TextView tvDetailTotal, tvDetailFinal;
    Button btnEdit, btnSaveChanges, btnDelete;

    DBHelper dbHelper;
    int billId;

    String[] months = {"January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        setTitle("Bill Details");

        dbHelper = new DBHelper(this);

        // Bind views
        spinnerDetailMonth = findViewById(R.id.spinnerDetailMonth);
        etDetailUnits      = findViewById(R.id.etDetailUnits);
        etDetailRebate     = findViewById(R.id.etDetailRebate);
        tvDetailTotal      = findViewById(R.id.tvDetailTotal);
        tvDetailFinal      = findViewById(R.id.tvDetailFinal);
        btnEdit            = findViewById(R.id.btnEdit);
        btnSaveChanges     = findViewById(R.id.btnSaveChanges);
        btnDelete          = findViewById(R.id.btnDelete);

        // Setup spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, months);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDetailMonth.setAdapter(adapter);

        // Get bill ID from intent
        billId = getIntent().getIntExtra("BILL_ID", -1);

        if (billId == -1) {
            Toast.makeText(this, "Error loading record.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadBillDetails();

        // Edit button — enable fields
        btnEdit.setOnClickListener(v -> enableEditMode());

        // Save changes button
        btnSaveChanges.setOnClickListener(v -> saveChanges());

        // Delete button
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    private void loadBillDetails() {
        Cursor cursor = dbHelper.getBillById(billId);

        if (cursor != null && cursor.moveToFirst()) {
            String month   = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_MONTH));
            double units   = cursor.getDouble(cursor.getColumnIndexOrThrow(DBHelper.COL_UNITS));
            double total   = cursor.getDouble(cursor.getColumnIndexOrThrow(DBHelper.COL_TOTAL));
            double rebate  = cursor.getDouble(cursor.getColumnIndexOrThrow(DBHelper.COL_REBATE));
            double finalCost = cursor.getDouble(cursor.getColumnIndexOrThrow(DBHelper.COL_FINAL));

            // Set spinner to correct month
            for (int i = 0; i < months.length; i++) {
                if (months[i].equals(month)) {
                    spinnerDetailMonth.setSelection(i);
                    break;
                }
            }

            etDetailUnits.setText(String.valueOf(units));
            etDetailRebate.setText(String.valueOf(rebate));
            tvDetailTotal.setText(String.format("RM %.2f", total));
            tvDetailFinal.setText(String.format("RM %.2f", finalCost));

            cursor.close();
        }
    }

    private void enableEditMode() {
        spinnerDetailMonth.setEnabled(true);
        etDetailUnits.setEnabled(true);
        etDetailRebate.setEnabled(true);
        btnSaveChanges.setVisibility(View.VISIBLE);
        btnEdit.setVisibility(View.GONE);
        Toast.makeText(this, "Edit mode enabled", Toast.LENGTH_SHORT).show();
    }

    private void saveChanges() {

        // Validate units
        String unitsStr = etDetailUnits.getText().toString().trim();
        if (unitsStr.isEmpty()) {
            etDetailUnits.setError("Please enter units used");
            etDetailUnits.requestFocus();
            return;
        }

        double units = Double.parseDouble(unitsStr);
        if (units < 1 || units > 1000) {
            etDetailUnits.setError("Units must be between 1 and 1000");
            etDetailUnits.requestFocus();
            return;
        }

        // Validate rebate
        String rebateStr = etDetailRebate.getText().toString().trim();
        if (rebateStr.isEmpty()) {
            etDetailRebate.setError("Please enter rebate (enter 0 if none)");
            etDetailRebate.requestFocus();
            return;
        }

        double rebate = Double.parseDouble(rebateStr);
        if (rebate < 0 || rebate > 5) {
            etDetailRebate.setError("Rebate must be between 0% and 5%");
            etDetailRebate.requestFocus();
            return;
        }

        String month = spinnerDetailMonth.getSelectedItem().toString();
        double newTotal = Math.floor(MainActivity.calculateTotalCharges(units));
        double newFinal = newTotal - (newTotal * rebate / 100);

        boolean updated = dbHelper.updateBill(billId, month, units, newTotal, rebate, newFinal);

        if (updated) {
            Toast.makeText(this, "Record updated successfully!", Toast.LENGTH_SHORT).show();
            // Refresh displayed values
            tvDetailTotal.setText(String.format("RM %.2f", newTotal));
            tvDetailFinal.setText(String.format("RM %.2f", newFinal));
            // Go back to view mode
            spinnerDetailMonth.setEnabled(false);
            etDetailUnits.setEnabled(false);
            etDetailRebate.setEnabled(false);
            btnSaveChanges.setVisibility(View.GONE);
            btnEdit.setVisibility(View.VISIBLE);
        } else {
            Toast.makeText(this, "Failed to update record.", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Record")
                .setMessage("Are you sure you want to delete this record?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    boolean deleted = dbHelper.deleteBill(billId);
                    if (deleted) {
                        Toast.makeText(this, "Record deleted.", Toast.LENGTH_SHORT).show();
                        finish(); // Go back to HistoryActivity
                    } else {
                        Toast.makeText(this, "Failed to delete record.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}