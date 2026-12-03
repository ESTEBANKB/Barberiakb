package com.barberia.service;

import com.barberia.entity.ConfiguracionPago;
import com.barberia.repository.ConfiguracionPagoRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Objects;

@Service
@Transactional
public class ConfiguracionPagoService {

    private final ConfiguracionPagoRepository configuracionPagoRepository;

    @Value("${app.upload.pagos.dir:./uploads/pagos}")
    private String uploadPagosDir;

    public ConfiguracionPagoService(ConfiguracionPagoRepository configuracionPagoRepository) {
        this.configuracionPagoRepository = configuracionPagoRepository;
    }

    @Transactional(readOnly = true)
    public ConfiguracionPago obtener() {
        return configuracionPagoRepository.findTopByOrderByIdConfiguracionAsc()
                .orElseGet(this::crearDefaultNoPersistido);
    }

    public ConfiguracionPago guardar(String numeroCuenta, MultipartFile qr) {
        String cuentaNormalizada = numeroCuenta == null ? "" : numeroCuenta.trim();
        if (cuentaNormalizada.isBlank()) {
            throw new IllegalArgumentException("Debes indicar el número de cuenta para transferencias");
        }

        ConfiguracionPago configuracion = configuracionPagoRepository.findTopByOrderByIdConfiguracionAsc()
                .orElseGet(ConfiguracionPago::new);
        configuracion.setNumeroCuenta(cuentaNormalizada);

        String qrUrl = guardarQr(qr);
        if (qrUrl != null) {
            configuracion.setQrUrl(qrUrl);
        }
        return configuracionPagoRepository.save(configuracion);
    }

    private ConfiguracionPago crearDefaultNoPersistido() {
        ConfiguracionPago configuracion = new ConfiguracionPago();
        configuracion.setNumeroCuenta("");
        return configuracion;
    }

    private String guardarQr(MultipartFile qr) {
        if (qr == null || qr.isEmpty()) {
            return null;
        }
        try {
            String nombreArchivo = System.currentTimeMillis() + "-" + StringUtils.cleanPath(Objects.requireNonNull(qr.getOriginalFilename()));
            Path directorio = Paths.get(uploadPagosDir).toAbsolutePath().normalize();
            Files.createDirectories(directorio);
            Path destino = directorio.resolve(nombreArchivo).normalize();
            Files.copy(qr.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/pagos/" + nombreArchivo;
        } catch (IOException e) {
            throw new IllegalArgumentException("No se pudo guardar el QR de pago", e);
        }
    }
}
