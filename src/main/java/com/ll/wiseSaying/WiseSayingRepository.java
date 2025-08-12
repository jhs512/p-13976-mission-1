package com.ll.wiseSaying;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class WiseSayingRepository {
    private final String dbPath = "db/wiseSaying";
    private final String lastIdPath = dbPath + "/lastId.txt";

    public WiseSayingRepository() {
        try {
            Files.createDirectories(Paths.get(dbPath));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public long getLastId() {
        try {
            Path path = Paths.get(lastIdPath);
            if (Files.exists(path)) {
                return Long.parseLong(Files.readString(path).trim());
            }
        } catch (IOException ignored) {}
        return 0;
    }

    private void saveLastId(long id) {
        try {
            Files.writeString(Paths.get(lastIdPath), String.valueOf(id));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public WiseSaying save(String content, String author) {
        long newId = getLastId() + 1;
        WiseSaying wiseSaying = new WiseSaying(newId, content, author);
        write(wiseSaying);
        saveLastId(newId);
        return wiseSaying;
    }

    public void write(WiseSaying wiseSaying) {
        try {
            String json = String.format("{\n  \"id\": %d,\n  \"content\": \"%s\",\n  \"author\": \"%s\"\n}",
                    wiseSaying.getId(), wiseSaying.getContent(), wiseSaying.getAuthor());
            Files.writeString(Paths.get(dbPath, wiseSaying.getId() + ".json"), json);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<WiseSaying> findById(long id) {
        Path filePath = Paths.get(dbPath, id + ".json");
        if (!Files.exists(filePath)) return Optional.empty();
        try {
            return parse(Files.readString(filePath));
        } catch (IOException e) {
            return Optional.empty();
        }
    }

    private Optional<WiseSaying> parse(String json) {
        try {
            String[] lines = json.split("\n");
            long id = 0;
            String content = "";
            String author = "";
            for (String line : lines) {
                String t = line.trim();
                if (t.startsWith("\"id\":")) id = Long.parseLong(t.split(":")[1].trim().replace(",", ""));
                else if (t.startsWith("\"content\":")) content = t.split(":")[1].trim().replace("\"", "").replace(",", "");
                else if (t.startsWith("\"author\":")) author = t.split(":")[1].trim().replace("\"", "").replace(",", "");
            }
            return Optional.of(new WiseSaying(id, content, author));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    public List<WiseSaying> findAll() {
        List<WiseSaying> list = new ArrayList<>();
        Path dir = Paths.get(dbPath);
        if (!Files.exists(dir)) return list;
        try (var stream = Files.list(dir)) {
            return stream.filter(p -> p.toString().endsWith(".json"))
                    .map(p -> {
                        try { return parse(Files.readString(p)); } catch (IOException e) { return Optional.<WiseSaying>empty(); }
                    })
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .sorted(Comparator.comparing(WiseSaying::getId).reversed())
                    .collect(Collectors.toList());
        } catch (IOException e) {
            return list;
        }
    }

    public List<WiseSaying> findByKeyword(String keywordType, String keyword) {
        return findAll().stream().filter(ws -> {
            if ("content".equals(keywordType)) return ws.getContent().contains(keyword);
            if ("author".equals(keywordType)) return ws.getAuthor().contains(keyword);
            return false;
        }).collect(Collectors.toList());
    }

    public List<WiseSaying> findWithPaging(int page, int pageSize, String keywordType, String keyword) {
        List<WiseSaying> base = (keywordType != null && keyword != null) ? findByKeyword(keywordType, keyword) : findAll();
        int start = Math.max(0, (page - 1) * pageSize);
        int end = Math.min(base.size(), start + pageSize);
        if (start >= base.size()) return new ArrayList<>();
        return base.subList(start, end);
    }

    public int getTotalPages(int pageSize, String keywordType, String keyword) {
        int total = (keywordType != null && keyword != null) ? findByKeyword(keywordType, keyword).size() : findAll().size();
        return (int) Math.ceil(total / (double) pageSize);
    }

    public boolean deleteById(long id) {
        Path filePath = Paths.get(dbPath, id + ".json");
        try {
            if (Files.exists(filePath)) { Files.delete(filePath); return true; }
            return false;
        } catch (IOException e) { return false; }
    }

    public void buildDataJson() {
        List<WiseSaying> list = findAll();
        StringBuilder sb = new StringBuilder("[\n");
        for (int i = 0; i < list.size(); i++) {
            WiseSaying ws = list.get(i);
            sb.append("  {\n");
            sb.append("    \"id\": ").append(ws.getId()).append(",\n");
            sb.append("    \"content\": \"").append(ws.getContent()).append("\",\n");
            sb.append("    \"author\": \"").append(ws.getAuthor()).append("\"\n");
            sb.append("  }");
            if (i < list.size() - 1) sb.append(",");
            sb.append("\n");
        }
        sb.append("]");
        try { Files.writeString(Paths.get("data.json"), sb.toString()); } catch (IOException e) { throw new RuntimeException(e); }
    }

    public void createSampleData() { for (int i = 1; i <= 10; i++) save("명언 " + i, "작자미상 " + i); }
}