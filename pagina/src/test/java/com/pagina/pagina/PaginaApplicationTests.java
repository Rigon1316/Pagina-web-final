package com.pagina.pagina;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.when;
import org.springframework.boot.test.context.SpringBootTest;

import com.pagina.pagina.Modelos.Encabezado;
import com.pagina.pagina.Repositorios.EncabezadoRepositorio;
import com.pagina.pagina.Servicios.EncabezadoServicio;

@SpringBootTest
class PaginaApplicationTests {

	@Mock
	private EncabezadoRepositorio encabezadoRepositorio;

	@InjectMocks
	private EncabezadoServicio encabezadoServicio;

	@Test
	void contextLoads() {
	}

	@Test
	void testObtenerEncabezadoActivo() {
		// Arrange
		Encabezado mockEncabezado = new Encabezado();
		mockEncabezado.setId(1L);
		mockEncabezado.setActivo(true);
		mockEncabezado.setTitulo("Bienvenido a GameReviewer");

		when(encabezadoRepositorio.findFirstByActivoTrue()).thenReturn(Optional.of(mockEncabezado));

		// Act
		Optional<Encabezado> resultado = encabezadoServicio.obtenerEncabezadoActivo();

		// Assert
		assertNotNull(resultado, "El resultado no debería ser nulo");
		assertEquals(true, resultado.isPresent(), "Debe existir un encabezado activo");
		assertEquals("Bienvenido a GameReviewer", resultado.get().getTitulo(),
				"El título del encabezado debe coincidir");
		System.out.println("✅ Test Backend Exitoso: testObtenerEncabezadoActivo");
	}
}
