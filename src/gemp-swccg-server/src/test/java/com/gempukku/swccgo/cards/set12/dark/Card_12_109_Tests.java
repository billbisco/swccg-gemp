package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

public class Card_12_109_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("senator", "12_28");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("keder", "12_109");
                    put("coruscant", "12_166");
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
    public void KederTheBlackStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("keder").getBlueprint();

        assertEquals("Keder The Black", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.REPUBLIC);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
            add(Keyword.CORUSCANT_GUARD);
            add(Keyword.ASSASSIN);
        }});
    }

    /** What Keder uses to deploy to the site as an Undercover spy. */
    private int DeployCost(boolean toCoruscant) {
        var scn = GetScenario();
        var keder = scn.GetDSCard("keder");
        var coruscant = scn.GetDSCard("coruscant");
        scn.StartGame();
        scn.MoveLocationToTable(coruscant);
        scn.MoveCardsToDSHand(keder);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(5);
        int force = scn.GetDSForcePileCount();
        var site = toCoruscant ? coruscant : scn.GetDSStartingLocation();
        scn.DSDeployCardAndPassResponses(keder, site);
        assertAtLocation(site, keder);
        assertTrue(keder.isUndercover());
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void KederTheBlackDeploysAsUndercoverSpyForTwoLessOnCoruscant() {
        assertEquals(4, DeployCost(false));
        assertEquals(2, DeployCost(true));
    }

    /** Keder breaks cover to target Senator Palpatine (politics 4) and draws the given destiny. */
    private VirtualTableScenario TargetSenator(int destiny) {
        var scn = GetScenario();
        var keder = scn.GetDSCard("keder");
        var senator = scn.GetLSCard("senator");
        var trooper = scn.GetLSCard("trooper");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, senator, trooper);
        scn.MoveCardsToOpponentLocation(site, keder);
        scn.MakeCardGoUndercover(keder);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(keder, "Break cover");
        assertTrue(scn.DSHasCardChoiceNotAvailable(trooper));
        scn.DSChooseCard(senator);
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void KederTheBlackAndTargetAreLostWhenDestinyPlusOneExceedsPolitics() {
        var scn = TargetSenator(4);
        var keder = scn.GetDSCard("keder");
        var senator = scn.GetLSCard("senator");
        scn.DSChooseCard(keder);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, keder, senator);
    }

    @Test
    public void KederTheBlackOnlyBreaksCoverWhenDestinyPlusOneEqualsPolitics() {
        var scn = TargetSenator(3);
        var keder = scn.GetDSCard("keder");
        var senator = scn.GetLSCard("senator");
        var site = scn.GetDSStartingLocation();
        assertAtLocation(site, keder, senator);
        assertFalse(keder.isUndercover());
    }
}
