package com.cefet.backend.service;

import com.cefet.backend.dto.AutenticacaoRequestDTO;
import com.cefet.backend.dto.AutenticacaoResponseDTO;
import com.cefet.backend.entity.Professor;
import com.cefet.backend.entity.Usuario;
import com.cefet.backend.exception.BusinessException;
import com.cefet.backend.repository.ProfessorRepository;
import com.cefet.backend.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AutenticacaoService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ProfessorRepository professorRepository;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Transactional
    public AutenticacaoResponseDTO autenticar(AutenticacaoRequestDTO dto) {
        Usuario usuario = usuarioRepository.findByEmail(dto.getEmail());
        if (usuario == null || !encoder.matches(dto.getSenha(), usuario.getSenha())) {
            throw new BusinessException("Login e/ou senha inválidos.");
        }

        if (Boolean.FALSE.equals(usuario.getEmailVerificado())) {
            throw new BusinessException("Confirme seu e-mail antes de entrar. Refaça o cadastro com este e-mail para receber um novo código.");
        }

        Professor professor = professorRepository.findByUsuario(usuario)
                .orElseThrow(() -> new BusinessException("Professor não encontrado para este usuário."));

        AutenticacaoResponseDTO response = new AutenticacaoResponseDTO(usuario);
        response.setProfessorId(professor.getId());
        response.setProfessorNome(professor.getNome());
        response.setFoto(professor.getFoto());
        return response;
    }
}