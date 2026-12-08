/* Copyright (C) 2026 [Soluciones Alexendros]
 * This file is part of "Cliente @Firma".
 */
package es.gob.afirma.standalone.protocol;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Locale;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * El locale del sistema puede no estar entre los idiomas de Autofirma (por
 * ejemplo es_MX). En ese caso los textos de protocolo deben resolverse contra
 * es_ES y nunca mostrarse como la clave cruda entre exclamaciones.
 */
public class ProtocolMessagesLocaleTest {

	private Locale previous;

	@Before
	public void guardarLocale() {
		this.previous = Locale.getDefault();
	}

	@After
	public void restaurarLocale() {
		Locale.setDefault(this.previous);
		ProtocolMessages.updateLocale();
	}

	@Test
	public void localeNoSoportadoUsaRespaldoEspanol() {
		Locale.setDefault(new Locale("es", "MX")); //$NON-NLS-1$ //$NON-NLS-2$
		ProtocolMessages.updateLocale();

		final String mensaje = ProtocolMessages.getTargetString("Error.620011", "Error.62XXXX"); //$NON-NLS-1$ //$NON-NLS-2$

		assertFalse("No debe mostrarse la clave cruda: " + mensaje, mensaje.startsWith("!")); //$NON-NLS-1$ //$NON-NLS-2$
		assertTrue("Debe resolver el texto es_ES: " + mensaje, mensaje.contains("Autofirma")); //$NON-NLS-1$ //$NON-NLS-2$
	}

	@Test
	public void claveDesconocidaUsaMensajeDeFamilia() {
		Locale.setDefault(new Locale("es", "ES")); //$NON-NLS-1$ //$NON-NLS-2$
		ProtocolMessages.updateLocale();

		final String mensaje = ProtocolMessages.getTargetString("Error.629999", "Error.62XXXX"); //$NON-NLS-1$ //$NON-NLS-2$

		assertEquals("La petici\u00F3n no es v\u00E1lida.", mensaje); //$NON-NLS-1$
	}

	@Test
	public void tituloDeProtocoloNoQuedaSinTraducir() {
		Locale.setDefault(new Locale("es", "MX")); //$NON-NLS-1$ //$NON-NLS-2$
		ProtocolMessages.updateLocale();

		final String titulo = ProtocolMessages.getString("ProtocolLauncher.67"); //$NON-NLS-1$

		assertFalse("Titulo sin traducir: " + titulo, titulo.startsWith("!")); //$NON-NLS-1$ //$NON-NLS-2$
	}
}
