package com.example.mtexpense.ui.main;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.mtexpense.R;
import com.example.mtexpense.ui.budget.BudgetFragment;
import com.example.mtexpense.ui.statistics.StatisticsFragment;
import com.example.mtexpense.ui.transaction.TransactionListFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
//            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
//            return insets;
//        });

        bottomNavigationView = findViewById(R.id.bottomNavigationView);

        setupBottomNavigation();
        if(savedInstanceState == null) {
            replaceFragment(new HomeFragment());
        }


    }
    //Cấu hình chuyển đổi giữa các Fragment (HomeFragment,
    // TransactionListFragment, BudgetFragment, StatisticsFragment).
    private void setupBottomNavigation() {
        //gắn sự kiện để thực hiện chuyeern đôổi giữa các fragment
        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int itemId = item.getItemId();
            if(itemId == R.id.nav_home) selectedFragment = new HomeFragment();
            else if(itemId == R.id.nav_budget) selectedFragment = new BudgetFragment();
            else if(itemId == R.id.nav_transactions) selectedFragment = new TransactionListFragment();
            else if(itemId == R.id.nav_statistics) selectedFragment = new StatisticsFragment();

            if(selectedFragment != null) {
                replaceFragment(selectedFragment);
                return true;
            }
            return false;
        });
    }
    //Thay thế Fragment trong FrameLayout.
    private void replaceFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction().replace(R.id.fragmentContainer,fragment)
                .commit();
    }


}