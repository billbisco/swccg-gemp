package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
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

/** Dead Ewok */
public class Card_8_139_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wicket", "8_32"); // Wicket
                    put("chirpa", "8_3"); // Chief Chirpa
                    put("spear", "8_12"); // Ewok Spearman
                    put("spear2", "8_12"); // Ewok Spearman
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("card", "8_139"); // Dead Ewok
                    put("motti", "1_164"); // Admiral Motti
                    put("tagge", "1_178"); // General Tagge
                    put("trooper", "1_194"); // Stormtrooper
                    put("boba", "105_4"); // Boba Fett
                    put("blaster", "1_317"); // Imperial Blaster
                    put("blaster2", "1_317"); // Imperial Blaster
                    put("blaster3", "1_317"); // Imperial Blaster
                    put("bunker", "8_160"); // Endor: Bunker
                    put("forest", "8_161"); // Endor: Dark Forest
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DeadEwokStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Dead Ewok", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Three Ewoks, Motti and Tagge are at the Dark Forest; Wicket and one Stormtrooper are at the Bunker. */
    private VirtualTableScenario GetEndorScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("bunker"));
        scn.MoveLocationToTable(scn.GetDSCard("forest"));
        scn.MoveCardsToLocation(scn.GetDSCard("forest"), scn.GetLSCard("chirpa"), scn.GetLSCard("spear"), scn.GetLSCard("spear2"), scn.GetDSCard("motti"), scn.GetDSCard("tagge"));
        scn.MoveCardsToLocation(scn.GetDSCard("bunker"), scn.GetLSCard("wicket"), scn.GetDSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        return scn;
    }

    /** Playing the Interrupt at the Dark Forest with the given destiny and number of your blasters there (and one of your blasters at the Bunker). */
    private VirtualTableScenario GetEwoksTargeted(int destiny, int blasters) {
        var scn = GetEndorScenario();
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("blaster3"));
        if (blasters > 0)
            scn.AttachCardsTo(scn.GetDSCard("motti"), scn.GetDSCard("blaster"));
        if (blasters > 1)
            scn.AttachCardsTo(scn.GetDSCard("tagge"), scn.GetDSCard("blaster2"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard("card"), "Ewoks lost");
        scn.DSChooseCard(scn.GetDSCard("forest"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void DeadEwokMakesAllEwoksAtSiteLostWhenDestinyExceedsTheirNumber() {
        var scn = GetEwoksTargeted(4, 0);
        scn.DSChooseCard(scn.GetLSCard("spear"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetLSCard("spear2"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("spear"), scn.GetLSCard("spear2"));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("chirpa"), scn.GetDSCard("card"));
        assertAtLocation(scn.GetDSCard("bunker"), scn.GetLSCard("wicket"));
    }

    @Test
    public void DeadEwokMakesNoEwokLostWhenDestinyEqualsTheirNumber() {
        var scn = GetEwoksTargeted(3, 0);
        assertAtLocation(scn.GetDSCard("forest"), scn.GetLSCard("chirpa"), scn.GetLSCard("spear"), scn.GetLSCard("spear2"));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void DeadEwokAddsOneToDestinyForEachOfYourBlastersPresent() {
        var scn = GetEwoksTargeted(1, 2);
        assertAtLocation(scn.GetDSCard("forest"), scn.GetLSCard("chirpa"));
        scn = GetEwoksTargeted(2, 2);
        scn.DSExpectDecision("Choose card to be lost");
    }

    @Test
    public void DeadEwokMayOnlyChooseSiteWhereYouHaveTwoImperials() {
        var scn = GetEndorScenario();
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("card"), "Ewoks lost");
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("forest")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("bunker")));
    }

    @Test
    public void DeadEwokMayNotTargetEwoksWithoutTwoImperialsAtSameSite() {
        var scn = GetEndorScenario();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("tagge"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card"), "Ewoks lost"));
    }

    @Test
    public void DeadEwokReducesForfeitOfAnyAlienToZeroForRemainderOfTurn() {
        var scn = GetEndorScenario();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("boba"), scn.GetLSCard("leia"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("card"), "forfeit");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("wicket"), scn.GetDSCard("boba")));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetLSCard("leia"), scn.GetDSCard("motti")));
        int forfeit = scn.GetForfeit(scn.GetLSCard("wicket"));
        assertTrue(forfeit > 0);
        scn.DSChooseCard(scn.GetLSCard("wicket"));
        scn.PassAllResponses();
        assertEquals(0, scn.GetForfeit(scn.GetLSCard("wicket")));
        assertTrue(scn.GetForfeit(scn.GetLSCard("chirpa")) > 0);
        scn.SkipToLSTurn();
        assertEquals(forfeit, scn.GetForfeit(scn.GetLSCard("wicket")));
    }
}
