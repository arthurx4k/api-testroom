package com.cefet.backend.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Service;

import com.cefet.backend.entity.Professor;
import com.cefet.backend.repository.ProfessorRepository;
import com.cefet.backend.util.CodigoCompartilhamento;

/**
 * Gera um código de 6 dígitos que ainda não existe no banco (com 6 dígitos
 * pode haver repetição, por isso confere antes de usar).
 * Ao iniciar o backend, também preenche o código dos professores que ainda não têm.
 */
@Service
public class CodigoCompartilhamentoService implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(CodigoCompartilhamentoService.class);

    @Autowired
    private ProfessorRepository professorRepository;

    public String gerarUnico() {
        for (int i = 0; i < 100; i++) {
            String codigo = CodigoCompartilhamento.gerar();
            if (!professorRepository.existsByCodigoCompartilhamento(codigo)) {
                return codigo;
            }
        }
        throw new IllegalStateException("Não foi possível gerar um código de compartilhamento único.");
    }

    @Override
    public void run(ApplicationArguments args) {
        int preenchidos = 0;
        for (Professor p : professorRepository.findAll()) {
            if (p.getCodigoCompartilhamento() == null) {
                p.setCodigoCompartilhamento(gerarUnico());
                professorRepository.save(p);
                preenchidos++;
            }
        }
        if (preenchidos > 0) {
            log.info("Código de compartilhamento gerado para {} professor(es).", preenchidos);
        }
    }
}
