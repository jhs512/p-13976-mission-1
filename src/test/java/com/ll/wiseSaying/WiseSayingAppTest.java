package com.ll.wiseSaying;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

public class WiseSayingAppTest {
    
    @TempDir
    Path tempDir;
    
    private ByteArrayOutputStream outputStream;
    private PrintStream originalOut;
    
    @BeforeEach
    void setUp() {
        outputStream = new ByteArrayOutputStream();
        originalOut = System.out;
        System.setOut(new PrintStream(outputStream));
    }
    
    @Test
    void testRegister() {
        String input = "등록\n현재를 사랑하라.\n작자미상\n종료\n";
        ByteArrayInputStream inputStream = new ByteArrayInputStream(input.getBytes());
        Scanner scanner = new Scanner(inputStream);
        
        WiseSayingRepository repository = new WiseSayingRepository();
        WiseSayingService service = new WiseSayingService(repository);
        WiseSayingController controller = new WiseSayingController(service, scanner);
        App app = new App(controller, scanner);
        
        app.run();
        
        String output = outputStream.toString();
        assertTrue(output.contains("1번 명언이 등록되었습니다."));
    }
    
    @Test
    void testList() {
        String input = "등록\n현재를 사랑하라.\n작자미상\n등록\n과거에 집착하지 마라.\n작자미상\n목록\n종료\n";
        ByteArrayInputStream inputStream = new ByteArrayInputStream(input.getBytes());
        Scanner scanner = new Scanner(inputStream);
        
        WiseSayingRepository repository = new WiseSayingRepository();
        WiseSayingService service = new WiseSayingService(repository);
        WiseSayingController controller = new WiseSayingController(service, scanner);
        App app = new App(controller, scanner);
        
        app.run();
        
        String output = outputStream.toString();
        assertTrue(output.contains("2 / 작자미상 / 과거에 집착하지 마라."));
        assertTrue(output.contains("1 / 작자미상 / 현재를 사랑하라."));
    }
    
    @Test
    void testDelete() {
        String input = "등록\n현재를 사랑하라.\n작자미상\n등록\n과거에 집착하지 마라.\n작자미상\n삭제?id=1\n목록\n종료\n";
        ByteArrayInputStream inputStream = new ByteArrayInputStream(input.getBytes());
        Scanner scanner = new Scanner(inputStream);
        
        WiseSayingRepository repository = new WiseSayingRepository();
        WiseSayingService service = new WiseSayingService(repository);
        WiseSayingController controller = new WiseSayingController(service, scanner);
        App app = new App(controller, scanner);
        
        app.run();
        
        String output = outputStream.toString();
        assertTrue(output.contains("1번 명언이 삭제되었습니다."));
        assertFalse(output.contains("1 / 작자미상 / 현재를 사랑하라."));
    }
    
    @Test
    void testUpdate() {
        String input = "등록\n현재를 사랑하라.\n작자미상\n수정?id=1\n현재와 자신을 사랑하라.\n홍길동\n목록\n종료\n";
        ByteArrayInputStream inputStream = new ByteArrayInputStream(input.getBytes());
        Scanner scanner = new Scanner(inputStream);
        
        WiseSayingRepository repository = new WiseSayingRepository();
        WiseSayingService service = new WiseSayingService(repository);
        WiseSayingController controller = new WiseSayingController(service, scanner);
        App app = new App(controller, scanner);
        
        app.run();
        
        String output = outputStream.toString();
        assertTrue(output.contains("1 / 홍길동 / 현재와 자신을 사랑하라."));
    }
    
    @Test
    void testSearch() {
        String input = "등록\n현재를 사랑하라.\n작자미상\n등록\n과거에 집착하지 마라.\n작자미상\n목록?keywordType=content&keyword=과거\n종료\n";
        ByteArrayInputStream inputStream = new ByteArrayInputStream(input.getBytes());
        Scanner scanner = new Scanner(inputStream);
        
        WiseSayingRepository repository = new WiseSayingRepository();
        WiseSayingService service = new WiseSayingService(repository);
        WiseSayingController controller = new WiseSayingController(service, scanner);
        App app = new App(controller, scanner);
        
        app.run();
        
        String output = outputStream.toString();
        assertTrue(output.contains("검색타입 : content"));
        assertTrue(output.contains("검색어 : 과거"));
        assertTrue(output.contains("2 / 작자미상 / 과거에 집착하지 마라."));
    }
    
    @Test
    void testBuild() {
        String input = "등록\n현재를 사랑하라.\n작자미상\n빌드\n종료\n";
        ByteArrayInputStream inputStream = new ByteArrayInputStream(input.getBytes());
        Scanner scanner = new Scanner(inputStream);
        
        WiseSayingRepository repository = new WiseSayingRepository();
        WiseSayingService service = new WiseSayingService(repository);
        WiseSayingController controller = new WiseSayingController(service, scanner);
        App app = new App(controller, scanner);
        
        app.run();
        
        String output = outputStream.toString();
        assertTrue(output.contains("data.json 파일의 내용이 갱신되었습니다."));
    }
    
    @Test
    void testPaging() {
        String input = "샘플데이터\n목록\n목록?page=2\n종료\n";
        ByteArrayInputStream inputStream = new ByteArrayInputStream(input.getBytes());
        Scanner scanner = new Scanner(inputStream);
        
        WiseSayingRepository repository = new WiseSayingRepository();
        WiseSayingService service = new WiseSayingService(repository);
        WiseSayingController controller = new WiseSayingController(service, scanner);
        App app = new App(controller, scanner);
        
        app.run();
        
        String output = outputStream.toString();
        assertTrue(output.contains("페이지 : [1] / 2"));
        assertTrue(output.contains("페이지 : 1 / [2]"));
    }
} 