import java.io.File;
import javax.imageio.ImageIO;

class DecodeImages {
    public static void main(String[] paths) throws Exception {
        for (String path : paths) {
            var image = ImageIO.read(new File(path));
            if (image == null || image.getWidth() <= 0 || image.getHeight() <= 0) {
                throw new IllegalArgumentException("Undecodable image: " + path);
            }
            image.flush();
        }
        System.out.println("Decoded " + paths.length + " images.");
    }
}
