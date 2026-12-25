package com.gempukku.swccgo.cards.set214.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import com.gempukku.swccgo.logic.modifiers.ModifierType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** ARC-170 Starfighter */
public class Card_214_014_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "214_14");
                    put("luke", "1_19");
                    put("yavin", "1_135");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ARC170StarfighterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("ARC-170 Starfighter", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SET_14, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(1, card.getPilotOrPassengerCapacity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.REPUBLIC);
            add(Icon.CLONE_ARMY);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_14);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.RECONNAISSANCE_FIGHTER);
        }});
    }

    private boolean MayNotReact(VirtualTableScenario scn, String player) {
        return scn.game().getModifiersQuerying().getModifiersAffectingCard(scn.game().getGameState(), ModifierType.MAY_NOT_REACT_TO_LOCATION, scn.GetLSCard("yavin")).stream().anyMatch(m -> m.isForPlayer(player));
    }

    @Test
    public void ARC170StarfighterPermanentPilotProvidesAbilityOfTwoAndKeepsOpponentFromReacting() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("xwing"));
        assertFalse(MayNotReact(scn, scn.DS));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("card"));
        assertEquals(3, scn.GetPower(scn.GetLSCard("card")));
        assertEquals(2, scn.game().getModifiersQuerying().getAbility(scn.game().getGameState(), scn.GetLSCard("card"), true), scn.epsilon);
        assertTrue(MayNotReact(scn, scn.DS));
        assertFalse(MayNotReact(scn, scn.LS));
    }

    @Test
    public void ARC170StarfighterAboutToBeLostBeforeDamageSegmentIsLostAtEndOfBattleInstead() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("card"), scn.GetDSCard("tie"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("vader"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("luke"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("yavin"));
        scn.DSExecuteAdHocEffect(scn.GetDSCard("tie"), new LoseCardFromTableEffect(new TopLevelGameTextAction(scn.GetDSCard("tie"), scn.DS, scn.GetDSCard("tie").getCardId()), scn.GetLSCard("card")));
        scn.PassAllResponsesUntil("weapon");
        assertTrue(scn.IsActiveBattle());
        assertAtLocation(scn.GetLSCard("yavin"), scn.GetLSCard("card"));
        for (int i = 0; i < 60 && scn.IsActiveBattle(); i++) {
            if (scn.LSDecisionAvailable("Choose Force to lose or a card from battle"))
                scn.LSPayBattleDamageFromReserveDeck();
            else if (scn.DSDecisionAvailable("Choose Force to lose or a card from battle"))
                scn.DSPayBattleDamageFromReserveDeck();
            else if (scn.GetCurrentDecision().getText().contains("battle destiny?"))
                scn.PlayerDecided(scn.GetDecidingPlayer(), "1");
            else
                scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("card")));
    }
}
