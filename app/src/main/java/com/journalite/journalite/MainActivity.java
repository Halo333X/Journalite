/*
* Integrantes de equipo:
*   - Alina Valeria Franco Gutiérrez
*   - Gael Orian Acevedo Miralles
*   - Paola Castillo Pérez
 */
package com.journalite.journalite;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.ChipGroup;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private AdminSQLiteOpenHelper dbHelper;
    private HomeWorkAdapter adapter;

    private TextView tvProgress, tvEmpty;
    private LinearProgressIndicator progressBar;
    private Spinner spSubject;
    private ChipGroup chipGroupStatus;

    private String statusFilter = null;
    private String subjectFilter = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        View topBar = findViewById(R.id.barraSuperior);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            topBar.setPadding(0, systemBars.top, 0, 0);
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new AdminSQLiteOpenHelper(this);

        tvProgress = findViewById(R.id.tvProgreso);
        tvEmpty = findViewById(R.id.tvVacio);
        progressBar = findViewById(R.id.progreso);
        spSubject = findViewById(R.id.spMateria);
        chipGroupStatus = findViewById(R.id.chipsEstado);

        RecyclerView rvHomeWorks = findViewById(R.id.rvTareas);
        rvHomeWorks.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HomeWorkAdapter(homeWork -> {
            Intent intent = new Intent(this, HomeWorkDetailActivity.class);
            intent.putExtra(Constants.EXTRA_HOMEWORK_ID, homeWork.getHomeWorkId());
            startActivity(intent);
        });
        rvHomeWorks.setAdapter(adapter);

        chipGroupStatus.setOnCheckedStateChangeListener((group, checkedIds) -> {
            int checkedId = checkedIds.isEmpty() ? View.NO_ID : checkedIds.get(0);
            if (checkedId == R.id.chipPendientes) {
                statusFilter = HomeWork.STATUS_PENDING;
            } else if (checkedId == R.id.chipCompletadas) {
                statusFilter = HomeWork.STATUS_COMPLETED;
            } else {
                statusFilter = null;
            }
            loadHomeWorks();
        });

        findViewById(R.id.fabAgregar).setOnClickListener(v ->
                startActivity(new Intent(this, AddHomeWorkActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadSubjects();
        loadHomeWorks();
    }

    private void loadSubjects() {
        List<String> subjects = dbHelper.getSubjects();
        if (subjectFilter != null && !subjects.contains(subjectFilter)) {
            subjectFilter = null;
        }

        List<String> options = new ArrayList<>();
        options.add(getString(R.string.main_all_subjects));
        options.addAll(subjects);

        ArrayAdapter<String> spinnerAdapter =
                new ArrayAdapter<>(this, R.layout.item_spinner_main, options);
        spinnerAdapter.setDropDownViewResource(R.layout.item_spinner_main);

        spSubject.setOnItemSelectedListener(null);
        spSubject.setAdapter(spinnerAdapter);
        spSubject.setSelection(subjectFilter == null ? 0 : options.indexOf(subjectFilter));
        spSubject.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selected = position == 0 ? null : options.get(position);
                boolean changed = selected == null ? subjectFilter != null : !selected.equals(subjectFilter);
                if (changed) {
                    subjectFilter = selected;
                    loadHomeWorks();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void loadHomeWorks() {
        List<HomeWork> all = dbHelper.getAllHomeWorks();

        int completed = 0;
        List<HomeWork> filtered = new ArrayList<>();
        for (HomeWork homeWork : all) {
            if (HomeWork.STATUS_COMPLETED.equals(homeWork.getStatus())) {
                completed++;
            }
            if (statusFilter != null && !statusFilter.equals(homeWork.getStatus())) continue;
            if (subjectFilter != null && !subjectFilter.equals(homeWork.getSubject())) continue;
            filtered.add(homeWork);
        }

        adapter.setHomeWorks(filtered);
        tvEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);

        int total = all.size();
        int percent = total == 0 ? 0 : completed * 100 / total;
        tvProgress.setText(getString(R.string.main_progress_format, completed, total, percent));
        progressBar.setProgressCompat(percent, true);
    }
}
