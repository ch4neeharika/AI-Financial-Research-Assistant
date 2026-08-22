package com.aifinancial.research.security.jwt;

import static org.assertj.core.api.Assertions.assertThat;

import com.aifinancial.research.config.AppProperties;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(testProperties(3_600_000));
    }

    @Test
    void generateAndExtractSubject() {
        String userId = UUID.randomUUID().toString();

        String token = jwtService.generateToken(userId);

        assertThat(token).isNotBlank();
        assertThat(jwtService.isValid(token)).isTrue();
        assertThat(jwtService.extractSubject(token)).isEqualTo(userId);
    }

    @Test
    void isValid_rejectsTamperedToken() {
        String token = jwtService.generateToken(UUID.randomUUID().toString());
        String other = jwtService.generateToken(UUID.randomUUID().toString());
        String[] first = token.split("\\.");
        String[] second = other.split("\\.");
        String swappedSignature = first[0] + "." + first[1] + "." + second[2];

        assertThat(jwtService.isValid(swappedSignature)).isFalse();
        assertThat(jwtService.isValid("not-a-jwt")).isFalse();
    }

    @Test
    void isValid_rejectsExpiredToken() {
        JwtService shortLived = new JwtService(testProperties(-1_000));
        String token = shortLived.generateToken(UUID.randomUUID().toString());

        assertThat(shortLived.isValid(token)).isFalse();
    }

    private static AppProperties testProperties(long expirationMs) {
        return new AppProperties(
                new AppProperties.Security("test-secret-key-which-is-at-least-256-bits-long-for-hs256", expirationMs),
                new AppProperties.Storage("./uploads"),
                new AppProperties.Cors("http://localhost:5173"),
                new AppProperties.Market(
                        "https://query1.finance.yahoo.com",
                        "https://query2.finance.yahoo.com",
                        "test-agent",
                        1000,
                        2000
                )
        );
    }
}
