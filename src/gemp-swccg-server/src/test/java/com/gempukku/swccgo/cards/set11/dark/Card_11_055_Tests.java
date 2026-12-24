package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Darth Maul */
public class Card_11_055_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("mace", "12_13"); // Mace Windu
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("leia", "1_17"); // Leia Organa
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "11_55"); // Darth Maul
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DarthMaulStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Darth Maul", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(7, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(6, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(8, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(8, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.SITH);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SITH);
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertTrue(card.hasPersona(Persona.MAUL));
    }

    private int GetForceUsedToDeploy(boolean toTatooine) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.DSActivateForceCheat(9);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("card"), toTatooine ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation());
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void DarthMaulDeploysForTwoLessToTatooineOnly() {
        assertEquals(8 - 2, GetForceUsedToDeploy(true));
        assertEquals(8, GetForceUsedToDeploy(false));
    }

    /** Your control phase: Darth Maul is present with Mace Windu, Luke and Leia, and Obi-Wan is at another site. */
    private VirtualTableScenario GetControlPhase() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("card"), scn.GetLSCard("mace"), scn.GetLSCard("luke"), scn.GetLSCard("leia"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obi"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    /** Maul duels Mace Windu; each player draws the two given destinies. */
    private VirtualTableScenario GetDuel(int dark1, int dark2, int light1, int light2) {
        var scn = GetControlPhase();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Duel");
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("mace")));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetLSCard("luke"), scn.GetLSCard("leia"), scn.GetLSCard("obi")));
        scn.DSChooseCard(scn.GetLSCard("mace"));
        scn.PassAllResponses();
        int lost = scn.GetDSLostPileCount();
        scn.DSPayForceLossFromReserveDeck();
        assertEquals(lost + 1, scn.GetDSLostPileCount());
        scn.PrepareDSDestiny(dark2);
        scn.PrepareDSDestiny(dark1);
        scn.PrepareLSDestiny(light2);
        scn.PrepareLSDestiny(light1);
        scn.PassAllResponsesUntil("Choose Control action");
        return scn;
    }

    @Test
    public void DarthMaulMakesOpponentsJediLostWhenYourDuelTotalIsHigher() {
        var scn = GetDuel(3, 3, 5, 0);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("mace"));
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetDSCard("card"));
    }

    @Test
    public void DarthMaulIsLostWhenOpponentsDuelTotalIsHigher() {
        var scn = GetDuel(5, 0, 3, 3);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("card"));
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("mace"));
    }

    @Test
    public void DarthMaulMayDuelOnlyOncePerControlPhase() {
        var scn = GetDuel(4, 1, 2, 3);
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("mace"), scn.GetDSCard("card"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Duel"));
    }

    @Test
    public void DarthMaulMayNotDuelOutsideYourControlPhase() {
        var scn = GetControlPhase();
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Duel"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Duel"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Duel"));
    }

    private int GetOpponentsAbilityWith(boolean maulAtSite, String... characters) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(maulAtSite ? site : scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        for (String name : characters)
            scn.MoveCardsToLocation(site, scn.GetLSCard(name));
        return scn.GetLSAbilityAtLocation(site);
    }

    @Test
    public void DarthMaulMakesOpponentsTotalAbilityZeroUnlessCharacterOfAbilityGreaterThanThreeHere() {
        assertEquals(3 + 1, GetOpponentsAbilityWith(false, "leia", "trooper"));
        assertEquals(0, GetOpponentsAbilityWith(true, "leia", "trooper"));
        assertEquals(3 + 4, GetOpponentsAbilityWith(true, "leia", "luke"));
    }

    @Test
    public void DarthMaulIsImmuneToAttritionLessThanFive() {
        var scn = GetControlPhase();
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("card")), scn.epsilon);
    }
}
