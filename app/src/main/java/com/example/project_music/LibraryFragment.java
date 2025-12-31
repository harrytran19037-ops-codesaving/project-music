package com.example.project_music;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class LibraryFragment extends Fragment {

    private RecyclerView rvPlaylist;
    private SongAdapter songAdapter;
    private List<Song> songList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.library_fragment, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 1. Ánh xạ View
        rvPlaylist = view.findViewById(R.id.rvPlaylist);

        // 2. Lấy dữ liệu từ MusicData (Thay vì khởi tạo ArrayList thủ công)
        songList = getListMusic();

        // 3. Cấu hình Adapter
        songAdapter = new SongAdapter(songList);
        rvPlaylist.setLayoutManager(new LinearLayoutManager(getContext()));
        rvPlaylist.setAdapter(songAdapter);

        // 4. Xử lý Click mở màn hình phát nhạc
        songAdapter.setOnItemClickListener(new SongAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Song song) {

            }

            @Override
            public void onItemClick(Song song, int position) {
                Intent intent = new Intent(getActivity(), MainActivity.class);
                intent.putExtra("SONG_INDEX", position);
                startActivity(intent);
            }
        });
    }

    private List<Song> getListMusic() {
        // Dữ liệu tập trung tại MusicData giúp quản lý dễ dàng hơn
        return MusicData.getListSongs();
    }
}