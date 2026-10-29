package storage;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SvgFile {
    private final int width;
    private final int height;
    private final List<String> xmlNodes = new ArrayList<>();

    public SvgFile(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public void addXmlNode(String nodeMarkup) {
        xmlNodes.add(nodeMarkup);
    }

    public List<String> getXmlNodes() {
        return Collections.unmodifiableList(xmlNodes);
    }

    public String toSvgMarkup() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"%d\" height=\"%d\">\n", width, height));
        for (String node : xmlNodes) {
            sb.append("  ").append(node).append("\n");
        }
        sb.append("</svg>");
        return sb.toString();
    }

    public void writeToDisk(File destination) throws IOException {
        Files.writeString(destination.toPath(), toSvgMarkup(), StandardCharsets.UTF_8);
    }
}