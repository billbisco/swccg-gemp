package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_157_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("radar", "1_104");
                    put("alter", "1_71");
                    put("luke", "1_19");
                    put("camp", "1_131");
                    put("bike", "8_83");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("sense", "12_157");
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("pack", "1_219");
                    put("tarkin", "1_179");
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
    public void SenseStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("sense").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Light Side plays Radar Scanner with Vader (ability 6) and a stormtrooper on table and Dark Side holding Sense. */
    private void LSPlaysRadarScanner(VirtualTableScenario scn) {
        var radar = scn.GetLSCard("radar");
        var bike = scn.GetLSCard("bike");
        var sense = scn.GetDSCard("sense");
        var vader = scn.GetDSCard("vader");
        var trooper = scn.GetDSCard("trooper");
        var tarkin = scn.GetDSCard("tarkin");
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(chasm, vader, trooper);
        scn.MoveCardsToLocation(site, bike);
        scn.MoveCardsToLSHand(radar);
        scn.MoveCardsToDSHand(sense, tarkin);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(2);
        scn.LSPlayCard(radar);
        scn.PassForceUseResponses();
    }

    /** Dark Side answers with Sense, targeting this character and drawing this destiny. */
    private void DSSenses(VirtualTableScenario scn, PhysicalCardImpl target, int destiny) {
        var sense = scn.GetDSCard("sense");
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(sense);
        scn.DSChooseCard(target);
        scn.PassAllResponsesUntil("");
        assertInZone(Zone.LOST_PILE, sense);
    }

    @Test
    public void SenseCancelsOpponentsInterruptWhenDestinyIsLessThanAbility() {
        var scn = GetScenario();
        //test1: 5 against Vader's 6; Radar Scanner is lost without effect
        var radar = scn.GetLSCard("radar");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        LSPlaysRadarScanner(scn);
        DSSenses(scn, vader, 5);
        assertInZone(Zone.LOST_PILE, radar); //test1
    }

    @Test
    public void SenseDoesNotCancelInterruptWhenDestinyEqualsAbility() {
        var scn = GetScenario();
        //test1: 6 against Vader's 6; Radar Scanner goes on and Light Side sees the hand
        var radar = scn.GetLSCard("radar");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        LSPlaysRadarScanner(scn);
        DSSenses(scn, vader, 6);
        assertFalse(radar.getZone() == Zone.LOST_PILE); //test1
    }

    @Test
    public void SenseUsesAbilityOfTheCharacterYouTarget() {
        var scn = GetScenario();
        //test1: 5 against the stormtrooper's 1
        var radar = scn.GetLSCard("radar");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        LSPlaysRadarScanner(scn);
        DSSenses(scn, trooper, 5);
        assertFalse(radar.getZone() == Zone.LOST_PILE); //test1
    }

    @Test
    public void SenseCannotTargetOpponentsInterruptWithoutACharacterOnTable() {
        var scn = GetScenario();
        var radar = scn.GetLSCard("radar");
        var luke = scn.GetLSCard("luke");
        var bike = scn.GetLSCard("bike");
        var sense = scn.GetDSCard("sense");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, bike, luke);
        scn.MoveCardsToLSHand(radar);
        scn.MoveCardsToDSHand(sense, tarkin);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(2);
        scn.LSPlayCard(radar);
        scn.DSExpectDecision("ptional responses");
        assertFalse(scn.DSCardPlayAvailable(sense));
    }

    @Test
    public void SenseCancelsAlterWithoutDrawingDestiny() {
        var scn = GetScenario();
        //test1: Dark Side has no character
        var alter = scn.GetLSCard("alter");
        var luke = scn.GetLSCard("luke");
        var sense = scn.GetDSCard("sense");
        var pack = scn.GetDSCard("pack");

        scn.StartGame();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToDSSideOfTable(pack);
        scn.MoveCardsToLocation(chasm, luke);
        scn.MoveCardsToLSHand(alter);
        scn.MoveCardsToDSHand(sense);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(alter);
        scn.LSChooseCard(pack);
        scn.PrepareDSDestiny(7);
        scn.LSChooseCard(luke);
        int reserve = scn.GetDSReserveDeckCount();
        scn.DSPlayCard(sense);
        scn.PassAllResponsesUntil("");
        assertInZone(Zone.LOST_PILE, alter, sense);
        assertInZone(Zone.SIDE_OF_TABLE, pack);
        assertEquals(reserve, scn.GetDSReserveDeckCount()); //test1
    }

    /** Dark Side starts a battle at the Marketplace and Light Side moves a piloted speeder bike there as a 'react' from the Jawa Camp. */
    private void LSReacts(VirtualTableScenario scn) {
        var luke = scn.GetLSCard("luke");
        var camp = scn.GetLSCard("camp");
        var bike = scn.GetLSCard("bike");
        var rebel = scn.GetLSCard("rebel");
        var sense = scn.GetDSCard("sense");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(camp);
        scn.MoveCardsToLocation(site, vader, rebel);
        scn.MoveCardsToLocation(camp, bike);
        scn.BoardAsPilot(bike, luke);
        assertTrue(scn.IsAdjacentTo(site, camp));
        scn.MoveCardsToDSHand(sense);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSUseCardAction(bike);
        scn.LSChooseCard(site);
        scn.PassForceUseResponses();
    }

    @Test
    public void SenseCancelsReactWhenDestinyIsLessThanAbility() {
        var scn = GetScenario();
        var camp = scn.GetLSCard("camp");
        var bike = scn.GetLSCard("bike");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        LSReacts(scn);
        DSSenses(scn, vader, 5);
        scn.PassAllResponsesUntil("");
        assertAtLocation(camp, bike);
    }

    @Test
    public void SenseDoesNotCancelReactWhenDestinyEqualsAbility() {
        var scn = GetScenario();
        var bike = scn.GetLSCard("bike");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        LSReacts(scn);
        DSSenses(scn, vader, 6);
        scn.PassAllResponsesUntil("");
        assertAtLocation(site, bike);
    }
}
