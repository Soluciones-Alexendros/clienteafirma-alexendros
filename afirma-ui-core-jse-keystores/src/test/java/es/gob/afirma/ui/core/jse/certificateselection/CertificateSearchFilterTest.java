package es.gob.afirma.ui.core.jse.certificateselection;

import java.math.BigInteger;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.SecureRandom;
import java.security.Security;
import java.security.cert.X509Certificate;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;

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

import es.gob.afirma.core.keystores.NameCertificateBean;

/**
 * P07 / CTT #566: el filtro local reduce la lista visible sin desalinear alias.
 */
public class CertificateSearchFilterTest {

	@BeforeClass
	public static void headlessAndProvider() {
		System.setProperty("java.awt.headless", "true"); //$NON-NLS-1$ //$NON-NLS-2$
		if (Security.getProvider(BouncyCastleProvider.PROVIDER_NAME) == null) {
			Security.addProvider(new BouncyCastleProvider());
		}
	}

	@Test
	public void filtersByCommonNameKeepingVisibleAlias() throws Exception {
		final X509Certificate alice = selfSigned("CN=Alice Ejemplo, O=Ejemplo S.L., EMAILADDRESS=alice@example.invalid"); //$NON-NLS-1$
		final X509Certificate bob = selfSigned("CN=Bob Ejemplo, O=Ejemplo S.L., EMAILADDRESS=bob@example.invalid"); //$NON-NLS-1$
		final NameCertificateBean[] beans = new NameCertificateBean[] {
			new NameCertificateBean("store:alice", "Alice Ejemplo", new X509Certificate[] { alice }), //$NON-NLS-1$ //$NON-NLS-2$
			new NameCertificateBean("store:bob", "Bob Ejemplo", new X509Certificate[] { bob }) //$NON-NLS-1$ //$NON-NLS-2$
		};
		final List<CertificateLine> lines = CertificateSelectionPanel.createCertLines(
			beans, CertificateLineView.PERSONAL
		);
		final List<CertificateLine> filtered = CertificateSearchFilter.filterLines(lines, "alice"); //$NON-NLS-1$
		Assert.assertEquals(1, filtered.size());
		Assert.assertEquals("store:alice", filtered.get(0).getNameCertificateBean().getAlias()); //$NON-NLS-1$
	}

	@Test
	public void emptyQueryReturnsAll() throws Exception {
		final X509Certificate cert = selfSigned("CN=Solo, O=Ejemplo S.L., EMAILADDRESS=solo@example.invalid"); //$NON-NLS-1$
		final NameCertificateBean[] beans = new NameCertificateBean[] {
			new NameCertificateBean("store:solo", "Solo", new X509Certificate[] { cert }) //$NON-NLS-1$ //$NON-NLS-2$
		};
		final List<CertificateLine> lines = CertificateSelectionPanel.createCertLines(
			beans, CertificateLineView.PERSONAL
		);
		Assert.assertEquals(1, CertificateSearchFilter.filterLines(lines, "  ").size()); //$NON-NLS-1$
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
