package com.alura.forumhub.controller;
import com.alura.forumhub.domain.*;
import com.alura.forumhub.domain.curso.CursoRepository;
import com.alura.forumhub.domain.topico.*;
import com.alura.forumhub.domain.usuario.Usuario;
import com.alura.forumhub.domain.usuario.UsuarioRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;


@RestController
@RequestMapping("/topicos")
public class TopicosController {
    @Autowired
    private TopicoRepository topicoRepository;
    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private CursoRepository cursoRepository;

    @PostMapping
    @Transactional
    public ResponseEntity<DadosDetalheTopico> cadastrar(@RequestBody @Valid @NotNull DadosCadastroTopico dados, @AuthenticationPrincipal
    Usuario usuarioLogado, UriComponentsBuilder uriBuilder){
        var curso = cursoRepository.findByNome(dados.nomeCurso());
        var topico = new Topico(dados, usuarioLogado, curso);

        topicoRepository.save(topico);

        var uri = uriBuilder.path("/topicos/{id}").buildAndExpand(topico.getId()).toUri();
        return ResponseEntity.created(uri).body(new DadosDetalheTopico(topico));
    }

    @GetMapping
    public ResponseEntity<Page<DadosListagemTopicos>> listarTopicos(@PageableDefault(size = 12, sort = {"dataPostagem"})Pageable paginacao){
        var page = topicoRepository.findAll(paginacao).map(DadosListagemTopicos::new);
        return ResponseEntity.ok(page);
    }

    @GetMapping("/{id}")
    @Transactional
    public ResponseEntity<DadosTopicoAtualizado> atualizar(@PathVariable Long id, @RequestBody @Valid DadosAtualizacaoTopico dados){
        var topicoOptional = topicoRepository.findById(id);
        if (topicoOptional.isPresent()){
            var topico = topicoOptional.get();
            topico.atualizarDados(dados);
            return ResponseEntity.ok(new DadosTopicoAtualizado(topico));
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<DadosDetalheTopico> detalhar(@PathVariable Long id){
        var topico = topicoRepository.getReferenceById(id);
        return ResponseEntity.ok(new DadosDetalheTopico(topico));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> deletar(@PathVariable Long id){
        var topicoOptional = topicoRepository.findById(id);
        if (topicoOptional.isPresent()){
            topicoRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
