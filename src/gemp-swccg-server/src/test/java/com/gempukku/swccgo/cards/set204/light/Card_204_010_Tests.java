package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.common.Agenda;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_204_010_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("mothma", "204_10");
                    put("corvette", "1_140");
                    put("yavin", "1_135");
                    put("chandrila", "8_67");
                    put("tapes", "203_14");
                    put("r2d2", "2_14");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                }},
                20,
                20,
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
    public void SenatorMonMothmaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("mothma").getBlueprint();

        assertEquals("Senator Mon Mothma", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_4);
            add(Icon.REBEL);
            add(Icon.REPUBLIC);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.SENATOR);
            add(Keyword.LEADER);
        }});
        assertTrue(card.hasPersona(Persona.MON_MOTHMA));
    }

    @Test
    public void SenatorMonMothmaDeploysMinusOneAboardYourCapitalStarship() {
        var scn = GetScenario();
        var mothma = scn.GetLSCard("mothma");
        var corvette = scn.GetLSCard("corvette");
        var yavin = scn.GetLSCard("yavin");

        //test1: to a site; test2: aboard
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, corvette);
        scn.MoveCardsToLSHand(mothma);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(mothma);
        scn.LSChooseCard(corvette);
        scn.PassAllResponses();
        assertEquals(force - (3 - 1), scn.GetLSForcePileCount());
        assertEquals(1, scn.game().getModifiersQuerying().getPolitics(scn.gameState(), mothma), scn.epsilon);
        assertTrue(scn.game().getModifiersQuerying().hasAgenda(scn.gameState(), mothma, Agenda.REBELLION));
    }

    @Test
    public void SenatorMonMothmaDeploysChandrilaFromReserveDeckOncePerGame() {
        var scn = GetScenario();
        var mothma = scn.GetLSCard("mothma");
        var yavin = scn.GetLSCard("yavin");
        var chandrila = scn.GetLSCard("chandrila");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, mothma);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(chandrila, yavin);
        scn.LSUseCardAction(mothma, "Chandrila");
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(chandrila);
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, chandrila);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(mothma));
    }

    private VirtualTableScenario LukeDrawsBattleDestiny(boolean tapesOnTable) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("mothma"), scn.GetLSCard("r2d2"));
        if (tapesOnTable) {
            scn.AttachCardsTo(scn.GetLSCard("r2d2"), scn.GetLSCard("tapes"));
        }
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(5);
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW");
        scn.PassResponses("ABOUT_TO_DRAW");
        return scn;
    }

    @Test
    public void SenatorMonMothmaTakesJustDrawnBattleDestinyIntoHandWhileStolenDataTapesOnTable() {
        //test1: with Stolen Data Tapes; test2: without
        var scn = LukeDrawsBattleDestiny(true);
        var mothma = scn.GetLSCard("mothma");
        for (int i = 0; i < 40 && !(scn.LSAnyDecisionsAvailable() && scn.LSAnyActionsAvailable()); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.LSUseCardAction(mothma);
        scn.PassAllResponses();
        assertInHand(scn.GetLSDestiny(5)); //test1
        scn = LukeDrawsBattleDestiny(false);
        scn.DSPass();
        assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("mothma"))); //test2
    }
}
