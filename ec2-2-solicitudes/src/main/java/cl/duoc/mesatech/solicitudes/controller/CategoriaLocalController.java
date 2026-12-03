package cl.duoc.mesatech.solicitudes.controller;

import cl.duoc.mesatech.solicitudes.model.CategoriaLocal;
import cl.duoc.mesatech.solicitudes.service.CategoriaLocalService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Categorias que ya llegaron por RabbitMQ a este servicio. */
@RestController
@RequestMapping("/categorias-locales")
public class CategoriaLocalController {

    private final CategoriaLocalService service;

    public CategoriaLocalController(CategoriaLocalService service) {
        this.service = service;
    }

    @GetMapping
    public List<CategoriaLocal> listar() {
        return service.listar();
    }
}
