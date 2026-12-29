package com.inam.smartlawnmaintenance;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import android.net.Uri;
import android.content.Intent;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import android.view.View;
import android.graphics.Bitmap;

import android.Manifest;
import android.content.pm.PackageManager;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.List;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Color;
import android.provider.MediaStore;
import android.content.ContentValues;
import android.os.Build;
import android.os.Environment;
import android.widget.Toast;

import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import com.inam.smartlawnmaintenance.network.ApiClient;
import com.inam.smartlawnmaintenance.network.ApiService;
import com.inam.smartlawnmaintenance.network.DetectionDTO;
import com.inam.smartlawnmaintenance.network.DetectionResponse;
import com.inam.smartlawnmaintenance.utils.ImageUtils;

import java.io.File;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.ArrayList;

import android.graphics.RectF;


public class MainActivity extends AppCompatActivity {

    private static final int CAMERA_PERMISSION_CODE = 100;
    private ImageView imgPreview;
    private MaterialButton btnCamera;
    private MaterialButton btnGallery;
    private MaterialButton btnDetect;
    private MaterialButton btnDownload;
    private TextView txtResult;

    private Bitmap selectedBitmap;
    private List<Detection> currentDetections = new ArrayList<>();      // Android stores the detections recieved form the server
    private DetectionOverlay detectionOverlay;
    private ApiService apiService;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        apiService =
                ApiClient
                        .getClient()
                        .create(ApiService.class);

        imgPreview = findViewById(R.id.imgPreview);
        btnCamera = findViewById(R.id.btnCamera);
        btnGallery = findViewById(R.id.btnGallery);
        btnDetect = findViewById(R.id.btnDetect);
        btnDownload = findViewById(R.id.btnDownload);
        btnDownload.setEnabled(false);
        btnDownload.setAlpha(0.4f);

        btnDetect.setEnabled(false);
        btnDetect.setAlpha(0.4f);
        txtResult = findViewById(R.id.txtResult);
        detectionOverlay = findViewById(R.id.detectionOverlay);


        btnDownload.setOnClickListener(v -> {

            saveDetectedImage();

        });

        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {

                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {

                        Uri imageUri = result.getData().getData();

                        try {

                            selectedBitmap = MediaStore.Images.Media.getBitmap(
                                    getContentResolver(),
                                    imageUri
                            );

                            imgPreview.setImageBitmap(selectedBitmap);

                            detectionOverlay.setImageSize(
                                    selectedBitmap.getWidth(),
                                    selectedBitmap.getHeight()
                            );

                            detectionOverlay.setDetections(new java.util.ArrayList<>());

                        } catch (Exception e) {

                            e.printStackTrace();

                        }

                        imgPreview.setAlpha(1.0f);

                            // Hide the placeholder text
                        findViewById(R.id.txtNoImage).setVisibility(View.GONE);

                            // Enable Detect button
                        btnDetect.setEnabled(true);
                        btnDetect.setAlpha(1.0f);
                        btnDownload.setEnabled(false);

                            // Reset result
                        txtResult.setText("✅ Image ready for detection.");
                    }
                });


        btnCamera.setOnClickListener(v -> {

            if (ContextCompat.checkSelfPermission(
                    MainActivity.this,
                    Manifest.permission.CAMERA)
                    != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(
                        MainActivity.this,
                        new String[]{Manifest.permission.CAMERA},
                        CAMERA_PERMISSION_CODE);

            } else {

                cameraLauncher.launch(null);

            }

        });


//---------- Gallery Button ---------//
        btnGallery.setOnClickListener(v -> {

            Intent intent = new Intent(Intent.ACTION_PICK);

            intent.setType("image/*");

            galleryLauncher.launch(intent);

        });


//---------Detect Button---------------//
        btnDetect.setOnClickListener(v -> {

            if (selectedBitmap == null) {
                txtResult.setText("⚠️ Please select an image first.");
                return;
            }

            // Disable button while detection is running
            btnDetect.setEnabled(false);
            btnDetect.setAlpha(0.5f);

            // Disable download until detection is complete
            btnDownload.setEnabled(false);
            btnDownload.setAlpha(0.5f);

            // Show progress message
            txtResult.setText(
                    "☁️ Connecting to Local Server...\n" +
                            "🤖 Running YOLOv9-S detection...\n" +
                            "⏳ Please wait..."
            );

            File imageFile = ImageUtils.bitmapToFile(
                    MainActivity.this,
                    selectedBitmap
            );

            if (imageFile == null) {

                txtResult.setText(
                        "❌ Failed to prepare image."
                );

                // Re-enable Detect button
                btnDetect.setEnabled(true);
                btnDetect.setAlpha(1.0f);

                return;
            }

            Call<DetectionResponse> call =
                    apiService.predict(
                            okhttp3.MultipartBody.Part.createFormData(
                                    "file",
                                    imageFile.getName(),
                                    okhttp3.RequestBody.create(
                                            imageFile,
                                            okhttp3.MediaType.parse("image/*")
                                    )
                            )
                    );

            call.enqueue(new Callback<DetectionResponse>() {

                @Override
                public void onResponse(
                        Call<DetectionResponse> call,
                        Response<DetectionResponse> response) {

                    // Re-enable Detect button
                    btnDetect.setEnabled(true);
                    btnDetect.setAlpha(1.0f);

                    if (response.isSuccessful()
                            && response.body() != null) {

                        DetectionResponse detectionResponse =
                                response.body();

                        txtResult.setText(
                                "🟢 " + detectionResponse.getMessage()
                        );

                        currentDetections.clear();

                        for (DetectionDTO dto :
                                detectionResponse.getDetections()) {

                            android.graphics.RectF box =
                                    new android.graphics.RectF(
                                            dto.getBox().get(0),
                                            dto.getBox().get(1),
                                            dto.getBox().get(2),
                                            dto.getBox().get(3)
                                    );

                            currentDetections.add(
                                    new Detection(
                                            box,
                                            dto.getConfidence(),
                                            dto.getClassId(),
                                            dto.getClassName()
                                    )
                            );
                        }

                        detectionOverlay.setDetections(
                                currentDetections
                        );

                        if (currentDetections.isEmpty()) {

                            btnDownload.setEnabled(false);
                            btnDownload.setAlpha(0.5f);

                        } else {

                            btnDownload.setEnabled(true);
                            btnDownload.setAlpha(1.0f);
                        }

                    } else {

                        txtResult.setText(
                                "❌ Detection failed.\n" +
                                        "Please try again."
                        );

                        btnDownload.setEnabled(false);
                        btnDownload.setAlpha(0.5f);

                        android.util.Log.e(
                                "SMART_LAWN_API",
                                "HTTP error: " + response.code()
                        );
                    }
                }

                @Override
                public void onFailure(
                        Call<DetectionResponse> call,
                        Throwable t) {

                    // Re-enable Detect button
                    btnDetect.setEnabled(true);
                    btnDetect.setAlpha(1.0f);

                    btnDownload.setEnabled(false);
                    btnDownload.setAlpha(0.5f);

                    txtResult.setText(
                            "❌ Detection request failed.\n" +
                                    "Please check your internet connection and try again."
                    );

                    android.util.Log.e(
                            "SMART_LAWN_API",
                            "Request failed",
                            t
                    );
                }
            });
        });


