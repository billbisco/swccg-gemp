package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

/** ''Rogue Shadow'' */
public class Card_601_095_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("card", "601_95"); // Rogue Shadow
                    put("juno", "601_89"); // Juno Eclipse, Black Leader
                    put("evax", "2_98"); // Officer Evax
                    put("vader", "1_168"); // Darth Vader
                    put("galen", "601_81"); // Galen Marek, Starkiller
                    put("bay", "1_291"); // Tatooine: Docking Bay 94
                    put("tatooine", "1_289"); // Tatooine
                    put("yavin", "1_296"); // Yavin 4
                    put("jungle", "1_298"); // Yavin 4: Jungle
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void RogueShadowStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Rogue Shadow", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.DAGOBAH);
            add(Icon.LEGACY_BLOCK_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(2, card.getPilotCapacity());
        assertEquals(2, card.getPassengerCapacity());
    }

    @Test
    public void RogueShadowAddsBattleDestinyWithJunoEclipsePiloting() {
        for (String pilot : new String[]{"juno", "evax"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("xwing"));
            scn.BoardAsPilot(scn.GetDSCard("card"), scn.GetDSCard(pilot), scn.GetDSCard("vader"));
            scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
            assertEquals(pilot.equals("juno") ? 2 : 1, scn.GetDSBattleDestinyCount());
        }
    }

    @Test
    public void RogueShadowIsImmuneToAttritionLessThanSevenWithGalenOnTableEvenWhileLanded() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveCardsToLocation(scn.GetDSCard("bay"), scn.GetDSCard("card"));
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("card")), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetDSCard("bay"), scn.GetDSCard("galen"));
        assertEquals(7, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("card")), scn.epsilon);
    }

    @Test
    public void RogueShadowMayUseHyperspeedAndLandAfterTakingOff() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveLocationToTable(scn.GetDSCard("yavin"));
        scn.MoveLocationToTable(scn.GetDSCard("jungle"));
        scn.MoveCardsToLocation(scn.GetDSCard("bay"), scn.GetDSCard("card"));
        scn.BoardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("evax"));
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Take off");
        scn.DSChooseCard(scn.GetDSCard("tatooine"));
        for (int i = 0; i < 10 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("card"), "hyperspeed and land")); ++i) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSUseCardAction(scn.GetDSCard("card"), "hyperspeed and land");
        scn.DSChooseCard(scn.GetDSCard("jungle"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("jungle"), scn.GetDSCard("card"));
    }
}
