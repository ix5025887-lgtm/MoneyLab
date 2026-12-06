package dev.projetoicaro.moneyLab.controller;

import dev.projetoicaro.moneyLab.model.Usuario;
import dev.projetoicaro.moneyLab.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/usuario")
public class UsuarioController {
    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public List<Usuario> getAll(){return usuarioService.getAll();}

    @PostMapping
    public Usuario create(@RequestBody Usuario usuario){return usuarioService.save(usuario); }


}
