/* Copyright (C) 2026 [Soluciones Alexendros]
 * This file is part of "Cliente @Firma".
 */
package es.gob.afirma.standalone.protocol;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * B&uacute;feres de fragmentos del canal local acotados por identificador de sesi&oacute;n.
 * Evita que dos operaciones concurrentes compartan {@code request}/{@code toSend} (P03/T05).
 */
final class ChannelFragmentBuffers {

	private static final String NULL_SESSION_KEY = ""; //$NON-NLS-1$

	private static final ConcurrentMap<String, SessionBuffers> BY_SESSION = new ConcurrentHashMap<>();

	private ChannelFragmentBuffers() {
		// no instanciable
	}

	static SessionBuffers forSession(final String idSession) {
		return BY_SESSION.computeIfAbsent(sessionKey(idSession), k -> new SessionBuffers());
	}

	/**
	 * Libera los fragmentos de una sesi&oacute;n al cerrar o caducar el canal.
	 * Idempotente: un identificador ausente no tiene efecto.
	 * @param idSession Identificador de sesi&oacute;n del canal (puede ser {@code null}).
	 */
	static void discardSession(final String idSession) {
		final SessionBuffers buffers = BY_SESSION.remove(sessionKey(idSession));
		if (buffers != null) {
			buffers.reset();
		}
	}

	/** Solo pruebas: vac&iacute;a el registro completo. */
	static void clearAllForTest() {
		BY_SESSION.clear();
	}

	private static String sessionKey(final String idSession) {
		return idSession == null ? NULL_SESSION_KEY : idSession;
	}

	static final class SessionBuffers {
		final List<String> request = new ArrayList<>();
		final List<String> toSend = new ArrayList<>();
		int parts = 0;

		void reset() {
			this.request.clear();
			this.toSend.clear();
			this.parts = 0;
		}

		List<String> snapshotRequest() {
			return new ArrayList<>(this.request);
		}
	}
}
