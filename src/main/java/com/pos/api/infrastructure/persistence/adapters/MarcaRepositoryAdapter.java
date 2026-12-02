package com.pos.api.infrastructure.persistence.adapters;

import com.pos.api.domain.exception.MarcaNoEncontradaException;
import com.pos.api.domain.model.Marca;
import com.pos.api.domain.model.Pagina;
import com.pos.api.domain.port.IMarcaRepositoryPort;
import com.pos.api.infrastructure.persistence.entity.MarcaEntity;
import com.pos.api.infrastructure.persistence.irepository.IMarcaJpaRepository;
import com.pos.api.infrastructure.persistence.mappers.MarcaMapper;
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
 * Adaptador de persistencia que implementa el puerto de dominio de marcas.
 */
@Component
public class MarcaRepositoryAdapter implements IMarcaRepositoryPort {

    private final IMarcaJpaRepository repository;
    private final MarcaMapper marcaMapper;

    public MarcaRepositoryAdapter(IMarcaJpaRepository repository, MarcaMapper marcaMapper) {
        this.repository = repository;
        this.marcaMapper = marcaMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Pagina<Marca> buscar(String filtro, boolean incluirInactivos, int pagina, int tamano) {
        Pageable pageable = PageRequest.of(pagina, tamano, Sort.by(Sort.Direction.ASC, "nombre"));
        Page<MarcaEntity> page = repository.buscar(
                filtro == null ? "" : filtro,
                incluirInactivos,
                pageable);
        List<Marca> contenido = page.getContent().stream()
                .map(marcaMapper::toDomain)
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
    public Marca save(Marca marca) {
        MarcaEntity guardada = repository.saveAndFlush(marcaMapper.toEntity(marca));
        return marcaMapper.toDomain(guardada);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Marca> findById(UUID marcaId) {
        return repository.findById(marcaId)
                .map(marcaMapper::toDomain);
    }

    @Override
    @Transactional
    public void eliminar(UUID marcaId) {
        MarcaEntity marca = repository.findById(marcaId)
                .orElseThrow(() -> new MarcaNoEncontradaException(marcaId));
        marca.setEstaActivo(false);
        repository.save(marca);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(UUID marcaId) {
        return repository.existsById(marcaId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByNombre(String nombre) {
        return repository.existsByNombre(nombre);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByNombreAndMarcaIdNot(String nombre, UUID marcaId) {
        return repository.existsByNombreAndMarcaIdNot(nombre, marcaId);
    }
}
