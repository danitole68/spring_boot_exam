package es.iesguzman.proyectos.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import es.iesguzman.proyectos.dto.DesarrolladorCreateUpdateDTO;
import es.iesguzman.proyectos.dto.DesarrolladorDTO;
import es.iesguzman.proyectos.exception.DesarrolladorNoValidoException;
import es.iesguzman.proyectos.service.DesarrolladorService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(MockitoExtension.class)
class DesarrolladorControllerIntegrationTest {

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @MockBean
    private DesarrolladorService desarrolladorService;

    @Autowired
    private MockMvc mockMvc;

    private final String myEndpoint = "/api/desarrolladores";

    @Test
    void testObtenerPorIdSuccess() throws Exception {
        // Given
        Long id = 1L;
        DesarrolladorDTO dto = new DesarrolladorDTO();
        dto.setId(id);
        dto.setNombre("Carlos");
        dto.setApellido("García");
        dto.setEmail("carlos.garcia@empresa.com");
        dto.setEspecialidad("Backend");
        dto.setNivelExperiencia("SENIOR");
        dto.setSalarioMensual(new BigDecimal("3500.00"));
        dto.setFechaContratacion(LocalDate.of(2020, 1, 15));
        dto.setActivo(true);

        when(desarrolladorService.obtenerPorId(id)).thenReturn(dto);

        // When
        MockHttpServletResponse response = mockMvc.perform(
                        get(myEndpoint + "/{id}", id)
                                .accept(MediaType.APPLICATION_JSON))
                .andReturn().getResponse();

        // Then
        DesarrolladorDTO res = objectMapper.readValue(response.getContentAsString(), DesarrolladorDTO.class);

        assertAll(
                () -> assertEquals(HttpStatus.OK.value(), response.getStatus()),
                () -> assertEquals(id, res.getId()),
                () -> assertEquals("Carlos", res.getNombre()),
                () -> assertEquals("carlos.garcia@empresa.com", res.getEmail())
        );

        verify(desarrolladorService, times(1)).obtenerPorId(id);
    }

    @Test
    void testObtenerPorIdNotFound() throws Exception {
        // Given
        Long id = 999L;
        when(desarrolladorService.obtenerPorId(id))
                .thenThrow(new DesarrolladorNoValidoException("Desarrollador no encontrado"));

        // When
        MockHttpServletResponse response = mockMvc.perform(
                        get(myEndpoint + "/{id}", id)
                                .accept(MediaType.APPLICATION_JSON))
                .andReturn().getResponse();

        // Then
        assertAll(
                () -> assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatus())
        );

        verify(desarrolladorService, times(1)).obtenerPorId(id);
    }

    @Test
    void testCrearSuccess() throws Exception {
        // Given
        DesarrolladorCreateUpdateDTO input = new DesarrolladorCreateUpdateDTO();
        input.setNombre("Roberto");
        input.setApellido("Jiménez");
        input.setEmail("roberto.jimenez@empresa.com");
        input.setEspecialidad("Backend");
        input.setNivelExperiencia("SENIOR");
        input.setSalarioMensual(new BigDecimal("3200.00"));
        input.setFechaContratacion(LocalDate.of(2024, 1, 15));

        DesarrolladorDTO output = new DesarrolladorDTO();
        output.setId(1L);
        output.setNombre("Roberto");
        output.setApellido("Jiménez");
        output.setEmail("roberto.jimenez@empresa.com");

        when(desarrolladorService.crear(any(DesarrolladorCreateUpdateDTO.class))).thenReturn(output);

        // When
        MockHttpServletResponse response = mockMvc.perform(
                        post(myEndpoint)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(input))
                                .accept(MediaType.APPLICATION_JSON))
                .andReturn().getResponse();

        // Then
        DesarrolladorDTO res = objectMapper.readValue(response.getContentAsString(), DesarrolladorDTO.class);

        assertAll(
                () -> assertEquals(HttpStatus.CREATED.value(), response.getStatus()),
                () -> assertEquals(1L, res.getId()),
                () -> assertEquals("Roberto", res.getNombre())
        );

        verify(desarrolladorService, times(1)).crear(any(DesarrolladorCreateUpdateDTO.class));
    }


}