import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Locale;
import javax.imageio.ImageIO;

public class DarkeningTest {

    // Find the average red, green, and blue values of an image.
    static double[] averageRGB(BufferedImage image) {
        long red = 0;
        long green = 0;
        long blue = 0;

        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                Color pixel = new Color(image.getRGB(x, y));
                red += pixel.getRed();
                green += pixel.getGreen();
                blue += pixel.getBlue();
            }
        }

        double pixels = (double) image.getWidth() * image.getHeight();

        return new double[] {
            red / pixels,
            green / pixels,
            blue / pixels
        };
    }

    // Read a JPEG and report an error if it can't be read.
    static BufferedImage readImage(File file) throws IOException {
        BufferedImage image = ImageIO.read(file);

        if (image == null) {
            throw new IOException("Can't read " + file);
        }

        return image;
    }

    // Find JPEGs directly inside a folder.
    static File[] jpegFiles(String folder) throws IOException {
        File[] photos = new File(folder).listFiles(f -> {
            String name = f.getName().toLowerCase(Locale.ROOT);
            return f.isFile()
                    && (name.endsWith(".jpg") || name.endsWith(".jpeg"));
        });

        if (photos == null || photos.length == 0) {
            throw new IOException("No JPEGs found in " + folder);
        }

        return photos;
    }

    // Calculate a class average from its training images.
    static double[] classCentroid(String folder) throws IOException {
        File[] photos = jpegFiles(folder);
        double[] total = new double[3];

        for (File photo : photos) {
            double[] rgb = averageRGB(readImage(photo));

            for (int i = 0; i < 3; i++) {
                total[i] += rgb[i];
            }
        }

        for (int i = 0; i < 3; i++) {
            total[i] /= photos.length;
        }

        System.out.println(folder + ": " + photos.length + " training images");
        return total;
    }

    // Make a darker copy without changing the original image.
    static BufferedImage darken(BufferedImage original) {
        BufferedImage darker = new BufferedImage(
                original.getWidth(),
                original.getHeight(),
                BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < original.getHeight(); y++) {
            for (int x = 0; x < original.getWidth(); x++) {
                Color pixel = new Color(original.getRGB(x, y));

                int red = (int) Math.round(pixel.getRed() * 0.85);
                int green = (int) Math.round(pixel.getGreen() * 0.85);
                int blue = (int) Math.round(pixel.getBlue() * 0.85);

                darker.setRGB(x, y, new Color(red, green, blue).getRGB());
            }
        }

        return darker;
    }

    // Calculate the squared distance between two RGB arrays.
    static double distanceSquared(double[] a, double[] b) {
        double sum = 0;

        for (int i = 0; i < 3; i++) {
            double difference = a[i] - b[i];
            sum += difference * difference;
        }

        return sum;
    }

    // Predict the class with the closer training average.
    static String predict(double[] rgb, double[] river, double[] highway) {
        double toRiver = distanceSquared(rgb, river);
        double toHighway = distanceSquared(rgb, highway);

        return toRiver <= toHighway ? "River" : "Highway";
    }

    // Test original and darkened versions of each image in one folder.
    static int[] testFolder(
            String folder,
            String trueLabel,
            double[] river,
            double[] highway) throws IOException {

        File[] photos = jpegFiles(folder);
        int originalCorrect = 0;
        int darkerCorrect = 0;
        int predictionsChanged = 0;

        for (File photo : photos) {
            BufferedImage original = readImage(photo);
            BufferedImage darker = darken(original);

            String originalPrediction =
                    predict(averageRGB(original), river, highway);
            String darkerPrediction =
                    predict(averageRGB(darker), river, highway);

            if (originalPrediction.equals(trueLabel)) {
                originalCorrect++;
            }

            if (darkerPrediction.equals(trueLabel)) {
                darkerCorrect++;
            }

            if (!originalPrediction.equals(darkerPrediction)) {
                predictionsChanged++;
            }

            System.out.printf(
                    "%s | True: %s | Original: %s | Darkened: %s%n",
                    photo.getName(), trueLabel,
                    originalPrediction, darkerPrediction);
        }

        // Original correct, darkened correct, tested, predictions changed.
        return new int[] {
            originalCorrect, darkerCorrect, photos.length, predictionsChanged
        };
    }

    public static void main(String[] args) throws IOException {
        // Calculate the training averages once and keep them fixed.
        double[] river = classCentroid("Train/river");
        double[] highway = classCentroid("Train/highway");

        System.out.printf("River average: %.2f, %.2f, %.2f%n",
                river[0], river[1], river[2]);
        System.out.printf("Highway average: %.2f, %.2f, %.2f%n",
                highway[0], highway[1], highway[2]);

        System.out.println("\nTest predictions:");

        int[] riverResults =
                testFolder("Test/river", "River", river, highway);
        int[] highwayResults =
                testFolder("Test/highway", "Highway", river, highway);

        int originalCorrect = riverResults[0] + highwayResults[0];
        int darkerCorrect = riverResults[1] + highwayResults[1];
        int totalTested = riverResults[2] + highwayResults[2];
        int changed = riverResults[3] + highwayResults[3];

        System.out.printf("%nRivers correct: %d/%d → %d/%d%n",
                riverResults[0], riverResults[2],
                riverResults[1], riverResults[2]);

        System.out.printf("Highways correct: %d/%d → %d/%d%n",
                highwayResults[0], highwayResults[2],
                highwayResults[1], highwayResults[2]);

        System.out.printf("Original accuracy: %.2f%%%n",
                100.0 * originalCorrect / totalTested);
        System.out.printf("Darkened accuracy: %.2f%%%n",
                100.0 * darkerCorrect / totalTested);
        System.out.printf("Predictions that changed: %d / %d%n",
                changed, totalTested);
    }
}