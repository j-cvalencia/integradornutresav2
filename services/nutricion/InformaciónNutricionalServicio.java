package com.sazon.nutricion.services;

// ACORDAR CON JOSÉ BOTERO: nombre y paquete de su clase y su repositorio
import com.sazon.nutricion.models.Alérgeno;
import com.sazon.nutricion.models.InformaciónNutricional;
// ACORDAR CON JOSÉ BOTERO: nombre y paquete de su repositorio
import com.sazon.nutricion.repositories.IAlérgenoRepositorio;
import com.sazon.nutricion.repositories.IInformaciónNutricionalRepositorio;
import com.sazon.nutricion.validations.InformaciónNutricionalValidacion;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class InformaciónNutricionalServicio {

    @Autowired
    private IInformaciónNutricionalRepositorio repositorio;

    @Autowired
    private InformaciónNutricionalValidacion validacion;

    @Autowired
    // ACORDAR CON JOSÉ BOTERO: nombre de su repositorio
    private IAlérgenoRepositorio alérgenoRepositorio;

    public InformaciónNutricional guardar(UUID idAlérgeno, InformaciónNutricional datos) {
        validacion.validarCalorías(datos.getCalorías());
        validacion.validarSodioMg(datos.getSodioMg());
        validacion.validarProductoSinTabla(datos.getIdProducto(), idAlérgeno);

        // ACORDAR CON JOSÉ BOTERO: nombre de la clase Alérgeno
        Alérgeno alérgeno = null;
        if (idAlérgeno != null) {
            alérgeno = alérgenoRepositorio.findById(idAlérgeno).get();
        }

        datos.setId(null);
        datos.setAlérgeno(alérgeno);
        return repositorio.save(datos);
    }

    public InformaciónNutricional buscarPorId(UUID id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No existe información nutricional con id " + id));
    }

    public List<InformaciónNutricional> buscarTodos() {
        return repositorio.findAll();
    }

    public InformaciónNutricional modificar(UUID id, InformaciónNutricional datos) {
        InformaciónNutricional existente = buscarPorId(id);

        validacion.validarCalorías(datos.getCalorías());
        validacion.validarSodioMg(datos.getSodioMg());

        existente.setCalorías(datos.getCalorías());
        existente.setProteínasG(datos.getProteínasG());
        existente.setCarbohidratosG(datos.getCarbohidratosG());
        existente.setGrasasG(datos.getGrasasG());
        existente.setSodioMg(datos.getSodioMg());

        return repositorio.save(existente);
    }

    public boolean eliminar(UUID id) {
        InformaciónNutricional existente = buscarPorId(id);
        repositorio.delete(existente);
        return true;
    }

    public Optional<InformaciónNutricional> buscarPorIdProducto(UUID idProducto) {
        return repositorio.findByIdProducto(idProducto);
    }

    public List<InformaciónNutricional> buscarPorCaloríasLessThanEqual(Double calorías) {
        return repositorio.findByCaloríasLessThanEqual(calorías);
    }

    public List<InformaciónNutricional> buscarPorProteínasGGreaterThanEqual(Double gramos) {
        return repositorio.findByProteínasGGreaterThanEqual(gramos);
    }
}