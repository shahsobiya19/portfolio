import cv2
import numpy as np
import torch

from pathlib import Path

from yolov9.models.common import DetectMultiBackend

from yolov9.utils.general import (
    check_img_size,
    non_max_suppression,
    scale_boxes
)

from yolov9.utils.torch_utils import (
    select_device
)

from yolov9.utils.augmentations import (
    letterbox
)

MODEL_PATH = Path(__file__).parent / "best.pt"


class WeedDetector:

    def __init__(self):

        self.device = select_device("")

        self.model = DetectMultiBackend(
            str(MODEL_PATH),
            device=self.device,
            dnn=False,
            data="yolov9/data/coco.yaml",
            fp16=False
        )

        self.stride = self.model.stride
        self.names = self.model.names
        self.pt = self.model.pt

        self.imgsz = check_img_size(
            (640, 640),
            s=self.stride
        )

        self.model.warmup(
            imgsz=(1, 3, *self.imgsz)
        )

        print("===================================")
        print("YOLOv9-S loaded successfully!")
        print("===================================")

    def predict(self, image_path):

        image = cv2.imread(image_path)

        if image is None:
            raise Exception("Unable to read image.")

        original = image.copy()

        image, ratio, (dw, dh) = letterbox(
            image,
            new_shape=self.imgsz,
            stride=self.stride,
            auto=self.pt
        )

                # BGR → RGB
        image = image[:, :, ::-1]

        # HWC → CHW
        image = image.transpose((2, 0, 1))

        # Make array contiguous
        image = np.ascontiguousarray(image)

                # Convert to Torch Tensor
        image = torch.from_numpy(image).to(self.device)

# Normalize Pixel Values
        image = image.float()
        image /= 255.0

        # Add batch dimension
        if len(image.shape) == 3:
            image = image.unsqueeze(0)

                # Run YOLOv9 inference
        prediction = self.model(image)

        prediction = prediction[0][1]

        prediction = non_max_suppression(
            prediction,
            conf_thres=0.18,
            iou_thres=0.45,
            classes=None,
            agnostic=False,
            max_det=1000
        )

        results = []

        for det in prediction:

            if len(det):

            #------------ Scale Boces back to original--------------
                det[:, :4] = scale_boxes(
                    image.shape[2:],
                    det[:, :4],
                    original.shape
                ).round()

                for *xyxy, conf, cls in det:

                    results.append({

                        "class_id": int(cls),

                        "class_name": self.names[int(cls)],

                        "confidence": round(float(conf), 3),

                        "box": [
                            float(xyxy[0]),
                            float(xyxy[1]),
                            float(xyxy[2]),
                            float(xyxy[3])
                        ]

                    })

        return results