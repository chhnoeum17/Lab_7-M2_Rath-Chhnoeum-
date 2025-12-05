package com.example.labmad;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends BaseActivity {

    public static final String EXTRA_EXPENSE = "extra_expense";
    private List<Expense> allExpenses = new ArrayList<>();

    public List<Expense> getAllExpenses() {
        return allExpenses;
    }

    public Expense getLatestExpense() {
        if (allExpenses.isEmpty()) {
            return null;
        }
        return allExpenses.get(0);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        fetchExpenses();

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        FragmentManager fm = getSupportFragmentManager();

        if (fm.findFragmentById(R.id.nav_host) == null) {
            fm.beginTransaction()
                    .replace(R.id.nav_host, createHomeFragment(null))
                    .commit();
        }

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Fragment f = null;

            if (id == R.id.nav_add) {
                f = new AddExpenseFragment();
            } else if (id == R.id.nav_list) {
                f = new ExpenseListFragment();
            } else if (id == R.id.nav_settings) {
                f = new SettingFragment();
            } else {
                f = createHomeFragment(getLatestExpense());
            }

            if (f != null) {
                fm.beginTransaction()
                        .replace(R.id.nav_host, f)
                        .commit();
            }
            return true;
        });
    }

    private void fetchExpenses() {
        ExpenseStorage.getApiService().getExpenses().enqueue(new Callback<List<Expense>>() {
            @Override
            public void onResponse(Call<List<Expense>> call, Response<List<Expense>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    allExpenses = response.body();
                    showHomeFragmentWithExpense(getLatestExpense());
                } else {
                    Toast.makeText(MainActivity.this, "Failed to fetch expenses", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Expense>> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                t.printStackTrace();
            }
        });
    }

    public void addExpense(ExpensePayload payload) {
        ExpenseStorage.getApiService().addExpense(payload).enqueue(new Callback<Expense>() {
            @Override
            public void onResponse(Call<Expense> call, Response<Expense> response) {
                if (response.isSuccessful() && response.body() != null) {
                    allExpenses.add(0, response.body());
                    showHomeFragmentWithExpense(response.body());
                    Toast.makeText(MainActivity.this, "Expense added", Toast.LENGTH_SHORT).show();
                    Fragment current = getSupportFragmentManager().findFragmentById(R.id.nav_host);
                    if (current instanceof ExpenseListFragment) {
                        ((ExpenseListFragment) current).refreshList(allExpenses);
                    }
                } else {
                    Toast.makeText(MainActivity.this, "Failed to add expense", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Expense> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                t.printStackTrace();
            }
        });
    }

    public void navigateToAddExpense() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_add);
    }

    private void showHomeFragmentWithExpense(Expense e) {
        FragmentManager fm = getSupportFragmentManager();
        fm.beginTransaction()
                .replace(R.id.nav_host, createHomeFragment(e))
                .commit();
    }

    private Fragment createHomeFragment(@Nullable Expense e) {
        HomeFragment hf = new HomeFragment();
        if (e != null) {
            Bundle args = new Bundle();
            args.putParcelable("latest_expense", e);
            hf.setArguments(args);
        }
        return hf;
    }
}