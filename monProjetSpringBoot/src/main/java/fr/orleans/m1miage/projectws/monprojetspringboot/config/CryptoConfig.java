package fr.orleans.m1miage.projectws.monprojetspringboot.config;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.JWK;
import com.nimbusds.jose.jwk.OctetSequenceKey;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.crypto.spec.SecretKeySpec;
import java.security.Key;
@Configuration
public class CryptoConfig {

    private static final String SECRET_KEY = "MySuperSecretKeyForJWTsguguofterdfyulioluktydfyiuofdtrsdfuliguydsrtfuftrsesj";

    @Bean
    public JWK getJWK() {
        // Ensure the key uses HMACSHA256 for symmetric encryption
        Key key = new SecretKeySpec(SECRET_KEY.getBytes(), "HMACSHA256");

        // Create an OctetSequenceKey (HMAC) for the secret key
        JWK jwk = new OctetSequenceKey.Builder(key.getEncoded())
                .algorithm(JWSAlgorithm.HS256)  // Ensure HS256 algorithm
                .build();
        return jwk;
    }
}
