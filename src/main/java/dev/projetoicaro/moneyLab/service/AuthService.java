package dev.projetoicaro.moneyLab.service;

import dev.projetoicaro.moneyLab.dto.CadastroRequest;
import dev.projetoicaro.moneyLab.dto.LoginRequest;
import dev.projetoicaro.moneyLab.dto.LoginResponse;
import dev.projetoicaro.moneyLab.dto.UsuarioResponse;
import dev.projetoicaro.moneyLab.exception.ConflitoException;
import dev.projetoicaro.moneyLab.exception.CredenciaisInvalidasException;
import dev.projetoicaro.moneyLab.model.Usuario;
import dev.projetoicaro.moneyLab.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;

    @Value("${moneylab.jwt.horas}")
    private long horasDoToken;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtEncoder jwtEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
    }

    //cadastro: salva a senha com BCrypt, nunca em texto puro
    public Usuario cadastrar(CadastroRequest dados) {
        String email = dados.email().trim();
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflitoException("Já existe um usuário com este e-mail.");
        }
        Usuario usuario = new Usuario(dados.nome().trim(), email, passwordEncoder.encode(dados.senha()));
        return usuarioRepository.save(usuario);
    }

    //login: confere a senha e devolve o token
    public LoginResponse login(LoginRequest dados) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(dados.email().trim())
                .orElseThrow(() -> new CredenciaisInvalidasException("E-mail ou senha inválidos."));
        if (!passwordEncoder.matches(dados.senha(), usuario.getSenhaHash())) {
            throw new CredenciaisInvalidasException("E-mail ou senha inválidos.");
        }
        return new LoginResponse(gerarToken(usuario), "Bearer", UsuarioResponse.from(usuario));
    }

    // o "subject" do token é o id do usuário
    private String gerarToken(Usuario usuario) {
        Instant agora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("moneylab")
                .subject(usuario.getId().toString())
                .issuedAt(agora)
                .expiresAt(agora.plus(horasDoToken, ChronoUnit.HOURS))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
