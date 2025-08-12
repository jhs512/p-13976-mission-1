package com.ll.wiseSaying;

import java.util.List;
import java.util.Optional;

public class WiseSayingService {
    private final WiseSayingRepository repo;

    public WiseSayingService(WiseSayingRepository repo) { this.repo = repo; }

    public WiseSaying register(String content, String author) {
        if (isInvalid(content) || isInvalid(author)) throw new IllegalArgumentException("작가명과 명언내용에는 특수문자가 입력될 수 없습니다.");
        return repo.save(content, author);
    }

    public List<WiseSaying> listWithPaging(int page, int pageSize, String keywordType, String keyword) {
        if (page < 1) page = 1;
        return repo.findWithPaging(page, pageSize, keywordType, keyword);
    }

    public int getTotalPages(int pageSize, String keywordType, String keyword) { return repo.getTotalPages(pageSize, keywordType, keyword); }

    public boolean delete(long id) { return repo.deleteById(id); }

    public Optional<WiseSaying> findById(long id) { return repo.findById(id); }

    public void update(long id, String content, String author) {
        if (isInvalid(content) || isInvalid(author)) throw new IllegalArgumentException("작가명과 명언내용에는 특수문자가 입력될 수 없습니다.");
        Optional<WiseSaying> opt = repo.findById(id);
        if (opt.isEmpty()) throw new IllegalArgumentException(id + "번 명언은 존재하지 않습니다.");
        WiseSaying ws = opt.get();
        ws.setContent(content);
        ws.setAuthor(author);
        repo.write(ws);
    }

    public void buildDataJson() { repo.buildDataJson(); }

    public void createSampleData() { repo.createSampleData(); }

    private boolean isInvalid(String t) { return t == null || !t.matches("^[가-힣a-zA-Z0-9\\s]+$"); }
}