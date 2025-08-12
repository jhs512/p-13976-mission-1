package com.ll.wiseSaying;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

public class WiseSayingRepository {
    private final String dbPath = "db/wiseSaying";
    private final String lastIdPath = dbPath + "/lastId.txt";

    public WiseSayingRepository() {
        initDirectory();
    }

    private void initDirectory() {
        try {
            Files.createDirectories(Paths.get(dbPath));
        } catch (IOException e) {
            throw new RuntimeException("디렉토리 생성 실패", e);
        }
    }

    public long getLastId() {
        try {
            Path path = Paths.get(lastIdPath);
            if (Files.exists(path)) {
                String content = Files.readString(path).trim();
                return Long.parseLong(content);
            }
        } catch (IOException e) {
            // 파일이 없거나 읽기 실패시 0 반환
        }
        return 0;
    }

    private void saveLastId(long id) {
        try {
            Files.writeString(Paths.get(lastIdPath), String.valueOf(id));
        } catch (IOException e) {
            throw new RuntimeException("lastId 저장 실패", e);
        }
    }

    public WiseSaying save(String content, String author) {
        long newId = getLastId() + 1;
        WiseSaying wiseSaying = new WiseSaying(newId, content, author);
        
        saveToFile(wiseSaying);
        saveLastId(newId);
        
        return wiseSaying;
    }

    public void save(WiseSaying wiseSaying) {
        saveToFile(wiseSaying);
    }

    private void saveToFile(WiseSaying wiseSaying) {
        try {
            String json = String.format("{\n  \"id\": %d,\n  \"content\": \"%s\",\n  \"author\": \"%s\"\n}", 
                wiseSaying.getId(), wiseSaying.getContent(), wiseSaying.getAuthor());
            
            Path filePath = Paths.get(dbPath, wiseSaying.getId() + ".json");
            Files.writeString(filePath, json);
        } catch (IOException e) {
            throw new RuntimeException("명언 저장 실패", e);
        }
    }

    public Optional<WiseSaying> findById(long id) {
        try {
            Path filePath = Paths.get(dbPath, id + ".json");
            if (!Files.exists(filePath)) {
                return Optional.empty();
            }
            
            String content = Files.readString(filePath);
            // 간단한 JSON 파싱 (실제 프로덕션에서는 JSON 라이브러리 사용 권장)
            return parseWiseSayingFromJson(content);
        } catch (IOException e) {
            return Optional.empty();
        }
    }

    private Optional<WiseSaying> parseWiseSayingFromJson(String json) {
        try {
            // 간단한 파싱 로직
            String[] lines = json.split("\n");
            long id = 0;
            String content = "";
            String author = "";
            
            for (String line : lines) {
                line = line.trim();
                if (line.startsWith("\"id\":")) {
                    id = Long.parseLong(line.split(":")[1].trim().replace(",", ""));
                } else if (line.startsWith("\"content\":")) {
                    content = line.split(":")[1].trim().replace("\"", "").replace(",", "");
                } else if (line.startsWith("\"author\":")) {
                    author = line.split(":")[1].trim().replace("\"", "").replace(",", "");
                }
            }
            
            return Optional.of(new WiseSaying(id, content, author));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    public List<WiseSaying> findAll() {
        try {
            List<WiseSaying> wiseSayings = new ArrayList<>();
            Path dbDir = Paths.get(dbPath);
            
            if (!Files.exists(dbDir)) {
                return wiseSayings;
            }
            
            try (var stream = Files.list(dbDir)) {
                return stream
                    .filter(path -> path.toString().endsWith(".json"))
                    .map(path -> {
                        try {
                            String content = Files.readString(path);
                            return parseWiseSayingFromJson(content);
                        } catch (IOException e) {
                            return Optional.<WiseSaying>empty();
                        }
                    })
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .sorted(Comparator.comparing(WiseSaying::getId).reversed())
                    .collect(Collectors.toList());
            }
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    public List<WiseSaying> findByKeyword(String keywordType, String keyword) {
        List<WiseSaying> allWiseSayings = findAll();
        
        return allWiseSayings.stream()
            .filter(wiseSaying -> {
                if ("content".equals(keywordType)) {
                    return wiseSaying.getContent().contains(keyword);
                } else if ("author".equals(keywordType)) {
                    return wiseSaying.getAuthor().contains(keyword);
                }
                return false;
            })
            .collect(Collectors.toList());
    }

    public List<WiseSaying> findWithPaging(int page, int pageSize) {
        return findWithPaging(page, pageSize, null, null);
    }

    public List<WiseSaying> findWithPaging(int page, int pageSize, String keywordType, String keyword) {
        List<WiseSaying> filteredWiseSayings;
        
        if (keywordType != null && keyword != null) {
            filteredWiseSayings = findByKeyword(keywordType, keyword);
        } else {
            filteredWiseSayings = findAll();
        }
        
        int startIndex = (page - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, filteredWiseSayings.size());
        
        if (startIndex >= filteredWiseSayings.size()) {
            return new ArrayList<>();
        }
        
        return filteredWiseSayings.subList(startIndex, endIndex);
    }

    public int getTotalPages(int pageSize, String keywordType, String keyword) {
        List<WiseSaying> filteredWiseSayings;
        
        if (keywordType != null && keyword != null) {
            filteredWiseSayings = findByKeyword(keywordType, keyword);
        } else {
            filteredWiseSayings = findAll();
        }
        
        return (int) Math.ceil((double) filteredWiseSayings.size() / pageSize);
    }

    public boolean deleteById(long id) {
        try {
            Path filePath = Paths.get(dbPath, id + ".json");
            if (Files.exists(filePath)) {
                Files.delete(filePath);
                return true;
            }
            return false;
        } catch (IOException e) {
            return false;
        }
    }

    public void buildDataJson() {
        try {
            List<WiseSaying> wiseSayings = findAll();
            StringBuilder json = new StringBuilder("[\n");
            
            for (int i = 0; i < wiseSayings.size(); i++) {
                WiseSaying ws = wiseSayings.get(i);
                json.append("  {\n");
                json.append("    \"id\": ").append(ws.getId()).append(",\n");
                json.append("    \"content\": \"").append(ws.getContent()).append("\",\n");
                json.append("    \"author\": \"").append(ws.getAuthor()).append("\"\n");
                json.append("  }");
                
                if (i < wiseSayings.size() - 1) {
                    json.append(",");
                }
                json.append("\n");
            }
            
            json.append("]");
            
            Files.writeString(Paths.get("data.json"), json.toString());
        } catch (IOException e) {
            throw new RuntimeException("data.json 빌드 실패", e);
        }
    }

    public void createSampleData() {
        for (int i = 1; i <= 10; i++) {
            save("명언 " + i, "작자미상 " + i);
        }
    }
} 