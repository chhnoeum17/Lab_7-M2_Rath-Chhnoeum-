package com.example.labmad;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;

import androidx.annotation.Nullable;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class NewCategoryActivity extends BaseActivity {

    public static final String EXTRA_CATEGORY_NAME = "extra_category_name";

    private TextInputEditText etCategoryName;
    private TextInputLayout tilCategoryName;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_category);

        etCategoryName = findViewById(R.id.etCategoryName);
        tilCategoryName = findViewById(R.id.tilCategoryName);
        Button btnSaveCategory = findViewById(R.id.btnSaveCategory);

        btnSaveCategory.setOnClickListener(v -> saveCategory());
    }

    private void saveCategory() {
        String categoryName = etCategoryName.getText().toString().trim();

        if (TextUtils.isEmpty(categoryName)) {
            tilCategoryName.setError("Category name cannot be empty");
            return;
        }

        AppDatabase.databaseWriteExecutor.execute(() -> {
            AppDatabase.getDatabase(getApplicationContext()).categoryDao().insert(new Category(categoryName));
        });

        Intent resultIntent = new Intent();
        resultIntent.putExtra(EXTRA_CATEGORY_NAME, categoryName);
        setResult(RESULT_OK, resultIntent);
        finish();
    }
}