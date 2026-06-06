package org.example.beggarfeedback.openai

import org.springframework.beans.factory.annotation.Value
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient

private const val SYSTEM_PROMPT = """사용자의 소비 행위(예: "아이스크림 구매")를 더 멋지거나 추상적이고 상징적인 표현으로 변환하는 역할을 수행하시오.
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
출력: 새벽 감성의 산뜻한 일상 각성의식
입력: 콘서트 티켓 결제
출력: 집단적 에너지 해방의 의례
입력: 새 신발 구매
출력: 발 건강을 위한 일상 보행 환경 개선 투자
(실제 생성 시, 입력이 더 길거나 특정 소비 맥락이 복합적일 수 있으며, 그에 맞춰 창의적으로 명사형으로 변환하시오.)
※ 중요:
Reasoning(내부 사고과정)은 최종 답변에 포함하지 않고, 오직 변환된 명사/명사구/명사절만 출력하시오.
답변은 반드시 1단어~1문장, 명사형으로 작성하시오.
중요 목표 및 출력 기준 반복 안내:
모든 입력에 대해 반드시 창의적 변환을 명사 형태(단어/명사구/명사절)로, 한 단어~한 문장의 답변만 제공하시오. 결론(응답)은 reasoning(사고과정) 이후, 마지막에만 출력하시오."""

@Service
class OpenAiService(
    @Value("\${openai.api.key}") private val apiKey: String,
    @Value("\${openai.api.url}") private val apiUrl: String,
    @Value("\${openai.model}") private val model: String,
) {
    private val restClient = RestClient.create()

    fun transform(userInput: String): String {
        val request = OpenAiRequest(
            model = model,
            input = listOf(
                InputMessage(
                    role = "developer",
                    content = listOf(ContentPart(type = "input_text", text = SYSTEM_PROMPT)),
                ),
                InputMessage(
                    role = "user",
                    content = listOf(ContentPart(type = "input_text", text = "콜라 구매")),
                ),
                InputMessage(
                    id = "msg_058bf79a3c5291ba006a24866ae548819abe34adac3f557d84",
                    role = "assistant",
                    content = listOf(ContentPart(type = "output_text", text = "일상 속 탄산적 해방감의 미세한 축제")),
                ),
                InputMessage(
                    role = "user",
                    content = listOf(ContentPart(type = "input_text", text = userInput)),
                ),
            ),
        )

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
