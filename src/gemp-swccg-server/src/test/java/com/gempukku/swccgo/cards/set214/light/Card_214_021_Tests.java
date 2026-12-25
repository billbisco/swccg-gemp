package com.gempukku.swccgo.cards.set214.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_214_021_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("plos", "214_21");
                    put("plo", "210_23");
                    put("anakin", "216_21");
                    put("yavin", "1_135");
                    put("pilot", "1_3");
                }},
                new HashMap<>() {{
                    put("fighter", "1_303");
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
    public void PloKoonsJediStarfighterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("plos").getBlueprint();

        assertEquals("Plo Koon's Jedi Starfighter", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(6, card.getHyperspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_14);
            add(Icon.STARSHIP);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.REPUBLIC);
            add(Icon.CLONE_ARMY);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.JEDI_INTERCEPTOR);
        }});
    }

    @Test
    public void PloKoonsJediStarfighterOnlyJediMayPilotAndManeuverIsPilotsAbility() {
        var scn = GetScenario();
        var plos = scn.GetLSCard("plos");
        var plo = scn.GetLSCard("plo");
        var yavin = scn.GetLSCard("yavin");
        var pilot = scn.GetLSCard("pilot");

        //test1: Jedi may board as pilot, Biggs may not; test2: maneuver equals ability; test3: power only with Plo
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, plos);
        scn.MoveCardsToLSHand(pilot, plo);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(12);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(plo);
        assertTrue(scn.LSHasCardChoiceAvailable(plos)); //test1
        scn.LSChooseCard(plos);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(plos, plo));
        assertEquals(7, scn.GetManeuver(plos)); //test2
        assertEquals(2 + 2 + 2, scn.GetPower(plos)); //test3
        scn.DSPass();
        scn.LSDeployCard(pilot);
        assertTrue(scn.LSHasCardChoiceNotAvailable(plos)); //test1

        scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("plos"));
        scn.BoardAsPilot(scn.GetLSCard("plos"), scn.GetLSCard("anakin"));
        assertEquals(2 + 3, scn.GetPower(scn.GetLSCard("plos"))); //test3
        assertEquals(6, scn.GetManeuver(scn.GetLSCard("plos"))); //test2
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("plos")), scn.epsilon); //test3
    }

    private VirtualTableScenario DrawsBattleDestinyOf(int destiny, String jedi) {
        var scn = GetScenario();
        var yavin = scn.GetLSCard("yavin");
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, scn.GetLSCard("plos"), scn.GetDSCard("fighter"));
        scn.BoardAsPilot(scn.GetLSCard("plos"), scn.GetLSCard(jedi));
        scn.LSStartBattleAndSkipToWeaponsSegment(yavin);
        scn.PrepareLSDestiny(6);
        scn.PrepareLSDestiny(destiny);
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW");
        scn.PassResponses("ABOUT_TO_DRAW");
        return scn;
    }

    @Test
    public void PloKoonsJediStarfighterWhilePloPilotingMayCancelAndRedrawYourBattleDestiny() {
        //test1: Plo; test2: another Jedi; test3: immune to attrition < 3
        var scn = DrawsBattleDestinyOf(1, "plo");
        var plos = scn.GetLSCard("plos");
        for (int i = 0; i < 40 && !(scn.LSAnyDecisionsAvailable() && scn.LSAnyActionsAvailable()); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.LSUseCardAction(plos, "Cancel destiny");
        for (int i = 0; i < 40 && scn.GetLSTotalDestiny() == 0; i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertEquals(6, scn.GetLSTotalDestiny()); //test1
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), plos), scn.epsilon); //test3
        scn = DrawsBattleDestinyOf(1, "anakin");
        for (int i = 0; i < 40 && scn.GetLSTotalDestiny() == 0; i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertEquals(1, scn.GetLSTotalDestiny()); //test2
    }
}
