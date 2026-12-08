/* Copyright (C) 2026 [Soluciones Alexendros]
 * This file is part of "Cliente @Firma".
 */
package es.gob.afirma.core.keystores;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateEncodingException;
import java.security.cert.X509Certificate;
import java.util.Arrays;
import java.util.Locale;

/**
 * Referencia de certificado confirmada para una operaci&oacute;n (P02/T02).
 * Une almac&eacute;n, alias y huella SHA-256 del DER para que el filtro o un
 * cambio de perfil no desplace la identidad elegida.
 */
public final class SelectedCertificateIdentity {

	private final String storeId;
	private final String alias;
	private final byte[] sha256Fingerprint;

	public SelectedCertificateIdentity(final String storeId, final String alias, final byte[] sha256Fingerprint) {
		if (alias == null || alias.isEmpty()) {
			throw new IllegalArgumentException("El alias no puede ser nulo ni vacio"); //$NON-NLS-1$
		}
		if (sha256Fingerprint == null || sha256Fingerprint.length != 32) {
			throw new IllegalArgumentException("La huella SHA-256 debe tener 32 bytes"); //$NON-NLS-1$
		}
		this.storeId = storeId;
		this.alias = alias;
		this.sha256Fingerprint = sha256Fingerprint.clone();
	}

	public String getStoreId() {
		return this.storeId;
	}

	public String getAlias() {
		return this.alias;
	}

	public byte[] getSha256Fingerprint() {
		return this.sha256Fingerprint.clone();
	}

	public String getSha256FingerprintHex() {
		final StringBuilder sb = new StringBuilder(64);
		for (final byte b : this.sha256Fingerprint) {
			sb.append(String.format(Locale.ROOT, "%02x", Integer.valueOf(b & 0xff))); //$NON-NLS-1$
		}
		return sb.toString();
	}

	public static byte[] fingerprintOf(final X509Certificate certificate)
			throws NoSuchAlgorithmException, CertificateEncodingException {
		if (certificate == null) {
			throw new IllegalArgumentException("El certificado no puede ser nulo"); //$NON-NLS-1$
		}
		return MessageDigest.getInstance("SHA-256").digest(certificate.getEncoded()); //$NON-NLS-1$
	}

	public static SelectedCertificateIdentity from(final String storeId, final String alias,
			final X509Certificate certificate) throws NoSuchAlgorithmException, CertificateEncodingException {
		return new SelectedCertificateIdentity(storeId, alias, fingerprintOf(certificate));
	}

	/**
	 * Prefijo de almac&eacute;n cuando el alias sigue el patr&oacute;n {@code storeId:alias}
	 * de los gestores de almac&eacute;n del fork.
	 * @param prefixedAlias Alias completo o {@code null}.
	 * @return Identificador de almac&eacute;n, o {@code null} si no hay prefijo &uacute;til.
	 */
	public static String storeIdFromPrefixedAlias(final String prefixedAlias) {
		if (prefixedAlias == null) {
			return null;
		}
		final int separator = prefixedAlias.indexOf(':');
		if (separator <= 0) {
			return null;
		}
		return prefixedAlias.substring(0, separator);
	}

	/**
	 * Comprueba que el certificado actual coincide con la huella confirmada.
	 * @param certificate Certificado resuelto de nuevo en el almac&eacute;n.
	 * @return {@code true} si la huella coincide.
	 */
	public boolean matches(final X509Certificate certificate)
			throws NoSuchAlgorithmException, CertificateEncodingException {
		return Arrays.equals(this.sha256Fingerprint, fingerprintOf(certificate));
	}

	/**
	 * @param sameStoreAlias Alias resuelto en el mismo almac&eacute;n.
	 * @param certificate Certificado asociado a ese alias.
	 * @return {@code true} si alias y huella coinciden con esta identidad.
	 */
	public boolean matchesResolved(final String sameStoreAlias, final X509Certificate certificate)
			throws NoSuchAlgorithmException, CertificateEncodingException {
		return this.alias.equals(sameStoreAlias) && matches(certificate);
	}
}
