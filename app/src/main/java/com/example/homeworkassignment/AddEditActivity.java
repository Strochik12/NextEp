package com.example.homeworkassignment;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.ColorUtils;
import androidx.palette.graphics.Palette;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.example.homeworkassignment.api.AniListApi;
import com.example.homeworkassignment.api.AniListRequest;
import com.example.homeworkassignment.api.AniListResponse;
import com.example.homeworkassignment.api.TvMazeApi;
import com.example.homeworkassignment.api.TvMazeSearchResponse;
import com.example.homeworkassignment.api.TvMazeSeason;
import com.example.homeworkassignment.data.AppDatabase;
import com.example.homeworkassignment.data.MediaEntity;
import com.example.homeworkassignment.data.MediaType;
import com.example.homeworkassignment.data.PartEntity;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava3.RxJava3CallAdapterFactory;
import retrofit2.converter.gson.GsonConverterFactory;

public class AddEditActivity extends AppCompatActivity {

    private EditText etTitle;
    private TextInputEditText etPosterUrl, etNote;
    private TextInputLayout tilPosterUrl;
    private AutoCompleteTextView actvType;
    private RatingBar ratingBar;
    private ImageView imgPreview;
    private View viewVignette;
    private RecyclerView rvParts;
    private PartEditAdapter partsAdapter;
    private final List<PartEntity> partsList = new ArrayList<>();
    
    private AppDatabase db;
    private AniListApi aniListApi;
    private TvMazeApi tvMazeApi;
    private final CompositeDisposable disposables = new CompositeDisposable();
    private long mediaId = -1;
    private String localImagePath = null;
    private MediaType selectedType = MediaType.ANIME;

