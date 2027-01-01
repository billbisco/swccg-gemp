package com.gempukku.swccgo.cards.set213.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static com.gempukku.swccgo.cards.textstates.ModernTextStateSupport.*;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Older Players Committee texts of 213_49 against the current card. */
public class Card_213_049_TextStates_Tests {
    @Test
    public void AnakinSkywalkerPrintedTextStateInfoAndStats() {
        var scn = unstarted(cards("card", "213_49o"), cards());
        var card = scn.GetLSCard("card").getBlueprint();
        assertTextState(card, "213_49", "Printed", LocalDate.of(2020, 11, 9),
                "If I Feel The Conflict on table: USED: [upload] a Death Star II site. OR Relocate Prophecy Of The Force to a site. LOST: During battle at a site, if Luke armed with [Death Star II] Luke's Lightsaber, choose: Add one destiny to attrition. OR Cancel the game text of a character of ability < 4.");
        assertEquals(4, card.getDestiny(), 0.01);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintIconCheck(card, List.of(Icon.INTERRUPT, Icon.DEATH_STAR_II, Icon.VIRTUAL_SET_13));
    }

    @Test
    public void AnakinSkywalkerFirstErrataTextStateInfoAndStats() {
        var scn = unstarted(cards("card", "213_49o1"), cards());
        var card = scn.GetLSCard("card").getBlueprint();
        assertTextState(card, "213_49", "PC-E1", LocalDate.of(2021, 3, 18),
                "USED: Unless Twilight Is Upon Me on table, [upload] [Cloud City] or [Endor] Leia or [Dagobah] Luke. LOST: During a battle at a site involving [Endor] Leia or [Dagobah] or [Death Star II] Luke, choose: Add one destiny to attrition. OR Cancel the game text of a character of ability < 4.");
        assertEquals(4, card.getDestiny(), 0.01);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
    }

    private static VirtualTableScenario inHand(String anakin, String... onTable) {
        var scn = started(cards("anakin", anakin, "conflict", "9_34", "twilight", "9_46", "prophecy", "208_14", "chasm", "213_56",
                "cityLeia", "201_5", "endorLeia", "200_9", "dagobahLuke", "4_1", "jediLuke", "9_24", "saber", "9_90", "rebel", "1_28"), cards("trooper", "1_194"));
        for (String name : onTable)
            scn.MoveCardsToSideOfTable(scn.GetLSCard(name));
        scn.MoveCardsToHand(scn.GetLSCard("anakin"));
        return scn;
    }

    @Test
    public void AnakinSkywalkerPrintedTakesADeathStarIISiteWhileIFeelTheConflictOnTable() {
        var scn = inHand("213_49o");
        stepTo(scn, LS, Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("anakin")));
        scn = inHand("213_49o", "conflict");
        var chasm = scn.GetLSCard("chasm");
        stepTo(scn, LS, Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(chasm, scn.GetLSCard("endorLeia"));
        scn.LSPlayCard(scn.GetLSCard("anakin"), "Take card into hand");
        for (int i = 0; i < 20 && !mayChoose(scn, LS, chasm); i++)
            step(scn);
        assertFalse(mayChoose(scn, LS, scn.GetLSCard("endorLeia")));
        scn.LSChooseCard(chasm);
        settle(scn);
        assertInHand(chasm);
        assertInZone(Zone.USED_PILE, scn.GetLSCard("anakin"));
    }

    @Test
    public void AnakinSkywalkerPrintedRelocatesProphecyOfTheForce() {
        var scn = inHand("213_49o", "conflict");
        scn.AttachCardsTo(scn.GetLSStartingLocation(), scn.GetLSCard("prophecy"));
        stepTo(scn, LS, Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("anakin"), "Relocate");
        choose(scn, LS, scn.GetDSStartingLocation());
        settle(scn);
        assertTrue(scn.IsAttachedTo(scn.GetDSStartingLocation(), scn.GetLSCard("prophecy")));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("anakin"));
    }

    @Test
    public void AnakinSkywalkerFirstErrataTakesLeiaOrLukeInAnyPhaseUnlessTwilightIsUponMeOnTable() {
        //test1: needs no I Feel The Conflict and works in the control phase; test2: not with Twilight Is Upon Me; test3: current text
        var scn = inHand("213_49o1");
        stepTo(scn, LS, Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("cityLeia"), scn.GetLSCard("endorLeia"), scn.GetLSCard("dagobahLuke"), scn.GetLSCard("jediLuke"));
        scn.LSPlayCard(scn.GetLSCard("anakin"), "Take Leia or Luke");
        for (int i = 0; i < 20 && !mayChoose(scn, LS, scn.GetLSCard("cityLeia")); i++)
            step(scn);
        assertTrue(mayChoose(scn, LS, scn.GetLSCard("endorLeia")));
        assertTrue(mayChoose(scn, LS, scn.GetLSCard("dagobahLuke")));
        assertFalse(mayChoose(scn, LS, scn.GetLSCard("jediLuke")));
        scn.LSChooseCard(scn.GetLSCard("cityLeia"));
        settle(scn);
        assertInHand(scn.GetLSCard("cityLeia")); //test1
        assertInZone(Zone.USED_PILE, scn.GetLSCard("anakin"));
        scn = inHand("213_49o1", "twilight");
        stepTo(scn, LS, Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("anakin"))); //test2
        scn = inHand("213_49", "conflict");
        stepTo(scn, LS, Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("anakin"))); //test3
    }

    /** May the Lost function be used in a battle with this character of yours (and I Feel The Conflict if wanted)? */
    private static boolean inBattle(String anakin, boolean conflict, String character, boolean armed) {
        var scn = conflict ? inHand(anakin, "conflict") : inHand(anakin);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(character), scn.GetDSCard("trooper"));
        if (armed)
            scn.AttachCardsTo(scn.GetLSCard(character), scn.GetLSCard("saber"));
        battle(scn, LS, scn.GetDSStartingLocation());
        boolean destiny = offeredUntil(scn, LS, scn.GetLSCard("anakin"), "Add destiny to attrition", () -> battleDecided(scn));
        if (destiny) {
            assertTrue(offered(scn, LS, scn.GetLSCard("anakin"), "Cancel game text"));
            scn.LSPlayCard(scn.GetLSCard("anakin"), "Cancel game text");
            choose(scn, LS, scn.GetDSCard("trooper"));
            for (int i = 0; i < 20 && scn.GetLSCard("anakin").getZone() == Zone.VOID; i++)
                step(scn);
            assertTrue(scn.GetDSCard("trooper").isGameTextCanceled());
        }
        return destiny;
    }

    @Test
    public void AnakinSkywalkerInBattleNeedsWhatEachTextNames() {
        // printed: I Feel The Conflict and Luke armed with [Death Star II] Luke's Lightsaber
        assertTrue(inBattle("213_49o", true, "jediLuke", true));
        assertFalse(inBattle("213_49o", true, "jediLuke", false));
        assertFalse(inBattle("213_49o", false, "jediLuke", true));
        // PC-E1: [Endor] Leia or [Dagobah] or [Death Star II] Luke
        assertTrue(inBattle("213_49o1", false, "endorLeia", false));
        assertTrue(inBattle("213_49o1", false, "dagobahLuke", false));
        assertFalse(inBattle("213_49o1", false, "cityLeia", false));
        // current: [Death Star II] Luke only
        assertTrue(inBattle("213_49", false, "jediLuke", false));
        assertFalse(inBattle("213_49", false, "endorLeia", false));
    }
}
