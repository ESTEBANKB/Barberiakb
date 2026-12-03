package com.barberia.service;

import com.barberia.entity.Permiso;
import com.barberia.entity.Rol;
import com.barberia.repository.PermisoRepository;
import com.barberia.repository.RolPermisoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class PermisoService {

    public static final String GESTIONAR_SERVICIOS = "GESTIONAR_SERVICIOS";
    public static final String GESTIONAR_PRODUCTOS = "GESTIONAR_PRODUCTOS";
    public static final String GESTIONAR_USUARIOS = "GESTIONAR_USUARIOS";
    public static final String VER_REPORTES = "VER_REPORTES";

    private final RolPermisoRepository rolPermisoRepository;
    private final PermisoRepository permisoRepository;

    public PermisoService(RolPermisoRepository rolPermisoRepository, PermisoRepository permisoRepository) {
        this.rolPermisoRepository = rolPermisoRepository;
        this.permisoRepository = permisoRepository;
    }

    public List<Permiso> obtenerTodos() {
        return permisoRepository.findAll();
    }

    public Set<String> codigosPorRol(Rol rol) {
        if (rol == null || rol.getIdRol() == null) {
            return Collections.emptySet();
        }
        return rolPermisoRepository.findCodigosByRolId(rol.getIdRol());
    }

    public Set<String> codigosPorCodigoRol(String codigoRol) {
        if (codigoRol == null || codigoRol.isBlank()) {
            return Collections.emptySet();
        }
        return rolPermisoRepository.findCodigosByRolCodigo(codigoRol);
    }

    public boolean rolTienePermiso(Rol rol, String codigoPermiso) {
        if (rol == null || rol.getIdRol() == null || codigoPermiso == null) {
            return false;
        }
        if ("ADMIN".equalsIgnoreCase(rol.getCodigo())) {
            return true;
        }
        return rolPermisoRepository.existsByRol_IdRolAndPermiso_Codigo(rol.getIdRol(), codigoPermiso);
    }

    public boolean tiene(Set<String> codigos, String codigoPermiso) {
        return codigos != null && codigoPermiso != null && codigos.contains(codigoPermiso);
    }
}
