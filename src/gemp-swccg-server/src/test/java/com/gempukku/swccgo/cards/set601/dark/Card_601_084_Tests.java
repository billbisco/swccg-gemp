package com.gempukku.swccgo.cards.set601.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** General Nevar (Legacy Block 7.2, 1272_1 / 601_84); latest text. */
public class Card_601_084_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("nevar", "601_84");
                    put("blizzard1", "3_154");
                    put("blizzard2", "3_155");
                    put("ridge", "3_149");
                    put("plains", "3_148");
                    put("perimeter", "3_144");
                    put("endor", "8_157");
                    put("warroom", "3_145");
                    put("mantell", "3_151");
                }},
                20,
                20,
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
    public void GeneralNevarStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("nevar").getBlueprint();
        
        assertEquals("General Nevar", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.IMPERIAL);
            add(Icon.LEGACY_BLOCK_7);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GENERAL);
            add(Keyword.LEADER);
        }});
    }

    @Test
    public void GeneralNevarShowsTheLatestText() {
        assertEquals("[Pilot] 2, 3: Blizzard 2. Deploys -1 on Hoth. Once per game, may [download] a marker site with < 2 [Dark Side] or a battleground (except Endor system or a war room). Once per game, if piloting at a site where no characters present, may peek at opponent's hand.", GetScenario().GetDSCard("nevar").getBlueprint().getGameText());
    }

    @Test
    public void GeneralNevarAdds2ToPowerOfAVehicleHePilotsAnd3ToBlizzard2() {
        //test1: Blizzard 1 is power +2
        //test2: Blizzard 2 is power +3, he is its matching pilot
        var scn = GetScenario();
        var nevar = scn.GetDSCard("nevar");
        var blizzard1 = scn.GetDSCard("blizzard1");
        var blizzard2 = scn.GetDSCard("blizzard2");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        scn.MoveCardsToLocation(scn.GetDSCard("plains"), blizzard1, blizzard2);
        int power2 = scn.GetPower(blizzard2);
        scn.BoardAsPilot(blizzard1, nevar);
        assertEquals(7 + 2, scn.GetPower(blizzard1)); //test1
        assertFalse(scn.IsMatchingPilot(blizzard1, nevar)); //test1

        scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        scn.MoveCardsToLocation(scn.GetDSCard("plains"), scn.GetDSCard("blizzard2"));
        scn.BoardAsPilot(scn.GetDSCard("blizzard2"), scn.GetDSCard("nevar"));
        assertEquals(power2 + 3, scn.GetPower(scn.GetDSCard("blizzard2"))); //test2
        assertTrue(scn.IsMatchingPilot(scn.GetDSCard("blizzard2"), scn.GetDSCard("nevar"))); //test2
    }

    private int ForceUsedToDeployTo(boolean hoth) {
        var scn = GetScenario();
        var nevar = scn.GetDSCard("nevar");
        var site = hoth ? scn.GetDSCard("plains") : scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        scn.MoveCardsToDSHand(nevar);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(nevar);
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, nevar);
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void GeneralNevarDeploysFor1LessOnHoth() {
        assertEquals(3, ForceUsedToDeployTo(false));
        assertEquals(2, ForceUsedToDeployTo(true));
    }

    @Test
    public void GeneralNevarDeploysAMarkerSiteOrBattlegroundFromReserveDeckOncePerGame() {
        //test1: marker site with 1 Dark Side Force, battleground marker site and battleground system may be chosen
        //test2: marker site with 2 Dark Side Force that is no battleground, Endor system and a war room may not
        //test3: once per game
        var scn = GetScenario();
        var nevar = scn.GetDSCard("nevar");
        var ridge = scn.GetDSCard("ridge");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), nevar);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(nevar, "Deploy a location");
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoicesAvailable(ridge, scn.GetDSCard("perimeter"), scn.GetDSCard("mantell"))); //test1
        assertEquals(3, scn.DSGetSelectableCount()); //test2
        scn.DSChooseCard(ridge);
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, ridge); //test1
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(nevar, "Deploy a location")); //test3
    }

    private VirtualTableScenario PilotAtIcePlains(boolean rebelPresent) {
        var scn = GetScenario();
        var plains = scn.GetDSCard("plains");
        scn.StartGame();
        scn.MoveLocationToTable(plains);
        scn.MoveCardsToLocation(plains, scn.GetDSCard("blizzard2"));
        if (rebelPresent)
            scn.MoveCardsToLocation(plains, scn.GetLSCard("rebel"));
        scn.BoardAsPilot(scn.GetDSCard("blizzard2"), scn.GetDSCard("nevar"));
        scn.MoveCardsToLSHand(scn.GetLSFiller(1), scn.GetLSFiller(2));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    @Test
    public void GeneralNevarPeeksAtOpponentsHandOncePerGameWhilePilotingWhereNoCharacterIsPresent() {
        //test1: piloting an AT-AT with no character present he sees both cards
        //test2: once per game
        //test3: not with a Rebel present
        var scn = PilotAtIcePlains(false);
        var nevar = scn.GetDSCard("nevar");
        scn.DSUseCardAction(nevar, "Peek at opponent's hand");
        scn.PassAllResponsesUntil("Opponent's hand");
        assertEquals(2, scn.DSGetCardChoiceCount()); //test1
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(nevar, "Peek")); //test2

        scn = PilotAtIcePlains(true);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("nevar"), "Peek")); //test3
    }
}
