package com.inam.smartlawnmaintenance;

import android.graphics.RectF;

public class Detection {

    private RectF box;
    private float confidence;
    private int classId;
    private String className;

    public Detection(RectF box, float confidence, int classId, String className) {
        this.box = box;
        this.confidence = confidence;
        this.classId = classId;
        this.className = className;
    }

    public RectF getBox() {
        return box;
    }

    public float getConfidence() {
        return confidence;
    }

    public int getClassId() {
        return classId;
    }

    public String getClassName() {
        return className;
    }
}