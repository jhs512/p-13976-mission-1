import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.io.File
import kotlin.test.assertContains

class AppTest {

    @BeforeEach
    fun setUp() {
        // 테스트 전 db 폴더 정리
        val dbDir = File("db")
        if (dbDir.exists()) {
            dbDir.deleteRecursively()
        }
    }

    @AfterEach
    fun tearDown() {
        // 테스트 후 db 폴더 정리
        val dbDir = File("db")
        if (dbDir.exists()) {
            dbDir.deleteRecursively()
        }
    }

    @Test
    @DisplayName("명언 등록")
    fun t1() {
        val result = TestRunner.run("""
            등록
            현재를 사랑하라.
            작자미상
        """)

        println("result: $result")
        assertContains(result, "명언 : ")
        assertContains(result, "작가 : ")
        assertContains(result, "11번 명언이 등록되었습니다.")  // 샘플 데이터 10개 + 1
    }

    @Test
    @DisplayName("명언 목록 조회 - 페이징 1페이지")
    fun t2() {
        val result = TestRunner.run("""
            목록
        """)

        println("result: $result")
        assertContains(result, "번호 / 작가 / 명언")
        assertContains(result, "----------------------")
        assertContains(result, "10 / 작자미상 10 / 명언 10")
        assertContains(result, "9 / 작자미상 9 / 명언 9")
        assertContains(result, "8 / 작자미상 8 / 명언 8")
        assertContains(result, "7 / 작자미상 7 / 명언 7")
        assertContains(result, "6 / 작자미상 6 / 명언 6")
        assertContains(result, "페이지 : [1] / 2")
    }

    @Test
    @DisplayName("명언 목록 조회 - 페이징 2페이지")
    fun t3() {
        val result = TestRunner.run("""
            목록?page=2
        """)

        println("result: $result")
        assertContains(result, "번호 / 작가 / 명언")
        assertContains(result, "----------------------")
        assertContains(result, "5 / 작자미상 5 / 명언 5")
        assertContains(result, "4 / 작자미상 4 / 명언 4")
        assertContains(result, "3 / 작자미상 3 / 명언 3")
        assertContains(result, "2 / 작자미상 2 / 명언 2")
        assertContains(result, "1 / 작자미상 1 / 명언 1")
        assertContains(result, "페이지 : 1 / [2]")
    }

    @Test
    @DisplayName("명언 삭제 - 성공")
    fun t4() {
        val result = TestRunner.run("""
            삭제?id=1
        """)

        println("result: $result")
        assertContains(result, "1번 명언이 삭제되었습니다.")
    }

    @Test
    @DisplayName("명언 삭제 - 존재하지 않는 ID")
    fun t5() {
        val result = TestRunner.run("""
            삭제?id=999
        """)

        println("result: $result")
        assertContains(result, "999번 명언은 존재하지 않습니다.")
    }

    @Test
    @DisplayName("명언 수정 - 성공")
    fun t6() {
        val result = TestRunner.run("""
            수정?id=1
            수정된 명언
            수정된 작가
            목록
        """)

        println("result: $result")
        assertContains(result, "명언(기존) : 명언 1")
        assertContains(result, "작가(기존) : 작자미상 1")
        assertContains(result, "1 / 수정된 작가 / 수정된 명언")
    }

    @Test
    @DisplayName("명언 수정 - 존재하지 않는 ID")
    fun t7() {
        val result = TestRunner.run("""
            수정?id=999
        """)

        println("result: $result")
        assertContains(result, "999번 명언은 존재하지 않습니다.")
    }

    @Test
    @DisplayName("빌드 기능")
    fun t8() {
        val result = TestRunner.run("""
            빌드
        """)

        println("result: $result")
        assertContains(result, "data.json 파일의 내용이 갱신되었습니다.")

        // 실제 data.json 파일이 생성되었는지 확인
        val dataFile = File("db/wiseSaying/data.json")
        assert(dataFile.exists()) { "data.json 파일이 생성되지 않았습니다." }
    }

    @Test
    @DisplayName("검색 기능 - 명언 내용으로 검색 (페이징)")
    fun t9() {
        val result = TestRunner.run("""
            목록?keywordType=content&keyword=명언
        """)

        println("result: $result")
        assertContains(result, "----------------------")
        assertContains(result, "검색타입 : content")
        assertContains(result, "검색어 : 명언")
        assertContains(result, "번호 / 작가 / 명언")
        assertContains(result, "10 / 작자미상 10 / 명언 10")
        assertContains(result, "9 / 작자미상 9 / 명언 9")
        assertContains(result, "페이지 : [1] / 2")  // 검색 결과도 페이징됨
    }

    @Test
    @DisplayName("검색 기능 - 작가로 검색 (페이징)")
    fun t10() {
        val result = TestRunner.run("""
            목록?keywordType=author&keyword=작자미상&page=2
        """)

        println("result: $result")
        assertContains(result, "검색타입 : author")
        assertContains(result, "검색어 : 작자미상")
        assertContains(result, "5 / 작자미상 5 / 명언 5")
        assertContains(result, "4 / 작자미상 4 / 명언 4")
        assertContains(result, "페이지 : 1 / [2]")
    }

    @Test
    @DisplayName("잘못된 명령어")
    fun t11() {
        val result = TestRunner.run("""
            잘못된명령어
        """)

        println("result: $result")
        assertContains(result, "알 수 없는 명령입니다.")
    }

    @Test
    @DisplayName("잘못된 ID 형식")
    fun t12() {
        val result = TestRunner.run("""
            삭제?id=abc
        """)

        println("result: $result")
        assertContains(result, "올바른 ID를 입력해주세요.")
    }
}