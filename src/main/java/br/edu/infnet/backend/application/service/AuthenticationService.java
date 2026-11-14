package br.edu.infnet.backend.application.service;

import java.util.HashSet;
import java.util.Set;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import br.edu.infnet.backend.application.dto.login.LoginRequest;
import br.edu.infnet.backend.application.dto.login.LoginResponse;
import br.edu.infnet.backend.application.dto.usuario.RegisterUsuarioRequest;
import br.edu.infnet.backend.application.dto.usuario.RegisterUsuarioResponse;
import br.edu.infnet.backend.config.TokenService;
import br.edu.infnet.backend.domain.entity.Grupo;
import br.edu.infnet.backend.domain.entity.Usuario;
import br.edu.infnet.backend.domain.enums.NomeGrupo;
import br.edu.infnet.backend.domain.exception.RecursoNaoEncontradoException;
import br.edu.infnet.backend.domain.exception.UsuarioJaCadastradoException;
import br.edu.infnet.backend.domain.repository.GrupoRepository;
import br.edu.infnet.backend.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthenticationService {
  private final TokenService tokenService;
  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final AuthenticationManager authenticationManager;
  private final GrupoRepository grupoRepository;

  public LoginResponse login(LoginRequest request) {
    UsernamePasswordAuthenticationToken userAndPass = new UsernamePasswordAuthenticationToken(request.getEmail(),
        request.getSenha());
    Authentication authenticate = authenticationManager.authenticate(userAndPass);
    Usuario user = (Usuario) authenticate.getPrincipal();
    String token = tokenService.generateToken(user);
    return new LoginResponse(token);
  }

  public RegisterUsuarioResponse register(RegisterUsuarioRequest request) {
    if (userRepository.existsByEmail(request.getEmail())) {
      throw new UsuarioJaCadastradoException();
    }
    Grupo leitor = grupoRepository.findByNomeGrupo(NomeGrupo.LEITOR)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Grupo leitor não cadastrado"));
    Usuario usuario = Usuario
        .builder()
        .nome(request.getNome())
        .email(request.getEmail())
        .matricula(request.getMatricula())
        .password(passwordEncoder.encode(request.getPassword()))
        .tipoUsuario(request.getTipoUsuario())
        .grupos(new HashSet<>(Set.of(leitor)))
        .build();
    try {
      userRepository.saveAndFlush(usuario);
    } catch (DataIntegrityViolationException exception) {
      // A restrição do banco também protege cadastros simultâneos do mesmo e-mail.
      if (userRepository.existsByEmail(request.getEmail())) {
        throw new UsuarioJaCadastradoException();
      }
      throw exception;
    }
    RegisterUsuarioResponse response = new RegisterUsuarioResponse();
    response.setNome(usuario.getNome());
    response.setEmail(usuario.getEmail());
    return response;
  }
}
