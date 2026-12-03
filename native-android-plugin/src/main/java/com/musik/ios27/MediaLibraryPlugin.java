package com.musik.ios27;

import android.Manifest;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;

import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.PermissionState;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.getcapacitor.annotation.Permission;
import com.getcapacitor.annotation.PermissionCallback;

import java.io.File;
import java.io.FileOutputStream;

@CapacitorPlugin(
    name = "MediaLibrary",
    permissions = {
        @Permission(
            alias = "audio",
            strings = {
                Manifest.permission.READ_MEDIA_AUDIO,
                Manifest.permission.READ_EXTERNAL_STORAGE
            }
        )
    }
)
public class MediaLibraryPlugin extends Plugin {

    private boolean hasAudioPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return getPermissionState("audio") == PermissionState.GRANTED ||
                   getContext().checkSelfPermission(Manifest.permission.READ_MEDIA_AUDIO) == android.content.pm.PackageManager.PERMISSION_GRANTED;
        } else {
            return getContext().checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) == android.content.pm.PackageManager.PERMISSION_GRANTED;
        }
    }

    @PluginMethod
    public void list(PluginCall call) {
        if (!hasAudioPermission()) {
            requestPermissionForAlias("audio", call, "audioPermsCallback");
            return;
        }
        querySongs(call);
    }

    @PermissionCallback
    private void audioPermsCallback(PluginCall call) {
        if (hasAudioPermission()) {
            querySongs(call);
        } else {
            call.reject("Izin akses audio ditolak oleh pengguna");
        }
    }

    private void querySongs(PluginCall call) {
        JSArray songs = new JSArray();
        ContentResolver resolver = getContext().getContentResolver();
        Uri uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
        String selection = MediaStore.Audio.Media.IS_MUSIC + " != 0";
        String[] projection = {
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.DATE_ADDED
        };

        try (Cursor cursor = resolver.query(uri, projection, selection, null, MediaStore.Audio.Media.DATE_ADDED + " DESC")) {
            if (cursor != null) {
                int idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID);
                int titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE);
                int artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST);
                int dataCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA);
                int dateCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED);

                while (cursor.moveToNext()) {
                    JSObject item = new JSObject();
                    item.put("id", cursor.getLong(idCol));
                    item.put("t", cursor.getString(titleCol));
                    item.put("a", cursor.getString(artistCol));
                    item.put("p", cursor.getString(dataCol));
                    item.put("add", cursor.getLong(dateCol));
                    songs.put(item);
                }
            }
            JSObject ret = new JSObject();
            ret.put("songs", songs);
            call.resolve(ret);
        } catch (Exception e) {
            call.reject("Gagal membaca pustaka musik: " + e.getMessage());
        }
    }

    @PluginMethod
    public void art(PluginCall call) {
        Long id = call.getLong("id");
        String path = call.getString("path");
        JSObject ret = new JSObject();

        if (id == null || path == null) {
            call.resolve(ret);
            return;
        }

        File cacheDir = new File(getContext().getCacheDir(), "album_art");
        if (!cacheDir.exists()) cacheDir.mkdirs();
        File artFile = new File(cacheDir, id + ".jpg");

        if (artFile.exists() && artFile.length() > 0) {
            ret.put("path", artFile.getAbsolutePath());
            call.resolve(ret);
            return;
        }

        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            retriever.setDataSource(path);
            byte[] embedded = retriever.getEmbeddedPicture();
            if (embedded != null) {
                Bitmap bmp = BitmapFactory.decodeByteArray(embedded, 0, embedded.length);
                if (bmp != null) {
                    try (FileOutputStream out = new FileOutputStream(artFile)) {
                        bmp.compress(Bitmap.CompressFormat.JPEG, 85, out);
                    }
                    ret.put("path", artFile.getAbsolutePath());
                }
            }
        } catch (Exception ignored) {
        } finally {
            try { retriever.release(); } catch (Exception ignored) {}
        }
        call.resolve(ret);
    }
}
