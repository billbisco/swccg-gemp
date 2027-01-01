package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_004_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "7_4");
                    put("beru", "1_2");
                }},
                new HashMap<>() {{
                    put("maul", "11_54");
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                }},
                60, 60,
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
    public void BenKenobiStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Ben Kenobi", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(6, card.getAbility(), scn.epsilon);
        assertEquals(9, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WARRIOR);
            add(Icon.REBEL);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.OBIWAN);
        }});
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    @Test
    public void BenKenobiDeploysOnlyOnTatooine() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var dsite = scn.GetDSStartingLocation();
        var lsite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSHand(card);
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(card);
        assertTrue(scn.LSHasCardChoiceAvailable(dsite));
        assertFalse(scn.LSHasCardChoiceAvailable(lsite));
    }

    @Test
    public void BenKenobiAddsTwoToYourTotalInADuel() {
        var scn = GetScenario();
        var dsite = scn.GetDSStartingLocation();
        var card = scn.GetLSCard("card");
        var maul = scn.GetDSCard("maul");

        scn.StartGame();
        scn.MoveCardsToLocation(dsite, card, maul);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(maul, "Duel");
        scn.DSChooseCard(card);
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PrepareLSDestiny(1);
        scn.PrepareLSDestiny(1);
        scn.PrepareDSDestiny(1);
        scn.PrepareDSDestiny(2);
        for (int i = 0; i < 100 && maul.getZone().isInPlay() && card.getZone().isInPlay(); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        assertInZone(Zone.LOST_PILE, maul); //1 + 2 against 1 + 1 + 2
    }

    private void loseBeruInBattle(VirtualTableScenario scn) {
        var dsite = scn.GetDSStartingLocation();
        var card = scn.GetLSCard("card");
        var beru = scn.GetLSCard("beru");
        var vader = scn.GetDSCard("vader");
        var tarkin = scn.GetDSCard("tarkin");
        scn.StartGame();
        scn.MoveCardsToLocation(dsite, card, beru, vader, tarkin);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsite);
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(beru);
        scn.PassAllResponses();
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        dbg(scn);
        scn.PassDamageSegmentActions();
    }

    @Test
    public void BenKenobiRevivesACharacterForfeitedFromSameSiteWhenTheBattleEnds() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var beru = scn.GetLSCard("beru");
        var dsite = scn.GetDSStartingLocation();

        loseBeruInBattle(scn);
        scn.LSUseCardAction(card, "Revive");
        scn.LSChooseCard(beru);
        scn.PassAllResponses();
        assertAtLocation(dsite, beru);
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card), scn.epsilon);
    }

    @Test
    public void BenKenobiMayDeclineToRevive() {
        var scn = GetScenario();
        var beru = scn.GetLSCard("beru");

        loseBeruInBattle(scn);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, beru);
    }

    private static void dbg(VirtualTableScenario scn) {
        for (String p : new String[]{scn.DS, scn.LS}) {
            var d = scn.GetAwaitingDecision(p);
            if (d == null) continue;
            var a = d.getDecisionParameters();
            var b = new StringBuilder();
            for (String k : new String[]{"actionText", "results", "cardId", "blueprintId", "selectable", "max"}) if (a.get(k) != null) b.append(" ").append(k).append("=").append(String.join(",", a.get(k)));
            System.out.println("DBG " + scn.GetCurrentPhase() + " " + p + " " + d.getText() + b);
        }
    }
}
