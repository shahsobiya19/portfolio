import os
import sys

ROOT = os.path.dirname(os.path.abspath(__file__))

YOLO_ROOT = os.path.join(ROOT, "yolov9")

if YOLO_ROOT not in sys.path:
    sys.path.insert(0, YOLO_ROOT)
from inference import WeedDetector

detector = WeedDetector()

results = detector.predict(
    "uploads/Alligatorweed-40-_JPG.rf.775eac89212a11ded1bd4d86f58d5ae1.jpg"
)

print(results)