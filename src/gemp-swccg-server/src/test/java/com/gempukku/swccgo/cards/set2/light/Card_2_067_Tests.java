package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Yavin 4: Briefing Room */
public class Card_2_067_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "2_67"); // Yavin 4: Briefing Room
                    put("leia", "1_17"); // Leia Organa
                    put("rebel", "1_28"); // Rebel Trooper
                    put("run", "2_42"); // Attack Run
                    put("torpedoes", "1_158"); // Proton Torpedoes
                    put("deathstar", "7_117"); // Death Star
                    put("trench", "2_62"); // Death Star: Trench
                    put("red1", "9_81"); // Red Squadron 1
                    put("wedge", "9_31"); // Wedge Antilles, Red Squadron Leader
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                    put("war", "1_287"); // Death Star: War Room
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void Yavin4BriefingRoomStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Yavin 4: Briefing Room", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.LIGHT_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetLSCard("card")));
        assertEquals(0, scn.GetDSIconsOnLocation(scn.GetLSCard("card")));
    }

    /**
     * Wedge (ability 3) makes an Attack Run with two destiny: X = 3 and Y = 1 (Briefing Room is the only Yavin 4 site).
     * Stops at the first window in which Light Side may use Briefing Room, or at the end of the run.
     */
    private VirtualTableScenario MakeAttackRun(String here, int firstDestiny, int secondDestiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveLocationToTable(scn.GetLSCard("deathstar"));
        scn.MoveLocationToTable(scn.GetLSCard("trench"));
        scn.AttachCardsTo(scn.GetLSCard("trench"), scn.GetLSCard("run"));
        scn.MoveCardsToLocation(scn.GetLSCard("deathstar"), scn.GetLSCard("red1"));
        scn.BoardAsPilot(scn.GetLSCard("red1"), scn.GetLSCard("wedge"));
        scn.AttachCardsTo(scn.GetLSCard("red1"), scn.GetLSCard("torpedoes"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), here.equals("trooper") ? scn.GetDSCard("trooper") : scn.GetLSCard(here));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.PrepareLSDestiny(secondDestiny);
        scn.PrepareLSDestiny(firstDestiny);
        scn.LSUseCardAction(scn.GetLSCard("run"));
        scn.PassAllResponses();
        scn.PassResponses("Choose provide cover action");
        while (scn.GetCurrentDecision().getText().contains("Optional responses") && !IsBriefingRoomAvailable(scn))
            scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }

    private boolean IsBriefingRoomAvailable(VirtualTableScenario scn) {
        return scn.GetDecidingPlayer().equals(scn.LS) && scn.LSCardActionAvailable(scn.GetLSCard("card"));
    }

    private boolean IsDeathStarBlownAway(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying().isBlownAway(scn.gameState(), Filters.title(Title.Death_Star, true));
    }

    @Test
    public void Yavin4BriefingRoomLightSideMayAddOneToAttackRunTotalWithLeaderHere() {
        //test1: 6 + 5 + 3 + 1 = 15 is not enough; test2: 16 with the leader's bonus; test3: declined
        var scn = MakeAttackRun("leia", 6, 5);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Add 1");
        scn.PassAllResponses();
        assertTrue(IsDeathStarBlownAway(scn)); //test2
        scn = MakeAttackRun("leia", 6, 5);
        scn.LSPass();
        scn.PassAllResponses();
        assertFalse(IsDeathStarBlownAway(scn)); //test1 //test3
    }

    @Test
    public void Yavin4BriefingRoomLightSideDoesNotAddToAttackRunWithoutLeaderHere() {
        var scn = MakeAttackRun("rebel", 6, 5);
        assertFalse(IsBriefingRoomAvailable(scn));
        assertFalse(IsDeathStarBlownAway(scn));
    }

    @Test
    public void Yavin4BriefingRoomDarkSideSubtractsOneFromAttackRunTotalIfItControls() {
        assertTrue(IsDeathStarBlownAway(MakeAttackRun("rebel", 7, 5)));
        assertFalse(IsDeathStarBlownAway(MakeAttackRun("trooper", 7, 5)));
    }

    @Test

    public void Yavin4BriefingRoomDarkSideForceDrainPlusOneHereIfItControls() {

        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("trooper"));
        scn.SkipToPhase(Phase.CONTROL);
        int life = scn.GetLSLifeForceRemaining();
        scn.DSForceDrainAt(scn.GetLSCard("card"));
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(life - 1 - 1, scn.GetLSLifeForceRemaining());
    }
}
