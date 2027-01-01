package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

public class Card_9_145_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("bay", "9_145");
                    put("coruscant", "7_276");
                    put("tie", "1_304");
                    put("trooper", "1_194");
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
    public void DeathStarIIDockingBayStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("bay").getBlueprint();

        assertEquals("Death Star II: Docking Bay", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(0, scn.GetLSIconsOnLocation(scn.GetDSCard("bay")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetDSCard("bay")));
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DOCKING_BAY);
        }});
    }

    /** Force used for docking bay transit with the character. */
    private int TransitCost(VirtualTableScenario scn, boolean dark, boolean fromHere) {
        var bay = scn.GetDSCard("bay");
        var coruscant = scn.GetDSCard("coruscant");
        var mover = dark ? scn.GetDSCard("trooper") : scn.GetLSCard("rebel");
        var from = fromHere ? bay : coruscant;
        var to = fromHere ? coruscant : bay;
        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveLocationToTable(coruscant);
        scn.MoveCardsToLocation(from, mover);
        if (dark) {
            scn.SkipToPhase(Phase.CONTROL);
            scn.EnsureDSForcePile(10);
            scn.SkipToPhase(Phase.MOVE);
            int force = scn.GetDSForcePileCount();
            scn.DSUseCardAction(from, "Docking bay transit");
            scn.DSChooseCard(to);
            scn.DSChooseCard(mover);
            scn.PassAllResponses();
            assertAtLocation(to, mover);
            return force - scn.GetDSForcePileCount();
        }
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(10);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(from, "Docking bay transit");
        scn.LSChooseCard(to);
        scn.LSChooseCard(mover);
        scn.PassAllResponses();
        assertAtLocation(to, mover);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void DeathStarIIDockingBayDarkSideTransitsFromHereForFree() {
        var scn = GetScenario();
        assertEquals(0, TransitCost(scn, true, true));
    }

    @Test
    public void DeathStarIIDockingBayLightSideTransitToOrFromHereRequiresEightForceIgnoringOtherDockingBaysText() {
        var scn = GetScenario();
        assertEquals(8, TransitCost(scn, false, true));
        assertEquals(8, TransitCost(GetScenario(), false, false));
    }

    @Test
    public void DeathStarIIDockingBayDarkSideTIEsDeployForOneLessHere() {
        var scn = GetScenario();
        //test1: 0 instead of 1 here
        //test2: 1 at another docking bay
        var bay = scn.GetDSCard("bay");
        var coruscant = scn.GetDSCard("coruscant");
        var tie = scn.GetDSCard("tie");
        for (var here : new boolean[] {true, false}) {
            scn = GetScenario();
            var card = scn.GetDSCard("tie");
            var to = scn.GetDSCard(here ? "bay" : "coruscant");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("bay"));
            scn.MoveLocationToTable(scn.GetDSCard("coruscant"));
            scn.MoveCardsToDSHand(card);
            scn.SkipToPhase(Phase.DEPLOY);
            int force = scn.GetDSForcePileCount();
            scn.DSDeployCard(card);
            scn.DSChooseCard(to);
            scn.PassAllResponses();
            assertEquals(here ? 0 : 1, force - scn.GetDSForcePileCount()); //test1 test2
        }
    }
}
