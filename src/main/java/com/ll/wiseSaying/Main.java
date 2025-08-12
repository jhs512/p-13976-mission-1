package com.ll.wiseSaying;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        WiseSayingRepository repo = new WiseSayingRepository();
        WiseSayingService service = new WiseSayingService(repo);
        Scanner scanner = new Scanner(System.in);
        WiseSayingController controller = new WiseSayingController(service, scanner);
        App app = new App(controller, scanner);
        app.run();
        scanner.close();
    }
}