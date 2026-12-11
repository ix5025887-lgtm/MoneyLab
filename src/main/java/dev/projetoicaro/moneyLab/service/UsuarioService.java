package dev.projetoicaro.moneyLab.service;

import dev.projetoicaro.moneyLab.dto.PerfilRequest;
import dev.projetoicaro.moneyLab.exception.NaoEncontradoException;
import dev.projetoicaro.moneyLab.model.Usuario;
import dev.projetoicaro.moneyLab.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    //buscar pelo id (o id vem do token)
    public Usuario buscar(Long id) {
        return usuarioRepository.findById(id).orElseThrow(() -> new NaoEncontradoException("Usuário não encontrado."));
    }

    //atualizar nome e meta de renda
    @Transactional
    public Usuario atualizarPerfil(Long id, PerfilRequest dados) {
        Usuario usuario = buscar(id);
        usuario.setNome(dados.nome().trim());
        usuario.setRendaMensalBase(dados.metaRendaMensal());
        return usuarioRepository.save(usuario);
    }
}
