package com.gempukku.swccgo.cards.set10.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_10_037_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("saber", "1_155");
                    put("permanent", "108_4");
                }},
                new HashMap<>() {{
                    put("duo", "10_37");
                    put("dssaber", "1_314");
                    put("tie", "1_305");
                    put("dantooine", "1_282");
                    put("vader", "1_168");
                    put("rifle", "1_317");
                    put("stormtrooper", "1_194");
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
    public void DrEvazanAndPondaBabaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("duo").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_II, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_II);
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
        }});
    }

    @Test
    public void DrEvazanAndPondaBabaAddThreeToPowerOfAnythingTheyPilot() {
        var scn = GetScenario();
        var duo = scn.GetDSCard("duo");
        var tie = scn.GetDSCard("tie");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, tie);
        scn.BoardAsPilot(tie, duo);
        assertEquals(1 + 3, scn.GetPower(tie));
    }

    @Test
    public void DrEvazanAndPondaBabaPowerMinusThreeIfOpponentHasALightsaberPresent() {
        var scn = GetScenario();
        //test1: not for your own lightsaber or one at another site
        var luke = scn.GetLSCard("luke");
        var saber = scn.GetLSCard("saber");
        var duo = scn.GetDSCard("duo");
        var dssaber = scn.GetDSCard("dssaber");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, duo, vader);
        scn.AttachCardsTo(vader, dssaber);
        scn.MoveCardsToLocation(chasm, luke);
        scn.AttachCardsTo(luke, saber);
        assertEquals(6, scn.GetPower(duo)); //test1
        scn.MoveCardsToLocation(site, luke);
        assertEquals(3, scn.GetPower(duo));
    }

    @Test
    public void DrEvazanAndPondaBabaPowerMinusThreeIfOpponentHasACharacterWithPermanentLightsaberPresent() {
        var scn = GetScenario();
        var permanent = scn.GetLSCard("permanent");
        var duo = scn.GetDSCard("duo");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, duo, permanent);
        assertEquals(3, scn.GetPower(duo));
    }

    @Test
    public void DrEvazanAndPondaBabaDrawOneBattleDestinyIfNotAbleToOtherwise() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var duo = scn.GetDSCard("duo");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, duo, luke);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        assertEquals(1, scn.GetDSBattleDestinyCount()); //test1
    }

    @Test
    public void DrEvazanAndPondaBabaAddNoBattleDestinyWhenAbleToDrawOtherwise() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var duo = scn.GetDSCard("duo");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, duo, vader, luke);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        assertEquals(1, scn.GetDSBattleDestinyCount());
    }

    /** A stormtrooper 'hits' Luke with a blaster in a battle at the Marketplace. */
    private void TrooperHitsLuke(VirtualTableScenario scn) {
        var luke = scn.GetLSCard("luke");
        var rifle = scn.GetDSCard("rifle");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, stormtrooper, luke);
        scn.AttachCardsTo(stormtrooper, rifle);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.EnsureDSForcePile(2);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(rifle);
        scn.DSChooseCard(luke);
    }

    @Test
    public void DrEvazanAndPondaBabaMakeOtherCharacterPresentThatWasJustHitLost() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var duo = scn.GetDSCard("duo");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, duo);
        TrooperHitsLuke(scn);
        for (int i = 0; i < 20 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(duo)); i++)
        scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSUseCardAction(duo);
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, luke);
    }

    @Test
    public void DrEvazanAndPondaBabaMayLeaveHitCharacterAlone() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var duo = scn.GetDSCard("duo");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, duo);
        TrooperHitsLuke(scn);
        scn.PassAllResponsesUntil("weapons segment");
        assertAtLocation(site, luke);
        assertTrue(luke.isHit());
    }

    @Test
    public void DrEvazanAndPondaBabaDoNothingToCharacterHitElsewhere() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var duo = scn.GetDSCard("duo");

        scn.StartGame();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(chasm, duo);
        TrooperHitsLuke(scn);
        for (int i = 0; i < 30 && scn.GetCurrentDecision().getText().contains("ptional responses"); i++) {
            assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(duo));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(luke.isHit());
    }
}
