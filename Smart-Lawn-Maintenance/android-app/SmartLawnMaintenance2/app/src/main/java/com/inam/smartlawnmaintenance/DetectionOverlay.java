package com.inam.smartlawnmaintenance;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

public class DetectionOverlay extends View {

    private List<Detection> detections = new ArrayList<>();

    private Paint boxPaint;
    private Paint textPaint;

    private float imageWidth = 640;
    private float imageHeight = 640;

    public void setImageSize(int width, int height) {

        imageWidth = width;
        imageHeight = height;

    }

    public DetectionOverlay(Context context) {
        super(context);
        init();
    }

    public DetectionOverlay(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {

        boxPaint = new Paint();
        boxPaint.setColor(Color.GREEN);
        boxPaint.setStyle(Paint.Style.STROKE);
        boxPaint.setStrokeWidth(6);

        textPaint = new Paint();
        textPaint.setColor(Color.GREEN);
        textPaint.setTextSize(40);
        textPaint.setStyle(Paint.Style.FILL);
    }

    public void setDetections(List<Detection> detections) {

        this.detections = detections;

        invalidate();

    }

    @Override
    protected void onDraw(Canvas canvas) {

        super.onDraw(canvas);

        for (Detection detection : detections) {

            RectF box = new RectF(detection.getBox());

// Size of the view (overlay)
            float viewWidth = getWidth();
            float viewHeight = getHeight();


// Calculate fitCenter scale
            float scale = Math.min(
                    viewWidth / imageWidth,
                    viewHeight / imageHeight
            );

// Blank margins introduced by fitCenter
            float dx = (viewWidth - imageWidth * scale) / 2f;
            float dy = (viewHeight - imageHeight * scale) / 2f;

// Transform the box
            box.left = box.left * scale + dx;
            box.right = box.right * scale + dx;
            box.top = box.top * scale + dy;
            box.bottom = box.bottom * scale + dy;

            canvas.drawRect(box, boxPaint);

            String label =
                    detection.getClassName()
                            + " "
                            + String.format("%.2f", detection.getConfidence());

            canvas.drawText(
                    label,
                    box.left,
                    Math.max(40, box.top - 10),
                    textPaint
            );
        }
    }
}
