package es.gob.afirma.keystores.mozilla;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

import org.junit.Assert;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/**
 * P04/T07–T08: fixtures de dos perfiles sint&eacute;ticos y descubrimiento
 * nativo / Snap / XDG sin hardware DNIe.
 */
public class FirefoxProfilePathDiscoveryTest {

	@Rule
	public final TemporaryFolder temp = new TemporaryFolder();

	@Test
	public void discoversNativeAndSnapCandidatesInOrder() throws Exception {
		final File home = this.temp.newFolder("home"); //$NON-NLS-1$
		final List<File> candidates = FirefoxProfilePathDiscovery.candidateProfilesIniFiles(home);
		Assert.assertEquals(3, candidates.size());
		Assert.assertTrue(candidates.get(0).getAbsolutePath().contains("snap/firefox")); //$NON-NLS-1$
		Assert.assertTrue(candidates.get(1).getAbsolutePath().contains(".config/mozilla")); //$NON-NLS-1$
		Assert.assertTrue(candidates.get(2).getAbsolutePath().contains(".mozilla/firefox")); //$NON-NLS-1$
	}

	@Test
	public void prefersSnapWhenPresentAndListsTwoSyntheticProfiles() throws Exception {
		final File home = this.temp.newFolder("home-snap"); //$NON-NLS-1$
		final File snapIniDir = new File(home, "snap/firefox/common/.mozilla/firefox"); //$NON-NLS-1$
		Assert.assertTrue(snapIniDir.mkdirs());
		final File profileA = new File(snapIniDir, "aaaa.synth-a"); //$NON-NLS-1$
		final File profileB = new File(snapIniDir, "bbbb.synth-b"); //$NON-NLS-1$
		Assert.assertTrue(profileA.mkdirs());
		Assert.assertTrue(profileB.mkdirs());
		// Perfil declarado pero ilegible/inexistente no debe tumbar el resto
		writeProfilesIni(new File(snapIniDir, "profiles.ini"), //$NON-NLS-1$
			"[Profile0]\nName=synth-a\nIsRelative=1\nPath=aaaa.synth-a\n\n" //$NON-NLS-1$
				+ "[Profile1]\nName=synth-b\nIsRelative=1\nPath=bbbb.synth-b\n\n" //$NON-NLS-1$
				+ "[Profile2]\nName=missing\nIsRelative=1\nPath=cccc.missing\n" //$NON-NLS-1$
		);

		final File selected = FirefoxProfilePathDiscovery.firstReadableProfilesIni(home);
		Assert.assertNotNull(selected);
		Assert.assertTrue(selected.getAbsolutePath().contains("snap/firefox")); //$NON-NLS-1$

		final List<File> profiles = FirefoxProfilePathDiscovery.listProfileDirectories(selected);
		Assert.assertEquals(2, profiles.size());
		Assert.assertTrue(profiles.contains(profileA));
		Assert.assertTrue(profiles.contains(profileB));
	}

	@Test
	public void fallsBackToNativeWhenSnapAbsent() throws Exception {
		final File home = this.temp.newFolder("home-native"); //$NON-NLS-1$
		final File nativeDir = new File(home, ".mozilla/firefox"); //$NON-NLS-1$
		Assert.assertTrue(nativeDir.mkdirs());
		final File profile = new File(nativeDir, "zzzz.default"); //$NON-NLS-1$
		Assert.assertTrue(profile.mkdirs());
		writeProfilesIni(new File(nativeDir, "profiles.ini"), //$NON-NLS-1$
			"[Profile0]\nName=default\nIsRelative=1\nPath=zzzz.default\n" //$NON-NLS-1$
		);

		final File selected = FirefoxProfilePathDiscovery.firstReadableProfilesIni(home);
		Assert.assertNotNull(selected);
		Assert.assertTrue(selected.getAbsolutePath().endsWith(".mozilla/firefox/profiles.ini")); //$NON-NLS-1$
		Assert.assertEquals(1, FirefoxProfilePathDiscovery.listProfileDirectories(selected).size());
	}

	private static void writeProfilesIni(final File file, final String content) throws Exception {
		try (Writer w = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
			w.write(content);
		}
		Assert.assertTrue(Files.isRegularFile(file.toPath()));
	}
}
