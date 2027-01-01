package com.gempukku.swccgo.cards.set223.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;

/** Moff Gideon, Suited For Battle */
public class Card_223_018_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "223_18"); // Moff Gideon, Suited For Battle
                    put("darksaber", "214_3"); // Darksaber
                    put("tie", "1_306"); // Vader's Custom TIE
                    put("used", "1_194"); // Stormtrooper
                    put("kuat", "1_288"); // Kessel
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MoffGideonSuitedForBattleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Moff Gideon, Suited For Battle", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_23);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.MOFF);
            add(Keyword.IMPERIAL_REMNANT);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.GIDEON);
        }});
    }

    @Test
    public void MoffGideonSuitedForBattleAddsThreeToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("kuat"));
        scn.MoveCardsToLocation(scn.GetDSCard("kuat"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("card"));
        assertEquals(5, scn.GetPower(scn.GetDSCard("tie"))); // the starship has power 2
    }

    @Test
    public void MoffGideonSuitedForBattleInitiatesBattlesFreeWithTotalBattleDestinyPlusOne() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("luke"));
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("card")), VirtualTableScenario.epsilon);
        scn.SkipToDSTurn(Phase.BATTLE);
        int force = scn.GetDSForcePileCount();
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        assertEquals(force, scn.GetDSForcePileCount());
        scn.PassAllResponses();
        assertEquals(4, scn.game().getModifiersQuerying().getTotalBattleDestiny(scn.gameState(), scn.DS, 3), VirtualTableScenario.epsilon);
    }

    @Test
    public void MoffGideonSuitedForBattleTakesCardFromUsedPileIntoHandWhenDarksaberJustDeployedHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("darksaber"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSUsedPile(scn.GetDSCard("used"));
        scn.DSDeployCard(scn.GetDSCard("darksaber"));
        scn.DSChooseCard(scn.GetDSCard("card"));
        for (int i = 0; i < 20 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("card"), "Take a card from Used Pile")); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSUseCardAction(scn.GetDSCard("card"), "Take a card from Used Pile");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("used"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("used"));
    }
}
