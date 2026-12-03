package com.barberia.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;

    @Value("${app.upload.dir:./uploads/perfiles}")
    private String uploadDir;

    @Value("${app.upload.productos.dir:./uploads/productos}")
    private String uploadProductosDir;

    @Value("${app.upload.comprobantes.dir:./uploads/comprobantes}")
    private String uploadComprobantesDir;

    @Value("${app.upload.pagos.dir:./uploads/pagos}")
    private String uploadPagosDir;

    public WebConfig(AuthInterceptor authInterceptor) {
        this.authInterceptor = authInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/",
                        "/index",
                        "/index.html",
                        "/login",
                        "/registro",
                        "/inicio_seccion.html",
                        "/registro.html",
                        "/recuperar-password",
                        "/recuperar-password.html",
                        "/buzon-recuperacion",
                        "/buzon-recuperacion.html",
                        "/restablecer-password",
                        "/restablecer-password.html",
                        "/cortes.html",
                        "/catalogo",
                        "/catalogo.html",
                        "/carrito",
                        "/carrito.html",
                        "/pedidos-cajero",
                        "/pedidos-cajero.html",
                        "/pedidos/**",
                        "/acceso-denegado.html",
                        "/css/**",
                        "/imagenes/**",
                        "/uploads/**",
                        "/error",
                        "/favicon.ico"
                );
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path perfilFolder = Paths.get(uploadDir).toAbsolutePath().normalize();
        String perfilLocation = toResourceLocation(perfilFolder);
        registry.addResourceHandler("/imagenes/perfiles/**")
                .addResourceLocations(perfilLocation);

        Path productosFolder = Paths.get(uploadProductosDir).toAbsolutePath().normalize();
        String productosLocation = toResourceLocation(productosFolder);
        registry.addResourceHandler("/uploads/productos/**")
                .addResourceLocations(productosLocation);

        Path comprobantesFolder = Paths.get(uploadComprobantesDir).toAbsolutePath().normalize();
        String comprobantesLocation = toResourceLocation(comprobantesFolder);
        registry.addResourceHandler("/uploads/comprobantes/**")
                .addResourceLocations(comprobantesLocation);

        Path pagosFolder = Paths.get(uploadPagosDir).toAbsolutePath().normalize();
        String pagosLocation = toResourceLocation(pagosFolder);
        registry.addResourceHandler("/uploads/pagos/**")
                .addResourceLocations(pagosLocation);
    }

    private String toResourceLocation(Path folder) {
        String ubicacion = folder.toUri().toString();
        if (!ubicacion.endsWith("/")) {
            ubicacion = ubicacion + "/";
        }
        return ubicacion;
    }
}
