package com.pos.api.infrastructure.persistence.adapters;

import com.pos.api.domain.exception.UsuarioNoEncontradoException;
import com.pos.api.domain.model.Pagina;
import com.pos.api.domain.model.Usuario;
import com.pos.api.domain.port.IUsuarioRepositoryPort;
import com.pos.api.infrastructure.persistence.entity.UsuarioEntity;
import com.pos.api.infrastructure.persistence.irepository.IUsuarioJpaRepository;
import com.pos.api.infrastructure.persistence.mappers.UsuarioMapper;
import jakarta.persistence.EntityManager;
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
 * Adaptador de persistencia que implementa el puerto de dominio de usuarios.
 */
@Component
public class UsuarioRepositoryAdapter implements IUsuarioRepositoryPort {

    private final IUsuarioJpaRepository repository;
    private final UsuarioMapper usuarioMapper;
    private final EntityManager entityManager;

    public UsuarioRepositoryAdapter(IUsuarioJpaRepository repository,
                                    UsuarioMapper usuarioMapper,
                                    EntityManager entityManager) {
        this.repository = repository;
        this.usuarioMapper = usuarioMapper;
        this.entityManager = entityManager;
    }

    @Override
    @Transactional(readOnly = true)
    public Pagina<Usuario> buscar(String filtro, boolean incluirInactivos, int pagina, int tamano) {
        Pageable pageable = PageRequest.of(pagina, tamano, Sort.by(Sort.Direction.ASC, "nombre"));
        Page<UsuarioEntity> page = repository.buscar(
                filtro == null ? "" : filtro,
                incluirInactivos,
                pageable);
        List<Usuario> contenido = page.getContent().stream()
                .map(usuarioMapper::toDomain)
                .toList();
        return new Pagina<>(
                contenido,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    /**
     * Guarda el usuario y lo relee para devolver el rol cargado.
     * El contexto se limpia antes de releer para que el {@code @EntityGraph} traiga el nombre del rol.
     */
    @Override
    @Transactional
    public Usuario save(Usuario usuario) {
        UsuarioEntity guardado = repository.saveAndFlush(usuarioMapper.toEntity(usuario));
        entityManager.clear();
        return repository.findByUsuarioId(guardado.getUsuarioId())
                .map(usuarioMapper::toDomain)
                .orElseGet(() -> usuarioMapper.toDomain(guardado));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Usuario> findById(UUID usuarioId) {
        return repository.findByUsuarioId(usuarioId).map(usuarioMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Usuario> findByEmail(String email) {
        return repository.findByEmail(email).map(usuarioMapper::toDomain);
    }

    @Override
    @Transactional
    public void eliminar(UUID usuarioId) {
        UsuarioEntity usuario = repository.findById(usuarioId)
                .orElseThrow(() -> new UsuarioNoEncontradoException(usuarioId));
        usuario.setEstaActivo(false);
        repository.save(usuario);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return repository.existsByEmail(email);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmailAndUsuarioIdNot(String email, UUID usuarioId) {
        return repository.existsByEmailAndUsuarioIdNot(email, usuarioId);
    }
}
