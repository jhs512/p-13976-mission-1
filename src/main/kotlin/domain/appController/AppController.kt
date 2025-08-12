package appController;

import com.domain.Rq
import com.domain.wiseSaying.controller.WiseSayingController
import java.util.Scanner

class AppController {
    private val wiseSayingController = WiseSayingController()

    fun run() {
        Scanner(System.`in`).use { scanner ->
            while (true) {
                print("명령) ")
                val rq = Rq(scanner.nextLine().trim())
                when (rq.action) {
                    "종료" -> {
                        println("프로그램을 종료합니다.")
                        break
                    }
                    "등록" -> wiseSayingController.register(scanner);
                    "목록" -> wiseSayingController.getList(rq);
                    "삭제" -> wiseSayingController.delete(rq);
                    "수정" -> wiseSayingController.modify(rq, scanner)
                    "빌드" -> wiseSayingController.build();
                    else -> println("올바르지 않은 명령어입니다.")
                }
            }
        }
    }
}
