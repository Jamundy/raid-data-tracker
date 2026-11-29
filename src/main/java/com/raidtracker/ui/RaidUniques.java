package com.raidtracker.ui;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.runelite.api.gameval.ItemID;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

@AllArgsConstructor
public enum RaidUniques {
    DEX("Dexterous Prayer Scroll", ItemID.RAIDS_PRAYERSCROLL),
    ARCANE("Arcane Prayer Scroll", ItemID.RAIDS_PRAYERSCROLL_AUGURY),
    TWISTED_BUCKLER("Twisted Buckler", ItemID.TWISTED_BUCKLER),
    DHCB("Dragon Hunter Crossbow", ItemID.DRAGONHUNTER_XBOW),
    DINNY_B("Dinh's Bulwark", ItemID.DINHS_BULWARK),
    ANCESTRAL_HAT("Ancestral Hat", ItemID.ANCESTRAL_HAT),
    ANCESTRAL_TOP("Ancestral Robe Top", ItemID.ANCESTRAL_ROBE_TOP),
    ANCESTRAL_BOTTOM("Ancestral Robe Bottom", ItemID.ANCESTRAL_ROBE_BOTTOM),
    DRAGON_CLAWS("Dragon Claws", ItemID.DRAGON_CLAWS),
    ELDER_MAUL("Elder Maul", ItemID.ELDER_MAUL),
    KODAI("Kodai Insignia", ItemID.KODAI_INSIGNIA),
    TWISTED_BOW("Twisted Bow", ItemID.TWISTED_BOW),
    DUST("Metamorphic Dust", ItemID.RAIDS_CHALLENGE_MORPH),
    TWISTED_KIT("Twisted Kit", ItemID.ANCESTRAL_ROBES_TWISTED_KIT),
    OLMLET("Olmlet", ItemID.OLMPET),

    AVERNIC("Avernic defender hilt", ItemID.INFERNAL_DEFENDER_HILT),
    RAPIER("Ghrazi rapier", ItemID.GHRAZI_RAPIER),
    SANGSTAFF("Sanguinesti staff (uncharged)", ItemID.SANGUINESTI_STAFF_UNCHARGED),
    JUSTI_FACEGUARD("Justiciar faceguard", ItemID.JUSTICIAR_FACEGUARD),
    JUSTI_CHESTGUARD("Justiciar chestguard", ItemID.JUSTICIAR_CHESTGUARD),
    JUSTI_LEGGUARDS("Justiciar legguards", ItemID.JUSTICIAR_LEG_GUARDS),
    SCYTHE("Scythe of vitur (uncharged)", ItemID.SCYTHE_OF_VITUR_UNCHARGED),
    LILZIK("Lil' Zik", ItemID.VERZIKPET),

    OSMUMTENS_FANG("Osmumten's fang", ItemID.OSMUMTENS_FANG),
    LIGHTBEARER("Lightbearer", ItemID.LIGHTBEARER),
    ELIDINIS_WARD("Elidinis' ward", ItemID.ELIDINIS_WARD),
    MASORI_MASK("Masori mask", ItemID.MASORI_MASK),
    MASORI_BODY("Masori body", ItemID.MASORI_BODY),
    MASORI_CHAPS("Masori chaps", ItemID.MASORI_CHAPS),
    TUMEKENS_SHADOW("Tumeken's shadow (uncharged)", ItemID.TUMEKENS_SHADOW_UNCHARGED),
    TUMEKENS_GUARDIAN("Tumeken's guardian", ItemID.WARDENPET_TUMEKEN),

    ARCHIVISTS_FOLIO("Archivist's folio (inert)", ItemID.ARCHIVISTS_FOLIO_EMPTY),
    HORN_OF_BRAN("Horn of Bran", ItemID.TFA_ZEAL_REWARD),
    ZORYAS_TOME("Zorya's tome (uncharged)", ItemID.ZORYAS_TOME_UNCHARGED),
    RONDACHE("Rondache", ItemID.RONDACHE),
    ASCENSION_CROSSBOWS("Ascension crossbows", ItemID.ASCENSION_CROSSBOWS),
    OBLIGATOR("Obligator (uncharged)", ItemID.OBLIGATOR_UNCHARGED),
    ORION("Orion", ItemID.OCELLUSPET);

