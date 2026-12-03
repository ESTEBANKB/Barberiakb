package com.barberia.service;

import com.barberia.entity.Menu;
import com.barberia.repository.MenuRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class MenuService {

    private final MenuRepository menuRepository;

    public MenuService(MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
    }

    public List<Menu> listarVisiblesPorRol(String codigoRol) {
        if (codigoRol == null || codigoRol.isBlank()) {
            return List.of();
        }
        return menuRepository.findVisiblesByRolCodigo(codigoRol);
    }
}
