package com.raidtracker;

/**
 * Panel filters for game mode (issue #16, Leagues drops) and character (issue #6, Jagex Accounts
 * sharing one log folder). Logs are never changed; this only decides what the panel shows.
 */
public final class ProfileFilters
{
	private ProfileFilters()
	{
	}

	/**
	 * @param profileType      the log's RuneScapeProfileType name; "" or null for logs made before it was recorded
	 * @param logAccountHash   the log's account hash; -1 for logs made before it was recorded
	 * @param currentAccountHash the logged-in account hash; -1 when unknown
	 */
	public static boolean matches(String profileType, long logAccountHash, GameModeFilter gameMode,
		CharacterFilter character, long currentAccountHash)
	{
		boolean mainGame = isMainGame(profileType);
		if (gameMode == GameModeFilter.MAIN_GAME && !mainGame)
		{
			return false;
		}
		if (gameMode == GameModeFilter.SEASONAL && mainGame)
		{
			return false;
		}

		return character != CharacterFilter.CURRENT
			|| currentAccountHash == -1
			|| logAccountHash == -1
			|| logAccountHash == currentAccountHash;
	}

	static boolean isMainGame(String profileType)
	{
		return profileType == null
			|| profileType.trim().isEmpty()
			|| "STANDARD".equalsIgnoreCase(profileType.trim())
			|| "null".equalsIgnoreCase(profileType.trim());
	}
}
