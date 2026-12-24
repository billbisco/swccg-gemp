package com.gempukku.swccgo.cards.set102.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_102_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obiwan", "1_21");
                    put("leia", "1_17");
                    put("alter", "1_71");
                    put("assault", "1_113");
                }},
                new HashMap<>() {{
                    put("forces", "102_6");
                    put("blastdoor", "1_210");
                    put("trooper", "1_194");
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
    public void DarkForcesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("forces").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JEDI_PACK, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PREMIUM);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void DarkForcesDeploysOnYourSideOfTableForFree() {
        var scn = GetScenario();
        var forces = scn.GetDSCard("forces");

        scn.StartGame();
        scn.MoveCardsToDSHand(forces);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(forces);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, forces);
        assertEquals(force, scn.GetDSForcePileCount());
    }

    /** One stormtrooper (power 1) drains; Light Side draws a 7, Dark Side's extra destiny would be a 4. */
    private void LSPlaysSurpriseAssault(VirtualTableScenario scn) {
        var assault = scn.GetLSCard("assault");
        var forces = scn.GetDSCard("forces");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSSideOfTable(forces);
        scn.MoveCardsToLocation(site, trooper);
        scn.MoveCardsToLSHand(assault);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(2);
        scn.EnsureLSForcePile(1);
        scn.PrepareLSDestiny(7);
        scn.PrepareDSDestiny(4);
        scn.DSForceDrainAt(site);
        scn.LSPlayCard(assault);
        scn.PassForceUseResponses();
    }

    @Test
    public void DarkForcesMayUseOneForceToAddOneDestinyToYourTotalAgainstSurpriseAssault() {
        var scn = GetScenario();
        //test1: costs 1 Force
        //test2: Dark Side loses 7 - (1 + 4) = 2 Force
        var forces = scn.GetDSCard("forces");

        scn.StartGame();
        LSPlaysSurpriseAssault(scn);
        int force = scn.GetDSForcePileCount();
        int lost = scn.GetDSLostPileCount();
        scn.DSUseCardAction(forces, "Add one destiny");
        scn.PassForceUseResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount()); //test1
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 2, scn.GetDSLostPileCount()); //test2
    }

    @Test
    public void DarkForcesMayDeclineToAddDestinyAgainstSurpriseAssault() {
        var scn = GetScenario();
        //test1: Dark Side loses 7 - 1 = 6 Force

        scn.StartGame();
        LSPlaysSurpriseAssault(scn);
        int lost = scn.GetDSLostPileCount();
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 6, scn.GetDSLostPileCount()); //test1
    }

    /** Light Side Alters Blast Door Controls with Obi-Wan and will draw a 4. */
    private void LSPlaysAlter(VirtualTableScenario scn) {
        var alter = scn.GetLSCard("alter");
        var obiwan = scn.GetLSCard("obiwan");
        var forces = scn.GetDSCard("forces");
        var blastdoor = scn.GetDSCard("blastdoor");
        scn.MoveCardsToDSSideOfTable(forces, blastdoor);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), obiwan);
        scn.MoveCardsToLSHand(alter);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.PrepareLSDestiny(4);
        scn.LSPlayCard(alter);
        scn.LSChooseCard(blastdoor);
        scn.LSChooseCard(obiwan);
    }

    @Test
    public void DarkForcesMayUseForceToExcludeJediFromAlterWhichThenUsesTheNextCharacter() {
        var scn = GetScenario();
        //test1: 1 Force for one Jedi
        //test2: destiny 4 is not below Leia's ability of 3, so the Effect stays
        var obiwan = scn.GetLSCard("obiwan");
        var leia = scn.GetLSCard("leia");
        var forces = scn.GetDSCard("forces");
        var blastdoor = scn.GetDSCard("blastdoor");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), leia);
        LSPlaysAlter(scn);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(forces, "Exclude Jedi");
        scn.DSChooseCard(obiwan);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount()); //test1
        assertInZone(Zone.SIDE_OF_TABLE, blastdoor); //test2
    }

    @Test
    public void DarkForcesDeclinedLetsAlterUseTheJedi() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var blastdoor = scn.GetDSCard("blastdoor");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), leia);
        LSPlaysAlter(scn);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, blastdoor);
    }

    @Test
    public void DarkForcesMakesAlterFailWhenNoOtherCharacterCanBeTargeted() {
        var scn = GetScenario();
        var obiwan = scn.GetLSCard("obiwan");
        var forces = scn.GetDSCard("forces");
        var blastdoor = scn.GetDSCard("blastdoor");

        scn.StartGame();
        LSPlaysAlter(scn);
        scn.DSUseCardAction(forces, "Exclude Jedi");
        scn.DSChooseCard(obiwan);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, blastdoor);
    }

    @Test
    public void DarkForcesCannotExcludeWhenTargetIsNotAJedi() {
        var scn = GetScenario();
        //test1: Leia is the highest-ability character: nothing to exclude
        var alter = scn.GetLSCard("alter");
        var leia = scn.GetLSCard("leia");
        var forces = scn.GetDSCard("forces");
        var blastdoor = scn.GetDSCard("blastdoor");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(forces, blastdoor);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), leia);
        scn.MoveCardsToLSHand(alter);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.LSPlayCard(alter);
        scn.LSChooseCard(blastdoor);
        scn.LSChooseCard(leia);
        scn.DSExpectDecision("Alter");
        assertFalse(scn.DSCardActionAvailable(forces)); //test1
    }
}
