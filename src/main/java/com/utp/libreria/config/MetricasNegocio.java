package com.utp.libreria.config;

import com.utp.libreria.repository.ProductoRepository;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.stream.Stream;

/**
 * Métricas de negocio y operación expuestas vía Micrometer / Spring Boot Actuator.
 */
@Component
public class MetricasNegocio {

    private final ProductoRepository productos;

    public MetricasNegocio(ProductoRepository productos, MeterRegistry registry) {
        this.productos = productos;

        Gauge.builder("libreria.productos.stock_bajo", this, MetricasNegocio::contarStockBajo)
                .description("Cantidad de productos activos con stock menor o igual al mínimo")
                .register(registry);

        Gauge.builder("libreria.respaldo.antiguedad_horas", this, MetricasNegocio::antiguedadUltimoRespaldoHoras)
                .description("Antigüedad en horas del respaldo más reciente en ./respaldos (-1 si no existe)")
                .register(registry);
    }

    public double contarStockBajo() {
        return productos.bajoMinimo().size();
    }

    public double antiguedadUltimoRespaldoHoras() {
        Path dir = Paths.get(System.getenv().getOrDefault("RESPALDOS_DIR", "respaldos"));
        if (!Files.isDirectory(dir)) {
            return -1.0;
        }
        try (Stream<Path> archivos = Files.list(dir)) {
            return archivos
                    .filter(Files::isRegularFile)
                    .filter(p -> {
                        String nombre = p.getFileName().toString().toLowerCase();
                        return nombre.endsWith(".sql") || nombre.endsWith(".sql.gz") || nombre.endsWith(".zip");
                    })
                    .max(Comparator.comparingLong(p -> p.toFile().lastModified()))
                    .map(p -> {
                        long mod = p.toFile().lastModified();
                        return (double) Duration.between(Instant.ofEpochMilli(mod), Instant.now()).toHours();
                    })
                    .orElse(-1.0);
        } catch (IOException e) {
            return -1.0;
        }
    }
}
