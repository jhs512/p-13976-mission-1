package com.ll.wiseSaying;

import java.util.Scanner;

public class App {
    private final WiseSayingController wiseSayingController;
    private final Scanner scanner;

    public App(WiseSayingController wiseSayingController, Scanner scanner) {
        this.wiseSayingController = wiseSayingController;
        this.scanner = scanner;
    }

    public void run() {
        System.out.println("== 명언 앱 ==");
        
        while (true) {
            System.out.print("명령) ");
            String command = scanner.nextLine().trim();
            
            if ("종료".equals(command)) {
                break;
            } else if ("등록".equals(command)) {
                wiseSayingController.register();
            } else if ("목록".equals(command)) {
                wiseSayingController.list();
            } else if (command.startsWith("삭제?id=")) {
                wiseSayingController.delete(command);
            } else if (command.startsWith("수정?id=")) {
                wiseSayingController.update(command);
            } else if (command.startsWith("목록?")) {
                wiseSayingController.search(command);
            } else if (command.startsWith("목록?page=")) {
                handlePaging(command);
            } else if ("빌드".equals(command)) {
                wiseSayingController.build();
            } else if ("샘플데이터".equals(command)) {
                wiseSayingController.createSampleData();
            } else {
                System.out.println("알 수 없는 명령어입니다.");
            }
        }
    }
    
    private void handlePaging(String command) {
        try {
            // 목록?page=2 형태 파싱
            String[] parts = command.split("=");
            if (parts.length != 2) {
                System.out.println("잘못된 페이징 명령어입니다.");
                return;
            }
            
            int page = Integer.parseInt(parts[1]);
            wiseSayingController.listWithPaging(page, null, null);
            
        } catch (NumberFormatException e) {
            System.out.println("잘못된 페이지 번호입니다.");
        }

    }
} 