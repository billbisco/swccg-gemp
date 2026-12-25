package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Wedge In Red Squadron 1 */
public class Card_601_253_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "601_253"); // Wedge In Red Squadron 1
                }},
                new HashMap<>() {{
                    put("system", "1_282"); // Dantooine
                    put("virago", "10_54"); // Virago
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void WedgeInRedSquadron1StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Wedge In Red Squadron 1", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(5, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.NAV_COMPUTER);
            add(Icon.PILOT);
            add(Icon.SCOMP_LINK);
            add(Icon.DEATH_STAR_II);
            add(Icon.STARSHIP);
            add(Icon.LEGACY_BLOCK_6);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.RED_SQUADRON);
        }});
    }

    /** The starship is in a battle at Dantooine against the given Dark Side starship. */
    private void Battle(VirtualTableScenario scn, PhysicalCardImpl opponent) {
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), scn.GetLSCard("card"), opponent);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("system"));
    }

    @Test
    public void WedgeInRedSquadron1HasWedgeAsPermanentPilotAndImmunityToAttritionLessThanFour() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), scn.GetLSCard("card"));
        assertEquals(3, scn.GetLSAbilityAtLocation(scn.GetDSCard("system")));
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("card")), scn.epsilon);
    }

    @Test
    public void WedgeInRedSquadron1AddsOneDestinyToTotalPowerOrAttritionOncePerBattleWithOpponentsIndependentStarship() {
        var scn = GetScenario();
        scn.StartGame();
        Battle(scn, scn.GetDSCard("virago"));
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Add one destiny to attrition"));
        scn.LSUseCardAction(scn.GetLSCard("card"), "Add one destiny to total power");
        scn.PassAllResponses();
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
        scn.PrepareLSDestiny(5);
        scn.SkipToPowerSegment();
        scn.PassAllResponsesUntil("");
        assertEquals(6 + 5 - 4, scn.GetUnpaidDSBattleDamage());
    }

    @Test
    public void WedgeInRedSquadron1DoesNotAddDestinyWithoutOpponentsIndependentStarshipInBattle() {
        var scn = GetScenario();
        scn.StartGame();
        Battle(scn, scn.GetDSCard("tie"));
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }
}
