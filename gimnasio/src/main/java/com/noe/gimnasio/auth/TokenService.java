package com.noe.gimnasio.auth;

import java.time.Duration;
import java.time.Instant;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

@Service
public class TokenService {
    private final JwtEncoder encoder;

    public TokenService(JwtEncoder encoder) {
        this.encoder = encoder;
    }

    public String crear(Persona persona, String cargo) {
        Instant ahora = Instant.now();
        JwtClaimsSet.Builder datos = JwtClaimsSet.builder()
                .subject(persona.idPersona.toString())
                .issuedAt(ahora)
                .expiresAt(ahora.plus(Duration.ofHours(8)))
                .claim("rol", persona.rol);
        if (cargo != null) {
            datos.claim("cargo", cargo);
        }
        JwsHeader cabecera = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(cabecera, datos.build())).getTokenValue();
    }
}
