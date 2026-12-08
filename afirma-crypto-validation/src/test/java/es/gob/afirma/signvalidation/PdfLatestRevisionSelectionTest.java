package es.gob.afirma.signvalidation;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.Assert;
import org.junit.Test;

/**
 * P05/T09: la revisión firmada máxima se elige por número de revisión,
 * aunque el orden de los nombres de campo esté permutado.
 */
public class PdfLatestRevisionSelectionTest {

	@Test
	public void selectsMaxRevisionWhenFieldOrderIsPermuted() {
		final List<String> twoSignersPermuted = Arrays.asList("Sig_Z", "Sig_A"); //$NON-NLS-1$ //$NON-NLS-2$
		final Map<String, Integer> twoRevisions = new LinkedHashMap<>();
		twoRevisions.put("Sig_Z", Integer.valueOf(1)); //$NON-NLS-1$
		twoRevisions.put("Sig_A", Integer.valueOf(2)); //$NON-NLS-1$
		Assert.assertEquals(
			"Sig_A", //$NON-NLS-1$
			ValidatePdfSignature.selectLatestSignedRevisionName(twoSignersPermuted, twoRevisions)
		);

		final List<String> threeSignersPermuted = Arrays.asList("Campo_C", "Campo_A", "Campo_B"); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
		final Map<String, Integer> threeRevisions = new LinkedHashMap<>();
		threeRevisions.put("Campo_C", Integer.valueOf(2)); //$NON-NLS-1$
		threeRevisions.put("Campo_A", Integer.valueOf(3)); //$NON-NLS-1$
		threeRevisions.put("Campo_B", Integer.valueOf(1)); //$NON-NLS-1$
		Assert.assertEquals(
			"Campo_A", //$NON-NLS-1$
			ValidatePdfSignature.selectLatestSignedRevisionName(threeSignersPermuted, threeRevisions)
		);

		// Contraste con la heurística antigua signNames.get(0)
		Assert.assertNotEquals(threeSignersPermuted.get(0),
			ValidatePdfSignature.selectLatestSignedRevisionName(threeSignersPermuted, threeRevisions));
	}

	@Test
	public void preservesEarlierSignersInRevisionMap() {
		final List<String> names = Arrays.asList("first", "second", "third"); //$NON-NLS-1$ //$NON-NLS-2$ //$NON-NLS-3$
		final Map<String, Integer> revisions = new LinkedHashMap<>();
		revisions.put("first", Integer.valueOf(1)); //$NON-NLS-1$
		revisions.put("second", Integer.valueOf(2)); //$NON-NLS-1$
		revisions.put("third", Integer.valueOf(3)); //$NON-NLS-1$
		Assert.assertEquals("third", ValidatePdfSignature.selectLatestSignedRevisionName(names, revisions)); //$NON-NLS-1$
		Assert.assertEquals(3, revisions.size());
		Assert.assertTrue(revisions.containsKey("first")); //$NON-NLS-1$
		Assert.assertTrue(revisions.containsKey("second")); //$NON-NLS-1$
	}
}
