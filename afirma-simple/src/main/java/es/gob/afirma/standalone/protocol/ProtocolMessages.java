/* Copyright (C) 2011 [Gobierno de Espana]
 * This file is part of "Cliente @Firma".
 * "Cliente @Firma" is free software; you can redistribute it and/or modify it under the terms of:
 *   - the GNU General Public License as published by the Free Software Foundation;
 *     either version 2 of the License, or (at your option) any later version.
 *   - or The European Software License; either version 1.1 or (at your option) any later version.
 * You may contact the copyright holder at: soporte.afirma@seap.minhap.es
 */

package es.gob.afirma.standalone.protocol;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.PropertyResourceBundle;
import java.util.ResourceBundle;
import java.util.logging.Logger;

import es.gob.afirma.core.ui.LanguageManager;

final class ProtocolMessages {

	private static final String BUNDLE_NAME = "properties.protocolmessages.protocolmessages"; //$NON-NLS-1$
	private static final String BUNDLE_BASENAME = "protocolmessages"; //$NON-NLS-1$
	/** Idioma de respaldo cuando el locale del sistema no esta soportado (p. ej. es_MX). */
	private static final Locale SPANISH_LOCALE = new Locale("es", "ES"); //$NON-NLS-1$ //$NON-NLS-2$
	private static ResourceBundle RESOURCE_BUNDLE;
	private static final Logger LOGGER = Logger.getLogger("es.gob.afirma"); //$NON-NLS-1$

	static {
	    updateLocale();
	}

	private ProtocolMessages() {
		// No permitimos la instanciacion
	}

	static String getString(final String key) {
		final ResourceBundle bundle = RESOURCE_BUNDLE;
		if (bundle != null) {
			try {
				return bundle.getString(key);
			} catch (final Exception e) {
				// Se prueba el bundle de respaldo
			}
		}
		final ResourceBundle fallback = getFallbackBundle();
		if (fallback != null) {
			try {
				return fallback.getString(key);
			} catch (final Exception e) {
				// Sin traduccion para la clave
			}
		}
		return '!' + key + '!';
	}

	/**
     * Recupera el texto identificado con la clave proporcionada y sustituye las
     * subcadenas de tipo "%i" por el texto correspondiente segun posicion de los
     * parametros indicados despues de la clave. Las posiciones empiezan a contar
     * por 0. As&iacute;, el texto "%0" se sustituira por el segundo par&aacute;metro
     * de la funci&oacute;n, el texto "%1" por el siguiente,...<br>
     * Introducir m&aacute;s de 10 cadenas distintas para sustituir
     * conllevar&aacute; errores en el resultado.
     * @param key Clave del texto.
     * @param params Par&aacute;metros que se desean insertar.
     * @return Recurso textual con las subcadenas sustituidas.
     */
    public static String getString(final String key, final String... params) {
        String text = getString(key);
        if (params != null && params.length > 0) {
            for (int i = 0; i < params.length; i++) {
            	if (params[i] != null) {
            		text = text.replace("%" + i, params[i]); //$NON-NLS-1$
            	}
            }
        }
        return text;
    }

	/**
	 * Devuelve la cadena correspondiente a una clave y, si no la encuentra, devuelve la de una clave distinta.
	 * @param key Clave objectivo de la que devolver la cadena.
	 * @param fallbackKey Clave de la que devolver la cadena si no se encuentra la clave objetivo.
	 * @return Cadena indicada, cadena de respaldo o o cadena por defecto si no se encuentran las anteriores.
	 */
	static String getTargetString(final String key, final String fallbackKey) {
		final ResourceBundle bundle = RESOURCE_BUNDLE;
		if (bundle != null) {
			try {
				return bundle.getString(key);
			} catch (final Exception e) {
				// Se prueba el bundle de respaldo
			}
		}
		final ResourceBundle fallback = getFallbackBundle();
		if (fallback != null) {
			try {
				return fallback.getString(key);
			} catch (final Exception e) {
				// Se usa la clave de familia
			}
		}
		return getString(fallbackKey);
	}

    /** Cambia la localizaci&oacute;n a la establecida por defecto. */
    public static void updateLocale() {
    	final Locale current = Locale.getDefault();
    	try {
    		if (LanguageManager.isDefaultLocale(current) && !LanguageManager.existDefaultLocaleNewVersion()) {
    			RESOURCE_BUNDLE = ResourceBundle.getBundle(BUNDLE_NAME, current);
    		} else {
    			final ResourceBundle imported = setImportedLangResource();
    			if (imported != null) {
    				RESOURCE_BUNDLE = imported;
    			} else if (LanguageManager.isDefaultLocale(current)) {
    				RESOURCE_BUNDLE = ResourceBundle.getBundle(BUNDLE_NAME, current);
    			} else {
    				// Locale no soportado (p. ej. es_MX): usar el idioma de respaldo.
    				RESOURCE_BUNDLE = ResourceBundle.getBundle(BUNDLE_NAME, SPANISH_LOCALE);
    			}
    		}
    	} catch (final Exception e) {
    		LOGGER.severe("No se pudo cargar el bundle de protocolmessages: " + e); //$NON-NLS-1$
    		RESOURCE_BUNDLE = null;
    	}
    }

    /**
     * Bundle de respaldo para claves ausentes o locales no soportados.
     * @return Bundle del idioma base declarado o, en su defecto, es_ES.
     */
    private static ResourceBundle getFallbackBundle() {
    	final Locale current = Locale.getDefault();
    	try {
    		final Locale baseLocale = LanguageManager.readMetadataBaseLocale(current);
    		if (baseLocale != null && LanguageManager.isDefaultLocale(baseLocale)) {
    			return ResourceBundle.getBundle(BUNDLE_NAME, baseLocale);
    		}
    	} catch (final Exception e) {
    		// Sin metadatos de idioma importado
    	}
    	if (!SPANISH_LOCALE.equals(current)) {
    		try {
    			return ResourceBundle.getBundle(BUNDLE_NAME, SPANISH_LOCALE);
    		} catch (final Exception e) {
    			// Sin bundle en espanol
    		}
    	}
    	return null;
    }

    private static ResourceBundle setImportedLangResource() {
    	final File languagesDir = LanguageManager.getLanguagesDir();
    	if (languagesDir == null) {
    		return null;
    	}
    	final Locale current = Locale.getDefault();
    	final File localeDir = new File(languagesDir, current.getLanguage() + "_" + current.getCountry()); //$NON-NLS-1$
		final File file = new File(localeDir, BUNDLE_BASENAME + "_" + current.getLanguage() + "_" + current.getCountry() + ".properties"); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
        try (InputStreamReader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
        	return new PropertyResourceBundle(reader);
        } catch (final FileNotFoundException e) {
			LOGGER.fine("Sin traduccion importada para protocolmessages: " + e); //$NON-NLS-1$
		} catch (final IOException e) {
			LOGGER.severe("Error al leer el recurso para protocolmessages: "+ e); //$NON-NLS-1$
		}
        return null;
    }
}
