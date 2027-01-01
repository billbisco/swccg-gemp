package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_7_165_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("operative", "7_165");
                    put("anoat", "4_154");
                    put("swamp", "7_292");
                    put("ugnaught", "5_105");
                    put("vader", "1_168");
                    put("spaceport", "7_288");
                    put("jawacamp", "1_292");
                    put("dagobahcave", "4_158");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void AnoatOperativeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("operative").getBlueprint();

        assertEquals("Anoat Operative", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.WARRIOR);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.OPERATIVE);
            add(Keyword.MERCENARY);
        }});
    }

    /** The operative and an Ugnaught at the given locations. */
    private void Setup(VirtualTableScenario scn, boolean operativeOnAnoat) {
        var operative = scn.GetDSCard("operative");
        var anoat = scn.GetDSCard("anoat");
        var swamp = scn.GetDSCard("swamp");
        scn.StartGame();
        scn.MoveLocationToTable(anoat);
        scn.MoveLocationToTable(swamp);
        scn.MoveCardsToLocation(operativeOnAnoat ? swamp : scn.GetDSStartingLocation(), operative);
    }

    @Test
    public void AnoatOperativeIsPowerPlusOneAtAnoatSiteOrPlusTwoWithYourUgnaughtOnAnoat() {
        var scn = GetScenario();
        var operative = scn.GetDSCard("operative");
        var swamp = scn.GetDSCard("swamp");
        var ugnaught = scn.GetDSCard("ugnaught");
        //test1: without an Ugnaught on Anoat
        //test2: with it
        Setup(scn, true);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), ugnaught);
        assertEquals(1 + 1, scn.GetPower(operative)); //test1
        scn.MoveCardsToLocation(swamp, ugnaught);
        assertEquals(1 + 2, scn.GetPower(operative)); //test2
    }

    @Test
    public void AnoatOperativePowerIsNotIncreasedAwayFromAnoat() {
        var scn = GetScenario();
        var operative = scn.GetDSCard("operative");
        var swamp = scn.GetDSCard("swamp");
        var ugnaught = scn.GetDSCard("ugnaught");

        Setup(scn, false);
        scn.MoveCardsToLocation(swamp, ugnaught);
        assertEquals(1, scn.GetPower(operative));
    }

    @Test
    public void AnoatOperativeAddsOneToYourForceDrainAtSameAnoatSite() {
        var scn = GetScenario();
        var swamp = scn.GetDSCard("swamp");
        var vader = scn.GetDSCard("vader");

        Setup(scn, true);
        scn.MoveCardsToLocation(swamp, vader);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(swamp);
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertEquals(1 + 1, scn.GetForceDrainTotal());
    }

    @Test
    public void AnoatOperativeDoesNotAddToForceDrainAwayFromAnoat() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");

        Setup(scn, false);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetDSStartingLocation());
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertEquals(1, scn.GetForceDrainTotal());
    }

    @Test
    public void AnoatOperativeDeploysSiteToAnoatFromReserveDeckOncePerDeployPhase() {
        var scn = GetScenario();
        var operative = scn.GetDSCard("operative");
        var swamp = scn.GetDSCard("swamp");
        var spaceport = scn.GetDSCard("spaceport");
        var jawacamp = scn.GetDSCard("jawacamp");
        //test1: a generic site, not a Tatooine site
        //test2: once per phase
        Setup(scn, true);
        scn.MoveCardsToBottomOfDSReserveDeck(spaceport, jawacamp);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(operative, "Deploy site from Reserve Deck");
        scn.PassAllResponses();
        assertTrue(Selectable(scn, VirtualTableScenario.DS, spaceport)); //test1
        assertFalse(Selectable(scn, VirtualTableScenario.DS, jawacamp));
        scn.DSChooseCard(spaceport);
        scn.DSChoose("Left");
        scn.PassAllResponses();
        assertTrue(scn.IsRelatedTo(swamp, spaceport));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(operative)); //test2
    }

    @Test
    public void AnoatOperativeCannotDeploySiteAwayFromAnoat() {
        var scn = GetScenario();
        var operative = scn.GetDSCard("operative");
        var spaceport = scn.GetDSCard("spaceport");

        Setup(scn, false);
        scn.MoveCardsToBottomOfDSReserveDeck(spaceport);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(operative));
    }

    /** Whether the card is among those the player may choose from the cards shown. */
    private boolean Selectable(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        String[] shown = scn.GetADParam(player, "blueprintId");
        String[] selectable = scn.GetADParam(player, "selectable");
        for (int i = 0; i < shown.length; ++i) {
            if (shown[i].equals(card.getBlueprintId(true)) && selectable[i].equals("true"))
                return true;
        }
        return false;
    }
}
