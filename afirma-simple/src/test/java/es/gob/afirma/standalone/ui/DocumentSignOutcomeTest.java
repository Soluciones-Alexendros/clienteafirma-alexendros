package es.gob.afirma.standalone.ui;

import org.junit.Assert;
import org.junit.Test;

import es.gob.afirma.core.AOCancelledOperationException;
import es.gob.afirma.core.keystores.SelectedCertificateIdentity;

/**
 * P07/P14: resultado por documento, origen local/sede y cancelaci&oacute;n sin &eacute;xito.
 */
public class DocumentSignOutcomeTest {

	@Test
	public void perDocumentReportTracksSuccessAndCancel() {
		final DocumentSignOutcome.Report report = new DocumentSignOutcome.Report();
		report.add(new DocumentSignOutcome("doc-a.pdf", DocumentSignOutcome.Status.SUCCESS, null)); //$NON-NLS-1$
		report.add(new DocumentSignOutcome("doc-b.pdf", DocumentSignOutcome.Status.CANCELLED, "PIN cancelado")); //$NON-NLS-1$ //$NON-NLS-2$
		Assert.assertEquals(1, report.successCount());
		Assert.assertTrue(report.hasAnySuccess());
		Assert.assertEquals(DocumentSignOutcome.Status.CANCELLED, report.getOutcomes().get(1).getStatus());
	}

	@Test
	public void sedeAllowsRedeeliveryLocalDoesNot() {
		Assert.assertTrue(SigningOperationOrigin.SEDE_REQUEST.allowsRedeelivery());
		Assert.assertFalse(SigningOperationOrigin.LOCAL.allowsRedeelivery());
		Assert.assertEquals(SigningOperationOrigin.LOCAL, SigningOperationOrigin.fromProtocol(false));
		Assert.assertEquals(SigningOperationOrigin.SEDE_REQUEST, SigningOperationOrigin.fromProtocol(true));
	}

	@Test
	public void pinCancelProducesEmptySuccessList() {
		final DocumentSignOutcome.Report report = new DocumentSignOutcome.Report();
		try {
			throw new AOCancelledOperationException("PIN cancelado en prueba"); //$NON-NLS-1$
		}
		catch (final AOCancelledOperationException ex) {
			report.add(new DocumentSignOutcome("doc.pdf", DocumentSignOutcome.Status.CANCELLED, ex.getMessage())); //$NON-NLS-1$
		}
		Assert.assertEquals(0, report.successCount());
		Assert.assertFalse(report.hasAnySuccess());
	}

	@Test
	public void explicitReviewRequiresMatchingAlias() throws Exception {
		final byte[] fp = new byte[32];
		fp[0] = 1;
		final SelectedCertificateIdentity id = new SelectedCertificateIdentity("store", "alias-a", fp); //$NON-NLS-1$ //$NON-NLS-2$
		Assert.assertTrue(ExplicitCertificateReview.stillAuthorized(id, "alias-a", true)); //$NON-NLS-1$
		Assert.assertFalse(ExplicitCertificateReview.stillAuthorized(id, "alias-b", true)); //$NON-NLS-1$
		Assert.assertFalse(ExplicitCertificateReview.stillAuthorized(id, "alias-a", false)); //$NON-NLS-1$
		Assert.assertTrue(ExplicitCertificateReview.format(id).contains("alias-a")); //$NON-NLS-1$
	}
}
