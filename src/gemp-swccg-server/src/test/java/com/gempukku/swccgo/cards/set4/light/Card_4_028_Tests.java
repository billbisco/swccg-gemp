package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.Icon;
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

/** No Disintegrations! */
public class Card_4_028_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooper", "1_28"); // Rebel Trooper
                    put("leia", "1_17"); // Leia Organa
                    put("card", "4_28"); // No Disintegrations!
                }},
                new HashMap<>() {{
                    put("boba", "5_91"); // Boba Fett
                    put("vader", "1_168"); // Darth Vader
                    put("bossk", "4_92"); // Bossk
                    put("emperor", "9_109"); // Emperor Palpatine
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void NoDisintegrationsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("No Disintegrations!", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    /** Luke is forfeited in a battle against Boba Fett and Bossk (or the Emperor); Vader may be on table elsewhere. */
    private VirtualTableScenario Forfeit(String rebel, boolean withHunters, boolean withVader) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(site, scn.GetLSCard(rebel), scn.GetDSCard("emperor"));
        if (withHunters)
            scn.MoveCardsToLocation(site, scn.GetDSCard("boba"), scn.GetDSCard("bossk"));
        if (withVader)
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(4);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
        scn.PassAllResponses();
        scn.LSPayBattleDamageFromCardInPlay(scn.GetLSCard(rebel));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void NoDisintegrationsOpponentLosesThreeForceWhenARebelOfAbilityThreeIsLost() {
        var scn = Forfeit("luke", true, false);
        int life = scn.GetDSLifeForceRemaining();
        assertTrue(scn.AwaitingDSForceLossPayment());
        for (int i = 0; i < 3; ++i) {
            scn.DSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        assertEquals(life - 3, scn.GetDSLifeForceRemaining());
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("boba"), scn.GetDSCard("bossk"));
    }

    @Test
    public void NoDisintegrationsWithVaderOnTableOneBountyHunterOfYourChoiceIsLostToo() {
        var scn = Forfeit("luke", true, true);
        for (int i = 0; i < 3; ++i) {
            scn.DSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSCard("boba"), scn.GetDSCard("bossk")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("emperor")));
        scn.LSChooseCard(scn.GetDSCard("bossk"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("bossk"));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("boba"));
    }

    @Test
    public void NoDisintegrationsNeedsABountyHunterAndAbilityOfMoreThanTwo() {
        assertFalse(Forfeit("luke", false, true).AwaitingDSForceLossPayment());
        assertFalse(Forfeit("trooper", true, true).AwaitingDSForceLossPayment());
    }
}
