package com.inam.smartlawnmaintenance.network;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class DetectionDTO {

    @SerializedName("class_id")
    private int classId;

    @SerializedName("class_name")
    private String className;

    @SerializedName("confidence")
    private float confidence;

    @SerializedName("box")
    private List<Float> box;

    public int getClassId() {
        return classId;
    }

    public String getClassName() {
        return className;
    }

    public float getConfidence() {
        return confidence;
    }

    public List<Float> getBox() {
        return box;
    }
}