package TDD

import homework2.back.WiseSaying
import homework2.back.repository.WiseSayingFileRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.BeforeEach
import java.io.File
import kotlin.test.Test

class WiseSayingFileRepositoryTest {
    private val wiseSayingRepository = WiseSayingFileRepository()
    
    companion object {
        @JvmStatic
        @BeforeAll
        fun beforeAll() {
            // 테스트 모드 설정 (필요시 확장)
        }
    }
    
    @BeforeEach
    fun setUp() {
        clear()
    }
    
    private fun clear() {
        val dbDir = File("db/homework2/wiseSaying")
        if (dbDir.exists()) {
            dbDir.deleteRecursively()
            dbDir.mkdirs()
        }
    }
    
    @Test
    fun `save`() {
        val wiseSaying = WiseSaying(1, "나의 죽음을 적들에게 알리지 말라.", "충무공 이순신")
        wiseSayingRepository.save(wiseSaying)
        
        val filePath = File("db/homework2/wiseSaying")
            .listFiles()
            ?.find { it.name == "${wiseSaying.id}.json" }
        
        assertThat(filePath).isNotNull()
    }
    
    @Test
    fun `findById`() {
        val wiseSaying = WiseSaying(1, "나의 죽음을 적들에게 알리지 말라.", "충무공 이순신")
        wiseSayingRepository.save(wiseSaying)
        
        val foundWiseSaying = wiseSayingRepository.findById(wiseSaying.id)
        
        assertThat(foundWiseSaying).isEqualTo(wiseSaying)
    }
    
    @Test
    fun `saveLastId, loadLastId`() {
        wiseSayingRepository.saveLastId(10)
        
        assertThat(wiseSayingRepository.getLastId()).isEqualTo(10)
    }
    
    @Test
    fun `delete`() {
        val wiseSaying = WiseSaying(1, "나의 죽음을 적들에게 알리지 말라.", "충무공 이순신")
        wiseSayingRepository.save(wiseSaying)
        
        wiseSayingRepository.deleteById(wiseSaying.id)
        
        assertThat(wiseSayingRepository.findById(wiseSaying.id)).isNull()
    }
    
    @Test
    fun `findAll`() {
        val wiseSaying1 = WiseSaying(1, "나의 죽음을 적들에게 알리지 말라.", "충무공 이순신")
        val wiseSaying2 = WiseSaying(2, "나를 파괴할 수 있는 사람이 없다.", "바토르")
        
        wiseSayingRepository.save(wiseSaying1)
        wiseSayingRepository.save(wiseSaying2)
        
        val foundWiseSayings = wiseSayingRepository.findAll()
        
        assertThat(foundWiseSayings).containsExactly(wiseSaying1, wiseSaying2)
    }
}
