package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_012_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("elom", "6_12");
                    put("armor", "1_59");
                    put("trooper", "1_28");
                    put("luke", "1_19");
                    put("leia", "1_17");
                    put("corridor", "1_123");
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
                    put("ugnaught", "5_105");
                    put("alter", "1_234");
                    put("vader", "1_168");
                    put("war", "1_287");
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
    public void ElomStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("elom").getBlueprint();

        assertEquals("Elom", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(Species.ELOM, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void ElomIsPowerPlusThreeOnlyAtSameSiteAsAnImperial() {
        //test1: no Imperial
        //test2: an alien is not an Imperial
        //test3: an Imperial at another site
        //test4: an Imperial at same site
        var scn = GetScenario();
        var elom = scn.GetLSCard("elom");
        var ugnaught = scn.GetDSCard("ugnaught");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), elom);
        assertEquals(1, scn.GetPower(elom)); //test1
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), ugnaught);
        assertEquals(1, scn.GetPower(elom)); //test2
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), stormtrooper);
        assertEquals(1, scn.GetPower(elom)); //test3
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), stormtrooper);
        assertEquals(4, scn.GetPower(elom)); //test4
    }

    @Test
    public void ElomLetsPlastoidArmorDeployOnARebelOrAlienAtSameMobileSite() {
        //test1: on a Rebel or alien at same mobile site as Elom, but not elsewhere
        //test2: a normal Effect, and character is now 'disguised': power +2
        var scn = GetScenario();
        var corridor = scn.GetLSCard("corridor");
        var elom = scn.GetLSCard("elom");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var armor = scn.GetLSCard("armor");

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(corridor, elom, luke);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), trooper);
        scn.MoveCardsToLSHand(armor);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int power = scn.GetPower(luke);
        scn.LSDeployCard(armor);
        assertTrue(scn.LSHasCardChoiceAvailable(luke)); //test1
        assertTrue(scn.LSHasCardChoiceNotAvailable(trooper));
        scn.LSChooseCard(luke);
        scn.PassAllResponses();

        assertTrue(scn.IsAttachedTo(luke, armor));
        assertEquals(power + 2, scn.GetPower(luke)); //test2
    }

    @Test
    public void ElomMustBeAtAMobileSiteForPlastoidArmorToDeploy() {
        var scn = GetScenario();
        var elom = scn.GetLSCard("elom");
        var luke = scn.GetLSCard("luke");
        var armor = scn.GetLSCard("armor");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), elom, luke);
        scn.MoveCardsToLSHand(armor);
        scn.SkipToLSTurn(Phase.DEPLOY);

        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSDeployAvailable(armor));
    }

    @Test
    public void ElomMakesPlastoidArmorImmuneToAlterWhileOnTable() {
        var scn = GetScenario();
        var corridor = scn.GetLSCard("corridor");
        var elom = scn.GetLSCard("elom");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var armor = scn.GetLSCard("armor");
        var alter = scn.GetDSCard("alter");

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(corridor, elom, luke);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.AttachCardsTo(luke, armor);
        scn.MoveCardsToDSHand(alter);
        scn.SkipToPhase(Phase.CONTROL);

        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(alter));
    }
}
