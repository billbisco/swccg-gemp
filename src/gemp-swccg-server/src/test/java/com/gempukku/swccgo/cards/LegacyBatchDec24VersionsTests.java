package com.gempukku.swccgo.cards;

import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import org.junit.BeforeClass;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Virtual Legacy states that had a wiki article and no card on 24 December 2026, and current cards corrected to their
 * printed face. Texts and dates are those of the release sheets, PC card list, PC card images and Master List.
 */
public class LegacyBatchDec24VersionsTests {
    /** current id, version id, label, printed on, superseded on, game text */
    private static final List<String[]> VERSIONS = List.of(
            new String[]{"1240_10", "2240_10", "", "2009-12-07", "2013-02-25", "While Luke or Emperor on table, power +1 and she moves for free. Permanent weapon is •Mara Jade's Lightsaber (may target a character or creature for free; draw two destiny; target hit, and its forfeit = 0, if total destiny > defense value)."},
            new String[]{"1240_10", "2240_1010", "PC-E1", "2013-02-25", "2013-04-27", "While Luke or Emperor on table, power + 1 and she moves for free. Permanent weapon is •Mara Jade's Lightsaber (may target a character or creature for free; draw two destiny; target hit, and its forfeit = 0, if total destiny > defense value)."},
            new String[]{"1240_58", "2240_3058", "PC-E2", "2013-02-25", "2013-04-27", "Deploy Coruscant system, Imperial City, and A Sith's Plans. May also deploy If The Trace Was Correct.\n" +
                    "For remainder of game, you may not deploy [Episode I] Dark Jedi. Opponent loses 2 Force when a character hit by Vader's (or Galen's) Lightsaber leaves table on the same turn.\n" +
                    "While this side up, may ▲ Rogue Shadow. Galen's immunity to attrition is +2 for each Jedi present.\n" +
                    "Flip this card if Galen or Vader at a battleground site and opponent does not have a unique (•) character of ability > 3 present at a battleground site."},
            new String[]{"1272_14", "2272_14", "", "2010-12-15", "2012-07-21", "Agenda: rebellion. Your [Coruscant] Political Effects and [Coruscant] senators are lost. Whenever you initiate a battle with a Rebel, may retrieve 1 force. While in a senate majority, during your control phase, may take one card into hand from Force Pile; reshuffle."},
            new String[]{"1272_14", "2272_1014", "PC-E1", "2012-07-21", "2013-02-25", "Agenda: rebellion. Your [Coruscant] Political Effects and [Coruscant] senators are lost. Whenever you initiate a battle with a Rebel, may retrieve 1 Force. While in a senate majority, during your control phase, may take one card into hand from Force Pile; reshuffle."},
            new String[]{"1272_14", "2272_2014", "PC-E2", "2013-02-25", "2013-04-27", "Agenda: rebellion. Your [Coruscant] Political Effects and [Coruscant] senators are lost. Whenever you initiate a battle with a Rebel, may retrieve 1 force. While in a senate majority, during your control phase, may take one card into hand from Force Pile; reshuffle."},
            new String[]{"1273_10", "2273_4010", "", "2011-06-03", "2011-07-14", "Deploy on a Kessel site. Opponents Force drains are -1 here. Oncer per turn, if you just lost a card from Reserve Deck, may place a 'spice' card in owners Lost Pile to satisfy 1 additional Force loss. Once per game, may deploy Spice Mine Administrator here."},
            new String[]{"1281_32", "2281_4032", "", "2012-05-11", "2012-07-13", "Deploy on a Nar Shaddaa battleground site. If you control three Nar Shaddaa locations or just won a battle (or initiated a Force drain) here, may 'steal' (relocate to your side of table). Place in Used Pile if opponent controls three Nar Shaddaa locations. (Immune to Alter)."},
            new String[]{"1281_37", "2281_4037", "", "2012-05-11", "2012-07-13", "Deploy on Infiltration with three [Scoundrel] cards from Reserve Deck face down under here. Once during your turn, at any time, may deploy a [Scoundrel] Effect from here. If a [Scoundrel] Effect just left table, stack it under here. At the start of your turn, stack all [Scoundrel] Effects under here. Once per turn, may place any card in Lost Pile out of play to deploy a character weapon (except a grenade) from Lost Pile. While two non-droid scoundrels present at battlegrounds, Their Fire Has Gone Out Of The Universe flips and may not flip back. (Immune to Alter.)"});

