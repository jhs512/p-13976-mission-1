package TDD

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.io.File

class AppTest {
    
    @BeforeEach
    fun setUp() {
        // 테스트 전에 DB 디렉토리 정리
        val dbDir = File("db/homework2/wiseSaying")
        if (dbDir.exists()) {
            dbDir.deleteRecursively()
        }
    }
    
    @Test
    @DisplayName("명언 작성")
    fun t1() {
        val result = TestRunner.run(
            """
            등록
            나의 죽음을 적들에게 알리지 말라.
            충무공 이순신
            """
        )
        println("result: $result")
        assertThat(result).contains("명언 : ")
        assertThat(result).contains("작가 : ")
        assertThat(result).contains("11번 명언이 등록되었습니다.") // 샘플 데이터 10개 + 1
    }
    
    @Test
    fun `명언 목록 - 페이징 기본`() {
        val result = TestRunner.run(
            """
            목록
            """
        )
        assertThat(result).contains("10 / 작자미상 10 / 명언 10")
        assertThat(result).contains("6 / 작자미상 6 / 명언 6")
        assertThat(result).contains("페이지 : [1] / 2")
        // 1페이지에는 6~10번까지 5개만 표시되어야 함
        assertThat(result).doesNotContain("5 / 작자미상 5 / 명언 5")
    }
    
    @Test
    fun `명언 목록 - 2페이지`() {
        val result = TestRunner.run(
            """
            목록?page=2
            """
        )
        assertThat(result).contains("5 / 작자미상 5 / 명언 5")
        assertThat(result).contains("1 / 작자미상 1 / 명언 1")
        assertThat(result).contains("페이지 : 1 / [2]")
        // 2페이지에는 1~5번까지 표시되어야 함
        assertThat(result).doesNotContain("6 / 작자미상 6 / 명언 6")
    }
    
    @Test
    fun `명언 삭제`() {
        val result = TestRunner.run(
            """
            삭제?id=1
            목록?page=2
            """
        )
        assertThat(result).contains("1번 명언을 삭제하였습니다.")
        // 1번이 삭제되었으므로 2페이지에서 1번이 보이지 않아야 함
        assertThat(result).doesNotContain("1 / 작자미상 1 / 명언 1")
        assertThat(result).contains("2 / 작자미상 2 / 명언 2")
    }
    
    @Test
    fun `명언 수정`() {
        val result = TestRunner.run(
            """
            수정?id=1
            새로운 명언
            새로운 작가
            목록?page=2
            """
        )
        assertThat(result).contains("1번 명언을 수정하였습니다.")
        assertThat(result).contains("1 / 새로운 작가 / 새로운 명언")
        assertThat(result).doesNotContain("1 / 작자미상 1 / 명언 1")
    }
}
