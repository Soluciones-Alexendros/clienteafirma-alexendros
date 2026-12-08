package es.gob.afirma.signvalidation;

import java.io.ByteArrayOutputStream;
import java.math.BigInteger;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.SecureRandom;
import java.security.Security;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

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

import com.aowagie.text.Document;
import com.aowagie.text.Paragraph;
import com.aowagie.text.pdf.AcroFields;
import com.aowagie.text.pdf.PdfReader;
import com.aowagie.text.pdf.PdfWriter;

import es.gob.afirma.signers.pades.AOPDFSigner;

/**
 * P05/T09: PDF con dos y tres firmantes sint&eacute;ticos; la revisi&oacute;n
 * firmada m&aacute;xima no depende del orden de enumeraci&oacute;n de campos.
 */
public class PdfMultiSignerRevisionTest {

	@BeforeClass
	public static void provider() {
		if (Security.getProvider(BouncyCastleProvider.PROVIDER_NAME) == null) {
			Security.addProvider(new BouncyCastleProvider());
		}
	}

	@Test
	public void twoAndThreeSignersSelectMaxRevisionRegardlessOfNameOrder() throws Exception {
		byte[] pdf = blankPdf();
		final SignerFixture first = SignerFixture.create("CN=Firmante Uno, O=Ejemplo S.L., EMAILADDRESS=uno@example.invalid"); //$NON-NLS-1$
		final SignerFixture second = SignerFixture.create("CN=Firmante Dos, O=Ejemplo S.L., EMAILADDRESS=dos@example.invalid"); //$NON-NLS-1$
		final SignerFixture third = SignerFixture.create("CN=Firmante Tres, O=Ejemplo S.L., EMAILADDRESS=tres@example.invalid"); //$NON-NLS-1$

		pdf = sign(pdf, first);
		pdf = sign(pdf, second);
		assertLatestIsMaxRevision(pdf, 2);

		pdf = sign(pdf, third);
		assertLatestIsMaxRevision(pdf, 3);
	}

	private static void assertLatestIsMaxRevision(final byte[] pdf, final int expectedSigners) throws Exception {
		final PdfReader reader = new PdfReader(pdf);
		final AcroFields af = reader.getAcroFields();
		final List<String> names = af.getSignatureNames();
		Assert.assertEquals(expectedSigners, names.size());

		final Map<String, Integer> revisions = new LinkedHashMap<>();
		int max = -1;
		String expectedLatest = null;
		for (final String name : names) {
			final int rev = af.getRevision(name);
			revisions.put(name, Integer.valueOf(rev));
			if (rev > max) {
				max = rev;
				expectedLatest = name;
			}
		}

		// Orden lexicográfico de nombres puede diferir del de revisiones
		final List<String> permuted = new java.util.ArrayList<>(names);
		permuted.sort(String::compareTo);

		Assert.assertEquals(
			expectedLatest,
			ValidatePdfSignature.selectLatestSignedRevisionName(permuted, revisions)
		);
		Assert.assertEquals(
			expectedLatest,
			ValidatePdfSignature.selectLatestSignedRevisionName(names, af)
		);
		// Se conservan todos los firmantes previos en el mapa
		Assert.assertEquals(expectedSigners, revisions.size());
		reader.close();
	}

	private static byte[] blankPdf() throws Exception {
		final ByteArrayOutputStream baos = new ByteArrayOutputStream();
		final Document doc = new Document();
		PdfWriter.getInstance(doc, baos);
		doc.open();
		doc.add(new Paragraph("Documento sintetico P05 multifirma @example.invalid")); //$NON-NLS-1$
		doc.close();
		return baos.toByteArray();
	}

	private static byte[] sign(final byte[] pdf, final SignerFixture signer) throws Exception {
		final Properties extra = new Properties();
		extra.setProperty("headless", "true"); //$NON-NLS-1$ //$NON-NLS-2$
		return new AOPDFSigner().sign(
			pdf,
			"SHA256withRSA", //$NON-NLS-1$
			signer.privateKey,
			new Certificate[] { signer.certificate },
			extra
		);
	}

	private static final class SignerFixture {
		final PrivateKey privateKey;
		final X509Certificate certificate;

		private SignerFixture(final PrivateKey privateKey, final X509Certificate certificate) {
			this.privateKey = privateKey;
			this.certificate = certificate;
		}

		static SignerFixture create(final String dn) throws Exception {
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
			final ContentSigner contentSigner = new JcaContentSignerBuilder("SHA256withRSA") //$NON-NLS-1$
				.setProvider(BouncyCastleProvider.PROVIDER_NAME)
				.build(keys.getPrivate());
			final X509Certificate cert = new JcaX509CertificateConverter()
				.setProvider(BouncyCastleProvider.PROVIDER_NAME)
				.getCertificate(builder.build(contentSigner));
			// Asegura que la clave es usable como PrivateKeyEntry vía KeyStore en memoria
			final KeyStore ks = KeyStore.getInstance("PKCS12"); //$NON-NLS-1$
			ks.load(null, null);
			ks.setKeyEntry("alias", keys.getPrivate(), new char[0], new Certificate[] { cert }); //$NON-NLS-1$
			return new SignerFixture(keys.getPrivate(), cert);
		}
	}
}
