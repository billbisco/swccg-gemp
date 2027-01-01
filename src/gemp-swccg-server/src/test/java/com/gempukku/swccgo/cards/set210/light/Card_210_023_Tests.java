package com.gempukku.swccgo.cards.set210.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_210_023_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("plo", "210_23");
                    put("ahsoka", "223_4"); // Ahsoka, Friend Of The Family
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("jsf", "601_170"); // Jedi Starfighter ([Episode I] starfighter)
                    put("jsf2", "601_170");
                    put("xwing", "1_146");
                    put("ywing", "1_147");
                    put("tibrin", "6_87");
                }},
                new HashMap<>() {{
                    put("st1", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void PloKoonStatsAreCorrect() {
        /**
         * Title: Plo Koon
         * Side: Light
         * Type: Jedi Master
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 5
         * Power: 5
         * Ability: 7
         * Forfeit: 5
         * Icons: Jedi Master, Pilot, Warrior, Coruscant, Episode I, Virtual Set 10
         * Keywords: Jedi Council Member
         * Species: Kel Dor
         * Persona: Plo
         * Set: Virtual Set 10
         * Lore: Kel Dor Jedi Council member descended from a long line of Jedi. Known for exceptional sensory skills, Plo Koon's control of the Force is unmatched by most.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("plo").getBlueprint();

        assertEquals("Plo Koon", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Kel Dor Jedi Council member descended from a long line of Jedi. Known for exceptional sensory skills, Plo Koon's control of the Force is unmatched by most.", card.getLore());
        assertEquals(Species.KEL_DOR, card.getSpecies());
        assertTrue(card.hasPersona(Persona.PLO));
        assertEquals(ExpansionSet.SET_10, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.JEDI_MASTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JEDI_MASTER);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_10);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.JEDI_COUNCIL_MEMBER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private int CostTo(String deploying, String onTable, boolean sameLocation) {
        var scn = Start();
        if (onTable != null) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard(onTable));
        scn.MoveCardsToLSHand(scn.GetLSCard(deploying));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(12);
        scn.SkipToPhase(Phase.DEPLOY);
        int pile = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard(deploying));
        scn.LSChooseCard(sameLocation ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(sameLocation ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation(), scn.GetLSCard(deploying));
        return pile - scn.GetLSForcePileCount();
    }

    @Test
    public void PloKoonDeploysForTwoLessToSameLocationAsAhsoka() {
        assertEquals(5, CostTo("plo", null, true));
        assertEquals(3, CostTo("plo", "ahsoka", true));
        assertEquals(5, CostTo("plo", "ahsoka", false));
        assertEquals(5, CostTo("plo", "luke", true));
    }

    @Test
    public void PloKoonMakesAhsokaDeployForTwoLessToSameLocation() {
        int cost = CostTo("ahsoka", null, true);
        assertEquals(cost - 2, CostTo("ahsoka", "plo", true));
        assertEquals(cost, CostTo("ahsoka", "plo", false));
        assertEquals(CostTo("luke", null, true), CostTo("luke", "plo", true));
    }

    @Test
    public void PloKoonLosesTopCardOfForcePileToProtectYourCharacterForTurn() {
        //test1: only your characters here; test2: the top card of Force Pile is lost; test3: forfeit +2 and immunity; test4: once per turn; test5: ends with the turn
        var scn = Start();
        var site = scn.GetLSStartingLocation();
        var trooper = scn.GetLSCard("trooper");
        scn.MoveCardsToLocation(site, scn.GetLSCard("plo"), trooper, scn.GetDSCard("st1"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        var top = scn.GetTopOfLSForcePile();
        int forfeit = scn.GetForfeit(trooper);
        scn.LSUseCardAction(scn.GetLSCard("plo"), "Lose top card of Force Pile");
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("plo"), trooper));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("luke"))); //test1
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("st1")));
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(top)); //test2
        assertEquals(forfeit + 2, scn.GetForfeit(trooper)); //test3
        assertTrue(FullyImmune(scn, trooper));
        assertFalse(FullyImmune(scn, scn.GetLSCard("plo")));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("plo"), "Force Pile")); //test4
        scn.SkipToDSTurn();
        assertEquals(forfeit, scn.GetForfeit(trooper)); //test5
        assertFalse(FullyImmune(scn, trooper));
    }

    @Test
    public void PloKoonNeedsForcePileCard() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("plo"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(0);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("plo"), "Force Pile"));
    }

    @Test
    public void PloKoonMayChoosePilotedEpisodeIStarfighterHere() {
        //test1: piloted [Episode I] starfighter; test2: unpiloted one; test3: other starfighter
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("jsf"), scn.GetLSCard("jsf2"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetLSCard("jsf"), scn.GetLSCard("plo"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("plo"), "Lose top card of Force Pile");
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("jsf"))); //test1
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("jsf2"))); //test2
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("xwing"))); //test3
        int forfeit = scn.GetForfeit(scn.GetLSCard("jsf"));
        scn.LSChooseCard(scn.GetLSCard("jsf"));
        scn.PassAllResponses();
        assertEquals(forfeit + 2, scn.GetForfeit(scn.GetLSCard("jsf")));
        assertTrue(FullyImmune(scn, scn.GetLSCard("jsf")));
    }

    @Test
    public void PloKoonAddsTwoToPowerOfAnythingHePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("ywing"));
        int power = scn.GetPower(scn.GetLSCard("ywing"));
        scn.BoardAsPilot(scn.GetLSCard("ywing"), scn.GetLSCard("plo"));
        assertEquals(power + 2, scn.GetPower(scn.GetLSCard("ywing")));
    }

    private boolean FullyImmune(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card) == Float.MAX_VALUE;
    }
}
