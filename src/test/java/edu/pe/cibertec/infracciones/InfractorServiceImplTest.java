package edu.pe.cibertec.infracciones;

import edu.pe.cibertec.infracciones.model.EstadoMulta;
import edu.pe.cibertec.infracciones.model.Infractor;
import edu.pe.cibertec.infracciones.repository.InfractorRepository;
import edu.pe.cibertec.infracciones.repository.VehiculoRepository;
import edu.pe.cibertec.infracciones.service.impl.InfractorServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InfractorServiceImplTest {

    @Mock
    private InfractorRepository infractorRepository;

    @Mock
    private VehiculoRepository vehiculoRepository; // Requerido por @RequiredArgsConstructor

    @InjectMocks
    private InfractorServiceImpl infractorService;

    @Test
    @DisplayName("Debe mantener al infractor NO bloqueado si tiene menos de 3 multas vencidas")
    void verificarBloqueo_NoDebeBloquear_CuandoVencidasEsMenorATres() {
        Long id = 1L;
        Infractor infractor = new Infractor();
        infractor.setId(id);
        infractor.setBloqueado(false);

        when(infractorRepository.findById(id)).thenReturn(Optional.of(infractor));

        when(infractorRepository.countMultasByInfractorIdAndEstado(id, EstadoMulta.VENCIDA))
                .thenReturn(2L);

        infractorService.verificarBloqueo(id);


        assertFalse(infractor.isBloqueado(), "El infractor no debería estar bloqueado con 2 multas vencidas");

        verify(infractorRepository, never()).save(any(Infractor.class));
    }
}