package com.ll.wiseSaying;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        WiseSayingRepository wiseSayingRepository = new WiseSayingRepository();
        WiseSayingService wiseSayingService = new WiseSayingService(wiseSayingRepository);
        Scanner scanner = new Scanner(System.in);
        WiseSayingController wiseSayingController = new WiseSayingController(wiseSayingService, scanner);
        App app = new App(wiseSayingController, scanner);
        
        app.run();
        
        scanner.close();
    }
} 