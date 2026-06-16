package com.minimarket.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class InputSanitizerTest {

    private InputSanitizer inputSanitizer;

    @BeforeEach
    void setUp() {
        inputSanitizer = new InputSanitizer();
    }

    @Test
    void sanitize_removesScriptTag() {
        String dirty = "Bueno <script>alert('xss')</script> bueno";
        String clean = inputSanitizer.sanitize(dirty);

        assertThat(clean).doesNotContain("<script>", "alert");
        assertThat(clean).contains("Bueno", "bueno");
    }

    @Test
    void sanitize_null_retornaNull() {
        assertThat(inputSanitizer.sanitize(null)).isNull();
    }

    @Test
    void sanitizeStrict_removesAllHtml() {
        String dirty = "<b>negrita</b> texto";
        String clean = inputSanitizer.sanitizeStrict(dirty);

        assertThat(clean).doesNotContain("<b>");
        assertThat(clean).contains("negrita", "texto");
    }

    @Test
    void sanitizeStrict_null_retornaNull() {
        assertThat(inputSanitizer.sanitizeStrict(null)).isNull();
    }
}
