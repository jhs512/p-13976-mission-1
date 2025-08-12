package com.ll.wiseSaying;

import java.util.Scanner;

public class App {
    private final WiseSayingController controller;
    private final Scanner scanner;

    public App(WiseSayingController controller, Scanner scanner) {
        this.controller = controller;
        this.scanner = scanner;
    }

    public void run() {
        System.out.println("== 명언 앱 ==");
        while (true) {
            System.out.print("명령) ");
            String command = scanner.nextLine().trim();
            if ("종료".equals(command)) break;
            else if ("등록".equals(command)) controller.register();
            else if ("목록".equals(command)) controller.list();
            else if (command.startsWith("삭제?id=")) controller.delete(command);
            else if (command.startsWith("수정?id=")) controller.update(command);
            else if (command.startsWith("목록?")) controller.search(command);
            else if (command.startsWith("목록?page=")) handlePaging(command);
            else if ("빌드".equals(command)) controller.build();
            else if ("샘플데이터".equals(command)) controller.createSampleData();
            else System.out.println("알 수 없는 명령어입니다.");
        }
    }

    private void handlePaging(String command) {
        try {
            String[] parts = command.split("=");
            if (parts.length != 2) { System.out.println("잘못된 페이징 명령어입니다."); return; }
            int page = Integer.parseInt(parts[1]);
            controller.listWithPaging(page, null, null);
        } catch (NumberFormatException e) { System.out.println("잘못된 페이지 번호입니다."); }
    }
}