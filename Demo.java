import java.awt.Color;
import java.io.File;
import javax.imageio.ImageIO;

public class Main {
    public static void main(String[] args) throws Exception {
    var image = ImageIO.read(new File(args[0]));
    long red = 0, green = 0, blue = 0;
    int width = image.getWidth();
    int height = image.getHeight();
//y picks a row and x goes through every pixel in that row
    for (int y = 0; y < height; y++) {
        for (int x = 0; x < width; x++) {
            Color pixel = new Color(image.getRGB(x, y));
            red += pixel.getRed();
            green += pixel.getGreen();
            blue += pixel.getBlue();
        }
    }

    long pixels = (long) width * height;
    System.out.printf("Average RGB: %.2f, %.2f, %.2f%n",
            red / (double) pixels,
            green / (double) pixels,
            blue / (double) pixels);
    }
    static double distanceSquared(double[] a, double[] b) {
    double r = a[0] - b[0];
    double g = a[1] - b[1];
    double blue = a[2] - b[2];
    return r * r + g * g + blue * blue;
}
}