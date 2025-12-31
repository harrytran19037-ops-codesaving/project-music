package com.example.project_music;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivityHome extends AppCompatActivity implements MusicPlayerManager.MusicUpdateListener {

    private BottomNavigationView bottomNav;
    private ViewPager2 viewPager;

    private androidx.cardview.widget.CardView miniPlayerLayout;
    private ImageView imgMiniAlbum;
    private TextView tvMiniTitle, tvMiniArtist;
    private ImageButton btnMiniPlay;

    private static final int HOME_TAB_INDEX = 0;
    private static final int LIBRARY_TAB_INDEX = 1;
    private static final int ACCOUNT_TAB_INDEX = 2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main_home);

        // 1. Ánh xạ Navigation và ViewPager
        bottomNav = findViewById(R.id.bottomNav);
        viewPager = findViewById(R.id.view_pager);

        // 2. Ánh xạ Mini Player
        miniPlayerLayout = findViewById(R.id.layout_mini_player);
        imgMiniAlbum = findViewById(R.id.img_mini_album);
        tvMiniTitle = findViewById(R.id.tv_mini_title);
        tvMiniArtist = findViewById(R.id.tv_mini_artist);
        btnMiniPlay = findViewById(R.id.btn_mini_play);

        // 3. Cấu hình ViewPager2
        FragmentViewPagerAdapter adapter = new FragmentViewPagerAdapter(this);
        viewPager.setAdapter(adapter);

        // 🌟 THÊM: Hiệu ứng chuyển cảnh (PageTransformer) trực tiếp tại đây
        viewPager.setPageTransformer((page, position) -> {
            float r = 1 - Math.abs(position);
            page.setAlpha(0.5f + r * 0.5f);
            page.setScaleY(0.9f + r * 0.1f);
        });

        setupMiniPlayerEvents();
        MusicPlayerManager.setListener(this);
        updateMiniPlayerInfo();
        setupNavigationLogic();

        // 🌟 8. QUAN TRỌNG: Khôi phục logic nút Search bị thiếu
        ImageButton btnHeaderSearch = findViewById(R.id.btnHeaderSearch);
        if (btnHeaderSearch != null) {
            btnHeaderSearch.setOnClickListener(v -> {
                if (viewPager.getCurrentItem() != HOME_TAB_INDEX) {
                    viewPager.setCurrentItem(HOME_TAB_INDEX, true);
                    viewPager.postDelayed(this::callFocusSearch, 350);
                } else {
                    callFocusSearch();
                }
            });
        }
    }

    // 🌟 PHẢI CÓ HÀM NÀY: Để gọi sang HomeFragment
    private void callFocusSearch() {
        HomeFragment homeFragment = (HomeFragment) getSupportFragmentManager()
                .findFragmentByTag("f" + HOME_TAB_INDEX);
        if (homeFragment != null) {
            homeFragment.focusSearch();
        }
    }

    private void setupMiniPlayerEvents() {
        miniPlayerLayout.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
        });

        btnMiniPlay.setOnClickListener(v -> {
            if (MusicPlayerManager.mediaPlayer == null) {
                int lastIndex = getSharedPreferences("MusicPrefs", MODE_PRIVATE).getInt("LAST_SONG_INDEX", 0);
                MusicPlayerManager.prepareSong(this, lastIndex);
            }
            MusicPlayerManager.pauseResume();
        });
    }

    @Override
    public void onMusicChanged(int index) {
        runOnUiThread(this::updateMiniPlayerInfo);
    }

    @Override
    public void onStateChanged(boolean isPlaying) {
        runOnUiThread(() -> {
            btnMiniPlay.setImageResource(isPlaying ? R.drawable.pause : R.drawable.play);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateMiniPlayerInfo();
    }

    private void updateMiniPlayerInfo() {
        int index = MusicPlayerManager.currentSongIndex;
        if (index == -1) {
            index = getSharedPreferences("MusicPrefs", MODE_PRIVATE).getInt("LAST_SONG_INDEX", 0);
        }
        tvMiniTitle.setText(MusicData.songTitles[index]);
        tvMiniArtist.setText(MusicData.songArtists[index]);
        imgMiniAlbum.setImageResource(MusicData.albumCovers[index]);
        btnMiniPlay.setImageResource(MusicPlayerManager.isPlaying ? R.drawable.pause : R.drawable.play);
    }

    private void setupNavigationLogic() {
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            hideKeyboard();
            if (itemId == R.id.Nav_home) viewPager.setCurrentItem(HOME_TAB_INDEX);
            else if (itemId == R.id.Nav_libary) viewPager.setCurrentItem(LIBRARY_TAB_INDEX);
            else if (itemId == R.id.Nav_account) viewPager.setCurrentItem(ACCOUNT_TAB_INDEX);
            else return false;
            return true;
        });

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                if (position != HOME_TAB_INDEX) hideKeyboard();
                switch (position) {
                    case HOME_TAB_INDEX: bottomNav.setSelectedItemId(R.id.Nav_home); break;
                    case LIBRARY_TAB_INDEX: bottomNav.setSelectedItemId(R.id.Nav_libary); break;
                    case ACCOUNT_TAB_INDEX: bottomNav.setSelectedItemId(R.id.Nav_account); break;
                }
            }
        });
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        View view = getCurrentFocus();
        if (view != null && imm != null) {
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        MusicPlayerManager.setListener(null);
    }
}