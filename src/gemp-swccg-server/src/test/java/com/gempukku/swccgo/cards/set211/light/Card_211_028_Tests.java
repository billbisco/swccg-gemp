package com.gempukku.swccgo.cards.set211.light;

import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Persona;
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

public class Card_211_028_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ship", "211_28");
                    put("poe", "204_8");
                    put("biggs", "1_3");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("tie", "1_303");
                    put("cannon", "1_313");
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
    public void BB8InBlackSquadron1StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("ship").getBlueprint();

        assertEquals("BB-8 In Black Squadron 1", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(Math.PI, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(5, card.getManeuver(), scn.epsilon);
        assertEquals(6, card.getHyperspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.RESISTANCE);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_11);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLACK_SQUADRON);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.BLACK_1);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.X_WING);
        }});
    }

    /** Dark Side fires a Boosted TIE Cannon with a destiny of 7 at the starship; may its game text respond? */
    private VirtualTableScenario Fire(String pilot) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("ship"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetLSCard("ship"), scn.GetLSCard(pilot));
        scn.AttachCardsTo(scn.GetDSCard("tie"), scn.GetDSCard("cannon"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("tatooine"));
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(scn.GetDSCard("cannon"));
        scn.DSChooseCard(scn.GetLSCard("ship"));
        for (int i = 0; i < 10 && scn.GetCurrentDecision().getText().contains("ptional response") && !(scn.GetDecidingPlayer().equals(scn.LS) && scn.LSAnyActionsAvailable()); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }

    @Test
    public void BB8InBlackSquadron1MayLoseOneForceToCancelWeaponDestinyWithPoePiloting() {
        var scn = Fire("poe");
        scn.LSUseCardAction(scn.GetLSCard("ship"));
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("ship").isHit());
        assertEquals(1, scn.GetLSLostPileCount());
    }

    @Test
    public void BB8InBlackSquadron1RequiresPoePilotingToCancelWeaponDestiny() {
        var scn = Fire("biggs");
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("ship").isHit());
    }

    @Test
    public void BB8InBlackSquadron1IsImmuneToAttritionLessThanFour() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("ship"));
        scn.BoardAsPilot(scn.GetLSCard("ship"), scn.GetLSCard("biggs"));
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("ship")), scn.epsilon);
    }
}
