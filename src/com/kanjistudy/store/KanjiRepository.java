package com.kanjistudy.store;

import com.kanjistudy.model.KanjiEntry;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class KanjiRepository {

    private final Path dataDir;
    private final Path dataFile;
    private final Path imagesDir;
    private final List<KanjiEntry> entries = new ArrayList<>();

    public KanjiRepository() {
        this(defaultDataDir());
    }

    private static Path defaultDataDir() {
        String appData = System.getenv("APPDATA");
        Path base = appData != null && !appData.isEmpty()
                ? Paths.get(appData)
                : Paths.get(System.getProperty("user.home"));
        return base.resolve("KanjiStudy");
    }

    public KanjiRepository(Path dataDir) {
        this.dataDir = dataDir;
        this.dataFile = dataDir.resolve("kanji.json");
        this.imagesDir = dataDir.resolve("images");
        load();
    }

    public List<KanjiEntry> getAll() {
        return new ArrayList<>(entries);
    }

    public Optional<KanjiEntry> findByCharacter(String character) {
        return entries.stream().filter(e -> e.getCharacter().equals(character)).findFirst();
    }

    public void add(KanjiEntry entry) {
        entries.add(entry);
        save();
    }

    public void delete(String id) {
        entries.removeIf(e -> e.getId().equals(id));
        save();
    }

    public void update(KanjiEntry entry) {
        for (int i = 0; i < entries.size(); i++) {
            if (entries.get(i).getId().equals(entry.getId())) {
                entries.set(i, entry);
                break;
            }
        }
        save();
    }

    public String nowIso() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    /** Copies the given image file into the app's data directory and returns the relative path to store. */
    public String copyImage(Path sourceFile) throws IOException {
        Files.createDirectories(imagesDir);
        String fileName = sourceFile.getFileName().toString();
        String ext = "";
        int dot = fileName.lastIndexOf('.');
        if (dot >= 0) {
            ext = fileName.substring(dot);
        }
        String newName = UUID.randomUUID() + ext;
        Path target = imagesDir.resolve(newName);
        Files.copy(sourceFile, target, StandardCopyOption.REPLACE_EXISTING);
        return "images/" + newName;
    }

    public Path resolveImagePath(String relativePath) {
        return dataDir.resolve(relativePath);
    }

    private void load() {
        entries.clear();
        if (!Files.exists(dataFile)) {
            return;
        }
        try {
            String text = new String(Files.readAllBytes(dataFile), StandardCharsets.UTF_8);
            if (text.trim().isEmpty()) {
                return;
            }
            Object parsed = MiniJson.parse(text);
            if (!(parsed instanceof List)) {
                return;
            }
            for (Object item : (List<?>) parsed) {
                if (!(item instanceof Map)) {
                    continue;
                }
                @SuppressWarnings("unchecked")
                Map<String, Object> map = (Map<String, Object>) item;
                String id = (String) map.get("id");
                String character = (String) map.get("character");
                String meaning = (String) map.get("meaning");
                String imagePath = (String) map.get("imagePath");
                String createdAt = (String) map.get("createdAt");
                int level = map.get("level") == null ? KanjiEntry.LEVEL_UNRATED : ((Number) map.get("level")).intValue();
                int reviewCount = map.get("reviewCount") == null ? 0 : ((Number) map.get("reviewCount")).intValue();
                entries.add(new KanjiEntry(id, character, meaning, imagePath, createdAt, level, reviewCount));
            }
        } catch (IOException e) {
            throw new RuntimeException("한자 데이터 파일을 읽는 중 오류가 발생했습니다: " + dataFile, e);
        }
    }

    private void save() {
        try {
            Files.createDirectories(dataDir);
            List<Object> list = new ArrayList<>();
            for (KanjiEntry entry : entries) {
                Map<String, Object> map = new LinkedHashMap<>();
                map.put("id", entry.getId());
                map.put("character", entry.getCharacter());
                map.put("meaning", entry.getMeaning());
                map.put("imagePath", entry.getImagePath());
                map.put("createdAt", entry.getCreatedAt());
                map.put("level", entry.getLevel());
                map.put("reviewCount", entry.getReviewCount());
                list.add(map);
            }
            String json = MiniJson.write(list);
            Files.write(dataFile, json.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new RuntimeException("한자 데이터 파일을 저장하는 중 오류가 발생했습니다: " + dataFile, e);
        }
    }
}
