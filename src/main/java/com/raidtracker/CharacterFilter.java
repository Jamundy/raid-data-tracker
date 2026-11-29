package com.raidtracker;

public enum CharacterFilter
{
	CURRENT("Logged-in character"),
	ALL("All characters");

	private final String name;

	CharacterFilter(String name)
	{
		this.name = name;
	}

	@Override
	public String toString()
	{
		return name;
	}
}
