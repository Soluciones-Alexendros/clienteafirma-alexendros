/* Copyright (C) 2026 [Soluciones Alexendros]
 * This file is part of "Cliente @Firma".
 */
package es.gob.afirma.keystores.mozilla;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * Descubrimiento unificado de {@code profiles.ini} nativo, Snap y XDG (P04/T07–T08).
 * Pensado para instalaci&oacute;n, reparaci&oacute;n y ensayos con fixtures sint&eacute;ticos.
 */
public final class FirefoxProfilePathDiscovery {

	private static final Logger LOGGER = Logger.getLogger("es.gob.afirma"); //$NON-NLS-1$

	/** Ruta relativa del {@code profiles.ini} de una instalaci&oacute;n Snap. */
	private static final String SNAP_PROFILES_INI = "snap/firefox/common/.mozilla/firefox/profiles.ini"; //$NON-NLS-1$

	/** Ruta relativa del {@code profiles.ini} XDG de Firefox reciente. */
	private static final String XDG_PROFILES_INI = ".config/mozilla/firefox/profiles.ini"; //$NON-NLS-1$

	/** Ruta relativa del {@code profiles.ini} nativo. */
	private static final String NATIVE_PROFILES_INI = ".mozilla/firefox/profiles.ini"; //$NON-NLS-1$

	private FirefoxProfilePathDiscovery() {
		// no instanciable
	}

	/**
	 * Candidatos de {@code profiles.ini} bajo un directorio home, en orden de preferencia.
	 * @param userHome Directorio home del usuario (o fixture de prueba).
	 * @return Lista ordenada de ficheros candidatos (existan o no).
	 */
	public static List<File> candidateProfilesIniFiles(final File userHome) {
		final List<File> out = new ArrayList<>();
		if (userHome == null) {
			return out;
		}
		out.add(new File(userHome, SNAP_PROFILES_INI));
		out.add(new File(userHome, XDG_PROFILES_INI));
		out.add(defaultProfilesIniFile(userHome));
		return out;
	}

	/**
	 * Ruta por defecto del {@code profiles.ini} nativo de Linux / UNIX.
	 * @param userHome Directorio home del usuario.
	 * @return Fichero nativo, exista o no.
	 */
	public static File defaultProfilesIniFile(final File userHome) {
		return new File(userHome, NATIVE_PROFILES_INI);
	}

	/**
	 * Primer {@code profiles.ini} legible entre los candidatos.
	 * @param userHome Directorio home.
	 * @return Fichero legible o {@code null}.
	 */
	public static File firstReadableProfilesIni(final File userHome) {
		for (final File candidate : candidateProfilesIniFiles(userHome)) {
			if (candidate.isFile() && candidate.canRead()) {
				LOGGER.info("profiles.ini seleccionado: " + candidate.getAbsolutePath()); //$NON-NLS-1$
				return candidate;
			}
		}
		return null;
	}

	/**
	 * Lista directorios de perfil declarados en un {@code profiles.ini}.
	 * Omite rutas ilegibles sin impedir el resto (T08).
	 * @param profilesIni Fichero profiles.ini.
	 * @return Directorios de perfil existentes.
	 * @throws IOException Si no se puede leer el fichero.
	 */
	public static List<File> listProfileDirectories(final File profilesIni) throws IOException {
		final List<File> profiles = new ArrayList<>();
		if (profilesIni == null || !profilesIni.isFile()) {
			return profiles;
		}
		final File baseDir = profilesIni.getParentFile();
		try (BufferedReader reader = new BufferedReader(
				new InputStreamReader(new FileInputStream(profilesIni), StandardCharsets.UTF_8))) {
			String line;
			String path = null;
			boolean isRelative = true;
			while ((line = reader.readLine()) != null) {
				final String trimmed = line.trim();
				if (trimmed.startsWith("[") && trimmed.endsWith("]")) { //$NON-NLS-1$ //$NON-NLS-2$
					addProfileIfPresent(profiles, baseDir, path, isRelative);
					path = null;
					isRelative = true;
					continue;
				}
				if (trimmed.regionMatches(true, 0, "Path=", 0, 5)) { //$NON-NLS-1$
					path = trimmed.substring(5).trim();
				}
				else if (trimmed.regionMatches(true, 0, "IsRelative=", 0, 11)) { //$NON-NLS-1$
					isRelative = !"0".equals(trimmed.substring(11).trim()); //$NON-NLS-1$
				}
			}
			addProfileIfPresent(profiles, baseDir, path, isRelative);
		}
		return profiles;
	}

	private static void addProfileIfPresent(final List<File> profiles, final File baseDir,
			final String path, final boolean isRelative) {
		if (path == null || path.isEmpty()) {
			return;
		}
		final File dir = isRelative ? new File(baseDir, path) : new File(path);
		if (dir.isDirectory()) {
			profiles.add(dir);
		}
		else {
			LOGGER.fine("Perfil declarado pero no usable: " + dir.getAbsolutePath()); //$NON-NLS-1$
		}
	}
}
