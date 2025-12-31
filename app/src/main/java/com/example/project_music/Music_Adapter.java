package com.example.project_music;

import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.ImageButton;
import android.widget.SeekBar;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class Music_Adapter extends RecyclerView.Adapter<Music_Adapter.MusicViewHolder> {

    private List<Music> mListMusic;
    private List<Music> mListMusicFull;
    private MusicItemClickListener mListener;

    // Handler để cập nhật SeekBar theo thời gian thực
    private Handler mHandler = new Handler(Looper.getMainLooper());
    private Runnable mUpdateSeekBarRunnable;

    public Music_Adapter(List<Music> mListMusic, MusicItemClickListener listener) {
        this.mListMusic = mListMusic;
        this.mListener = listener;
        this.mListMusicFull = new ArrayList<>(mListMusic);
    }

    @NonNull
    @Override
    public MusicViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.layout_list_music_item, parent, false);
        return new MusicViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MusicViewHolder holder, int position) {
        Music music = mListMusic.get(position);
        if (music == null) return;

        holder.Album.setImageResource(music.getResourceID());
        holder.Artist.setText(music.getArtist());
        holder.Title.setText(music.getTitle());

        int realIndex = findRealIndex(music);

        // 1. Hiển thị View (Trước đó bạn để GONE)
        holder.seekBar.setVisibility(View.VISIBLE);
        holder.btnPlay.setVisibility(View.VISIBLE);

        // 2. Kiểm tra nếu bài này đang được phát trong Manager
        if (MusicPlayerManager.currentSongIndex == realIndex) {
            // Đổi icon tương ứng trạng thái Play/Pause
            holder.btnPlay.setImageResource(MusicPlayerManager.isPlaying ? R.drawable.pause : R.drawable.play);

            // Cấu hình SeekBar
            if (MusicPlayerManager.mediaPlayer != null) {
                holder.seekBar.setMax(MusicPlayerManager.mediaPlayer.getDuration());
                startUpdatingSeekBar(holder);
            }
        } else {
            // Bài khác đang phát hoặc chưa phát
            holder.btnPlay.setImageResource(R.drawable.play);
            holder.seekBar.setProgress(0);
        }

        // 3. Xử lý click nút Play trên dòng nhạc
        holder.btnPlay.setOnClickListener(v -> {
            if (realIndex == MusicPlayerManager.currentSongIndex) {
                // Đang nghe đúng bài này -> Pause hoặc Resume
                MusicPlayerManager.pauseResume();
            } else {
                // Phát bài mới hoàn toàn
                MusicPlayerManager.prepareSong(v.getContext(), realIndex);
                MusicPlayerManager.mediaPlayer.start();
                MusicPlayerManager.isPlaying = true;
            }

            // --- ĐOẠN QUAN TRỌNG: Cập nhật Mini Player ---
            if (MusicPlayerManager.listener != null) {
                // Báo cho MainActivityHome biết bài hát đã đổi để cập nhật Mini Player (Ảnh, Tên)
                MusicPlayerManager.listener.onMusicChanged(realIndex);
                // Báo trạng thái Play/Pause để Mini Player đổi icon nút bấm
                MusicPlayerManager.listener.onStateChanged(MusicPlayerManager.isPlaying);
            }
            // ----------------------------------------------

            notifyDataSetChanged();
        });

        // 4. Xử lý khi người dùng kéo SeekBar thủ công
        holder.seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && MusicPlayerManager.currentSongIndex == realIndex) {
                    MusicPlayerManager.mediaPlayer.seekTo(progress);
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Click vào cả dòng vẫn mở màn hình chi tiết như cũ
        holder.itemView.setOnClickListener(v -> {
            if (mListener != null) mListener.onMusicItemClick(realIndex);
        });


    }
    @Override
    public void onViewRecycled(@NonNull MusicViewHolder holder) {
        super.onViewRecycled(holder);
        // Ngừng cập nhật SeekBar khi View bị thu hồi để tránh tốn tài nguyên và lỗi hiển thị
        mHandler.removeCallbacksAndMessages(holder.seekBar);
    }

    // Hàm cập nhật tiến trình SeekBar mỗi giây
    private void startUpdatingSeekBar(MusicViewHolder holder) {
        // 1. Xóa tất cả các lịch trình cũ gắn với SeekBar này để tránh bị "nhảy" progress
        mHandler.removeCallbacksAndMessages(holder.seekBar);

        // 2. Tạo logic cập nhật
        Runnable runnable = new Runnable() {
            @Override
            public void run() {
                int currentPosInList = holder.getAdapterPosition();

                // Kiểm tra các điều kiện an toàn:
                // - MediaPlayer phải đang chạy.
                // - Bài hát trong Manager phải trùng với bài hát tại vị trí hiện tại của Holder.
                if (MusicPlayerManager.mediaPlayer != null &&
                        MusicPlayerManager.isPlaying &&
                        currentPosInList != RecyclerView.NO_POSITION) {

                    Music currentMusic = mListMusic.get(currentPosInList);
                    if (findRealIndex(currentMusic) == MusicPlayerManager.currentSongIndex) {

                        int currentPos = MusicPlayerManager.mediaPlayer.getCurrentPosition();
                        holder.seekBar.setProgress(currentPos);

                        // Lặp lại sau 1 giây, dùng token là holder.seekBar để dễ quản lý
                        mHandler.postAtTime(this, holder.seekBar, android.os.SystemClock.uptimeMillis() + 1000);
                    }
                }
            }
        };

        // 3. Kích hoạt luồng cập nhật
        mHandler.post(runnable);
    }

    private int findRealIndex(Music music) {
        for (int i = 0; i < mListMusicFull.size(); i++) {
            if (mListMusicFull.get(i).getTitle().equals(music.getTitle())) {
                return i;
            }
        }
        return 0;
    }

    @Override
    public int getItemCount() {
        return (mListMusic != null) ? mListMusic.size() : 0;
    }

    public void filter(String query) {
        mListMusic.clear();
        if (query.isEmpty()) {
            mListMusic.addAll(mListMusicFull);
        } else {
            String filterPattern = query.toLowerCase().trim();
            for (Music item : mListMusicFull) {
                if (item.getTitle().toLowerCase().contains(filterPattern) ||
                        item.getArtist().toLowerCase().contains(filterPattern)) {
                    mListMusic.add(item);
                }
            }
        }
        notifyDataSetChanged();
    }

    public class MusicViewHolder extends RecyclerView.ViewHolder {
        private ImageView Album;
        private TextView Title, Artist;
        private SeekBar seekBar;
        private ImageButton btnPlay;

        public MusicViewHolder(@NonNull View itemView) {
            super(itemView);
            Album = itemView.findViewById(R.id.Album1);
            Title = itemView.findViewById(R.id.tvTitle1);
            Artist = itemView.findViewById(R.id.tvArtist1);
            seekBar = itemView.findViewById(R.id.seekBar);
            btnPlay = itemView.findViewById(R.id.btnPlay);
        }
    }
}