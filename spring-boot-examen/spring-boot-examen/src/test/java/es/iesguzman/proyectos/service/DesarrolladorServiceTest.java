package es.iesguzman.proyectos.service;

import es.iesguzman.proyectos.dto.DesarrolladorCreateUpdateDTO;
import es.iesguzman.proyectos.dto.DesarrolladorDTO;
import es.iesguzman.proyectos.exception.DesarrolladorNoValidoException;
import es.iesguzman.proyectos.exception.EmailDuplicadoException;
import es.iesguzman.proyectos.model.Desarrollador;
import es.iesguzman.proyectos.repository.DesarrolladorRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DesarrolladorServiceTest {

    @Mock
    private DesarrolladorRepository desarrolladorRepository;

    @InjectMocks
    private DesarrolladorService desarrolladorService;

    @Test
    void testObtenerPorIdSuccess() {
        // Given
        Long id = 1L;
        Desarrollador dev = new Desarrollador();
        dev.setId(id);
        dev.setNombre("Carlos");
        dev.setApellido("García");
        dev.setEmail("carlos@empresa.com");
        dev.setActivo(true);

        when(desarrolladorRepository.findById(id)).thenReturn(Optional.of(dev));

        // When
        DesarrolladorDTO resultado = desarrolladorService.obtenerPorId(id);

        // Then
        assertNotNull(resultado);
        assertEquals("Carlos", resultado.getNombre());
        assertEquals("carlos@empresa.com", resultado.getEmail());
        verify(desarrolladorRepository, times(1)).findById(id);
    }



    @Test
    void testObtenerTodos() {
        // Given
        Desarrollador dev1 = new Desarrollador();
        dev1.setId(1L);
        dev1.setNombre("Carlos");

        Desarrollador dev2 = new Desarrollador();
        dev2.setId(2L);
        dev2.setNombre("Laura");

        List<Desarrollador> desarrolladores = Arrays.asList(dev1, dev2);
        when(desarrolladorRepository.findAll()).thenReturn(desarrolladores);

        // When
        List<DesarrolladorDTO> resultado = desarrolladorService.obtenerTodos();

        // Then
        assertEquals(2, resultado.size());
        verify(desarrolladorRepository, times(1)).findAll();
    }

    @Test
    void testCrearSuccess() {
        // Given
        DesarrolladorCreateUpdateDTO dto = new DesarrolladorCreateUpdateDTO();
        dto.setNombre("Roberto");
        dto.setApellido("Jiménez");
        dto.setEmail("roberto@empresa.com");
        dto.setEspecialidad("Backend");
        dto.setNivelExperiencia("SENIOR");
        dto.setSalarioMensual(new BigDecimal("3200.00"));
        dto.setFechaContratacion(LocalDate.of(2024, 1, 15));

        Desarrollador dev = new Desarrollador();
        dev.setId(1L);
        dev.setNombre("Roberto");
        dev.setEmail("roberto@empresa.com");

        when(desarrolladorRepository.existsByEmail(dto.getEmail())).thenReturn(false);
        when(desarrolladorRepository.save(any(Desarrollador.class))).thenReturn(dev);

        // When
        DesarrolladorDTO resultado = desarrolladorService.crear(dto);

        // Then
        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        verify(desarrolladorRepository, times(1)).save(any(Desarrollador.class));
    }


}