package com.barberia.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping({"/", "/index"})
    public String home() {
        return "forward:/index.html";
    }

    @GetMapping("/acceso-denegado.html")
    public String accesoDenegado() {
        return "acceso-denegado";
    }

    @GetMapping("/login")
    public String login() {
        return "forward:/inicio_seccion.html";
    }

    @GetMapping("/registro")
    public String registro() {
        return "forward:/registro.html";
    }
}

