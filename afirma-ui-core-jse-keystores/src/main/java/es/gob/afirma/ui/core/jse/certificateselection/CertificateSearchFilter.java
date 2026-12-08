package es.gob.afirma.ui.core.jse.certificateselection;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import es.gob.afirma.core.keystores.NameCertificateBean;
import es.gob.afirma.core.keystores.SelectedCertificateIdentity;

/**
 * P07 / CTT #566: filtrado local de certificados visibles por texto libre
 * (nombre, alias, emisor o huella). Conserva omisi&oacute;n de filas no aptas.
 */
public final class CertificateSearchFilter {

	private CertificateSearchFilter() {
		// Utility
	}

	/**
	 * Filtra l&iacute;neas ya construidas (tras omitir no representables).
	 * @param lines L&iacute;neas visibles.
	 * @param query Texto de b&uacute;squeda; vac&iacute;o o null = sin filtro.
	 * @return Subconjunto que coincide (orden preservado).
	 */
	public static List<CertificateLine> filterLines(final List<CertificateLine> lines, final String query) {
		if (lines == null || lines.isEmpty()) {
			return new ArrayList<>();
		}
		final String needle = normalize(query);
		if (needle.isEmpty()) {
			return new ArrayList<>(lines);
		}
		final List<CertificateLine> out = new ArrayList<>();
		for (final CertificateLine line : lines) {
			if (matches(line, needle)) {
				out.add(line);
			}
		}
		return out;
	}

	/**
	 * Filtra beans crudos por texto (antes de crear l&iacute;neas).
	 * @param beans Certificados del almac&eacute;n.
	 * @param query Texto de b&uacute;squeda.
	 * @return Beans que coinciden.
	 */
	public static NameCertificateBean[] filterBeans(final NameCertificateBean[] beans, final String query) {
		if (beans == null || beans.length == 0) {
			return new NameCertificateBean[0];
		}
		final String needle = normalize(query);
		if (needle.isEmpty()) {
			return beans.clone();
		}
		final List<NameCertificateBean> out = new ArrayList<>();
		for (final NameCertificateBean bean : beans) {
			if (bean != null && matchesBean(bean, needle)) {
				out.add(bean);
			}
		}
		return out.toArray(new NameCertificateBean[0]);
	}

	static boolean matches(final CertificateLine line, final String needle) {
		if (line == null) {
			return false;
		}
		if (matchesBean(line.getNameCertificateBean(), needle)) {
			return true;
		}
		final SelectedCertificateIdentity id = line.getSelectedIdentity();
		return id != null && containsNormalized(id.getSha256FingerprintHex(), needle);
	}

	static boolean matchesBean(final NameCertificateBean bean, final String needle) {
		if (bean == null) {
			return false;
		}
		if (containsNormalized(bean.getName(), needle) || containsNormalized(bean.getAlias(), needle)) {
			return true;
		}
		try {
			return bean.getCertificate() != null
					&& containsNormalized(bean.getCertificate().getIssuerX500Principal().getName(), needle);
		}
		catch (final Exception ignored) {
			// Emisor ilegible: no coincide por ese campo
			return false;
		}
	}

	static boolean containsNormalized(final String haystack, final String needle) {
		return normalize(haystack).contains(needle);
	}

	static String normalize(final String value) {
		return value == null ? "" : value.trim().toLowerCase(Locale.ROOT); //$NON-NLS-1$
	}
}
