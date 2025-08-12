package com.ll.domain.wiseSaying

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.io.File

class WiseSayingRepositoryTest {

    private lateinit var repository: WiseSayingRepository
    private val testDbDir = File("test-db/wiseSaying")

    @BeforeEach
    fun setUp() {
        // 테스트용 디렉토리 생성
        if (testDbDir.exists()) {
            testDbDir.deleteRecursively()
        }
        testDbDir.mkdirs()

        repository = WiseSayingRepository()
    }

    @AfterEach
    fun tearDown() {
        // 테스트 후 정리
        if (testDbDir.exists()) {
            testDbDir.deleteRecursively()
        }
    }

    @Test
    @DisplayName("명언 저장")
    fun `명언 저장 테스트`() {
        // given
        val wiseSaying = WiseSaying(1, "나의 죽음을 적들에게 알리지 말라", "이순신")

        // when
        repository.save(wiseSaying)

        // then
        val saved = repository.findById(1)
        assertThat(saved).isNotNull
        assertThat(saved?.content).isEqualTo("나의 죽음을 적들에게 알리지 말라")
        assertThat(saved?.author).isEqualTo("이순신")
    }

    @Test
    @DisplayName("모든 명언 조회")
    fun `모든 명언 조회 테스트`() {
        // given
        val wiseSaying1 = WiseSaying(1, "명언1", "작가1")
        val wiseSaying2 = WiseSaying(2, "명언2", "작가2")

        repository.save(wiseSaying1)
        repository.save(wiseSaying2)

        // when
        val all = repository.findAll()

        // then
        assertThat(all).hasSize(2)
        assertThat(all).anyMatch { it.id == 1 }
        assertThat(all).anyMatch { it.id == 2 }
    }

    @Test
    @DisplayName("ID로 명언 조회")
    fun `ID로 명언 조회 테스트`() {
        // given
        val wiseSaying = WiseSaying(1, "테스트 명언", "테스트 작가")
        repository.save(wiseSaying)

        // when
        val found = repository.findById(1)
        val notFound = repository.findById(999)

        // then
        assertThat(found).isNotNull
        assertThat(found?.id).isEqualTo(1)
        assertThat(found?.content).isEqualTo("테스트 명언")
        assertThat(notFound).isNull()
    }

    @Test
    @DisplayName("명언 수정")
    fun `명언 수정 테스트`() {
        // given
        val original = WiseSaying(1, "원본 명언", "원본 작가")
        repository.save(original)

        val updated = WiseSaying(1, "수정된 명언", "수정된 작가")

        // when
        val updateResult = repository.update(updated)

        // then
        assertThat(updateResult).isTrue()
        val found = repository.findById(1)
        assertThat(found?.content).isEqualTo("수정된 명언")
        assertThat(found?.author).isEqualTo("수정된 작가")
    }

    @Test
    @DisplayName("존재하지 않는 명언 수정")
    fun `존재하지 않는 명언 수정 테스트`() {
        // given
        val nonExistent = WiseSaying(999, "없는 명언", "없는 작가")

        // when
        val updateResult = repository.update(nonExistent)

        // then
        assertThat(updateResult).isFalse()
    }

    @Test
    @DisplayName("명언 삭제")
    fun `명언 삭제 테스트`() {
        // given
        val wiseSaying = WiseSaying(1, "삭제될 명언", "삭제될 작가")
        repository.save(wiseSaying)

        // when
        val deleteResult = repository.delete(1)

        // then
        assertThat(deleteResult).isTrue()
        assertThat(repository.findById(1)).isNull()
    }

    @Test
    @DisplayName("존재하지 않는 명언 삭제")
    fun `존재하지 않는 명언 삭제 테스트`() {
        // when
        val deleteResult = repository.delete(999)

        // then
        assertThat(deleteResult).isFalse()
    }

    @Test
    @DisplayName("다음 ID 생성")
    fun `다음 ID 생성 테스트`() {
        // given & when
        val id1 = repository.getNextId()
        val id2 = repository.getNextId()
        val id3 = repository.getNextId()

        // then
        assertThat(id1).isEqualTo(1)
        assertThat(id2).isEqualTo(2)
        assertThat(id3).isEqualTo(3)
    }

    @Test
    @DisplayName("저장된 명언이 있을 때 다음 ID 생성")
    fun `저장된 명언이 있을 때 다음 ID 생성 테스트`() {
        // given
        repository.save(WiseSaying(5, "테스트", "작가"))

        // when
        val nextId = repository.getNextId()

        // then
        assertThat(nextId).isEqualTo(6)
    }
}