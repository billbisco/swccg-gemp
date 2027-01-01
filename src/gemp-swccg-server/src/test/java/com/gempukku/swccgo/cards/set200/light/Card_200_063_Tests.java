package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_200_063_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("radiant", "200_63");
                }},
                new HashMap<>() {{
                    put("infiltrator", "12_183");
                    put("maul", "11_54");
                    put("destroyer", "1_302");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void MadakorInRadiantVIIStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("radiant").getBlueprint();

        assertEquals("Madakor In Radiant VII", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(1, card.getPilotCapacity());
        assertEquals(2, card.getPassengerCapacity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_0);
            add(Icon.STARSHIP);
            add(Icon.REPUBLIC);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private boolean InfiltratorMayCloak(boolean withRadiant) {
        var scn = GetScenario();
        var infiltrator = scn.GetDSCard("infiltrator");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), infiltrator);
        scn.BoardAsPilot(infiltrator, scn.GetDSCard("maul"));
        scn.MoveCardsToLocation(withRadiant ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("radiant"));
        scn.SkipToPhase(Phase.MOVE);
        return scn.DSCardActionAvailable(infiltrator, "loak");
    }

    @Test
    public void MadakorInRadiantVIIKeepsOpponentsStarshipsFromCloakingOnlyHere() {
        assertFalse(InfiltratorMayCloak(true));
        assertTrue(InfiltratorMayCloak(false));
    }

    @Test
    public void MadakorInRadiantVIIKeepsOpponentFromResettingYourTotalBattleDestinyHere() {
        var scn = GetScenario();
        var radiant = scn.GetLSCard("radiant");
        var destroyer = scn.GetDSCard("destroyer");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, radiant, destroyer);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        assertTrue(scn.game().getModifiersQuerying().mayNotResetTotalBattleDestiny(scn.gameState(), scn.LS, scn.DS));
        assertFalse(scn.game().getModifiersQuerying().mayNotResetTotalBattleDestiny(scn.gameState(), scn.DS, scn.DS));
    }

    @Test
    public void MadakorInRadiantVIIIsImmuneToAttritionLessThanFour() {
        var scn = GetScenario();
        var radiant = scn.GetLSCard("radiant");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, radiant);
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), radiant), scn.epsilon);
    }
}
