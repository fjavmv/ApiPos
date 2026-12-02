package com.pos.api.infrastructure.persistence.adapters;

import com.pos.api.domain.exception.ProveedorNoEncontradoException;
import com.pos.api.domain.model.Pagina;
import com.pos.api.domain.model.Proveedor;
import com.pos.api.domain.port.IProveedorRepositoryPort;
import com.pos.api.infrastructure.persistence.entity.ProveedorEntity;
import com.pos.api.infrastructure.persistence.irepository.IProveedorJpaRepository;
import com.pos.api.infrastructure.persistence.mappers.ProveedorMapper;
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
 * Adaptador de persistencia que implementa el puerto de dominio de proveedores.
 */
@Component
public class ProveedorRepositoryAdapter implements IProveedorRepositoryPort {

    private final IProveedorJpaRepository repository;
    private final ProveedorMapper proveedorMapper;

    public ProveedorRepositoryAdapter(IProveedorJpaRepository repository, ProveedorMapper proveedorMapper) {
        this.repository = repository;
        this.proveedorMapper = proveedorMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Pagina<Proveedor> buscar(String filtro, boolean incluirInactivos, int pagina, int tamano) {
        Pageable pageable = PageRequest.of(pagina, tamano, Sort.by(Sort.Direction.ASC, "nombre"));
        Page<ProveedorEntity> page = repository.buscar(
                filtro == null ? "" : filtro,
                incluirInactivos,
                pageable);
        List<Proveedor> contenido = page.getContent().stream()
                .map(proveedorMapper::toDomain)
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
    public Proveedor save(Proveedor proveedor) {
        ProveedorEntity guardado = repository.saveAndFlush(proveedorMapper.toEntity(proveedor));
        return proveedorMapper.toDomain(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Proveedor> findById(UUID proveedorId) {
        return repository.findById(proveedorId)
                .map(proveedorMapper::toDomain);
    }

    @Override
    @Transactional
    public void eliminar(UUID proveedorId) {
        ProveedorEntity proveedor = repository.findById(proveedorId)
                .orElseThrow(() -> new ProveedorNoEncontradoException(proveedorId));
        proveedor.setEstaActivo(false);
        repository.save(proveedor);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(UUID proveedorId) {
        return repository.existsById(proveedorId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByDocumentoFiscal(String documentoFiscal) {
        return repository.existsByDocumentoFiscal(documentoFiscal);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByDocumentoFiscalAndProveedorIdNot(String documentoFiscal, UUID proveedorId) {
        return repository.existsByDocumentoFiscalAndProveedorIdNot(documentoFiscal, proveedorId);
    }
}
