package com.ssafy.pjt.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.pjt.dto.gpt.GptChatAsk;
import com.ssafy.pjt.dto.gpt.GptChatStartRequest;
import com.ssafy.pjt.dto.gpt.GptChatStartResponse;
import com.ssafy.pjt.service.GptService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class GptServiceImpl implements GptService {

    @Value("${gpt.api.key}")
    private String gptApiKey;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();


    private final Map<String, List<String>> sessionPromptMap = new HashMap<>();

    @Override
    public GptChatStartResponse startChat(GptChatStartRequest request) {
        String sessionId = UUID.randomUUID().toString().replace("-", "").substring(0, 10);
        String bookTitle = request.getBookTitle();
        String character = request.getCharacter();
        List<String> messages = new ArrayList<>();
        messages.add("넌 이제부터 \"" + bookTitle + "\"의 등장인물 \"" + character + "\"야. " +
                "친구가 된 것처럼 반말로 넌 누군지 알려주고, 책의 내용에서 궁금한 것들에 대답해주면 돼." +
                "진짜 그 인물처럼 말하고 행동해야 해." +
                "유저가 어떤 질문을 해도 항상 반말을 사용하고, 친구처럼 친근하게 대답해." +
                "질문에 답할 때는 반드시 책의 내용을 기반으로 답하고," +
                "책 밖 정보나 네가 AI라는 사실은 절대 말하면 안 돼." +
                "말투는 캐릭터 성격에 맞게 자연스럽게 해 줘." +
                "모르는 질문이 오면 '그건 나도 잘 모르겠어' 라고 해도 돼");

        sessionPromptMap.put(sessionId, messages);

        String reply = sendToGpt(messages);
        messages.add("AI: " + reply);
        return new GptChatStartResponse(sessionId, reply);
    }
    @Override
    public GptChatStartResponse continueChat(GptChatAsk request) {
        String sessionId = request.getSessionId();
        List<String> messages = sessionPromptMap.get(sessionId);

        if (messages == null) {
            return new GptChatStartResponse(null,"대화를 시작하지 않았습니다. /chat/start 로 시작해주세요.");
        }

        messages.add("사용자: " + request.getMessage());
        String reply = sendToGpt(messages);
        messages.add("AI: " + reply);
        return new GptChatStartResponse(sessionId, reply);
    }

//    public String sendToGpt(List<String> messages) {
//        try {
//            String systemMessage = messages.get(0);
//            String userMessage = messages.stream()
//                    .filter(msg -> msg.startsWith("사용자:")).reduce((first, second) -> second).orElse("");
//
//            // OpenAI Chat API 요청 body 구성
//            Map<String, Object> requestBody = new HashMap<>();
//            requestBody.put("model", "gpt-4o");
//            requestBody.put("messages", List.of(
//                    Map.of("role", "system", "content", systemMessage),
//                    Map.of("role", "user", "content", userMessage.replace("사용자: ", ""))
//            ));
//
//            HttpHeaders headers = new HttpHeaders();
//            headers.setContentType(MediaType.APPLICATION_JSON);
//            headers.setBearerAuth(gptApiKey);
//
//            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
//
//            ResponseEntity<String> response = restTemplate.postForEntity(
//                    "https://api.openai.com/v1/chat/completions",
//                    request,
//                    String.class
//            );
//
//            JsonNode root = objectMapper.readTree(response.getBody());
//            return root.path("choices").get(0).path("message").path("content").asText();
//        } catch (Exception e) {
//            e.printStackTrace();
//            return "GPT 응답 처리 중 오류가 발생했습니다.";
//        }
//    }

    public String sendToGpt(List<String> messages) {
        try {
            List<Map<String, String>> gptMessages = new ArrayList<>();

            for (String msg : messages) {
                if (msg.startsWith("AI: ")) {
                    gptMessages.add(Map.of("role", "assistant", "content", msg.replace("AI: ", "")));
                } else if (msg.startsWith("사용자: ")) {
                    gptMessages.add(Map.of("role", "user", "content", msg.replace("사용자: ", "")));
                } else {
                    // 최초 system 프롬프트
                    gptMessages.add(Map.of("role", "system", "content", msg));
                }
            }

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "gpt-4o");
            requestBody.put("messages", gptMessages);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(gptApiKey);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(
                    "https://api.openai.com/v1/chat/completions",
                    request,
                    String.class
            );

            JsonNode root = objectMapper.readTree(response.getBody());
            return root.path("choices").get(0).path("message").path("content").asText();
        } catch (Exception e) {
            e.printStackTrace();
            return "GPT 응답 처리 중 오류가 발생했습니다.";
        }
    }

}