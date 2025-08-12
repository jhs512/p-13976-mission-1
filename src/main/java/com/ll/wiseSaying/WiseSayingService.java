package com.ll.wiseSaying;

import java.util.List;
import java.util.Optional;

public class WiseSayingService {
    private final WiseSayingRepository wiseSayingRepository;

    public WiseSayingService(WiseSayingRepository wiseSayingRepository) {
        this.wiseSayingRepository = wiseSayingRepository;
    }

    public WiseSaying register(String content, String author) {
        // 특수문자 검증
        if (containsSpecialCharacters(content) || containsSpecialCharacters(author)) {
            throw new IllegalArgumentException("작가명과 명언내용에는 특수문자가 입력될 수 없습니다.");
        }
        
        return wiseSayingRepository.save(content, author);
    }

    public List<WiseSaying> list() {
        return wiseSayingRepository.findAll();
    }

    public List<WiseSaying> listWithPaging(int page) {
        return listWithPaging(page, 5, null, null);
    }

    public List<WiseSaying> listWithPaging(int page, int pageSize) {
        return listWithPaging(page, pageSize, null, null);
    }

    public List<WiseSaying> listWithPaging(int page, int pageSize, String keywordType, String keyword) {
        if (page < 1) {
            page = 1;
        }
        
        return wiseSayingRepository.findWithPaging(page, pageSize, keywordType, keyword);
    }

    public int getTotalPages(int pageSize, String keywordType, String keyword) {
        return wiseSayingRepository.getTotalPages(pageSize, keywordType, keyword);
    }

    public List<WiseSaying> search(String keywordType, String keyword) {
        return wiseSayingRepository.findByKeyword(keywordType, keyword);
    }

    public boolean delete(long id) {
        return wiseSayingRepository.deleteById(id);
    }

    public Optional<WiseSaying> findById(long id) {
        return wiseSayingRepository.findById(id);
    }

    public void update(long id, String content, String author) {
        // 특수문자 검증
        if (containsSpecialCharacters(content) || containsSpecialCharacters(author)) {
            throw new IllegalArgumentException("작가명과 명언내용에는 특수문자가 입력될 수 없습니다.");
        }
        
        Optional<WiseSaying> existingWiseSaying = wiseSayingRepository.findById(id);
        if (existingWiseSaying.isEmpty()) {
            throw new IllegalArgumentException(id + "번 명언은 존재하지 않습니다.");
        }
        
        WiseSaying wiseSaying = existingWiseSaying.get();
        wiseSaying.setContent(content);
        wiseSaying.setAuthor(author);
        
        wiseSayingRepository.save(wiseSaying);
    }

    public void buildDataJson() {
        wiseSayingRepository.buildDataJson();
    }

    public void createSampleData() {
        wiseSayingRepository.createSampleData();
    }

    private boolean containsSpecialCharacters(String text) {
        if (text == null) return false;
        
        // 한글, 영문, 숫자, 공백만 허용
        return !text.matches("^[가-힣a-zA-Z0-9\\s]+$");
    }
} 