package com.example.demo.controllers;

import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.example.demo.models.Persona;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
public class ControllerPersona {
    // Inyeccion de dependencias
    @Autowired
    private JpaRepository<Persona, Long> repo;

    // Endpoints
    @GetMapping()
    public String Index(){
        return "CONECTADO";
    }

    // GET: http://localhost:8080/api/personas
    @GetMapping("/personas")
    public ResponseEntity<?> getPersonas(){
        List<Persona> personas = repo.findAll();
        if (!personas.isEmpty()) {
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Personas encontradas");
            response.put("status", 200);
            response.put("data", personas);
            return new ResponseEntity<>(response, HttpStatus.OK);
        }else {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", 404);
            errorResponse.put("message", "No se encontraron personas");
            errorResponse.put("timestamp", LocalDateTime.now());
            return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
        }
    }

    // Manejando el caso de "No encontrado"
    @GetMapping("/personas/{id}")
    public ResponseEntity<?> getPersona(@PathVariable long id) {
        Optional<Persona> persona = repo.findById(id);
        if (persona.isPresent()) {
            Map<String, Object> response = new HashMap<>();
            response.put("status", 200);
            response.put("data", persona.get());
            return new ResponseEntity<>(response, HttpStatus.OK);
        } else {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", 404);
            errorResponse.put("message", "Persona no encontrada con el ID: " + id);
            errorResponse.put("timestamp", LocalDateTime.now());

            return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
        }
    }
    
    // Devolviendo un JSON estructurado al crear
    @PostMapping("/personas")
    public ResponseEntity<?> createPersona(@RequestBody Persona persona) {
        Persona nueva = repo.save(persona);
        // Devolvemos un objeto con mensaje y datos
        Map<String, Object> response = new HashMap<>();
        response.put("status", 201);
        response.put("data", nueva);
        return new ResponseEntity<>(response, HttpStatus.CREATED); 
    }

    @PutMapping("/personas/{id}")
    public ResponseEntity<?> editPersona(@PathVariable long id, @RequestBody Persona persona) {
        Optional<Persona> existingPersona = repo.findById(id);
        if (existingPersona.isPresent()) {
            Persona p = existingPersona.get();
            p.setNombre(persona.getNombre());
            p.setTelefono(persona.getTelefono());
            repo.save(p);
            Map<String, Object> response = new HashMap<>();
            response.put("status", 200);
            response.put("data", p);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } else {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", 404);
            errorResponse.put("message", "No se puede editar: ID inexistente");
            return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/personas/{id}")
    public ResponseEntity<?> deletePersona(@PathVariable long id) {
        if (repo.existsById(id)) {
            repo.deleteById(id);
            Map<String, Object> response = new HashMap<>();
            response.put("status", 200);
            response.put("message", "Persona eliminada");
            return new ResponseEntity<>(response, HttpStatus.OK);
        } else {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", 404);
            errorResponse.put("message", "No se puede eliminar: ID inexistente");
            return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
        }
    }
    
}
