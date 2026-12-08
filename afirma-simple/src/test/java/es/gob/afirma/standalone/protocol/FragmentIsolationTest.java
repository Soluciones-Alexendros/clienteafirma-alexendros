/* Copyright (C) 2026 [Soluciones Alexendros]
 * This file is part of "Cliente @Firma".
 */
package es.gob.afirma.standalone.protocol;

import java.util.List;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

/**
 * P03/T05: los fragmentos de una sesi&oacute;n no deben ser visibles para otra.
 */
public class FragmentIsolationTest {

	private static final String SESSION_A = "session-frag-aaaaaaa1"; //$NON-NLS-1$
	private static final String SESSION_B = "session-frag-bbbbbbb2"; //$NON-NLS-1$

	@Before
	public void clear() {
		CommandProcessorThread.clearRequestFragmentsForTest();
	}

	@Test
	public void requestFragmentsAreIsolatedPerSession() {
		ChannelFragmentBuffers.forSession(SESSION_A).request.add("fragment-session-A-doc-1"); //$NON-NLS-1$
		ChannelFragmentBuffers.forSession(SESSION_B).request.add("fragment-session-B-doc-2"); //$NON-NLS-1$

		final List<String> fromA = CommandProcessorThread.snapshotRequestFragments(SESSION_A);
		final List<String> fromB = CommandProcessorThread.snapshotRequestFragments(SESSION_B);

		Assert.assertEquals(1, fromA.size());
		Assert.assertEquals(1, fromB.size());
		Assert.assertEquals("fragment-session-A-doc-1", fromA.get(0)); //$NON-NLS-1$
		Assert.assertEquals("fragment-session-B-doc-2", fromB.get(0)); //$NON-NLS-1$
		Assert.assertFalse(fromA.contains("fragment-session-B-doc-2")); //$NON-NLS-1$
		Assert.assertFalse(fromB.contains("fragment-session-A-doc-1")); //$NON-NLS-1$
	}

	@Test
	public void resetOfOneSessionDoesNotClearAnother() {
		ChannelFragmentBuffers.forSession(SESSION_A).request.add("keep-A"); //$NON-NLS-1$
		ChannelFragmentBuffers.forSession(SESSION_B).request.add("drop-B"); //$NON-NLS-1$
		ChannelFragmentBuffers.forSession(SESSION_B).reset();

		Assert.assertEquals(1, CommandProcessorThread.snapshotRequestFragments(SESSION_A).size());
		Assert.assertTrue(CommandProcessorThread.snapshotRequestFragments(SESSION_B).isEmpty());
	}

	@Test
	public void discardSessionRemovesBuffersAndLeavesOtherIntact() {
		ChannelFragmentBuffers.forSession(SESSION_A).request.add("expire-A"); //$NON-NLS-1$
		ChannelFragmentBuffers.forSession(SESSION_B).request.add("keep-B"); //$NON-NLS-1$
		ChannelFragmentBuffers.discardSession(SESSION_A);

		Assert.assertTrue(CommandProcessorThread.snapshotRequestFragments(SESSION_A).isEmpty());
		Assert.assertEquals(1, CommandProcessorThread.snapshotRequestFragments(SESSION_B).size());
		Assert.assertEquals("keep-B", CommandProcessorThread.snapshotRequestFragments(SESSION_B).get(0)); //$NON-NLS-1$
	}
}
