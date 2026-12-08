package es.gob.afirma.ui.core.jse.certificateselection;

import java.math.BigInteger;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.Security;
import java.security.cert.X509Certificate;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;

import javax.swing.DefaultListModel;
import javax.swing.JList;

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
 * Regresión P02/T02: una fila omitida entre dos homónimos no debe desplazar
 * el alias ni la huella de la identidad visible seleccionada.
 */
public class OmittedRowSelectionTest {

	private static final String STORE_ID = "synthetic-nss-profile"; //$NON-NLS-1$
	private static final String COMMON_CN = "Ejemplo Homónimo"; //$NON-NLS-1$

	@BeforeClass
	public static void headlessAndProvider() {
		System.setProperty("java.awt.headless", "true"); //$NON-NLS-1$ //$NON-NLS-2$
		if (Security.getProvider(BouncyCastleProvider.PROVIDER_NAME) == null) {
			Security.addProvider(new BouncyCastleProvider());
		}
	}

	@Test
	public void visibleSecondHomonymKeepsOwnAliasAndFingerprint() throws Exception {
		final X509Certificate certA = selfSigned("CN=" + COMMON_CN + ", O=Ejemplo S.L., C=ES, EMAILADDRESS=a@example.invalid"); //$NON-NLS-1$
		final X509Certificate certB = selfSigned("CN=" + COMMON_CN + ", O=Ejemplo S.L., C=ES, EMAILADDRESS=b@example.invalid"); //$NON-NLS-1$

		final NameCertificateBean[] beans = new NameCertificateBean[] {
			new NameCertificateBean(STORE_ID + ":alias-a", COMMON_CN, new X509Certificate[] { certA }), //$NON-NLS-1$
			new NameCertificateBean(STORE_ID + ":alias-omit", "omitido", null), //$NON-NLS-1$ //$NON-NLS-2$
			new NameCertificateBean(STORE_ID + ":alias-b", COMMON_CN, new X509Certificate[] { certB }) //$NON-NLS-1$
		};

		final List<CertificateLine> lines = CertificateSelectionPanel.createCertLines(
			beans,
			CertificateLineView.PERSONAL
		);

		Assert.assertEquals("La fila no representable debe omitirse", 2, lines.size()); //$NON-NLS-1$
		Assert.assertEquals(STORE_ID + ":alias-a", lines.get(0).getNameCertificateBean().getAlias()); //$NON-NLS-1$
		Assert.assertEquals(STORE_ID + ":alias-b", lines.get(1).getNameCertificateBean().getAlias()); //$NON-NLS-1$

		// El índice visible 1 no debe devolver el bean omitido (posición 1 del array completo).
		Assert.assertNotEquals(beans[1].getAlias(), lines.get(1).getNameCertificateBean().getAlias());

		final DefaultListModel<CertificateLine> model = new DefaultListModel<>();
		for (final CertificateLine line : lines) {
			model.addElement(line);
		}
		final JList<CertificateLine> list = new JList<>(model);
		list.setSelectedIndex(1);

		final String selectedAlias = CertificateSelectionPanel.aliasOfVisibleSelection(list);
		Assert.assertEquals(STORE_ID + ":alias-b", selectedAlias); //$NON-NLS-1$
		Assert.assertTrue(selectedAlias.startsWith(STORE_ID + ":")); //$NON-NLS-1$

		final byte[] expectedFp = MessageDigest.getInstance("SHA-256").digest(certB.getEncoded()); //$NON-NLS-1$
		final byte[] selectedFp = MessageDigest.getInstance("SHA-256") //$NON-NLS-1$
			.digest(lines.get(1).getNameCertificateBean().getCertificate().getEncoded());
		Assert.assertArrayEquals(expectedFp, selectedFp);
		Assert.assertFalse(MessageDigest.isEqual(
			expectedFp,
			MessageDigest.getInstance("SHA-256").digest(certA.getEncoded()) //$NON-NLS-1$
		));

		Assert.assertNotNull(lines.get(1).getSelectedIdentity());
		Assert.assertEquals(STORE_ID, lines.get(1).getSelectedIdentity().getStoreId());
		Assert.assertEquals(STORE_ID, lines.get(0).getSelectedIdentity().getStoreId());
		Assert.assertTrue(lines.get(1).getSelectedIdentity().matches(certB));
		Assert.assertFalse(lines.get(1).getSelectedIdentity().matches(certA));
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
		builder.addExtension(
			Extension.keyUsage,
			true,
			new KeyUsage(KeyUsage.digitalSignature | KeyUsage.nonRepudiation)
		);
		final ContentSigner signer = new JcaContentSignerBuilder("SHA256withRSA") //$NON-NLS-1$
			.setProvider(BouncyCastleProvider.PROVIDER_NAME)
			.build(keys.getPrivate());
		return new JcaX509CertificateConverter()
			.setProvider(BouncyCastleProvider.PROVIDER_NAME)
			.getCertificate(builder.build(signer));
	}
}
