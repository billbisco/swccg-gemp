package com.gempukku.swccgo.cards.set207.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Savage Opress */
public class Card_207_023_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "207_23"); // Savage Opress
                    put("maul", "11_54"); // Darth Maul
                    put("ochi", "214_7"); // Ochi
                    put("vader", "216_6"); // Darth Vader, Betrayer Of The Jedi
                    put("asajj", "221_8"); // Asajj Ventress
                    put("baylan", "225_12"); // Baylan Skoll
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SavageOpressStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Savage Opress", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(8, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.SITH);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SITH);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.SEPARATIST);
            add(Icon.VIRTUAL_SET_7);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(Species.DATHOMIRIAN, card.getSpecies());
    }

    private int GetForceUsedToDeploy(String... sith) {
        var scn = GetScenario();
        scn.StartGame();
        for (String name : sith)
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard(name));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.EnsureDSForcePile(7);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("card"), scn.GetDSStartingLocation());
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void SavageOpressDeploysMinusOneForEachOtherSithCharacterOnTableToLimitOfFour() {
        assertEquals(6, GetForceUsedToDeploy("trooper"));
        assertEquals(6 - 2, GetForceUsedToDeploy("maul", "ochi"));
        assertEquals(6 - 4, GetForceUsedToDeploy("maul", "ochi", "vader", "asajj", "baylan"));
    }

    @Test

    public void SavageOpressExchangesCardInHandWithSithCharacterInLostPileOncePerGame() {

        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSFiller(1));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("maul"), scn.GetDSCard("ochi"), scn.GetDSFiller(2));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Exchange");
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("maul"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("maul"));
        assertInZone(Zone.LOST_PILE, scn.GetDSFiller(1), scn.GetDSCard("ochi"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void SavageOpressIsImmuneToAttritionLessThanThree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("card")), scn.epsilon);
    }
}
