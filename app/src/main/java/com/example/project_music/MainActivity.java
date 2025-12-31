package com.example.project_music;

import static com.example.project_music.MusicPlayerManager.mediaPlayer;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.LinearInterpolator;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private ImageView imageView4, albumImage1;
    private TextView textViewNamemusic, textViewnghesi, tvStartTime, tvEndTime;
    private SeekBar seekBar;
    private ImageButton btnPlay, btnPrevious, btnSkip, btnThoat;
    private Handler handler = new Handler();
    private ObjectAnimator rotation;
    private int currentSongIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // 1. Ánh xạ View
        seekBar = findViewById(R.id.seekBar);
        tvStartTime = findViewById(R.id.textViewStart);
        tvEndTime = findViewById(R.id.textViewEnd);
        btnPlay = findViewById(R.id.btnPlay);
        albumImage1 = findViewById(R.id.imageView3);
        btnPrevious = findViewById(R.id.btnPrevious);
        btnSkip = findViewById(R.id.btnSkip);
        textViewnghesi = findViewById(R.id.textViewnghesi);
        textViewNamemusic = findViewById(R.id.textViewNamemusic);
        imageView4 = findViewById(R.id.imageView4);
        btnThoat = findViewById(R.id.btnthoat);

        // 2. Định nghĩa Animation
        rotation = ObjectAnimator.ofFloat(albumImage1, "rotation", 0f, 360f);
        rotation.setDuration(10000);
        rotation.setRepeatCount(ValueAnimator.INFINITE);
        rotation.setInterpolator(new LinearInterpolator());

        // 3. Xử lý Intent
        Intent intent = getIntent();
        int intentIndex = intent.getIntExtra("SONG_INDEX", -1);

        if (intentIndex != -1) {
            // Nếu click từ danh sách -> Phát bài mới
            currentSongIndex = intentIndex;
            loadAndPlaySong(currentSongIndex);
        } else {
            // Nếu quay lại từ trang chủ -> Chỉ cập nhật giao diện theo Manager
            currentSongIndex = MusicPlayerManager.currentSongIndex;
            if (currentSongIndex == -1) currentSongIndex = getLastPlayedSong();

            updateSongInfo();
            if (MusicPlayerManager.isPlaying) {
                btnPlay.setImageResource(R.drawable.pause);
                rotation.start();
                updateSeekBar();
            }
        }

        // 4. Các sự kiện Click
        btnPlay.setOnClickListener(v -> {
            MusicPlayerManager.pauseResume();
            if (MusicPlayerManager.isPlaying) {
                btnPlay.setImageResource(R.drawable.pause);
                if (rotation.isPaused()) rotation.resume(); else rotation.start();
                updateSeekBar();
            } else {
                btnPlay.setImageResource(R.drawable.play);
                rotation.pause();
            }
        });

        btnThoat.setOnClickListener(v -> finish());
        btnSkip.setOnClickListener(v -> skipsong());
        btnPrevious.setOnClickListener(v -> previoussong());

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && mediaPlayer != null) {
                    mediaPlayer.seekTo(progress);
                    tvStartTime.setText(formatTime(progress / 1000));
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    private void loadAndPlaySong(int index) {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.release();
        }

        currentSongIndex = index;
        saveLastPlayedSong(index);
        MusicPlayerManager.currentSongIndex = index;

        mediaPlayer = MediaPlayer.create(this, MusicData.songList[currentSongIndex]);
        if (mediaPlayer == null) return;

        updateSongInfo();
        setCompletionListener();
        mediaPlayer.start();
        MusicPlayerManager.isPlaying = true;
        btnPlay.setImageResource(R.drawable.pause);
        rotation.start();
        updateSeekBar();
    }

    private void updateSongInfo() {
        textViewNamemusic.setText(MusicData.songTitles[currentSongIndex]);
        textViewnghesi.setText(MusicData.songArtists[currentSongIndex]);
        albumImage1.setImageResource(MusicData.albumCovers[currentSongIndex]);
        imageView4.setImageResource(MusicData.albumCovers[currentSongIndex]);

        if (mediaPlayer != null) {
            tvEndTime.setText(formatTime(mediaPlayer.getDuration() / 1000));
            seekBar.setMax(mediaPlayer.getDuration());
        }
    }

    private void updateSeekBar() {
        handler.removeCallbacksAndMessages(null);
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (mediaPlayer != null && MusicPlayerManager.isPlaying) {
                    int pos = mediaPlayer.getCurrentPosition();
                    seekBar.setProgress(pos);
                    tvStartTime.setText(formatTime(pos / 1000));
                    handler.postDelayed(this, 1000);
                }
            }
        }, 0);
    }

    private void skipsong() {
        currentSongIndex = (currentSongIndex + 1) % MusicData.songList.length;
        loadAndPlaySong(currentSongIndex);
    }

    private void previoussong() {
        currentSongIndex = (currentSongIndex - 1 + MusicData.songList.length) % MusicData.songList.length;
        loadAndPlaySong(currentSongIndex);
    }

    private void setCompletionListener() {
        if (mediaPlayer != null) {
            mediaPlayer.setOnCompletionListener(mp -> skipsong());
        }
    }

    private String formatTime(int seconds) {
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }

    private void saveLastPlayedSong(int index) {
        getSharedPreferences("MusicPrefs", MODE_PRIVATE).edit().putInt("LAST_SONG_INDEX", index).apply();
    }

    private int getLastPlayedSong() {
        return getSharedPreferences("MusicPrefs", MODE_PRIVATE).getInt("LAST_SONG_INDEX", 0);
    }
}