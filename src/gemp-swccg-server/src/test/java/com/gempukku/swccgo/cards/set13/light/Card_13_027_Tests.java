package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/** Lando Calrissian, Scoundrel */
public class Card_13_027_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "13_27"); // Lando Calrissian, Scoundrel
                    put("falcon", "1_143"); // Millennium Falcon
                    put("kessel", "1_126"); // Kessel
                    put("rebel", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                    put("trooper", "1_194"); // Stormtrooper
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LandoCalrissianScoundrelStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Lando Calrissian, Scoundrel", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.REFLECTIONS_III);
            add(Icon.MAINTENANCE);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void LandoCalrissianScoundrelAddsOneBattleDestiny() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("card"), scn.GetDSCard("trooper"));
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void LandoCalrissianScoundrelRetrievesOneForceAndAddsItsDestinyToHisPowerWhenOpponentInitiatesBattle() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("card"), scn.GetDSCard("trooper"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSDestiny(5));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        int lost = scn.GetLSLostPileCount();
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        assertEquals(lost - 1, scn.GetLSLostPileCount());
        assertEquals(6 + 5, scn.GetPower(scn.GetLSCard("card")));
    }

    @Test
    public void LandoCalrissianScoundrelAddsDestinyOfRetrievedForceToPowerOfFalconHeIsPiloting() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("falcon"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("card"));
        int power = scn.GetPower(scn.GetLSCard("falcon"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSDestiny(5));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSCard("kessel"));
        scn.PassAllResponses();
        assertEquals(power + 5, scn.GetPower(scn.GetLSCard("falcon")));
    }

    @Test
    public void LandoCalrissianScoundrelDoesNotRetrieveForceWhenYouInitiateBattleOrOpponentInitiatesElsewhere() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("card"), scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("rebel"), scn.GetDSCard("vader"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSDestiny(5));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSDestiny(5));
        scn = GetScenario();
        scn.StartGame();
        site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("card"), scn.GetDSCard("trooper"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(2);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSDestiny(5));
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        assertEquals(6, scn.GetPower(scn.GetLSCard("card")));
    }

    private VirtualTableScenario GetToMaintenance() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DRAW);
        scn.EnsureLSForcePile(3);
        scn.LSPass();
        scn.DSPass();
        return scn;
    }

    @Test
    public void LandoCalrissianScoundrelIsMaintainedForOneForceAtEndOfYourTurn() {
        var scn = GetToMaintenance();
        int force = scn.GetLSForcePileCount();
        scn.LSExpectDecision("maint");
        scn.LSChoose("to maintain");
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
    }

    @Test
    public void LandoCalrissianScoundrelIsRecycledForTwoLostForceOrSacrificed() {
        var scn = GetToMaintenance();
        int lost = scn.GetLSLostPileCount();
        scn.LSChoose("to recycle");
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetLSCard("card"));
        assertEquals(lost + 2, scn.GetLSLostPileCount());
        scn = GetToMaintenance();
        scn.LSChoose("Sacrifice");
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("card"));
    }
}
