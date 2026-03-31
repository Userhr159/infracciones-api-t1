package edu.pe.cibertec.infracciones;

import edu.pe.cibertec.infracciones.model.EstadoMulta;
import edu.pe.cibertec.infracciones.model.Multa;
import edu.pe.cibertec.infracciones.repository.MultaRepository;
import edu.pe.cibertec.infracciones.service.impl.MultaServiceImpl; // Importa la implementación
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MultaServiceImplTest {

    @Mock
    private MultaRepository multaRepository;

    @InjectMocks
    private MultaServiceImpl multaService;

    @Test
    @DisplayName("Debe cambiar a VENCIDA las multas PENDIENTES cuya fecha de vencimiento ya pasó")
    void actualizarEstados_DebeVencerMultasPasadas() {

        LocalDate fechaVencimientoPasada = LocalDate.of(2026, 1, 1);

        Multa multaCaducada = new Multa();
        multaCaducada.setId(10L);
        multaCaducada.setEstado(EstadoMulta.PENDIENTE);
        multaCaducada.setFechaVencimiento(fechaVencimientoPasada);


        when(multaRepository.findByEstadoAndFechaVencimientoBefore(eq(EstadoMulta.PENDIENTE), any(LocalDate.class)))
                .thenReturn(List.of(multaCaducada));


        multaService.actualizarEstados();


        assertEquals(EstadoMulta.VENCIDA, multaCaducada.getEstado());


        verify(multaRepository, times(1)).save(multaCaducada);
    }
}