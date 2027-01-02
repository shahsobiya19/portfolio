package com.inam.smartlawnmaintenance.utils;

import android.content.Context;
import android.graphics.Bitmap;

import java.io.File;
import java.io.FileOutputStream;

public class ImageUtils {

    public static File bitmapToFile(Context context,
                                    Bitmap bitmap) {

        try {

            File file =
                    new File(
                            context.getCacheDir(),
                            "upload.jpg"
                    );

            FileOutputStream outputStream =
                    new FileOutputStream(file);

            bitmap.compress(
                    Bitmap.CompressFormat.JPEG,
                    100,
                    outputStream
            );

            outputStream.flush();
            outputStream.close();

            return file;

        } catch (Exception e) {

            e.printStackTrace();

            return null;

        }

    }

}