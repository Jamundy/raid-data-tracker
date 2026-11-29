package com.raidtracker.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import net.runelite.api.gameval.ItemID;
import org.junit.Test;

public class RaidUniquesTfaTest
{
	@Test
	public void findsUniquesFromBroadcastNames()
	{
		assertEquals(RaidUniques.RONDACHE, RaidUniques.findTfaUnique("Rondache"));
		assertEquals(RaidUniques.ZORYAS_TOME, RaidUniques.findTfaUnique("Zorya's tome (uncharged)"));
		assertEquals(RaidUniques.ZORYAS_TOME, RaidUniques.findTfaUnique("Zorya's tome"));
		assertEquals(RaidUniques.ARCHIVISTS_FOLIO, RaidUniques.findTfaUnique("Archivist's folio (inert)"));
		assertEquals(RaidUniques.OBLIGATOR, RaidUniques.findTfaUnique("obligator"));
		assertEquals(RaidUniques.HORN_OF_BRAN, RaidUniques.findTfaUnique("Horn of Bran"));
		assertEquals(RaidUniques.ASCENSION_CROSSBOWS, RaidUniques.findTfaUnique("Ascension crossbows"));
		assertNull(RaidUniques.findTfaUnique("Twisted bow"));
		assertNull(RaidUniques.findTfaUnique("Ascension shards"));
	}

	@Test
	public void findsUniquesFromItemIds()
	{
		assertEquals(RaidUniques.ARCHIVISTS_FOLIO, RaidUniques.tfaUniqueForItem(ItemID.ARCHIVISTS_FOLIO));
		assertEquals(RaidUniques.ARCHIVISTS_FOLIO, RaidUniques.tfaUniqueForItem(ItemID.ARCHIVISTS_FOLIO_EMPTY));
		assertEquals(RaidUniques.OBLIGATOR, RaidUniques.tfaUniqueForItem(ItemID.OBLIGATOR));
		assertEquals(RaidUniques.ORION, RaidUniques.tfaUniqueForItem(ItemID.OCELLUSPET));
		assertNull(RaidUniques.tfaUniqueForItem(ItemID.COINS));
		assertNull(RaidUniques.tfaUniqueForItem(ItemID.TWISTED_BOW));
		assertTrue(RaidUniques.TFA_UNIQUES.size() == 7);
	}
}
