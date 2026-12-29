import os
import sys
import torch

# Add yolov9 folder to Python path
ROOT = os.path.dirname(os.path.abspath(__file__))
YOLO_ROOT = os.path.join(ROOT, "yolov9")

if YOLO_ROOT not in sys.path:
    sys.path.insert(0, YOLO_ROOT)

ckpt = torch.load(
    "best.pt",
    map_location="cpu",
    weights_only=False
)

print("=" * 60)
print("Checkpoint Keys:")
print(ckpt.keys())

print("=" * 60)
print("Class Names:")
print(ckpt["model"].names)      # Shows Class Names inside our trained Model
print("=" * 60)