package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_14_026_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("amidala", "14_26");
                    put("panaka", "14_23");
                    put("luke", "1_19");
                    put("leia", "1_17");
                    put("hallway", "14_51");
                }},
                new HashMap<>() {{
                    put("beaten", "5_163");
                    put("sniper", "2_139");
                    put("vader", "1_168");
                    put("saber", "1_324");
                    put("trooper", "1_194");
                    put("rifle", "1_317");
                    put("guard", "12_100");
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
    public void QueenAmidalaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("amidala").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.REPUBLIC);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.LEADER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.AMIDALA);
        }});
    }

    @Test
    public void QueenAmidalaDeploysForOneLessToNaboo() {
        var scn = GetScenario();
        var amidala = scn.GetLSCard("amidala");
        var hallway = scn.GetLSCard("hallway");

        scn.StartGame();
        scn.MoveLocationToTable(hallway);
        scn.MoveCardsToLSHand(amidala);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(amidala, hallway);
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }

    @Test
    public void QueenAmidalaDeploysForFullCostElsewhere() {
        var scn = GetScenario();
        var amidala = scn.GetLSCard("amidala");
        var hallway = scn.GetLSCard("hallway");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(hallway);
        scn.MoveCardsToLSHand(amidala);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(amidala, site);
        assertEquals(force - 4, scn.GetLSForcePileCount());
    }

    @Test
    public void QueenAmidalaAddsTwoToDefenseValueOfHerselfAndYourOtherRepublicCharactersPresent() {
        var scn = GetScenario();
        //test1: Amidala (ability 4) and Panaka (ability 3)
        //test2: not a Rebel, not the opponent's Republic character
        //test3: not a Republic character at another site
        var amidala = scn.GetLSCard("amidala");
        var panaka = scn.GetLSCard("panaka");
        var luke = scn.GetLSCard("luke");
        var guard = scn.GetDSCard("guard");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, amidala, panaka, luke, guard);
        assertEquals(4 + 2, scn.GetDefense(amidala)); //test1
        assertEquals(3 + 2, scn.GetDefense(panaka));
        assertEquals(4, scn.GetDefense(luke)); //test2
        assertEquals(1, scn.GetDefense(guard));
        scn.MoveCardsToLocation(chasm, panaka);
        assertEquals(3, scn.GetDefense(panaka)); //test3
        assertEquals(4 + 2, scn.GetDefense(amidala));
    }

    @Test
    public void QueenAmidalaMakesHerselfAndYourOtherRepublicCharactersPresentImmuneToAttritionLessThanThree() {
        var scn = GetScenario();
        //test1: Amidala and Panaka
        //test2: not the opponent's Republic character
        //test3: not Panaka at another site
        var amidala = scn.GetLSCard("amidala");
        var panaka = scn.GetLSCard("panaka");
        var guard = scn.GetDSCard("guard");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        var q = scn.game().getModifiersQuerying();
        scn.MoveCardsToLocation(site, amidala, panaka, guard);
        assertEquals(3, q.getImmunityToAttritionLessThan(scn.gameState(), amidala), scn.epsilon); //test1
        assertEquals(3, q.getImmunityToAttritionLessThan(scn.gameState(), panaka), scn.epsilon);
        assertEquals(0, q.getImmunityToAttritionLessThan(scn.gameState(), guard), scn.epsilon); //test2
        scn.MoveCardsToLocation(chasm, panaka);
        assertEquals(0, q.getImmunityToAttritionLessThan(scn.gameState(), panaka), scn.epsilon); //test3
    }

    @Test
    public void QueenAmidalaAndOtherRepublicCharactersPresentAreImmuneToYouAreBeaten() {
        var scn = GetScenario();
        //test1: Luke may be targeted, Amidala and Panaka may not
        var amidala = scn.GetLSCard("amidala");
        var panaka = scn.GetLSCard("panaka");
        var luke = scn.GetLSCard("luke");
        var beaten = scn.GetDSCard("beaten");
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, vader, amidala, panaka, luke);
        scn.AttachCardsTo(vader, saber);
        scn.MoveCardsToDSHand(beaten);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(2);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(beaten, "Prevent");
        scn.DSExpectDecision("Choose");
        assertTrue(scn.DSHasCardChoiceAvailable(luke)); //test1
        assertFalse(scn.DSHasCardChoiceAvailable(amidala));
        assertFalse(scn.DSHasCardChoiceAvailable(panaka));
    }

    /** Dark Side plays Sniper to fire the stormtrooper's blaster rifle in the control phase. */
    private void DSPlaysSniper(VirtualTableScenario scn) {
        var sniper = scn.GetDSCard("sniper");
        var trooper = scn.GetDSCard("trooper");
        var rifle = scn.GetDSCard("rifle");
        scn.AttachCardsTo(trooper, rifle);
        scn.MoveCardsToDSHand(sniper);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.CONTROL);
    }

    @Test
    public void QueenAmidalaAndOtherRepublicCharactersPresentAreImmuneToSniper() {
        var scn = GetScenario();
        //test1: only Luke and Leia may be targeted
        var amidala = scn.GetLSCard("amidala");
        var panaka = scn.GetLSCard("panaka");
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");
        var sniper = scn.GetDSCard("sniper");
        var trooper = scn.GetDSCard("trooper");
        var rifle = scn.GetDSCard("rifle");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, trooper, amidala, panaka, luke, leia);
        DSPlaysSniper(scn);
        scn.DSPlayCard(sniper);
        scn.DSChooseCard(rifle);
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoicesAvailable(luke, leia)); //test1
        assertTrue(scn.DSHasCardChoicesNotAvailable(amidala, panaka));
    }

    @Test
    public void QueenAmidalaDoesNotProtectRepublicCharactersFromSniperAtAnotherSite() {
        var scn = GetScenario();
        var amidala = scn.GetLSCard("amidala");
        var panaka = scn.GetLSCard("panaka");
        var luke = scn.GetLSCard("luke");
        var sniper = scn.GetDSCard("sniper");
        var trooper = scn.GetDSCard("trooper");
        var rifle = scn.GetDSCard("rifle");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, trooper, panaka, luke);
        scn.MoveCardsToLocation(chasm, amidala);
        DSPlaysSniper(scn);
        scn.DSPlayCard(sniper);
        scn.DSChooseCard(rifle);
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoiceAvailable(panaka));
    }
}
