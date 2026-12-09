import java.awt.Color;
import java.io.File;
import java.io.IOException;
import java.util.Locale;
import javax.imageio.ImageIO;

public class Main {

    // Calculate the average red, green, and blue values of one image.
    static double[] averageRGB(File file) throws IOException {
        var image = ImageIO.read(file);

        if (image == null) {
            throw new IOException("Can't read " + file);
        }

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

    // Find the average RGB values for one class's training images.
    static double[] classCentroid(String folder) throws IOException {
        File[] photos = new File(folder).listFiles(f -> {
            String name = f.getName().toLowerCase(Locale.ROOT);
            return f.isFile()
                    && (name.endsWith(".jpg") || name.endsWith(".jpeg"));
        });

        if (photos == null || photos.length == 0) {
            throw new IOException("No JPEGs found in " + folder);
        }

        double[] total = new double[3];

        for (File photo : photos) {
            double[] rgb = averageRGB(photo);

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

    // Compare two RGB arrays. A smaller result means they are closer.
    static double distanceSquared(double[] a, double[] b) {
        double sum = 0;

        for (int i = 0; i < 3; i++) {
            double difference = a[i] - b[i];
            sum += difference * difference;
        }

        return sum;
    }

    // Test all JPEGs in a folder whose true label is known.
    static int[] testFolder(
            String folder,
            String trueLabel,
            double[] river,
            double[] highway) throws IOException {

        File[] photos = new File(folder).listFiles(f -> {
            String name = f.getName().toLowerCase(Locale.ROOT);
            return f.isFile()
                    && (name.endsWith(".jpg") || name.endsWith(".jpeg"));
        });

        if (photos == null || photos.length == 0) {
            throw new IOException("No JPEGs found in " + folder);
        }

        int correct = 0;

        for (File photo : photos) {
            double[] test = averageRGB(photo);
            double toRiver = distanceSquared(test, river);
            double toHighway = distanceSquared(test, highway);

            String prediction = toRiver <= toHighway ? "River" : "Highway";

            // The true label comes from the folder being tested.
            if (prediction.equals(trueLabel)) {
                correct++;
            }

            System.out.printf(
                    "%s | True: %s | Prediction: %s%n",
                    photo.getName(), trueLabel, prediction);
        }

        // Index 0 is correct predictions; index 1 is images tested.
        return new int[] {correct, photos.length};
    }

    public static void main(String[] args) throws IOException {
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

        int totalCorrect = riverResults[0] + highwayResults[0];
        int totalTested = riverResults[1] + highwayResults[1];
        double accuracy = 100.0 * totalCorrect / totalTested;

        System.out.println();
        System.out.printf("Rivers correct: %d / %d%n",
                riverResults[0], riverResults[1]);
        System.out.printf("Highways correct: %d / %d%n",
                highwayResults[0], highwayResults[1]);
        System.out.printf("Total correct: %d / %d%n",
                totalCorrect, totalTested);
        System.out.printf("Accuracy: %.2f%%%n", accuracy);
    }
}