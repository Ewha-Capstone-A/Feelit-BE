
package com.feelit.global.exception;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class GlobalExceptionHandlerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new TestController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("사용자 정의 404 예외 처리")
    void handleNotFound() throws Exception {
        assertError(
                mockMvc.perform(get("/test/errors/not-found")),
                404,
                "COMMON_404",
                "대상을 찾을 수 없습니다.");
    }

    @Test
    @DisplayName("사용자 정의 409 예외 처리")
    void handleConflict() throws Exception {
        assertError(
                mockMvc.perform(get("/test/errors/conflict")),
                409,
                "COMMON_409",
                "요청이 충돌했습니다.");
    }

    @Test
    @DisplayName("입력값 검증 실패 처리")
    void handleValidationError() throws Exception {
        assertError(
                mockMvc.perform(post("/test/errors/validation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": ""}
                                """)),
                400,
                "COMMON_400",
                "요청이 올바르지 않습니다.");
    }

    @Test
    @DisplayName("잘못된 JSON 요청 처리")
    void handleInvalidJson() throws Exception {
        assertError(
                mockMvc.perform(post("/test/errors/validation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{")),
                400,
                "COMMON_400",
                "요청이 올바르지 않습니다.");
    }

    @Test
    @DisplayName("지원하지 않는 HTTP 메서드 처리")
    void handleMethodNotAllowed() throws Exception {
        ResultActions result = mockMvc.perform(
                get("/test/errors/validation"));

        assertError(
                result,
                405,
                "COMMON_405",
                "지원하지 않는 HTTP 메서드입니다.");

        result.andExpect(
                header().string("Allow", containsString("POST")));
    }

    @Test
    @DisplayName("지원하지 않는 미디어 형식 처리")
    void handleUnsupportedMediaType() throws Exception {
        assertError(
                mockMvc.perform(post("/test/errors/validation")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("invalid request")),
                415,
                "COMMON_415",
                "지원하지 않는 미디어 형식입니다.");
    }

    @Test
    @DisplayName("예상하지 못한 서버 오류 처리")
    void handleUnexpectedError() throws Exception {
        assertError(
                mockMvc.perform(get("/test/errors/unexpected")),
                500,
                "COMMON_500",
                "서버 오류가 발생했습니다.");
    }

    @Test
    @DisplayName("정의되지 않은 HTTP 에러 코드 처리")
    void handleUnregisteredErrorCode() throws Exception {
        assertError(
                mockMvc.perform(get("/test/errors/unregistered")),
                418,
                "COMMON_418",
                "요청을 처리할 수 없습니다.");
    }

    private void assertError(
            ResultActions result,
            int expectedStatus,
            String expectedCode,
            String expectedMessage) throws Exception {
        result
                .andExpect(status().is(expectedStatus))
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value(expectedCode))
                .andExpect(jsonPath("$.message").value(expectedMessage))
                .andExpect(jsonPath("$.data").hasJsonPath())
                .andExpect(jsonPath("$.data").value(nullValue()));
    }

    @RestController
    @RequestMapping("/test/errors")
    static class TestController {

        @GetMapping("/not-found")
        public void notFound() {
            throw new CustomException(
                    CommonErrorCode.NOT_FOUND);
        }

        @GetMapping("/conflict")
        public void conflict() {
            throw new CustomException(
                    CommonErrorCode.CONFLICT);
        }

        @PostMapping("/validation")
        public void validation(
                @Valid @RequestBody TestRequest request) {
        }

        @GetMapping("/unexpected")
        public void unexpected() {
            throw new IllegalStateException(
                    "Internal error details");
        }

        @GetMapping("/unregistered")
        public void unregistered() {
            throw new ResponseStatusException(
                    HttpStatusCode.valueOf(418));
        }
    }

    public record TestRequest(
            @NotBlank String name) {
    }
}