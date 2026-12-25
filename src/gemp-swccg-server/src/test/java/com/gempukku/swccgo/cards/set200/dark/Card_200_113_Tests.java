package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.CardType;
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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Tarkin Doctrine */
public class Card_200_113_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("coruscant", "7_116"); // Coruscant
                    put("kessel", "1_126"); // Kessel
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("card", "200_113"); // Tarkin Doctrine
                    put("deathstar", "2_143"); // Death Star
                    put("devastator", "1_301"); // Devastator
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TarkinDoctrineStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Tarkin Doctrine", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }
    /** Dark Side's control phase with this Effect on the Death Star at parsec 0; the given starship controls the given system. */
    private VirtualTableScenario GetControl(String starship, String system) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("deathstar"));
        scn.MoveLocationToTable(scn.GetLSCard("coruscant"));
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.SkipToLSTurn();
        scn.AttachCardsTo(scn.GetDSCard("deathstar"), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard(system), scn.GetDSCard(starship));
        scn.SkipToDSTurn(Phase.CONTROL);
        return scn;
    }

    @Test
    public void TarkinDoctrineMakesOpponentLoseOneForceForBattlegroundSystemControlledByStarDestroyerWithinTwoParsecs() {
        var scn = GetControl("devastator", "coruscant");
        int life = scn.GetLSLifeForceRemaining();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Make opponent lose 1 Force");
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        assertEquals(life - 1, scn.GetLSLifeForceRemaining());
    }

    @Test
    public void TarkinDoctrineDoesNotCountSystemFartherAway() {
        var scn = GetControl("devastator", "kessel");
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void TarkinDoctrineDoesNotCountSystemControlledWithoutStarDestroyer() {
        var scn = GetControl("tie", "coruscant");
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void TarkinDoctrineIsCanceledWhenOpponentControlsDeathStarSystem() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("deathstar"));
        scn.AttachCardsTo(scn.GetDSCard("deathstar"), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("deathstar"), scn.GetLSCard("xwing"));
        scn.SkipToPhase(Phase.CONTROL);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("card"));
    }
}
