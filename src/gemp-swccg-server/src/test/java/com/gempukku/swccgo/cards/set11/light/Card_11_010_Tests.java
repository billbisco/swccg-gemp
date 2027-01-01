package com.gempukku.swccgo.cards.set11.light;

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

public class Card_11_010_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "11_10");
                    put("luke", "1_19");
                    put("kessel", "1_126");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("maul", "11_54");
                    put("greedo", "2_89");
                    put("trooper", "1_194");
                    put("tie", "1_304");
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
    public void QuiGonJinnStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Qui-Gon Jinn", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(8, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(9, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.JEDI_MASTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
            add(Icon.JEDI_MASTER);
            add(Icon.TATOOINE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.QUIGON);
        }});
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    @Test
    public void QuiGonJinnDeploysTwoLessToTatooineOnly() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var dsite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSHand(card);
        scn.LSActivateForceCheat(12);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(card, dsite);
        assertEquals(force - 6, scn.GetLSForcePileCount());
    }

    @Test
    public void QuiGonJinnDeploysForEightElsewhere() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var lsite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSHand(card);
        scn.LSActivateForceCheat(12);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(card, lsite);
        assertEquals(force - 8, scn.GetLSForcePileCount());
    }

    @Test
    public void QuiGonJinnPowerPlusOneWithMaulAndOpponentsAliensMinusOneAtSameSite() {
        var scn = GetScenario();
        var lsite = scn.GetLSStartingLocation();
        var card = scn.GetLSCard("card");
        var trooper = scn.GetDSCard("trooper");
        var dsite = scn.GetDSStartingLocation();
        var maul = scn.GetDSCard("maul");
        var greedo = scn.GetDSCard("greedo");

        scn.StartGame();
        scn.MoveCardsToLocation(lsite, card, trooper);
        scn.MoveCardsToLocation(dsite, maul, greedo);
        assertEquals(6, scn.GetPower(card));
        assertEquals(2, scn.GetPower(greedo));
        scn.MoveCardsToLocation(lsite, maul, greedo);
        assertEquals(7, scn.GetPower(card));
        assertEquals(1, scn.GetPower(greedo));
        assertEquals(1, scn.GetPower(trooper));
        assertTrue(scn.IsImmuneToAttrition(card));
    }

    private void duel(VirtualTableScenario scn) {
        var lsite = scn.GetLSStartingLocation();
        var card = scn.GetLSCard("card");
        var maul = scn.GetDSCard("maul");
        scn.StartGame();
        scn.MoveCardsToLocation(lsite, card, maul);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(maul, "Duel");
        scn.DSChooseCard(card);
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PrepareLSDestiny(2);
        scn.PrepareLSDestiny(2);
        scn.PrepareDSDestiny(0);
        scn.PrepareDSDestiny(1);
        scn.PrepareDSDestiny(7);
        scn.PassResponses("DUEL_INITIATED");
        scn.PassResponses("DUEL_ADD_MODIFY_DUEL_DESTINIES_STEP");
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.LSExpectDecision("for duel destiny");
    }

    @Test
    public void QuiGonJinnMayCancelAndRedrawOneDuelDestinyPerDuel() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var maul = scn.GetDSCard("maul");
        var lsite = scn.GetLSStartingLocation();

        duel(scn);
        scn.LSUseCardAction(card, "Cancel destiny and cause re-draw");
        for (int i = 0; i < 100 && maul.getZone().isInPlay(); i++) {
        assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSActionAvailable("Cancel destiny"));
        scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertInZone(Zone.LOST_PILE, maul); //1 + 0 against 2 + 2
        assertAtLocation(lsite, card);
    }

    @Test
    public void QuiGonJinnMayDeclineToCancelADuelDestiny() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var lsite = scn.GetLSStartingLocation();
        var maul = scn.GetDSCard("maul");

        duel(scn);
        for (int i = 0; i < 100 && card.getZone().isInPlay(); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        assertInZone(Zone.LOST_PILE, card); //7 + 1 against 2 + 2
        assertAtLocation(lsite, maul);
    }
}
