package com.xconn.search;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.File;
import java.io.FileNotFoundException;

/**
 * Minimal FileProvider equivalent (no AndroidX in this manual build):
 * serves only the downloaded update APK from app-private dirs so the
 * package installer can read it via a content:// URI with a grant.
 */
public class ApkProvider extends ContentProvider {
    public static final String AUTHORITY = "com.xconn.search.apkprovider";

    private File resolve(Uri uri) throws FileNotFoundException {
        String name = uri.getLastPathSegment();
        if (name == null || !name.endsWith(".apk") || name.contains("/") || name.contains("..")) {
            throw new FileNotFoundException("bad name");
        }
        File[] dirs = new File[]{
                new File(getContext().getExternalFilesDir(null), "updates"),
                new File(getContext().getCacheDir(), "updates"),
                getContext().getExternalFilesDir(null),
                getContext().getCacheDir()
        };
        for (File dir : dirs) {
            if (dir == null) continue;
            File f = new File(dir, name);
            try {
                String canonDir = dir.getCanonicalPath();
                String canonFile = f.getCanonicalPath();
                if (canonFile.startsWith(canonDir + File.separator) && f.isFile()) return f;
            } catch (Exception ignored) {}
        }
        throw new FileNotFoundException(name);
    }

    @Override public boolean onCreate() { return true; }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        return ParcelFileDescriptor.open(resolve(uri), ParcelFileDescriptor.MODE_READ_ONLY);
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection,
                        String[] selectionArgs, String sortOrder) {
        try {
            File f = resolve(uri);
            MatrixCursor c = new MatrixCursor(
                    new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE});
            c.addRow(new Object[]{f.getName(), f.length()});
            return c;
        } catch (Exception e) {
            return new MatrixCursor(
                    new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE});
        }
    }

    @Override public String getType(Uri uri) {
        return "application/vnd.android.package-archive";
    }
    @Override public Uri insert(Uri uri, ContentValues values) { return null; }
    @Override public int delete(Uri uri, String s, String[] a) { return 0; }
    @Override public int update(Uri uri, ContentValues v, String s, String[] a) { return 0; }
}
