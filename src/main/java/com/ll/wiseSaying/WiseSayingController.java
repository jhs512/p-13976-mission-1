package com.ll.wiseSaying;

import java.util.List;
import java.util.Scanner;
import java.util.Optional;

public class WiseSayingController {
    private final WiseSayingService wiseSayingService;
    private final Scanner scanner;

    public WiseSayingController(WiseSayingService wiseSayingService, Scanner scanner) {
        this.wiseSayingService = wiseSayingService;
        this.scanner = scanner;
    }

    public void register() {
        System.out.print("명언 : ");
        String content = scanner.nextLine().trim();
        
        System.out.print("작가 : ");
        String author = scanner.nextLine().trim();
        
        try {
            WiseSaying wiseSaying = wiseSayingService.register(content, author);
            System.out.println(wiseSaying.getId() + "번 명언이 등록되었습니다.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    public void list() {
        listWithPaging(1, null, null);
    }

    public void listWithPaging(int page, String keywordType, String keyword) {
        List<WiseSaying> wiseSayings;
        int totalPages;
        
        if (keywordType != null && keyword != null) {
            System.out.println("----------------------");
            System.out.println("검색타입 : " + keywordType);
            System.out.println("검색어 : " + keyword);
            System.out.println("----------------------");
            wiseSayings = wiseSayingService.listWithPaging(page, 5, keywordType, keyword);
            totalPages = wiseSayingService.getTotalPages(5, keywordType, keyword);
        } else {
            wiseSayings = wiseSayingService.listWithPaging(page, 5);
            totalPages = wiseSayingService.getTotalPages(5, null, null);
        }
        
        System.out.println("번호 / 작가 / 명언");
        System.out.println("----------------------");
        
        for (WiseSaying wiseSaying : wiseSayings) {
            System.out.printf("%d / %s / %s\n", 
                wiseSaying.getId(), wiseSaying.getAuthor(), wiseSaying.getContent());
        }
        
        if (totalPages > 1) {
            System.out.println("----------------------");
            System.out.printf("페이지 : %s / %d\n", 
                page == 1 ? "[1]" : "1", totalPages);
            
            for (int i = 2; i <= totalPages; i++) {
                if (i == page) {
                    System.out.printf("[%d] ", i);
                } else {
                    System.out.printf("%d ", i);
                }
            }
            System.out.println();
        }
    }

    public void delete(String command) {
        try {
            // 삭제?id=1 형태 파싱
            String[] parts = command.split("=");
            if (parts.length != 2) {
                System.out.println("잘못된 명령어입니다. 삭제?id=번호 형태로 입력해주세요.");
                return;
            }
            
            long id = Long.parseLong(parts[1]);
            
            if (wiseSayingService.delete(id)) {
                System.out.println(id + "번 명언이 삭제되었습니다.");
            } else {
                System.out.println(id + "번 명언은 존재하지 않습니다.");
            }
        } catch (NumberFormatException e) {
            System.out.println("잘못된 번호입니다.");
        }
    }

    public void update(String command) {
        try {
            // 수정?id=1 형태 파싱
            String[] parts = command.split("=");
            if (parts.length != 2) {
                System.out.println("잘못된 명령어입니다. 수정?id=번호 형태로 입력해주세요.");
                return;
            }
            
            long id = Long.parseLong(parts[1]);
            
            Optional<WiseSaying> existingWiseSaying = wiseSayingService.findById(id);
            if (existingWiseSaying.isEmpty()) {
                System.out.println(id + "번 명언은 존재하지 않습니다.");
                return;
            }
            
            WiseSaying wiseSaying = existingWiseSaying.get();
            
            System.out.println("명언(기존) : " + wiseSaying.getContent());
            System.out.print("명언 : ");
            String content = scanner.nextLine().trim();
            
            System.out.println("작가(기존) : " + wiseSaying.getAuthor());
            System.out.print("작가 : ");
            String author = scanner.nextLine().trim();
            
            wiseSayingService.update(id, content, author);
            System.out.println("명언이 수정되었습니다.");
            
        } catch (NumberFormatException e) {
            System.out.println("잘못된 번호입니다.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    public void search(String command) {
        try {
            // 목록?keywordType=content&keyword=과거 형태 파싱
            String[] parts = command.split("\\?");
            if (parts.length != 2) {
                System.out.println("잘못된 검색 명령어입니다.");
                return;
            }
            
            String[] params = parts[1].split("&");
            String keywordType = null;
            String keyword = null;
            
            for (String param : params) {
                String[] keyValue = param.split("=");
                if (keyValue.length == 2) {
                    if ("keywordType".equals(keyValue[0])) {
                        keywordType = keyValue[1];
                    } else if ("keyword".equals(keyValue[0])) {
                        keyword = keyValue[1];
                    }
                }
            }
            
            if (keywordType == null || keyword == null) {
                System.out.println("검색 타입과 검색어를 모두 입력해주세요.");
                return;
            }
            
            listWithPaging(1, keywordType, keyword);
            
        } catch (Exception e) {
            System.out.println("검색 중 오류가 발생했습니다.");
        }
    }

    public void build() {
        wiseSayingService.buildDataJson();
        System.out.println("data.json 파일의 내용이 갱신되었습니다.");
    }

    public void createSampleData() {
        wiseSayingService.createSampleData();
        System.out.println("샘플 데이터가 생성되었습니다.");
    }
} 