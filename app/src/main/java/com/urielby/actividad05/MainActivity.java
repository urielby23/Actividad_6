package com.urielby.actividad05;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.os.Bundle;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final String KEY_ITEMS = "items";
    private static final String KEY_SELECTED_TIME = "selected_time";
    private static final String KEY_SPINNER_POS = "spinner_pos";
    private static final String KEY_DESCRIPTION = "description";

    private Spinner spinnerCategory;
    private TextView tvDate, tvTime;
    private EditText etDescription;
    private ImageButton ibPickDate, ibPickTime, ibAdd, ibClear;
    private ListView lvItems;

    private final ArrayList<String> items = new ArrayList<>();
    private ArrayAdapter<String> listAdapter;
    private Calendar selected; // fecha/hora seleccionadas

    private final SimpleDateFormat dateFmt = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private final SimpleDateFormat timeFmt = new SimpleDateFormat("HH:mm", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        spinnerCategory = findViewById(R.id.spinnerCategory);
        tvDate = findViewById(R.id.tvDate);
        tvTime = findViewById(R.id.tvTime);
        etDescription = findViewById(R.id.etDescription);
        ibPickDate = findViewById(R.id.ibPickDate);
        ibPickTime = findViewById(R.id.ibPickTime);
        ibAdd = findViewById(R.id.ibAdd);
        ibClear = findViewById(R.id.ibClear);
        lvItems = findViewById(R.id.lvItems);

        ArrayAdapter<CharSequence> spinnerAdapter = ArrayAdapter.createFromResource(
                this, R.array.categorias, android.R.layout.simple_spinner_item);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(spinnerAdapter);

        listAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, items);
        lvItems.setAdapter(listAdapter);

        selected = Calendar.getInstance();
        updateDateText();
        updateTimeText();

        if (savedInstanceState != null) {
            items.addAll(savedInstanceState.getStringArrayList(KEY_ITEMS));
            listAdapter.notifyDataSetChanged();
            selected.setTimeInMillis(savedInstanceState.getLong(KEY_SELECTED_TIME));
            spinnerCategory.setSelection(savedInstanceState.getInt(KEY_SPINNER_POS));
            etDescription.setText(savedInstanceState.getString(KEY_DESCRIPTION));
            updateDateText();
            updateTimeText();
        }

        ibPickDate.setOnClickListener(v -> openDatePicker());
        ibPickTime.setOnClickListener(v -> openTimePicker());

        ibAdd.setOnClickListener(v -> addItem());

        ibClear.setOnClickListener(v -> clearList());

        lvItems.setOnItemLongClickListener((parent, view, position, id) -> {
            confirmDelete(position);
            return true;
        });
    }

    private void openDatePicker() {
        new DatePickerDialog(this,
                (DatePicker view, int year, int month, int dayOfMonth) -> {
                    selected.set(Calendar.YEAR, year);
                    selected.set(Calendar.MONTH, month);
                    selected.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    updateDateText();
                },
                selected.get(Calendar.YEAR),
                selected.get(Calendar.MONTH),
                selected.get(Calendar.DAY_OF_MONTH))
                .show();
    }

    private void openTimePicker() {
        new TimePickerDialog(this,
                (TimePicker view, int hourOfDay, int minute) -> {
                    selected.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    selected.set(Calendar.MINUTE, minute);
                    updateTimeText();
                },
                selected.get(Calendar.HOUR_OF_DAY),
                selected.get(Calendar.MINUTE),
                true)
                .show();
    }

    private void updateDateText() {
        tvDate.setText(dateFmt.format(selected.getTime()));
    }

    private void updateTimeText() {
        tvTime.setText(timeFmt.format(selected.getTime()));
    }

    private void addItem() {
        String categoria = spinnerCategory.getSelectedItem().toString();
        String desc = etDescription.getText().toString().trim();
        if (desc.isEmpty()) {
            Toast.makeText(this, "Escribe una descripción", Toast.LENGTH_SHORT).show();
            return;
        }
        String item = "*" + categoria + " — " + desc + " ("
                + dateFmt.format(selected.getTime()) + " "
                + timeFmt.format(selected.getTime()) + ")";
        items.add(item);
        listAdapter.notifyDataSetChanged();
        etDescription.setText("");

        // Ocultar teclado
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(etDescription.getWindowToken(), 0);
        }
    }

    private void clearList() {
        if (items.isEmpty()) {
            Toast.makeText(this, "La lista ya está vacía", Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Confirmar")
                .setMessage("¿Deseas borrar todos los elementos?")
                .setPositiveButton("Sí", (dialog, which) -> {
                    items.clear();
                    listAdapter.notifyDataSetChanged();
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void confirmDelete(int position) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar")
                .setMessage("¿Eliminar este elemento?\n\n" + items.get(position))
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    items.remove(position);
                    listAdapter.notifyDataSetChanged();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putStringArrayList(KEY_ITEMS, items);
        outState.putLong(KEY_SELECTED_TIME, selected.getTimeInMillis());
        outState.putInt(KEY_SPINNER_POS, spinnerCategory.getSelectedItemPosition());
        outState.putString(KEY_DESCRIPTION, etDescription.getText().toString());
    }
}
