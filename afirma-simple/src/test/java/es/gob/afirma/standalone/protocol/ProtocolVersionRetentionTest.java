/* Copyright (C) 2026 [Soluciones Alexendros]
 * This file is part of "Cliente @Firma".
 */
package es.gob.afirma.standalone.protocol;

import java.lang.reflect.Constructor;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.Clock;

import javax.swing.Timer;

import org.junit.Assert;
import org.junit.Test;

import es.gob.afirma.core.misc.protocol.ProtocolVersion;
import es.gob.afirma.core.misc.protocol.WebSocketSessionValidator;

/**
 * P03: el hilo de socket conserva la {@link ProtocolVersion} con la que se construyó,
 * incluida la v3. Documenta aparte que el WebSocket v3 no recibe la versión negociada.
 */
public class ProtocolVersionRetentionTest {

	@Test
	public void socketThreadRetainsNegotiatedVersion3() throws Exception {
		try (ServerSocket server = new ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"))) { // nosemgrep: java.lang.security.audit.crypto.unencrypted-socket.unencrypted-socket -- loopback de prueba
			final Timer timer = new Timer(600000, evt -> { /* noop */ });
			timer.setRepeats(false);
			final WebSocketSessionValidator validator = new WebSocketSessionValidator(
				Clock.systemUTC(),
				WebSocketSessionValidator.DEFAULT_TTL_MILLIS
			);
			final ProtocolVersion v3 = ProtocolVersion.getInstance(ProtocolVersion.VERSION_3);
			final ProtocolVersion v4 = ProtocolVersion.getInstance(ProtocolVersion.VERSION_4);

			try (Socket clientA = new Socket("127.0.0.1", server.getLocalPort()); // nosemgrep: java.lang.security.audit.crypto.unencrypted-socket.unencrypted-socket
					Socket acceptedA = server.accept()) {
				final CommandProcessorThread threadV3 = new CommandProcessorThread(
					acceptedA, timer, "session-v3-abcdef01", v3, validator); //$NON-NLS-1$
				Assert.assertEquals(3, threadV3.getProtocolVersion().getMajorVersion());
				Assert.assertTrue(threadV3.getProtocolVersion().equals(v3));
			}

			try (Socket clientB = new Socket("127.0.0.1", server.getLocalPort()); // nosemgrep: java.lang.security.audit.crypto.unencrypted-socket.unencrypted-socket
					Socket acceptedB = server.accept()) {
				final CommandProcessorThread threadV4 = new CommandProcessorThread(
					acceptedB, timer, "session-v4-abcdef02", v4, validator); //$NON-NLS-1$
				Assert.assertEquals(4, threadV4.getProtocolVersion().getMajorVersion());
				Assert.assertFalse(threadV4.getProtocolVersion().equals(v3));
			}
			timer.stop();
		}
	}

	@Test
	public void webSocketV3RetainsNegotiatedProtocolVersion() throws Exception {
		final ProtocolVersion v3 = ProtocolVersion.getInstance(ProtocolVersion.VERSION_3);
		final AfirmaWebSocketServer server = new AfirmaWebSocketServer(0, "session-ws-v3-test01", v3); //$NON-NLS-1$
		Assert.assertEquals(3, server.getProtocolVersion().getMajorVersion());
		Assert.assertTrue(server.getProtocolVersion().equals(v3));

		boolean hasVersionCtor = false;
		for (final Constructor<?> c : AfirmaWebSocketServer.class.getDeclaredConstructors()) {
			for (final Class<?> param : c.getParameterTypes()) {
				if (ProtocolVersion.class.equals(param)) {
					hasVersionCtor = true;
					break;
				}
			}
		}
		Assert.assertTrue("AfirmaWebSocketServer debe declarar ctor con ProtocolVersion", hasVersionCtor); //$NON-NLS-1$
	}

	@Test
	public void launchClearsThreadLocalProtocolVersion() {
		// CI runners carecen de DISPLAY; forzar headless para no abrir diálogo AWT.
		System.setProperty("java.awt.headless", "true"); //$NON-NLS-1$ //$NON-NLS-2$
		System.setProperty("es.gob.afirma.protocolinvocation.HeadLess", "true"); //$NON-NLS-1$ //$NON-NLS-2$
		ProtocolInvocationLauncher.launch(
			"not-a-protocol-url", //$NON-NLS-1$
			ProtocolVersion.getInstance(ProtocolVersion.VERSION_3),
			true
		);
		Assert.assertNull(
			"Tras launch el ThreadLocal de versión debe quedar vacío", //$NON-NLS-1$
			ProtocolInvocationLauncher.getRequestedProtocolVersion()
		);
	}
}
