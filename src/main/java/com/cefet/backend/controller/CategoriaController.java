package com.cefet.backend.controller;

import com.cefet.backend.dto.CategoriaRequestDTO;
import com.cefet.backend.dto.CategoriaResponseDTO;
import com.cefet.backend.dto.CompartilhamentoCategoriaDTO;
import com.cefet.backend.dto.CompartilhamentoPendenteDTO;
import com.cefet.backend.service.CategoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categorias")
@Tag(name = "Categoria")
@CrossOrigin(origins = "*")
public class CategoriaController {

    @Autowired private CategoriaService categoriaService;

    @PostMapping
    public ResponseEntity<CategoriaResponseDTO> criar(
            @Valid @RequestBody CategoriaRequestDTO dto,
            @RequestParam Long professorId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(categoriaService.inserir(dto, professorId));
    }

    @GetMapping
    public ResponseEntity<List<CategoriaResponseDTO>> listarAcessiveis(@RequestParam Long professorId) {
        return ResponseEntity.ok(categoriaService.listarAcessiveis(professorId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoriaResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(categoriaService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoriaResponseDTO> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody CategoriaRequestDTO dto,
            @RequestParam Long professorId) {
        return ResponseEntity.ok(categoriaService.atualizar(id, dto, professorId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id, @RequestParam Long professorId) {
        categoriaService.excluir(id, professorId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{categoriaId}/compartilhar/{professorAlvoId}")
    @Operation(summary = "Remover compartilhamento de categoria (aceito ou pendente)")
    public ResponseEntity<Void> descompartilhar(
            @PathVariable Long categoriaId,
            @PathVariable Long professorAlvoId,
            @RequestParam Long professorOrigemId) {
        categoriaService.descompartilhar(categoriaId, professorAlvoId, professorOrigemId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/compartilhar")
    @Operation(summary = "Convidar professor pelo código de compartilhamento")
    public ResponseEntity<Void> compartilhar(
            @PathVariable Long id,
            @RequestParam Long professorId,
            @RequestParam String codigoProfessor) {
        categoriaService.compartilharPorCodigo(id, professorId, codigoProfessor);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/compartilhamentos")
    @Operation(summary = "Listar todos os compartilhamentos (pendentes/aceitos/recusados) de uma categoria")
    public ResponseEntity<List<CompartilhamentoCategoriaDTO>> listarCompartilhamentos(
            @PathVariable Long id, @RequestParam Long professorId) {
        return ResponseEntity.ok(categoriaService.listarCompartilhamentos(id, professorId));
    }

    @GetMapping("/compartilhamentos-pendentes")
    public ResponseEntity<List<CompartilhamentoPendenteDTO>> pendentes(@RequestParam Long professorId) {
        return ResponseEntity.ok(categoriaService.listarPendentes(professorId));
    }

    @PostMapping("/compartilhamentos/{id}/aceitar")
    public ResponseEntity<Void> aceitar(@PathVariable Long id, @RequestParam Long professorId) {
        categoriaService.aceitar(id, professorId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/compartilhamentos/{id}/recusar")
    public ResponseEntity<Void> recusar(@PathVariable Long id, @RequestParam Long professorId) {
        categoriaService.recusar(id, professorId);
        return ResponseEntity.ok().build();
    }
}
