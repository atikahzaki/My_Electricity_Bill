package com.example.myelectricitybill;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {

    ListView listViewBills;
    TextView tvEmpty;
    DBHelper dbHelper;

    ArrayList<Integer> billIds = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        setTitle("Bill History");

        dbHelper      = new DBHelper(this);
        listViewBills = findViewById(R.id.listViewBills);
        tvEmpty       = findViewById(R.id.tvEmpty);

        loadBills();

        // Click a row to open DetailActivity
        listViewBills.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(this, DetailActivity.class);
            intent.putExtra("BILL_ID", billIds.get(position));
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBills();
    }

    private void loadBills() {
        Cursor cursor = dbHelper.getAllBills();
        billIds.clear();

        if (cursor.getCount() == 0) {
            tvEmpty.setVisibility(View.VISIBLE);
            listViewBills.setVisibility(View.GONE);
            cursor.close();
            return;
        }

        tvEmpty.setVisibility(View.GONE);
        listViewBills.setVisibility(View.VISIBLE);

        // Build display list manually
        ArrayList<String> displayList = new ArrayList<>();

        while (cursor.moveToNext()) {
            int id       = cursor.getInt(cursor.getColumnIndexOrThrow(DBHelper.COL_ID));
            String month = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_MONTH));
            double final_ = cursor.getDouble(cursor.getColumnIndexOrThrow(DBHelper.COL_FINAL));

            billIds.add(id);
            displayList.add(month + "     RM " + String.format("%.2f", final_));
        }

        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                displayList
        );

        listViewBills.setAdapter(adapter);
    }
}