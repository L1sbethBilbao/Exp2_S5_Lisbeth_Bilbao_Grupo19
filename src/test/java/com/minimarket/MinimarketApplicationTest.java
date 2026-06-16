package com.minimarket;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.context.SpringBootTest;

import static org.mockito.Mockito.mockStatic;

@SpringBootTest
class MinimarketApplicationTest {

    @Test
    void contextLoads() {
    }

    @Test
    void main_iniciaAplicacionSpringBoot() {
        try (MockedStatic<SpringApplication> springApplication = mockStatic(SpringApplication.class)) {
            MinimarketApplication.main(new String[]{});

            springApplication.verify(() -> SpringApplication.run(MinimarketApplication.class, new String[]{}));
        }
    }
}
