package com.pos.api.infrastructure.persistence.adapters;

import com.pos.api.domain.exception.ClienteNoEncontradoException;
import com.pos.api.domain.model.Cliente;
import com.pos.api.domain.model.Pagina;
import com.pos.api.domain.port.IClienteRepositoryPort;
import com.pos.api.infrastructure.persistence.entity.ClienteEntity;
import com.pos.api.infrastructure.persistence.irepository.IClienteJpaRepository;
import com.pos.api.infrastructure.persistence.mappers.ClienteMapper;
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
 * Adaptador de persistencia que implementa el puerto de dominio de clientes.
 */
@Component
public class ClienteRepositoryAdapter implements IClienteRepositoryPort {

    private final IClienteJpaRepository repository;
    private final ClienteMapper clienteMapper;

    public ClienteRepositoryAdapter(IClienteJpaRepository repository, ClienteMapper clienteMapper) {
        this.repository = repository;
        this.clienteMapper = clienteMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Pagina<Cliente> buscar(String filtro, boolean incluirInactivos, int pagina, int tamano) {
        Pageable pageable = PageRequest.of(pagina, tamano, Sort.by(Sort.Direction.ASC, "nombre"));
        Page<ClienteEntity> page = repository.buscar(
                filtro == null ? "" : filtro,
                incluirInactivos,
                pageable);
        List<Cliente> contenido = page.getContent().stream()
                .map(clienteMapper::toDomain)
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
    public Cliente save(Cliente cliente) {
        ClienteEntity guardado = repository.saveAndFlush(clienteMapper.toEntity(cliente));
        return clienteMapper.toDomain(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Cliente> findById(UUID clienteId) {
        return repository.findById(clienteId).map(clienteMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Cliente> findByDocumento(String documento) {
        return repository.findByDocumento(documento).map(clienteMapper::toDomain);
    }

    @Override
    @Transactional
    public void eliminar(UUID clienteId) {
        ClienteEntity cliente = repository.findById(clienteId)
                .orElseThrow(() -> new ClienteNoEncontradoException(clienteId));
        cliente.setEstaActivo(false);
        repository.save(cliente);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByDocumento(String documento) {
        return repository.existsByDocumento(documento);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByDocumentoAndClienteIdNot(String documento, UUID clienteId) {
        return repository.existsByDocumentoAndClienteIdNot(documento, clienteId);
    }
}
