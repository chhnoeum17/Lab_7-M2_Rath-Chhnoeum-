package com.example.labmad;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.text.NumberFormat;
import java.util.Currency;

public class ExpenseDetailActivity extends AppCompatActivity {

    private Button btnBack;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expense_detail);

        TextView tvAmount = findViewById(R.id.tvAmount);
        TextView tvCategory = findViewById(R.id.tvCategory);
        TextView tvRemark = findViewById(R.id.tvRemark);
        TextView tvDate = findViewById(R.id.tvDate);
        btnBack = findViewById(R.id.btnBack); // Assuming the ID is btnBack

        Expense expense = getIntent().getParcelableExtra(MainActivity.EXTRA_EXPENSE);

        if (expense != null) {
            NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance();
            try {
                currencyFormatter.setCurrency(Currency.getInstance(expense.currency));
            } catch (Exception e) {
                e.printStackTrace();
            }

            tvAmount.setText(currencyFormatter.format(expense.amount));
            tvCategory.setText(getString(R.string.category_format, expense.category));
            tvRemark.setText(expense.remark);
            tvDate.setText(getString(R.string.date_format, expense.createdDate));
        } else {
            // Handle the case where the expense is not found
            tvAmount.setText(R.string.expense_not_found);
        }

        btnBack.setOnClickListener(v -> {
            finish();   // closes the page and goes back
        });

    }
}