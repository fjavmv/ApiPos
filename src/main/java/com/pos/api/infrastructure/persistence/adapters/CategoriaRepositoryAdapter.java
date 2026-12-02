package com.pos.api.infrastructure.persistence.adapters;

import com.pos.api.domain.exception.CategoriaNoEncontradaException;
import com.pos.api.domain.model.Categoria;
import com.pos.api.domain.model.Pagina;
import com.pos.api.domain.port.ICategoriaRepositoryPort;
import com.pos.api.infrastructure.persistence.entity.CategoriaEntity;
import com.pos.api.infrastructure.persistence.irepository.ICategoriaJpaRepository;
import com.pos.api.infrastructure.persistence.mappers.CategoriaMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Adaptador de persistencia que implementa el puerto de dominio de categorías.
 */
@Component
public class CategoriaRepositoryAdapter implements ICategoriaRepositoryPort {

    private final ICategoriaJpaRepository repository;
    private final CategoriaMapper categoriaMapper;

    public CategoriaRepositoryAdapter(ICategoriaJpaRepository repository, CategoriaMapper categoriaMapper) {
        this.repository = repository;
        this.categoriaMapper = categoriaMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Pagina<Categoria> buscar(String filtro, boolean incluirInactivos, int pagina, int tamano) {
        Pageable pageable = PageRequest.of(pagina, tamano, Sort.by(Sort.Direction.ASC, "nombre"));
        Page<CategoriaEntity> page = repository.buscar(
                filtro == null ? "" : filtro,
                incluirInactivos,
                pageable);
        List<Categoria> contenido = page.getContent().stream()
                .map(categoriaMapper::toDomain)
                .toList();
        return new Pagina<>(
                contenido,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    @Override
    @Transactional
    public Categoria save(Categoria categoria) {
        CategoriaEntity guardada = repository.saveAndFlush(categoriaMapper.toEntity(categoria));
        return categoriaMapper.toDomain(guardada);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Categoria> findById(UUID categoriaId) {
        return repository.findById(categoriaId)
                .map(categoriaMapper::toDomain);
    }

    @Override
    @Transactional
    public void eliminar(UUID categoriaId) {
        CategoriaEntity categoria = repository.findById(categoriaId)
                .orElseThrow(() -> new CategoriaNoEncontradaException(categoriaId));
        categoria.setEstaActivo(false);
        repository.save(categoria);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(UUID categoriaId) {
        return repository.existsById(categoriaId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByNombre(String nombre) {
        return repository.existsByNombre(nombre);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByNombreAndCategoriaIdNot(String nombre, UUID categoriaId) {
        return repository.existsByNombreAndCategoriaIdNot(nombre, categoriaId);
    }
}
