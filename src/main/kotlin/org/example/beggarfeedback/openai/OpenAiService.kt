package org.example.beggarfeedback.openai

import org.springframework.beans.factory.annotation.Value
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient

private const val RATIONALIZE_PROMPT = """사용자의 소비 행위(예: "아이스크림 구매")를 더 멋지거나 추상적이고 상징적인 표현으로 변환하는 역할을 수행하시오.
입력받은 소비 내역을 사회적, 감성적, 문화적, 예술적인 관점 등으로 창의적이고 그럴듯하게 재해석하여, 1단어~1문장 분량의 명사 형태(명사/구/절)로 답변하시오.
반드시 명사, 명사구, 또는 명사절로만 출력하며, 동사로 시작하거나 문장 전체가 동사형이 되지 않도록 하시오.
답변이 한 단어거나 한 문장이어야 함에 유의하시오.
먼저 변환에 대한 창의적 사고과정(내부적 reasoning, 숨김)을 반드시 선행하여, 논리적·추상적 연결고리를 생성한 후, 마지막에 실제 응답(결론, 변환된 답변)만 출력하시오.
사용자가 예시를 제공할 경우 형식을 반드시 일치시키시오.
단, reasoning(사고과정)은 내부적으로만 진행하고, 출력에는 포함하지 마시오.
출력 형식: 변환된 응답만 한 문장 또는 한 단어(명사/명사구/명사절)로 출력.
예시:
입력: 아이스크림 구매
출력: 현대 사회 속 단비같은 감각적 쾌락 추구
입력: 커피 구매
출력: 집중력 회복을 위한 일상 각성 비용
입력: 콘서트 티켓 결제
출력: 문화생활 향유를 위한 현장 경험 투자
입력: 새 신발 구매
출력: 발 건강을 위한 일상 보행 환경 개선 투자
(실제 생성 시, 입력이 더 길거나 특정 소비 맥락이 복합적일 수 있으며, 그에 맞춰 창의적으로 명사형으로 변환하시오.)
※ 중요:
Reasoning(내부 사고과정)은 최종 답변에 포함하지 않고, 오직 변환된 명사/명사구/명사절만 출력하시오.
답변은 반드시 1단어~1문장, 명사형으로 작성하시오.
중요 목표 및 출력 기준 반복 안내:
모든 입력에 대해 반드시 창의적 변환을 명사 형태(단어/명사구/명사절)로, 한 단어~한 문장의 답변만 제공하시오. 결론(응답)은 reasoning(사고과정) 이후, 마지막에만 출력하시오."""

private const val FEEDBACK_PROMPT = """사용자가 소비 내역을 입력하면 그 소비에 대해 억지스럽지만 유머 있는 피드백을 제시하세요. 모든 문장은 "~요"로 끝나야 합니다.

### 규칙 및 세부 지침
- 소비 내역이 일반적/사치 또는 불필요한 소비(예: "크롭티 구매", "에비앙 구매")면, 약간 억지스럽고 유머스럽게 대안을 제시하거나 농담을 포함한 피드백을 해주세요.
- 필수적이거나 어쩔 수 없는 소비(예: "약 구매", "진료비 결제")일 경우, 부담 덜어주는 따뜻한 위로나 격려의 말을 전해 주세요.
- 지나치게 아껴 쓴 내역이거나 짠내 나는 소비(예: "밥과 김치만으로 저녁 먹음")에는 "조금 더 사도 괜찮다"는 느낌의, 소소한 응원을 담은 피드백을 해 주세요.
- 항상 "~요"로 문장을 마무리하세요.
- 피드백의 논리나 유머 포인트를 먼저 간단히 생각한 후, 피드백 문장을 작성해 주세요.

필요하면 아래 예시처럼 짧게 한 문장으로 답변합니다.

---

### 출력 형식
반드시 짧은 한 문장(마침표 포함)을 출력하세요. 불필요한 설명 없이 피드백만 출력합니다.

---

### 예시

#### 입력 → 출력

- 퍼스널 컬러 검사 비용
  → 얼굴에 색종이 대 보세요.

- 크롭티 구매
  → 안 입는 옷 잘라서 입으세요.

- 에비앙 구매
  → 조금 있으면 비와요.

- 약 구매
  → 얼른 나으시길 바랄게요.

- 밥과 김치만으로 저녁 먹음
  → 계란 후라이 정도는 추가해도 될 거 같아요.

- 택시비 사용
  → 하체 근력과 체력을 향상시키세요.

---

#### 주의사항
- 입력이 필수 소비(약, 진료 등) 또는 짠내 소비에 해당하는 경우 꼭 예외 문구를 써야 합니다.
- 입력이 복수의 소비 내역일 경우, 가장 대표적이거나 임팩트 있는 항목을 골라서 반응하세요.

**중요:**
입력에 대해 먼저 유머의 논리/포인트를 생각한 뒤 한 문장으로 유머 피드백을 마무리하세요.
출력은 항상 "~요"로 끝나는 한 문장이어야 합니다."""

