package com.gempukku.swccgo.cards.set216.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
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

/** Scarif */
public class Card_216_013_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                    put("spy", "3_11");
                    put("profundity", "207_18");
                }},
                new HashMap<>() {{
                    put("card", "216_13");
                    put("beach", "216_14");
                    put("gate", "216_18");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ScarifStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Scarif", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_16, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_16);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** The Force used by Light Side to deploy this character to Scarif: Beach. */
    private int GetDeployCost(String character, boolean withGate) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("beach"));
        if (withGate)
            scn.AttachCardsTo(scn.GetDSCard("card"), scn.GetDSCard("gate"));
        scn.MoveCardsToLSHand(scn.GetLSCard(character));
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard(character));
        scn.LSChooseCard(scn.GetDSCard("beach"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("beach"), scn.GetLSCard(character));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void ScarifWhileShieldGateHereOpponentsNonSpyCharactersDeployPlusOneToScarifSites() {
        assertEquals(GetDeployCost("trooper", false) + 1, GetDeployCost("trooper", true));
        assertEquals(GetDeployCost("spy", false), GetDeployCost("spy", true));
    }

    @Test
    public void ScarifWhileProfundityHereAddsTwoToAttemptsToBlowAwayShieldGate() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.AttachCardsTo(scn.GetDSCard("card"), scn.GetDSCard("gate"));
        assertEquals(5, scn.game().getModifiersQuerying().getBlowAwayShieldGateAttemptTotal(scn.game().getGameState(), 5), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetLSCard("profundity"));
        assertEquals(5 + 2, scn.game().getModifiersQuerying().getBlowAwayShieldGateAttemptTotal(scn.game().getGameState(), 5), scn.epsilon);
    }
}
