
package com.feelit.global.response;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ApiResponseTest {

    private final JsonMapper mapper = JsonMapper.builder().build();

    @Test
    @DisplayName("데이터가 포함된 성공 응답")
    void successWithData() throws Exception {
        var response = ApiResponse.success(
                "COMMON_200",
                "조회에 성공했습니다.",
                Map.of("id", 1));

        assertJson("""
                {
                    "success": true,
                    "code": "COMMON_200",
                    "message": "조회에 성공했습니다.",
                    "data": {
                        "id": 1
                    }
                }
                """, response);
    }

    @Test
    @DisplayName("빈 목록 성공 응답")
    void successWithEmptyList() throws Exception {
        var response = ApiResponse.success(
                "COMMON_200",
                "조회에 성공했습니다.",
                List.of());

        assertJson("""
                {
                    "success": true,
                    "code": "COMMON_200",
                    "message": "조회에 성공했습니다.",
                    "data": []
                }
                """, response);
    }

    @Test
    @DisplayName("데이터가 없는 성공 응답")
    void successWithoutData() throws Exception {
        var response = ApiResponse.success(
                "COMMON_200",
                "삭제에 성공했습니다.");

        assertJson("""
                {
                    "success": true,
                    "code": "COMMON_200",
                    "message": "삭제에 성공했습니다.",
                    "data": null
                }
                """, response);
    }

    @Test
    @DisplayName("실패 응답")
    void failureResponse() throws Exception {
        var response = ApiResponse.failure(
                "COMMON_404",
                "대상을 찾을 수 없습니다.");

        assertJson("""
                {
                    "success": false,
                    "code": "COMMON_404",
                    "message": "대상을 찾을 수 없습니다.",
                    "data": null
                }
                """, response);
    }

    private void assertJson(
            String expected, ApiResponse<?> response) throws Exception {
        assertEquals(
                mapper.readTree(expected),
                mapper.readTree(mapper.writeValueAsString(response)));
    }
}