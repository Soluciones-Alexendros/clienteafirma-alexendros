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
		final NameCertificateBean bean = line.getNameCertificateBean();
		if (matchesBean(bean, needle)) {
			return true;
		}
		final SelectedCertificateIdentity id = line.getSelectedIdentity();
		if (id != null && normalize(id.getSha256FingerprintHex()).contains(needle)) {
			return true;
		}
		return false;
	}

	static boolean matchesBean(final NameCertificateBean bean, final String needle) {
		if (bean == null) {
			return false;
		}
		if (normalize(bean.getName()).contains(needle)) {
			return true;
		}
		if (normalize(bean.getAlias()).contains(needle)) {
			return true;
		}
		try {
			if (bean.getCertificate() != null
					&& normalize(bean.getCertificate().getIssuerX500Principal().getName()).contains(needle)) {
				return true;
			}
		}
		catch (final Exception ignored) {
			// Emisor ilegible: no coincide por ese campo
		}
		return false;
	}

	static String normalize(final String value) {
		return value == null ? "" : value.trim().toLowerCase(Locale.ROOT); //$NON-NLS-1$
	}
}
