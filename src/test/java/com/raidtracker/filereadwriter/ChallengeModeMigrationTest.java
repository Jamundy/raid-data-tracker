package com.raidtracker.filereadwriter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import com.raidtracker.RaidTracker;
import org.junit.Test;

public class ChallengeModeMigrationTest
{
	private static RaidTracker rt(String mode, boolean tob, boolean toa)
	{
		RaidTracker rt = new RaidTracker();
		rt.setChallengeMode(mode);
		rt.setInTheatreOfBlood(tob);
		rt.setInTombsOfAmascut(toa);
		return rt;
	}

	@Test
	public void booleanStringsFromHandEditedLogsAreNormalized()
	{
		RaidTracker cm = rt("true", false, false);
		assertTrue(FileReadWriter.normalizeChallengeMode(cm));
		assertEquals("Challenge", cm.getChallengeMode());

		RaidTracker cox = rt("false", false, false);
		assertTrue(FileReadWriter.normalizeChallengeMode(cox));
		assertEquals("Normal", cox.getChallengeMode());

		// ToB/ToA never recorded a difficulty before, so it's unknown
		RaidTracker tob = rt("false", true, false);
		assertTrue(FileReadWriter.normalizeChallengeMode(tob));
		assertEquals("", tob.getChallengeMode());
	}

	@Test
	public void currentValuesAreLeftAlone()
	{
		for (String mode : new String[]{"", "Normal", "Challenge", "Hard", "Entry", "Expert"})
		{
			RaidTracker r = rt(mode, false, false);
			assertFalse(FileReadWriter.normalizeChallengeMode(r));
			assertEquals(mode, r.getChallengeMode());
		}

		RaidTracker missing = rt(null, false, false);
		assertTrue(FileReadWriter.normalizeChallengeMode(missing));
		assertEquals("", missing.getChallengeMode());
	}
}
