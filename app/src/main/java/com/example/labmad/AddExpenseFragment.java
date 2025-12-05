package com.example.labmad;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class AddExpenseFragment extends Fragment {

    private TextInputEditText etAmount, etRemark, etDate;
    private TextInputLayout tilAmount, tilDate;
    private Spinner spCurrency, spCategory;
    private final Calendar myCalendar = Calendar.getInstance();
    private ArrayAdapter<String> categoryAdapter;
    private List<String> categories;

    private final ActivityResultLauncher<Intent> newCategoryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    String newCategory = result.getData().getStringExtra(NewCategoryActivity.EXTRA_CATEGORY_NAME);
                    if (newCategory != null && !newCategory.trim().isEmpty()) {
                        if (!categories.contains(newCategory)) {
                            categories.add(newCategory);
                            categoryAdapter.notifyDataSetChanged();
                        }
                        spCategory.setSelection(categoryAdapter.getPosition(newCategory));
                    }
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add_expense, container, false);

        tilAmount = view.findViewById(R.id.tilAmount);
        tilDate = view.findViewById(R.id.tilDate);
        etAmount = view.findViewById(R.id.etAmount);
        etRemark = view.findViewById(R.id.etRemark);
        etDate = view.findViewById(R.id.etDate);
        spCurrency = view.findViewById(R.id.spinnerCurrency);
        spCategory = view.findViewById(R.id.spinnerCategory);
        Button btnAddExpense = view.findViewById(R.id.btnAddExpense);
        ImageButton btnAddCategory = view.findViewById(R.id.btnAddCategory);

        // Set up currency spinner
        ArrayAdapter<CharSequence> currencyAdapter = ArrayAdapter.createFromResource(requireContext(),
                R.array.currencies, android.R.layout.simple_spinner_item);
        currencyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCurrency.setAdapter(currencyAdapter);

        // Set up category spinner
        categories = new ArrayList<>();
        categoryAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, categories);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(categoryAdapter);
        loadCategories();

        // Set up Date Picker
        DatePickerDialog.OnDateSetListener dateSetListener = (v, year, month, day) -> {
            myCalendar.set(Calendar.YEAR, year);
            myCalendar.set(Calendar.MONTH, month);
            myCalendar.set(Calendar.DAY_OF_MONTH, day);
            updateDateLabel();
        };

        etDate.setOnClickListener(v -> new DatePickerDialog(requireContext(), dateSetListener,
                myCalendar.get(Calendar.YEAR), myCalendar.get(Calendar.MONTH), myCalendar.get(Calendar.DAY_OF_MONTH)).show());

        // Set up button click listeners
        btnAddExpense.setOnClickListener(v -> saveExpense());
        btnAddCategory.setOnClickListener(v -> {
            Intent intent = new Intent(requireActivity(), NewCategoryActivity.class);
            newCategoryLauncher.launch(intent);
        });

        return view;
    }

    private void loadCategories() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<Category> dbCategories = AppDatabase.getDatabase(requireContext()).categoryDao().getAll();
            new Handler(Looper.getMainLooper()).post(() -> {
                if (dbCategories != null) {
                    categories.clear();
                    categories.addAll(dbCategories.stream().map(c -> c.name).collect(Collectors.toList()));
                    categoryAdapter.notifyDataSetChanged();
                }
            });
        });
    }

    private void saveExpense() {
        String amountStr = etAmount.getText().toString().trim();
        String remark = etRemark.getText().toString().trim();

        tilAmount.setError(null);

        if (amountStr.isEmpty()) {
            tilAmount.setError(getString(R.string.amount_error));
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            tilAmount.setError(getString(R.string.invalid_amount_error));
            return;
        }

        if (spCurrency.getSelectedItem() == null) {
            Toast.makeText(getContext(), R.string.currency_error, Toast.LENGTH_SHORT).show();
            return;
        }

        if (spCategory.getSelectedItem() == null) {
            Toast.makeText(getContext(), R.string.category_error, Toast.LENGTH_SHORT).show();
            return;
        }

        String currency = spCurrency.getSelectedItem().toString();
        String category = spCategory.getSelectedItem().toString();
        String createdBy = "user_id"; // Replace with actual user ID

        MainActivity mainActivity = (MainActivity) getActivity();
        if (mainActivity != null) {
            mainActivity.addExpense(new ExpensePayload(amount, currency, category, remark, createdBy));
        }
    }

    private void updateDateLabel() {
        String myFormat = "dd/MM/yyyy";
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
        etDate.setText(sdf.format(myCalendar.getTime()));
    }
}