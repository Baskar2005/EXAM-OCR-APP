package com.ghostlabs.exam_ocr;

import android.os.Bundle;
import android.text.TextUtils;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.ghostlabs.exam_ocr.ui.CaptureFragment;
import com.ghostlabs.exam_ocr.ui.ConnectionFragment;
import com.ghostlabs.exam_ocr.ui.HistoryFragment;
import com.ghostlabs.exam_ocr.ui.ResultsFragment;
import com.ghostlabs.exam_ocr.ui.SettingsFragment;
import com.ghostlabs.exam_ocr.util.SecurePreferences;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private MaterialToolbar toolbar;
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        toolbar = findViewById(R.id.toolbar);
        bottomNav = findViewById(R.id.bottom_navigation);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            Fragment fragment = null;
            String title = getString(R.string.app_name);

            if (itemId == R.id.nav_connection) {
                fragment = new ConnectionFragment();
                title = "Connection Settings";
            } else if (itemId == R.id.nav_capture) {
                fragment = new CaptureFragment();
                title = "Exam Scan & Capture";
            } else if (itemId == R.id.nav_results) {
                fragment = new ResultsFragment();
                title = "OCR Results & Marks";
            } else if (itemId == R.id.nav_history) {
                fragment = new HistoryFragment();
                title = "Submission History";
            } else if (itemId == R.id.nav_settings) {
                fragment = new SettingsFragment();
                title = "App Settings";
            }

            if (fragment != null) {
                toolbar.setTitle(title);
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, fragment)
                        .commit();
                return true;
            }
            return false;
        });

        if (savedInstanceState == null) {
            SecurePreferences prefs = SecurePreferences.getInstance(this);
            if (TextUtils.isEmpty(prefs.getServerUrl())) {
                bottomNav.setSelectedItemId(R.id.nav_connection);
            } else {
                bottomNav.setSelectedItemId(R.id.nav_capture);
            }
        }
    }
}
