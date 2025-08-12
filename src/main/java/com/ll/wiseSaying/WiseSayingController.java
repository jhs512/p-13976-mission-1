package com.ll.wiseSaying;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class WiseSayingController {
    private final WiseSayingService service;
    private final Scanner scanner;

    public WiseSayingController(WiseSayingService service, Scanner scanner) {
        this.service = service;
        this.scanner = scanner;
    }

    public void register() {
        System.out.print("명언 : ");
        String content = scanner.nextLine().trim();
        System.out.print("작가 : ");
        String author = scanner.nextLine().trim();
        try {
            WiseSaying ws = service.register(content, author);
            System.out.println(ws.getId() + "번 명언이 등록되었습니다.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    public void list() { listWithPaging(1, null, null); }

    public void listWithPaging(int page, String keywordType, String keyword) {
        List<WiseSaying> data;
        int totalPages;
        if (keywordType != null && keyword != null) {
            System.out.println("----------------------");
            System.out.println("검색타입 : " + keywordType);
            System.out.println("검색어 : " + keyword);
            System.out.println("----------------------");
            data = service.listWithPaging(page, 5, keywordType, keyword);
            totalPages = service.getTotalPages(5, keywordType, keyword);
        } else {
            data = service.listWithPaging(page, 5, null, null);
            totalPages = service.getTotalPages(5, null, null);
        }
        System.out.println("번호 / 작가 / 명언");
        System.out.println("----------------------");
        for (WiseSaying ws : data) System.out.printf("%d / %s / %s%n", ws.getId(), ws.getAuthor(), ws.getContent());
        if (totalPages > 1) {
            System.out.println("----------------------");
            System.out.printf("페이지 : %s / %d%n", page == 1 ? "[1]" : "1", totalPages);
            for (int i = 2; i <= totalPages; i++) System.out.print(i == page ? "[" + i + "] " : i + " ");
            System.out.println();
        }
    }

    public void delete(String command) {
        try {
            String[] parts = command.split("=");
            if (parts.length != 2) { System.out.println("잘못된 명령어입니다. 삭제?id=번호 형태로 입력해주세요."); return; }
            long id = Long.parseLong(parts[1]);
            if (service.delete(id)) System.out.println(id + "번 명언이 삭제되었습니다.");
            else System.out.println(id + "번 명언은 존재하지 않습니다.");
        } catch (NumberFormatException e) { System.out.println("잘못된 번호입니다."); }
    }

    public void update(String command) {
        try {
            String[] parts = command.split("=");
            if (parts.length != 2) { System.out.println("잘못된 명령어입니다. 수정?id=번호 형태로 입력해주세요."); return; }
            long id = Long.parseLong(parts[1]);
            Optional<WiseSaying> opt = service.findById(id);
            if (opt.isEmpty()) { System.out.println(id + "번 명언은 존재하지 않습니다."); return; }
            WiseSaying ws = opt.get();
            System.out.println("명언(기존) : " + ws.getContent());
            System.out.print("명언 : ");
            String content = scanner.nextLine().trim();
            System.out.println("작가(기존) : " + ws.getAuthor());
            System.out.print("작가 : ");
            String author = scanner.nextLine().trim();
            service.update(id, content, author);
            System.out.println("명언이 수정되었습니다.");
        } catch (NumberFormatException e) { System.out.println("잘못된 번호입니다."); }
          catch (IllegalArgumentException e) { System.out.println(e.getMessage()); }
    }

    public void search(String command) {
        try {
            String[] parts = command.split("\\?");
            if (parts.length != 2) { System.out.println("잘못된 검색 명령어입니다."); return; }
            String[] params = parts[1].split("&");
            String keywordType = null, keyword = null;
            for (String p : params) {
                String[] kv = p.split("=");
                if (kv.length == 2) { if ("keywordType".equals(kv[0])) keywordType = kv[1]; else if ("keyword".equals(kv[0])) keyword = kv[1]; }
            }
            if (keywordType == null || keyword == null) { System.out.println("검색 타입과 검색어를 모두 입력해주세요."); return; }
            listWithPaging(1, keywordType, keyword);
        } catch (Exception e) { System.out.println("검색 중 오류가 발생했습니다."); }
    }

    public void build() { service.buildDataJson(); System.out.println("data.json 파일의 내용이 갱신되었습니다."); }
    public void createSampleData() { service.createSampleData(); System.out.println("샘플 데이터가 생성되었습니다."); }
}