package es.gob.afirma.standalone.ui;

/**
 * P07: separa operaci&oacute;n local de escritorio frente a solicitud de sede/portal.
 */
public enum SigningOperationOrigin {

	/** Firma iniciada en el cliente (fichero local). */
	LOCAL,

	/** Solicitud llegada por protocolo desde una sede o portal. */
	SEDE_REQUEST;

	/**
	 * @param byProtocol {@code true} si la operaci&oacute;n llega por {@code afirma://} / canal.
	 * @return Origen correspondiente.
	 */
	public static SigningOperationOrigin fromProtocol(final boolean byProtocol) {
		return byProtocol ? SEDE_REQUEST : LOCAL;
	}

	/** @return {@code true} si se permite reentrega seg&uacute;n capacidad t&iacute;pica de protocolo sede. */
	public boolean allowsRedeelivery() {
		return this == SEDE_REQUEST;
	}
}
