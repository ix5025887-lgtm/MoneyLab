package dev.projetoicaro.moneyLab.service;

import dev.projetoicaro.moneyLab.dto.CategoriaRequest;
import dev.projetoicaro.moneyLab.exception.CampoInvalidoException;
import dev.projetoicaro.moneyLab.model.Categoria;
import dev.projetoicaro.moneyLab.model.TipoCategoria;
import dev.projetoicaro.moneyLab.repository.CategoriaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final UsuarioService usuarioService;

    public CategoriaService(CategoriaRepository categoriaRepository, UsuarioService usuarioService) {
        this.categoriaRepository = categoriaRepository;
        this.usuarioService = usuarioService;
    }

    //lista: padrão + do usuário (tipo opcional)
    public List<Categoria> listar(Long usuarioId, TipoCategoria tipo) {return categoriaRepository.buscarVisiveis(usuarioId, tipo);}

    //adicionar uma categoria do usuário
    public Categoria criar(Long usuarioId, CategoriaRequest dados) {
        return categoriaRepository.save(new Categoria(usuarioService.buscar(usuarioId), dados.nome().trim(), dados.tipo()));
    }

    //confere se a categoria pode ser usada no lançamento (padrão ou do usuário, e do tipo certo)
    public Categoria buscarParaLancamento(Long id, Long usuarioId, TipoCategoria tipo) {
        Categoria categoria = categoriaRepository.buscarVisivel(id, usuarioId)
                .orElseThrow(() -> new CampoInvalidoException("categoriaId", "Categoria inválida."));
        if (categoria.getTipo() != tipo) {
            throw new CampoInvalidoException("categoriaId", "Categoria inválida.");
        }
        return categoria;
    }
}
