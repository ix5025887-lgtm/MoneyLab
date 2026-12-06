package dev.projetoicaro.moneyLab.service;
import dev.projetoicaro.moneyLab.model.Usuario;
import dev.projetoicaro.moneyLab.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService  {


    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository ) {
        this.usuarioRepository = usuarioRepository;
    }

    //lista de usuarios
    public List<Usuario> getAll(){return usuarioRepository.findAll();}

    //adicionar
    public Usuario save(Usuario usuario){return usuarioRepository.save(usuario);}

    //deletar
    public void delete(Long id){usuarioRepository.deleteById(id);}
}