    private final ActivityResultLauncher<Intent> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri selectedImageUri = result.getData().getData();
                    handleGalleryImage(selectedImageUri);
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit);

        db = AppDatabase.getInstance(this);
        initRetrofit();
        initViews();

        mediaId = getIntent().getLongExtra("MEDIA_ID", -1);
        if (mediaId != -1) {
            loadMediaData();
        } else {
            addNewPart();
        }
    }

    private void initRetrofit() {
        Retrofit aniListRetrofit = new Retrofit.Builder()
                .baseUrl("https://graphql.anilist.co/")
                .addConverterFactory(GsonConverterFactory.create())
                .addCallAdapterFactory(RxJava3CallAdapterFactory.create())
                .build();
        aniListApi = aniListRetrofit.create(AniListApi.class);

        Retrofit tvMazeRetrofit = new Retrofit.Builder()
                .baseUrl("https://api.tvmaze.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .addCallAdapterFactory(RxJava3CallAdapterFactory.create())
                .build();
        tvMazeApi = tvMazeRetrofit.create(TvMazeApi.class);
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        etTitle = findViewById(R.id.etTitle);
        etPosterUrl = findViewById(R.id.etPosterUrl);
        tilPosterUrl = findViewById(R.id.tilPosterUrl);
        etNote = findViewById(R.id.etNote);
        actvType = findViewById(R.id.actvType);
        ratingBar = findViewById(R.id.ratingBar);
        rvParts = findViewById(R.id.rvParts);
        imgPreview = findViewById(R.id.imgPreview);
        //viewVignette = findViewById(R.id.gradientOverlay);

        String[] typeOptions = new String[MediaType.values().length];
        for (int i = 0; i < MediaType.values().length; i++) typeOptions[i] = MediaType.values()[i].name();
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(this, 
                android.R.layout.simple_dropdown_item_1line, typeOptions);
        actvType.setAdapter(typeAdapter);
        actvType.setText(MediaType.ANIME.name(), false);
        actvType.setOnItemClickListener((parent, view, position, id) -> selectedType = MediaType.values()[position]);

        partsAdapter = new PartEditAdapter(partsList);
        rvParts.setAdapter(partsAdapter);

        findViewById(R.id.btnAddPart).setOnClickListener(v -> addNewPart());
        findViewById(R.id.btnSave).setOnClickListener(v -> saveMedia());
        
        findViewById(R.id.btnPickGallery).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            galleryLauncher.launch(intent);
        });

        findViewById(R.id.btnUrlInput).setOnClickListener(v -> {
            tilPosterUrl.setVisibility(tilPosterUrl.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
        });

        etPosterUrl.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                String url = etPosterUrl.getText().toString().trim();
                if (!url.isEmpty()) updatePreviewAndBackground(url);
            }
        });
    }

    private void updatePreviewAndBackground(Object source) {
        Glide.with(this)
                .asBitmap()
                .load(source)
                .into(new CustomTarget<Bitmap>() {
                    @Override
                    public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                        imgPreview.setImageBitmap(resource);
                        applyVibe(resource);
                    }
                    @Override public void onLoadCleared(@Nullable Drawable placeholder) {}
                });
    }

    private void applyVibe(Bitmap bitmap) {
        Palette.from(bitmap).generate(palette -> {
            if (palette == null) return;
            
            int color = palette.getDominantColor(0xFF1F1F1F);
            float[] hsl = new float[3];
            ColorUtils.colorToHSL(color, hsl);
            hsl[1] *= 0.4f; 
            hsl[2] = 0.12f; 
            int darkenedColor = ColorUtils.HSLToColor(hsl);

            View mainLayout = findViewById(R.id.main_scroll_view);
            if (mainLayout != null) mainLayout.setBackgroundColor(darkenedColor);

            /*
            GradientDrawable vignette = new GradientDrawable();
            vignette.setGradientType(GradientDrawable.LINEAR_GRADIENT);
            vignette.setGradientRadius(imgPreview.getWidth() * 0.5f);
            vignette.setColors(new int[]{0x00000000, darkenedColor});
            if (viewVignette != null) viewVignette.setBackground(vignette);
            */
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_add_edit, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_search) {
            showSearchDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showSearchDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_search);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);

        MaterialButtonToggleGroup toggle = dialog.findViewById(R.id.toggleSearchSource);
        EditText etOnlineSearch = dialog.findViewById(R.id.etOnlineSearch);
        RecyclerView rv = dialog.findViewById(R.id.rvSearchResults);
        ProgressBar pb = dialog.findViewById(R.id.progressBar);

        SearchAdapter adapter = new SearchAdapter(new SearchAdapter.OnItemClickListener() {
            @Override
            public void onAnimeClick(AniListResponse.Media anime) {
                importAniListMedia(anime);
                dialog.dismiss();
            }
            @Override
            public void onTvClick(TvMazeSearchResponse.Show show) {
                importTvMazeMedia(show);
                dialog.dismiss();
            }
        });
        rv.setAdapter(adapter);

        etOnlineSearch.setOnEditorActionListener((v, actionId, event) -> {
            String query = etOnlineSearch.getText().toString().trim();
            if (!query.isEmpty()) {
                pb.setVisibility(View.VISIBLE);
                if (toggle.getCheckedButtonId() == R.id.btnSourceAnime) performAniListSearch(query, pb, adapter);
                else performTvMazeSearch(query, pb, adapter);
            }
            return true;
        });
        dialog.show();
    }

    private void performAniListSearch(String query, ProgressBar pb, SearchAdapter adapter) {
        String gql = "query ($search: String) { Page (perPage: 10) { media (search: $search, type: ANIME) { " +
                "id title { romaji english } coverImage { large } episodes " +
                "relations { edges { relationType node { id title { romaji english } episodes } } } " +
                "} } }";
        AniListRequest request = new AniListRequest(gql, query);
        disposables.add(aniListApi.searchAnime(request)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(response -> { pb.setVisibility(View.GONE); adapter.setAniListResults(response.data.page.media); }, 
                        t -> { pb.setVisibility(View.GONE); Toast.makeText(this, "AniList Error", Toast.LENGTH_SHORT).show(); }));
    }

    private void performTvMazeSearch(String query, ProgressBar pb, SearchAdapter adapter) {
        disposables.add(tvMazeApi.searchShows(query)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(response -> { pb.setVisibility(View.GONE); adapter.setTvMazeResults(response); }, 
                        t -> { pb.setVisibility(View.GONE); Toast.makeText(this, "TvMaze Error", Toast.LENGTH_SHORT).show(); }));
    }

    private void importAniListMedia(AniListResponse.Media anime) {
        etTitle.setText(anime.getDisplayName());
        etPosterUrl.setText(anime.coverImage.large);
        selectedType = MediaType.ANIME;
        actvType.setText(MediaType.ANIME.name(), false);
        partsList.clear();
        partsList.add(new PartEntity(0, anime.getDisplayName(), anime.episodes != null ? anime.episodes : 12, 0, 0));
        if (anime.relations != null && anime.relations.edges != null) {
            int order = 1;
            for (AniListResponse.Edge edge : anime.relations.edges) {
                if ("SEQUEL".equals(edge.relationType)) {
                    partsList.add(new PartEntity(0, edge.node.getDisplayName(), edge.node.episodes != null ? edge.node.episodes : 12, 0, order++));
                }
            }
        }
        partsAdapter.notifyDataSetChanged();
        updatePreviewAndBackground(anime.coverImage.large);
    }

    private void importTvMazeMedia(TvMazeSearchResponse.Show show) {
        etTitle.setText(show.name);
        if (show.image != null) etPosterUrl.setText(show.image.original);
        selectedType = show.type.toLowerCase().contains("scripted") ? MediaType.SERIES : MediaType.MOVIE;
        actvType.setText(selectedType.name(), false);
        disposables.add(tvMazeApi.getSeasons(show.id)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(seasons -> {
                    partsList.clear();
                    for (TvMazeSeason s : seasons) partsList.add(new PartEntity(0, "Season " + s.number, s.episodeOrder != null ? s.episodeOrder : 10, 0, s.number - 1));
                    if (partsList.isEmpty()) partsList.add(new PartEntity(0, "Part 1", 1, 0, 0));
                    partsAdapter.notifyDataSetChanged();
                }, t -> Toast.makeText(this, "Failed to load seasons", Toast.LENGTH_SHORT).show()));
        if (show.image != null) updatePreviewAndBackground(show.image.original);
    }

    private void handleGalleryImage(Uri uri) {
        try {
            String fileName = "poster_" + UUID.randomUUID().toString() + ".jpg";
            File destFile = new File(getFilesDir(), fileName);
            InputStream inputStream = getContentResolver().openInputStream(uri);
            OutputStream outputStream = new FileOutputStream(destFile);
            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) > 0) outputStream.write(buffer, 0, length);
            outputStream.close(); inputStream.close();
            localImagePath = destFile.getAbsolutePath();
            updatePreviewAndBackground(destFile);
            etPosterUrl.setText("");
            tilPosterUrl.setVisibility(View.GONE);
        } catch (IOException e) { Toast.makeText(this, "Failed to copy image", Toast.LENGTH_SHORT).show(); }
    }

    private void addNewPart() {
        partsList.add(new PartEntity(0, "Part " + (partsList.size() + 1), 12, 0, partsList.size()));
        partsAdapter.notifyItemInserted(partsList.size() - 1);
    }

    private void loadMediaData() {
        disposables.add(db.mediaDao().getMediaById(mediaId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .firstElement()
                .subscribe(data -> {
                    etTitle.setText(data.media.title);
                    etPosterUrl.setText(data.media.posterUrl);
                    etNote.setText(data.media.note);
                    ratingBar.setRating(data.media.rating);
                    selectedType = data.media.type;
                    actvType.setText(selectedType.name(), false);
                    localImagePath = data.media.posterUrl;
                    updatePreviewAndBackground(data.media.posterUrl);
                    partsList.clear(); partsList.addAll(data.parts); partsAdapter.notifyDataSetChanged();
                }, throwable -> Toast.makeText(this, "Error loading data", Toast.LENGTH_SHORT).show()));
    }

    private void saveMedia() {
        String title = etTitle.getText().toString().trim();
        if (title.isEmpty()) { etTitle.setError("Title is required"); return; }
        String url = etPosterUrl.getText().toString().trim();
        if (!url.isEmpty() && (localImagePath == null || !url.equals(localImagePath))) downloadAndSaveImage(url);
        else completeSave(localImagePath);
    }

    private void downloadAndSaveImage(String url) {
        Glide.with(this).asBitmap().load(url).into(new CustomTarget<Bitmap>() {
            @Override
            public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                try {
                    File file = new File(getFilesDir(), "poster_" + UUID.randomUUID().toString() + ".jpg");
                    FileOutputStream out = new FileOutputStream(file);
                    resource.compress(Bitmap.CompressFormat.JPEG, 90, out);
                    out.flush(); out.close();
                    completeSave(file.getAbsolutePath());
                } catch (IOException e) { completeSave(url); }
            }
            @Override public void onLoadCleared(@Nullable Drawable p) {}
            @Override public void onLoadFailed(@Nullable android.graphics.drawable.Drawable e) { completeSave(url); }
        });
    }

    private void completeSave(String imagePath) {
        MediaEntity media = new MediaEntity(etTitle.getText().toString().trim(), imagePath,
                ratingBar.getRating(), selectedType, etNote.getText().toString().trim());
        media.lastInteractionTime = System.currentTimeMillis();
        if (mediaId != -1) {
            media.id = mediaId;
            disposables.add(db.mediaDao().updateMedia(media).andThen(db.mediaDao().deletePartsForMedia(mediaId))
                    .subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(() -> saveParts(mediaId)));
        } else {
            disposables.add(db.mediaDao().insertMedia(media).subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread()).subscribe(this::saveParts));
        }
    }

    private void saveParts(long id) {
        List<io.reactivex.rxjava3.core.Completable> inserts = new ArrayList<>();
        for (PartEntity p : partsList) { p.mediaId = id; p.partId = 0; inserts.add(db.mediaDao().insertPart(p)); }
        if (inserts.isEmpty()) { finish(); return; }
        disposables.add(io.reactivex.rxjava3.core.Completable.merge(inserts).subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread()).subscribe(this::finish));
    }

    @Override
    protected void onDestroy() { super.onDestroy(); disposables.clear(); }

    private static class SearchAdapter extends RecyclerView.Adapter<SearchAdapter.VH> {
        private final List<AniListResponse.Media> aniResults = new ArrayList<>();
        private final List<TvMazeSearchResponse> tvResults = new ArrayList<>();
        private final OnItemClickListener listener;
        private boolean isAnimeMode = true;

        SearchAdapter(OnItemClickListener l) { this.listener = l; }

        public void setAniListResults(List<AniListResponse.Media> list) {
            isAnimeMode = true;
            aniResults.clear(); if(list!=null) aniResults.addAll(list);
            notifyDataSetChanged();
        }

        public void setTvMazeResults(List<TvMazeSearchResponse> list) {
            isAnimeMode = false;
            tvResults.clear(); if(list!=null) tvResults.addAll(list);
            notifyDataSetChanged();
        }

        @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
            return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_search_result, p, false));
        }

        @Override public void onBindViewHolder(@NonNull VH h, int p) {
            if (isAnimeMode) {
                AniListResponse.Media a = aniResults.get(p);
                h.t.setText(a.getDisplayName());
                h.d.setText("Episodes: " + (a.episodes != null ? a.episodes : "?"));
                Glide.with(h.itemView).load(a.coverImage.large).into(h.i);
                h.itemView.setOnClickListener(v -> listener.onAnimeClick(a));
            } else {
                TvMazeSearchResponse.Show s = tvResults.get(p).show;
                h.t.setText(s.name);
                h.d.setText("Type: " + s.type);
                if (s.image != null) Glide.with(h.itemView).load(s.image.medium).into(h.i);
                h.itemView.setOnClickListener(v -> listener.onTvClick(s));
            }
        }

        @Override public int getItemCount() { return isAnimeMode ? aniResults.size() : tvResults.size(); }

        static class VH extends RecyclerView.ViewHolder {
            ImageView i; TextView t, d;
            VH(View v) { super(v); i=v.findViewById(R.id.imgSearchPoster); t=v.findViewById(R.id.tvSearchTitle); d=v.findViewById(R.id.tvSearchDetails); }
        }

        interface OnItemClickListener {
            void onAnimeClick(AniListResponse.Media anime);
            void onTvClick(TvMazeSearchResponse.Show show);
        }
    }
}
