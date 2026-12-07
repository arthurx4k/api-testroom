package com.cefet.backend.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.cefet.backend.entity.Professor;
import com.cefet.backend.entity.Usuario;
import com.cefet.backend.repository.ProfessorRepository;
import com.cefet.backend.repository.UsuarioRepository;
import com.cefet.backend.util.CodigoCompartilhamento;

@Component
public class MigracaoInicial implements ApplicationRunner {

    @Autowired
    private ProfessorRepository professorRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public void run(ApplicationArguments args) {
        for (Professor p : professorRepository.findAll()) {
            if (p.getCodigoCompartilhamento() == null) {
                p.setCodigoCompartilhamento(CodigoCompartilhamento.gerar());
                professorRepository.save(p);
            }
        }
        for (Usuario u : usuarioRepository.findAll()) {
            if (u.getEmailVerificado() == null) {
                u.setEmailVerificado(true);
                usuarioRepository.save(u);
            }
        }
    }
}
