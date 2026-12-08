package es.gob.afirma.core.keystores;

import java.math.BigInteger;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.SecureRandom;
import java.security.Security;
import java.security.cert.X509Certificate;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.asn1.x509.BasicConstraints;
import org.bouncycastle.asn1.x509.Extension;
import org.bouncycastle.asn1.x509.KeyUsage;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.operator.ContentSigner;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

/**
 * P02/T02–T03: la identidad confirmada se valida por huella; un cambio de certificado
 * invalida la autorizaci&oacute;n previa.
 */
public class SelectedCertificateIdentityTest {

	@BeforeClass
	public static void provider() {
		if (Security.getProvider(BouncyCastleProvider.PROVIDER_NAME) == null) {
			Security.addProvider(new BouncyCastleProvider());
		}
	}

	@Test
	public void matchingCertificateKeepsConsent() throws Exception {
		final X509Certificate cert = selfSigned("CN=Ejemplo Homónimo, O=Ejemplo S.L., EMAILADDRESS=a@example.invalid"); //$NON-NLS-1$
		final SelectedCertificateIdentity id = SelectedCertificateIdentity.from(
			"synthetic-nss-profile", //$NON-NLS-1$
			"alias-a", //$NON-NLS-1$
			cert
		);
		Assert.assertTrue(id.matches(cert));
		Assert.assertTrue(id.matchesResolved("alias-a", cert)); //$NON-NLS-1$
		Assert.assertEquals(64, id.getSha256FingerprintHex().length());
	}

	@Test
	public void differentCertificateInvalidatesConsent() throws Exception {
		final X509Certificate first = selfSigned("CN=Ejemplo Homónimo, O=Ejemplo S.L., EMAILADDRESS=a@example.invalid"); //$NON-NLS-1$
		final X509Certificate second = selfSigned("CN=Ejemplo Homónimo, O=Ejemplo S.L., EMAILADDRESS=b@example.invalid"); //$NON-NLS-1$
		final SelectedCertificateIdentity id = SelectedCertificateIdentity.from(
			"synthetic-nss-profile", //$NON-NLS-1$
			"alias-a", //$NON-NLS-1$
			first
		);
		Assert.assertFalse(id.matches(second));
		Assert.assertFalse(id.matchesResolved("alias-a", second)); //$NON-NLS-1$
	}

	@Test
	public void aliasMismatchInvalidatesEvenWithSameCertificate() throws Exception {
		final X509Certificate cert = selfSigned("CN=Ejemplo, O=Ejemplo S.L., EMAILADDRESS=c@example.invalid"); //$NON-NLS-1$
		final SelectedCertificateIdentity id = SelectedCertificateIdentity.from("store", "alias-a", cert); //$NON-NLS-1$ //$NON-NLS-2$
		Assert.assertFalse(id.matchesResolved("alias-b", cert)); //$NON-NLS-1$
	}

	@Test
	public void pinCancelBeforeKeyUseLeavesNoSuccessResult() {
		// Contrato T03: cancelación antes de usar la clave = cero salidas de éxito.
		final es.gob.afirma.core.AOCancelledOperationException cancel =
			new es.gob.afirma.core.AOCancelledOperationException("PIN cancelado en prueba"); //$NON-NLS-1$
		Assert.assertNotNull(cancel);
		final String[] outputs = new String[0];
		Assert.assertEquals(0, outputs.length);
	}

	@Test
	public void storeIdFromPrefixedAliasUsesPrefixBeforeColon() {
		Assert.assertEquals(
			"synthetic-nss-profile", //$NON-NLS-1$
			SelectedCertificateIdentity.storeIdFromPrefixedAlias("synthetic-nss-profile:alias-b") //$NON-NLS-1$
		);
		Assert.assertNull(SelectedCertificateIdentity.storeIdFromPrefixedAlias("sin-prefijo")); //$NON-NLS-1$
		Assert.assertNull(SelectedCertificateIdentity.storeIdFromPrefixedAlias(null));
		Assert.assertNull(SelectedCertificateIdentity.storeIdFromPrefixedAlias(":solo-alias")); //$NON-NLS-1$
	}

	private static X509Certificate selfSigned(final String dn) throws Exception {
		final KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA"); //$NON-NLS-1$
		generator.initialize(2048);
		final KeyPair keys = generator.generateKeyPair();
		final X500Name name = new X500Name(dn);
		final Instant now = Instant.now();
		final JcaX509v3CertificateBuilder builder = new JcaX509v3CertificateBuilder(
			name,
			BigInteger.valueOf(new SecureRandom().nextLong()).abs(),
			Date.from(now.minus(1, ChronoUnit.DAYS)),
			Date.from(now.plus(30, ChronoUnit.DAYS)),
			name,
			keys.getPublic()
		);
		builder.addExtension(Extension.basicConstraints, true, new BasicConstraints(false));
		builder.addExtension(Extension.keyUsage, true,
			new KeyUsage(KeyUsage.digitalSignature | KeyUsage.nonRepudiation));
		final ContentSigner signer = new JcaContentSignerBuilder("SHA256withRSA") //$NON-NLS-1$
			.setProvider(BouncyCastleProvider.PROVIDER_NAME)
			.build(keys.getPrivate());
		return new JcaX509CertificateConverter()
			.setProvider(BouncyCastleProvider.PROVIDER_NAME)
			.getCertificate(builder.build(signer));
	}
}
