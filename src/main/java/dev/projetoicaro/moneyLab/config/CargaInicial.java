package dev.projetoicaro.moneyLab.config;

import dev.projetoicaro.moneyLab.model.Categoria;
import dev.projetoicaro.moneyLab.model.TipoCategoria;
import dev.projetoicaro.moneyLab.repository.CategoriaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

// Roda quando a aplicação sobe: cria as categorias padrão se o banco estiver vazio
@Component
public class CargaInicial implements CommandLineRunner {

    private final CategoriaRepository categoriaRepository;

    public CargaInicial(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @Override
    public void run(String... args) {
        if (categoriaRepository.count() > 0) {
            return;
        }
        List<String> receitas = List.of("Salário", "Freelance", "Vendas", "Bônus", "Outras receitas");
        List<String> despesas = List.of("Alimentação", "Moradia", "Transporte", "Lazer", "Saúde", "Educação", "Outras despesas");
        receitas.forEach(nome -> categoriaRepository.save(new Categoria(null, nome, TipoCategoria.RECEITA)));
        despesas.forEach(nome -> categoriaRepository.save(new Categoria(null, nome, TipoCategoria.DESPESA)));
    }
}
