
River and Highway Classification is a Java project for exploring how to distinguish river scenes from highway scenes in images. The project includes Java source files, example JPEGs, and images organized into training and testing folders.

## How it works

1. **Represent each image by its average color.** We read every pixel and calculate the mean red, green, and blue values. This gives each image a three-number RGB vector.
2. **Calculate a reference vector for each class.** We average the RGB vectors of 15 river training images to get the river centroid, then repeat the process with 15 highway training images.
3. **Classify each test image.** We calculate the squared Euclidean distance from its RGB vector to both centroids. The program predicts whichever class has the closer centroid.
4. **Evaluate the predictions.** We compare each prediction with the known label from its test folder and calculate the percentage of images classified correctly.
   
## Results

We used **30 training images** and a separate **30-image test set**, with 15 river and 15 highway images in each set. For the brightness experiment, we compared predictions on the original and darkened versions of the same test images.

| Test condition | Rivers correct | Highways correct | Total correct | Accuracy |
| --- | ---: | ---: | ---: | ---: |
| Original images | 10 / 15 | 9 / 15 | 19 / 30 | **63.33%** |
| Darkened images | 14 / 15 | 5 / 15 | 19 / 30 | **63.33%** |

## Getting started

1. Install a Java Development Kit (JDK) and open the project folder in VS Code.
2. Open `Main.java` and use the **Run** action above its `main` method.
3. If the program asks for an image path, use one of the sample JPEGs or an image from the test folder. Keep the training and test folders in their original locations so relative paths resolve from the project root.

## Project files

| File or folder | Contents |
| --- | --- |
| `Main.java` | Main Java source file |
| `Demo.java` | Demo source file |
| `DarkeningTest.java` | Image-darkening test source file |
| `Highway_1.jpg`, `River1.jpg` | Sample highway and river images |
| `Train/` | Training images |
| `test/` | Test images |

## Dataset

The full `EuroSAT_RGB.zip` archive is kept locally and is excluded from this repository. The image files included in the project are stored separately from that archive.
