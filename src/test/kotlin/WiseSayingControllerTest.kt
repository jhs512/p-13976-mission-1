import com.domain.Rq
import com.domain.wiseSaying.controller.WiseSayingController
import com.domain.wiseSaying.service.WiseSayingService
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.PrintStream
import java.util.Scanner
import kotlin.test.Test
import kotlin.test.assertEquals

class WiseSayingControllerTest {
    @BeforeEach
    fun setUp() {
        WiseSayingService.clear()
    }


    @Test
    @DisplayName("등록: 정상 등록")
    fun `register 함수는 명언과 작가를 입력받아 등록 메시지를 출력해야 한다`() {
        // 1. 테스트 준비: 사용자 입력 시뮬레이션
        val input = "삶은 짧고 예술은 길다\n레오나르도 다빈치\n"
        val inputStream = ByteArrayInputStream(input.toByteArray())
        val scanner = Scanner(inputStream)
        val outputStream = ByteArrayOutputStream()
        System.setOut(PrintStream(outputStream))

        val controller = WiseSayingController()

        // 2. 테스트 실행
        controller.register(scanner)

        // 3. 결과 확인
        val output = outputStream.toString().replace("\r\n", "\n")
        val expectedOutput = "명언 : 작가 : 1번 명언이 등록되었습니다.\n"
        assertEquals(expectedOutput, output)

        // 시스템 기본 출력으로 복원
        System.setOut(System.out)
    }

    @Test
    @DisplayName("등록: 숫자 증가 확인")
    fun `register 함수를 두 번 호출하면 명언 번호가 1번, 2번으로 증가해야 한다`() {
        // 1. 테스트 준비
        val input = "삶은 짧고 예술은 길다\n레오나르도 다빈치\n행동이 곧 나를 말해준다\n벤저민 프랭클린\n"
        val inputStream = ByteArrayInputStream(input.toByteArray())
        val scanner = Scanner(inputStream)
        val outputStream = ByteArrayOutputStream()
        System.setOut(PrintStream(outputStream))
        val controller = WiseSayingController()

        // 2. 테스트 실행
        controller.register(scanner)
        controller.register(scanner)

        // 3. 결과 확인
        val output = outputStream.toString().replace("\r\n", "\n")
        val expectedOutput = "명언 : 작가 : 1번 명언이 등록되었습니다.\n" +
                "명언 : 작가 : 2번 명언이 등록되었습니다.\n"

        assertEquals(expectedOutput, output)

        // 시스템 기본 출력으로 복원
        System.setOut(System.out)
    }

    @Test
    @DisplayName("목록: 페이지네이션 및 최신순 정렬")
    fun `getList 함수는 페이지 번호에 따라 올바른 명언 목록을 출력해야 한다`() {
        // 1. 테스트 준비: 10개의 명언 미리 등록
        for (i in 1..10) {
            WiseSayingService.register("명언$i", "작가$i")
        }

        val outputStream = ByteArrayOutputStream()
        System.setOut(PrintStream(outputStream))
        val controller = WiseSayingController()

        // 2. 테스트 실행: 1페이지 조회 (최신순 5개)
        val rq = Rq("목록?page=1")
        controller.getList(rq)

        // 3. 결과 확인
        val output = outputStream.toString().replace("\r\n", "\n")
        val expectedOutput = " ---------------- \n" +
                "번호 / 작가 / 명언\n" +
                " ---------------- \n" +
                "검색타입 : null\n" +
                "검색어 : null\n" +
                " ---------------- \n" +
                "10 / 작가10 / 명언10\n" +
                "9 / 작가9 / 명언9\n" +
                "8 / 작가8 / 명언8\n" +
                "7 / 작가7 / 명언7\n" +
                "6 / 작가6 / 명언6\n" +
                " ---------------- \n" +
                "페이지 : [1] 2 \n"

        assertEquals(expectedOutput, output)

        // 시스템 기본 출력으로 복원
        System.setOut(System.out)
    }

