package com.example.project_music;

import java.util.ArrayList;
import java.util.List;

public class MusicData {

    public static final int[] songList = {
            R.raw.nhac1,
            R.raw.nhac2,
            R.raw.nhac3,
            R.raw.nhac4,
            R.raw.nhac5,
            R.raw.nhac6,
    };

    public static final String[] songTitles = {
            "PARADISE",
            "Chilling Warm",
            "Fun pop background music",
            "Warm",
            "SnowFall",
            "Nigth"

    };

    public static final String[] songArtists = {
            "Nghệ sĩ 1",
            "Nghệ sĩ 2",
            "Nghệ sĩ 3",
            "Nghệ sĩ 4",
            "Nghệ sĩ 5",
            "Nghệ sĩ 6"

    };

    public static final int[] albumCovers = {
            R.drawable.img,
            R.drawable.img2,
            R.drawable.ikoliks,
            R.drawable.img1_music,
            R.drawable.img2_music,
            R.drawable.img3_music
    };

    // Hàm này dành cho LibraryFragment (Dùng model Song)
    public static List<Song> getListSongs() {
        List<Song> list = new ArrayList<>();
        for (int i = 0; i < songTitles.length; i++) {
            list.add(new Song(songTitles[i], songArtists[i], albumCovers[i]));
        }
        return list;
    }

    // 🌟 THÊM HÀM NÀY: Dành cho HomeFragment (Dùng model Music)
    // Hàm này sẽ giúp dòng "getListMusic" bên HomeFragment hết bị đỏ
    public static List<Music> getListMusic() {
        List<Music> list = new ArrayList<>();
        for (int i = 0; i < songTitles.length; i++) {
            // Lưu ý: Kiểm tra constructor của lớp Music của bạn có đúng thứ tự (Ảnh, Tên, Nghệ sĩ) không
            list.add(new Music(albumCovers[i], songTitles[i], songArtists[i]));
        }
        return list;
    }
}