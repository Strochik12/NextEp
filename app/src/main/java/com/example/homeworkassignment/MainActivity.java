package com.example.homeworkassignment;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.homeworkassignment.data.AppDatabase;
import com.example.homeworkassignment.data.MediaType;
import com.example.homeworkassignment.data.MediaWithParts;
import com.example.homeworkassignment.data.PartEntity;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private MediaAdapter adapter;
    private EditText etSearch;
    private AutoCompleteTextView actvSort;
    private ChipGroup chipGroup;
    
    private AppDatabase db;
    private final CompositeDisposable disposables = new CompositeDisposable();
    private List<MediaWithParts> fullList = new ArrayList<>();
    private String currentQuery = "";
    private int currentSortPos = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = AppDatabase.getInstance(this);
        initViews();
        observeDatabase();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        etSearch = findViewById(R.id.etSearch);
        actvSort = findViewById(R.id.actvSort);
        chipGroup = findViewById(R.id.chipGroupFilter);

        adapter = new MediaAdapter(db);
        recyclerView.setAdapter(adapter);

        findViewById(R.id.fabAdd).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, AddEditActivity.class));
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                currentQuery = s.toString();
                applyFilterAndSort();
            }
        });

        String[] sortOptions = {"Recent", "Rating", "Title"};
        ArrayAdapter<String> sortAdapter = new ArrayAdapter<>(this, 
                android.R.layout.simple_dropdown_item_1line, sortOptions);
        actvSort.setAdapter(sortAdapter);
        actvSort.setText(sortOptions[0], false);
        actvSort.setOnItemClickListener((parent, view, position, id) -> {
            currentSortPos = position;
            applyFilterAndSort();
        });

        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> applyFilterAndSort());
    }

    private void observeDatabase() {
        disposables.add(db.mediaDao().getAllMedia()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(list -> {
                    fullList = list;
                    applyFilterAndSort();
                }, throwable -> Toast.makeText(this, "Database Error", Toast.LENGTH_SHORT).show()));
    }

    private void applyFilterAndSort() {
        List<MediaWithParts> filteredList = new ArrayList<>();
        
        boolean animeChecked = ((Chip)findViewById(R.id.chipAnime)).isChecked();
        boolean seriesChecked = ((Chip)findViewById(R.id.chipSeries)).isChecked();
        boolean moviesChecked = ((Chip)findViewById(R.id.chipMovies)).isChecked();
        boolean finishedChecked = ((Chip)findViewById(R.id.chipFinished)).isChecked();
        boolean unfinishedChecked = ((Chip)findViewById(R.id.chipUnfinished)).isChecked();
        
        boolean noTypeFilter = !animeChecked && !seriesChecked && !moviesChecked;
        boolean noStatusFilter = !finishedChecked && !unfinishedChecked;

        for (MediaWithParts item : fullList) {
            boolean matchesSearch = item.media.title.toLowerCase().contains(currentQuery.toLowerCase());
            
            boolean matchesType = noTypeFilter || 
                    (animeChecked && item.media.type == MediaType.ANIME) ||
                    (seriesChecked && item.media.type == MediaType.SERIES) ||
                    (moviesChecked && item.media.type == MediaType.MOVIE);

            boolean isItemFinished = true;
            for (PartEntity p : item.parts) {
                if (p.watchedEpisodes < p.totalEpisodes) { isItemFinished = false; break; }
            }
            if (item.parts.isEmpty()) isItemFinished = false;

            boolean matchesStatus = noStatusFilter ||
                    (finishedChecked && isItemFinished) ||
                    (unfinishedChecked && !isItemFinished);

            if (matchesSearch && matchesType && matchesStatus) {
                filteredList.add(item);
            }
        }

        Collections.sort(filteredList, (o1, o2) -> {
            switch (currentSortPos) {
                case 0: return Long.compare(o2.media.lastInteractionTime, o1.media.lastInteractionTime);
                case 1: return Float.compare(o2.media.rating, o1.media.rating);
                default: return o1.media.title.compareToIgnoreCase(o2.media.title);
            }
        });

        adapter.setMediaList(filteredList);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        disposables.clear();
    }
}
