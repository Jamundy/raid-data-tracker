package com.raidtracker;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class ProfileFiltersTest
{
	private static final long ME = 123L;
	private static final long ALT = 456L;

	@Test
	public void mainGameHidesLeagues()
	{
		assertTrue(ProfileFilters.matches("STANDARD", ME, GameModeFilter.MAIN_GAME, CharacterFilter.ALL, ME));
		assertTrue(ProfileFilters.matches("", -1, GameModeFilter.MAIN_GAME, CharacterFilter.ALL, ME));
		assertTrue(ProfileFilters.matches(null, -1, GameModeFilter.MAIN_GAME, CharacterFilter.ALL, ME));
		assertFalse(ProfileFilters.matches("RAGING_ECHOES_LEAGUE", ME, GameModeFilter.MAIN_GAME, CharacterFilter.ALL, ME));
		assertFalse(ProfileFilters.matches("DEADMAN", ME, GameModeFilter.MAIN_GAME, CharacterFilter.ALL, ME));
	}

	@Test
	public void seasonalShowsOnlyOtherModes()
	{
		assertTrue(ProfileFilters.matches("DEMONIC_PACTS_LEAGUE", ME, GameModeFilter.SEASONAL, CharacterFilter.ALL, ME));
		assertFalse(ProfileFilters.matches("STANDARD", ME, GameModeFilter.SEASONAL, CharacterFilter.ALL, ME));
		assertTrue(ProfileFilters.matches("STANDARD", ME, GameModeFilter.ALL, CharacterFilter.ALL, ME));
		assertTrue(ProfileFilters.matches("DEADMAN", ME, GameModeFilter.ALL, CharacterFilter.ALL, ME));
	}

	@Test
	public void currentCharacterHidesAltsButKeepsLegacyLogs()
	{
		assertTrue(ProfileFilters.matches("STANDARD", ME, GameModeFilter.ALL, CharacterFilter.CURRENT, ME));
		assertFalse(ProfileFilters.matches("STANDARD", ALT, GameModeFilter.ALL, CharacterFilter.CURRENT, ME));
		assertTrue(ProfileFilters.matches("STANDARD", -1, GameModeFilter.ALL, CharacterFilter.CURRENT, ME));
		assertTrue(ProfileFilters.matches("STANDARD", ALT, GameModeFilter.ALL, CharacterFilter.CURRENT, -1));
		assertTrue(ProfileFilters.matches("STANDARD", ALT, GameModeFilter.ALL, CharacterFilter.ALL, ME));
	}
}
