package com.ufg.lab4.controller;

import com.ufg.lab4.model.Vehiculo;
import com.ufg.lab4.repository.VehiculoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/vehiculos")
public class VehiculoController {

    @Autowired
    private VehiculoRepository vehiculoRepository;

    @GetMapping
    public List<Vehiculo> listarTodos() {
        return vehiculoRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Vehiculo> obtenerPorId(@PathVariable Integer id) {
        return vehiculoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Vehiculo crear(@RequestBody Vehiculo vehiculo) {
        return vehiculoRepository.save(vehiculo);
    }

    @PostMapping(value = "/con-foto", consumes = "multipart/form-data")
    public Vehiculo crearConFoto(
            @RequestParam("placa") String placa,
            @RequestParam("marca") String marca,
            @RequestParam("modelo") String modelo,
            @RequestParam("anio") Integer anio,
            @RequestParam("kilometraje") Double kilometraje,
            @RequestParam("estado") String estado,
            @RequestParam(value = "foto", required = false) MultipartFile foto) throws Exception {

        Vehiculo v = new Vehiculo();
        v.setPlaca(placa);
        v.setMarca(marca);
        v.setModelo(modelo);
        v.setAnio(anio);
        v.setKilometraje(BigDecimal.valueOf(kilometraje));
        v.setEstado(estado);

        if (foto != null && !foto.isEmpty()) {
            Path directorio = Paths.get("uploads");
            if (!Files.exists(directorio)) {
                Files.createDirectories(directorio);
            }
            String nombreArchivo = UUID.randomUUID() + "_" + foto.getOriginalFilename();
            Files.copy(foto.getInputStream(), directorio.resolve(nombreArchivo), StandardCopyOption.REPLACE_EXISTING);
            v.setImagenUrl("/uploads/" + nombreArchivo);
        }

        return vehiculoRepository.save(v);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Vehiculo> actualizar(@PathVariable Integer id, @RequestBody Vehiculo detalles) {
        return vehiculoRepository.findById(id).map(vehiculo -> {
            vehiculo.setPlaca(detalles.getPlaca());
            vehiculo.setMarca(detalles.getMarca());
            vehiculo.setModelo(detalles.getModelo());
            vehiculo.setAnio(detalles.getAnio());
            vehiculo.setKilometraje(detalles.getKilometraje());
            vehiculo.setEstado(detalles.getEstado());
            return ResponseEntity.ok(vehiculoRepository.save(vehiculo));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        if (!vehiculoRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        vehiculoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}