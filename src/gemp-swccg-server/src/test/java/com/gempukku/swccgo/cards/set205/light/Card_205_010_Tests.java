package com.gempukku.swccgo.cards.set205.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_205_010_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tycho", "205_10");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                    put("executor", "4_167");
                    put("slave", "201_40");
                    put("boba", "5_91");
                    put("endor", "8_157");
                    put("deathStarII", "9_142");
                    put("reactor", "9_146");
                    put("capacitors", "9_143");
                    put("operational", "9_135");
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
    public void TychoInGreenSquadron3StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("tycho").getBlueprint();

        assertEquals("Tycho In Green Squadron 3", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_5, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(5, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_5);
            add(Icon.STARSHIP);
            add(Icon.NAV_COMPUTER);
            add(Icon.PILOT);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GREEN_SQUADRON);
        }});
    }

    @Test
    public void TychoInGreenSquadron3DeploysAsReact() {
        var scn = GetScenario();
        var tycho = scn.GetLSCard("tycho");
        var tie = scn.GetDSCard("tie");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, tie);
        scn.MoveCardsToLSHand(tycho);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(dsSite);
        scn.LSPlayCard(tycho);
        scn.PassAllResponses();
        scn.LSChooseCard(dsSite);
        scn.PassAllResponses();
        assertAtLocation(dsSite, tycho);
    }

    @Test
    public void TychoInGreenSquadron3CancelsImmunityToAttritionOfAStarfighterInBattle() {
        var scn = GetScenario();
        var tycho = scn.GetLSCard("tycho");
        var executor = scn.GetDSCard("executor");
        var slave = scn.GetDSCard("slave");
        var boba = scn.GetDSCard("boba");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, slave, tycho, executor);
        scn.BoardAsPilot(slave, boba);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.DSPass();
        assertTrue(scn.game().getModifiersQuerying().hasAnyImmunityToAttrition(scn.gameState(), slave));
        scn.LSUseCardAction(tycho, "Cancel immunity to attrition");
        assertTrue(scn.LSHasCardChoiceNotAvailable(executor));
        scn.LSChooseCard(slave);
        scn.PassAllResponses();
        assertFalse(scn.game().getModifiersQuerying().hasAnyImmunityToAttrition(scn.gameState(), slave));
    }

    private boolean BlowsAwayDeathStarIIWithDestiny(int destiny) {
        var scn = GetScenario();
        var deathStarII = scn.GetDSCard("deathStarII");
        var tycho = scn.GetLSCard("tycho");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("endor"));
        scn.MoveLocationToTable(deathStarII);
        deathStarII.setSystemOrbited("Endor");
        scn.MoveLocationToTable(scn.GetDSCard("capacitors"));
        scn.MoveLocationToTable(scn.GetDSCard("reactor"));
        scn.AttachCardsTo(scn.GetDSCard("reactor"), scn.GetDSCard("operational"));
        scn.MoveCardsToLocation(scn.GetDSCard("reactor"), tycho);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetDSCard("operational"), "Attempt to 'blow away' Death Star II");
        scn.LSChooseCard(tycho);
        scn.LSChooseCard(tycho);
        scn.PassAllResponses();
        return scn.LSDecisionAvailable("Choose starship to move");
    }

    @Test
    public void TychoInGreenSquadron3AddsThreeToItsDeathStarIIEpicEventDestiny() {
        //ability 2, 1 from Reactor Core and 3 from Tycho; the total must be more than 8
        assertTrue(BlowsAwayDeathStarIIWithDestiny(3));
        assertFalse(BlowsAwayDeathStarIIWithDestiny(2));
    }
}