    private static SwccgCardBlueprintLibrary library;

    @BeforeClass
    public static void setUpClass() {
        library = new SwccgCardBlueprintLibrary();
    }

    @Test
    public void VersionsAreTheSameCardWithTheirOwnTextAndDates() {
        for (String[] v : VERSIONS)
            LegacyVersionAsserts.assertVersionOf(library.getSwccgoCardBlueprint(v[0]), library.getSwccgoCardBlueprint(v[1]), v[5],
                    v[0], v[2], LocalDate.parse(v[3]), LocalDate.parse(v[4]));
    }

    @Test
    public void HuntDownPcCardImageBackHasTheCurrentBackText() {
        SwccgCardBlueprint back = library.getSwccgoCardBlueprintBack("2240_3058");
        assertEquals(library.getSwccgoCardBlueprintBack("1240_58").getGameText(), back.getGameText());
        assertEquals("1240_58_BACK", back.getLegacyVersion().currentPrintingId());
        assertEquals("PC-E2", back.getLegacyVersion().label());
    }

    @Test
    public void BailOrganaFatherOfRebellionLoreAndForceSpellingFollowEachPrinting() {
        assertEquals("Leader. Senator.", library.getSwccgoCardBlueprint("1272_14").getLore());
        for (String id : List.of("2272_14", "2272_1014", "2272_2014"))
            assertEquals(id, "Senator. Leader.", library.getSwccgoCardBlueprint(id).getLore());
        for (String id : List.of("1272_14", "2272_14", "2272_2014"))
            assertTrue(id, library.getSwccgoCardBlueprint(id).getGameText().contains("may retrieve 1 force."));
        assertTrue(library.getSwccgoCardBlueprint("2272_1014").getGameText().contains("may retrieve 1 Force."));
    }

    @Test
    public void MaraJadeWithLightsaberLoreFollowsEachPrinting() {
        assertTrue(library.getSwccgoCardBlueprint("1240_10").getLore().endsWith("Jabba's palace."));
        assertTrue(library.getSwccgoCardBlueprint("2240_10").getLore().endsWith("Jabba's palace."));
        assertTrue(library.getSwccgoCardBlueprint("2240_1010").getLore().endsWith("Jabba's Palace."));
    }

    @Test
    public void ChasmVBothPrintingsAreUnique() {
        assertEquals(Uniqueness.UNIQUE, library.getSwccgoCardBlueprint("1200_7").getUniqueness());
        assertEquals(Uniqueness.UNIQUE, library.getSwccgoCardBlueprint("2200_7").getUniqueness());
    }

    @Test
    public void BlasterRackVHasPrintedDestinyThree() {
        assertEquals(3, library.getSwccgoCardBlueprint("601_74").getDestiny(), 0.001f);
    }

    @Test
    public void ADayLongRememberedVTextNamesItsImmunityToAlter() {
        assertTrue(library.getSwccgoCardBlueprint("601_190").getGameText().endsWith("(Immune to Alter.)"));
    }

    @Test
    public void RebelFleetVIsNotAVersionOfAnotherCard() {
        SwccgCardBlueprint fleet = library.getSwccgoCardBlueprint("1261_119");
        assertNull(fleet.getLegacyVersion());
        assertFalse(fleet.getGameText().equals(library.getSwccgoCardBlueprint("7_73").getGameText()));
    }
}
