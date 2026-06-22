package com.minimarket.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.assertj.core.api.Assertions.assertThat;

class InputSanitizerTest {

    private InputSanitizer inputSanitizer;

    @BeforeEach
    void setUp() {
        inputSanitizer = new InputSanitizer();
    }

    @Test
    @DisplayName("GIVEN Default Context WHEN Sanitize THEN Removes Script Tag")
    void givenDefaultContext_whenSanitize_thenRemovesScriptTag() {
        String dirty = "Bueno <script>alert('xss')</script> bueno";
        String clean = inputSanitizer.sanitize(dirty);

        assertThat(clean).doesNotContain("<script>", "alert");
        assertThat(clean).contains("Bueno", "bueno");
    }

    @Test
    @DisplayName("GIVEN Null WHEN Sanitize THEN Retorna Null")
    void givenNull_whenSanitize_thenRetornaNull() {
        assertThat(inputSanitizer.sanitize(null)).isNull();
    }

    @Test
    @DisplayName("GIVEN Default Context WHEN Sanitize Strict THEN Removes All Html")
    void givenDefaultContext_whenSanitizeStrict_thenRemovesAllHtml() {
        String dirty = "<b>negrita</b> texto";
        String clean = inputSanitizer.sanitizeStrict(dirty);

        assertThat(clean).doesNotContain("<b>");
        assertThat(clean).contains("negrita", "texto");
    }

    @Test
    @DisplayName("GIVEN Null WHEN Sanitize Strict THEN Retorna Null")
    void givenNull_whenSanitizeStrict_thenRetornaNull() {
        assertThat(inputSanitizer.sanitizeStrict(null)).isNull();
    }
}
