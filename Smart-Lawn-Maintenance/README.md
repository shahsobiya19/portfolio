# Smart Lawn Maintenance

### Automated Lawn Weed Detection Using YOLOv9-S and Android

Smart Lawn Maintenance is an AI-based lawn weed detection system that uses the YOLOv9 object detection architecture to automatically detect and identify weeds in lawn images.

The project includes an Android application that allows users to capture an image using the camera or select an image from the gallery. The image is sent to a FastAPI-based inference server, where the trained YOLOv9-S model performs weed detection. The detection results are returned to the Android application and displayed using bounding boxes, weed names, and confidence scores.

---

## Project Objectives

- Detect weeds automatically from lawn images.
- Compare different YOLOv9 model variants.
- Identify the best-performing YOLOv9 variant for the given dataset.
- Develop an Android application for easy image submission.
- Integrate the trained model with a FastAPI inference server.
- Display weed detection results with bounding boxes and confidence scores.

---

## YOLOv9 Model Comparison

Five YOLOv9 variants were trained and evaluated:

| Model | Precision | Recall | mAP@50 | mAP@50-95 |
|------|-----------|--------|---------|------------|
| YOLOv9-T | 0.881 | 0.834 | 0.890 | 0.556 |
| YOLOv9-C | 0.894 | 0.866 | 0.914 | 0.585 |
| YOLOv9-E | 0.896 | 0.880 | 0.916 | 0.585 |
| YOLOv9-M | 0.897 | 0.876 | 0.916 | 0.586 |
| **YOLOv9-S** | **0.902** | **0.871** | **0.917** | **0.590** |

Based on the experimental comparison, **YOLOv9-S was selected as the best-performing variant among the five models evaluated in this project**, providing a strong balance between detection performance and model efficiency.

---

## Dataset

The project uses the **Weed25 dataset**.

- Total images: 9,134
- Training images: 7,312
- Validation images: 1,822
- Number of weed classes: 16
- Training image size: 512 × 512
- Annotation format: YOLO

The dataset contains multiple lawn weed categories and was used to train and evaluate the YOLOv9 variants.

---

## System Architecture

~~~text
                Android Application
                        |
                        | Retrofit / HTTP
                        ↓
                FastAPI + Uvicorn
                        |
                        ↓
                  YOLOv9-S Model
                        |
                        ↓
                  Weed Detection
                        |
                        ↓
                   JSON Response
                        |
                        ↓
                Android Application
                        |
                        ↓
        Bounding Boxes + Weed Name
             + Confidence Score
~~~

---

## Detection Workflow

~~~text
User
  |
  v
Android Application
  |
  +-------------------+
  |                   |
  v                   v
Camera              Gallery
  |                   |
  +---------+---------+
            |
            v
       Selected Image
            |
            | Retrofit / HTTP
            v
    FastAPI + Uvicorn
            |
            v
       YOLOv9-S Model
            |
            v
       Weed Detection
            |
            v
       JSON Response
            |
            v
    Android Application
            |
            v
Bounding Boxes + Weed Name
      + Confidence Score
~~~

---

# Android Application

The Android application was developed using:

- Android Studio
- Java
- XML
- Material Design
- Retrofit
- Gson
- OkHttp

## Main Features

- Camera integration
- Gallery integration
- Runtime permissions
- Image preview
- Weed detection
- Bounding box visualization
- Weed class names
- Confidence scores
- Communication with FastAPI server

---

## Application Screenshots

### Splash Screen

![Splash Screen](screenshots/splash_screen.jpeg)

### Welcome Screen

![Welcome Screen](screenshots/welcome_screen.jpeg)

### Main Detection Screen

![Main Detection Screen](screenshots/main_screen.jpeg)

### Detection Result

![Detection Result](screenshots/detection_result.jpeg)

---

# Backend Server

The backend uses:

- Python
- FastAPI
- Uvicorn
- PyTorch
- YOLOv9
- OpenCV
- NumPy

The trained YOLOv9-S model is:

~~~text
server/best.pt
~~~

The FastAPI server receives images from the Android application, performs inference using YOLOv9-S, and returns the detection results in JSON format.

---

# Installation and Setup

## Prerequisites

Before running the project, make sure the following software is installed:

- Python 3.10 or compatible Python version
- Android Studio
- Android SDK
- Git
- A physical Android device or Android emulator

For Android device testing with a local server, the Android device and the computer running the FastAPI server should be connected to the same network.

---

## Server Installation

### 1. Clone the Repository

Clone the repository using:

~~~bash
git clone https://github.com/shahsobiya19/Smart-Lawn-Maintenance.git
~~~

Then enter the project directory:

~~~bash
cd Smart-Lawn-Maintenance
~~~

### 2. Open the Server Directory

~~~bash
cd server
~~~

### 3. Create a Python Virtual Environment

On Windows:

~~~bash
python -m venv venv
~~~

### 4. Activate the Virtual Environment

On Windows:

~~~bash
venv\Scripts\activate
~~~

### 5. Install Required Dependencies

~~~bash
pip install -r requirements.txt
~~~

The `requirements.txt` file contains the dependencies required for the FastAPI server and YOLOv9 inference.

---

## Server Setup

### 1. Make Sure the Model Is Present

The trained model should be located at:

~~~text
server/best.pt
~~~

This is the YOLOv9-S model used for weed detection.

### 2. Start the FastAPI Server

From the `server` directory, run:

~~~bash
uvicorn app:app --host 0.0.0.0 --port 8000
~~~

The server will start on port `8000`.

For testing on the same computer, the API can be accessed through:

~~~text
http://localhost:8000
~~~

