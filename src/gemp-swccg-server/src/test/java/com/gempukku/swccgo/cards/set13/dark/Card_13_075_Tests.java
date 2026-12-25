package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_13_075_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("obi", "1_21");
                    put("hallway", "14_51");
                }},
                new HashMap<>() {{
                    put("saber", "13_75");
                    put("maul", "11_54");
                    put("vader", "1_168");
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
    public void MaulsDoubleBladedLightsaberStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("saber").getBlueprint();

        assertEquals("Maul's Double-Bladed Lightsaber", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LIGHTSABER);
        }});
    }

    @Test
    public void MaulsDoubleBladedLightsaberDeploysOnlyOnMaul() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("maul"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("saber"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("saber"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("maul")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("vader")));
        scn.DSChooseCard(scn.GetDSCard("maul"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("maul"), scn.GetDSCard("saber")));
    }

    @Test
    public void MaulsDoubleBladedLightsaberMayAddTwoToForceDrainForOneForce() {
        for (boolean used : new boolean[]{true, false}) {
            var scn = GetScenario();
            var site = scn.GetDSStartingLocation();
            var saber = scn.GetDSCard("saber");
            scn.StartGame();
            scn.MoveCardsToLocation(site, scn.GetDSCard("maul"));
            scn.AttachCardsTo(scn.GetDSCard("maul"), saber);
            scn.SkipToPhase(Phase.CONTROL);
            int icons = scn.GetLSIconsOnLocation(site);
            int lost = scn.GetDSLostPileCount();
            scn.DSForceDrainAt(site);
            assertTrue(Offered(scn, VirtualTableScenario.DS, saber));
            if (used) {
                scn.DSUseCardAction(saber, "Add 2 to Force drain");
                scn.PassAllResponsesUntil("Choose Force to lose");
                scn.DSPayRemainingForceLossFromReserveDeck();
            }
            scn.PassAllResponses();
            assertEquals(icons + (used ? 2 : 0), scn.GetForceDrainTotal());
            assertEquals(lost + (used ? 1 : 0), scn.GetDSLostPileCount());
        }
    }

    @Test
    public void MaulsDoubleBladedLightsaberMayTargetTwoCharactersPerBattleAndMakesForfeitZero() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        var saber = scn.GetDSCard("saber");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("maul"), luke, trooper);
        scn.AttachCardsTo(scn.GetDSCard("maul"), saber);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        //test1: total 5 > 4 hits Luke, forfeit = 0
        //test2: second swing with total 1 is not > 1 and misses the trooper
        //test3: no third swing
        scn.PrepareDSDestiny(2);
        scn.PrepareDSDestiny(3);
        scn.DSUseCardAction(saber);
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(luke.isHit()); //test1
        assertEquals(0, scn.game().getModifiersQuerying().getForfeit(scn.gameState(), luke), scn.epsilon);
        scn.LSPass();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        scn.PrepareDSDestiny(1);
        scn.PrepareDSDestiny(0);
        scn.DSUseCardAction(saber);
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertFalse(trooper.isHit()); //test2
        scn.LSPass();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardActionAvailable(saber)); //test3
    }

    /** Dark Side's highest lightsaber combat total while Maul and Obi-Wan fight. */
    private float LightsaberCombatTotal(boolean armed) {
        var scn = GetScenario();
        scn.StartGame();
        var objective = (PhysicalCardImpl) scn.gameState().createPhysicalCard(scn.DS, VirtualTableScenario._cardLibrary, "13_73");
        scn.gameState().addCardToZone(objective, Zone.HAND, scn.DS, true, false, false);
        scn.MoveCardsToDSSideOfTable(objective);
        objective.setObjectiveDeploymentComplete(true);
        scn.gameState().flipCard(scn.game(), objective, true);
        scn.MoveLocationToTable(scn.GetLSCard("hallway"));
        scn.MoveCardsToLocation(scn.GetLSCard("hallway"), scn.GetDSCard("maul"), scn.GetLSCard("obi"));
        if (armed)
            scn.AttachCardsTo(scn.GetDSCard("maul"), scn.GetDSCard("saber"));
        scn.SkipToPhase(Phase.MOVE);
        for (int i = 0; i < 2; ++i) {
            scn.PrepareDSDestiny(3);
            scn.PrepareLSDestiny(3);
        }
        scn.DSUseCardAction(objective, "Initiate lightsaber combat");
        scn.DSChooseCard(scn.GetDSCard("maul"));
        scn.DSChooseCard(scn.GetLSCard("obi"));
        float total = 0;
        for (int i = 0; i < 80 && scn.GetCurrentDecision().getText().contains("Optional responses"); ++i) {
            total = Math.max(total, scn.game().getModifiersQuerying().getLightsaberCombatTotal(scn.gameState(), scn.DS));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(total > 0);
        return total;
    }

    @Test
    public void MaulsDoubleBladedLightsaberAddsOneToLightsaberCombatTotal() {
        assertEquals(1, LightsaberCombatTotal(true) - LightsaberCombatTotal(false), VirtualTableScenario.epsilon);
    }

    /** Passes responses until the player is offered an action of the card; false if that never happens. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 60 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); ++i) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, ""))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
}