//-------------Camera Launcher-------------------
        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicturePreview(),
                bitmap -> {

                    if (bitmap != null) {

                        selectedBitmap = bitmap;

                        imgPreview.setImageBitmap(selectedBitmap);

                        detectionOverlay.setImageSize(
                                selectedBitmap.getWidth(),
                                selectedBitmap.getHeight()
                        );

                        detectionOverlay.setDetections(new java.util.ArrayList<>());

                        imgPreview.setAlpha(1.0f);

                        findViewById(R.id.txtNoImage).setVisibility(View.GONE);

                        btnDetect.setEnabled(true);
                        btnDetect.setAlpha(1.0f);

                        // Disable Download until a new detection is performed
                        btnDownload.setEnabled(false);
                        btnDownload.setAlpha(0.5f);

                        txtResult.setText("✅ Image captured successfully.");
                    }

                });

    }


    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions,
                                           int[] grantResults) {

        super.onRequestPermissionsResult(requestCode,
                permissions,
                grantResults);

        if (requestCode == CAMERA_PERMISSION_CODE) {

            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                cameraLauncher.launch(null);

            } else {

                txtResult.setText("❌ Camera permission denied.");

            }
        }
    }


//------Function to Download the Detected Image---
    private void saveDetectedImage() {

        if (selectedBitmap == null || currentDetections.isEmpty()) {

            Toast.makeText(
                    this,
                    "No detection available to save.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        Bitmap resultBitmap =
                selectedBitmap.copy(Bitmap.Config.ARGB_8888, true);

        Canvas canvas = new Canvas(resultBitmap);

        Paint boxPaint = new Paint();
        boxPaint.setColor(Color.GREEN);
        boxPaint.setStyle(Paint.Style.STROKE);
        boxPaint.setStrokeWidth(6);

        Paint textPaint = new Paint();
        textPaint.setColor(Color.GREEN);
        textPaint.setTextSize(40);
        textPaint.setStyle(Paint.Style.FILL);

        for (Detection detection : currentDetections) {

            RectF box = detection.getBox();

            canvas.drawRect(box, boxPaint);

            String label =
                    detection.getClassName()
                            + " "
                            + String.format(
                            Locale.getDefault(),
                            "%.2f",
                            detection.getConfidence()
                    );

            float y = Math.max(40, box.top - 10);

            canvas.drawText(
                    label,
                    box.left,
                    y,
                    textPaint
            );
        }

        String filename =
                "Detection_"
                        + new SimpleDateFormat(
                        "yyyyMMdd_HHmmss",
                        Locale.getDefault()
                ).format(new Date())
                        + ".png";

        ContentValues values = new ContentValues();

        values.put(
                MediaStore.Images.Media.DISPLAY_NAME,
                filename
        );

        values.put(
                MediaStore.Images.Media.MIME_TYPE,
                "image/png"
        );

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {

            values.put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    Environment.DIRECTORY_PICTURES
                            + "/Smart Lawn Maintenance"
            );
        }

        try {

            android.net.Uri uri =
                    getContentResolver().insert(
                            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                            values
                    );

            if (uri != null) {

                OutputStream outputStream =
                        getContentResolver().openOutputStream(uri);

                resultBitmap.compress(
                        Bitmap.CompressFormat.PNG,
                        100,
                        outputStream
                );

                if (outputStream != null)
                    outputStream.close();

                Toast.makeText(
                        this,
                        "Image saved successfully!",
                        Toast.LENGTH_LONG
                ).show();

            }

        } catch (Exception e) {

            e.printStackTrace();

            Toast.makeText(
                    this,
                    "Failed to save image.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private ActivityResultLauncher<Intent> galleryLauncher;
    private ActivityResultLauncher<Void> cameraLauncher;   //  Camera launcher variable
}