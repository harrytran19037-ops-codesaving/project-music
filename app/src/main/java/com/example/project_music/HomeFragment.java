package com.example.project_music;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class HomeFragment extends Fragment implements MusicItemClickListener {

    private View view;
    private RecyclerView rcvdata;
    private Music_Adapter musicAdapter;
    private List<Music> musicList;
    private EditText edtSearch;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        view = inflater.inflate(R.layout.home_fragment, container, false);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 1. Ánh xạ View
        edtSearch = view.findViewById(R.id.edtSearch);
        rcvdata = view.findViewById(R.id.rcvdata);

        // 2. Thiết lập RecyclerView
        rcvdata.setLayoutManager(new LinearLayoutManager(getContext()));
        musicList = MusicData.getListMusic();
        musicAdapter = new Music_Adapter(musicList, this);
        rcvdata.setAdapter(musicAdapter);

        // 3. Xử lý sự kiện tìm kiếm khi gõ chữ
        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Gọi hàm filter trong Adapter (Bạn cần thêm hàm này vào Adapter)
                if (musicAdapter != null) {
                    musicAdapter.filter(s.toString());
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    // 🌟 Hàm được gọi từ MainActivityHome để focus vào ô nhập liệu
    public void focusSearch() {
        if (view != null) {
            EditText edtSearch = view.findViewById(R.id.edtSearch);
            if (edtSearch != null) {
                edtSearch.requestFocus(); // Nhảy con trỏ vào ô nhập
                // Hiện bàn phím tự động
                InputMethodManager imm = (InputMethodManager) requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
                imm.showSoftInput(edtSearch, InputMethodManager.SHOW_IMPLICIT);
            }
        }
    }

    @Override
    public void onMusicItemClick(int position) {
        Intent intent = new Intent(getActivity(), MainActivity.class);
        intent.putExtra("SONG_INDEX", position);
        startActivity(intent);
    }
}

// Trong HomeFragment.java