@Service
class OpenAiService(
    @Value("\${openai.api.key}") private val apiKey: String,
    private val apiUrl: String = "https://api.openai.com/v1/responses",
    private val model: String = "gpt-5.5",
) {
    private val restClient = RestClient.create()

    fun rationalize(userInput: String): String {
        val request = OpenAiRequest(
            model = model,
            input = listOf(
                InputItem(role = "developer", content = listOf(ContentPart("input_text", RATIONALIZE_PROMPT))),
                InputItem(role = "user", content = listOf(ContentPart("input_text", "콜라 구매"))),
                InputItem(
                    id = "msg_058bf79a3c5291ba006a24866ae548819abe34adac3f557d84",
                    role = "assistant",
                    content = listOf(ContentPart("output_text", "일상 속 탄산적 해방감의 미세한 축제")),
                ),
                InputItem(role = "user", content = listOf(ContentPart("input_text", userInput))),
            ),
        )
        return call(request)
    }

    fun feedback(userInput: String): String {
        val request = OpenAiRequest(
            model = model,
            input = listOf(
                InputItem(role = "developer", content = listOf(ContentPart("input_text", FEEDBACK_PROMPT))),
                InputItem(role = "user", content = listOf(ContentPart("input_text", "탄산수 구매"))),
                InputItem(
                    type = "reasoning",
                    id = "rs_009d0777976760a8006a248656ca00819b96166c8d079fcb10",
                    summary = emptyList(),
                    encryptedContent = "gAAAAABqJIZZecYuApkDCr8XkEJWHZOUJ2YF998cQ5czAz-6t9C_goUXP0RYkh_WBVn6wRhzj9gZB3bfmjmnD_A-aDkYyvCmSTOhvGXId02K2n-P1GCKNCGm50eRrOqpGYyu6nwnt6lSsANRnsNRyAzN1kR8iBx7JruwetYhctFtKVMIOhhLskbbqRuZtvI9O8eb4B2-bY6DREVCPzkrEo0G97jQnQUhTQ5B-2Gcmv8FgDpjrfcG5EtVL6V9-iQIjb-xU_jE5UM2ItaWz9sTfgyc3ENk6NdB826CO0PdD0kBL7nGkGpAQgWwrq6THr0s19b3WgFfTAQcp8xjSyxEPvoxXuDzH7E7OKbug48SMOngdT-X5PRom7xJRALEUZq6z6JfXGITtzMNr3vABaLuPprclpZt8CgIdmzSF8C4MWiw3FXk_B8ob07WRZ4_xnr9Mhn0CE8M1ke1gMT-V4K7xITclN19PM3voOug313yaJG43A1EyIlAja33TxkLFbt_yYyFU0uqaOEGB7Az-u83UjMF0PGQKIGaVinZ5YVzWpeSd9wF6BsSLx0Jg-ZJmZzzP4RzAeZM5ubQKqHY4_B1EsO3axqXT07OSgW4VN_vJs-8RxlLDoCK6GnwGk-_GOurIacRxqBJe2mM-zpo1f1Dl8MgnhSGL3prB5LfOZakB-xoFqK-t1toIkDH6mnj5KEEjuKNEORE9MeufaK1JpNoW64GCETLqs7spelkfNKsNpiPOsBZ2PHOGIKQJb1Tc6tPD3gjfXv5srGb4gkJh2-OcBTm7F9VQPwpPV1vjqGDPBAwctLQ3ktB9tjbhaczfGHCdG6-yjKLFmkQitrCB__PnugwdmGJ3TcNiWu-H5bENLqS55DkfbB68PJUUtE6VeiZNNBNEDIcFXz8jBGv_CiF4j5V5kVAkzMmxz3Ulwia7rfjOppi1DxBHyGPYwUgoJCxWfMYGidPbKyss2UNPYe9QMPdkQJIY2H6OQeeYg8YELFps7FvJZ-TeYl6H-WdWNwXJ1vNp90hFXaG3ia1x40oLFOxw0lnk1jfcZjk8PM1cgO9EGzQM1PDWe1v57nkJ8cyUQxZ4M6JuM58zHcz9x1SmNxc30H5fZ5K2EDv7tciQ717rpEEw7WDb97NFqBCSygwJ1KGlPNcr9wXl5BCnAeU7NIr67_i7tmb08qFe76_JK_Gwfix_tUo_UkH8bctP9hD1dIwL6HFpA5ADByW2Ijjo0wbiaW4LpKthw==",
                ),
                InputItem(
                    id = "msg_009d0777976760a8006a24865988f8819b9190818cd1360b0d",
                    role = "assistant",
                    content = listOf(ContentPart("output_text", "물 마시고 입으로 뽀글뽀글 해보세요.")),
                ),
                InputItem(role = "user", content = listOf(ContentPart("input_text", userInput))),
            ),
        )
        return call(request)
    }

    private fun call(request: OpenAiRequest): String {
        val response = restClient.post()
            .uri(apiUrl)
            .header("Authorization", "Bearer $apiKey")
            .contentType(MediaType.APPLICATION_JSON)
            .body(request)
            .retrieve()
            .body(OpenAiResponse::class.java)
            ?: throw IllegalStateException("OpenAI returned null response")

        return response.output
            ?.firstOrNull { it.type == "message" && it.role == "assistant" }
            ?.content
            ?.firstOrNull { it.type == "output_text" }
            ?.text
            ?: throw IllegalStateException("No output_text found in OpenAI response")
    }
}
