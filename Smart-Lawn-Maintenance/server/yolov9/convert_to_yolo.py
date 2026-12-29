import json
import os

def convert(json_file, image_dir, label_dir):

    os.makedirs(label_dir, exist_ok=True)

    with open(json_file, "r") as f:
        data = json.load(f)

    images = {}

    for img in data["images"]:
        images[img["id"]] = img

    for ann in data["annotations"]:

        image_id = ann["image_id"]
        image_info = images[image_id]

        file_name = image_info["file_name"]
        img_w = image_info["width"]
        img_h = image_info["height"]

        x, y, w, h = ann["bbox"]

        x_center = (x + w/2) / img_w
        y_center = (y + h/2) / img_h
        w = w / img_w
        h = h / img_h

        category_id = ann["category_id"] - 1

        label_file = os.path.join(
            label_dir,
            os.path.splitext(file_name)[0] + ".txt"
        )

        with open(label_file, "a") as f:
            f.write(
                f"{category_id} {x_center} {y_center} {w} {h}\n"
            )

    print("Done:", json_file)


convert(
    r"D:\MCA Project\Dataset\train\_annotations.coco.json",
    r"D:\MCA Project\Dataset\train",
    r"D:\MCA Project\yolov9-main\dataset\weed25\labels\train"
)

convert(
    r"D:\MCA Project\Dataset\valid\_annotations.coco.json",
    r"D:\MCA Project\Dataset\valid",
    r"D:\MCA Project\yolov9-main\dataset\weed25\labels\val"
)