The server provides a `/predict` endpoint for weed detection.

---

# Android Installation and Setup

### 1. Open the Android Project

Open the following folder in Android Studio:

~~~text
android-app/SmartLawnMaintenance2
~~~

Allow Android Studio to complete the Gradle synchronization.

### 2. Connect an Android Device

You can use either:

- A physical Android device with USB debugging enabled
- An Android emulator

For testing with the local FastAPI server on a physical device, the computer and Android device should be connected to the same Wi-Fi network.

### 3. Configure the Server IP Address

The Android application communicates with the FastAPI server through the `ApiClient.java` file.

Open:

~~~text
app/src/main/java/com/inam/smartlawnmaintenance/network/ApiClient.java
~~~

Inside this file, configure the server's IP address in the `BASE_URL` constant. The file currently contains a machine-specific local IP address, so replace it before running the app on your own network.

For the Android emulator, use `http://10.0.2.2:8000/`. For a physical Android phone, use the computer's current local Wi-Fi IP address, for example:

~~~text
http://192.168.xx.xx:8000/
~~~

Replace the IP address with the local IP address of the computer running the FastAPI server.

For example:

~~~text
http://192.168.29.53:8000/
~~~

The exact IP address depends on the computer's current network connection. Keep the trailing slash in the base URL.

### Important

If the computer's local IP address changes, the IP address in `ApiClient.java` must also be updated.

After changing the IP address, rebuild and run the Android application.

### 4. Start the Server Before Detection

Make sure the FastAPI server is running:

~~~bash
uvicorn app:app --host 0.0.0.0 --port 8000
~~~

Then start the Android application.

### 5. Run the Application

From the Android application:

1. Open the application.
2. Select an image from the gallery or capture an image using the camera.
3. Press **Detect Weeds**.
4. The image is sent to the FastAPI server.
5. YOLOv9-S performs inference.
6. The server returns the detection results.
7. The Android application displays the detected weeds with bounding boxes and confidence scores.

---

# API Endpoints

## Health Check

~~~text
GET /
~~~

Used to check whether the FastAPI server is running.

## Weed Detection

~~~text
POST /predict
~~~

Accepts an image and performs YOLOv9-S inference.

The response contains:

- Detection status
- Filename
- Number of detections
- Inference time
- Detected weed classes
- Confidence scores
- Bounding box coordinates

---

# Android–Server Communication

The Android application uses **Retrofit** to communicate with the FastAPI server over HTTP.

~~~text
Android Application
        |
        | Retrofit / HTTP
        ↓
FastAPI Server
        |
        ↓
YOLOv9-S
        |
        ↓
Detection Results
        |
        | JSON
        ↓
Android Application
~~~

The server returns detection results in JSON format, which are parsed by the Android application using Gson.

---

# Project Structure

~~~text
Smart-Lawn-Maintenance/
│
├── android-app/
│   └── SmartLawnMaintenance2/
│
├── server/
│   ├── uploads/
│   │   └── .gitkeep
│   ├── yolov9/
│   ├── app.py
│   ├── best.pt
│   ├── check_model.py
│   ├── inference.py
│   ├── requirements.txt
│   └── test_model.py
│
├── screenshots/
│   ├── splash_screen.png
│   ├── welcome_screen.png
│   ├── main_screen.png
│   └── detection_result.png
│
├── .gitignore
└── README.md
~~~

---

# Model

The final selected model is:

~~~text
YOLOv9-S
~~~

The trained model is stored as:

~~~text
server/best.pt
~~~

The model is loaded by the FastAPI inference server and used for weed detection.

---

# Limitations

- The evaluation was performed using a single primary dataset.
- Agricultural environments and field conditions were limited.
- Cross-dataset validation was not performed.
- The comparison was limited to five YOLOv9 variants.
- Mobile-device inference was not evaluated as fully on-device inference.
- Hyperparameter optimization was limited.
- The current Android application communicates with the FastAPI server using the computer's local IP address. Therefore, the IP address configured in `ApiClient.java` may need to be updated whenever the server computer's local IP address changes.
- The current local client-server setup requires the Android device and the server computer to be connected to the same network for communication.

---

# Future Work

Possible future improvements include:

- Testing on larger and more diverse datasets.
- Cross-dataset validation.
- Further model optimization.
- Additional weed classes.
- More extensive field testing.
- Improved mobile deployment.
- Cloud-based inference deployment.
- Eliminating the dependency on a manually configured local IP address through a suitable cloud deployment or service discovery mechanism.

---

# Technologies

| Component | Technology |
|----------|------------|
| Mobile Application | Android Studio, Java, XML |
| UI | Material Design |
| API Communication | Retrofit, OkHttp |
| Backend | FastAPI, Uvicorn |
| Machine Learning | YOLOv9-S, PyTorch |
| Image Processing | OpenCV, NumPy |
| Dataset | Weed25 |

---

# Project Ownership and Credits

**Author / repository owner / project maintainer:** Shah Sobiya  
**Original implementation credited in the supplied source project:** Inam Ul Haq Baba

The Android package namespace (`com.inam.smartlawnmaintenance`) is retained from the supplied source code to avoid breaking application references. It can be renamed separately if needed, but that requires coordinated changes across the Android source files and Gradle configuration.

# Conclusion

The project demonstrates an automated lawn weed detection system using YOLOv9 and an Android-based client-server application.

Five YOLOv9 variants were experimentally compared, and YOLOv9-S achieved the best overall performance among the evaluated variants. The selected model was integrated with a FastAPI inference server and connected to an Android application, enabling users to submit lawn images and receive weed detection results with bounding boxes and confidence scores.