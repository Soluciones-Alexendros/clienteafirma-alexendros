package es.gob.afirma.standalone;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import org.junit.After;
import org.junit.Assert;
import org.junit.Test;

import es.gob.afirma.core.misc.http.UrlHttpManagerImpl;
import es.gob.afirma.standalone.configurator.common.PreferencesManager;

/** La casilla de Preferencias gobierna la propiedad strictSslChecks (#181). */
public final class StrictSslChecksPreferenceTest {

	@After
	public void clearProperties() {
		System.clearProperty(UrlHttpManagerImpl.JAVA_PARAM_STRICT_SSL_CHECKS);
		System.clearProperty(UrlHttpManagerImpl.JAVA_PARAM_DISABLE_SSL_CHECKS);
	}

	@Test
	public void marcadaActivaStrictSslChecks() {
		Assert.assertEquals("strictSslChecks", UrlHttpManagerImpl.JAVA_PARAM_STRICT_SSL_CHECKS);
		HttpManager.setSecureConnections(true);
		Assert.assertEquals("true", System.getProperty("strictSslChecks"));
		Assert.assertEquals("false", System.getProperty(UrlHttpManagerImpl.JAVA_PARAM_DISABLE_SSL_CHECKS));
	}

	@Test
	public void desmarcadaPermiteApagarStrictSslChecks() {
		HttpManager.setSecureConnections(false);
		Assert.assertEquals("false", System.getProperty("strictSslChecks"));
		Assert.assertEquals("true", System.getProperty(UrlHttpManagerImpl.JAVA_PARAM_DISABLE_SSL_CHECKS));
	}

	@Test
	public void elDefectoDeLaPreferenciaEsMarcada() throws Exception {
		try (InputStream in = PreferencesManager.class.getResourceAsStream("/properties/preferences.properties")) {
			Assert.assertNotNull(in);
			boolean found = false;
			try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.ISO_8859_1))) {
				String line;
				while ((line = reader.readLine()) != null) {
					if ("secureConnections = true".equals(line.trim())) {
						found = true;
					}
				}
			}
			Assert.assertTrue(found);
		}
		Assert.assertTrue(PreferencesManager.getBoolean(PreferencesManager.PREFERENCE_GENERAL_SECURE_CONNECTIONS));
	}
}
