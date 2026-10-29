package storage;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class JsonFile {
    private final List<String> jsonObjects = new ArrayList<>();

    public void addObjectEntry(String jsonEntry) {
        jsonObjects.add(jsonEntry);
    }

    public List<String> getJsonObjects() {
        return Collections.unmodifiableList(jsonObjects);
    }

    public String toJsonContent() {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n  \"version\": \"1.0\",\n  \"elements\": [\n");
        for (int i = 0; i < jsonObjects.size(); i++) {
            sb.append("    ").append(jsonObjects.get(i));
            if (i < jsonObjects.size() - 1) {
                sb.append(",");
            }
            sb.append("\n");
        }
        sb.append("  ]\n}");
        return sb.toString();
    }

    public void saveAsJson(File target) throws IOException {
        Files.writeString(target.toPath(), toJsonContent(), StandardCharsets.UTF_8);
    }
}