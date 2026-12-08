package es.gob.afirma.standalone.ui;

import es.gob.afirma.core.keystores.SelectedCertificateIdentity;

/**
 * P07: texto de revisi&oacute;n expl&iacute;cita pre-firma (alias, almac&eacute;n, huella).
 */
public final class ExplicitCertificateReview {

	private ExplicitCertificateReview() {
		// Utility
	}

	/**
	 * Construye las l&iacute;neas visibles de revisi&oacute;n.
	 * @param identity Identidad seleccionada; puede ser {@code null}.
	 * @return Texto multil&iacute;nea o mensaje de ausencia.
	 */
	public static String format(final SelectedCertificateIdentity identity) {
		if (identity == null) {
			return "Sin identidad confirmada"; //$NON-NLS-1$
		}
		final String store = identity.getStoreId() == null ? "(almacén no indicado)" : identity.getStoreId(); //$NON-NLS-1$
		final String alias = identity.getAlias() == null ? "(alias vacío)" : identity.getAlias(); //$NON-NLS-1$
		final String fp = identity.getSha256FingerprintHex();
		return "Almacén: " + store + "\nAlias: " + alias + "\nHuella SHA-256: " + fp; //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
	}

	/**
	 * Comprueba que la identidad sigue coincidiendo antes de usar la clave.
	 * @param authorized Identidad autorizada en la revisi&oacute;n.
	 * @param resolvedAlias Alias resuelto de nuevo en el almac&eacute;n.
	 * @param matchesFingerprint {@code true} si la huella del cert actual coincide.
	 * @return {@code true} si se puede continuar.
	 */
	public static boolean stillAuthorized(
			final SelectedCertificateIdentity authorized,
			final String resolvedAlias,
			final boolean matchesFingerprint) {
		if (authorized == null || resolvedAlias == null || !matchesFingerprint) {
			return false;
		}
		return resolvedAlias.equals(authorized.getAlias());
	}
}
