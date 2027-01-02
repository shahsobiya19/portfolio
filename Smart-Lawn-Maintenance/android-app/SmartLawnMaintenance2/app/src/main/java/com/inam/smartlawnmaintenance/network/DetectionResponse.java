package com.inam.smartlawnmaintenance.network;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class DetectionResponse {

    @SerializedName("status")
    private String status;

    @SerializedName("message")
    private String message;

    @SerializedName("filename")
    private String filename;

    @SerializedName("count")
    private int count;

    @SerializedName("inference_time_ms")
    private double inferenceTime;

    @SerializedName("detections")
    private List<DetectionDTO> detections;

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public String getFilename() {
        return filename;
    }

    public int getCount() {
        return count;
    }

    public double getInferenceTime() {
        return inferenceTime;
    }

    public List<DetectionDTO> getDetections() {
        return detections;
    }
}