    @Getter
    private final String name;

    @Getter
    private final int itemID;

    public static final EnumSet<RaidUniques> COX_UNIQUES = EnumSet.of(
        DEX,
        ARCANE,
        TWISTED_BUCKLER,
        DHCB,
        DINNY_B,
        ANCESTRAL_HAT,
        ANCESTRAL_TOP,
        ANCESTRAL_BOTTOM,
        DRAGON_CLAWS,
        ELDER_MAUL,
        KODAI,
        TWISTED_BOW,
        DUST,
        TWISTED_KIT,
        OLMLET
    );

    public static final EnumSet<RaidUniques> TOA_UNIQUES = EnumSet.of(
        OSMUMTENS_FANG,
        LIGHTBEARER,
        ELIDINIS_WARD,
        MASORI_MASK,
        MASORI_BODY,
        MASORI_CHAPS,
        TUMEKENS_SHADOW,
        TUMEKENS_GUARDIAN
    );

    public static final EnumSet<RaidUniques> TFA_UNIQUES = EnumSet.of(
        ARCHIVISTS_FOLIO,
        HORN_OF_BRAN,
        ZORYAS_TOME,
        RONDACHE,
        ASCENSION_CROSSBOWS,
        OBLIGATOR,
        ORION
    );

    /**
     * Finds a Fractured Archive unique from an item name, e.g. from a "found something special" message.
     * Matches on the base name so charged, uncharged and inert variants all resolve.
     */
    public static RaidUniques findTfaUnique(String itemName) {
        String name = itemName.toLowerCase().trim();
        for (RaidUniques unique : TFA_UNIQUES) {
            String base = unique.getName().toLowerCase().replaceAll(" \\((uncharged|inert)\\)$", "");
            if (name.startsWith(base)) {
                return unique;
            }
        }
        return null;
    }

    /**
     * Finds a Fractured Archive unique from an item ID, including charged/uncharged/inert variants.
     */
    public static RaidUniques tfaUniqueForItem(int itemId) {
        switch (itemId) {
            case ItemID.ARCHIVISTS_FOLIO:
                return ARCHIVISTS_FOLIO;
            case ItemID.ZORYAS_TOME:
                return ZORYAS_TOME;
            case ItemID.OBLIGATOR:
                return OBLIGATOR;
            default:
                for (RaidUniques unique : TFA_UNIQUES) {
                    if (unique.getItemID() == itemId) {
                        return unique;
                    }
                }
                return null;
        }
    }

    /**
     * The item IDs of these uniques, including other variants of the same item
     * (charged/uncharged/inert), so a unique is never also listed as a regular drop.
     */
    public static Set<Integer> itemIdsWithVariants(EnumSet<RaidUniques> uniques) {
        Set<Integer> ids = new HashSet<>();
        for (RaidUniques unique : uniques) {
            ids.add(unique.getItemID());
            switch (unique) {
                case TUMEKENS_SHADOW:
                    ids.add(ItemID.TUMEKENS_SHADOW);
                    break;
                case ARCHIVISTS_FOLIO:
                    ids.add(ItemID.ARCHIVISTS_FOLIO);
                    break;
                case ZORYAS_TOME:
                    ids.add(ItemID.ZORYAS_TOME);
                    break;
                case OBLIGATOR:
                    ids.add(ItemID.OBLIGATOR);
                    break;
                default:
                    break;
            }
        }
        return ids;
    }

    public static final EnumSet<RaidUniques> TOB_UNIQUES = EnumSet.of(
        AVERNIC,
        RAPIER,
        SANGSTAFF,
        JUSTI_FACEGUARD,
        JUSTI_CHESTGUARD,
        JUSTI_LEGGUARDS,
        SCYTHE,
        LILZIK
    );
}