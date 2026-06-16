package com.minimarket.service.impl;

import com.minimarket.entity.Inventario;
import com.minimarket.repository.InventarioRepository;
import com.minimarket.service.InventarioService;
import com.minimarket.util.InputSanitizer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InventarioServiceImpl implements InventarioService {

    @Autowired
    private InventarioRepository inventarioRepository;

    @Autowired
    private InputSanitizer inputSanitizer;

    @Override
    public List<Inventario> findAll() {
        return inventarioRepository.findAll().stream().peek(this::sanitizeForOutput).toList();
    }

    @Override
    public Inventario findById(Long id) {
        return inventarioRepository.findById(id)
                .map(inventario -> {
                    sanitizeForOutput(inventario);
                    return inventario;
                })
                .orElse(null);
    }

    @Override
    public Inventario save(Inventario inventario) {
        sanitizeForInput(inventario);
        Inventario saved = inventarioRepository.save(inventario);
        sanitizeForOutput(saved);
        return saved;
    }

    @Override
    public void deleteById(Long id) {
        inventarioRepository.deleteById(id);
    }

    @Override
    public List<Inventario> findByProductoId(Long productoId) {
        return inventarioRepository.findByProductoId(productoId).stream()
                .peek(this::sanitizeForOutput)
                .toList();
    }

    private void sanitizeForInput(Inventario inventario) {
        if (inventario.getTipoMovimiento() != null) {
            inventario.setTipoMovimiento(inputSanitizer.sanitize(inventario.getTipoMovimiento()));
        }
    }

    private void sanitizeForOutput(Inventario inventario) {
        sanitizeForInput(inventario);
    }
}
