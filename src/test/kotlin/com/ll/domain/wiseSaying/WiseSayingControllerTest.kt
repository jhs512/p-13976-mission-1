package com.ll.domain.wiseSaying

import com.ll.domain.TestRunner
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.io.File

class WiseSayingControllerTest {

    private val testDbDir = File("test-db/wiseSaying")

    @BeforeEach
    fun setUp() {
        // 테스트용 디렉토리 정리
        if (testDbDir.exists()) {
            testDbDir.deleteRecursively()
        }
        testDbDir.mkdirs()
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

        assertThat(result).contains("명언 : ")
        assertThat(result).contains("작가 : ")
        assertThat(result).contains("1번 명언이 등록되었습니다.")
    }

    @Test
    @DisplayName("여러 명언 등록 후 목록 확인")
    fun `여러 명언 등록 테스트`() {
        val result = TestRunner.run(
            """
            등록
            첫 번째 명언
            첫 번째 작가
            등록
            두 번째 명언
            두 번째 작가
            등록
            세 번째 명언
            세 번째 작가
            목록
            """
        )

        assertThat(result).contains("1번 명언이 등록되었습니다.")
        assertThat(result).contains("2번 명언이 등록되었습니다.")
        assertThat(result).contains("3번 명언이 등록되었습니다.")
        assertThat(result).contains("3 / 세 번째 작가 / 세 번째 명언")
        assertThat(result).contains("2 / 두 번째 작가 / 두 번째 명언")
        assertThat(result).contains("1 / 첫 번째 작가 / 첫 번째 명언")
    }

    @Test
    @DisplayName("명언 목록")
    fun `명언 목록`() {
        val result = TestRunner.run(
            """
            등록
            나의 죽음을 적들에게 알리지 말라.
            충무공 이순신
            등록
            천재는 99%의 노력과 1%의 영감이다.
            에디슨
            목록
            """
        )

        assertThat(result).contains("1 / 충무공 이순신 / 나의 죽음을 적들에게 알리지 말라.")
        assertThat(result).contains("2 / 에디슨 / 천재는 99%의 노력과 1%의 영감이다.")
    }

    @Test
    @DisplayName("명언 삭제")
    fun `명언 삭제`() {
        val result = TestRunner.run(
            """
            등록
            나의 죽음을 적들에게 알리지 말라.
            충무공 이순신
            등록
            천재는 99%의 노력과 1%의 영감이다.
            에디슨
            삭제?id=1
            목록
            """
        )

        assertThat(result).contains("1번 명언이 삭제되었습니다.")
        assertThat(result).doesNotContain("1 / 충무공 이순신 / 나의 죽음을 적들에게 알리지 말라.")
        assertThat(result).contains("2 / 에디슨 / 천재는 99%의 노력과 1%의 영감이다.")
    }

    @Test
    @DisplayName("명언 수정")
    fun `명언 수정`() {
        val result = TestRunner.run(
            """
            등록
            나의 죽음을 적들에게 알리지 말라.
            충무공 이순신
            수정?id=1
            나의 죽음을 적들에게 알리지 말라. 그리고 적들에게 나의 삶을 알리라.
            이순신 장군
            목록
            """
        )

        assertThat(result).contains("1번 명언이 수정되었습니다.")
        assertThat(result).doesNotContain("1 / 충무공 이순신 / 나의 죽음을 적들에게 알리지 말라.")
        assertThat(result).contains("1 / 이순신 장군 / 나의 죽음을 적들에게 알리지 말라. 그리고 적들에게 나의 삶을 알리라.")
    }



    @Test
    @DisplayName("존재하지 않는 명언 수정 시도")
    fun `존재하지 않는 명언 수정`() {
        val result = TestRunner.run(
            """
            수정?id=999
            """
        )

        assertThat(result).contains("999번 명언은 존재하지 않습니다.")
    }

