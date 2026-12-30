// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Process;
import android.provider.OpenableColumns;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.IOException;

// Runs under the test APK's own UID, without the target app's Kotlin runtime.
public class ShareProbeActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (!(getCallingPackage() + ".test").equals(getPackageName())) {
            finish();
            return;
        }
        Uri uri = getIntent().getParcelableExtra(Intent.EXTRA_STREAM);
        Intent result = new Intent();
        result.putExtra("uid", Process.myUid());
        result.putExtra("write", checkUriPermission(uri, Process.myPid(), Process.myUid(),
                Intent.FLAG_GRANT_WRITE_URI_PERMISSION));
        result.putExtra("type", getContentResolver().getType(uri));
        try (Cursor cursor = getContentResolver().query(uri, null, null, null, null);
             InputStream input = getContentResolver().openInputStream(uri)) {
            cursor.moveToFirst();
            result.putExtra("name", cursor.getString(cursor.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME)));
            // Test fixtures are small enough to return directly through Binder.
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            int count;
            while ((count = input.read(buffer)) != -1) bytes.write(buffer, 0, count);
            result.putExtra("bytes", bytes.toByteArray());
            setResult(RESULT_OK, result);
        } catch (IOException | RuntimeException failure) {
            setResult(RESULT_CANCELED, result.putExtra("error", failure.toString()));
        }
        finish();
    }
}
