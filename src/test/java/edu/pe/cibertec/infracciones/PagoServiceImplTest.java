package edu.pe.cibertec.infracciones;

import edu.pe.cibertec.infracciones.dto.PagoResponseDTO;
import edu.pe.cibertec.infracciones.model.EstadoMulta;
import edu.pe.cibertec.infracciones.model.Multa;
import edu.pe.cibertec.infracciones.model.Pago;
import edu.pe.cibertec.infracciones.repository.MultaRepository;
import edu.pe.cibertec.infracciones.repository.PagoRepository;
import edu.pe.cibertec.infracciones.service.impl.PagoServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PagoServiceImplTest {

    @Mock
    private PagoRepository pagoRepository;

    @Mock
    private MultaRepository multaRepository;

    @InjectMocks
    private PagoServiceImpl pagoService;

    @Test
    @DisplayName("Debe capturar el objeto Pago con 15% de recargo cuando la multa está vencida")
    void procesarPago_DebeCapturarPagoConRecargo_CuandoEstaVencida() {
        // GIVEN
        Long multaId = 1L;
        LocalDate hoy = LocalDate.now();
        LocalDate emision = hoy.minusDays(12);
        LocalDate vencimiento = hoy.minusDays(2);

        Multa multaVencida = new Multa();
        multaVencida.setId(multaId);
        multaVencida.setMonto(500.00);
        multaVencida.setFechaEmision(emision);
        multaVencida.setFechaVencimiento(vencimiento);
        multaVencida.setEstado(EstadoMulta.PENDIENTE);

        when(multaRepository.findById(multaId)).thenReturn(Optional.of(multaVencida));

        // 1. Declaramos el ArgumentCaptor para la clase Pago
        ArgumentCaptor<Pago> pagoCaptor = ArgumentCaptor.forClass(Pago.class);

        // WHEN
        pagoService.procesarPago(multaId);

        // THEN
        // 2. Verificamos que se llamó a save exactamente una vez y CAPTURAMOS el argumento
        verify(pagoRepository, times(1)).save(pagoCaptor.capture());

        // 3. Obtenemos el objeto capturado para inspeccionarlo
        Pago pagoGuardado = pagoCaptor.getValue();

        // 4. Validaciones del escenario avanzado
        assertEquals(75.00, pagoGuardado.getRecargo(), "El recargo debe ser el 15% de 500 (75.0)");
        assertEquals(0.00, pagoGuardado.getDescuentoAplicado(), "No debe haber descuento (12 días pasaron)");
        assertEquals(575.00, pagoGuardado.getMontoPagado(), "El monto final debe ser 500 + 75 = 575");
        assertEquals(multaVencida, pagoGuardado.getMulta(), "El pago debe estar asociado a la multa correcta");
    }
}