package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.cards.ResponseSteps;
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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Evader */
public class Card_2_131_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rev", "1_62"); // Revolution
                    put("rev2", "1_62"); // Revolution
                    put("obi", "1_21"); // Obi-Wan Kenobi
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("site", "1_286"); // Death Star: Level 4 Military Corridor
                    put("motti", "1_164"); // Admiral Motti
                    put("t", "1_194"); // Stormtrooper
                    put("card", "2_131"); // Evader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void EvaderStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Evader", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    @Test
    public void EvaderCancelsAllRevolutionsAndTheOwnerLosesOneForceForEach() {
        var scn = GetScenario();
        scn.StartGame();
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetLSCard("rev"));
        scn.AttachCardsTo(scn.GetLSStartingLocation(), scn.GetLSCard("rev2"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.DSActivateMaxForceAndPass();
        // Both Revolutions rotate their site
        scn.DSDecided("0");
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.CONTROL);
        int life = scn.GetLSLifeForceRemaining();
        scn.DSPlayUsedInterrupt(scn.GetDSCard("card"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetLSCard("rev"));
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("rev").getZone().isInPlay());
        assertFalse(scn.GetLSCard("rev2").getZone().isInPlay());
        assertEquals(life - 2, scn.GetLSLifeForceRemaining());
    }

    /** The character is forfeited in a battle at the site; can Evader put him in the Used Pile? */
    private VirtualTableScenario Forfeit(String imperial, boolean deathStar) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("site"));
        var site = deathStar ? scn.GetDSCard("site") : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard(imperial), scn.GetLSCard("obi"));
        scn.MoveCardsToLocation(site, scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3), scn.GetLSFiller(4));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(3);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard(imperial));
        return scn;
    }

    @Test
    public void EvaderPutsAJustLostVaderOrAnImperialFromTheDeathStarInUsedPile() {
        var vader = Forfeit("vader", false);
        ResponseSteps.passUntilOffered(vader, vader.GetDSCard("card"));
        vader.DSPlayLostInterrupt(vader.GetDSCard("card"));
        vader.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, vader.GetDSCard("vader"));
        var motti = Forfeit("motti", true);
        ResponseSteps.passUntilOffered(motti, motti.GetDSCard("card"));
        motti.DSPlayLostInterrupt(motti.GetDSCard("card"));
        motti.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, motti.GetDSCard("motti"));
    }

    @Test
    public void EvaderDoesNotSaveAnotherImperialElsewhere() {
        var scn = Forfeit("motti", false);
        assertFalse(ResponseSteps.isOfferedInResponses(scn, scn.GetDSCard("card")));
    }
}
