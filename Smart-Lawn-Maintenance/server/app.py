import time
import os
import sys

ROOT = os.path.dirname(os.path.abspath(__file__))

YOLO_ROOT = os.path.join(ROOT, "yolov9")

if YOLO_ROOT not in sys.path:
    sys.path.insert(0, YOLO_ROOT)

from fastapi import FastAPI, UploadFile, File
from inference import WeedDetector
import shutil
import os

app = FastAPI()
detector = WeedDetector()

UPLOAD_FOLDER = "uploads"                       # Defines the Folder where the Uploaded images are Temporaritly Stored
os.makedirs(UPLOAD_FOLDER, exist_ok=True)

@app.get("/")
def home():
    return {
        "message": "Smart Lawn Maintenance API is running successfully!"
    }

@app.post("/predict")
async def predict(file: UploadFile = File(...)):

    file_path = os.path.join(UPLOAD_FOLDER, file.filename)
                                                            # Saving the Uploaded Image
    with open(file_path, "wb") as buffer:           
        shutil.copyfileobj(file.file, buffer)

    try:

        start = time.time()

        detections = detector.predict(file_path)

        end = time.time()

        inference_time = round((end - start) * 1000, 2)

    except Exception as e:

        return {
            "status": "error",
            "message": str(e)
        }

    count = len(detections)

    if count == 0:
        message = "No weed detected in the selected image."
    else:
        message = f"{count} weed(s) detected successfully."


    #-----------Deleting the Uploaded Image----------
    if os.path.exists(file_path):
        os.remove(file_path)

    return {
        "status": "success",
        "message": message,
        "filename": file.filename,
        "count": count,
        "inference_time_ms": inference_time,
        "detections": detections
    }