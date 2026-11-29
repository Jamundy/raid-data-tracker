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

	@Test
	public void uniqueVariantsAreNeverRegularDrops()
	{
		java.util.Set<Integer> tfa = RaidUniques.itemIdsWithVariants(RaidUniques.TFA_UNIQUES);
		assertTrue(tfa.contains(ItemID.ARCHIVISTS_FOLIO) && tfa.contains(ItemID.ARCHIVISTS_FOLIO_EMPTY));
		assertTrue(tfa.contains(ItemID.ZORYAS_TOME) && tfa.contains(ItemID.ZORYAS_TOME_UNCHARGED));
		assertTrue(tfa.contains(ItemID.OBLIGATOR) && tfa.contains(ItemID.OBLIGATOR_UNCHARGED));
		assertTrue(tfa.contains(ItemID.RONDACHE));

		java.util.Set<Integer> toa = RaidUniques.itemIdsWithVariants(RaidUniques.TOA_UNIQUES);
		assertTrue(toa.contains(ItemID.TUMEKENS_SHADOW_UNCHARGED) && toa.contains(ItemID.TUMEKENS_SHADOW));
		assertEquals(ItemID.TUMEKENS_SHADOW_UNCHARGED, RaidUniques.TUMEKENS_SHADOW.getItemID());
	}
}
