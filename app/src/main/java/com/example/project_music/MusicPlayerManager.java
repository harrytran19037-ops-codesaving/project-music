package com.example.project_music;

import android.content.Context;
import android.media.MediaPlayer;

public class MusicPlayerManager {
    public static MediaPlayer mediaPlayer;
    public static int currentSongIndex = -1;
    public static boolean isPlaying = false;

    // 🌟 1. Thêm Interface để lắng nghe sự kiện
    public interface MusicUpdateListener {
        void onMusicChanged(int index);
        void onStateChanged(boolean isPlaying);
    }

    static MusicUpdateListener listener;

    public static void setListener(MusicUpdateListener updateListener) {
        listener = updateListener;
    }

    // 2. Cập nhật hàm pauseResume để thông báo trạng thái
    public static void pauseResume() {
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.pause();
                isPlaying = false;
            } else {
                mediaPlayer.start();
                isPlaying = true;
            }
            // Thông báo trạng thái Play/Pause thay đổi
            if (listener != null) listener.onStateChanged(isPlaying);
        }
    }

    public static void prepareSong(Context context, int index) {
        if (mediaPlayer != null) {
            mediaPlayer.release();
        }
        mediaPlayer = MediaPlayer.create(context, MusicData.songList[index]);
        currentSongIndex = index;
        isPlaying = false;
    }

    // 3. Cập nhật hàm playNext để thông báo khi đổi bài
    public static void playNext(Context context) {
        currentSongIndex = (currentSongIndex + 1) % MusicData.songList.length;

        if (mediaPlayer != null) {
            mediaPlayer.release();
        }

        mediaPlayer = MediaPlayer.create(context, MusicData.songList[currentSongIndex]);
        mediaPlayer.start();
        isPlaying = true;

        // 🌟 Thông báo cho Mini Player biết bài đã đổi để cập nhật UI ngay lập tức
        if (listener != null) {
            listener.onMusicChanged(currentSongIndex);
            listener.onStateChanged(true);
        }
    }
}