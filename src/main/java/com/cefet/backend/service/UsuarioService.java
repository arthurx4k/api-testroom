package com.cefet.backend.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cefet.backend.dto.UsuarioRequestDTO;
import com.cefet.backend.dto.UsuarioResponseDTO;
import com.cefet.backend.dto.VerificarEmailRequestDTO;
import com.cefet.backend.entity.CargoUsuario;
import com.cefet.backend.entity.Professor;
import com.cefet.backend.entity.Usuario;
import com.cefet.backend.exception.BusinessException;
import com.cefet.backend.repository.ProfessorRepository;
import com.cefet.backend.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private static final int MAX_TENTATIVAS = 5;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ProfessorRepository professorRepository;

    @Autowired
    private EmailService emailService;

    @Value("${app.email.codigo-expiracao-minutos:15}")
    private int minutosExpiracao;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final SecureRandom random = new SecureRandom();

    @Transactional
    public UsuarioResponseDTO criar(UsuarioRequestDTO dto) {
        Usuario usuario = usuarioRepository.findByEmail(dto.getEmail());
        boolean novo = usuario == null;

        if (novo) {
            usuario = new Usuario();
            usuario.setEmail(dto.getEmail());
            usuario.setCargo(CargoUsuario.PROFESSOR);
            usuario.setEmailVerificado(false);
        } else if (!aguardandoConfirmacao(usuario)) {
            throw new BusinessException("E-mail já cadastrado.");
        }

        usuario.setSenha(encoder.encode(dto.getSenha()));
        usuario = usuarioRepository.save(usuario);

        if (novo) {
            Professor professor = new Professor();
            professor.setUsuario(usuario);
            professor.setNome(usuario.getEmail());
            professorRepository.save(professor);
        }

        enviarNovoCodigo(usuario);
        return new UsuarioResponseDTO(usuario);
    }

    @Transactional(noRollbackFor = BusinessException.class)
    public void verificarEmail(VerificarEmailRequestDTO dto) {
        Usuario usuario = usuarioRepository.findByEmail(dto.getEmail());
        if (usuario == null) {
            throw new BusinessException("Código inválido.");
        }
        if (!aguardandoConfirmacao(usuario)) {
            throw new BusinessException("Este e-mail já está confirmado. Faça login.");
        }
        if (usuario.getCodigoVerificacao() == null || usuario.getCodigoVerificacaoExpiracao() == null
                || LocalDateTime.now().isAfter(usuario.getCodigoVerificacaoExpiracao())) {
            throw new BusinessException("Código expirado. Refaça o cadastro para receber um novo código.");
        }

        int tentativas = usuario.getTentativasVerificacao() == null ? 0 : usuario.getTentativasVerificacao();
        if (tentativas >= MAX_TENTATIVAS) {
            throw new BusinessException("Muitas tentativas. Refaça o cadastro para receber um novo código.");
        }

        if (!encoder.matches(dto.getCodigo().trim(), usuario.getCodigoVerificacao())) {
            usuario.setTentativasVerificacao(tentativas + 1);
            usuarioRepository.save(usuario);
            throw new BusinessException("Código inválido.");
        }

        usuario.setEmailVerificado(true);
        usuario.setCodigoVerificacao(null);
        usuario.setCodigoVerificacaoExpiracao(null);
        usuario.setTentativasVerificacao(0);
        usuarioRepository.save(usuario);
    }

    private boolean aguardandoConfirmacao(Usuario usuario) {
        return Boolean.FALSE.equals(usuario.getEmailVerificado());
    }

    private void enviarNovoCodigo(Usuario usuario) {
        String codigo = String.format("%06d", random.nextInt(1_000_000));
        usuario.setCodigoVerificacao(encoder.encode(codigo));
        usuario.setCodigoVerificacaoExpiracao(LocalDateTime.now().plusMinutes(minutosExpiracao));
        usuario.setTentativasVerificacao(0);
        usuarioRepository.save(usuario);
        emailService.enviarCodigoVerificacao(usuario.getEmail(), codigo, minutosExpiracao);
    }
}