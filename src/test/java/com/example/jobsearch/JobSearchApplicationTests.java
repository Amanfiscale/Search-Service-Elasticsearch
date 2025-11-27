package com.example.jobsearch;

import com.example.jobsearch.integration.TestcontainersConfig;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(TestcontainersConfig.class)
class JobSearchApplicationTests {

    @Test
    void contextLoads() {
    }
}
