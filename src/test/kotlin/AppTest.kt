
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import kotlin.test.Test

class AppTest {

    @Test
    @DisplayName("등록")
    fun t1() {
        val result = TestRunner.run(
            """
            등록
            명언1
            작가1
        """
        )

        assertThat(result).contains("명언 : ")
        assertThat(result).contains("작가 : ")
        assertThat(result).contains("1번 명언이 등록되었습니다.")
    }

    @Test
    @DisplayName("목록")
    fun t2() {
        val result = TestRunner.run(
            """
            등록
            명언1
            작가1
            등록
            명언2
            작가2
            목록
        """
        )

        assertThat(result).contains("1 / 작가1 / 명언1")
        assertThat(result).contains("2 / 작가2 / 명언2")
    }

    @Test
    @DisplayName("삭제")
    fun t3() {
        val result = TestRunner.run(
            """
            등록
            명언1
            작가1
            등록
            명언2
            작가2
            삭제?id=1
            목록
        """
        )

        assertThat(result).contains("1번 명언을 삭제하였습니다.")
        assertThat(result).doesNotContain("1 / 작가1 / 명언1")
        assertThat(result).contains("2 / 작가2 / 명언2")
    }

    @Test
    @DisplayName("수정")
    fun t4() {
        val result = TestRunner.run(
            """
            등록
            명언1
            작가1
            등록
            명언2
            작가2
            수정?id=1
            명언1 수정
            작가1 수정
            목록
        """
        )

        assertThat(result).doesNotContain("1 / 명언1 / 작가1")
        assertThat(result).contains("1 / 작가1 수정 / 명언1 수정")
        assertThat(result).contains("2 / 작가2 / 명언2")
    }

    @Test
    @DisplayName("목록 검색")
    fun t5() {
        val result = TestRunner.run(
            """
            등록
            현재를 사랑하라.
            작자미상
            등록
            과거에 집착하지 마라.
            작자미상
            목록?keywordType=content&keyword=과거
        """
        )

        assertThat(result)
            .contains("----------------------")
            .contains("검색타입 : content")
            .contains("검색어 : 과거")

        assertThat(result)
            .doesNotContain("1 / 작자미상 / 현재를 사랑하라.")
            .contains("2 / 작자미상 / 과거에 집착하지 마라.")
    }
}