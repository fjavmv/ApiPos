package com.pos.api.infrastructure.persistence.adapters;

import com.pos.api.domain.exception.RolNoEncontradoException;
import com.pos.api.domain.model.Pagina;
import com.pos.api.domain.model.Rol;
import com.pos.api.domain.port.IRolRepositoryPort;
import com.pos.api.infrastructure.persistence.entity.RolEntity;
import com.pos.api.infrastructure.persistence.irepository.IRolJpaRepository;
import com.pos.api.infrastructure.persistence.mappers.RolMapper;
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
 * Adaptador de persistencia que implementa el puerto de dominio de roles.
 */
@Component
public class RolRepositoryAdapter implements IRolRepositoryPort {

    private final IRolJpaRepository repository;
    private final RolMapper rolMapper;

    public RolRepositoryAdapter(IRolJpaRepository repository, RolMapper rolMapper) {
        this.repository = repository;
        this.rolMapper = rolMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Pagina<Rol> buscar(String filtro, boolean incluirInactivos, int pagina, int tamano) {
        Pageable pageable = PageRequest.of(pagina, tamano, Sort.by(Sort.Direction.ASC, "nombre"));
        Page<RolEntity> page = repository.buscar(
                filtro == null ? "" : filtro,
                incluirInactivos,
                pageable);
        List<Rol> contenido = page.getContent().stream()
                .map(rolMapper::toDomain)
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
    public Rol save(Rol rol) {
        RolEntity guardado = repository.saveAndFlush(rolMapper.toEntity(rol));
        return rolMapper.toDomain(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Rol> findById(UUID rolId) {
        return repository.findById(rolId).map(rolMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Rol> findByNombre(String nombre) {
        return repository.findByNombreIgnoreCase(nombre).map(rolMapper::toDomain);
    }

    @Override
    @Transactional
    public void eliminar(UUID rolId) {
        RolEntity rol = repository.findById(rolId)
                .orElseThrow(() -> new RolNoEncontradoException(rolId));
        rol.setEstaActivo(false);
        repository.save(rol);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(UUID rolId) {
        return repository.existsById(rolId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByNombre(String nombre) {
        return repository.existsByNombreIgnoreCase(nombre);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByNombreAndRolIdNot(String nombre, UUID rolId) {
        return repository.existsByNombreIgnoreCaseAndRolIdNot(nombre, rolId);
    }
}
