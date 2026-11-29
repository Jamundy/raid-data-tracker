package com.raidtracker;

public enum GameModeFilter
{
	MAIN_GAME("Main game only"),
	SEASONAL("Leagues & other modes only"),
	ALL("All game modes");

	private final String name;

	GameModeFilter(String name)
	{
		this.name = name;
	}

	@Override
	public String toString()
	{
		return name;
	}
}
