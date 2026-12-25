package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Proton Torpedoes */
public class Card_14_066_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ship", "14_58"); // Bravo Fighter
                    put("wrong", "1_146"); // X-wing
                    put("biggs", "1_3"); // Biggs Darklighter
                    put("naboo", "12_78"); // Naboo (Light)
                    put("bay", "14_48"); // Blockade Flagship: Docking Bay
                    put("card", "14_66"); // Proton Torpedoes
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                    put("flagship", "14_114"); // Blockade Flagship
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ProtonTorpedoesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Proton Torpedoes", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.THEED_PALACE);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.PROTON_TORPEDOES);
            add(Keyword.STARSHIP_WEAPON_THAT_DEPLOYS_ON_STARFIGHTERS);
        }});
    }

    @Test
    public void ProtonTorpedoesCostsOneForceToDeployOnOneOfItsStarfighters() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("ship"), scn.GetLSCard("wrong"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("wrong")));
        scn.LSChooseCard(scn.GetLSCard("ship"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("ship"), scn.GetLSCard("card")));
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    private boolean IsTieHit(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        var system = scn.GetLSStartingLocation();
        var ship = scn.GetLSCard("ship");
        var tie = scn.GetDSCard("tie");
        scn.MoveCardsToLocation(system, ship, tie);
        scn.BoardAsPilot(ship, scn.GetLSCard("biggs"));
        scn.AttachCardsTo(ship, scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(system);
        scn.PassAllResponses();
        assertEquals(3, scn.GetDefense(tie));
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.LSChooseCard(tie);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        return tie.isHit();
    }

    @Test
    public void ProtonTorpedoesHitsAStarshipForOneForceIfDestinyExceedsDefenseValue() {
        assertTrue(IsTieHit(4));
        assertFalse(IsTieHit(3));
    }

    /** Bravo Fighter, landed aboard the Blockade Flagship, needs more than 6 to 'blow it away'. */
    private boolean BlowsAwayFlagship(boolean torpedoes, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("naboo"));
        scn.MoveCardsToLocation(scn.GetLSCard("naboo"), scn.GetDSCard("flagship"));
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetLSCard("ship"));
        if (torpedoes)
            scn.AttachCardsTo(scn.GetLSCard("ship"), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("ship"));
        scn.PassAllResponses();
        if (scn.AwaitingDSForceLossPayment())
            scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        return !scn.GetDSCard("flagship").getZone().isInPlay();
    }

    @Test
    public void ProtonTorpedoesAddsTwoWhenBravoFighterTriesToBlowAwayTheBlockadeFlagship() {
        assertFalse(BlowsAwayFlagship(false, 5));
        assertTrue(BlowsAwayFlagship(true, 5));
        assertFalse(BlowsAwayFlagship(true, 4));
    }
}