    @Test
    @DisplayName("존재하지 않는 명언 삭제 시도")
    fun `존재하지 않는 명언 삭제`() {
        val result = TestRunner.run(
            """
            삭제?id=999
            """
        )

        assertThat(result).contains("999번 명언은 존재하지 않습니다.")
    }

    @Test
    @DisplayName("빈 목록에서 빌드 시도")
    fun `빈 목록 빌드`() {
        val result = TestRunner.run(
            """
            빌드
            """
        )

        assertThat(result).contains("등록된 명언이 없습니다.")
    }

    @Test
    @DisplayName("빈 목록 조회")
    fun `빈 목록 조회`() {
        val result = TestRunner.run(
            """
            목록
            """
        )

        assertThat(result).contains("번호 / 작가 / 명언")
        assertThat(result).contains("등록된 명언이 없습니다.")
    }

    @Test
    @DisplayName("잘못된 ID 형식으로 수정 시도")
    fun `잘못된 ID 형식 수정`() {
        val result = TestRunner.run(
            """
            수정?id=abc
            """
        )

        assertThat(result).contains("올바른 id를 입력해주세요.")
    }

    @Test
    @DisplayName("잘못된 ID 형식으로 삭제 시도")
    fun `잘못된 ID 형식 삭제`() {
        val result = TestRunner.run(
            """
            삭제?id=abc
            """
        )

        assertThat(result).contains("올바른 id를 입력해주세요.")
    }

    @Test
    @DisplayName("명언 내용으로 검색")
    fun `명언 내용으로 검색`() {
        val result = TestRunner.run(
            """
            등록
            나의 죽음을 적들에게 알리지 말라.
            충무공 이순신
            등록
            천재는 99%의 노력과 1%의 영감이다.
            에디슨
            등록
            과거를 잊지 말고 미래를 준비하라.
            공자
            목록?keywordType=content&keyword=과거
            """
        )

        assertThat(result).contains("검색 타입 : content")
        assertThat(result).contains("검색어 : 과거")
        assertThat(result).contains("3 / 공자 / 과거를 잊지 말고 미래를 준비하라.")
        assertThat(result).doesNotContain("1 / 충무공 이순신 / 나의 죽음을 적들에게 알리지 말라.")
        assertThat(result).doesNotContain("2 / 에디슨 / 천재는 99%의 노력과 1%의 영감이다.")
    }

    @Test
    @DisplayName("작가명으로 검색")
    fun `작가명으로 검색`() {
        val result = TestRunner.run(
            """
            등록
            나의 죽음을 적들에게 알리지 말라.
            충무공 이순신
            등록
            천재는 99%의 노력과 1%의 영감이다.
            에디슨
            등록
            과거를 잊지 말고 미래를 준비하라.
            공자
            목록?keywordType=author&keyword=에디슨
            """
        )

        assertThat(result).contains("검색 타입 : author")
        assertThat(result).contains("검색어 : 에디슨")
        assertThat(result).contains("2 / 에디슨 / 천재는 99%의 노력과 1%의 영감이다.")
        assertThat(result).doesNotContain("1 / 충무공 이순신 / 나의 죽음을 적들에게 알리지 말라.")
        assertThat(result).doesNotContain("3 / 공자 / 과거를 잊지 말고 미래를 준비하라.")
    }

    @Test
    @DisplayName("검색 결과가 없는 경우")
    fun `검색 결과가 없는 경우`() {
        val result = TestRunner.run(
            """
            등록
            나의 죽음을 적들에게 알리지 말라.
            충무공 이순신
            목록?keywordType=content&keyword=존재하지않는키워드
            """
        )

        assertThat(result).contains("검색 타입 : content")
        assertThat(result).contains("검색어 : 존재하지않는키워드")
        assertThat(result).contains("검색 결과가 없습니다.")
        assertThat(result).doesNotContain("1 / 충무공 이순신 / 나의 죽음을 적들에게 알리지 말라.")
    }

}