    @Test
    @DisplayName("목록: 키워드 검색")
    fun `getList 함수는 키워드에 따라 필터링된 명언 목록을 출력해야 한다`() {
        // 1. 테스트 준비: 3개의 명언 등록 (2개는 "작가1"로)
        WiseSayingService.register("명언1", "작가1")
        WiseSayingService.register("명언2", "작가2")
        WiseSayingService.register("명언3", "작가1")

        val outputStream = ByteArrayOutputStream()
        System.setOut(PrintStream(outputStream))
        val controller = WiseSayingController()

        // 2. 테스트 실행: "작가1" 키워드 검색
        val rq = Rq("목록?keywordType=author&keyword=작가1")
        controller.getList(rq)

        // 3. 결과 확인
        val output = outputStream.toString().replace("\r\n", "\n")
        val expectedOutput = " ---------------- \n" +
                "번호 / 작가 / 명언\n" +
                " ---------------- \n" +
                "검색타입 : author\n" +
                "검색어 : 작가1\n" +
                " ---------------- \n" +
                "3 / 작가1 / 명언3\n" +
                "1 / 작가1 / 명언1\n" +
                " ---------------- \n" +
                "페이지 : [1] \n"

        assertEquals(expectedOutput, output)

        // 시스템 기본 출력으로 복원
        System.setOut(System.out)
    }

    @Test
    @DisplayName("삭제: 정상 삭제")
    fun `delete 함수는 유효한 ID를 받으면 명언을 삭제해야 한다`() {
        // 1. 테스트 준비
        WiseSayingService.register("명언1", "작가1")
        WiseSayingService.register("명언2", "작가2")

        val outputStream = ByteArrayOutputStream()
        System.setOut(PrintStream(outputStream))
        val controller = WiseSayingController()

        // 2. 테스트 실행: ID가 1인 명언 삭제
        val rq = Rq("삭제?id=1")
        controller.delete(rq)

        // 3. 결과 확인
        val output = outputStream.toString().replace("\r\n", "\n")
        val expectedOutput = "1번 명언이 삭제되었습니다.\n"
        assertEquals(expectedOutput, output)

        // 시스템 기본 출력으로 복원
        System.setOut(System.out)
    }

    @Test
    @DisplayName("수정: 정상 수정")
    fun `modify 함수는 명언과 작가를 성공적으로 수정해야 한다`() {
        // 1. 테스트 준비
        WiseSayingService.register("명언1", "작가1")

        val input = "새로운 명언\n새로운 작가\n"
        val inputStream = ByteArrayInputStream(input.toByteArray())
        val scanner = Scanner(inputStream)
        val outputStream = ByteArrayOutputStream()
        System.setOut(PrintStream(outputStream))
        val controller = WiseSayingController()

        // 2. 테스트 실행
        val rq = Rq("수정?id=1")
        controller.modify(rq, scanner)

        // 3. 결과 확인: 목록을 다시 조회하여 수정이 반영되었는지 확인
        val rqList = Rq("목록")
        controller.getList(rqList)
        val output = outputStream.toString().replace("\r\n", "\n")
        val expectedOutput = "명언(기존) : 명언1\n" +
                "명언 : 작가(기존) : 작가1\n" +
                "작가 :  ---------------- \n" +
                "번호 / 작가 / 명언\n" +
                " ---------------- \n" +
                "검색타입 : null\n" +
                "검색어 : null\n" +
                " ---------------- \n" +
                "1 / 새로운 작가 / 새로운 명언\n" +
                " ---------------- \n" +
                "페이지 : [1] \n"

        assertEquals(expectedOutput, output)

        // 시스템 기본 출력으로 복원
        System.setOut(System.out)
    }

    @Test
    @DisplayName("빌드: 빌드 메시지 출력 확인")
    fun `build 함수는 빌드 완료 메시지를 출력해야 한다`() {
        // 1. 테스트 준비
        val outputStream = ByteArrayOutputStream()
        System.setOut(PrintStream(outputStream))
        val controller = WiseSayingController()

        // 2. 테스트 실행
        controller.build()

        // 3. 결과 확인
        val output = outputStream.toString().replace("\r\n", "\n")
        val expectedOutput = "data.json 파일의 내용이 갱신되었습니다.\n"
        assertEquals(expectedOutput, output)

        // 시스템 기본 출력으로 복원
        System.setOut(System.out)
    }
}