package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_9_69_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("gray1", "9_69");
                    put("salm", "9_9");
                    put("kian", "9_20");
                    put("luke", "1_19");
                    put("cannon", "2_81");
                    put("system", "1_127");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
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
    public void GraySquadron1StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("gray1").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.STARSHIP);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GRAY_SQUADRON);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.Y_WING);
        }});
    }

    @Test
    public void GraySquadron1CarriesTwoPilotsOrPassengers() {
        var scn = GetScenario();
        var gray1 = scn.GetLSCard("gray1");
        var salm = scn.GetLSCard("salm");
        var luke = scn.GetLSCard("luke");
        var system = scn.GetLSCard("system");
        var trooper = scn.GetLSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, gray1);
        scn.BoardAsPilot(gray1, luke);
        scn.MoveCardsToLSHand(salm, trooper);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(4);
        scn.LSDeployCard(trooper);
        assertTrue(scn.LSHasCardChoiceAvailable(gray1));
        scn.LSChooseCard(gray1);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPassenger(gray1, trooper));
        scn.DSPass();
        scn.LSDeployCard(salm);
        assertFalse(scn.LSHasCardChoiceAvailable(gray1));
    }

    /** Luke flies Gray Squadron 1 and fires the ion cannon at a TIE Fighter (maneuver 3). */
    private void FireIonCannon(VirtualTableScenario scn, int destiny) {
        var gray1 = scn.GetLSCard("gray1");
        var luke = scn.GetLSCard("luke");
        var cannon = scn.GetLSCard("cannon");
        var system = scn.GetLSCard("system");
        var tie = scn.GetDSCard("tie");
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, gray1, tie);
        scn.BoardAsPilot(gray1, luke);
        scn.AttachCardsTo(gray1, cannon);
        scn.LSStartBattleAndSkipToWeaponsSegment(system);
        scn.DrainLSForcePileTo(0);
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(cannon, "Fire");
        scn.LSChooseCard(tie);
        scn.PassWeaponFireWithDestinyDraw();
    }

    @Test
    public void GraySquadron1IonCannonFiresFreeAboardWithDestinyPlusTwo() {
        var scn = GetScenario();
        //test1: with no Force; 2 + 2 exceeds 3
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        FireIonCannon(scn, 2);
        assertTrue(scn.IsIonized(tie)); //test1
    }

    @Test
    public void GraySquadron1IonCannonMissesWhenDestinyPlusTwoEqualsDefenseValue() {
        var scn = GetScenario();
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        FireIonCannon(scn, 1);
        assertFalse(scn.IsIonized(tie));
    }

    @Test
    public void GraySquadron1ImmuneToAttritionLessThanFourWhenSalmOrKianPiloting() {
        var scn = GetScenario();
        var gray1 = scn.GetLSCard("gray1");
        var salm = scn.GetLSCard("salm");
        var kian = scn.GetLSCard("kian");
        var luke = scn.GetLSCard("luke");
        var system = scn.GetLSCard("system");

        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, gray1);
        scn.BoardAsPilot(gray1, luke);
        var query = scn.game().getModifiersQuerying();
        assertEquals(0, query.getImmunityToAttritionLessThan(scn.gameState(), gray1), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke);
        scn.BoardAsPilot(gray1, salm);
        assertEquals(4, query.getImmunityToAttritionLessThan(scn.gameState(), gray1), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), salm);
        scn.BoardAsPilot(gray1, kian);
        assertEquals(4, query.getImmunityToAttritionLessThan(scn.gameState(), gray1), scn.epsilon);
    }

    @Test
    public void GraySquadron1NotImmuneToAttritionWhenSalmIsOnlyAPassenger() {
        var scn = GetScenario();
        var gray1 = scn.GetLSCard("gray1");
        var salm = scn.GetLSCard("salm");
        var luke = scn.GetLSCard("luke");
        var system = scn.GetLSCard("system");

        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, gray1);
        scn.BoardAsPilot(gray1, luke);
        scn.BoardAsPassenger(gray1, salm);
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), gray1), scn.epsilon);
    }
}
