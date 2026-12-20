import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;

/** The shell chooses the closest size for each monitor and Windows view. */
class Icon {
    public static void main(String[] args) throws Exception {
        int[] sizes={16,24,32,48,64,128,256};
        int start=6+16*sizes.length;
        var table=ByteBuffer.allocate(start).order(ByteOrder.LITTLE_ENDIAN);
        table.putShort((short)0).putShort((short)1).putShort((short)sizes.length);
        var images=new ByteArrayOutputStream();
        for (int size:sizes) {
            byte[] png=Files.readAllBytes(Path.of("src/main/resources/icons/brand-"+size+".png"));
            table.put((byte)size).put((byte)size).putShort((short)0);
            table.putShort((short)1).putShort((short)32);
            table.putInt(png.length).putInt(start+images.size());
            images.write(png);
        }
        var ico=new ByteArrayOutputStream();
        ico.write(table.array());
        images.writeTo(ico);
        Files.write(Path.of("target/astracode.ico"),ico.toByteArray());
    }
}
